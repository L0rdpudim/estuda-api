package br.com.estuda.apoioestudos.administracao.dto;

public record TokenAdministrativoResponse(String token, String tipo, long expiraEmSegundos) {
}
