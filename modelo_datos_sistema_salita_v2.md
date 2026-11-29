# Sistema de Relevamiento Territorial — Modelo de datos v2

**Estado:** propuesta actualizada con pertenencia simultánea de una persona a varios hogares; pendiente de validar el resto de las reglas antes de crear las migraciones SQL.  
**Base objetivo:** PostgreSQL + PostGIS.  
**Backend actual:** Java 21 + Spring Boot + Spring Data JPA.  
**Frontend actual:** React 19 + React Leaflet.

---

## 1. Criterios que ya quedaron acordados

1. Un barrio contiene cuadrículas.
2. Una cuadrícula agrupa manzanas.
3. La numeración de las manzanas es correlativa y única dentro del barrio, aunque una cuadrícula contenga solo una parte de esa numeración.
4. Una manzana contiene cuadras identificadas por lado (A, B, C, D, etc.).
5. Una cuadra contiene frentes numerados.
6. Un frente puede contener varias casas físicas.
7. Una casa física puede contener varios hogares.
8. Un hogar puede tener varias personas.
9. Una persona puede pertenecer simultáneamente a dos o más hogares; cada vínculo se registra y se muestra de forma explícita.
10. Una persona puede ser relevada muchas veces; cada relevamiento histórico se conserva.
11. Una visita es una actividad realizada por una cuadrilla y puede producir cero, uno o varios relevamientos.
12. Una cuadrilla tiene una promotora responsable y hasta tres aprendices.
13. Las cuadrillas pueden tener barrios habituales y asignaciones temporales, pero pueden visitar otros barrios.
14. Cada integrante tiene su propia cuenta de usuario.
15. El administrador tiene permisos globales. Responsable y aprendiz son funciones dentro de una cuadrilla.
16. El aprendiz puede cargar y guardar borradores; la responsable puede revisar, corregir y validar.
17. Los registros históricos no se eliminan físicamente como operación normal: se anulan o desactivan conservando trazabilidad.

## 2. Diagrama entidad-relación propuesto

```mermaid
erDiagram
    BARRIO ||--o{ CUADRICULA : contiene
    BARRIO ||--o{ MANZANA : numera
    CUADRICULA ||--o{ MANZANA : agrupa
    MANZANA ||--o{ CUADRA : contiene
    CUADRA ||--o{ FRENTE : contiene
    FRENTE ||--o{ CASA : agrupa
    CASA ||--o{ HOGAR : contiene
    HOGAR ||--o{ INTEGRANTE_HOGAR : registra
    PERSONA ||--o{ INTEGRANTE_HOGAR : integra
    PERSONA ||--o{ PERSONA_CONTACTO : tiene

    USUARIO ||--o| INTEGRANTE : corresponde_a
    CUADRILLA ||--o{ INTEGRANTE_CUADRILLA : tiene
    INTEGRANTE ||--o{ INTEGRANTE_CUADRILLA : integra
    CUADRILLA ||--o{ ASIGNACION_TERRITORIAL : recibe
    BARRIO ||--o{ ASIGNACION_TERRITORIAL : asignado

    CUADRILLA ||--o{ VISITA : realiza
    CASA ||--o{ VISITA : recibe
    USUARIO ||--o{ VISITA : registra
    VISITA ||--o{ VISITA_PARTICIPANTE : incluye
    INTEGRANTE_CUADRILLA ||--o{ VISITA_PARTICIPANTE : participa

    FORMULARIO ||--o{ PREGUNTA : define
    PREGUNTA ||--o{ PREGUNTA_OPCION : ofrece
    VISITA ||--o{ RELEVAMIENTO : genera
    FORMULARIO ||--o{ RELEVAMIENTO : utiliza
    HOGAR ||--o{ RELEVAMIENTO : contexto
    PERSONA o|--o{ RELEVAMIENTO : entrevistada
    RELEVAMIENTO ||--o{ RESPUESTA : contiene
    PREGUNTA ||--o{ RESPUESTA : responde
    RESPUESTA ||--o{ RESPUESTA_OPCION : selecciona
    PREGUNTA_OPCION ||--o{ RESPUESTA_OPCION : elegida

    USUARIO ||--o{ AUDITORIA_EVENTO : ejecuta
```

