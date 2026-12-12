package br.com.estuda.apoioestudos.atividade.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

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

/**
 * Histórico e progresso (#012, RN-033 a RN-035, P1 a P9). Cenário da Ana em Química:
 * Densidade feita duas vezes (1 de 2, depois 2 de 2), uma prática de 3 questões toda certa e
 * Misturas iniciada sem finalizar. A aula sem questões não entra na conta (P2).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class HistoricoProgressoControllerTest {

    @Autowired private MockMvc mvc;
    @Autowired private EtapaEnsinoRepository etapas;
    @Autowired private QuestaoRepository questoes;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;

    private Disciplina disciplina;
    private Aula densidade;
    private Aula misturas;
    private Questao primeira;
    private Questao segunda;
    private String ana;
    private String bia;
    private String professor;
    private long t1;
    private long t2;
    private long t3;
    private long t4;

    @BeforeEach
    void preparar() throws Exception {
        var etapa = new EtapaEnsino("Ensino Médio", 1);
        disciplina = etapa.adicionarAnoEscolar("1º ano", 1).adicionarDisciplina("Química", 1);
        densidade = disciplina.adicionarAula("Densidade", null, 1);
        misturas = disciplina.adicionarAula("Misturas", null, 2);
        var semQuestoes = disciplina.adicionarAula("Sem questões", null, 3);
        List.of(densidade, misturas, semQuestoes).forEach(Aula::publicar);
        etapas.saveAndFlush(etapa);
        primeira = Questao.deAula(densidade, 1, "Quanto é 1 + 1?", "Some.", new MultiplaEscolha(List.of("1", "2", "3"), "B"));
        segunda = Questao.deAula(densidade, 2, "A água ferve a 100 °C.", null, new VerdadeiroFalso(true));
        var deMisturas = Questao.deAula(misturas, 1, "Água e óleo se misturam.", null, new VerdadeiroFalso(false));
        List.of(primeira, segunda, deMisturas).forEach(q -> questoes.save(publicada(q)));
        IntStream.rangeClosed(1, 3).forEach(i ->
            questoes.save(publicada(Questao.dePratica(disciplina, "Prática " + i, null, new VerdadeiroFalso(true)))));
        questoes.flush();
        ana = token("Ana", "ana@estuda.dev", TipoPerfil.ESTUDANTE);
        bia = token("Bia", "bia@estuda.dev", TipoPerfil.ESTUDANTE);
        professor = token("Prof", "prof@estuda.dev", TipoPerfil.PROFESSOR);

        t1 = iniciar("{\"tipo\":\"AULA\",\"aulaId\":" + densidade.getId() + "}");
        verificar(t1, primeira.getId(), "{\"alternativa\":\"B\"}");
        finalizar(t1);
        t2 = iniciar("{\"tipo\":\"AULA\",\"aulaId\":" + densidade.getId() + "}");
        verificar(t2, primeira.getId(), "{\"alternativa\":\"B\"}");
        verificar(t2, segunda.getId(), "{\"resposta\":true}");
        finalizar(t2);
        String pratica = enviar("/api/v1/tentativas",
            "{\"tipo\":\"PRATICA\",\"disciplinaId\":" + disciplina.getId() + ",\"quantidade\":3}");
        t3 = ((Number) JsonPath.read(pratica, "$.id")).longValue();
        for (Object id : JsonPath.<List<Object>>read(pratica, "$.questoes[*].id")) {
            verificar(t3, ((Number) id).longValue(), "{\"resposta\":true}");
        }
        finalizar(t3);
        t4 = iniciar("{\"tipo\":\"AULA\",\"aulaId\":" + misturas.getId() + "}");
    }

    private static Questao publicada(Questao questao) {
        questao.publicar();
        return questao;
    }

    private String token(String nome, String email, TipoPerfil tipo) {
        return "Bearer " + jwt.gerarToken(usuarios.saveAndFlush(new Usuario(nome, email, "hash", tipo)));
    }

    private String enviar(String url, String corpo) throws Exception {
        return mvc.perform(post(url).header("Authorization", ana).contentType(MediaType.APPLICATION_JSON).content(corpo))
            .andExpect(status().is2xxSuccessful()).andReturn().getResponse().getContentAsString();
    }

    private long iniciar(String corpo) throws Exception {
        return ((Number) JsonPath.read(enviar("/api/v1/tentativas", corpo), "$.id")).longValue();
    }

    private void verificar(long tentativa, long questao, String corpo) throws Exception {
        enviar("/api/v1/tentativas/" + tentativa + "/questoes/" + questao + "/verificacao", corpo);
    }

    private void finalizar(long tentativa) throws Exception {
        enviar("/api/v1/tentativas/" + tentativa + "/finalizacao", "{}");
    }

    private ResultActions consultar(String url, String token) throws Exception {
        return mvc.perform(token == null ? get(url) : get(url).header("Authorization", token));
    }

    @Test
    @DisplayName("Histórico: mais recente primeiro, aberta como em andamento, filtros e paginação (RN-034, P6)")
    void historico() throws Exception {
        consultar("/api/v1/tentativas", ana)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.itens", hasSize(4)))
            .andExpect(jsonPath("$.totalItens").value(4))
            .andExpect(jsonPath("$.pagina").value(0))
            .andExpect(jsonPath("$.itens[0].id").value(t4))
            .andExpect(jsonPath("$.itens[0].situacao").value("EM_ANDAMENTO"))
            .andExpect(jsonPath("$.itens[0].aula").value("Misturas"))
            .andExpect(jsonPath("$.itens[0].disciplina").value("Química"))
            .andExpect(jsonPath("$.itens[0].nota").value(nullValue()))
            .andExpect(jsonPath("$.itens[3].id").value(t1))
            .andExpect(jsonPath("$.itens[3].situacao").value("FINALIZADA"))
            .andExpect(jsonPath("$.itens[3].nota").value(0.5));
        consultar("/api/v1/tentativas?tipo=PRATICA&disciplinaId=" + disciplina.getId(), ana)
            .andExpect(jsonPath("$.itens", hasSize(1)))
            .andExpect(jsonPath("$.itens[0].id").value(t3))
            .andExpect(jsonPath("$.itens[0].aula").value(nullValue()));
        consultar("/api/v1/tentativas?pagina=1", ana).andExpect(jsonPath("$.itens", hasSize(0)));
        consultar("/api/v1/tentativas?pagina=-1", ana).andExpect(status().isBadRequest());
        consultar("/api/v1/tentativas?tipo=OUTRO", ana).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Detalhe: verificada com resposta, correção e explicação; não verificada sem gabarito (D7, P8)")
    void detalhe() throws Exception {
        consultar("/api/v1/tentativas/" + t1, ana)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("FINALIZADA"))
            .andExpect(jsonPath("$.questoes", hasSize(2)))
            .andExpect(jsonPath("$.questoes[0].id").value(primeira.getId()))
            .andExpect(jsonPath("$.questoes[0].verificada").value(true))
            .andExpect(jsonPath("$.questoes[0].resposta.alternativa").value("B"))
            .andExpect(jsonPath("$.questoes[0].correcao.gabarito").exists())
            .andExpect(jsonPath("$.questoes[0].explicacao").value("Some."))
            .andExpect(jsonPath("$.questoes[1].id").value(segunda.getId()))
            .andExpect(jsonPath("$.questoes[1].verificada").value(false))
            .andExpect(jsonPath("$.questoes[1].estrutura").exists())
            .andExpect(jsonPath("$.questoes[1].correcao").value(nullValue()))
            .andExpect(jsonPath("$.questoes[1].resposta").value(nullValue()));
    }

    @Test
    @DisplayName("Progresso da disciplina: aulas com questões, 1ª tentativa no desempenho, aberta não conta (P1 a P6)")
    void progressoDaDisciplina() throws Exception {
        consultar("/api/v1/progresso/disciplinas/" + disciplina.getId(), ana)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.disciplina.nome").value("Química"))
            .andExpect(jsonPath("$.disciplina.aulasComQuestoes").value(2))
            .andExpect(jsonPath("$.disciplina.aulasConcluidas").value(1))
            .andExpect(jsonPath("$.disciplina.progresso").value(0.5))
            // (1 da 1ª tentativa de Densidade + 3 da prática) ÷ (2 + 3) questões
            .andExpect(jsonPath("$.disciplina.taxaDeAcerto").value(0.8))
            .andExpect(jsonPath("$.disciplina.taxaDeAcertoAulas").value(0.5))
            .andExpect(jsonPath("$.disciplina.taxaDeAcertoPratica").value(1.0))
            .andExpect(jsonPath("$.disciplina.atividadesRealizadas").value(3))
            .andExpect(jsonPath("$.aulas", hasSize(2)))
            .andExpect(jsonPath("$.aulas[0].titulo").value("Densidade"))
            .andExpect(jsonPath("$.aulas[0].situacao").value("CONCLUIDA"))
            .andExpect(jsonPath("$.aulas[0].primeiroResultado").value(0.5))
            .andExpect(jsonPath("$.aulas[0].melhorResultado").value(1.0))
            .andExpect(jsonPath("$.aulas[0].ultimoResultado").value(1.0))
            .andExpect(jsonPath("$.aulas[0].tentativas").value(2))
            .andExpect(jsonPath("$.aulas[1].titulo").value("Misturas"))
            .andExpect(jsonPath("$.aulas[1].situacao").value("EM_ANDAMENTO"))
            .andExpect(jsonPath("$.aulas[1].primeiroResultado").value(nullValue()));
    }

    @Test
    @DisplayName("Progresso geral e estudante sem atividades")
    void progressoGeral() throws Exception {
        consultar("/api/v1/progresso", ana)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.disciplinasEstudadas").value(1))
            .andExpect(jsonPath("$.taxaDeAcerto").value(0.8))
            .andExpect(jsonPath("$.atividadesRealizadas").value(3))
            .andExpect(jsonPath("$.disciplinas[0].id").value(disciplina.getId()))
            .andExpect(jsonPath("$.disciplinas[0].progresso").value(0.5));
        consultar("/api/v1/progresso", bia)
            .andExpect(jsonPath("$.disciplinasEstudadas").value(0))
            .andExpect(jsonPath("$.taxaDeAcerto").value(nullValue()))
            .andExpect(jsonPath("$.disciplinas", hasSize(0)));
        consultar("/api/v1/progresso/disciplinas/" + disciplina.getId(), bia)
            .andExpect(jsonPath("$.disciplina.aulasConcluidas").value(0))
            .andExpect(jsonPath("$.disciplina.progresso").value(0.0))
            .andExpect(jsonPath("$.aulas[0].situacao").value("NAO_INICIADA"));
        consultar("/api/v1/progresso/disciplinas/999999", ana).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Só o próprio estudante: outro recebe 404 e lista vazia; professor 403; visitante 401 (RN-003, RN-037, RN-039)")
    void acesso() throws Exception {
        consultar("/api/v1/tentativas/" + t1, bia).andExpect(status().isNotFound());
        consultar("/api/v1/tentativas", bia).andExpect(jsonPath("$.itens", hasSize(0)));
        for (String url : List.of("/api/v1/tentativas", "/api/v1/tentativas/" + t1, "/api/v1/progresso",
            "/api/v1/progresso/disciplinas/" + disciplina.getId())) {
            consultar(url, professor).andExpect(status().isForbidden());
            consultar(url, null).andExpect(status().isUnauthorized());
        }
    }
}
