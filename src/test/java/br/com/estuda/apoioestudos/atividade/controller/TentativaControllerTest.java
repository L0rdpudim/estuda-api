package br.com.estuda.apoioestudos.atividade.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataAccessException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import jakarta.persistence.EntityManager;

import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.formato.MultiplaEscolha;
import br.com.estuda.apoioestudos.atividade.formato.VerdadeiroFalso;
import br.com.estuda.apoioestudos.atividade.repository.QuestaoRepository;
import br.com.estuda.apoioestudos.conteudo.entity.Aula;
import br.com.estuda.apoioestudos.conteudo.entity.Disciplina;
import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TentativaControllerTest {

    @Autowired private MockMvc mvc;
    @Autowired private EtapaEnsinoRepository etapas;
    @Autowired private QuestaoRepository questoes;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManager em;

    private Aula aula;
    private Aula vazia;
    private Disciplina disciplina;
    private Questao primeira;
    private Questao segunda;
    private Questao avulsa;
    private String ana;
    private String bia;
    private String professor;

    @BeforeEach
    void preparar() {
        var etapa = new EtapaEnsino("Ensino Médio", 1);
        disciplina = etapa.adicionarAnoEscolar("1º ano", 1).adicionarDisciplina("Química", 1);
        aula = disciplina.adicionarAula("Densidade", null, 1);
        vazia = disciplina.adicionarAula("Sem questões", null, 2);
        aula.publicar();
        vazia.publicar();
        etapas.saveAndFlush(etapa);
        primeira = Questao.deAula(aula, 1, "Quanto é 1 + 1?", "Some.", new MultiplaEscolha(List.of("1", "2", "3"), "B"));
        segunda = Questao.deAula(aula, 2, "A água ferve a 100 °C.", null, new VerdadeiroFalso(true));
        avulsa = Questao.dePratica(disciplina, "Fora da tentativa da aula.", null, new VerdadeiroFalso(true));
        List.of(primeira, segunda, avulsa).forEach(Questao::publicar);
        questoes.saveAll(List.of(primeira, segunda, avulsa));
        IntStream.rangeClosed(1, 3).forEach(i -> {
            var q = Questao.dePratica(disciplina, "Prática " + i, null, new VerdadeiroFalso(true));
            q.publicar();
            questoes.save(q);
        });
        questoes.flush();
        ana = token("Ana", "ana@estuda.dev", TipoPerfil.ESTUDANTE);
        bia = token("Bia", "bia@estuda.dev", TipoPerfil.ESTUDANTE);
        professor = token("Prof", "prof@estuda.dev", TipoPerfil.PROFESSOR);
    }

    private String token(String nome, String email, TipoPerfil tipo) {
        return "Bearer " + jwt.gerarToken(usuarios.saveAndFlush(new Usuario(nome, email, "hash", tipo)));
    }

    private ResultActions enviar(String url, String token, String corpo) throws Exception {
        var req = post(url).contentType(MediaType.APPLICATION_JSON).content(corpo == null ? "{}" : corpo);
        return mvc.perform(token == null ? req : req.header("Authorization", token));
    }

    private long iniciarAula(String token) throws Exception {
        String corpo = enviar("/api/v1/tentativas", token, "{\"tipo\":\"AULA\",\"aulaId\":" + aula.getId() + "}")
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.id")).longValue();
    }

    private String verificacao(long tentativa, Questao questao) {
        return "/api/v1/tentativas/" + tentativa + "/questoes/" + questao.getId() + "/verificacao";
    }

    @Test
    @DisplayName("Visitante não inicia, verifica nem finaliza tentativa (RN-037, CT-028)")
    void visitanteNaoGravaTentativa() throws Exception {
        enviar("/api/v1/tentativas", null, "{\"tipo\":\"AULA\",\"aulaId\":" + aula.getId() + "}")
            .andExpect(status().isUnauthorized());
        enviar("/api/v1/tentativas/1/finalizacao", null, null).andExpect(status().isUnauthorized());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM tb_tentativa", Long.class)).isZero();
    }

    @Test
    @DisplayName("Fluxo completo: questões apresentadas, uma verificação por questão, resultado ao finalizar (RN-027, D6, D7)")
    void fluxoCompleto() throws Exception {
        String corpo = enviar("/api/v1/tentativas", ana, "{\"tipo\":\"AULA\",\"aulaId\":" + aula.getId() + "}")
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.tipo").value("AULA"))
            .andExpect(jsonPath("$.questoes", hasSize(2)))
            .andExpect(jsonPath("$.questoes[0].id").value(primeira.getId()))
            .andReturn().getResponse().getContentAsString();
        assertThat(corpo).doesNotContain("correta", "explicacao");
        long id = ((Number) JsonPath.read(corpo, "$.id")).longValue();

        enviar(verificacao(id, primeira), ana, "{\"alternativa\":\"B\"}")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.correta").value(true))
            .andExpect(jsonPath("$.explicacao").value("Some."));
        enviar(verificacao(id, primeira), ana, "{\"alternativa\":\"B\"}")
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensagem").value("Esta questão já foi verificada nesta tentativa."));
        enviar(verificacao(id, avulsa), ana, "{\"resposta\":true}")
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensagem").value("Questão não encontrada nesta tentativa."));

        enviar("/api/v1/tentativas/" + id + "/finalizacao", ana, null)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.acertos").value(1))
            .andExpect(jsonPath("$.total").value(2))
            .andExpect(jsonPath("$.verificadas").value(1))
            .andExpect(jsonPath("$.nota").value(0.5));
        enviar(verificacao(id, segunda), ana, "{\"resposta\":true}").andExpect(status().isConflict());
        enviar("/api/v1/tentativas/" + id + "/finalizacao", ana, null)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensagem").value("A tentativa já foi finalizada."));

        var gravada = jdbc.queryForMap("SELECT estudante_id, tipo, aula_id, disciplina_id, acertos, total, nota"
            + " FROM tb_tentativa WHERE id = ?", id);
        assertThat(gravada).containsEntry("tipo", "AULA").containsEntry("aula_id", aula.getId())
            .containsEntry("disciplina_id", disciplina.getId()).containsEntry("total", 2);
        assertThat(jdbc.queryForList("SELECT questao_id FROM tb_tentativa_questao WHERE tentativa_id = ?"
            + " ORDER BY posicao", Long.class, id)).containsExactly(primeira.getId(), segunda.getId());
        var resposta = jdbc.queryForMap("SELECT resposta::text AS r, correcao::text AS c, correta"
            + " FROM tb_resposta_tentativa WHERE tentativa_id = ?", id);
        assertThat((String) resposta.get("r")).contains("\"alternativa\": \"B\"");
        assertThat((String) resposta.get("c")).contains("\"gabarito\"");
        assertThat(resposta).containsEntry("correta", true);
    }

    @Test
    @DisplayName("Refazer cria outra tentativa sem apagar a anterior; prática guarda as sorteadas (RN-027, RN-034)")
    void refazerEPratica() throws Exception {
        long primeiraTentativa = iniciarAula(ana);
        long refeita = iniciarAula(ana);
        assertThat(refeita).isNotEqualTo(primeiraTentativa);

        String corpo = enviar("/api/v1/tentativas", ana,
                "{\"tipo\":\"PRATICA\",\"disciplinaId\":" + disciplina.getId() + ",\"quantidade\":2}")
            .andExpect(status().isCreated()).andExpect(jsonPath("$.questoes", hasSize(2)))
            .andReturn().getResponse().getContentAsString();
        long pratica = ((Number) JsonPath.read(corpo, "$.id")).longValue();
        List<Integer> sorteadas = JsonPath.read(corpo, "$.questoes[*].id");
        assertThat(jdbc.queryForList("SELECT questao_id FROM tb_tentativa_questao WHERE tentativa_id = ?"
            + " ORDER BY posicao", Long.class, pratica))
            .containsExactlyElementsOf(sorteadas.stream().map(Integer::longValue).toList());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM tb_tentativa WHERE estudante_id ="
            + " (SELECT id FROM tb_usuario WHERE email = 'ana@estuda.dev')", Long.class)).isEqualTo(3);
    }

    @Test
    @DisplayName("Outro estudante não vê a tentativa (404); professor não tem tentativas (403, RN-039)")
    void acessoAlheio() throws Exception {
        long id = iniciarAula(ana);
        enviar(verificacao(id, primeira), bia, "{\"alternativa\":\"B\"}")
            .andExpect(status().isNotFound()).andExpect(jsonPath("$.mensagem").value("Tentativa não encontrada."));
        enviar("/api/v1/tentativas/" + id + "/finalizacao", bia, null).andExpect(status().isNotFound());
        enviar("/api/v1/tentativas", professor, "{\"tipo\":\"AULA\",\"aulaId\":" + aula.getId() + "}")
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.mensagem").value("Professores usam as atividades sem registro de tentativas."));
    }

    @Test
    @DisplayName("Pedidos inválidos: sem tipo, sem aula, ENEM, aula sem questões, aula inexistente")
    void pedidosInvalidos() throws Exception {
        enviar("/api/v1/tentativas", ana, "{}").andExpect(status().isBadRequest());
        enviar("/api/v1/tentativas", ana, "{\"tipo\":\"AULA\"}")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("aulaId é obrigatório para este tipo de atividade."));
        enviar("/api/v1/tentativas", ana, "{\"tipo\":\"ENEM\"}").andExpect(status().isBadRequest());
        enviar("/api/v1/tentativas", ana, "{\"tipo\":\"AULA\",\"aulaId\":" + vazia.getId() + "}")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("Não há questões disponíveis para esta atividade."));
        enviar("/api/v1/tentativas", ana, "{\"tipo\":\"AULA\",\"aulaId\":999999}").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("O banco recusa alterar respostas, reabrir tentativa finalizada e apagar tentativas (RN-034)")
    void registroImutavel() throws Exception {
        long id = iniciarAula(ana);
        enviar(verificacao(id, primeira), ana, "{\"alternativa\":\"A\"}").andExpect(status().isOk());
        enviar("/api/v1/tentativas/" + id + "/finalizacao", ana, null).andExpect(status().isOk());
        em.flush(); // no app real, a finalização é gravada no fim da requisição

        for (String comando : List.of(
            "UPDATE tb_resposta_tentativa SET correta = true WHERE tentativa_id = " + id,
            "UPDATE tb_tentativa SET nota = 1 WHERE id = " + id,
            "DELETE FROM tb_tentativa_questao WHERE tentativa_id = " + id,
            "DELETE FROM tb_tentativa WHERE id = " + id,
            "TRUNCATE tb_resposta_tentativa")) {
            jdbc.execute("SAVEPOINT antes");
            assertThatThrownBy(() -> jdbc.execute(comando))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("não pode ser alterado nem excluído");
            jdbc.execute("ROLLBACK TO SAVEPOINT antes");
        }
    }
}
