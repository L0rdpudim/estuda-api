package br.com.estuda.apoioestudos.administracao.dto;

import java.time.Instant;

import br.com.estuda.apoioestudos.administracao.entity.AcaoAdministrativa;
import br.com.estuda.apoioestudos.administracao.entity.RegistroAuditoria;

public record RegistroAuditoriaResponse(
    Long id,
    Long responsavelId,
    AcaoAdministrativa acao,
    Long alvoId,
    String detalhe,
    Instant registradoEm
) {
    public static RegistroAuditoriaResponse de(RegistroAuditoria r) {
        return new RegistroAuditoriaResponse(
            r.getId(), r.getResponsavelId(), r.getAcao(), r.getAlvoId(), r.getDetalhe(), r.getRegistradoEm());
    }
}
