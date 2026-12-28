package com.licitasec.app.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentoService {

    private static final long TAMANO_MAXIMO = 10 * 1024 * 1024;
    private static final byte[] CABECERA_PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final Path directorio;
    private final CryptoService cryptoService;

    public DocumentoService(
        @Value("${app.documentos.directorio}") String ruta,
        CryptoService cryptoService
    ) {
        this.directorio = Path.of(ruta)
            .toAbsolutePath()
            .normalize();
        this.cryptoService = cryptoService;
    }

    public record DocumentoGuardado(
        String nombreOriginal,
        String nombreAlmacenado,
        String tipoMime,
        long tamanoBytes
    ) {}

    public void validar(MultipartFile archivo) throws IOException {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo no puede estar vacio");
        }

        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("El archivo supera el limite de 10 MB");
        }

        String nombre = archivo.getOriginalFilename();

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El archivo debe tener un nombre");
        }

        if (nombre.length() > 255 ||
            nombre.contains("/") ||
            nombre.contains("\\") ||
            nombre.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("El nombre del archivo no es valido");
        }

        if (!nombre.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Solo se permiten documentos PDF");
        }

        try (InputStream entrada = archivo.getInputStream()) {
            byte[] cabecera = entrada.readNBytes(CABECERA_PDF.length);
            if (!Arrays.equals(cabecera, CABECERA_PDF)) {
                throw new IllegalArgumentException("El contenido no corresponde a un PDF");
            }
        }
    }

    public DocumentoGuardado guardar(MultipartFile archivo) throws IOException {
        validar(archivo);

        Files.createDirectories(directorio);

        String nombreAlmacenado = UUID.randomUUID().toString() + ".pdf";
        Path destino = resolverRuta(nombreAlmacenado);

        byte[] datosEnClaro = archivo.getBytes();
        byte[] datosCifrados = cryptoService.cifrar(datosEnClaro);

        Files.write(destino, datosCifrados);

        return new DocumentoGuardado(
            archivo.getOriginalFilename(),
            nombreAlmacenado,
            "application/pdf",
            archivo.getSize()
        );
    }

    public Resource cargar(String nombreAlmacenado) throws IOException {
        Path ruta = resolverRuta(nombreAlmacenado);

        if (Files.isSymbolicLink(ruta) ||
            !Files.isRegularFile(ruta) ||
            !Files.isReadable(ruta)) {
            throw new IOException("No se ha encontrado el documento");
        }

        byte[] datosCifrados = Files.readAllBytes(ruta);
        byte[] datosEnClaro = cryptoService.descifrar(datosCifrados);

        return new ByteArrayResource(datosEnClaro);
    }

    public void eliminar(String nombreAlmacenado) throws IOException {
        Path ruta = resolverRuta(nombreAlmacenado);
        Files.deleteIfExists(ruta);
    }

    private Path resolverRuta(String nombreAlmacenado) {
        if (nombreAlmacenado == null ||
            !nombreAlmacenado.matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.pdf"
            )) {
            throw new IllegalArgumentException("Nombre interno no valido");
        }

        Path ruta = directorio
            .resolve(nombreAlmacenado)
            .normalize();

        if (!ruta.startsWith(directorio)) {
            throw new IllegalArgumentException("Ruta de almacenamiento no permitida");
        }

        return ruta;
    }
}