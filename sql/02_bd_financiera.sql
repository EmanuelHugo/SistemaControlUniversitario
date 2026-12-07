-- ============================================================================
-- 02_bd_financiera.sql
-- Base de Datos 2: Modulo Financiero y Pagos Distribuidos (bd_financiera)
-- Participa en Transacciones Distribuidas XA (2PC) junto con bd_academica
-- ============================================================================

DROP DATABASE IF EXISTS bd_financiera;
CREATE DATABASE bd_financiera CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bd_financiera;

-- 1. Cuenta de saldo disponible por Alumno (referencia logica a bd_academica.alumno)
CREATE TABLE cuenta_alumno (
    id_cuenta_alumno INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno INT NOT NULL UNIQUE,
    saldo_disponible DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (saldo_disponible >= 0.00),
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Cuenta general (capital) por Centro Universitario (referencia logica a bd_academica.centro_universitario)
CREATE TABLE cuenta_centro (
    id_cuenta_centro INT AUTO_INCREMENT PRIMARY KEY,
    id_centro INT NOT NULL UNIQUE,
    nombre_centro_ref VARCHAR(150) NOT NULL,
    saldo_total DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (saldo_total >= 0.00),
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. Pago de colegiatura / inscripcion semestral
CREATE TABLE pago_colegiatura (
    id_pago INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno INT NOT NULL,
    id_centro INT NOT NULL,
    periodo VARCHAR(15) NOT NULL,
    cantidad_materias INT NOT NULL CHECK (cantidad_materias > 0),
    monto_total DECIMAL(10,2) NOT NULL CHECK (monto_total > 0.00),
    metodo_pago ENUM('SALDO_CUENTA', 'TARJETA', 'TRANSFERENCIA', 'EFECTIVO') NOT NULL DEFAULT 'SALDO_CUENTA',
    folio_recibo VARCHAR(50) NOT NULL UNIQUE,
    estado ENUM('PAGADO', 'CANCELADO') NOT NULL DEFAULT 'PAGADO',
    fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_pago_alumno_periodo (id_alumno, periodo),
    INDEX idx_pago_centro (id_centro)
) ENGINE=InnoDB;

-- 4. Movimientos y auditoria financiera
CREATE TABLE movimiento_financiero (
    id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
    tipo ENUM('RECARGA_ALUMNO', 'PAGO_INSCRIPCION', 'ABONO_CENTRO', 'REEMBOLSO') NOT NULL,
    id_referencia INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    saldo_anterior DECIMAL(10,2) NOT NULL,
    saldo_nuevo DECIMAL(10,2) NOT NULL,
    usuario_bd VARCHAR(80) NOT NULL,
    usuario_app VARCHAR(60) NOT NULL DEFAULT 'sistema',
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    detalles VARCHAR(255)
) ENGINE=InnoDB;

-- ============================================================================
-- PROCEDIMIENTO ALMACENADO TRANSACCIONAL: Recargar saldo a cuenta de alumno
-- ============================================================================
DELIMITER //

CREATE PROCEDURE sp_recargar_saldo_alumno(
    IN p_id_alumno INT,
    IN p_monto DECIMAL(10,2),
    IN p_usuario_app VARCHAR(60)
)
BEGIN
    DECLARE v_saldo_ant DECIMAL(10,2);
    DECLARE v_saldo_nvo DECIMAL(10,2);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_monto <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El monto de recarga debe ser mayor a cero';
    END IF;

    START TRANSACTION;

    INSERT IGNORE INTO cuenta_alumno(id_alumno, saldo_disponible) VALUES (p_id_alumno, 0.00);

    SELECT saldo_disponible INTO v_saldo_ant
    FROM cuenta_alumno
    WHERE id_alumno = p_id_alumno
    FOR UPDATE;

    SET v_saldo_nvo = v_saldo_ant + p_monto;

    UPDATE cuenta_alumno
    SET saldo_disponible = v_saldo_nvo
    WHERE id_alumno = p_id_alumno;

    INSERT INTO movimiento_financiero(tipo, id_referencia, monto, saldo_anterior, saldo_nuevo, usuario_bd, usuario_app, detalles)
    VALUES ('RECARGA_ALUMNO', p_id_alumno, p_monto, v_saldo_ant, v_saldo_nvo, CURRENT_USER(), IFNULL(p_usuario_app, 'admin'),
            CONCAT('Deposito a cuenta del alumno id=', p_id_alumno));

    COMMIT;
END//

-- Trigger de auditoria al registrar un pago de colegiatura
CREATE TRIGGER trg_pago_ai AFTER INSERT ON pago_colegiatura
FOR EACH ROW
BEGIN
    INSERT INTO movimiento_financiero(tipo, id_referencia, monto, saldo_anterior, saldo_nuevo, usuario_bd, usuario_app, detalles)
    VALUES ('PAGO_INSCRIPCION', NEW.id_pago, NEW.monto_total, 0.00, NEW.monto_total, CURRENT_USER(), IFNULL(@usuario_app, 'alumno'),
            CONCAT('Pago folio=', NEW.folio_recibo, ' alumno=', NEW.id_alumno, ' centro=', NEW.id_centro, ' materias=', NEW.cantidad_materias));
END//

DELIMITER ;
