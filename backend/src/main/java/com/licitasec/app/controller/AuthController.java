package com.licitasec.app.controller;

import com.licitasec.app.security.JwtService;
import com.licitasec.app.service.AuditService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JdbcTemplate appJdbc;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthController(
        @Qualifier("appJdbcTemplate") JdbcTemplate appJdbc,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        AuditService auditService
    ) {
        this.appJdbc = appJdbc;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    public record LoginRequest(String email, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        var rows = appJdbc.queryForList(
            "SELECT id, email, password_hash, rol, activo FROM usuarios WHERE email = ?",
            req.email()
        );

        if (rows.isEmpty()) {
            auditService.registrar("LOGIN", "FAIL", req.email(), null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Credenciales inválidas"));
        }

        var user = rows.get(0);
        String hash = (String) user.get("password_hash");
        boolean activo = Boolean.TRUE.equals(user.get("activo"));
        Integer id = (Integer) user.get("id");
        String rol = (String) user.get("rol");

        if (!activo || !passwordEncoder.matches(req.password(), hash)) {
            auditService.registrar("LOGIN", "FAIL", String.valueOf(id), null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Credenciales inválidas"));
        }

        String token = jwtService.generarToken(id, req.email(), rol);
        auditService.registrar("LOGIN", "OK", String.valueOf(id), null);
        return ResponseEntity.ok(Map.of("token", token, "email", req.email(), "rol", rol, "id", id));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of("message", "Sesión cerrada"));
    }
}