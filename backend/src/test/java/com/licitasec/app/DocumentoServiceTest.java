package com.licitasec.app;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import com.licitasec.app.service.CryptoService;
import com.licitasec.app.service.DocumentoService;

class DocumentoServiceTest {

    private static final String TEST_KEY = Base64.getEncoder()
        .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    @TempDir
    Path tempDir;

    @Test
    void guardaPdfCifradoYLoRecuperaIdentico() throws Exception {
        CryptoService crypto = new CryptoService(TEST_KEY);
        DocumentoService service = new DocumentoService(tempDir.toString(), crypto);

        byte[] contenidoOriginal = "%PDF-1.4\nContenido secreto LicitaSec".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile archivo = new MockMultipartFile(
            "archivo",
            "oferta.pdf",
            "application/pdf",
            contenidoOriginal
        );

        DocumentoService.DocumentoGuardado guardado = service.guardar(archivo);
        Path rutaEnDisco = tempDir.resolve(guardado.nombreAlmacenado());
        byte[] bytesEnDisco = Files.readAllBytes(rutaEnDisco);

        assertFalse(Arrays.equals(contenidoOriginal, bytesEnDisco));

        Resource descargado = service.cargar(guardado.nombreAlmacenado());
        assertArrayEquals(contenidoOriginal, descargado.getInputStream().readAllBytes());
    }

    @Test
    void archivoManipuladoEnDiscoFallaAlCargar() throws Exception {
        CryptoService crypto = new CryptoService(TEST_KEY);
        DocumentoService service = new DocumentoService(tempDir.toString(), crypto);

        byte[] contenidoOriginal = "%PDF-1.4\nDocumento original".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile archivo = new MockMultipartFile(
            "archivo",
            "propuesta.pdf",
            "application/pdf",
            contenidoOriginal
        );

        DocumentoService.DocumentoGuardado guardado = service.guardar(archivo);
        Path rutaEnDisco = tempDir.resolve(guardado.nombreAlmacenado());
        byte[] bytesEnDisco = Files.readAllBytes(rutaEnDisco);
        bytesEnDisco[bytesEnDisco.length - 1] ^= 0x01;
        Files.write(rutaEnDisco, bytesEnDisco);

        assertThrows(SecurityException.class, () -> service.cargar(guardado.nombreAlmacenado()));
    }

    @Test
    void rechazaArchivoNoPdfONombreInvalido() {
        CryptoService crypto = new CryptoService(TEST_KEY);
        DocumentoService service = new DocumentoService(tempDir.toString(), crypto);

        MockMultipartFile falsoPdf = new MockMultipartFile(
            "archivo",
            "malicioso.txt",
            "text/plain",
            "no soy un pdf".getBytes(StandardCharsets.UTF_8)
        );
        assertThrows(IllegalArgumentException.class, () -> service.guardar(falsoPdf));

        MockMultipartFile pathTraversal = new MockMultipartFile(
            "archivo",
            "../hack.pdf",
            "application/pdf",
            "%PDF-1.4 prueba".getBytes(StandardCharsets.UTF_8)
        );
        assertThrows(IllegalArgumentException.class, () -> service.guardar(pathTraversal));
    }

    @Test
    void eliminarBorraArchivoCorrectamente() throws Exception {
        CryptoService crypto = new CryptoService(TEST_KEY);
        DocumentoService service = new DocumentoService(tempDir.toString(), crypto);

        MockMultipartFile archivo = new MockMultipartFile(
            "archivo",
            "temporal.pdf",
            "application/pdf",
            "%PDF-1.4 temporal".getBytes(StandardCharsets.UTF_8)
        );

        DocumentoService.DocumentoGuardado guardado = service.guardar(archivo);
        Path rutaEnDisco = tempDir.resolve(guardado.nombreAlmacenado());
        assertTrue(Files.exists(rutaEnDisco));

        service.eliminar(guardado.nombreAlmacenado());
        assertFalse(Files.exists(rutaEnDisco));
    }
}