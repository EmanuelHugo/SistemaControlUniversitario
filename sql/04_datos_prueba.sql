-- ============================================================================
-- 04_datos_prueba.sql
-- Datos iniciales realistas (UAEMex) para probar todos los roles y flujos
-- Contrasenas (SHA-256 con salt):
--   admin    / admin123     (ADMINISTRADOR)
--   docente1 / docente123   (DOCENTE - CU Valle de Mexico)
--   docente2 / docente123   (DOCENTE - CU Zumpango)
--   alumno1  / alumno123    (ALUMNO - Ya INSCRITO con calificaciones)
--   alumno2  / alumno123    (ALUMNO - PREINSCRITO, saldo SUFICIENTE $1,500)
--   alumno3  / alumno123    (ALUMNO - PREINSCRITO, saldo INSUFICIENTE $300)
--   alumno4  / alumno123    (ALUMNO - Sin preinscripcion, saldo $2,000)
-- ============================================================================

USE bd_academica;

SET @usuario_app = 'seed_inicial';

-- Roles
INSERT INTO rol (id_rol, nombre_rol) VALUES
(1, 'ADMINISTRADOR'),
(2, 'DOCENTE'),
(3, 'ALUMNO');

-- Centros Universitarios
INSERT INTO centro_universitario (id_centro, nombre_centro, clave_centro, ruta_logo, direccion) VALUES
(1, 'Centro Universitario UAEM Valle de Mexico', 'CU-VM', 'resources/LogoUAEM.png', 'Blvd. Universitario s/n, Predio San Javier, Atizapan de Zaragoza, Edo. Mex.'),
(2, 'Centro Universitario UAEM Zumpango', 'CU-ZUM', 'resources/LogoUAEM.png', 'Camino Viejo a Jilotzingo Continuacion Calle Rayon, Zumpango, Edo. Mex.');

-- Carreras
INSERT INTO carrera (id_carrera, id_centro, nombre_carrera, clave_carrera) VALUES
(1, 1, 'Ingenieria en Computacion', 'ICO'),
(2, 1, 'Licenciatura en Informatica Administrativa', 'LIA'),
(3, 2, 'Ingenieria en Sistemas Inteligentes', 'ISI');

-- Materias (costo fijo entre $200 y $300)
INSERT INTO materia (id_materia, id_carrera, nombre_materia, creditos, semestre_sugerido, costo) VALUES
(1, 1, 'Bases de Datos Distribuidas', 8, 5, 250.00),
(2, 1, 'Ingenieria de Software', 8, 5, 280.00),
(3, 1, 'Programacion Orientada a Objetos', 8, 3, 220.00),
(4, 1, 'Redes de Computadoras', 6, 5, 300.00),
(5, 2, 'Auditoria Informatica', 6, 5, 240.00),
(6, 2, 'Sistemas de Informacion Financiera', 8, 5, 260.00),
(7, 3, 'Aprendizaje Automatico', 8, 6, 300.00),
(8, 3, 'Arquitectura de Computadoras', 6, 4, 200.00);

-- Personas
INSERT INTO persona (id_persona, nombre, apellido_paterno, apellido_materno, curp, correo, telefono, fecha_nacimiento) VALUES
(1, 'Carlos', 'Mendoza', 'Ruiz', 'MERC850412HDFRRL01', 'admin@uaemex.mx', '5510001001', '1985-04-12'),
(2, 'Laura', 'Hernandez', 'Salinas', 'HESL800921MDFRRL02', 'lhernandez@uaemex.mx', '5510002002', '1980-09-21'),
(3, 'Roberto', 'Gomez', 'Castillo', 'GOCR780315HDFRRL03', 'rgomez@uaemex.mx', '5510003003', '1978-03-15'),
(4, 'Sofia', 'Ramirez', 'Torres', 'RATS030510MDFRRL04', 'sramirez@alumno.uaemex.mx', '5520004004', '2003-05-10'),
(5, 'Diego', 'Lopez', 'Vargas', 'LOVD040218HDFRRL05', 'dlopez@alumno.uaemex.mx', '5520005005', '2004-02-18'),
(6, 'Valeria', 'Cruz', 'Morales', 'CUMV031125MDFRRL06', 'vcruz@alumno.uaemex.mx', '5520006006', '2003-11-25'),
(7, 'Andres', 'Morales', 'Pineda', 'MOPA040704HDFRRL07', 'amorales@alumno.uaemex.mx', '5520007007', '2004-07-04');

