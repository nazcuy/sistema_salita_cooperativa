SET search_path TO app, public;

CREATE UNIQUE INDEX uq_asignacion_territorial_vigente
    ON app.asignacion_territorial (cuadrilla_id, barrio_id)
    WHERE fecha_hasta IS NULL;