CREATE DATABASE licitasec_app;
CREATE DATABASE licitasec_audit;

CREATE USER app_user WITH PASSWORD 'app_pass_local';
CREATE USER audit_user WITH PASSWORD 'audit_pass_local';

REVOKE ALL ON DATABASE licitasec_app FROM PUBLIC;
REVOKE ALL ON DATABASE licitasec_audit FROM PUBLIC;

GRANT CONNECT ON DATABASE licitasec_app TO app_user;
GRANT CONNECT ON DATABASE licitasec_audit TO audit_user;

\c licitasec_app

GRANT USAGE ON SCHEMA public TO app_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO app_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO app_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO app_user;

CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    nif_cif VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('CLIENTE', 'GESTOR', 'ADMIN')),
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE convocatorias (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT NOT NULL,
    presupuesto_max NUMERIC(12, 2) NOT NULL,
    fecha_limite TIMESTAMP NOT NULL,
    estado VARCHAR(30) DEFAULT 'ABIERTA'
);

CREATE TABLE expedientes (
    id SERIAL PRIMARY KEY,
    convocatoria_id INT NOT NULL REFERENCES convocatorias(id),
    empresa_id INT NOT NULL REFERENCES usuarios(id),
    gestor_id INT REFERENCES usuarios(id),
    resumen TEXT NOT NULL,
    importe_ofertado NUMERIC(12, 2) NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PRESENTADO'
        CHECK (estado IN ('PRESENTADO', 'EN_EVALUACION', 'ADJUDICADO', 'DENEGADO')),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Documentos asociados a los expedientes

CREATE TABLE documentos (
    id SERIAL PRIMARY KEY,
    expediente_id INT NOT NULL REFERENCES expedientes(id),
    usuario_id INT NOT NULL REFERENCES usuarios(id),
    nombre_original VARCHAR(255) NOT NULL,
    nombre_almacenado VARCHAR(255) UNIQUE NOT NULL,
    tipo_mime VARCHAR(100) NOT NULL,
    tamano_bytes BIGINT NOT NULL CHECK (tamano_bytes > 0),
    fecha_subida TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_documentos_expediente
    ON documentos(expediente_id);

-- Usuarios ficticios de demostración con contraseñas BCrypt

INSERT INTO usuarios (nif_cif, email, password_hash, rol) VALUES
('B12345678', 'empresa@licitasec.local', '$2a$10$dRkN7KNVXgHx/ZKf03sjpucMG3A6DV5oAWDLa0lCc4Wa8OExqTGf.', 'CLIENTE'),
('11111111A', 'tecnico@licitasec.local', '$2a$10$PJm8G4mRRNQBxOvbNFA6Zuv5nF/r2elwemmkt2GyWFczg4yrf2izq', 'GESTOR'),
('00000000T', 'admin@licitasec.local', '$2a$10$I8MiDMFhgjXwk7wdMYRHXuOg6R4ZKjezqhSM4lxIPI.r9zknFy2HO', 'ADMIN');

INSERT INTO convocatorias (titulo, descripcion, presupuesto_max, fecha_limite, estado) VALUES
('Suministro de servidores seguros 2027', 'Adquisición de infraestructura rack y firewalls perimetrales.', 120000.00, '2027-02-15 23:59:59', 'ABIERTA'),
('Auditoría de seguridad red municipal', 'Servicio de pentesting y análisis de vulnerabilidades.', 45000.00, '2027-01-30 23:59:59', 'ABIERTA');

INSERT INTO expedientes (convocatoria_id, empresa_id, gestor_id, resumen, importe_ofertado, estado) VALUES
(1, 1, 2, 'Propuesta inicial de servidores rack redundantes', 110000.00, 'PRESENTADO');

\c licitasec_audit

GRANT USAGE ON SCHEMA public TO audit_user;
GRANT SELECT, INSERT ON ALL TABLES IN SCHEMA public TO audit_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT ON TABLES TO audit_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO audit_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO audit_user;

CREATE TABLE logs_auditoria (
    id SERIAL PRIMARY KEY,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accion VARCHAR(100) NOT NULL,
    resultado VARCHAR(30) NOT NULL,
    request_id VARCHAR(64) NOT NULL,
    actor_id VARCHAR(50),
    recurso_id VARCHAR(50)
);