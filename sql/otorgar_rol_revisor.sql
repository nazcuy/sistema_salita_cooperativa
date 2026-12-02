-- Reemplazá 123 por el ID del usuario que debe revisar relevamientos.
INSERT INTO app.rol_global_usuario (usuario_id, rol)
VALUES (123, 'REVISOR')
ON CONFLICT (usuario_id, rol) DO NOTHING;

-- Para quitar el rol posteriormente, ejecutar:
-- DELETE FROM app.rol_global_usuario WHERE usuario_id = 123 AND rol = 'REVISOR';
