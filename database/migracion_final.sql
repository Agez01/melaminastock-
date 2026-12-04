-- Conserva los registros de las bases creadas durante el APF3.
USE melaminastock_db;
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'material' AND column_name = 'activo'), 'SELECT 1', 'ALTER TABLE material ADD COLUMN activo BOOLEAN NOT NULL DEFAULT TRUE');
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

-- Sustituye la FK anterior en una sola operación sin eliminar las filas.
SET @fk = (
    SELECT k.constraint_name FROM information_schema.key_column_usage k
    JOIN information_schema.referential_constraints r
      ON r.constraint_schema = k.constraint_schema AND r.table_name = k.table_name
      AND r.constraint_name = k.constraint_name
    WHERE k.table_schema = DATABASE() AND k.table_name = 'movimiento'
      AND k.column_name = 'material_id' AND k.referenced_table_name = 'material'
      AND r.delete_rule = 'CASCADE' LIMIT 1
);
SET @ddl = IF(@fk IS NULL, 'SELECT 1', CONCAT('ALTER TABLE movimiento DROP FOREIGN KEY `', REPLACE(@fk, '`', '``'), '`, ADD CONSTRAINT fk_movimiento_material_historial FOREIGN KEY (material_id) REFERENCES material(id) ON DELETE RESTRICT'));
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

-- Sustituye la FK anterior en una sola operación sin eliminar las filas.
SET @fk = (
    SELECT k.constraint_name FROM information_schema.key_column_usage k
    JOIN information_schema.referential_constraints r
      ON r.constraint_schema = k.constraint_schema AND r.table_name = k.table_name
      AND r.constraint_name = k.constraint_name
    WHERE k.table_schema = DATABASE() AND k.table_name = 'retazo'
      AND k.column_name = 'material_id' AND k.referenced_table_name = 'material'
      AND r.delete_rule = 'CASCADE' LIMIT 1
);
SET @ddl = IF(@fk IS NULL, 'SELECT 1', CONCAT('ALTER TABLE retazo DROP FOREIGN KEY `', REPLACE(@fk, '`', '``'), '`, ADD CONSTRAINT fk_retazo_material_historial FOREIGN KEY (material_id) REFERENCES material(id) ON DELETE RESTRICT'));
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

-- Responsable y observación de cada movimiento (los registros anteriores quedan en NULL).
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'movimiento' AND column_name = 'usuario'), 'SELECT 1', 'ALTER TABLE movimiento ADD COLUMN usuario VARCHAR(50) NULL');
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'movimiento' AND column_name = 'observacion'), 'SELECT 1', 'ALTER TABLE movimiento ADD COLUMN observacion VARCHAR(255) NULL');
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

-- Gestión de órdenes de trabajo: descripción, fecha de inicio y estado.
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'orden_trabajo' AND column_name = 'descripcion'), 'SELECT 1', 'ALTER TABLE orden_trabajo ADD COLUMN descripcion VARCHAR(255) NULL');
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'orden_trabajo' AND column_name = 'fecha_inicio'), 'SELECT 1', 'ALTER TABLE orden_trabajo ADD COLUMN fecha_inicio DATE NULL');
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

-- Las órdenes que ya existían seguían recibiendo salidas: al agregar el estado quedan EN_PROCESO.
SET @nuevo_estado = NOT EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'orden_trabajo' AND column_name = 'estado');
SET @ddl = IF(@nuevo_estado, 'ALTER TABLE orden_trabajo ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT ''PENDIENTE''', 'SELECT 1');
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;
SET @ddl = IF(@nuevo_estado, 'UPDATE orden_trabajo SET estado = ''EN_PROCESO'', fecha_inicio = COALESCE(fecha_inicio, CURDATE())', 'SELECT 1');
PREPARE migrar FROM @ddl;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

