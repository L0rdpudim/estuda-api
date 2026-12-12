package br.com.estuda.apoioestudos.atividade.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashSet;
import java.util.List;
import java.util.stream.IntStream;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.formato.MultiplaEscolha;
import br.com.estuda.apoioestudos.atividade.formato.VerdadeiroFalso;
import br.com.estuda.apoioestudos.atividade.repository.QuestaoRepository;
import br.com.estuda.apoioestudos.conteudo.entity.Aula;
import br.com.estuda.apoioestudos.conteudo.entity.Disciplina;
import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;
import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AtividadeControllerTest {

    @Autowired private MockMvc mvc;
    @Autowired private EtapaEnsinoRepository etapas;
    @Autowired private QuestaoRepository questoes;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;

    private Aula aula;
    private Aula rascunho;
    private Disciplina disciplina;
    private Questao fixa;
    private String estudante;
    private String professor;
    private String professorPendente;

    @BeforeEach
    void preparar() {
        var etapa = new EtapaEnsino("Ensino Médio", 1);
        disciplina = etapa.adicionarAnoEscolar("1º ano", 1).adicionarDisciplina("Química", 1);
        aula = disciplina.adicionarAula("Densidade", null, 1);
        aula.publicar();
        rascunho = disciplina.adicionarAula("Rascunho", null, 2);
        etapas.saveAndFlush(etapa);

        fixa = Questao.deAula(aula, 1, "Quanto é 1 + 1?", "Some as unidades.",
            new MultiplaEscolha(List.of("1", "2", "3"), "B"));
        var segunda = Questao.deAula(aula, 2, "A água ferve a 100 °C ao nível do mar.", null, new VerdadeiroFalso(true));
        var naoPublicada = Questao.deAula(aula, 3, "Ainda em edição.", null, new VerdadeiroFalso(false));
        var doRascunho = Questao.deAula(rascunho, 1, "Questão de aula em rascunho.", null, new VerdadeiroFalso(true));
        List.of(fixa, segunda, doRascunho).forEach(Questao::publicar);
        questoes.saveAll(List.of(fixa, segunda, naoPublicada, doRascunho));
        IntStream.rangeClosed(1, 3).forEach(i -> {
            var q = Questao.dePratica(disciplina, "Prática " + i, null, new VerdadeiroFalso(i % 2 == 0));
            q.publicar();
            questoes.save(q);
        });
        questoes.save(Questao.dePratica(disciplina, "Prática em rascunho", null, new VerdadeiroFalso(true)));
        questoes.flush();

        var conta = usuarios.saveAndFlush(new Usuario("Ana", "ana@estuda.dev", "hash", TipoPerfil.ESTUDANTE));
        estudante = "Bearer " + jwt.gerarToken(conta);
        var prof = new Usuario("Prof", "prof@estuda.dev", "hash", TipoPerfil.PROFESSOR);
        prof.getPerfil().atualizarStatusValidacaoProfessor(StatusValidacaoProfessor.VALIDADO);
        professor = "Bearer " + jwt.gerarToken(usuarios.saveAndFlush(prof));
        var pendente = usuarios.saveAndFlush(new Usuario("Pendente", "pendente@estuda.dev", "hash", TipoPerfil.PROFESSOR));
        professorPendente = "Bearer " + jwt.gerarToken(pendente);
    }

    private MockHttpServletRequestBuilder comoProfessor(MockHttpServletRequestBuilder req) {
        return req.header("Authorization", professor);
    }

    private MockHttpServletRequestBuilder logado(MockHttpServletRequestBuilder req) {
        return req.header("Authorization", estudante);
    }

    private MockHttpServletRequestBuilder verificar(Long id, String corpo) {
        return post("/api/v1/questoes/" + id + "/verificacao").contentType(MediaType.APPLICATION_JSON).content(corpo);
    }

    @Test
    @DisplayName("Visitante recebe 401 em questões, prática e verificação (RN-037, CT-029, CT-030)")
    void visitanteNaoAcessaAtividades() throws Exception {
        mvc.perform(get("/api/v1/aulas/" + aula.getId() + "/questoes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/disciplinas/" + disciplina.getId() + "/pratica")).andExpect(status().isUnauthorized());
        mvc.perform(verificar(fixa.getId(), "{\"alternativa\":\"B\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Aula publicada: questões fixas publicadas, na ordem e sem gabarito nem explicação (RN-022, RN-026)")
    void questoesDaAula() throws Exception {
        String corpo = mvc.perform(logado(get("/api/v1/aulas/" + aula.getId() + "/questoes")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].formato").value("MULTIPLA_ESCOLHA"))
            .andExpect(jsonPath("$[0].estrutura.alternativas", hasSize(3)))
            .andExpect(jsonPath("$[1].formato").value("VERDADEIRO_FALSO"))
            .andReturn().getResponse().getContentAsString();
        assertThat(corpo).doesNotContain("correta", "\"resposta\"", "explicacao", "Some as unidades");

        mvc.perform(logado(get("/api/v1/aulas/" + rascunho.getId() + "/questoes")))
            .andExpect(status().isNotFound()).andExpect(jsonPath("$.mensagem").value("Aula não encontrada."));
        mvc.perform(logado(get("/api/v1/aulas/999999/questoes"))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Prática: sorteio sem repetição, só publicadas, banco menor devolve todas (RN-022)")
    void pratica() throws Exception {
        String url = "/api/v1/disciplinas/" + disciplina.getId() + "/pratica";
        mvc.perform(logado(get(url).param("quantidade", "2"))).andExpect(jsonPath("$", hasSize(2)));
        String todas = mvc.perform(logado(get(url))).andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(3))).andReturn().getResponse().getContentAsString();
        List<Integer> ids = JsonPath.read(todas, "$[*].id");
        assertThat(new HashSet<>(ids)).hasSize(3);
        assertThat(todas).doesNotContain("rascunho");

        mvc.perform(logado(get(url).param("quantidade", "21")))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").value("A quantidade deve ser de 1 a 20."));
        mvc.perform(logado(get("/api/v1/disciplinas/999999/pratica"))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Verificação do professor: certo e errado, gabarito e explicação só no resultado (RN-025, RN-026, RN-039)")
    void verificacao() throws Exception {
        mvc.perform(comoProfessor(verificar(fixa.getId(), "{\"alternativa\":\"B\"}")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.correta").value(true))
            .andExpect(jsonPath("$.nota").value(1))
            .andExpect(jsonPath("$.explicacao").value("Some as unidades."));
        mvc.perform(comoProfessor(verificar(fixa.getId(), "{\"alternativa\":\"A\",\"nota\":1}")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.correta").value(false))
            .andExpect(jsonPath("$.acertos").value(0))
            .andExpect(jsonPath("$.campos.alternativa").value(false))
            .andExpect(jsonPath("$.gabarito.alternativa").value("B"));
        mvc.perform(comoProfessor(verificar(fixa.getId(), "{}"))).andExpect(jsonPath("$.correta").value(false));
    }

    @Test
    @DisplayName("Não verifica questão inexistente, em rascunho ou de aula em rascunho; corpo inválido = 400")
    void verificacaoRecusada() throws Exception {
        var naoPublicada = questoes.findAll().stream().filter(q -> q.getEnunciado().equals("Ainda em edição.")).findFirst().orElseThrow();
        var deRascunho = questoes.findAll().stream().filter(q -> q.getAula() == rascunho).findFirst().orElseThrow();
        for (Long id : List.of(999999L, naoPublicada.getId(), deRascunho.getId())) {
            mvc.perform(comoProfessor(verificar(id, "{\"resposta\":true}")))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.mensagem").value("Questão não encontrada."));
        }
        mvc.perform(comoProfessor(verificar(fixa.getId(), "{\"alternativa\":\"ABCDEF\"}"))).andExpect(status().isBadRequest());
        mvc.perform(comoProfessor(verificar(fixa.getId(), "{\"opcoesMarcadas\":[null]}"))).andExpect(status().isBadRequest());
        mvc.perform(comoProfessor(verificar(fixa.getId(), "não é json"))).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Verificação avulsa só de professor, pendente ou validado (RN-039); estudante → 403 (D7)")
    void verificacaoAvulsaSoDeProfessor() throws Exception {
        mvc.perform(logado(verificar(fixa.getId(), "{\"alternativa\":\"B\"}")))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.mensagem").value("Estudantes verificam respostas dentro de uma tentativa (/api/v1/tentativas)."));
        mvc.perform(verificar(fixa.getId(), "{\"alternativa\":\"B\"}").header("Authorization", professorPendente))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.correta").value(true));
    }
}
