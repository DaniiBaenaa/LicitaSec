package com.licitasec.app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Convocatoria(
    Integer id,
    String titulo,
    String descripcion,
    BigDecimal presupuestoMax,
    LocalDateTime fechaLimite,
    String estado
) {}