SET search_path TO app, public;

-- Crea una nueva versión BORRADOR del cuestionario inicial.
-- La versión publicada anterior se conserva sin modificaciones para
-- proteger el historial de relevamientos ya registrados.
DO $migration$
DECLARE
    v_formulario_id BIGINT;
    v_usuario_id BIGINT;
    v_version_id BIGINT;
    v_pregunta_id BIGINT;
BEGIN
    SELECT f.id
      INTO v_formulario_id
      FROM app.formulario f
     WHERE f.codigo = 'RELEVAMIENTO_GENERAL_234107'
       AND f.tipo = 'INICIAL'
       AND f.activo = TRUE
     ORDER BY f.id
     LIMIT 1;

    IF v_formulario_id IS NULL THEN
        RAISE EXCEPTION 'No se encontró el formulario INICIAL activo RELEVAMIENTO_GENERAL_234107';
    END IF;

    SELECT fv.creada_por_usuario_id
      INTO v_usuario_id
      FROM app.formulario_version fv
     WHERE fv.formulario_id = v_formulario_id
     ORDER BY fv.numero_version DESC, fv.id DESC
     LIMIT 1;

    IF v_usuario_id IS NULL THEN
        RAISE EXCEPTION 'No se encontró un usuario creador para el formulario inicial';
    END IF;

    INSERT INTO app.formulario_version (
        formulario_id,
        numero_version,
        instrucciones,
        estado,
        fecha_publicacion,
        creada_por_usuario_id
    )
    VALUES (
        v_formulario_id,
        (SELECT COALESCE(MAX(numero_version), 0) + 1
           FROM app.formulario_version
          WHERE formulario_id = v_formulario_id),
        'Relevamiento inicial. Registrar una ficha individual por cada persona entrevistada. Los datos de identificación (apellido, nombre y año de nacimiento) se mantienen en Persona; el teléfono se registra como Contacto. Registrar una sola vez por hogar y visita la cantidad de habitantes mayores y menores en la sección de datos compartidos del hogar. Todas las preguntas de este cuestionario pertenecen al relevamiento inicial.',
        'BORRADOR',
        NULL,
        v_usuario_id
    )
    RETURNING id INTO v_version_id;

    -- 1. Procedencia: opciones cerradas y respuesta obligatoria.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'PROCEDENCIA', 'Procedencia',
        'Seleccionar una opción. Si no se obtuvo una respuesta, elegir el motivo correspondiente.',
        'SELECCION_UNICA', 'PERSONA', 1, TRUE
    ) RETURNING id INTO v_pregunta_id;

    INSERT INTO app.pregunta_opcion (pregunta_id, codigo, etiqueta, orden) VALUES
        (v_pregunta_id, 'GBA', 'GBA', 1),
        (v_pregunta_id, 'CABA', 'CABA', 2),
        (v_pregunta_id, 'INTERIOR', 'Interior', 3),
        (v_pregunta_id, 'EXTERIOR', 'Exterior', 4),
        (v_pregunta_id, 'NO_QUIERE_RESPONDER', 'No quiere responder', 5),
        (v_pregunta_id, 'NO_SE_LE_PREGUNTO', 'No se le preguntó', 6);

    -- 2. Situación laboral: lista cerrada obligatoria con observaciones por respuesta.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'SITUACION_LABORAL', 'Situación laboral actual',
        'Seleccionar una única opción. El campo Observaciones permite ampliar la respuesta.',
        'SELECCION_UNICA', 'PERSONA', 2, TRUE
    ) RETURNING id INTO v_pregunta_id;

    INSERT INTO app.pregunta_opcion (pregunta_id, codigo, etiqueta, orden) VALUES
        (v_pregunta_id, 'EN_BLANCO', 'En blanco', 1),
        (v_pregunta_id, 'EN_NEGRO', 'En negro', 2),
        (v_pregunta_id, 'CHANGA', 'Changa', 3),
        (v_pregunta_id, 'DESOCUPADO', 'Desocupado', 4),
        (v_pregunta_id, 'JUBILADO', 'Jubilado', 5),
        (v_pregunta_id, 'OTROS', 'Otros', 6),
        (v_pregunta_id, 'NO_QUIERE_RESPONDER', 'No quiere responder', 7),
        (v_pregunta_id, 'NO_SE_LE_PREGUNTO', 'No se le preguntó', 8);

    -- 3. Lugar de trabajo.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'LUGAR_TRABAJO', 'Lugar de trabajo',
        'Indicar el lugar de trabajo cuando corresponda.',
        'TEXTO', 'PERSONA', 3, FALSE
    );

    -- 4. Rama.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'RAMA', 'Rama',
        'Indicar la rama o actividad.',
        'TEXTO', 'PERSONA', 4, FALSE
    );

    -- 5. Observaciones laborales del cuestionario original.
    -- Además, cada respuesta admite su propio campo observaciones opcional.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'OBSERVACIONES_TRABAJO', 'Observaciones',
        'Observaciones adicionales sobre la situación laboral.',
        'TEXTO', 'PERSONA', 5, FALSE
    );

    -- 6. Situación educativa: lista cerrada obligatoria.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'SITUACION_EDUCATIVA', 'Situación educativa actual',
        'Seleccionar una única opción. Se conservan las siglas originales del cuestionario. El campo Observaciones permite ampliar la respuesta.',
        'SELECCION_UNICA', 'PERSONA', 6, TRUE
    ) RETURNING id INTO v_pregunta_id;

    INSERT INTO app.pregunta_opcion (pregunta_id, codigo, etiqueta, orden) VALUES
        (v_pregunta_id, 'PI', 'PI', 1),
        (v_pregunta_id, 'PC', 'PC', 2),
        (v_pregunta_id, 'SI', 'SI', 3),
        (v_pregunta_id, 'SC', 'SC', 4),
        (v_pregunta_id, 'TI', 'TI', 5),
        (v_pregunta_id, 'TC', 'TC', 6),
        (v_pregunta_id, 'UI', 'UI', 7),
        (v_pregunta_id, 'UC', 'UC', 8),
        (v_pregunta_id, 'NO_QUIERE_RESPONDER', 'No quiere responder', 9),
        (v_pregunta_id, 'NO_SE_LE_PREGUNTO', 'No se le preguntó', 10);

    -- 7. Conciencia: pregunta abierta individual.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'OPINION_SITUACION_PAIS', '¿Qué piensa de la situación del país?',
        'Registrar la respuesta de esta persona.',
        'TEXTO', 'PERSONA', 7, FALSE
    );

    -- 8. Conciencia: pregunta abierta individual.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'PROPUESTAS_MEJORA', '¿Qué hay que hacer para mejorar la situación actual?',
        'Registrar la respuesta de esta persona.',
        'TEXTO', 'PERSONA', 8, FALSE
    );

    -- 9. Conciencia: pregunta abierta individual.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'EXPERIENCIA_ORGANIZACION', '¿Tenés experiencia de organización en el barrio o en el trabajo?',
        'Registrar la respuesta de esta persona.',
        'TEXTO', 'PERSONA', 9, FALSE
    );

    -- 10. Acuerdos: se admite seleccionar más de una alternativa.
    -- Las opciones de falta de respuesta se validan como excluyentes en el servicio.
    INSERT INTO app.pregunta (
        formulario_version_id, codigo, enunciado, texto_ayuda,
        tipo_respuesta, alcance, orden, es_obligatoria
    ) VALUES (
        v_version_id, 'ACUERDO_PARA', 'Hay acuerdo para',
        'Se pueden seleccionar varias alternativas. "No quiere responder" y "No se le preguntó" son excluyentes y deben elegirse solas.',
        'SELECCION_MULTIPLE', 'PERSONA', 10, TRUE
    ) RETURNING id INTO v_pregunta_id;

    INSERT INTO app.pregunta_opcion (pregunta_id, codigo, etiqueta, orden) VALUES
        (v_pregunta_id, 'MESA_POLITICA', 'Mesa Política', 1),
        (v_pregunta_id, 'SALUD', 'Salud', 2),
        (v_pregunta_id, 'EDUCACION', 'Educación', 3),
        (v_pregunta_id, 'OLLA', 'Olla', 4),
        (v_pregunta_id, 'NO_QUIERE_RESPONDER', 'No quiere responder', 5),
        (v_pregunta_id, 'NO_SE_LE_PREGUNTO', 'No se le preguntó', 6);
END
$migration$;
