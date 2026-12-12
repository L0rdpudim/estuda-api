package br.com.estuda.apoioestudos.validacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.MultipartConfigElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;

/** Lado do professor na API pública (#014, R1 a R9). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ValidacaoDocenteControllerTest {

    static final byte[] PDF = "%PDF-1.7 comprovante".getBytes();
    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3};

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;
    @Autowired private JdbcTemplate banco;
    @Autowired private MultipartConfigElement multipart;

    private String pendente;
    private String outro;
    private String validado;
    private String estudante;

    @BeforeEach
    void preparar() {
        pendente = token(new Usuario("Paula", "paula@estuda.dev", "hash", TipoPerfil.PROFESSOR));
        outro = token(new Usuario("Otávio", "otavio@estuda.dev", "hash", TipoPerfil.PROFESSOR));
        var prof = new Usuario("Vera", "vera@estuda.dev", "hash", TipoPerfil.PROFESSOR);
        prof.getPerfil().atualizarStatusValidacaoProfessor(StatusValidacaoProfessor.VALIDADO);
        validado = token(prof);
        estudante = token(new Usuario("Ana", "ana@estuda.dev", "hash", TipoPerfil.ESTUDANTE));
    }

    @Test
    @DisplayName("Professor pendente envia PDF e PNG: gravados cifrados, com hash, e nada do conteúdo volta")
    void envio() throws Exception {
        String corpo = enviar(pendente, "CNDB", arquivo(PDF), arquivo(PNG))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.situacao").value("PENDENTE"))
            .andExpect(jsonPath("$.tipoDocumento").value("CNDB"))
            .andExpect(jsonPath("$.documentos").value(2))
            .andExpect(jsonPath("$.analisadaPor").doesNotExist())
            .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(corpo, "$.id")).longValue();

        List<Map<String, Object>> linhas = banco.queryForList(
            "SELECT tipo_conteudo, tamanho, conteudo_cifrado FROM tb_documento_validacao WHERE solicitacao_id = ? ORDER BY id", id);
        assertThat(linhas).extracting(l -> l.get("tipo_conteudo")).containsExactly("application/pdf", "image/png");
        assertThat(linhas).extracting(l -> l.get("tamanho")).containsExactly(PDF.length, PNG.length);
        byte[] gravado = (byte[]) linhas.get(0).get("conteudo_cifrado");
        assertThat(indice(gravado, "comprovante".getBytes())).as("conteúdo em claro no banco").isNegative();

        enviar(pendente, "CNDB", arquivo(PDF)).andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensagem").value("Você já tem uma solicitação aguardando análise."));
        mvc.perform(get("/api/v1/validacao-docente").header("Authorization", pendente))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(id))
            .andExpect(jsonPath("$[0].documentos").value(2));
    }

    @Test
    @DisplayName("Recusa envios fora das regras: perfil, tipo real do arquivo, quantidade e tamanho (R1)")
    void regras() throws Exception {
        enviar(estudante, "CNDB", arquivo(PDF)).andExpect(status().isForbidden());
        enviar(validado, "CNDB", arquivo(PDF)).andExpect(status().isConflict());
        enviar(pendente, "CNDB", arquivo("<script>alert(1)</script>".getBytes())).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("Envie arquivos PDF, JPG ou PNG."));
        enviar(pendente, "CNDB", arquivo(PDF), arquivo(PDF), arquivo(PDF), arquivo(PDF))
            .andExpect(status().isBadRequest());
        byte[] grande = Arrays.copyOf(PDF, 5 * 1024 * 1024 + 1);
        enviar(pendente, "CNDB", arquivo(grande)).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("Cada arquivo deve ter até 5 MB."));
        enviar(pendente, "PASSAPORTE", arquivo(PDF)).andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/v1/validacao-docente").param("tipoDocumento", "CNDB")
            .header("Authorization", pendente)).andExpect(status().isBadRequest());
        enviar(null, "CNDB", arquivo(PDF)).andExpect(status().isUnauthorized());
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_solicitacao_validacao", Long.class)).isZero();
    }

    @Test
    @DisplayName("Cancelar apaga o conteúdo na hora (R7); outro professor não cancela; depois pode enviar de novo")
    void cancelamento() throws Exception {
        String corpo = enviar(pendente, "CONTRACHEQUE", arquivo(PDF)).andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(corpo, "$.id")).longValue();

        cancelar(outro, id).andExpect(status().isNotFound());
        cancelar(pendente, id).andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("CANCELADA"))
            .andExpect(jsonPath("$.documentosExcluidos").value(true));
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_documento_validacao WHERE solicitacao_id = ? "
            + "AND conteudo_cifrado IS NULL AND chave_cifrada IS NULL AND hash_sha256 IS NOT NULL", Long.class, id)).isOne();
        cancelar(pendente, id).andExpect(status().isConflict());
        enviar(pendente, "CNDB", arquivo(PDF)).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Uploads ficam na memória: o documento em claro nunca vai para um arquivo temporário (RN-015)")
    void semArquivoTemporario() {
        assertThat((long) multipart.getFileSizeThreshold()).isGreaterThanOrEqualTo(multipart.getMaxFileSize());
    }

    private ResultActions enviar(String token, String tipo, MockMultipartFile... arquivos) throws Exception {
        var requisicao = multipart("/api/v1/validacao-docente").param("tipoDocumento", tipo);
        for (var a : arquivos) {
            requisicao.file(a);
        }
        if (token != null) {
            requisicao.header("Authorization", token);
        }
        return mvc.perform(requisicao);
    }

    private ResultActions cancelar(String token, long id) throws Exception {
        return mvc.perform(post("/api/v1/validacao-docente/" + id + "/cancelamento").header("Authorization", token));
    }

    static MockMultipartFile arquivo(byte[] conteudo) {
        return new MockMultipartFile("arquivos", "documento.pdf", "application/octet-stream", conteudo);
    }

    private String token(Usuario usuario) {
        return "Bearer " + jwt.gerarToken(usuarios.saveAndFlush(usuario));
    }

    private static int indice(byte[] dados, byte[] trecho) {
        for (int i = 0; i + trecho.length <= dados.length; i++) {
            if (Arrays.equals(dados, i, i + trecho.length, trecho, 0, trecho.length)) {
                return i;
            }
        }
        return -1;
    }
}
