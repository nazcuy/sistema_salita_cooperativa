package com.salita.cooperativa.backend.territorio.geometrias.application;

import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class GeometriaTerritorialService {

  private record Configuracion(String tabla, String columna, String tipoPostgis) {}

  // Los nombres SQL son constantes internas. Nunca se interpolan valores enviados por el cliente.
  private static final Map<String, Configuracion> CONFIGURACIONES =
      Map.of(
          "BARRIO", new Configuracion("barrio", "geometria", "ST_MultiPolygon"),
          "CUADRICULA", new Configuracion("cuadricula", "geometria", "ST_MultiPolygon"),
          "MANZANA", new Configuracion("manzana", "geometria", "ST_MultiPolygon"),
          "CUADRA", new Configuracion("cuadra", "geometria", "ST_MultiLineString"),
          "FRENTE", new Configuracion("frente", "geometria", "ST_Point"),
          "CASA", new Configuracion("casa", "ubicacion", "ST_Point"));

  private static final String LISTAR_SQL =
      """
      WITH geometrias AS (
        SELECT jsonb_build_object(
          'type', 'Feature',
          'id', 'BARRIO:' || b.id::text,
          'properties', jsonb_build_object(
            'entidadTipo', 'BARRIO', 'entidadId', b.id,
            'nombre', b.codigo || ' · ' || b.nombre,
            'barrioId', b.id, 'origen', 'postgis', 'actualizadoEn', b.updated_at
          ),
          'geometry', ST_AsGeoJSON(b.geometria, 7)::jsonb
        ) AS feature
        FROM app.barrio b
        WHERE b.activo = TRUE AND b.geometria IS NOT NULL

        UNION ALL

        SELECT jsonb_build_object(
          'type', 'Feature',
          'id', 'CUADRICULA:' || q.id::text,
          'properties', jsonb_build_object(
            'entidadTipo', 'CUADRICULA', 'entidadId', q.id,
            'nombre', 'Cuadrícula ' || q.numero,
            'barrioId', b.id, 'cuadriculaId', q.id,
            'origen', 'postgis', 'actualizadoEn', q.updated_at
          ),
          'geometry', ST_AsGeoJSON(q.geometria, 7)::jsonb
        ) AS feature
        FROM app.cuadricula q
        JOIN app.barrio b ON b.id = q.barrio_id
        WHERE q.activo = TRUE AND b.activo = TRUE AND q.geometria IS NOT NULL

        UNION ALL

        SELECT jsonb_build_object(
          'type', 'Feature',
          'id', 'MANZANA:' || m.id::text,
          'properties', jsonb_build_object(
            'entidadTipo', 'MANZANA', 'entidadId', m.id,
            'nombre', 'Manzana ' || m.numero,
            'barrioId', b.id, 'cuadriculaId', q.id, 'manzanaId', m.id,
            'origen', 'postgis', 'actualizadoEn', m.updated_at
          ),
          'geometry', ST_AsGeoJSON(m.geometria, 7)::jsonb
        ) AS feature
        FROM app.manzana m
        JOIN app.cuadricula q ON q.id = m.cuadricula_id
        JOIN app.barrio b ON b.id = m.barrio_id
        WHERE m.activo = TRUE AND q.activo = TRUE AND b.activo = TRUE AND m.geometria IS NOT NULL

        UNION ALL

        SELECT jsonb_build_object(
          'type', 'Feature',
          'id', 'CUADRA:' || cd.id::text,
          'properties', jsonb_build_object(
            'entidadTipo', 'CUADRA', 'entidadId', cd.id,
            'nombre', 'Cuadra ' || cd.lado,
            'barrioId', b.id, 'cuadriculaId', q.id, 'manzanaId', m.id, 'cuadraId', cd.id,
            'origen', 'postgis', 'actualizadoEn', cd.updated_at
          ),
          'geometry', ST_AsGeoJSON(cd.geometria, 7)::jsonb
        ) AS feature
        FROM app.cuadra cd
        JOIN app.manzana m ON m.id = cd.manzana_id
        JOIN app.cuadricula q ON q.id = m.cuadricula_id
        JOIN app.barrio b ON b.id = m.barrio_id
        WHERE cd.activo = TRUE AND m.activo = TRUE AND q.activo = TRUE
          AND b.activo = TRUE AND cd.geometria IS NOT NULL

        UNION ALL

        SELECT jsonb_build_object(
          'type', 'Feature',
          'id', 'FRENTE:' || f.id::text,
          'properties', jsonb_build_object(
            'entidadTipo', 'FRENTE', 'entidadId', f.id,
            'nombre', 'Frente ' || f.numero,
            'barrioId', b.id, 'cuadriculaId', q.id, 'manzanaId', m.id,
            'cuadraId', cd.id, 'frenteId', f.id,
            'origen', 'postgis', 'actualizadoEn', f.updated_at
          ),
          'geometry', ST_AsGeoJSON(f.geometria, 7)::jsonb
        ) AS feature
        FROM app.frente f
        JOIN app.cuadra cd ON cd.id = f.cuadra_id
        JOIN app.manzana m ON m.id = cd.manzana_id
        JOIN app.cuadricula q ON q.id = m.cuadricula_id
        JOIN app.barrio b ON b.id = m.barrio_id
        WHERE f.activo = TRUE AND cd.activo = TRUE AND m.activo = TRUE
          AND q.activo = TRUE AND b.activo = TRUE AND f.geometria IS NOT NULL

        UNION ALL

        SELECT jsonb_build_object(
          'type', 'Feature',
          'id', 'CASA:' || ca.id::text,
          'properties', jsonb_build_object(
            'entidadTipo', 'CASA', 'entidadId', ca.id,
            'nombre', concat('Casa ', ca.numero_en_frente,
              CASE WHEN ca.altura_domiciliaria IS NOT NULL AND btrim(ca.altura_domiciliaria) <> ''
                THEN ' · ' || ca.altura_domiciliaria ELSE '' END),
            'barrioId', b.id, 'cuadriculaId', q.id, 'manzanaId', m.id,
            'cuadraId', cd.id, 'frenteId', f.id, 'origen', 'postgis',
            'actualizadoEn', ca.updated_at
          ),
          'geometry', ST_AsGeoJSON(ca.ubicacion, 7)::jsonb
        ) AS feature
        FROM app.casa ca
        JOIN app.frente f ON f.id = ca.frente_id
        JOIN app.cuadra cd ON cd.id = f.cuadra_id
        JOIN app.manzana m ON m.id = cd.manzana_id
        JOIN app.cuadricula q ON q.id = m.cuadricula_id
        JOIN app.barrio b ON b.id = m.barrio_id
        WHERE ca.activo = TRUE AND f.activo = TRUE AND cd.activo = TRUE
          AND m.activo = TRUE AND q.activo = TRUE AND b.activo = TRUE
          AND ca.ubicacion IS NOT NULL
      )
      SELECT jsonb_build_object(
        'type', 'FeatureCollection',
        'features', COALESCE(jsonb_agg(feature), '[]'::jsonb)
      )::text
      FROM geometrias
      """;

  private final JdbcTemplate jdbcTemplate;

  public GeometriaTerritorialService(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Transactional(readOnly = true)
  public String listarGeoJson() {
    return jdbcTemplate.queryForObject(LISTAR_SQL, String.class);
  }

  public void guardar(String tipoRecibido, Long id, String geoJson) {
    String tipo = normalizarTipo(tipoRecibido);
    Configuracion configuracion = configuracion(tipo);
    validarEntidadActiva(configuracion, id);

    if (geoJson == null || geoJson.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo debe contener una geometría GeoJSON");
    }
    if (geoJson.length() > 2_000_000) {
      throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "La geometría supera el tamaño máximo permitido");
    }

    Map<String, Object> validacion =
        jdbcTemplate.queryForMap(
            """
            SELECT
              ST_GeometryType(g.geom) AS tipo,
              ST_IsValid(g.geom) AS valida,
              ST_IsEmpty(g.geom) AS vacia,
              ST_XMin(Box3D(g.geom)) AS min_x,
              ST_XMax(Box3D(g.geom)) AS max_x,
              ST_YMin(Box3D(g.geom)) AS min_y,
              ST_YMax(Box3D(g.geom)) AS max_y
            FROM (SELECT ST_SetSRID(ST_GeomFromGeoJSON(?), 4326) AS geom) g
            """,
            geoJson);

    String tipoPostgis = String.valueOf(validacion.get("tipo"));
    if (!configuracion.tipoPostgis().equals(tipoPostgis)) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "La geometría de " + tipo + " debe ser " + configuracion.tipoPostgis().replace("ST_", ""));
    }

    if (!Boolean.TRUE.equals(validacion.get("valida")) || Boolean.TRUE.equals(validacion.get("vacia"))) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La geometría está vacía o no es válida");
    }

    validarRango(validacion.get("min_x"), validacion.get("max_x"), -180, 180, "longitud");
    validarRango(validacion.get("min_y"), validacion.get("max_y"), -90, 90, "latitud");

    String sql =
        """
        UPDATE app.%s
        SET %s = ST_SetSRID(ST_GeomFromGeoJSON(?), 4326), updated_at = CURRENT_TIMESTAMP
        WHERE id = ? AND activo = TRUE
        """
            .formatted(configuracion.tabla(), configuracion.columna());

    int actualizadas = jdbcTemplate.update(sql, geoJson, id);
    if (actualizadas == 0) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "No se encontró un elemento territorial activo con ese ID");
    }
  }

  public void eliminar(String tipoRecibido, Long id) {
    Configuracion configuracion = configuracion(normalizarTipo(tipoRecibido));
    String sql =
        "UPDATE app.%s SET %s = NULL, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND activo = TRUE"
            .formatted(configuracion.tabla(), configuracion.columna());
    int actualizadas = jdbcTemplate.update(sql, id);
    if (actualizadas == 0) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "No se encontró un elemento territorial activo con ese ID");
    }
  }

  private void validarEntidadActiva(Configuracion configuracion, Long id) {
    Boolean existe =
        jdbcTemplate.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM app." + configuracion.tabla() + " WHERE id = ? AND activo = TRUE)",
            Boolean.class,
            id);
    if (!Boolean.TRUE.equals(existe)) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "No se encontró un elemento territorial activo con ese ID");
    }
  }

  private Configuracion configuracion(String tipo) {
    Configuracion configuracion = CONFIGURACIONES.get(tipo);
    if (configuracion == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo territorial no admitido: " + tipo);
    }
    return configuracion;
  }

  private String normalizarTipo(String tipo) {
    if (tipo == null || tipo.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el tipo de elemento territorial");
    }
    return tipo.trim().toUpperCase(Locale.ROOT);
  }

  private void validarRango(Object minimo, Object maximo, double limiteMinimo, double limiteMaximo, String eje) {
    if (!(minimo instanceof Number min) || !(maximo instanceof Number max)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudieron validar las coordenadas de " + eje);
    }
    double valorMinimo = min.doubleValue();
    double valorMaximo = max.doubleValue();
    if (!Double.isFinite(valorMinimo)
        || !Double.isFinite(valorMaximo)
        || valorMinimo < limiteMinimo
        || valorMaximo > limiteMaximo) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Las coordenadas exceden el rango válido de " + eje + " WGS84");
    }
  }
}