## 3. Tablas del dominio territorial

### `barrio`

Representa la agrupación administrativa (por ejemplo, San Lorenzo o Dock Sud).

- `id`: PK.
- `codigo`: código interno único.
- `nombre`: nombre visible.
- `descripcion`: opcional.
- `geometria`: `geometry(MultiPolygon, 4326)`; límite del barrio.
- `activo`: permite desactivar sin borrar.
- `created_at`, `updated_at`.

### `cuadricula`

Pertenece a un barrio y agrupa manzanas.

- `id`: PK.
- `barrio_id`: FK a `barrio`.
- `numero`: entero positivo, único dentro del barrio.
- `geometria`: `geometry(MultiPolygon, 4326)`.
- `activo`, fechas de auditoría.

Restricción: `UNIQUE (barrio_id, numero)`.

### `manzana`

Tiene una numeración única dentro del barrio, no dentro de la cuadrícula. Por eso una manzana 68 puede pertenecer a la cuadrícula 8 sin reiniciar la numeración.

- `id`: PK.
- `barrio_id`: FK a `barrio`.
- `cuadricula_id`: FK a `cuadricula`.
- `numero`: entero positivo.
- `geometria`: `geometry(MultiPolygon, 4326)`.
- `activo`, fechas de auditoría.

Restricciones:
- `UNIQUE (barrio_id, numero)`.
- La combinación `cuadricula_id + barrio_id` debe referir a una cuadrícula perteneciente a ese mismo barrio (FK compuesta).

La repetición de `barrio_id` en esta tabla es intencional: permite imponer la coherencia territorial con una restricción de base de datos, sin depender solamente de validaciones del backend.

### `cuadra`

Representa un lado de una manzana.

- `id`: PK.
- `manzana_id`: FK a `manzana`.
- `lado`: código alfanumérico (A, B, C, D, etc.).
- `nombre_original_calle`: nombre original de la calle o pasaje.
- `geometria`: `geometry(MultiLineString, 4326)`.
- `activo`, fechas de auditoría.

Restricción: `UNIQUE (manzana_id, lado)`.

### `frente`

Representa un frente o acceso numerado dentro de una cuadra. Un mismo frente puede agrupar más de una casa.

- `id`: PK.
- `cuadra_id`: FK a `cuadra`.
- `numero`: entero positivo, único dentro de la cuadra.
- `referencia`: opcional.
- `geometria`: inicialmente `geometry(Point, 4326)` para ubicar el acceso/frente.
- `activo`, fechas de auditoría.

Restricción: `UNIQUE (cuadra_id, numero)`.

### `casa`

Representa una unidad física de vivienda. No es lo mismo que un hogar ni que una persona.

- `id`: PK.
- `frente_id`: FK a `frente`.
- `numero_en_frente`: identificador interno positivo dentro del frente.
- `altura_domiciliaria`: número de puerta como texto (para admitir casos como `123`, `123 bis` o `s/n`).
- `detalle_domicilio`: piso, departamento, casa del fondo, referencia u otra aclaración.
- `ubicacion`: `geometry(Point, 4326)`; punto geográfico de la vivienda o acceso propio.
- `huella_edilicia`: `geometry(MultiPolygon, 4326)`, opcional, para dibujar el contorno de la construcción cuando se conozca.
- `activo`, fechas de auditoría.

Restricción: `UNIQUE (frente_id, numero_en_frente)`.

La dirección se reconstruye desde `casa → frente → cuadra → manzana → cuadrícula → barrio`. El nombre de calle proviene de `cuadra`; no se vuelve a escribir como texto en cada persona.

