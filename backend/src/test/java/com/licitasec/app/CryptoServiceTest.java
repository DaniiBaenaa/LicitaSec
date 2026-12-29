package com.licitasec.app;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.licitasec.app.service.CryptoService;

class CryptoServiceTest {
    private static final String TEST_KEY = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    @Test
    void roundTripCifraYDescifraCorrectamente() {
        CryptoService crypto = new CryptoService(TEST_KEY);
        byte[] original = "%PDF-1.4 contenido de prueba LicitaSec".getBytes(StandardCharsets.UTF_8);

        byte[] cifrado = crypto.cifrar(original);
        byte[] descifrado = crypto.descifrar(cifrado);

        assertFalse(java.util.Arrays.equals(original, cifrado));
        assertArrayEquals(original, descifrado);
    }

    @Test
    void dosCifradosDelMismoContenidoUsanIvDistinto() {
        CryptoService crypto = new CryptoService(TEST_KEY);
        byte[] original = "%PDF-1.4 mismo contenido".getBytes(StandardCharsets.UTF_8);

        byte[] c1 = crypto.cifrar(original);
        byte[] c2 = crypto.cifrar(original);

        assertFalse(java.util.Arrays.equals(c1, c2));
    }

    @Test
    void alterarCiphertextOTagLanzaExcepcion() {
        CryptoService crypto = new CryptoService(TEST_KEY);
        byte[] original = "%PDF-1.4 documento integro".getBytes(StandardCharsets.UTF_8);

        byte[] cifrado = crypto.cifrar(original);
        cifrado[cifrado.length - 1] ^= 0x01;

        assertThrows(SecurityException.class, () -> crypto.descifrar(cifrado));
    }

    @Test
    void claveAusenteOInvalidaFallaAlArrancar() {
        assertThrows(IllegalStateException.class, () -> new CryptoService(""));
        assertThrows(IllegalStateException.class, () -> new CryptoService("clave-invalida"));
    }
}
