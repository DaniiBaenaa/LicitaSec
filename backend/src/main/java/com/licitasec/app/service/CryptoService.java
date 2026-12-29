package com.licitasec.app.service;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CryptoService {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12; 
    private static final int TAG_LENGTH_BITS = 128; 

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public CryptoService(@Value("${app.documentos.encryption-key:}") String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalStateException("Falta configurar la variable de entorno DOCUMENT_ENCRYPTION_KEY");
        }
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(base64Key.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("DOCUMENT_ENCRYPTION_KEY no esta en formato Base64 valido");
        }
        if (decoded.length != 32) {
            throw new IllegalStateException("DOCUMENT_ENCRYPTION_KEY debe tener exactamente 32 bytes (AES-256)");
        }
        this.secretKey = new SecretKeySpec(decoded, ALGORITHM);
    }

    public byte[] cifrar(byte[] datosEnClaro) {
        if (datosEnClaro == null) {
            throw new IllegalArgumentException("Los datos a cifrar no pueden ser nulos");
        }
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] ciphertext = cipher.doFinal(datosEnClaro);

            byte[] resultado = new byte[IV_LENGTH_BYTES + ciphertext.length];
            System.arraycopy(iv, 0, resultado, 0, IV_LENGTH_BYTES);
            System.arraycopy(ciphertext, 0, resultado, IV_LENGTH_BYTES, ciphertext.length);
            return resultado;
        } catch (Exception e) {
            throw new IllegalStateException("Error al cifrar el documento", e);
        }
    }

    public byte[] descifrar(byte[] datosCifrados) {
        if (datosCifrados == null || datosCifrados.length <= IV_LENGTH_BYTES) {
            throw new SecurityException("Formato de archivo cifrado invalido o corrupto");
        }
        try {
            byte[] iv = Arrays.copyOfRange(datosCifrados, 0, IV_LENGTH_BYTES);
            byte[] ciphertext = Arrays.copyOfRange(datosCifrados, IV_LENGTH_BYTES, datosCifrados.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            return cipher.doFinal(ciphertext);
        } catch (Exception e) {
            throw new SecurityException("Fallo de integridad o autenticidad al descifrar el documento");
        }
    }
}