-- Usuarios (SHA2(CONCAT(salt, password), 256))
INSERT INTO usuario (id_usuario, id_persona, id_rol, username, password_hash, salt, activo) VALUES
(1, 1, 1, 'admin',    SHA2(CONCAT('SALT_ADMIN_01', 'admin123'), 256),   'SALT_ADMIN_01', 1),
(2, 2, 2, 'docente1', SHA2(CONCAT('SALT_DOC_01',   'docente123'), 256), 'SALT_DOC_01',   1),
(3, 3, 2, 'docente2', SHA2(CONCAT('SALT_DOC_02',   'docente123'), 256), 'SALT_DOC_02',   1),
(4, 4, 3, 'alumno1',  SHA2(CONCAT('SALT_ALU_01',   'alumno123'), 256),  'SALT_ALU_01',   1),
(5, 5, 3, 'alumno2',  SHA2(CONCAT('SALT_ALU_02',   'alumno123'), 256),  'SALT_ALU_02',   1),
(6, 6, 3, 'alumno3',  SHA2(CONCAT('SALT_ALU_03',   'alumno123'), 256),  'SALT_ALU_03',   1),
(7, 7, 3, 'alumno4',  SHA2(CONCAT('SALT_ALU_04',   'alumno123'), 256),  'SALT_ALU_04',   1);

-- Docentes
INSERT INTO docente (id_docente, id_centro, numero_empleado, especialidad) VALUES
(2, 1, 'EMP-1001', 'Bases de Datos y Arquitectura de Software'),
(3, 2, 'EMP-2001', 'Inteligencia Artificial y Sistemas');

-- Alumnos
INSERT INTO alumno (id_alumno, matricula, id_carrera, semestre) VALUES
(4, '2026001', 1, 5),
(5, '2026002', 1, 5),
(6, '2026003', 1, 5),
(7, '2026004', 3, 6);

-- Grupos
INSERT INTO grupo (id_grupo, clave_grupo, id_carrera, semestre, aula, cupo_maximo) VALUES
(1, 'ICO-5A', 1, 5, 'Edificio A - 201', 30),
(2, 'ICO-5B', 1, 5, 'Edificio A - 202', 30),
(3, 'ISI-6A', 3, 6, 'Edificio C - 104', 25);

-- Asignaciones (Periodo 2026-A)
INSERT INTO asignacion (id_asignacion, id_docente, id_materia, id_grupo, periodo) VALUES
(1, 2, 1, 1, '2026-A'), -- Bases de Datos Distribuidas ($250)
(2, 2, 2, 1, '2026-A'), -- Ingenieria de Software ($280)
(3, 2, 4, 1, '2026-A'), -- Redes de Computadoras ($300)
(4, 2, 3, 2, '2026-A'), -- POO ($220)
(5, 3, 7, 3, '2026-A'), -- Aprendizaje Automatico ($300)
(6, 3, 8, 3, '2026-A'); -- Arquitectura de Computadoras ($200)

-- Inscripciones:
-- alumno1 (id=4): INSCRITO (ya pago $830 = 250+280+300) con calificaciones
INSERT INTO inscripcion (id_alumno, id_asignacion, parcial1, parcial2, estado) VALUES
(4, 1, 9.50, 9.00, 'INSCRITO'),
(4, 2, 8.50, 9.00, 'INSCRITO'),
(4, 3, 8.00, 8.50, 'INSCRITO');

-- alumno2 (id=5): PREINSCRITO (debe $830, tiene $1,500 -> listo para pagar con exito)
INSERT INTO inscripcion (id_alumno, id_asignacion, estado) VALUES
(5, 1, 'PREINSCRITO'),
(5, 2, 'PREINSCRITO'),
(5, 3, 'PREINSCRITO');

-- alumno3 (id=6): PREINSCRITO (debe $750 = 250+280+220, tiene $300 -> saldo insuficiente)
INSERT INTO inscripcion (id_alumno, id_asignacion, estado) VALUES
(6, 1, 'PREINSCRITO'),
(6, 2, 'PREINSCRITO'),
(6, 4, 'PREINSCRITO');

-- ============================================================================
-- DATOS INICIALES EN bd_financiera
-- ============================================================================
USE bd_financiera;

SET @usuario_app = 'seed_inicial';

-- Cuentas generales (capital) de cada Centro Universitario
-- CU Valle de Mexico arranca con $830.00 del pago de alumno1
INSERT INTO cuenta_centro (id_centro, nombre_centro_ref, saldo_total) VALUES
(1, 'Centro Universitario UAEM Valle de Mexico', 830.00),
(2, 'Centro Universitario UAEM Zumpango', 0.00);

-- Cuentas de saldo disponible de cada alumno
INSERT INTO cuenta_alumno (id_alumno, saldo_disponible) VALUES
(4, 1170.00), -- ya pago $830 de $2,000 iniciales
(5, 1500.00), -- suficiente para pagar $830
(6, 300.00),  -- insuficiente para pagar $750
(7, 2000.00); -- listo para preinscribir y pagar

-- Pago ya realizado por alumno1
INSERT INTO pago_colegiatura (id_alumno, id_centro, periodo, cantidad_materias, monto_total, metodo_pago, folio_recibo, estado) VALUES
(4, 1, '2026-A', 3, 830.00, 'SALDO_CUENTA', 'REC-2026A-0001', 'PAGADO');
