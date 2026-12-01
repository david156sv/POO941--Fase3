-- Ejecute con la base existente seleccionada antes de desplegar la versión web.
-- NULL conserva los permisos predeterminados del rol para las cuentas existentes.
SET @sql_permisos = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'usuario'
              AND column_name = 'permisos_paginas'),
    'SELECT ''La columna permisos_paginas ya existe''',
    'ALTER TABLE usuario ADD COLUMN permisos_paginas INT UNSIGNED NULL DEFAULT NULL'
);
PREPARE migracion_permisos FROM @sql_permisos;
EXECUTE migracion_permisos;
DEALLOCATE PREPARE migracion_permisos;
