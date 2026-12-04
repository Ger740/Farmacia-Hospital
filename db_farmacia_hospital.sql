CREATE DATABASE IF NOT EXISTS db_farmacia_hospital
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_farmacia_hospital;

CREATE TABLE IF NOT EXISTS pacientes (
    id_paciente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    ci VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS medicos (
    id_medico INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    especialidad VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS farmaceuticos (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    matricula VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS medicamentos (
    id_medicamento INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255),
    stock_minimo INT NOT NULL DEFAULT 10,
    CONSTRAINT chk_stock_minimo CHECK (stock_minimo >= 0)
);

CREATE TABLE IF NOT EXISTS lotes (
    id_lote INT AUTO_INCREMENT PRIMARY KEY,
    id_medicamento INT NOT NULL,
    numero_lote VARCHAR(60) NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    cantidad INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_lotes_medicamento FOREIGN KEY (id_medicamento) REFERENCES medicamentos(id_medicamento),
    CONSTRAINT uq_lote_medicamento UNIQUE (id_medicamento, numero_lote),
    CONSTRAINT chk_lote_cantidad CHECK (cantidad >= 0)
);

CREATE TABLE IF NOT EXISTS recetas_medicas (
    id_receta INT AUTO_INCREMENT PRIMARY KEY,
    fecha_emision DATE NOT NULL,
    estado ENUM('VIGENTE', 'DISPENSADA', 'VENCIDA', 'ANULADA') NOT NULL DEFAULT 'VIGENTE',
    id_paciente INT NOT NULL,
    id_medico INT NOT NULL,
    CONSTRAINT fk_recetas_paciente FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente),
    CONSTRAINT fk_recetas_medico FOREIGN KEY (id_medico) REFERENCES medicos(id_medico)
);

CREATE TABLE IF NOT EXISTS detalle_receta (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_receta INT NOT NULL,
    id_medicamento INT NOT NULL,
    cantidad_prescrita INT NOT NULL,
    posologia VARCHAR(200),
    CONSTRAINT fk_det_receta_receta FOREIGN KEY (id_receta) REFERENCES recetas_medicas(id_receta),
    CONSTRAINT fk_det_receta_medicamento FOREIGN KEY (id_medicamento) REFERENCES medicamentos(id_medicamento),
    CONSTRAINT uq_receta_medicamento UNIQUE (id_receta, id_medicamento),
    CONSTRAINT chk_cantidad_prescrita CHECK (cantidad_prescrita > 0)
);

CREATE TABLE IF NOT EXISTS dispensaciones (
    id_dispensacion INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_receta INT NOT NULL,
    id_farmaceutico INT NOT NULL,
    CONSTRAINT fk_dispensaciones_receta FOREIGN KEY (id_receta) REFERENCES recetas_medicas(id_receta),
    CONSTRAINT fk_dispensaciones_farmaceutico FOREIGN KEY (id_farmaceutico) REFERENCES farmaceuticos(id_usuario)
);

CREATE TABLE IF NOT EXISTS detalle_dispensacion (
    id_detalle_dispensacion INT AUTO_INCREMENT PRIMARY KEY,
    id_dispensacion INT NOT NULL,
    id_medicamento INT NOT NULL,
    id_lote INT NOT NULL,
    cantidad_entregada INT NOT NULL,
    CONSTRAINT fk_det_disp_dispensacion FOREIGN KEY (id_dispensacion) REFERENCES dispensaciones(id_dispensacion),
    CONSTRAINT fk_det_disp_medicamento FOREIGN KEY (id_medicamento) REFERENCES medicamentos(id_medicamento),
    CONSTRAINT fk_det_disp_lote FOREIGN KEY (id_lote) REFERENCES lotes(id_lote),
    CONSTRAINT uq_disp_med_lote UNIQUE (id_dispensacion, id_medicamento, id_lote),
    CONSTRAINT chk_cantidad_entregada CHECK (cantidad_entregada > 0)
);

CREATE TABLE IF NOT EXISTS alertas (
    id_alerta INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(40) NOT NULL,
    mensaje VARCHAR(255) NOT NULL,
    fecha DATE NOT NULL DEFAULT (CURRENT_DATE),
    atendida BOOLEAN NOT NULL DEFAULT FALSE,
    id_medicamento INT NULL,
    id_lote INT NULL,
    CONSTRAINT fk_alertas_medicamento FOREIGN KEY (id_medicamento) REFERENCES medicamentos(id_medicamento) ON DELETE SET NULL,
    CONSTRAINT fk_alertas_lote FOREIGN KEY (id_lote) REFERENCES lotes(id_lote) ON DELETE SET NULL
);

-- ============================================================================
-- DATOS DE PRUEBA INICIALES (Para probar inmediatamente en Web y Escritorio)
-- ============================================================================
INSERT IGNORE INTO pacientes (id_paciente, nombre, ci) VALUES
(1, 'Carlos Mamani Quispe', '8452190 LP'),
(2, 'Ana Lucia Mendoza', '6734912 CB'),
(3, 'Jorge Luis Flores', '9120455 SC');

INSERT IGNORE INTO medicos (id_medico, nombre, especialidad) VALUES
(1, 'Dra. Elena Vargas', 'Medicina General'),
(2, 'Dr. Roberto Salinas', 'Medicina Interna');

INSERT IGNORE INTO farmaceuticos (id_usuario, nombre, matricula) VALUES
(1, 'Lic. Sofía Paredes', 'FARM-2026-01'),
(2, 'Lic. Diego Rojas', 'FARM-2026-02');

INSERT IGNORE INTO medicamentos (id_medicamento, nombre, descripcion, stock_minimo) VALUES
(1, 'Paracetamol 500mg', 'Analgésico y antipirético en tabletas', 20),
(2, 'Amoxicilina 500mg', 'Antibiótico de amplio espectro en cápsulas', 15),
(3, 'Ibuprofeno 400mg', 'Antiinflamatorio no esteroideo (AINE)', 15),
(4, 'Omeprazol 20mg', 'Inhibidor de la bomba de protones', 10);

INSERT IGNORE INTO lotes (id_l
ote, id_medicamento, numero_lote, fecha_vencimiento, cantidad) VALUES
(1, 1, 'LOT-PAR-001', DATE_ADD(CURRENT_DATE, INTERVAL 18 DAY), 45),
(2, 1, 'LOT-PAR-002', DATE_ADD(CURRENT_DATE, INTERVAL 240 DAY), 80),
(3, 2, 'LOT-AMX-010', DATE_ADD(CURRENT_DATE, INTERVAL 180 DAY), 12),
(4, 3, 'LOT-IBU-005', DATE_ADD(CURRENT_DATE, INTERVAL 300 DAY), 60),
(5, 4, 'LOT-OME-003', DATE_ADD(CURRENT_DATE, INTERVAL 12 DAY), 8);

INSERT IGNORE INTO recetas_medicas (id_receta, fecha_emision, estado, id_paciente, id_medico) VALUES
(1, CURRENT_DATE, 'VIGENTE', 1, 1),
(2, CURRENT_DATE, 'VIGENTE', 2, 2);

INSERT IGNORE INTO detalle_receta (id_detalle, id_receta, id_medicamento, cantidad_prescrita, posologia) VALUES
(1, 1, 1, 10, '1 tableta cada 8 horas por 3 días'),
(2, 2, 2, 6, '1 cápsula cada 8 horas por 2 días');
