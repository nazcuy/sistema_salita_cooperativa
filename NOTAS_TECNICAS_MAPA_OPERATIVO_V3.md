# Mapa territorial operativo v3

## Alcance

Este paquete reemplaza la pantalla del mapa y agrega un servicio frontend de solo lectura para las consultas operativas. No modifica el controlador de geometrías ni las operaciones de escritura PostGIS.

## Modelo operativo usado

El último estado de una casa se calcula tomando su visita más reciente que no esté cancelada. Las áreas se agregan a partir de las casas activas descendientes, usando los identificadores de jerarquía que devuelve `CasaResponse` y los identificadores incluidos en cada Feature GeoJSON.

Las asignaciones se consultan para cada cuadrilla activa, pidiendo solamente las vigentes. Una asignación completa se aplica a todo su barrio; una asignación sectorizada se compara con los sectores MANZANA y FRENTE.

## Rutas agregadas

`frontend/src/features/mapa/services/mapaOperativoService.js`

- `GET /api/territorio/casas`
- `GET /api/visitas`
- `GET /api/jornadas`
- `GET /api/cuadrillas`
- `GET /api/cuadrillas/{id}/asignaciones-territoriales?soloVigentes=true`

## Revisión local

- JSX parseado correctamente.
- Módulo de servicio parseado correctamente.
- Importaciones relativas comprobadas contra el frontend base y el servicio PostGIS existente.
- No fue posible ejecutar Vite build en el entorno de generación al no estar disponible pnpm.