### `hogar`

Representa una unidad de convivencia dentro de una casa física.

- `id`: PK.
- `casa_id`: FK a `casa`.
- `codigo`: identificador interno dentro de la casa (por ejemplo, Hogar 1, Hogar 2).
- `observaciones`: opcional.
- `activo`, fechas de auditoría.

Restricción: `UNIQUE (casa_id, codigo)`.

### `persona`

Representa la identidad de una persona relevada.

- `id`: PK.
- `apellido_nombre` o, preferentemente, `nombres` y `apellidos` separados.
- `anio_nacimiento`: opcional, conservando el nivel de precisión que hoy pide el formulario.
- `observaciones_identidad`: opcional.
- `created_at`, `updated_at`, `activo`.

No contiene situación laboral, respuestas de opinión, cantidades del hogar ni la dirección actual como campos fijos.

### `persona_contacto`

Permite conservar uno o varios teléfonos y otros medios de contacto sin tratarlos como números matemáticos.

- `id`: PK.
- `persona_id`: FK a `persona`.
- `tipo`: TELEFONO, EMAIL u otro tipo controlado.
- `valor`: texto; conserva prefijos, ceros y signos.
- `es_principal`: booleano.
- `fecha_desde`, `fecha_hasta`.

### `integrante_hogar`

Relaciona personas con hogares y permite conservar mudanzas e historial de convivencia.

- `id`: PK.
- `persona_id`: FK a `persona`.
- `hogar_id`: FK a `hogar`.
- `parentesco_o_vinculo`: texto o catálogo opcional.
- `fecha_desde`, `fecha_hasta`.
- `registrado_por_usuario_id`: FK a `usuario`.

La estructura permite historial y pertenencia simultánea a varios hogares.

Reglas confirmadas:
- Una persona puede tener dos o más vínculos activos con hogares diferentes al mismo tiempo.
- Un vínculo se considera activo cuando `fecha_hasta IS NULL`.
- Se permite como máximo un vínculo activo entre la misma pareja `persona_id + hogar_id`, para evitar duplicar accidentalmente la misma relación.
- La misma persona sí puede tener vínculos activos con distintos hogares.
- Si la persona deja un hogar, se completa `fecha_hasta`; no se elimina el vínculo.
- Si posteriormente vuelve a ese hogar, se registra un nuevo período de pertenencia.

Restricción recomendada: índice único parcial sobre (`persona_id`, `hogar_id`) para filas con `fecha_hasta IS NULL`. No debe existir una restricción única global sobre `persona_id`, porque impediría la pertenencia simultánea a varios hogares.

No se marcará automáticamente un hogar como principal. Si el funcionamiento operativo lo necesita, se podrá incorporar más adelante una marca explícita de domicilio principal/contacto, sin ocultar los demás vínculos.

### Comportamiento obligatorio en el frontend para evitar asignaciones accidentales

La pertenencia a varios hogares es válida, pero debe ser visible para que el operador no cree una segunda relación por error.

1. **Antes de crear una persona nueva**, el formulario debe permitir buscar personas existentes. La búsqueda debe ayudar a detectar coincidencias por nombre y apellido y, cuando estén disponibles, año de nacimiento y teléfono. El operador debe poder seleccionar una persona existente o confirmar que realmente necesita crear una nueva.
2. **Al vincular una persona existente con un hogar**, la interfaz debe consultar y mostrar sus hogares activos antes de guardar.
3. Si ya pertenece a otro hogar, mostrar una advertencia visible, no bloqueante, por ejemplo: `Esta persona ya pertenece a 2 hogares activos`. Debajo se listan cada hogar y su ubicación completa: casa, frente, cuadra, manzana, cuadrícula y barrio.
4. La acción para agregar otro vínculo debe ser explícita (por ejemplo, `Vincular también a este hogar`) y requerir una confirmación que identifique el nuevo hogar. No debe agregarse una segunda pertenencia como efecto implícito de crear o editar una persona.
5. Si la persona ya está vinculada al hogar seleccionado, impedir guardar otra relación activa duplicada y ofrecer abrir el vínculo existente.
6. En la ficha de la persona debe existir una sección `Hogares actuales` que muestre todos los hogares activos, con su ubicación territorial y la fecha desde la que existe cada vínculo.
7. En la ficha de cada hogar debe mostrarse a sus integrantes y, cuando una persona pertenezca a otros hogares activos, una indicación como `También pertenece a otros 1 hogar(es)`, con acceso a consultar esos vínculos según los permisos del usuario.
8. La advertencia y la validación se implementan tanto en React como en el backend. La interfaz ayuda a prevenir errores, pero la API debe rechazar una relación duplicada activa para la misma persona y el mismo hogar.

