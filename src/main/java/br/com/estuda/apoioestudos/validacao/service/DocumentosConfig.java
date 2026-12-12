package br.com.estuda.apoioestudos.validacao.service;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

/**
 * Chaves dos documentos docentes (R3), sempre por variável de ambiente. A pública fica na instância
 * pública; a privada, só na administrativa: se aparecer na pública, a aplicação não sobe.
 */
@Configuration
public class DocumentosConfig {

    @Bean
    CifraDeDocumentos cifraDeDocumentos(Environment ambiente,
        @Value("${app.documentos.chave-publica:}") String publica,
        @Value("${app.documentos.chave-privada:}") String privada) {
        boolean administrativa = ambiente.acceptsProfiles(Profiles.of("admin"));
        if (!administrativa && !privada.isBlank()) {
            throw new IllegalStateException("A chave privada dos documentos só pode ficar na instância administrativa.");
        }
        if (administrativa && !privada.isBlank()) {
            return CifraDeDocumentos.daChavePrivada(privada);
        }
        if (!administrativa && !publica.isBlank()) {
            return CifraDeDocumentos.daChavePublica(publica);
        }
        LoggerFactory.getLogger(DocumentosConfig.class).warn("Sem chave de documentos configurada: usando um par "
            + "temporário. Documentos enviados não poderão ser abertos depois de reiniciar (só para desenvolvimento).");
        return CifraDeDocumentos.temporaria();
    }
}
