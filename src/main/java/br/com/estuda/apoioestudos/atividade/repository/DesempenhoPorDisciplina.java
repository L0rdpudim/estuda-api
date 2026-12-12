package br.com.estuda.apoioestudos.atividade.repository;

import java.math.BigDecimal;

/** Questões apresentadas e soma das notas por disciplina, para o ENEM (a prova completa mistura disciplinas). */
public interface DesempenhoPorDisciplina {

    Long getId();

    String getNome();

    long getQuestoes();

    BigDecimal getSoma();
}