La pertenencia a varios hogares distintos no debe mostrarse como error ni impedirse: es una situación válida del dominio. La advertencia existe para que sea una decisión consciente y verificable.

### `usuario`

- `id`: PK.
- `nombre_usuario`: único.
- `email`: único cuando se utilice.
- `password_hash`: nunca contraseña en texto plano.
- `activo`, `ultimo_acceso`, fechas de auditoría.

### `integrante`

Representa a una persona que forma parte de la organización y tiene una cuenta propia.

- `id`: PK.
- `usuario_id`: FK única a `usuario`.
- `nombres`, `apellidos`.
- `activo`, fechas de auditoría.

La separación permite que los datos de acceso no se mezclen con los datos del integrante.

### `rol_global_usuario`

Registra roles globales de la cuenta. En esta primera versión se necesita `ADMINISTRADOR`. Los roles `RESPONSABLE` y `APRENDIZ` no son globales: se asignan en la pertenencia a una cuadrilla.

- `usuario_id`: FK a `usuario`.
- `rol`: ADMINISTRADOR.

### `cuadrilla`

- `id`: PK.
- `codigo`: identificador único (por ejemplo, C01).
- `nombre`: nombre visible.
- `activa`: booleano.
- fechas de auditoría.

### `integrante_cuadrilla`

Registra las pertenencias históricas de los integrantes a los equipos.

- `id`: PK.
- `cuadrilla_id`: FK a `cuadrilla`.
- `integrante_id`: FK a `integrante`.
- `rol`: RESPONSABLE o APRENDIZ.
- `fecha_desde`, `fecha_hasta`.
- `asignado_por_usuario_id`: FK a `usuario`.

Reglas de negocio:
- Una cuadrilla activa debe tener una responsable.
- Una cuadrilla puede tener hasta tres aprendices activos.
- Una misma persona puede tener movimientos históricos entre cuadrillas.
- Los cambios de equipo o función no deben borrar el registro anterior.

La base puede garantizar que no haya dos responsables activas simultáneamente mediante un índice único parcial. El máximo de tres aprendices y la existencia de una responsable se validan transaccionalmente en el caso de uso que modifica la composición de la cuadrilla.

**Pendiente de confirmar:** si una persona puede pertenecer simultáneamente a más de una cuadrilla activa. La tabla histórica lo permite; no se agregará una restricción de exclusividad hasta confirmar la regla operativa.

### `asignacion_territorial`

- `id`: PK.
- `cuadrilla_id`: FK a `cuadrilla`.
- `barrio_id`: FK a `barrio`.
- `tipo`: HABITUAL o TEMPORAL.
- `fecha_desde`, `fecha_hasta`.
- `observaciones`.

Es planificación, no una barrera: una cuadrilla puede realizar una visita en otro barrio aunque no tenga asignación vigente allí.

## 5. Visitas y participantes

### `visita`

Cada visita representa un intento o actividad concreta en una casa. Puede no haber contacto ni encuesta.

