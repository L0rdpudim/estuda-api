package br.com.estuda.apoioestudos.validacao;

import static br.com.estuda.apoioestudos.validacao.ValidacaoDocenteControllerTest.PDF;
import static br.com.estuda.apoioestudos.validacao.ValidacaoDocenteControllerTest.PNG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.administracao.entity.AcaoAdministrativa;
import br.com.estuda.apoioestudos.administracao.entity.RegistroAuditoria;
import br.com.estuda.apoioestudos.administracao.repository.RegistroAuditoriaRepository;
import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;
import br.com.estuda.apoioestudos.validacao.entity.TipoDocumento;
import br.com.estuda.apoioestudos.validacao.service.AnaliseValidacaoService;
import br.com.estuda.apoioestudos.validacao.service.SolicitacaoValidacaoService;

/** Lado da equipe, na instância administrativa (#014, RN-014, R4 a R8). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"admin", "test"})
@Transactional
class AnaliseValidacaoTest {

    private static final String BASE = "/admin/api/v1/validacoes/";

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;
    @Autowired private JdbcTemplate banco;
    @Autowired private RegistroAuditoriaRepository auditoria;
    @Autowired private SolicitacaoValidacaoService envios;
    @Autowired private AnaliseValidacaoService analise;

    private Usuario equipe;
    private String token;
    private Usuario paula;

    @BeforeEach
    void preparar() {
        equipe = usuarios.saveAndFlush(new Usuario("Equipe", "equipe@estuda.dev", "hash", TipoPerfil.ADMINISTRACAO));
        token = "Bearer " + jwt.gerarToken(equipe);
        paula = usuarios.saveAndFlush(new Usuario("Paula", "paula@estuda.dev", "hash", TipoPerfil.PROFESSOR));
    }

    @Test
    @DisplayName("Equipe vê a fila, abre o documento original (auditado, sem cache) e aprova: professor validado")
    void aprovacao() throws Exception {
        long id = enviar(paula, PDF, PNG);
        long documento = banco.queryForObject(
            "SELECT min(id) FROM tb_documento_validacao WHERE solicitacao_id = ?", Long.class, id);

        mvc.perform(get("/admin/api/v1/validacoes").header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(id))
            .andExpect(jsonPath("$[0].professor").value("Paula"))
            .andExpect(jsonPath("$[0].documentos.length()").value(2))
            .andExpect(jsonPath("$[0].documentos[0].disponivel").value(true));
        mvc.perform(get(BASE + id + "/documentos/" + documento).header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(content().bytes(PDF))
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(header().string("Content-Disposition", "attachment; filename=\"documento-" + documento + "\""));
        mvc.perform(get(BASE + id + "/documentos/" + documento)).andExpect(status().isUnauthorized());

        decidir(id, "aprovacao", null).andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("APROVADA"))
            .andExpect(jsonPath("$.analisadaPor").value(equipe.getId()));
        assertThat(situacaoDe(paula)).isEqualTo(StatusValidacaoProfessor.VALIDADO);
        decidir(id, "aprovacao", null).andExpect(status().isConflict());
        assertThat(acoes(id)).containsExactly(AcaoAdministrativa.DOCUMENTO_VALIDACAO_ABERTO,
            AcaoAdministrativa.VALIDACAO_APROVADA);
        assertThat(auditoria.findByAlvoIdOrderByIdAsc(id)).extracting(RegistroAuditoria::getResponsavelId)
            .containsOnly(equipe.getId());
    }

    @Test
    @DisplayName("Recusa exige motivo (OUTRO com observação); o professor vê o motivo, não quem analisou (R8)")
    void recusa() throws Exception {
        long id = enviar(paula, PDF);
        decidir(id, "recusa", "{}").andExpect(status().isBadRequest());
        decidir(id, "recusa", "{\"motivo\":\"OUTRO\"}").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("Explique o motivo na observação."));
        decidir(id, "recusa", "{\"motivo\":\"DOCUMENTO_ILEGIVEL\",\"observacao\":\" Foto tremida. \"}")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("RECUSADA"))
            .andExpect(jsonPath("$.observacao").value("Foto tremida."));
        assertThat(situacaoDe(paula)).isEqualTo(StatusValidacaoProfessor.REJEITADO);

        var vista = envios.minhas(professor(paula)).getFirst();
        assertThat(vista.motivoRecusa()).hasToString("DOCUMENTO_ILEGIVEL");
        assertThat(vista.getClass().getRecordComponents()).extracting(c -> c.getName()).doesNotContain("analisadaPor");
        // Depois da recusa, pode tentar de novo.
        assertThat(enviar(paula, PNG)).isNotEqualTo(id);
    }

    @Test
    @DisplayName("Rotina apaga o conteúdo 30 dias após a decisão (R5 a R7); pendentes e recentes ficam")
    void retencao() throws Exception {
        long antiga = enviar(paula, PDF, PNG);
        analise.aprovar(equipe.getId(), antiga);
        usuarios.flush();
        banco.update("UPDATE tb_solicitacao_validacao SET analisada_em = now() - interval '31 days' WHERE id = ?", antiga);
        var outro = usuarios.saveAndFlush(new Usuario("Otávio", "otavio@estuda.dev", "hash", TipoPerfil.PROFESSOR));
        long recente = enviar(outro, PDF);
        analise.recusar(equipe.getId(), recente, new br.com.estuda.apoioestudos.validacao.dto.RecusaRequest(
            br.com.estuda.apoioestudos.validacao.entity.MotivoRecusa.DOCUMENTO_VENCIDO, null));
        var terceiro = usuarios.saveAndFlush(new Usuario("Teo", "teo@estuda.dev", "hash", TipoPerfil.PROFESSOR));
        long pendente = enviar(terceiro, PDF);

        assertThat(analise.excluirVencidos()).isOne();
        assertThat(analise.excluirVencidos()).isZero();
        assertThat(disponiveis(antiga)).isZero();
        assertThat(disponiveis(recente)).isOne();
        assertThat(disponiveis(pendente)).isOne();
        mvc.perform(get(BASE + antiga).header("Authorization", token))
            .andExpect(jsonPath("$.documentosExcluidosEm").exists())
            .andExpect(jsonPath("$.documentos[0].hashSha256").isString())
            .andExpect(jsonPath("$.documentos[0].disponivel").value(false));
        long documento = banco.queryForObject(
            "SELECT min(id) FROM tb_documento_validacao WHERE solicitacao_id = ?", Long.class, antiga);
        mvc.perform(get(BASE + antiga + "/documentos/" + documento).header("Authorization", token))
            .andExpect(status().isNotFound());
        assertThat(auditoria.findByAlvoIdOrderByIdAsc(antiga)).extracting(RegistroAuditoria::getDetalhe)
            .contains("2 documento(s); fim da retenção de 30 dias (RN-016)");
    }

    @Test
    @DisplayName("Banco: decisão definitiva, documento só pode ser apagado e só a equipe aprova (V12)")
    void protecoesDoBanco() {
        long id = enviar(paula, PDF);
        assertThat(falha("UPDATE tb_documento_validacao SET conteudo_cifrado = '\\x00'::bytea WHERE solicitacao_id = ?", id))
            .contains("só pode ter o conteúdo apagado");
        assertThat(falha("UPDATE tb_documento_validacao SET tamanho = 1 WHERE solicitacao_id = ?", id))
            .contains("só pode ter o conteúdo apagado");
        // Sem as colunas da análise (que o usuário público não pode alterar), não há aprovação.
        assertThat(falha("UPDATE tb_solicitacao_validacao SET situacao = 'APROVADA' WHERE id = ?", id))
            .contains("ck_tb_solicitacao_validacao_analise");
        analise.aprovar(equipe.getId(), id);
        usuarios.flush();
        assertThat(falha("UPDATE tb_solicitacao_validacao SET situacao = 'CANCELADA' WHERE id = ?", id))
            .contains("já foi decidida");
    }

    /** Executa um comando que deve falhar sem abortar a transação do teste (savepoint). */
    private String falha(String sql, Object... parametros) {
        banco.execute("SAVEPOINT antes");
        try {
            banco.update(sql, parametros);
            throw new AssertionError("O banco aceitou: " + sql);
        } catch (org.springframework.dao.DataAccessException e) {
            banco.execute("ROLLBACK TO SAVEPOINT antes");
            return e.getMostSpecificCause().getMessage();
        }
    }

    private long enviar(Usuario professor, byte[]... conteudos) {
        var arquivos = java.util.Arrays.stream(conteudos).map(ValidacaoDocenteControllerTest::arquivo)
            .map(a -> (org.springframework.web.multipart.MultipartFile) a).toList();
        return envios.enviar(professor(professor), TipoDocumento.CNDB, arquivos).id();
    }

    private static UsuarioAutenticado professor(Usuario u) {
        return new UsuarioAutenticado(u.getId(), u.getEmail(), TipoPerfil.PROFESSOR,
            u.getPerfil().getStatusValidacaoProfessor());
    }

    private ResultActions decidir(long id, String acao, String corpo) throws Exception {
        var requisicao = post(BASE + id + "/" + acao).header("Authorization", token);
        if (corpo != null) {
            requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo);
        }
        return mvc.perform(requisicao);
    }

    private StatusValidacaoProfessor situacaoDe(Usuario professor) {
        usuarios.flush();
        return StatusValidacaoProfessor.valueOf(banco.queryForObject(
            "SELECT status_validacao_professor FROM tb_perfil_usuario WHERE usuario_id = ?", String.class,
            professor.getId()));
    }

    private List<AcaoAdministrativa> acoes(long alvo) {
        return auditoria.findByAlvoIdOrderByIdAsc(alvo).stream().map(RegistroAuditoria::getAcao).toList();
    }

    private long disponiveis(long solicitacao) {
        return banco.queryForObject("SELECT count(*) FROM tb_documento_validacao WHERE solicitacao_id = ? "
            + "AND conteudo_cifrado IS NOT NULL", Long.class, solicitacao);
    }
}
