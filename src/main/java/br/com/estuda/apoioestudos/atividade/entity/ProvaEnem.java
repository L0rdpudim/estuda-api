package br.com.estuda.apoioestudos.atividade.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Prova/ano do ENEM (RN-023, RN-029). Telas e filtros ficam para a #013. */
@Entity
@Table(name = "tb_prova_enem")
public class ProvaEnem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ano", nullable = false)
    private short ano;

    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    protected ProvaEnem() {
    }

    public ProvaEnem(int ano, String nome) {
        if (ano < 1998 || ano > Short.MAX_VALUE) {
            throw new IllegalArgumentException("Ano de prova do ENEM inválido.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da prova é obrigatório.");
        }
        this.ano = (short) ano;
        this.nome = nome.trim();
    }

    public Long getId() {
        return id;
    }

    public int getAno() {
        return ano;
    }

    public String getNome() {
        return nome;
    }
}
