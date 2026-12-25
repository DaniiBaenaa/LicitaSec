package com.licitasec.app.repository;

import com.licitasec.app.model.Convocatoria;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ConvocatoriaRepository {

    private final JdbcTemplate jdbcTemplate;

    public ConvocatoriaRepository(
        @Qualifier("appJdbcTemplate") JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Consultar las convocatorias
    public List<Convocatoria> findAll() {
        String sql = """
            SELECT id, titulo, descripcion,
                   presupuesto_max, fecha_limite, estado
            FROM convocatorias
            ORDER BY id DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new Convocatoria(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("descripcion"),
                rs.getBigDecimal("presupuesto_max"),
                rs.getTimestamp("fecha_limite").toLocalDateTime(),
                rs.getString("estado")
            )
        );
    }

    // Crear una nueva convocatoria
    public Integer crear(
        String titulo,
        String descripcion,
        BigDecimal presupuestoMax,
        LocalDateTime fechaLimite
    ) {
        String sql = """
            INSERT INTO convocatorias
                (titulo, descripcion, presupuesto_max,
                 fecha_limite, estado)
            VALUES (?, ?, ?, ?, 'ABIERTA')
            RETURNING id
            """;

        return jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            titulo,
            descripcion,
            presupuestoMax,
            fechaLimite
        );
    }
}