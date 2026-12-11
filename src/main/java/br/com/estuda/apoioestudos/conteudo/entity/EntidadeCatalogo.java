package br.com.estuda.apoioestudos.conteudo.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/** Base das entidades do catálogo: identificador e validações comuns. */
@MappedSuperclass
public abstract class EntidadeCatalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    static String textoObrigatorio(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor.trim();
    }

    static String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    static int validarOrdem(int ordem) {
        if (ordem < 1) {
            throw new IllegalArgumentException("A ordem deve ser maior que zero.");
        }
        return ordem;
    }
}
