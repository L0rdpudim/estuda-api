package br.com.estuda.apoioestudos.validacao.service;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;

/**
 * Cifra híbrida dos documentos docentes (R3). Cada arquivo ganha uma chave AES-256 própria (GCM, que
 * também detecta adulteração); essa chave é cifrada com a chave pública RSA. A instância pública só
 * tem a chave pública: cifra, mas não abre. Só a administrativa tem a privada ({@link #podeDecifrar()}).
 * O hash do arquivo original entra como dado autenticado: abrir confere que é o mesmo arquivo enviado.
 */
public final class CifraDeDocumentos {

    /** Resultado gravado no banco: chave AES cifrada com RSA e IV + texto cifrado. */
    public record Cifrado(byte[] chave, byte[] conteudo) {}

    private static final String RSA = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final OAEPParameterSpec OAEP =
        new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);
    private static final int IV = 12;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final PublicKey publica;
    private final PrivateKey privada;

    private CifraDeDocumentos(PublicKey publica, PrivateKey privada) {
        this.publica = publica;
        this.privada = privada;
    }

    /** Instância pública: só cifra. */
    public static CifraDeDocumentos daChavePublica(String chave) {
        try {
            return new CifraDeDocumentos(KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(decodificar(chave))), null);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("Chave pública de documentos inválida (X.509, RSA).", e);
        }
    }

    /** Instância administrativa: a chave pública sai da própria chave privada. */
    public static CifraDeDocumentos daChavePrivada(String chave) {
        try {
            var fabrica = KeyFactory.getInstance("RSA");
            var privada = (RSAPrivateCrtKey) fabrica.generatePrivate(new PKCS8EncodedKeySpec(decodificar(chave)));
            var publica = fabrica.generatePublic(new RSAPublicKeySpec(privada.getModulus(), privada.getPublicExponent()));
            return new CifraDeDocumentos(publica, privada);
        } catch (GeneralSecurityException | IllegalArgumentException | ClassCastException e) {
            throw new IllegalStateException("Chave privada de documentos inválida (PKCS#8, RSA).", e);
        }
    }

    /** Par descartável, para desenvolvimento sem chaves configuradas: nada cifrado sobrevive ao reinício. */
    public static CifraDeDocumentos temporaria() {
        try {
            var gerador = KeyPairGenerator.getInstance("RSA");
            gerador.initialize(3072);
            var par = gerador.generateKeyPair();
            return new CifraDeDocumentos(par.getPublic(), par.getPrivate());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean podeDecifrar() { return privada != null; }

    public Cifrado cifrar(byte[] arquivo, String hash) {
        try {
            var gerador = KeyGenerator.getInstance("AES");
            gerador.init(256);
            SecretKey chave = gerador.generateKey();
            byte[] iv = new byte[IV];
            ALEATORIO.nextBytes(iv);
            var aes = Cipher.getInstance("AES/GCM/NoPadding");
            aes.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(128, iv));
            aes.updateAAD(hash.getBytes(StandardCharsets.US_ASCII));
            byte[] cifrado = aes.doFinal(arquivo);
            var rsa = Cipher.getInstance(RSA);
            rsa.init(Cipher.ENCRYPT_MODE, publica, OAEP);
            return new Cifrado(rsa.doFinal(chave.getEncoded()),
                ByteBuffer.allocate(IV + cifrado.length).put(iv).put(cifrado).array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao cifrar o documento.", e);
        }
    }

    public byte[] decifrar(Cifrado cifrado, String hash) {
        if (privada == null) {
            throw new IllegalStateException("Esta instância não abre documentos.");
        }
        try {
            var rsa = Cipher.getInstance(RSA);
            rsa.init(Cipher.DECRYPT_MODE, privada, OAEP);
            var chave = new SecretKeySpec(rsa.doFinal(cifrado.chave()), "AES");
            byte[] conteudo = cifrado.conteudo();
            var aes = Cipher.getInstance("AES/GCM/NoPadding");
            aes.init(Cipher.DECRYPT_MODE, chave, new GCMParameterSpec(128, conteudo, 0, IV));
            aes.updateAAD(hash.getBytes(StandardCharsets.US_ASCII));
            return aes.doFinal(conteudo, IV, conteudo.length - IV);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Documento adulterado ou chave errada.", e);
        }
    }

    public static String sha256(byte[] arquivo) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(arquivo));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Aceita Base64 puro ou PEM (cabeçalhos e quebras de linha são ignorados). */
    private static byte[] decodificar(String chave) {
        String base64 = Arrays.stream(chave.strip().split("\\R"))
            .filter(linha -> !linha.startsWith("-----")).reduce("", String::concat).replaceAll("\\s", "");
        return Base64.getDecoder().decode(base64);
    }
}
