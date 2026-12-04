-- =====================================================================
-- Migración correctiva para bases de datos creadas antes de APF3.
-- Ejecutar UNA sola vez sobre melaminastock_db.
--
-- Corrige:
--   1. Columna obsoleta orden_trabajo.numero_ot y códigos de OT vacíos.
--   2. Tildes corruptas en los datos de demostración.
--   3. Clave foránea de retazo.orden_trabajo_id sin ON DELETE SET NULL.
--   4. Columna movimiento.motivo que no está mapeada en la entidad.
--   5. Stock de los 3 movimientos de demostración que no se aplicó al sembrar.
-- =====================================================================
USE melaminastock_db;

-- 1. Recuperar el código de la OT desde la columna antigua
SET @tiene_numero_ot = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'orden_trabajo'
      AND COLUMN_NAME = 'numero_ot'
);

SET @sql = IF(@tiene_numero_ot > 0,
    'UPDATE orden_trabajo SET codigo = numero_ot WHERE codigo IS NULL OR codigo = ''''',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(@tiene_numero_ot > 0,
    'ALTER TABLE orden_trabajo DROP COLUMN numero_ot',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Unicidad del código de la orden de trabajo
SET @tiene_uk_codigo = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'orden_trabajo'
      AND INDEX_NAME = 'uk_orden_trabajo_codigo'
);
SET @sql = IF(@tiene_uk_codigo = 0,
    'ALTER TABLE orden_trabajo ADD CONSTRAINT uk_orden_trabajo_codigo UNIQUE (codigo)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2. Corrección de textos de demostración
UPDATE material SET nombre = 'Tablero Melamina Roble Santana 18mm (2.15 x 2.44 m)'
WHERE codigo = 'TAB-ROB-18';
UPDATE material SET nombre = 'Corredera Telescópica Pesada 45cm Zincada'
WHERE codigo = 'HER-COR-45';
UPDATE material SET nombre = 'Clóset 3 Puertas y 2 Cajones Roble'
WHERE codigo = 'MUE-CLO-01';
UPDATE orden_trabajo SET cliente = 'Juan Carlos Pérez'
WHERE codigo = 'OT-2026-002';

-- 3. Alinear la clave foránea de retazo con el script de creación
SET @fk_retazo_ot = (
    SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'retazo'
      AND COLUMN_NAME = 'orden_trabajo_id'
      AND REFERENCED_TABLE_NAME = 'orden_trabajo'
    LIMIT 1
);
SET @sql = IF(@fk_retazo_ot IS NOT NULL,
    CONCAT('ALTER TABLE retazo DROP FOREIGN KEY `', @fk_retazo_ot, '`'),
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @tiene_fk_retazo_ot = (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'retazo'
      AND CONSTRAINT_NAME = 'fk_retazo_ot'
);
SET @sql = IF(@tiene_fk_retazo_ot = 0,
    'ALTER TABLE retazo ADD CONSTRAINT fk_retazo_ot FOREIGN KEY (orden_trabajo_id) REFERENCES orden_trabajo(id) ON DELETE SET NULL',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 4. Quitar la columna no mapeada por la entidad Movimiento
SET @tiene_motivo = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'movimiento'
      AND COLUMN_NAME = 'motivo'
);
SET @sql = IF(@tiene_motivo > 0,
    'ALTER TABLE movimiento DROP COLUMN motivo',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 5. Cuadrar el stock con los 3 movimientos de demostración.
--    Solo se ejecuta si la tabla tiene exactamente esos 3 movimientos.
UPDATE material m
SET m.stock_actual = m.stock_actual + (
    SELECT COALESCE(SUM(CASE WHEN mo.tipo = 'ENTRADA' THEN mo.cantidad ELSE -mo.cantidad END), 0)
    FROM movimiento mo
    WHERE mo.material_id = m.id
)
WHERE m.codigo IN ('TAB-BLA-18', 'TAP-BLA-22')
  AND (SELECT COUNT(*) FROM movimiento) = 3;
