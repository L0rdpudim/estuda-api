package br.com.estuda.apoioestudos.atividade.dto;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import br.com.estuda.apoioestudos.atividade.formato.Resposta;

/**
 * Resposta como o frontend envia, sem nota nem tratamento (RN-026). Cada formato usa um campo:
 * {@code alternativa} ("B"), {@code resposta} (true/false), {@code campos} (tabela e deslizante,
 * texto como foi digitado) ou {@code opcoesMarcadas} (posições, a partir de 1).
 */
public record RespostaRequest(
    @Size(max = 5) String alternativa,
    Boolean resposta,
    @Size(max = 300) Map<@Size(max = 30) String, @Size(max = 100) String> campos,
    @Size(max = 10) List<@NotNull Integer> opcoesMarcadas
) {

    public Resposta paraDominio() {
        return new Resposta(alternativa, resposta, campos, opcoesMarcadas);
    }
}
