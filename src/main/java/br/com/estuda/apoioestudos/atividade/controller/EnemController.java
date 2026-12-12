package br.com.estuda.apoioestudos.atividade.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.estuda.apoioestudos.atividade.dto.DisciplinaEnemResponse;
import br.com.estuda.apoioestudos.atividade.dto.ProvaEnemResponse;
import br.com.estuda.apoioestudos.atividade.dto.QuestaoResponse;
import br.com.estuda.apoioestudos.atividade.service.EnemService;

/**
 * Seção do ENEM (RN-029 a RN-031). Exige login, como as demais atividades (RN-037). Mostra as
 * questões sem gabarito; para responder, o estudante inicia uma tentativa do tipo ENEM.
 */
@RestController
@Profile("!admin")
@RequestMapping("/api/v1/enem")
public class EnemController {

    private final EnemService enem;

    public EnemController(EnemService enem) {
        this.enem = enem;
    }

    @GetMapping("/provas")
    public List<ProvaEnemResponse> provas() {
        return enem.provas();
    }

    /** Prova completa na ordem dos números; com {@code ?disciplinaId=}, só as questões daquela disciplina. */
    @GetMapping("/provas/{provaId}/questoes")
    public List<QuestaoResponse> questoesDaProva(@PathVariable Long provaId,
        @RequestParam(required = false) Long disciplinaId) {
        return enem.questoesDaProva(provaId, disciplinaId);
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaEnemResponse> disciplinas() {
        return enem.disciplinas();
    }

    @GetMapping("/disciplinas/{disciplinaId}/questoes")
    public List<QuestaoResponse> sortearDaDisciplina(@PathVariable Long disciplinaId,
        @RequestParam(defaultValue = "10") int quantidade) {
        return enem.sortearDaDisciplina(disciplinaId, quantidade);
    }
}
