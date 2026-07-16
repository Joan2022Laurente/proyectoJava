-- =========================================
-- CREACIÓN DE LA BASE DE DATOS
-- =========================================
-- En PostgreSQL este comando debe ejecutarse por separado
-- (no puede ir en el mismo script que los CREATE TABLE).
-- Ver nota al final sobre cómo conectarte a ella.

-- CREATE DATABASE posta_medica;

-- =========================================
-- TABLA USUARIO
-- =========================================
CREATE TABLE usuario (
    id_usuario SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    contraseña VARCHAR(255) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    fecha_registro DATE NOT NULL,
    estado VARCHAR(20) NOT NULL
);

-- =========================================
-- TABLA SERVICIO
-- =========================================
CREATE TABLE servicio (
    id_servicio SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT
);

-- =========================================
-- TABLA COLEGIATURA
-- =========================================
CREATE TABLE colegiatura (
    id_colegiatura SERIAL PRIMARY KEY,
    codigo_colegiatura VARCHAR(20) NOT NULL UNIQUE,
    fecha_emision DATE,
    estado VARCHAR(20) NOT NULL
);

-- =========================================
-- TABLA PACIENTE
-- =========================================
CREATE TABLE paciente (
    id_paciente SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    dni VARCHAR(8) NOT NULL UNIQUE,
    telefono VARCHAR(15) NOT NULL,
    direccion VARCHAR(200),
    fecha_nacimiento DATE NOT NULL,
    sexo VARCHAR(15) NOT NULL,

    CONSTRAINT fk_paciente_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario)
);

-- =========================================
-- TABLA MEDICO
-- =========================================
CREATE TABLE medico (
    id_medico SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    id_servicio INT NOT NULL,
    id_colegiatura INT NOT NULL UNIQUE,
    telefono VARCHAR(15) NOT NULL,
    estado VARCHAR(30) NOT NULL,

    CONSTRAINT fk_medico_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario),

    CONSTRAINT fk_medico_servicio
    FOREIGN KEY (id_servicio)
    REFERENCES servicio(id_servicio),

    CONSTRAINT fk_medico_colegiatura
    FOREIGN KEY (id_colegiatura)
    REFERENCES colegiatura(id_colegiatura)
);

-- =========================================
-- TABLA ADMINISTRADOR
-- =========================================
CREATE TABLE administrador (
    id_admin SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    cargo VARCHAR(100) NOT NULL,

    CONSTRAINT fk_admin_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario)
);

-- =========================================
-- TABLA HORARIO
-- =========================================
CREATE TABLE horario (
    id_horario SERIAL PRIMARY KEY,
    id_medico INT NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    disponibilidad VARCHAR(20) NOT NULL,

    CONSTRAINT fk_horario_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico)
);

-- =========================================
-- TABLA CITA
-- =========================================
CREATE TABLE cita (
    id_cita SERIAL PRIMARY KEY,
    id_paciente INT NOT NULL,
    id_medico INT NOT NULL,
    id_horario INT NOT NULL,
    modalidad VARCHAR(20) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    motivo TEXT,
    fecha_registro TIMESTAMP NOT NULL,

    CONSTRAINT fk_cita_paciente
    FOREIGN KEY (id_paciente)
    REFERENCES paciente(id_paciente),

    CONSTRAINT fk_cita_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico),

    CONSTRAINT fk_cita_horario
    FOREIGN KEY (id_horario)
    REFERENCES horario(id_horario)
);

-- =========================================
-- TABLA NOTIFICACION
-- =========================================
CREATE TABLE notificacion (
    id_notificacion SERIAL PRIMARY KEY,
    id_cita INT,          -- nullable: notificaciones sin cita (ej. bienvenida al registrarse)
    mensaje TEXT NOT NULL,
    fecha_envio TIMESTAMP NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_notificacion_cita
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita)
);

-- =========================================
-- TABLA CONSULTA_VIRTUAL
-- =========================================
CREATE TABLE consulta_virtual (
    id_consulta SERIAL PRIMARY KEY,
    id_cita INT NOT NULL UNIQUE,
    enlace_meet VARCHAR(255) NOT NULL,
    plataforma VARCHAR(50) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_consulta_cita
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita)
);

