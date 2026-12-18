package com.licitasec.app.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AuditService {

    private final JdbcTemplate auditJdbcTemplate;

    public AuditService(@Qualifier("auditJdbcTemplate") JdbcTemplate auditJdbcTemplate) {
        this.auditJdbcTemplate = auditJdbcTemplate;
    }

    public void registrar(String accion, String resultado, String actorId, String recursoId) {
        String requestId = UUID.randomUUID().toString();
        String sql = "INSERT INTO logs_auditoria (accion, resultado, request_id, actor_id, recurso_id) VALUES (?, ?, ?, ?, ?)";
        auditJdbcTemplate.update(sql, accion, resultado, requestId, actorId, recursoId);
    }

    public List<Map<String, Object>> listarLogs() {
        return auditJdbcTemplate.queryForList(
            "SELECT id, fecha_hora, accion, resultado, request_id, actor_id, recurso_id FROM logs_auditoria ORDER BY fecha_hora DESC LIMIT 100"
        );
    }
}