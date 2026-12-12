package br.com.estuda.apoioestudos.atividade.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import br.com.estuda.apoioestudos.atividade.dto.QuestaoResponse;
import br.com.estuda.apoioestudos.atividade.entity.ProvaEnem;
import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.entity.UsoQuestao;
import br.com.estuda.apoioestudos.atividade.formato.Deslizante;
import br.com.estuda.apoioestudos.atividade.formato.MultiplaEscolha;
import br.com.estuda.apoioestudos.atividade.formato.VerdadeiroFalso;
import br.com.estuda.apoioestudos.conteudo.entity.Aula;
import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;
import br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class QuestaoRepositoryTest {

    @Autowired
    private QuestaoRepository questoes;

    @Autowired
    private ProvaEnemRepository provas;

    @Autowired
    private EtapaEnsinoRepository etapas;

    @Autowired
    private EntityManager em;

    @Autowired
    private JsonMapper json;

    private Aula novaAula() {
        var etapa = new EtapaEnsino("Ensino Médio", 1);
        var aula = etapa.adicionarAnoEscolar("3º ano", 1).adicionarDisciplina("Matemática", 1)
            .adicionarAula("Funções", null, 1);
        etapas.saveAndFlush(etapa);
        return aula;
    }

    @Test
    @DisplayName("Persiste questões de aula, prática e ENEM e devolve ao estudante só a estrutura (RN-022, RN-023, RN-026)")
    void persisteERecarregaSemExporGabarito() throws Exception {
        Aula aula = novaAula();
        var disciplina = aula.getDisciplina();
        var prova = provas.save(new ProvaEnem(2023, "ENEM 2023 – 2º dia"));
        var multipla = new MultiplaEscolha(List.of("1", "2", "3"), "B");
        var deslizante = new Deslizante("Ângulo", BigDecimal.ZERO, new BigDecimal("90"), BigDecimal.ONE, "°",
            new BigDecimal("45"), new BigDecimal("0.5"));
        questoes.saveAll(List.of(
            Questao.deAula(aula, 2, "f(1) para f(x) = 2x?", "Substitua x por 1.", multipla),
            Questao.deAula(aula, 1, "Toda função é uma relação.", null, new VerdadeiroFalso(true)),
            Questao.dePratica(disciplina, "Ajuste o ângulo de alcance máximo.", null, deslizante),
            Questao.doEnem(prova, 1, disciplina, "Questão do ENEM.", null, multipla)
        ));
        em.flush();
        em.clear();

        var daAula = questoes.findByAulaIdAndSituacaoOrderByOrdemAsc(aula.getId(), SituacaoPublicacao.RASCUNHO);
        assertThat(daAula).extracting(Questao::getOrdem).containsExactly(1, 2);
        assertThat(daAula.get(1).definicao()).isEqualTo(multipla);
        var todas = questoes.findAll();
        assertThat(todas).extracting(Questao::getUso)
            .containsExactlyInAnyOrder(UsoQuestao.AULA, UsoQuestao.AULA, UsoQuestao.PRATICA, UsoQuestao.ENEM);
        assertThat(todas).filteredOn(q -> q.getUso() == UsoQuestao.PRATICA).singleElement()
            .extracting(Questao::definicao).isEqualTo(deslizante);
        assertThat(todas).filteredOn(q -> q.getUso() == UsoQuestao.ENEM).singleElement()
            .extracting(q -> q.getProvaEnem().getAno()).isEqualTo(2023);

        String resposta = json.writeValueAsString(QuestaoResponse.de(daAula.get(1)));
        assertThat(json.readTree(resposta).get("estrutura").get("alternativas").size()).isEqualTo(3);
        assertThat(resposta).doesNotContain("correta", "explicacao", "Substitua");
    }

    @Test
    @DisplayName("O banco também recusa questão de aula em formato não permitido e ENEM sem prova")
    void bancoRecusaVinculosInvalidos() {
        Aula aula = novaAula();
        String insert = "INSERT INTO tb_questao (formato, uso, disciplina_id, aula_id, prova_enem_id, ordem,"
            + " enunciado, estrutura, gabarito) VALUES (?1, ?2, ?3, ?4, NULL, ?5, 'x', '{}', '{}')";

        assertThatThrownBy(() -> em.createNativeQuery(insert).setParameter(1, "TABELA").setParameter(2, "AULA")
            .setParameter(3, aula.getDisciplina().getId()).setParameter(4, aula.getId()).setParameter(5, 1)
            .executeUpdate()).hasStackTraceContaining("ck_tb_questao_formato_aula");
    }

    @Test
    @DisplayName("ENEM sem prova é recusado pelo banco (RN-023)")
    void enemSemProvaRecusado() {
        Aula aula = novaAula();
        assertThatThrownBy(() -> em.createNativeQuery("INSERT INTO tb_questao (formato, uso, disciplina_id,"
                + " enunciado, estrutura, gabarito) VALUES ('VERDADEIRO_FALSO', 'ENEM', ?1, 'x', '{}', '{}')")
            .setParameter(1, aula.getDisciplina().getId()).executeUpdate())
            .hasStackTraceContaining("ck_tb_questao_enem");
    }
}
