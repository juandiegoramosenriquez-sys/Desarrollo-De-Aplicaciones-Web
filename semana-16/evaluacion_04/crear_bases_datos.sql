CREATE DATABASE IF NOT EXISTS bd_socio;
CREATE DATABASE IF NOT EXISTS bd_plan;
CREATE DATABASE IF NOT EXISTS bd_membresia;

USE bd_socio;

CREATE TABLE IF NOT EXISTS socios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(9),
    estado VARCHAR(10) NOT NULL
);

INSERT INTO socios (dni, nombres, apellidos, correo, telefono, estado) VALUES
('60004665', 'Juan Diego', 'Ramos Enriquez', 'juandiego@gmail.com', '906759645', 'ACTIVO');

USE bd_plan;

CREATE TABLE IF NOT EXISTS planes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    precio DECIMAL(10,2) NOT NULL,
    duracion_meses INT NOT NULL,
    estado VARCHAR(10) NOT NULL
);

INSERT INTO planes (nombre, descripcion, precio, duracion_meses, estado) VALUES
('Plan Mensual', 'Sala de maquinas', 120.00, 1, 'ACTIVO'),
('Plan Anual', 'Sala de maquinas, clases grupales y piscina', 1100.00, 12, 'ACTIVO');

USE bd_membresia;

CREATE TABLE IF NOT EXISTS membresias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_socio BIGINT NOT NULL,
    id_plan BIGINT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    estado VARCHAR(10) NOT NULL
);

INSERT INTO membresias (id_socio, id_plan, fecha_inicio, fecha_fin, estado) VALUES
(1, 1, '2026-12-01', '2027-01-01', 'ACTIVA');
