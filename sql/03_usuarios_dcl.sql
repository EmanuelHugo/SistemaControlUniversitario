-- ============================================================================
-- 03_usuarios_dcl.sql
-- Permisos granulares a nivel de Base de Datos (DCL) en localhost
-- ============================================================================

-- Usuario principal de la aplicacion Java (con acceso a ambas BD y transacciones XA)
CREATE USER IF NOT EXISTS 'univ_app'@'localhost' IDENTIFIED BY 'UnivApp2026!';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON bd_academica.* TO 'univ_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON bd_financiera.* TO 'univ_app'@'localhost';

-- Usuarios granulares por rol (para demostracion de DCL)
CREATE USER IF NOT EXISTS 'rol_admin'@'localhost' IDENTIFIED BY 'AdminBD2026!';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON bd_academica.* TO 'rol_admin'@'localhost';
GRANT SELECT, INSERT, UPDATE, EXECUTE ON bd_financiera.* TO 'rol_admin'@'localhost';

CREATE USER IF NOT EXISTS 'rol_docente'@'localhost' IDENTIFIED BY 'DocenteBD2026!';
GRANT SELECT ON bd_academica.* TO 'rol_docente'@'localhost';
GRANT UPDATE (parcial1, parcial2) ON bd_academica.inscripcion TO 'rol_docente'@'localhost';
GRANT INSERT ON bd_academica.auditoria_logs TO 'rol_docente'@'localhost';

CREATE USER IF NOT EXISTS 'rol_alumno'@'localhost' IDENTIFIED BY 'AlumnoBD2026!';
GRANT SELECT ON bd_academica.* TO 'rol_alumno'@'localhost';
GRANT INSERT, UPDATE (estado) ON bd_academica.inscripcion TO 'rol_alumno'@'localhost';
GRANT INSERT ON bd_academica.auditoria_logs TO 'rol_alumno'@'localhost';
GRANT SELECT, UPDATE ON bd_financiera.cuenta_alumno TO 'rol_alumno'@'localhost';
GRANT SELECT, UPDATE ON bd_financiera.cuenta_centro TO 'rol_alumno'@'localhost';
GRANT SELECT, INSERT ON bd_financiera.pago_colegiatura TO 'rol_alumno'@'localhost';
GRANT INSERT ON bd_financiera.movimiento_financiero TO 'rol_alumno'@'localhost';

FLUSH PRIVILEGES;