- `id`: PK.
- `cuadrilla_id`: FK a `cuadrilla`.
- `casa_id`: FK a `casa`.
- `fecha_hora_inicio`, `fecha_hora_fin`.
- `resultado`: CONTACTO, SIN_RESPUESTA, REPROGRAMAR, RECHAZADA, OTRO (catálogo ajustable).
- `estado`: ABIERTA, FINALIZADA, CANCELADA.
- `observaciones`.
- `registrada_por_usuario_id`: FK a `usuario`.
- fechas de auditoría.

Una misma casa puede recibir muchas visitas en fechas diferentes. Una visita se vincula a una sola casa; una casa puede tener muchas visitas.

### `visita_participante`

- `id`: PK.
- `visita_id`: FK a `visita`.
- `integrante_cuadrilla_id`: FK a `integrante_cuadrilla`.
- `funcion_en_visita`: RESPONSABLE o ACOMPANANTE.

Restricción: una misma pertenencia no se repite en la misma visita. Se registra quién estuvo presente efectivamente; no se presume que participaron todos los miembros de la cuadrilla.

En la finalización de una visita, el backend verifica que haya una responsable participante y que los integrantes pertenecieran a la cuadrilla en la fecha de la visita.

## 6. Formularios, relevamientos y respuestas históricas

El cuestionario se modela como una definición versionada. Así se podrán cambiar preguntas en el futuro sin modificar ni perder las respuestas históricas.

### `formulario`

- `id`: PK.
- `codigo`.
- `nombre`.
- `version`.
- `alcance`: HOGAR o PERSONA.
- `vigencia_desde`, `vigencia_hasta`.
- `activo`.

Restricción: una versión de formulario es inmutable una vez que existen relevamientos que la utilizan. Los cambios generan una versión nueva.

### `pregunta`

- `id`: PK.
- `formulario_id`: FK a `formulario`.
- `codigo`: clave estable dentro de la versión.
- `enunciado`.
- `tipo_respuesta`: TEXTO_CORTO, TEXTO_LARGO, NUMERO, FECHA, BOOLEANO, OPCION_UNICA u OPCION_MULTIPLE.
- `obligatoria`.
- `orden`.
- `grupo` o sección.

### `pregunta_opcion`

- `id`: PK.
- `pregunta_id`: FK a `pregunta`.
- `codigo`.
- `etiqueta`.
- `orden`.

### `relevamiento`

Es una entrevista o captura de información asociada a una visita. Una visita puede generar varios relevamientos, por ejemplo, uno por cada persona entrevistada y otro a nivel del hogar.

- `id`: PK.
- `visita_id`: FK a `visita`.
- `formulario_id`: FK a `formulario`.
- `hogar_id`: FK a `hogar`.
- `persona_id`: FK a `persona`, nullable cuando el formulario es de alcance HOGAR.
- `estado`: BORRADOR, PENDIENTE_REVISION, OBSERVADO, VALIDADO o ANULADO.
- `iniciado_at`, `enviado_at`, `validado_at`.
- `creado_por_usuario_id`, `revisado_por_usuario_id`: FK a `usuario`.
- `observacion_revision`, `motivo_anulacion`.

Regla: si el formulario tiene alcance HOGAR, `persona_id` queda vacío; si tiene alcance PERSONA, `persona_id` es obligatorio y debe corresponder a alguien vinculado al hogar en la fecha del relevamiento.

### `respuesta`

- `id`: PK.
- `relevamiento_id`: FK a `relevamiento`.
- `pregunta_id`: FK a `pregunta`.
- `valor_texto`, `valor_numero`, `valor_fecha`, `valor_booleano`: columnas tipadas.
- `pregunta_opcion_id`: FK a `pregunta_opcion` para opciones únicas.

Restricción: `UNIQUE (relevamiento_id, pregunta_id)`. La capa de aplicación valida que el tipo de dato coincida con el tipo de pregunta.

### `respuesta_opcion`

