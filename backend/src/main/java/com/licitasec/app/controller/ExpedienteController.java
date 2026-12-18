package com.licitasec.app.controller;

import com.licitasec.app.service.AuditService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/expedientes")
public class ExpedienteController {

    private final JdbcTemplate appJdbc;
    private final AuditService auditService;

    private static final Map<String, Set<String>> TRANSICIONES_VALIDAS = Map.of(
        "PRESENTADO", Set.of("EN_EVALUACION"),
        "EN_EVALUACION", Set.of("ADJUDICADO", "DENEGADO"),
        "ADJUDICADO", Set.of(),
        "DENEGADO", Set.of()
    );

    public ExpedienteController(@Qualifier("appJdbcTemplate") JdbcTemplate appJdbc, AuditService auditService) {
        this.appJdbc = appJdbc;
        this.auditService = auditService;
    }

    public record CrearExpedienteRequest(
        Integer convocatoriaId,
        String resumen,
        BigDecimal importeOfertado
    ) {}

    public record CambioEstadoRequest(String estado) {}

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CrearExpedienteRequest req, Authentication auth) {
        Integer empresaId = (Integer) auth.getCredentials();

        appJdbc.update(
            "INSERT INTO expedientes (convocatoria_id, empresa_id, resumen, importe_ofertado, estado) VALUES (?, ?, ?, ?, 'PRESENTADO')",
            req.convocatoriaId(), empresaId, req.resumen(), req.importeOfertado()
        );

        auditService.registrar(
            "CREAR_EXPEDIENTE",
            "OK",
            String.valueOf(empresaId),
            String.valueOf(req.convocatoriaId())
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Expediente presentado"));
    }

    @GetMapping("/mios")
    public List<Map<String, Object>> listarMios(Authentication auth) {
        Integer empresaId = (Integer) auth.getCredentials();

        return appJdbc.queryForList(
            "SELECT * FROM expedientes WHERE empresa_id = ? ORDER BY id DESC",
            empresaId
        );
    }

    @GetMapping
    public List<Map<String, Object>> listarTodos() {
        return appJdbc.queryForList(
            "SELECT * FROM expedientes ORDER BY id DESC"
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(
        @PathVariable Integer id,
        @RequestBody CambioEstadoRequest req,
        Authentication auth
    ) {
        Integer gestorId = (Integer) auth.getCredentials();

        var rows = appJdbc.queryForList(
            "SELECT estado FROM expedientes WHERE id = ?",
            id
        );

        if (rows.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String estadoActual = (String) rows.get(0).get("estado");
        String nuevoEstado = req.estado().toUpperCase();

        if (!TRANSICIONES_VALIDAS
                .getOrDefault(estadoActual, Set.of())
                .contains(nuevoEstado)) {

            auditService.registrar(
                "CAMBIO_ESTADO",
                "DENIED",
                String.valueOf(gestorId),
                String.valueOf(id)
            );

            return ResponseEntity.badRequest().body(
                Map.of("error", "Transición no permitida de "
                    + estadoActual + " a " + nuevoEstado)
            );
        }

        appJdbc.update(
            "UPDATE expedientes SET estado = ?, gestor_id = ? WHERE id = ?",
            nuevoEstado, gestorId, id
        );

        auditService.registrar(
            "CAMBIO_ESTADO_" + nuevoEstado,
            "OK",
            String.valueOf(gestorId),
            String.valueOf(id)
        );

        return ResponseEntity.ok(
            Map.of("id", id, "estado", nuevoEstado)
        );
    }
}