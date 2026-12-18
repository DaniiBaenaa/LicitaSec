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
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/expedientes")
public class ExpedienteController {

    private final JdbcTemplate appJdbc;
    private final AuditService auditService;

    private static final int MAX_RESUMEN = 2000;

    private static final BigDecimal MAX_IMPORTE =
        new BigDecimal("9999999999.99");

    private static final Map<String, Set<String>> TRANSICIONES_VALIDAS =
        Map.of(
            "PRESENTADO", Set.of("EN_EVALUACION"),
            "EN_EVALUACION", Set.of("ADJUDICADO", "DENEGADO"),
            "ADJUDICADO", Set.of(),
            "DENEGADO", Set.of()
        );

    public ExpedienteController(
        @Qualifier("appJdbcTemplate") JdbcTemplate appJdbc,
        AuditService auditService
    ) {
        this.appJdbc = appJdbc;
        this.auditService = auditService;
    }

    public record CrearExpedienteRequest(
        Integer convocatoriaId,
        String resumen,
        BigDecimal importeOfertado
    ) {}

    public record CambioEstadoRequest(String estado) {}

    // Presentar un expediente
    @PostMapping
    public ResponseEntity<?> crear(
        @RequestBody CrearExpedienteRequest req,
        Authentication auth
    ) {
        Integer empresaId = (Integer) auth.getCredentials();

        if (req.convocatoriaId() == null ||
            req.convocatoriaId() <= 0) {

            return error(
                HttpStatus.BAD_REQUEST,
                "La convocatoria no es válida."
            );
        }

        if (req.resumen() == null || req.resumen().isBlank()) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El resumen de la propuesta es obligatorio."
            );
        }

        if (req.resumen().length() > MAX_RESUMEN) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El resumen no puede superar los 2000 caracteres."
            );
        }

        BigDecimal importe = req.importeOfertado();

        if (importe == null || importe.signum() <= 0) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El importe debe ser superior a cero."
            );
        }

        if (importe.compareTo(MAX_IMPORTE) > 0) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El importe supera el máximo permitido."
            );
        }

        if (importe.stripTrailingZeros().scale() > 2) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El importe solo puede tener dos decimales."
            );
        }

        // Consultar la convocatoria
        String sqlConvocatoria = """
            SELECT id, estado, presupuesto_max,
                   fecha_limite >
                   (CURRENT_TIMESTAMP AT TIME ZONE 'Europe/Madrid')
                   AS vigente
            FROM convocatorias
            WHERE id = ?
            """;

        var convocatorias = appJdbc.queryForList(
            sqlConvocatoria,
            req.convocatoriaId()
        );

        if (convocatorias.isEmpty()) {
            return error(
                HttpStatus.NOT_FOUND,
                "La convocatoria no existe."
            );
        }

        var convocatoria = convocatorias.get(0);

        if (!"ABIERTA".equals(convocatoria.get("estado"))) {
            return error(
                HttpStatus.BAD_REQUEST,
                "La convocatoria no está abierta."
            );
        }

        if (!Boolean.TRUE.equals(convocatoria.get("vigente"))) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El plazo de presentación ha finalizado."
            );
        }

        BigDecimal presupuestoMax =
            (BigDecimal) convocatoria.get("presupuesto_max");

        if (importe.compareTo(presupuestoMax) > 0) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El importe supera el presupuesto máximo."
            );
        }

        // Volver a comprobar las condiciones al insertar
        String sqlInsert = """
            INSERT INTO expedientes (
                convocatoria_id,
                empresa_id,
                resumen,
                importe_ofertado,
                estado
            )
            SELECT id, ?, ?, ?, 'PRESENTADO'
            FROM convocatorias
            WHERE id = ?
              AND estado = 'ABIERTA'
              AND fecha_limite >
                  (CURRENT_TIMESTAMP AT TIME ZONE 'Europe/Madrid')
              AND presupuesto_max >= ?
            RETURNING id
            """;

        List<Integer> ids = appJdbc.queryForList(
            sqlInsert,
            Integer.class,
            empresaId,
            req.resumen().strip(),
            importe,
            req.convocatoriaId(),
            importe
        );

        if (ids.isEmpty()) {
            return error(
                HttpStatus.CONFLICT,
                "Las condiciones de la convocatoria han cambiado."
            );
        }

        Integer expedienteId = ids.get(0);

        // Registrar el ID real del expediente creado
        auditService.registrar(
            "CREAR_EXPEDIENTE",
            "OK",
            String.valueOf(empresaId),
            String.valueOf(expedienteId)
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of(
                "id", expedienteId,
                "message", "Expediente presentado correctamente."
            ));
    }

    // Consultar únicamente los expedientes del cliente
    @GetMapping("/mios")
    public List<Map<String, Object>> listarMios(
        Authentication auth
    ) {
        Integer empresaId = (Integer) auth.getCredentials();

        return appJdbc.queryForList(
            """
            SELECT id, convocatoria_id, empresa_id, gestor_id,
                   resumen, importe_ofertado, estado, fecha_creacion
            FROM expedientes
            WHERE empresa_id = ?
            ORDER BY id DESC
            """,
            empresaId
        );
    }

    // Consultar los expedientes desde gestión o administración
    @GetMapping
    public List<Map<String, Object>> listarTodos() {
        return appJdbc.queryForList(
            """
            SELECT id, convocatoria_id, empresa_id, gestor_id,
                   resumen, importe_ofertado, estado, fecha_creacion
            FROM expedientes
            ORDER BY id DESC
            """
        );
    }

    // Modificar el estado de un expediente
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(
        @PathVariable Integer id,
        @RequestBody CambioEstadoRequest req,
        Authentication auth
    ) {
        Integer gestorId = (Integer) auth.getCredentials();

        if (id <= 0) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El identificador del expediente no es válido."
            );
        }

        if (req.estado() == null || req.estado().isBlank()) {
            return error(
                HttpStatus.BAD_REQUEST,
                "El estado es obligatorio."
            );
        }

        String nuevoEstado = req.estado()
            .strip()
            .toUpperCase(Locale.ROOT);

        var rows = appJdbc.queryForList(
            """
            SELECT estado, gestor_id
            FROM expedientes
            WHERE id = ?
            """,
            id
        );

        if (rows.isEmpty()) {
            return error(
                HttpStatus.NOT_FOUND,
                "El expediente no existe."
            );
        }

        var expediente = rows.get(0);

        String estadoActual =
            (String) expediente.get("estado");

        Integer gestorAsignado =
            (Integer) expediente.get("gestor_id");

        // Comprobar el permiso sobre el expediente
        if (gestorAsignado != null &&
            !gestorAsignado.equals(gestorId)) {

            auditService.registrar(
                "CAMBIO_ESTADO",
                "DENIED",
                String.valueOf(gestorId),
                String.valueOf(id)
            );

            return error(
                HttpStatus.FORBIDDEN,
                "El expediente pertenece a otro gestor."
            );
        }

        // Validar la transición solicitada
        if (!TRANSICIONES_VALIDAS
                .getOrDefault(estadoActual, Set.of())
                .contains(nuevoEstado)) {

            auditService.registrar(
                "CAMBIO_ESTADO",
                "DENIED",
                String.valueOf(gestorId),
                String.valueOf(id)
            );

            return error(
                HttpStatus.BAD_REQUEST,
                "La transición de estado no está permitida."
            );
        }

        // Evitar sobrescribir modificaciones concurrentes
        int actualizados = appJdbc.update(
            """
            UPDATE expedientes
            SET estado = ?, gestor_id = ?
            WHERE id = ?
              AND estado = ?
              AND (gestor_id IS NULL OR gestor_id = ?)
            """,
            nuevoEstado,
            gestorId,
            id,
            estadoActual,
            gestorId
        );

        if (actualizados == 0) {
            auditService.registrar(
                "CAMBIO_ESTADO",
                "CONFLICT",
                String.valueOf(gestorId),
                String.valueOf(id)
            );

            return error(
                HttpStatus.CONFLICT,
                "El expediente ha sido modificado por otro usuario."
            );
        }

        auditService.registrar(
            "CAMBIO_ESTADO_" + nuevoEstado,
            "OK",
            String.valueOf(gestorId),
            String.valueOf(id)
        );

        return ResponseEntity.ok(
            Map.of(
                "id", id,
                "estado", nuevoEstado
            )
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