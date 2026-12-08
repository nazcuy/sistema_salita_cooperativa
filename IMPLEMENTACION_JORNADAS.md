# Primera implementación de Jornadas — backend

## Alcance incluido

Esta entrega agrega el primer tramo del flujo operativo sin reemplazar los módulos existentes.

- Las asignaciones territoriales pueden cubrir un barrio completo (comportamiento anterior), una o varias manzanas o frentes específicos.
- Una asignación parcial no puede superponerse con otra asignación vigente en el mismo barrio.
- Una jornada guarda tipo, fecha, asignación territorial de origen, cuadrilla actualmente asignada, estado, hora real de salida y hora real de llegada.
- Una jornada puede usar todo el alcance de la asignación o una selección más pequeña de sectores.
- Los cambios de cuadrilla guardan cuadrilla anterior, nueva cuadrilla, usuario, fecha y motivo.
- Cada nueva visita creada desde una jornada queda vinculada a ella. La cuadrilla de la visita sigue representando quién ejecutó realmente ese intento.
- No se puede cerrar una jornada mientras tenga visitas abiertas.
- En un relevamiento inicial, una casa que ya tuvo un resultado `CONTACTO` o `RECHAZADA` no se puede volver a incluir. Las casas con `SIN_RESPUESTA` pueden recibir otro intento en una jornada posterior.

## Compatibilidad

- Las visitas existentes se conservan: `visita.jornada_id` admite `NULL`.
- Las asignaciones territoriales existentes se interpretan como asignaciones de barrio completo porque no tienen filas en `asignacion_territorial_sector`.
- Los endpoints de visitas existentes se mantienen por compatibilidad. Para el nuevo flujo, la aplicación debe usar `POST /api/jornadas/{jornadaId}/visitas`, no el endpoint histórico de creación directa por cuadrilla.
- No se cambiaron los valores del enum `ResultadoVisita`: `CONTACTO` representa resultado positivo, `SIN_RESPUESTA` representa ausencia y `RECHAZADA` representa rechazo. La interfaz puede mostrar las etiquetas operativas en español.

## Revisitas: todavía no habilitadas

La estructura ya contempla `TipoJornada.REVISITA`, pero el servicio rechaza crear jornadas de ese tipo por ahora. También rechaza registrar visitas en jornadas de revisita. Se habilitarán cuando el relevamiento inicial pueda guardar explícitamente la aceptación de regresar y se pueda calcular la lista de hogares habilitados. Esto evita realizar revisitas sin consentimiento verificable.

## Aplicación

Extraer este ZIP en la carpeta raíz del proyecto `sistema_salita_cooperativa`, conservando la estructura `backend/...` y permitiendo sobrescribir los archivos modificados.

La migración `V11__crear_jornadas_y_alcances_territoriales.sql` se ejecuta automáticamente por Flyway al iniciar el backend. No borrar ni modificar las migraciones anteriores.

## Endpoints nuevos

### Jornadas

- `GET /api/jornadas` — listar. Acepta `cuadrillaId`, `tipo`, `fecha` y `estado`.
- `GET /api/jornadas/{id}` — detalle e historial de cuadrillas.
- `POST /api/jornadas` — crear una jornada.
- `PATCH /api/jornadas/{id}/iniciar` — registrar salida real.
- `PATCH /api/jornadas/{id}/finalizar` — registrar llegada real.
- `PATCH /api/jornadas/{id}/cancelar` — cancelar una jornada planificada.
- `PATCH /api/jornadas/{id}/cambiar-cuadrilla` — cambio de cuadrilla, solo administrador y con motivo obligatorio.

### Visitas

- `POST /api/jornadas/{jornadaId}/visitas` — crear un intento dentro de una jornada en curso.
- `GET /api/visitas?jornadaId={id}` — listar los intentos de una jornada.

## Alcance de asignaciones territoriales

El endpoint existente `POST /api/cuadrillas/{cuadrillaId}/asignaciones-territoriales` admite el campo opcional `sectores`.

Ejemplo de asignación de manzanas y frentes:

```json
{
  "barrioId": 4,
  "tipo": "HABITUAL",
  "fechaDesde": "2026-12-07",
  "observaciones": "Sector habitual de trabajo",
  "sectores": [
    { "tipo": "MANZANA", "id": 12 },
    { "tipo": "FRENTE", "id": 38 },
    { "tipo": "FRENTE", "id": 39 }
  ]
}
```

No se permite incluir una manzana completa y, a la vez, frentes contenidos en esa misma manzana. Una asignación sin `sectores` o con una lista vacía equivale al barrio completo.

## Creación de jornada

Ejemplo:

```json
{
  "tipo": "RELEVAMIENTO",
  "fecha": "2026-12-08",
  "asignacionTerritorialId": 15,
  "sectores": [
    { "tipo": "MANZANA", "id": 12 }
  ],
  "observaciones": "Primera pasada del sector"
}
```

Si no se informa `sectores`, la jornada hereda todo el alcance de la asignación territorial. Si se informa, la selección debe estar dentro de ese alcance.

## Registrar una visita

El cuerpo mantiene el contrato existente de `VisitaCrearRequest`:

```json
{
  "casaId": 205,
  "integrantesCuadrillaIds": [17, 18, 19],
  "responsableOperativoIntegranteCuadrillaId": 17,
  "motivoDelegacion": null,
  "observaciones": null
}
```

La cuadrilla ejecutora se toma de la jornada. No se recibe como parámetro para evitar que una visita se registre con una cuadrilla distinta de la asignada. Los participantes deben pertenecer a esa cuadrilla.

## Estados de jornada

- `PLANIFICADA`: creada, todavía no salió.
- `EN_CURSO`: salida registrada; admite visitas.
- `FINALIZADA`: llegada registrada; no admite más visitas.
- `CANCELADA`: cancelada antes de iniciar.

El cambio de cuadrilla exige rol de administrador, motivo y que no haya visitas abiertas. Las visitas ya realizadas conservan su cuadrilla ejecutora original.
