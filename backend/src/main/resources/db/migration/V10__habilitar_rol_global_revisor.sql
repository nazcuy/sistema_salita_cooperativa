-- Incorpora el rol global de revisión sin modificar los roles de cuadrilla.
ALTER TABLE app.rol_global_usuario
    DROP CONSTRAINT chk_rol_global_usuario;

ALTER TABLE app.rol_global_usuario
    ADD CONSTRAINT chk_rol_global_usuario
    CHECK (rol IN ('ADMINISTRADOR', 'REVISOR'));
