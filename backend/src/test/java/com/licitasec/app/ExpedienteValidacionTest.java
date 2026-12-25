package com.licitasec.app;

import com.licitasec.app.controller.ExpedienteController;
import com.licitasec.app.controller.ExpedienteController.CambioEstadoRequest;
import com.licitasec.app.controller.ExpedienteController.CrearExpedienteRequest;
import com.licitasec.app.service.AuditService;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ExpedienteValidacionTest {

    private final JdbcTemplate db = mock(JdbcTemplate.class);

    private final AuditService audit = mock(AuditService.class);

    private final ExpedienteController controller =
        new ExpedienteController(db, audit);

    private final UsernamePasswordAuthenticationToken cliente =
        new UsernamePasswordAuthenticationToken(
            "empresa", 1, List.of()
        );

    private final UsernamePasswordAuthenticationToken gestor =
        new UsernamePasswordAuthenticationToken(
            "tecnico", 2, List.of()
        );

    // Simular la presentación de un expediente
    private int presentar(String resumen, String importe) {

        var solicitud = new CrearExpedienteRequest(
            7,
            resumen,
            new BigDecimal(importe)
        );

        return controller.crear(solicitud, cliente)
            .getStatusCode()
            .value();
    }

    // Simular una convocatoria
    private void convocatoria(String estado, boolean vigente) {

        Map<String, Object> fila = Map.of(
            "estado", estado,
            "vigente", vigente,
            "presupuesto_max", new BigDecimal("45000.00")
        );

        when(db.queryForList(
            contains("FROM convocatorias"),
            eq(7)
        )).thenReturn(List.of(fila));
    }

    // Simular un expediente existente
    private void expediente(String estado, int asignado) {

        Map<String, Object> fila = Map.of(
            "estado", estado,
            "gestor_id", asignado
        );

        when(db.queryForList(
            contains("FROM expedientes"),
            eq(42)
        )).thenReturn(List.of(fila));
    }

    // Simular un cambio de estado
    private int cambiar(String estado) {

        return controller.cambiarEstado(
            42,
            new CambioEstadoRequest(estado),
            gestor
        ).getStatusCode().value();
    }

    // Prueba 1
    @Test
    void rechazaImporteNegativo() {

        assertEquals(400, presentar("Oferta", "-1"));

        verifyNoInteractions(db, audit);
    }

    // Prueba 2
    @Test
    void rechazaFraccionesDeCentimo() {

        assertEquals(400, presentar("Oferta", "10.001"));

        verifyNoInteractions(db, audit);
    }

    // Prueba 3
    @Test
    void rechazaResumenVacio() {

        assertEquals(400, presentar("   ", "10"));

        verifyNoInteractions(db, audit);
    }

    // Prueba 4
    @Test
    void rechazaConvocatoriaInexistente() {

        when(db.queryForList(
            contains("FROM convocatorias"),
            eq(7)
        )).thenReturn(List.of());

        assertEquals(404, presentar("Oferta", "10"));
    }

    // Prueba 5
    @Test
    void rechazaConvocatoriaCerrada() {

        convocatoria("CERRADA", true);

        assertEquals(400, presentar("Oferta", "10"));
    }

    // Prueba 6
    @Test
    void rechazaPlazoVencido() {

        convocatoria("ABIERTA", false);

        assertEquals(400, presentar("Oferta", "10"));
    }

    // Prueba 7
    @Test
    void rechazaExcesoDePresupuesto() {

        convocatoria("ABIERTA", true);

        assertEquals(400, presentar("Oferta", "45000.01"));
    }

    // Prueba 8
    @Test
    void aceptaPresupuestoExactoYAuditaElIdDelExpediente() {

        convocatoria("ABIERTA", true);

        var importe = new BigDecimal("45000.00");

        when(db.queryForList(
            contains("RETURNING id"),
            eq(Integer.class),
            eq(1),
            eq("Oferta"),
            eq(importe),
            eq(7),
            eq(importe)
        )).thenReturn(List.of(42));

        assertEquals(201, presentar("Oferta", "45000.00"));

        verify(audit).registrar(
            "CREAR_EXPEDIENTE",
            "OK",
            "1",
            "42"
        );
    }

    // Prueba 9
    @Test
    void impideAdjudicarSinEvaluar() {

        expediente("PRESENTADO", 2);

        assertEquals(400, cambiar("ADJUDICADO"));

        verify(audit).registrar(
            "CAMBIO_ESTADO",
            "DENIED",
            "2",
            "42"
        );
    }

    // Prueba 10
    @Test
    void impideModificarElExpedienteDeOtroGestor() {

        expediente("EN_EVALUACION", 3);

        assertEquals(403, cambiar("DENEGADO"));

        verify(audit).registrar(
            "CAMBIO_ESTADO",
            "DENIED",
            "2",
            "42"
        );
    }

    // Prueba 11
    @Test
    void informaConflictoSiNoSeActualizaLaFila() {

        expediente("EN_EVALUACION", 2);

        when(db.update(
            contains("UPDATE expedientes"),
            eq("DENEGADO"),
            eq(2),
            eq(42),
            eq("EN_EVALUACION"),
            eq(2)
        )).thenReturn(0);

        assertEquals(409, cambiar("DENEGADO"));

        verify(audit).registrar(
            "CAMBIO_ESTADO",
            "CONFLICT",
            "2",
            "42"
        );
    }

    // Prueba 12
    @Test
    void permiteDenegarTrasEvaluar() {

        expediente("EN_EVALUACION", 2);

        when(db.update(
            contains("UPDATE expedientes"),
            eq("DENEGADO"),
            eq(2),
            eq(42),
            eq("EN_EVALUACION"),
            eq(2)
        )).thenReturn(1);

        assertEquals(200, cambiar("DENEGADO"));

        verify(audit).registrar(
            "CAMBIO_ESTADO_DENEGADO",
            "OK",
            "2",
            "42"
        );
    }
}