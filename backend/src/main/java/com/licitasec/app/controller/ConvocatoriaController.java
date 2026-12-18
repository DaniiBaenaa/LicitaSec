package com.licitasec.app.controller;

import com.licitasec.app.model.Convocatoria;
import com.licitasec.app.repository.ConvocatoriaRepository;
import com.licitasec.app.service.AuditService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/convocatorias")
@CrossOrigin(origins = "http://localhost:5173")
public class ConvocatoriaController {

    private final ConvocatoriaRepository repository;
    private final AuditService auditService;

    public ConvocatoriaController(
        ConvocatoriaRepository repository,
        AuditService auditService
    ) {
        this.repository = repository;
        this.auditService = auditService;
    }

    // Datos necesarios para crear una convocatoria
    public record CrearConvocatoriaRequest(
        String titulo,
        String descripcion,
        BigDecimal presupuestoMax,
        LocalDateTime fechaLimite
    ) {}

    // Consultar las convocatorias públicas
    @GetMapping
    public List<Convocatoria> listarConvocatorias() {
        return repository.findAll();
    }

    // Crear una convocatoria como administrador
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crearConvocatoria(
        @RequestBody CrearConvocatoriaRequest req,
        Authentication auth
    ) {

        // Validar el título
        if (req.titulo() == null ||
            req.titulo().isBlank() ||
            req.titulo().length() > 200) {

            return ResponseEntity.badRequest().body(
                Map.of("error", "El título no es válido")
            );
        }

        // Validar la descripción
        if (req.descripcion() == null ||
            req.descripcion().isBlank() ||
            req.descripcion().length() > 2000) {

            return ResponseEntity.badRequest().body(
                Map.of("error", "La descripción no es válida")
            );
        }

        // Validar el presupuesto máximo
        if (req.presupuestoMax() == null ||
            req.presupuestoMax().compareTo(BigDecimal.ZERO) <= 0 ||
            req.presupuestoMax().compareTo(
                new BigDecimal("9999999999.99")
            ) > 0 ||
            req.presupuestoMax().stripTrailingZeros().scale() > 2) {

            return ResponseEntity.badRequest().body(
                Map.of("error", "El presupuesto no es válido")
            );
        }

        // Validar la fecha límite
        if (req.fechaLimite() == null ||
            !req.fechaLimite().isAfter(LocalDateTime.now())) {

            return ResponseEntity.badRequest().body(
                Map.of("error", "La fecha límite debe ser futura")
            );
        }

        // Guardar la convocatoria en la base de datos
        Integer convocatoriaId = repository.crear(
            req.titulo().trim(),
            req.descripcion().trim(),
            req.presupuestoMax(),
            req.fechaLimite()
        );

        // Registrar la operación en la base de auditoría
        auditService.registrar(
            "CREAR_CONVOCATORIA",
            "OK",
            String.valueOf(auth.getCredentials()),
            String.valueOf(convocatoriaId)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "message", "Convocatoria creada correctamente",
                "id", convocatoriaId
            )
        );
    }
}