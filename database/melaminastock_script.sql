-- =====================================================================
-- PROYECTO: Sistema Web para la Gestión y Control de Inventarios
--          de Muebles de Melamina (MelaminaStock)
-- CURSO:   Marcos de Desarrollo Web (Sección 20799)
-- AVANCE:  Avance de Proyecto Final N.° 3 (APF3)
--
-- IMPORTANTE: este script reinicia el esquema. Elimina las tablas
-- existentes de melaminastock_db y vuelve a crearlas con los datos
-- de demostración. Para conservar datos use migracion_apf3.sql.
-- =====================================================================

-- 1. Creación de la base de datos
CREATE DATABASE IF NOT EXISTS melaminastock_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE melaminastock_db;

-- 2. Limpieza ordenada del esquema anterior
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS retazo;
DROP TABLE IF EXISTS movimiento;
DROP TABLE IF EXISTS orden_trabajo;
DROP TABLE IF EXISTS material;
SET FOREIGN_KEY_CHECKS = 1;

-- 3. Tabla: material
CREATE TABLE material (
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    unidad_medida VARCHAR(30) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- 4. Tabla: orden_trabajo
--    estado: PENDIENTE, EN_PROCESO o TERMINADA. Solo EN_PROCESO acepta salidas y retazos.
CREATE TABLE orden_trabajo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    cliente VARCHAR(150) NOT NULL,
    descripcion VARCHAR(255) NULL,
    fecha_inicio DATE NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
) ENGINE=InnoDB;

-- 5. Tabla: movimiento
CREATE TABLE movimiento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    material_id INT NOT NULL,
    orden_trabajo_id INT NULL,
    tipo VARCHAR(30) NOT NULL,
    cantidad INT NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario VARCHAR(50) NULL,       -- responsable (usuario que inició sesión)
    observacion VARCHAR(255) NULL,  -- proveedor, guía o detalle de uso
    CONSTRAINT fk_movimiento_material FOREIGN KEY (material_id)
        REFERENCES material(id) ON DELETE RESTRICT,
    CONSTRAINT fk_movimiento_ot FOREIGN KEY (orden_trabajo_id)
        REFERENCES orden_trabajo(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Tabla: retazo
CREATE TABLE retazo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    material_id INT NOT NULL,
    orden_trabajo_id INT NULL,
    largo_mm DOUBLE NOT NULL,
    ancho_mm DOUBLE NOT NULL,
    espesor_mm DOUBLE NOT NULL DEFAULT 18,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    ubicacion VARCHAR(100) DEFAULT 'Almacén',
    CONSTRAINT fk_retazo_material FOREIGN KEY (material_id)
        REFERENCES material(id) ON DELETE RESTRICT,
    CONSTRAINT fk_retazo_ot FOREIGN KEY (orden_trabajo_id)
        REFERENCES orden_trabajo(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- =====================================================================
-- 7. Inserción de datos iniciales realistas (semilla para pruebas)
-- =====================================================================
INSERT INTO material (codigo, nombre, tipo, unidad_medida, stock_actual, stock_minimo) VALUES
('TAB-BLA-18', 'Tablero Melamina Blanco 18mm (2.14 x 2.44 m)', 'MATERIA_PRIMA', 'plancha', 15, 5),
('TAB-ROB-18', 'Tablero Melamina Roble Santana 18mm (2.15 x 2.44 m)', 'MATERIA_PRIMA', 'plancha', 3, 5),
('TAP-BLA-22', 'Tapacanto Delgado Blanco 22mm x 0.45mm', 'MATERIA_PRIMA', 'metro', 180, 50),
('HER-BIS-35', 'Bisagra Cangrejo Cierre Lento 35mm', 'MATERIA_PRIMA', 'par', 45, 20),
('HER-COR-45', 'Corredera Telescópica Pesada 45cm Zincada', 'MATERIA_PRIMA', 'par', 6, 10),
('FIJ-TOR-50', 'Tornillo Spax Autorroscante 4x50mm (x500)', 'MATERIA_PRIMA', 'caja', 12, 5),
('MUE-CLO-01', 'Clóset 3 Puertas y 2 Cajones Roble', 'PRODUCTO_TERMINADO', 'unidad', 2, 1),
('MUE-ESC-01', 'Escritorio Juvenil con Cajonera Blanco', 'PRODUCTO_TERMINADO', 'unidad', 1, 2);

-- Las órdenes de demostración quedan EN_PROCESO para poder registrar salidas y retazos.
INSERT INTO orden_trabajo (codigo, cliente, fecha_inicio, estado) VALUES
('OT-2026-001', 'Inmobiliaria Los Sauces SAC', CURDATE(), 'EN_PROCESO'),
('OT-2026-002', 'Juan Carlos Pérez', CURDATE(), 'EN_PROCESO'),
('OT-2026-003', 'Condominio Vista Verde', CURDATE(), 'EN_PROCESO');

-- Los movimientos y retazos de demostración los inserta la aplicación
-- al arrancar (MovimientoService y RetazoService) si sus tablas están vacías.
