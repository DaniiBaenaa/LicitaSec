package com.licitasec.app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

@Service
public class DocumentoService {

    private static final long TAMANO_MAXIMO = 10 * 1024 * 1024;

    private static final byte[] CABECERA_PDF =
        "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final Path directorio;

    public DocumentoService(
        @Value("${app.documentos.directorio}") String ruta
    ) {
        this.directorio = Path.of(ruta)
            .toAbsolutePath()
            .normalize();
    }

    // Informacion del documento almacenado
    public record DocumentoGuardado(
        String nombreOriginal,
        String nombreAlmacenado,
        String tipoMime,
        long tamanoBytes
    ) {}

    // Validar el archivo recibido
    public void validar(MultipartFile archivo) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                "El archivo no puede estar vacio"
            );
        }

        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new IllegalArgumentException(
                "El archivo supera el limite de 10 MB"
            );
        }

        String nombre = archivo.getOriginalFilename();

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El archivo debe tener un nombre"
            );
        }

        if (nombre.length() > 255 ||
            nombre.contains("/") ||
            nombre.contains("\\") ||
            nombre.chars().anyMatch(Character::isISOControl)) {

            throw new IllegalArgumentException(
                "El nombre del archivo no es valido"
            );
        }

        if (!nombre.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException(
                "Solo se permiten documentos PDF"
            );
        }

        // Comprobar la cabecera del archivo
        try (InputStream entrada = archivo.getInputStream()) {

            byte[] cabecera = entrada.readNBytes(
                CABECERA_PDF.length
            );

            if (!Arrays.equals(cabecera, CABECERA_PDF)) {
                throw new IllegalArgumentException(
                    "El contenido no corresponde a un PDF"
                );
            }
        }
    }

    // Guardar un documento en el servidor
    public DocumentoGuardado guardar(
        MultipartFile archivo
    ) throws IOException {

        validar(archivo);

        Files.createDirectories(directorio);

        String nombreAlmacenado =
            UUID.randomUUID().toString() + ".pdf";

        Path destino = resolverRuta(nombreAlmacenado);

        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, destino);
        }

        return new DocumentoGuardado(
            archivo.getOriginalFilename(),
            nombreAlmacenado,
            "application/pdf",
            archivo.getSize()
        );
    }

    // Recuperar un documento almacenado
    public Resource cargar(
        String nombreAlmacenado
    ) throws IOException {

        Path ruta = resolverRuta(nombreAlmacenado);

        if (Files.isSymbolicLink(ruta) ||
            !Files.isRegularFile(ruta) ||
            !Files.isReadable(ruta)) {

            throw new IOException(
                "No se ha encontrado el documento"
            );
        }

        return new UrlResource(ruta.toUri());
    }

    // Eliminar un archivo si falla su registro
    public void eliminar(
        String nombreAlmacenado
    ) throws IOException {

        Path ruta = resolverRuta(nombreAlmacenado);

        Files.deleteIfExists(ruta);
    }

    // Comprobar que la ruta pertenece al directorio permitido
    private Path resolverRuta(String nombreAlmacenado) {

        if (nombreAlmacenado == null ||
            !nombreAlmacenado.matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-" +
                "[0-9a-f]{4}-[0-9a-f]{12}\\.pdf"
            )) {

            throw new IllegalArgumentException(
                "Nombre interno no valido"
            );
        }

        Path ruta = directorio
            .resolve(nombreAlmacenado)
            .normalize();

        if (!ruta.startsWith(directorio)) {
            throw new IllegalArgumentException(
                "Ruta de almacenamiento no permitida"
            );
        }

        return ruta;
    }
}