Para preguntas de selección múltiple.

- `respuesta_id`: FK a `respuesta`.
- `pregunta_opcion_id`: FK a `pregunta_opcion`.

PK compuesta: (`respuesta_id`, `pregunta_opcion_id`).

### Cómo se conserva el cuestionario actual

Los campos que hoy están mezclados en `Persona` y `RelevamientoRequest` se redistribuyen así:

| Campo actual | Destino propuesto | Alcance |
|---|---|---|
| `apellidoNombre` | `persona` | Identidad |
| `anioNacimiento` | `persona` | Identidad |
| `telefono` | `persona_contacto.valor` | Contacto (texto, no número) |
| `procedencia` | Pregunta versionada | PERSONA |
| `observacionesProcedencia` | Pregunta versionada | PERSONA |
| `mayoresEnCasa` | Pregunta versionada | HOGAR |
| `menoresEnCasa` | Pregunta versionada | HOGAR |
| `situacionLaboral` | Pregunta versionada | PERSONA |
| `rama` | Pregunta versionada | PERSONA |
| `lugarTrabajo` | Pregunta versionada | PERSONA |
| `observacionesTrabajo` | Pregunta versionada | PERSONA |
| `situacionEducativa` | Pregunta versionada | PERSONA |
| `opinionEconomia` | Pregunta versionada | PERSONA |
| `experienciaOrganizacion` | Pregunta versionada | PERSONA |
| `propuestasMejora` | Pregunta versionada | PERSONA |

Las opciones actuales de procedencia (`GBA`, `CABA`, `INTERIOR`, `EXTERIOR`), situación laboral (`EN_BLANCO`, `EN_NEGRO`, `CHANGA`, `DESOCUPADO`, `JUBILADO`, `OTROS`) y situación educativa (`AN`, `PI`, `PC`, `SI`, `SC`, `TI`, `TC`, `UI`, `UC`) se preservan al cargar la primera versión del formulario.

Los campos `barrio`, `cuadrilla`, `cuadricula`, `manzana`, `frente`, `calle`, `altura`, `depto`, `lat` y `lng` dejan de formar parte del formulario de persona: la casa se selecciona o registra a partir de las entidades territoriales y su geometría.

## 7. Auditoría

### `auditoria_evento`

- `id`: PK.
- `usuario_id`: FK a `usuario`.
- `entidad`: nombre lógico de la entidad modificada.
- `entidad_id`: identificador del registro afectado.
- `operacion`: CREAR, MODIFICAR, VALIDAR, ANULAR, DESACTIVAR, etc.
- `fecha_hora`.
- `datos_anteriores` y `datos_nuevos`: JSONB, filtrando secretos y datos que no deban duplicarse.
- `motivo`: opcional, obligatorio para determinadas anulaciones.

La auditoría debe ser de solo inserción para los usuarios de aplicación. No se guardan contraseñas, tokens ni hashes en los datos de auditoría.

## 8. Geometrías PostGIS y mapa

Todas las geometrías se almacenan con SRID 4326 para interoperar con GeoJSON y Leaflet. Se crea un índice espacial GiST para cada columna geométrica.

| Entidad | Geometría inicial | Uso |
|---|---|---|
| Barrio | MultiPolygon | Límite administrativo |
| Cuadrícula | MultiPolygon | Área de cuadrícula |
| Manzana | MultiPolygon | Contorno de manzana |
| Cuadra | MultiLineString | Lados de manzana / trazado de cuadra |
| Frente | Point | Acceso o frente numerado |
| Casa | Point + huella opcional MultiPolygon | Ubicación y, cuando exista, contorno de la construcción |
| Hogar | Sin geometría propia | Hereda la casa |
| Persona | Sin geometría propia | Se llega a la ubicación por hogar y casa |

La geometría precisa de frente y casa se podrá ajustar al cargar los primeros datos reales. No se guardará una copia de latitud/longitud en cada persona.