-- =========================================
-- TABLA AUSENCIA_MEDICO
-- =========================================
CREATE TABLE ausencia_medico (
    id_ausencia SERIAL PRIMARY KEY,
    id_medico INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_ausencia_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico)
);

-- =========================================
-- TABLA ALERTA_CAPACIDAD
-- =========================================
CREATE TABLE alerta_capacidad (
    id_alerta SERIAL PRIMARY KEY,
    id_servicio INT NOT NULL,
    id_medico INT,
    fecha TIMESTAMP NOT NULL,
    mensaje TEXT NOT NULL,
    nivel VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_alerta_servicio
    FOREIGN KEY (id_servicio)
    REFERENCES servicio(id_servicio),

    CONSTRAINT fk_alerta_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico)
);

-- =========================================
-- TABLA HISTORIAL_ESTADO_CITA
-- =========================================
CREATE TABLE historial_estado_cita (
    id_historial SERIAL PRIMARY KEY,
    id_cita INT NOT NULL,
    id_usuario INT NOT NULL,
    estado_anterior VARCHAR(30) NOT NULL,
    estado_nuevo VARCHAR(30) NOT NULL,
    fecha_cambio TIMESTAMP NOT NULL,
    observacion TEXT,

    CONSTRAINT fk_historial_cita
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita),

    CONSTRAINT fk_historial_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario)
);

-- =========================================
-- VISTAS (consultas repetidas)
-- =========================================
CREATE VIEW vista_citas_por_estado AS
SELECT estado, COUNT(*) AS total FROM cita GROUP BY estado;

CREATE VIEW vista_citas_por_servicio AS
SELECT s.nombre AS servicio, COUNT(c.id_cita) AS total
FROM cita c
JOIN medico m ON c.id_medico = m.id_medico
JOIN servicio s ON m.id_servicio = s.id_servicio
GROUP BY s.nombre;

-- =========================================
-- ÍNDICES para mejorar rendimiento
-- =========================================
CREATE INDEX idx_usuario_correo ON usuario(correo);
CREATE INDEX idx_paciente_dni ON paciente(dni);
CREATE INDEX idx_paciente_usuario ON paciente(id_usuario);
CREATE INDEX idx_medico_usuario ON medico(id_usuario);
CREATE INDEX idx_medico_servicio ON medico(id_servicio);
CREATE INDEX idx_horario_medico_fecha ON horario(id_medico, fecha);
CREATE INDEX idx_cita_paciente ON cita(id_paciente);
CREATE INDEX idx_cita_medico ON cita(id_medico);
CREATE INDEX idx_cita_horario ON cita(id_horario);
CREATE INDEX idx_historial_cita ON historial_estado_cita(id_cita);

-- =========================================
-- DATOS DE PRUEBA (Mock Data)
-- Contraseña: "Admin2024!" hasheada en SHA-256
-- (240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9)
-- =========================================

-- Servicios (especialidades)
INSERT INTO servicio (nombre, descripcion) VALUES
('Medicina General', 'Atención primaria y diagnóstico inicial.'),
('Control Prenatal', 'Seguimiento de embarazos y atención a gestantes.'),
('Vacunación', 'Aplicación de esquemas de inmunización.'),
('Psicología', 'Atención en salud mental y terapia psicológica.'),
('Niño Sano (CRED)', 'Control de crecimiento y desarrollo infantil.');

