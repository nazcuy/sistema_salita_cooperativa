SET search_path TO app, public;

-- Una ficha AMPLIADA conserva una referencia explícita a la ficha INICIAL
-- validada que habilitó la revisita. Las fichas históricas y las iniciales
-- existentes mantienen NULL.
ALTER TABLE app.relevamiento
    ADD COLUMN relevamiento_inicial_id BIGINT;

ALTER TABLE app.relevamiento
    ADD CONSTRAINT fk_relevamiento_inicial_origen
        FOREIGN KEY (relevamiento_inicial_id)
        REFERENCES app.relevamiento (id)
        ON DELETE RESTRICT,
    ADD CONSTRAINT chk_relevamiento_inicial_no_autorreferencia
        CHECK (relevamiento_inicial_id IS NULL OR relevamiento_inicial_id <> id);

CREATE INDEX idx_relevamiento_inicial_origen
    ON app.relevamiento (relevamiento_inicial_id)
    WHERE relevamiento_inicial_id IS NOT NULL;

-- La unicidad por visita y hogar se mantiene en la capa de servicio para
-- producir un HTTP 409 explicativo. El índice anterior de V7 continúa vigente.