## 9. Reglas de autorización

- ADMINISTRADOR: administración global del sistema y de sus datos.
- RESPONSABLE: administra la operación de su cuadrilla, carga y corrige relevamientos de su equipo y los valida.
- APRENDIZ: registra visitas y relevamientos, guarda borradores y consulta la información de su cuadrilla; no valida ni administra la composición del equipo.

Las reglas se implementan en Spring Security y en los casos de uso del backend. Ocultar botones en React no es un control de seguridad.

## 10. Reglas que faltan confirmar antes del DDL definitivo

1. **Pertenencia simultánea a cuadrillas:** ¿un integrante puede estar activo en dos cuadrillas al mismo tiempo? El modelo conserva cambios históricos; la exclusividad queda pendiente.
2. **Geometría de casa:** se propone un punto obligatorio y un polígono de construcción opcional. Hay que comprobar que sea suficiente para la forma de relevamiento en el mapa.
3. **Identificación de casa dentro de un frente:** se propone un número interno por frente, además de la altura domiciliaria oficial si existe.
4. **Responsable de la visita:** se exige que la responsable de la cuadrilla participe en la visita. Si se permiten visitas excepcionales sin ella, deberá modelarse una delegación explícita.

## 11. Estado del proyecto actual y migración

La inspección del ZIP confirma:

- Backend: Java 21, Spring Boot 4.1.1, Spring Data JPA y Spring Security.
- Persistencia activa: H2 en memoria (`jdbc:h2:mem:relevamiento`) y `spring.jpa.hibernate.ddl-auto=update`.
- Dependencias presentes: MySQL Connector/J, H2, `flyway-core` y `flyway-mysql`; Flyway está desactivado.
- Frontend: React 19, Leaflet 1.9.4 y React Leaflet 5.
- `Persona` hoy contiene identidad, teléfono, datos laborales, educativos, opiniones y una relación uno a uno con `Direccion`.
- `Direccion` guarda barrio, cuadrilla, cuadrícula, manzana, frente, calle, altura, departamento y latitud/longitud como textos o números sueltos.
- `Cuadricula` guarda barrio y número como texto, sin FK a una tabla `barrio`.
- `PromotoraController` crea una persona nueva por cada envío del formulario.
- El selector de manzana del frontend ofrece A, B, C y D, mientras que la definición funcional exige numeración 1..N.
- `MapaPromotora.jsx` dibuja tres polígonos de manzana definidos directamente en el componente.
- No se encontró un archivo Docker Compose en el conjunto de archivos revisado.

Migración propuesta: respaldar primero; crear la nueva estructura mediante Flyway; cargar catálogos y la primera versión del formulario; migrar los datos existentes con reglas explícitas y revisar inconsistencias; recién entonces cambiar los endpoints y el frontend. No se debe ejecutar `ddl-auto=update` sobre el esquema nuevo: Hibernate validará (`ddl-auto=validate`) y Flyway será responsable de las modificaciones.

---

## 12. Decisiones incorporadas en la versión 2

- Se confirmó que una persona puede pertenecer simultáneamente a dos o más hogares.
- Se definió que la pertenencia activa se identifica con `fecha_hasta IS NULL`.
- Se agregó la regla para impedir vínculos activos duplicados entre la misma persona y el mismo hogar, sin impedir que tenga otros hogares activos.
- Se especificó una experiencia de frontend para buscar personas existentes, advertir sobre otros hogares activos y mostrar todas sus pertenencias actuales.
- Se estableció que agregar una pertenencia adicional debe ser una acción explícita y confirmada.

---

**Este documento es una propuesta v2 del modelo de dominio y datos. Incorpora como regla confirmada la pertenencia simultánea de una persona a varios hogares y los controles visuales para evitar vínculos duplicados por error. No es todavía una migración SQL ejecutable. El DDL se generará después de resolver las reglas pendientes y aprobar el modelo.**
