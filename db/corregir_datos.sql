-- Repara los datos de la tabla enfermedades. Ejecutar una sola vez, completo.
-- Todo va en una transacción: si una comprobación falla, no se guarda nada.
-- Se usa chr() para no depender de la codificación con la que se abra este archivo:
--   chr(65533) = carácter dañado, chr(209) = Ñ, chr(1105) = ё, chr(160) = espacio duro
BEGIN;

-- Copia de seguridad (si ya existe, el script se detiene aquí)
CREATE TABLE enfermedades_respaldo AS TABLE enfermedades;

-- Dos casos que no siguen la regla general: LARINGEO y NIÑO
UPDATE enfermedades
SET descripcion = replace(replace(descripcion,
        'LAR' || chr(65533) || 'INGEO', 'LARINGEO'),
        'N' || chr(1105) || 'O', 'NI' || chr(209) || 'O')
WHERE descripcion LIKE '%LAR' || chr(65533) || 'INGEO%'
   OR descripcion LIKE '%N' || chr(1105) || 'O%';

-- En el resto de palabras dañadas siempre falta una Ñ
UPDATE enfermedades
SET descripcion = replace(descripcion, chr(65533), chr(209))
WHERE descripcion LIKE '%' || chr(65533) || '%';

-- Espacios duros y espacios sobrantes en los extremos
UPDATE enfermedades
SET descripcion = btrim(replace(descripcion, chr(160), ' ')),
    grupo = btrim(grupo)
WHERE descripcion <> btrim(replace(descripcion, chr(160), ' '))
   OR grupo <> btrim(grupo);

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM enfermedades
               WHERE descripcion LIKE '%' || chr(65533) || '%'
                  OR descripcion LIKE '%' || chr(1105) || '%'
                  OR grupo <> btrim(grupo)) THEN
        RAISE EXCEPTION 'Quedan datos sin corregir';
    END IF;
    IF (SELECT count(*) FROM enfermedades) <> (SELECT count(*) FROM enfermedades_respaldo) THEN
        RAISE EXCEPTION 'Cambió el número de registros';
    END IF;
END $$;

COMMIT;

-- Para deshacer:
--   UPDATE enfermedades e SET descripcion = r.descripcion, grupo = r.grupo
--   FROM enfermedades_respaldo r WHERE r.id = e.id;
-- Cuando todo esté comprobado:
--   DROP TABLE enfermedades_respaldo;
