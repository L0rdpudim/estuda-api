package br.com.estuda.apoioestudos.validacao.service;

import java.util.Arrays;
import java.util.Optional;

/** Formatos aceitos (R1), reconhecidos pelos primeiros bytes do arquivo, não pela extensão. */
enum TipoArquivo {
    PDF("application/pdf", new byte[] {'%', 'P', 'D', 'F', '-'}),
    JPEG("image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
    PNG("image/png", new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'});

    final String mime;
    private final byte[] assinatura;

    TipoArquivo(String mime, byte[] assinatura) {
        this.mime = mime;
        this.assinatura = assinatura;
    }

    static Optional<TipoArquivo> detectar(byte[] arquivo) {
        return Arrays.stream(values()).filter(tipo -> arquivo.length >= tipo.assinatura.length
            && Arrays.equals(arquivo, 0, tipo.assinatura.length, tipo.assinatura, 0, tipo.assinatura.length))
            .findFirst();
    }
}