-- Usuarios (1 Admin, 10 Doctores, 10 Pacientes)
INSERT INTO usuario (id_usuario, nombre, apellido, correo, contraseña, rol, fecha_registro, estado) VALUES
(1, 'Admin', 'Principal', 'admin@posta.pe', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', CURRENT_DATE, 'ACTIVO'),
(2, 'Doctor1', 'Apellido1', 'doctor1@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(3, 'Doctor2', 'Apellido2', 'doctor2@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(4, 'Doctor3', 'Apellido3', 'doctor3@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(5, 'Doctor4', 'Apellido4', 'doctor4@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(6, 'Doctor5', 'Apellido5', 'doctor5@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(7, 'Doctor6', 'Apellido6', 'doctor6@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(8, 'Doctor7', 'Apellido7', 'doctor7@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(9, 'Doctor8', 'Apellido8', 'doctor8@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(10, 'Doctor9', 'Apellido9', 'doctor9@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(11, 'Doctor10', 'Apellido10', 'doctor10@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO'),
(12, 'Paciente1', 'Perez1', 'paciente1@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(13, 'Paciente2', 'Perez2', 'paciente2@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(14, 'Paciente3', 'Perez3', 'paciente3@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(15, 'Paciente4', 'Perez4', 'paciente4@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(16, 'Paciente5', 'Perez5', 'paciente5@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(17, 'Paciente6', 'Perez6', 'paciente6@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(18, 'Paciente7', 'Perez7', 'paciente7@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(19, 'Paciente8', 'Perez8', 'paciente8@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(20, 'Paciente9', 'Perez9', 'paciente9@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO'),
(21, 'Paciente10', 'Perez10', 'paciente10@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO');

-- Administradores
INSERT INTO administrador (id_admin, id_usuario, cargo) VALUES (1, 1, 'Director de Sistemas');

-- Colegiaturas
INSERT INTO colegiatura (id_colegiatura, codigo_colegiatura, fecha_emision, estado) VALUES
(1, 'CMP10001', CURRENT_DATE - 300, 'VIGENTE'),
(2, 'CMP10002', CURRENT_DATE - 300, 'VIGENTE'),
(3, 'CMP10003', CURRENT_DATE - 300, 'VIGENTE'),
(4, 'CMP10004', CURRENT_DATE - 300, 'VIGENTE'),
(5, 'CMP10005', CURRENT_DATE - 300, 'VIGENTE'),
(6, 'CMP10006', CURRENT_DATE - 300, 'VIGENTE'),
(7, 'CMP10007', CURRENT_DATE - 300, 'VIGENTE'),
(8, 'CMP10008', CURRENT_DATE - 300, 'VIGENTE'),
(9, 'CMP10009', CURRENT_DATE - 300, 'VIGENTE'),
(10, 'CMP10010', CURRENT_DATE - 300, 'VIGENTE');

-- Médicos (2 por especialidad)
INSERT INTO medico (id_medico, id_usuario, id_servicio, id_colegiatura, telefono, estado) VALUES
(1, 2, 1, 1, '999888001', 'ACTIVO'),
(2, 3, 1, 2, '999888002', 'ACTIVO'),
(3, 4, 2, 3, '999888003', 'ACTIVO'),
(4, 5, 2, 4, '999888004', 'ACTIVO'),
(5, 6, 3, 5, '999888005', 'ACTIVO'),
(6, 7, 3, 6, '999888006', 'ACTIVO'),
(7, 8, 4, 7, '999888007', 'ACTIVO'),
(8, 9, 4, 8, '999888008', 'ACTIVO'),
(9, 10, 5, 9, '999888009', 'ACTIVO'),
(10, 11, 5, 10, '999888010', 'ACTIVO');

-- Pacientes
INSERT INTO paciente (id_paciente, id_usuario, dni, telefono, direccion, fecha_nacimiento, sexo) VALUES
(1, 12, '45670001', '987654001', 'Av. Principal 1', '1990-01-01', 'FEMENINO'),
(2, 13, '45670002', '987654002', 'Av. Principal 2', '1990-01-02', 'MASCULINO'),
(3, 14, '45670003', '987654003', 'Av. Principal 3', '1990-01-03', 'FEMENINO'),
(4, 15, '45670004', '987654004', 'Av. Principal 4', '1990-01-04', 'MASCULINO'),
(5, 16, '45670005', '987654005', 'Av. Principal 5', '1990-01-05', 'FEMENINO'),
(6, 17, '45670006', '987654006', 'Av. Principal 6', '1990-01-06', 'MASCULINO'),
(7, 18, '45670007', '987654007', 'Av. Principal 7', '1990-01-07', 'FEMENINO'),
(8, 19, '45670008', '987654008', 'Av. Principal 8', '1990-01-08', 'MASCULINO'),
(9, 20, '45670009', '987654009', 'Av. Principal 9', '1990-01-09', 'FEMENINO'),
(10, 21, '45670010', '987654010', 'Av. Principal 10', '1990-01-10', 'MASCULINO');

-- Horarios y Citas para Estadísticas
INSERT INTO horario (id_horario, id_medico, fecha, hora_inicio, hora_fin, disponibilidad) VALUES
(1, 2, CURRENT_DATE - 28, '10:00', '10:30', 'LIBRE'),
(2, 3, CURRENT_DATE - 28, '12:00', '12:30', 'OCUPADO'),
(3, 1, CURRENT_DATE - 27, '08:00', '8:30', 'LIBRE'),
(4, 9, CURRENT_DATE - 27, '08:00', '8:30', 'OCUPADO'),
(5, 4, CURRENT_DATE - 26, '12:30', '13:00', 'OCUPADO'),
(6, 3, CURRENT_DATE - 26, '10:30', '11:00', 'LIBRE'),
(7, 4, CURRENT_DATE - 25, '08:00', '8:30', 'OCUPADO'),
(8, 2, CURRENT_DATE - 25, '10:30', '11:00', 'OCUPADO'),
(9, 8, CURRENT_DATE - 24, '08:30', '09:00', 'OCUPADO'),
(10, 9, CURRENT_DATE - 24, '12:30', '13:00', 'LIBRE'),
(11, 2, CURRENT_DATE - 23, '09:30', '10:00', 'OCUPADO'),
(12, 4, CURRENT_DATE - 23, '11:30', '12:00', 'OCUPADO'),
(13, 6, CURRENT_DATE - 22, '10:30', '11:00', 'LIBRE'),
(14, 5, CURRENT_DATE - 22, '12:00', '12:30', 'LIBRE'),
(15, 3, CURRENT_DATE - 21, '11:30', '12:00', 'LIBRE'),
(16, 6, CURRENT_DATE - 21, '09:00', '9:30', 'OCUPADO'),
(17, 7, CURRENT_DATE - 20, '08:00', '8:30', 'OCUPADO'),
(18, 4, CURRENT_DATE - 20, '11:30', '12:00', 'LIBRE'),
(19, 5, CURRENT_DATE - 19, '09:30', '10:00', 'OCUPADO'),
(20, 10, CURRENT_DATE - 19, '10:00', '10:30', 'LIBRE'),
(21, 9, CURRENT_DATE - 18, '08:00', '8:30', 'OCUPADO'),
(22, 3, CURRENT_DATE - 18, '11:00', '11:30', 'OCUPADO'),
(23, 7, CURRENT_DATE - 17, '11:30', '12:00', 'OCUPADO'),
(24, 2, CURRENT_DATE - 17, '10:30', '11:00', 'OCUPADO'),
(25, 5, CURRENT_DATE - 16, '09:30', '10:00', 'OCUPADO'),
(26, 5, CURRENT_DATE - 16, '09:00', '9:30', 'OCUPADO'),
(27, 9, CURRENT_DATE - 15, '09:00', '9:30', 'OCUPADO'),
(28, 3, CURRENT_DATE - 15, '12:00', '12:30', 'OCUPADO'),
(29, 8, CURRENT_DATE - 14, '08:30', '09:00', 'OCUPADO'),
(30, 4, CURRENT_DATE - 14, '09:00', '9:30', 'OCUPADO'),
(31, 8, CURRENT_DATE - 13, '12:00', '12:30', 'LIBRE'),
(32, 8, CURRENT_DATE - 13, '09:30', '10:00', 'OCUPADO'),
(33, 4, CURRENT_DATE - 12, '09:30', '10:00', 'OCUPADO'),
(34, 6, CURRENT_DATE - 12, '12:30', '13:00', 'OCUPADO'),
(35, 4, CURRENT_DATE - 11, '08:30', '09:00', 'OCUPADO'),
(36, 10, CURRENT_DATE - 11, '09:00', '9:30', 'OCUPADO'),
(37, 2, CURRENT_DATE - 10, '09:00', '9:30', 'OCUPADO'),
(38, 6, CURRENT_DATE - 10, '12:00', '12:30', 'OCUPADO'),
(39, 8, CURRENT_DATE - 9, '12:00', '12:30', 'OCUPADO'),
(40, 4, CURRENT_DATE - 9, '11:00', '11:30', 'OCUPADO'),
(41, 2, CURRENT_DATE - 8, '10:30', '11:00', 'OCUPADO'),
(42, 8, CURRENT_DATE - 8, '08:00', '8:30', 'OCUPADO'),
(43, 6, CURRENT_DATE - 7, '09:00', '9:30', 'LIBRE'),
(44, 9, CURRENT_DATE - 7, '09:30', '10:00', 'LIBRE'),
(45, 5, CURRENT_DATE - 6, '09:00', '9:30', 'OCUPADO'),
(46, 9, CURRENT_DATE - 6, '08:00', '8:30', 'OCUPADO'),
(47, 4, CURRENT_DATE - 5, '11:30', '12:00', 'OCUPADO'),
(48, 4, CURRENT_DATE - 5, '08:00', '8:30', 'OCUPADO'),
(49, 1, CURRENT_DATE - 4, '10:30', '11:00', 'OCUPADO'),
(50, 7, CURRENT_DATE - 4, '11:00', '11:30', 'LIBRE'),
(51, 5, CURRENT_DATE - 3, '08:00', '8:30', 'OCUPADO'),
(52, 1, CURRENT_DATE - 3, '12:30', '13:00', 'LIBRE'),
(53, 1, CURRENT_DATE - 2, '08:00', '8:30', 'OCUPADO'),
(54, 10, CURRENT_DATE - 2, '09:30', '10:00', 'OCUPADO'),
(55, 10, CURRENT_DATE - 1, '12:00', '12:30', 'OCUPADO'),
(56, 7, CURRENT_DATE - 1, '12:30', '13:00', 'OCUPADO'),
(57, 4, CURRENT_DATE, '09:30', '10:00', 'OCUPADO'),
(58, 3, CURRENT_DATE, '11:30', '12:00', 'OCUPADO'),
(59, 1, CURRENT_DATE + 1, '12:00', '12:30', 'OCUPADO'),
(60, 9, CURRENT_DATE + 1, '09:30', '10:00', 'OCUPADO'),
(61, 6, CURRENT_DATE + 2, '09:30', '10:00', 'OCUPADO'),
(62, 9, CURRENT_DATE + 2, '08:00', '8:30', 'OCUPADO'),
(63, 2, CURRENT_DATE + 3, '09:30', '10:00', 'OCUPADO'),
(64, 6, CURRENT_DATE + 3, '10:30', '11:00', 'OCUPADO'),
(65, 2, CURRENT_DATE + 4, '10:00', '10:30', 'OCUPADO'),
(66, 3, CURRENT_DATE + 4, '09:30', '10:00', 'OCUPADO'),
(67, 1, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(68, 2, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(69, 3, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(70, 4, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(71, 5, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(72, 6, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(73, 7, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(74, 8, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(75, 9, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE'),
(76, 10, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE');

INSERT INTO cita (id_cita, id_paciente, id_medico, id_horario, modalidad, estado, motivo, fecha_registro) VALUES
(1, 1, 2, 1, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(2, 2, 3, 2, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(3, 1, 1, 3, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(4, 10, 9, 4, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(5, 8, 4, 5, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(6, 7, 3, 6, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(7, 6, 4, 7, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(8, 6, 2, 8, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(9, 9, 8, 9, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(10, 5, 9, 10, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(11, 1, 2, 11, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(12, 2, 4, 12, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(13, 3, 6, 13, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(14, 2, 5, 14, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(15, 8, 3, 15, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(16, 1, 6, 16, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(17, 5, 7, 17, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(18, 8, 4, 18, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(19, 3, 5, 19, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(20, 7, 10, 20, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(21, 8, 9, 21, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(22, 3, 3, 22, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(23, 10, 7, 23, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(24, 9, 2, 24, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(25, 7, 5, 25, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(26, 9, 5, 26, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(27, 10, 9, 27, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(28, 9, 3, 28, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(29, 1, 8, 29, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(30, 1, 4, 30, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(31, 2, 8, 31, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(32, 9, 8, 32, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(33, 9, 4, 33, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(34, 8, 6, 34, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(35, 4, 4, 35, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(36, 9, 10, 36, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(37, 1, 2, 37, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(38, 2, 6, 38, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(39, 4, 8, 39, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(40, 8, 4, 40, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(41, 7, 2, 41, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(42, 1, 8, 42, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(43, 2, 6, 43, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(44, 8, 9, 44, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(45, 8, 5, 45, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(46, 2, 9, 46, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(47, 3, 4, 47, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(48, 7, 4, 48, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(49, 7, 1, 49, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(50, 9, 7, 50, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(51, 4, 5, 51, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(52, 1, 1, 52, 'PRESENCIAL', 'CANCELADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(53, 9, 1, 53, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(54, 2, 10, 54, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(55, 4, 10, 55, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(56, 10, 7, 56, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(57, 6, 4, 57, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(58, 5, 3, 58, 'PRESENCIAL', 'ATENDIDA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(59, 8, 1, 59, 'PRESENCIAL', 'CONFIRMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(60, 5, 9, 60, 'PRESENCIAL', 'CONFIRMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(61, 5, 6, 61, 'PRESENCIAL', 'CONFIRMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(62, 5, 9, 62, 'PRESENCIAL', 'CONFIRMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(63, 9, 2, 63, 'PRESENCIAL', 'CONFIRMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(64, 4, 6, 64, 'PRESENCIAL', 'CONFIRMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(65, 7, 2, 65, 'PRESENCIAL', 'REPROGRAMADA', 'Motivo de consulta', CURRENT_TIMESTAMP),
(66, 5, 3, 66, 'PRESENCIAL', 'CONFIRMADA', 'Motivo de consulta', CURRENT_TIMESTAMP);

-- =========================================
-- AJUSTE DE SECUENCIAS (Crucial para PostgreSQL)
-- Como insertamos IDs manualmente arriba (1, 2, 3...),
-- las secuencias automáticas (SERIAL) se quedan en 1.
-- Hay que actualizarlas para que el próximo INSERT use el ID correcto.
-- =========================================
SELECT setval('usuario_id_usuario_seq', (SELECT MAX(id_usuario) FROM usuario));
SELECT setval('administrador_id_admin_seq', (SELECT MAX(id_admin) FROM administrador));
SELECT setval('colegiatura_id_colegiatura_seq', (SELECT MAX(id_colegiatura) FROM colegiatura));
SELECT setval('medico_id_medico_seq', (SELECT MAX(id_medico) FROM medico));
SELECT setval('paciente_id_paciente_seq', (SELECT MAX(id_paciente) FROM paciente));
SELECT setval('horario_id_horario_seq', (SELECT MAX(id_horario) FROM horario));
SELECT setval('cita_id_cita_seq', (SELECT MAX(id_cita) FROM cita));

-- =========================================
-- NOTA DE EJECUCIÓN
-- =========================================
-- 1) Crear la base de datos en una sesión aparte:
--       CREATE DATABASE posta_medica;
-- 2) Conectarse a posta_medica y ejecutar este script completo.
-- 3) El usuario de la app (database.properties) debe tener permisos sobre posta_medica.

-- =========================================
-- MIGRACIÓN SOBRE BD EXISTENTE (si ya existe la tabla notificacion con NOT NULL)
-- Ejecutar solo si la BD ya fue creada con la versión anterior:
-- =========================================
-- ALTER TABLE notificacion ALTER COLUMN id_cita DROP NOT NULL;
