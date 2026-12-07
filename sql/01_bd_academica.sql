-- ============================================================================
-- 01_bd_academica.sql
-- Base de Datos 1: Gestion Academica Universitaria (bd_academica)
-- ============================================================================

DROP DATABASE IF EXISTS bd_academica;
CREATE DATABASE bd_academica CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bd_academica;

-- 1. Centro Universitario (Espacio Universitario)
CREATE TABLE centro_universitario (
    id_centro INT AUTO_INCREMENT PRIMARY KEY,
    nombre_centro VARCHAR(150) NOT NULL,
    clave_centro VARCHAR(20) NOT NULL UNIQUE,
    ruta_logo VARCHAR(255) NOT NULL DEFAULT 'resources/LogoUAEM.png',
    direccion VARCHAR(255) NOT NULL,
    estatus ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO'
) ENGINE=InnoDB;

-- 2. Carrera
CREATE TABLE carrera (
    id_carrera INT AUTO_INCREMENT PRIMARY KEY,
    id_centro INT NOT NULL,
    nombre_carrera VARCHAR(120) NOT NULL,
    clave_carrera VARCHAR(20) NOT NULL UNIQUE,
    estatus ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_carrera_centro FOREIGN KEY (id_centro)
        REFERENCES centro_universitario(id_centro)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 3. Materia (costo fijo entre $200 y $300 por materia)
CREATE TABLE materia (
    id_materia INT AUTO_INCREMENT PRIMARY KEY,
    id_carrera INT NOT NULL,
    nombre_materia VARCHAR(120) NOT NULL,
    creditos INT NOT NULL CHECK (creditos > 0 AND creditos <= 20),
    semestre_sugerido INT NOT NULL DEFAULT 1 CHECK (semestre_sugerido BETWEEN 1 AND 12),
    costo DECIMAL(10,2) NOT NULL DEFAULT 250.00 CHECK (costo BETWEEN 200.00 AND 300.00),
    estatus ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_materia_carrera FOREIGN KEY (id_carrera)
        REFERENCES carrera(id_carrera)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Persona (superclase para Alumno, Docente y Usuario)
CREATE TABLE persona (
    id_persona INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    apellido_paterno VARCHAR(60) NOT NULL,
    apellido_materno VARCHAR(60) NOT NULL,
    curp VARCHAR(18) NOT NULL UNIQUE,
    correo VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20),
    fecha_nacimiento DATE NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 5. Rol
CREATE TABLE rol (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre_rol ENUM('ADMINISTRADOR', 'DOCENTE', 'ALUMNO') NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 6. Usuario (autenticacion con SHA-256 + salt por usuario)
CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    id_persona INT NOT NULL UNIQUE,
    id_rol INT NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_usuario_persona FOREIGN KEY (id_persona)
        REFERENCES persona(id_persona)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol)
        REFERENCES rol(id_rol)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Alumno (herencia 1:1 con Shared Primary Key hacia persona)
CREATE TABLE alumno (
    id_alumno INT PRIMARY KEY,
    matricula VARCHAR(20) NOT NULL UNIQUE,
    id_carrera INT NOT NULL,
    semestre INT NOT NULL DEFAULT 1 CHECK (semestre BETWEEN 1 AND 12),
    estatus_academico ENUM('ACTIVO', 'BAJA_TEMPORAL', 'EGRESADO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_alumno_persona FOREIGN KEY (id_alumno)
        REFERENCES persona(id_persona)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_alumno_carrera FOREIGN KEY (id_carrera)
        REFERENCES carrera(id_carrera)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8. Docente (herencia 1:1 con Shared Primary Key hacia persona)
CREATE TABLE docente (
    id_docente INT PRIMARY KEY,
    id_centro INT NOT NULL,
    numero_empleado VARCHAR(20) NOT NULL UNIQUE,
    especialidad VARCHAR(100) NOT NULL,
    estatus_laboral ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_docente_persona FOREIGN KEY (id_docente)
        REFERENCES persona(id_persona)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_docente_centro FOREIGN KEY (id_centro)
        REFERENCES centro_universitario(id_centro)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 9. Grupo
CREATE TABLE grupo (
    id_grupo INT AUTO_INCREMENT PRIMARY KEY,
    clave_grupo VARCHAR(20) NOT NULL,
    id_carrera INT NOT NULL,
    semestre INT NOT NULL CHECK (semestre BETWEEN 1 AND 12),
    aula VARCHAR(50) NOT NULL,
    cupo_maximo INT NOT NULL DEFAULT 35 CHECK (cupo_maximo > 0),
    UNIQUE KEY uq_grupo_carrera_clave (id_carrera, clave_grupo),
    CONSTRAINT fk_grupo_carrera FOREIGN KEY (id_carrera)
        REFERENCES carrera(id_carrera)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 10. Asignacion (Docente + Materia + Grupo + Periodo)
CREATE TABLE asignacion (
    id_asignacion INT AUTO_INCREMENT PRIMARY KEY,
    id_docente INT NOT NULL,
    id_materia INT NOT NULL,
    id_grupo INT NOT NULL,
    periodo VARCHAR(15) NOT NULL,
    UNIQUE KEY uq_asignacion (id_docente, id_materia, id_grupo, periodo),
    CONSTRAINT fk_asig_docente FOREIGN KEY (id_docente)
        REFERENCES docente(id_docente)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_asig_materia FOREIGN KEY (id_materia)
        REFERENCES materia(id_materia)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_asig_grupo FOREIGN KEY (id_grupo)
        REFERENCES grupo(id_grupo)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 11. Inscripcion (Alumno + Asignacion + Calificaciones + Estado de pago)
CREATE TABLE inscripcion (
    id_inscripcion INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno INT NOT NULL,
    id_asignacion INT NOT NULL,
    fecha_inscripcion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    parcial1 DECIMAL(4,2) NULL CHECK (parcial1 IS NULL OR (parcial1 BETWEEN 0.00 AND 10.00)),
    parcial2 DECIMAL(4,2) NULL CHECK (parcial2 IS NULL OR (parcial2 BETWEEN 0.00 AND 10.00)),
    calificacion_final DECIMAL(4,2) GENERATED ALWAYS AS (
        CASE
            WHEN parcial1 IS NOT NULL AND parcial2 IS NOT NULL
            THEN ROUND((parcial1 + parcial2) / 2, 2)
            ELSE NULL
        END
    ) STORED,
    estado ENUM('PREINSCRITO', 'INSCRITO', 'CANCELADO') NOT NULL DEFAULT 'PREINSCRITO',
    UNIQUE KEY uq_inscripcion_alumno_asig (id_alumno, id_asignacion),
    CONSTRAINT fk_insc_alumno FOREIGN KEY (id_alumno)
        REFERENCES alumno(id_alumno)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_insc_asignacion FOREIGN KEY (id_asignacion)
        REFERENCES asignacion(id_asignacion)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 12. Historial de cambios de carrera
CREATE TABLE historial_cambios_carrera (
    id_cambio INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno INT NOT NULL,
    id_carrera_anterior INT NOT NULL,
    id_carrera_nueva INT NOT NULL,
    fecha_cambio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    motivo_cambio VARCHAR(255) NOT NULL DEFAULT 'Actualizacion administrativa',
    CONSTRAINT fk_hist_alumno FOREIGN KEY (id_alumno)
        REFERENCES alumno(id_alumno)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_hist_carr_ant FOREIGN KEY (id_carrera_anterior)
        REFERENCES carrera(id_carrera)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_hist_carr_nva FOREIGN KEY (id_carrera_nueva)
        REFERENCES carrera(id_carrera)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 13. Auditoria de movimientos academicos
CREATE TABLE auditoria_logs (
    id_log INT AUTO_INCREMENT PRIMARY KEY,
    tabla_afectada VARCHAR(60) NOT NULL,
    accion ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    id_registro_afectado INT NOT NULL,
    usuario_bd VARCHAR(80) NOT NULL,
    usuario_app VARCHAR(60) NOT NULL DEFAULT 'sistema',
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    detalles VARCHAR(255)
) ENGINE=InnoDB;

-- ============================================================================
-- TRIGGERS DE AUDITORIA Y TRAZABILIDAD
-- ============================================================================
DELIMITER //

CREATE TRIGGER trg_alumno_ai AFTER INSERT ON alumno
FOR EACH ROW
BEGIN
    INSERT INTO auditoria_logs(tabla_afectada, accion, id_registro_afectado, usuario_bd, usuario_app, detalles)
    VALUES ('alumno', 'INSERT', NEW.id_alumno, CURRENT_USER(), IFNULL(@usuario_app, 'sistema'),
            CONCAT('Alta alumno matricula=', NEW.matricula, ', carrera=', NEW.id_carrera));
END//

CREATE TRIGGER trg_alumno_au AFTER UPDATE ON alumno
FOR EACH ROW
BEGIN
    IF OLD.id_carrera <> NEW.id_carrera THEN
        INSERT INTO historial_cambios_carrera(id_alumno, id_carrera_anterior, id_carrera_nueva, motivo_cambio)
        VALUES (NEW.id_alumno, OLD.id_carrera, NEW.id_carrera, IFNULL(@motivo_cambio, 'Cambio de carrera registrado'));
    END IF;
    INSERT INTO auditoria_logs(tabla_afectada, accion, id_registro_afectado, usuario_bd, usuario_app, detalles)
    VALUES ('alumno', 'UPDATE', NEW.id_alumno, CURRENT_USER(), IFNULL(@usuario_app, 'sistema'),
            CONCAT('Actualizacion alumno matricula=', NEW.matricula, ', semestre=', NEW.semestre));
END//

CREATE TRIGGER trg_docente_ai AFTER INSERT ON docente
FOR EACH ROW
BEGIN
    INSERT INTO auditoria_logs(tabla_afectada, accion, id_registro_afectado, usuario_bd, usuario_app, detalles)
    VALUES ('docente', 'INSERT', NEW.id_docente, CURRENT_USER(), IFNULL(@usuario_app, 'sistema'),
            CONCAT('Alta docente num_emp=', NEW.numero_empleado, ', centro=', NEW.id_centro));
END//

CREATE TRIGGER trg_inscripcion_ai AFTER INSERT ON inscripcion
FOR EACH ROW
BEGIN
    INSERT INTO auditoria_logs(tabla_afectada, accion, id_registro_afectado, usuario_bd, usuario_app, detalles)
    VALUES ('inscripcion', 'INSERT', NEW.id_inscripcion, CURRENT_USER(), IFNULL(@usuario_app, 'sistema'),
            CONCAT('Alumno=', NEW.id_alumno, ', Asignacion=', NEW.id_asignacion, ', Estado=', NEW.estado));
END//

CREATE TRIGGER trg_inscripcion_au AFTER UPDATE ON inscripcion
FOR EACH ROW
BEGIN
    INSERT INTO auditoria_logs(tabla_afectada, accion, id_registro_afectado, usuario_bd, usuario_app, detalles)
    VALUES ('inscripcion', 'UPDATE', NEW.id_inscripcion, CURRENT_USER(), IFNULL(@usuario_app, 'sistema'),
            CONCAT('Estado ', OLD.estado, '->', NEW.estado,
                   ', P1=', IFNULL(NEW.parcial1, 'NULL'),
                   ', P2=', IFNULL(NEW.parcial2, 'NULL')));
END//

CREATE TRIGGER trg_inscripcion_ad AFTER DELETE ON inscripcion
FOR EACH ROW
BEGIN
    INSERT INTO auditoria_logs(tabla_afectada, accion, id_registro_afectado, usuario_bd, usuario_app, detalles)
    VALUES ('inscripcion', 'DELETE', OLD.id_inscripcion, CURRENT_USER(), IFNULL(@usuario_app, 'sistema'),
            CONCAT('Eliminada inscripcion alumno=', OLD.id_alumno, ', asignacion=', OLD.id_asignacion));
END//

DELIMITER ;

-- ============================================================================
-- VISTA: Resumen de alumnos con edad calculada y centro universitario
-- ============================================================================
CREATE VIEW v_alumnos_detalle AS
SELECT
    a.id_alumno,
    a.matricula,
    p.nombre,
    p.apellido_paterno,
    p.apellido_materno,
    CONCAT(p.nombre, ' ', p.apellido_paterno, ' ', p.apellido_materno) AS nombre_completo,
    p.curp,
    p.correo,
    p.telefono,
    p.fecha_nacimiento,
    TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) AS edad,
    c.id_carrera,
    c.nombre_carrera,
    a.semestre,
    a.estatus_academico,
    cu.id_centro,
    cu.nombre_centro,
    cu.ruta_logo
FROM alumno a
JOIN persona p ON p.id_persona = a.id_alumno
JOIN carrera c ON c.id_carrera = a.id_carrera
JOIN centro_universitario cu ON cu.id_centro = c.id_centro;
