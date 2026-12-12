package br.com.estuda.apoioestudos.personalizacao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import br.com.estuda.apoioestudos.common.ConflitoException;
import br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasRequest;
import br.com.estuda.apoioestudos.personalizacao.entity.Metodologia;
import br.com.estuda.apoioestudos.personalizacao.service.PreferenciaService;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;

/**
 * Gravações simultâneas do mesmo estudante (duas abas, duplo clique): sem transação de teste, para
 * que cada chamada tenha a sua. O resultado tem de ser um dos pedidos inteiro, nunca erro de banco.
 */
@SpringBootTest
@ActiveProfiles("test")
class PreferenciaConcorrenciaTest {

    @Autowired private PreferenciaService preferencias;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JdbcTemplate banco;

    private final List<Long> criados = new ArrayList<>();

    @AfterEach
    void limpar() {
        criados.forEach(id -> {
            banco.update("DELETE FROM tb_preferencia_estudo WHERE usuario_id = ?", id);
            banco.update("DELETE FROM tb_usuario WHERE id = ?", id);
        });
    }

    @Test
    @DisplayName("Duas respostas ao mesmo tempo: uma vence inteira; responder e ignorar juntos: nunca erro de banco")
    void gravacoesSimultaneas() throws Exception {
        ExecutorService threads = Executors.newFixedThreadPool(2);
        try {
            for (int rodada = 0; rodada < 15; rodada++) {
                UsuarioAutenticado aluno = estudante(rodada);
                var pedidoA = new PreferenciasRequest(null, Set.of(), Set.of(Metodologia.TEXTO, Metodologia.VIDEO), true);
                var pedidoB = new PreferenciasRequest(null, Set.of(), Set.of(Metodologia.VIDEO), false);
                var largada = new CyclicBarrier(2);
                Future<?> a = threads.submit(() -> { largada.await(); return preferencias.responder(aluno, pedidoA); });
                Future<?> b = threads.submit(() -> { largada.await(); return preferencias.responder(aluno, pedidoB); });
                a.get();
                b.get();
                var final_ = banco.queryForObject("""
                    SELECT p.interesse_enem || ':' || string_agg(m.metodologia, ',' ORDER BY m.metodologia)
                    FROM tb_preferencia_estudo p JOIN tb_preferencia_metodologia m ON m.usuario_id = p.usuario_id
                    WHERE p.usuario_id = ? GROUP BY p.interesse_enem""", String.class, aluno.id());
                assertThat(final_).isIn("true:TEXTO,VIDEO", "false:VIDEO");

                UsuarioAutenticado outro = estudante(100 + rodada);
                var largada2 = new CyclicBarrier(2);
                Future<?> responder = threads.submit(() -> { largada2.await(); return preferencias.responder(outro, pedidoB); });
                Future<?> ignorar = threads.submit(() -> { largada2.await(); preferencias.ignorar(outro); return null; });
                responder.get();
                try {
                    ignorar.get();
                } catch (java.util.concurrent.ExecutionException e) {
                    assertThat(e.getCause()).isInstanceOf(ConflitoException.class);   // ignorar depois de responder
                }
                assertThat(banco.queryForObject("SELECT situacao FROM tb_preferencia_estudo WHERE usuario_id = ?",
                    String.class, outro.id())).isEqualTo("RESPONDIDO");
            }
        } finally {
            threads.shutdownNow();
        }
    }

    private UsuarioAutenticado estudante(int n) {
        Usuario u = usuarios.saveAndFlush(new Usuario("Aluno " + n, "concorrencia" + n + "@estuda.dev", "hash", TipoPerfil.ESTUDANTE));
        criados.add(u.getId());
        return new UsuarioAutenticado(u.getId(), u.getEmail(), TipoPerfil.ESTUDANTE, null);
    }
}
