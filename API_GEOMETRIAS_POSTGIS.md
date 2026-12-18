# API de geometrías territoriales

Base: columnas espaciales ya definidas en `V1__crear_modelo_territorial.sql`.

## Lectura

`GET /api/territorio/geometrias`

Devuelve `FeatureCollection` GeoJSON. Cada feature incluye `entidadTipo`, `entidadId`, `nombre`, relaciones jerárquicas disponibles, `origen`, `actualizadoEn` y su geometría.

## Alta o reemplazo

`PUT /api/territorio/geometrias/{tipo}/{id}`

Content-Type: `application/geo+json`

Body de ejemplo para una casa:

```json
{"type":"Point","coordinates":[-58.3816,-34.6037]}
```

Tipos y geometrías admitidas:

| Tipo | Columna | Geometría |
|---|---|---|
| BARRIO | `app.barrio.geometria` | MultiPolygon |
| CUADRICULA | `app.cuadricula.geometria` | MultiPolygon |
| MANZANA | `app.manzana.geometria` | MultiPolygon |
| CUADRA | `app.cuadra.geometria` | MultiLineString |
| FRENTE | `app.frente.geometria` | Point |
| CASA | `app.casa.ubicacion` | Point |

Se asigna SRID 4326, se valida el tipo, validez, vaciedad y extensión de longitud/latitud. El elemento debe existir y estar activo.

## Eliminación de geometría

`DELETE /api/territorio/geometrias/{tipo}/{id}`

Pone a `NULL` únicamente la columna espacial correspondiente y actualiza `updated_at`. No elimina ni desactiva la entidad territorial.

Todos los endpoints requieren rol `ADMINISTRADOR`.
