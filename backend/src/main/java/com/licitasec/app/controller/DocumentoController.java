package com.licitasec.app.controller;

import com.licitasec.app.service.AuditService;
import com.licitasec.app.service.DocumentoService;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DocumentoController {

    private final JdbcTemplate appJdbc;
    private final DocumentoService documentoService;
    private final AuditService auditService;

    public DocumentoController(
        @Qualifier("appJdbcTemplate") JdbcTemplate appJdbc,
        DocumentoService documentoService,
        AuditService auditService
    ) {
        this.appJdbc = appJdbc;
        this.documentoService = documentoService;
        this.auditService = auditService;
    }

    // Subir un documento a un expediente
    @PostMapping(
        value = "/expedientes/{id}/documentos",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> subir(
        @PathVariable Integer id,
        @RequestParam("archivo") MultipartFile archivo,
        Authentication auth
    ) {
        Integer usuarioId = (Integer) auth.getCredentials();

        if (id <= 0) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El identificador no es válido."
            );
        }

        if (!tieneRol(auth, "CLIENTE") ||
            !puedeAcceder(id, auth)) {

            registrar(
                "SUBIR_DOCUMENTO",
                "DENIED",
                usuarioId,
                id
            );

            return error(
                HttpStatus.FORBIDDEN,
                "No tienes permiso para subir documentos."
            );
        }

        DocumentoService.DocumentoGuardado documento;

        try {
            documento = documentoService.guardar(archivo);

        } catch (IllegalArgumentException ex) {

            registrar(
                "SUBIR_DOCUMENTO",
                "DENIED",
                usuarioId,
                id
            );

            return error(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
            );

        } catch (IOException ex) {

            registrar(
                "SUBIR_DOCUMENTO",
                "ERROR",
                usuarioId,
                id
            );

            return error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se ha podido almacenar el documento."
            );
        }

        Integer documentoId;

        try {
            documentoId = appJdbc.queryForObject(
                """
                INSERT INTO documentos (
                    expediente_id,
                    usuario_id,
                    nombre_original,
                    nombre_almacenado,
                    tipo_mime,
                    tamano_bytes
                )
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """,
                Integer.class,
                id,
                usuarioId,
                documento.nombreOriginal(),
                documento.nombreAlmacenado(),
                documento.tipoMime(),
                documento.tamanoBytes()
            );

        } catch (RuntimeException ex) {

            // Eliminar el archivo si falla su registro
            try {
                documentoService.eliminar(
                    documento.nombreAlmacenado()
                );
            } catch (IOException ignored) {
                // No mostrar rutas internas al usuario
            }

            registrar(
                "SUBIR_DOCUMENTO",
                "ERROR",
                usuarioId,
                id
            );

            return error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se ha podido registrar el documento."
            );
        }

        registrar(
            "SUBIR_DOCUMENTO",
            "OK",
            usuarioId,
            documentoId
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of(
                "id", documentoId,
                "nombre", documento.nombreOriginal(),
                "message", "Documento subido correctamente."
            ));
    }

    // Listar los documentos de un expediente
    @GetMapping("/expedientes/{id}/documentos")
    public ResponseEntity<?> listar(
        @PathVariable Integer id,
        Authentication auth
    ) {
        Integer usuarioId = (Integer) auth.getCredentials();

        if (!puedeAcceder(id, auth)) {

            registrar(
                "LISTAR_DOCUMENTOS",
                "DENIED",
                usuarioId,
                id
            );

            return error(
                HttpStatus.FORBIDDEN,
                "No tienes permiso para consultar estos documentos."
            );
        }

        List<Map<String, Object>> documentos =
            appJdbc.queryForList(
                """
                SELECT id,
                       expediente_id,
                       usuario_id,
                       nombre_original,
                       tipo_mime,
                       tamano_bytes,
                       fecha_subida
                FROM documentos
                WHERE expediente_id = ?
                ORDER BY fecha_subida DESC, id DESC
                """,
                id
            );

        registrar(
            "LISTAR_DOCUMENTOS",
            "OK",
            usuarioId,
            id
        );

        return ResponseEntity.ok(documentos);
    }

    // Descargar un documento
    @GetMapping("/documentos/{id}/descarga")
    public ResponseEntity<?> descargar(
        @PathVariable Integer id,
        Authentication auth
    ) {
        Integer usuarioId = (Integer) auth.getCredentials();

        var documentos = appJdbc.queryForList(
            """
            SELECT expediente_id,
                   nombre_original,
                   nombre_almacenado,
                   tipo_mime
            FROM documentos
            WHERE id = ?
            """,
            id
        );

        if (documentos.isEmpty()) {

            registrar(
                "DESCARGAR_DOCUMENTO",
                "DENIED",
                usuarioId,
                id
            );

            return error(
                HttpStatus.NOT_FOUND,
                "El documento no está disponible."
            );
        }

        var documento = documentos.get(0);

        Integer expedienteId =
            (Integer) documento.get("expediente_id");

        if (!puedeAcceder(expedienteId, auth)) {

            registrar(
                "DESCARGAR_DOCUMENTO",
                "DENIED",
                usuarioId,
                id
            );

            return error(
                HttpStatus.NOT_FOUND,
                "El documento no está disponible."
            );
        }

        try {
            Resource recurso;
            try {
                recurso = documentoService.cargar(
                    (String) documento.get("nombre_almacenado")
                );
            } catch (SecurityException ex) {
                registrar(
                    "DESCARGAR_DOCUMENTO",
                    "ERROR",
                    usuarioId,
                    id
                );
                return error(
                    HttpStatus.NOT_FOUND,
                    "El documento no está disponible."
                );
            }

            String nombreOriginal =
                (String) documento.get("nombre_original");

            String disposition = ContentDisposition
                .attachment()
                .filename(
                    nombreOriginal,
                    StandardCharsets.UTF_8
                )
                .build()
                .toString();

            registrar(
                "DESCARGAR_DOCUMENTO",
                "OK",
                usuarioId,
                id
            );

            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    disposition
                )
                .header(
                    "X-Content-Type-Options",
                    "nosniff"
                )
                .header(
                    HttpHeaders.CACHE_CONTROL,
                    "no-store"
                )
                .body(recurso);

        } catch (IOException | IllegalArgumentException ex) {

            registrar(
                "DESCARGAR_DOCUMENTO",
                "ERROR",
                usuarioId,
                id
            );

            return error(
                HttpStatus.NOT_FOUND,
                "El documento no está disponible."
            );
        }
    }

    // Comprobar el acceso al expediente
    private boolean puedeAcceder(
        Integer expedienteId,
        Authentication auth
    ) {
        Integer usuarioId = (Integer) auth.getCredentials();

        var expedientes = appJdbc.queryForList(
            """
            SELECT empresa_id, gestor_id
            FROM expedientes
            WHERE id = ?
            """,
            expedienteId
        );

        if (expedientes.isEmpty()) {
            return false;
        }

        var expediente = expedientes.get(0);

        Integer empresaId =
            (Integer) expediente.get("empresa_id");

        Integer gestorId =
            (Integer) expediente.get("gestor_id");

        if (tieneRol(auth, "ADMIN")) {
            return true;
        }

        if (tieneRol(auth, "CLIENTE")) {
            return usuarioId.equals(empresaId);
        }

        if (tieneRol(auth, "GESTOR")) {
            return gestorId == null ||
                usuarioId.equals(gestorId);
        }

        return false;
    }

    // Comprobar el rol del usuario autenticado
    private boolean tieneRol(
        Authentication auth,
        String rol
    ) {
        return auth.getAuthorities()
            .stream()
            .anyMatch(
                autoridad -> autoridad.getAuthority()
                    .equals("ROLE_" + rol)
            );
    }

    // Registrar operaciones en auditoría
    private void registrar(
        String accion,
        String resultado,
        Integer usuarioId,
        Integer recursoId
    ) {
        auditService.registrar(
            accion,
            resultado,
            String.valueOf(usuarioId),
            String.valueOf(recursoId)
        );
    }

    // Respuesta común para errores controlados
    private ResponseEntity<Map<String, String>> error(
        HttpStatus status,
        String mensaje
    ) {
        return ResponseEntity.status(status)
            .body(Map.of("error", mensaje));
    }
}
