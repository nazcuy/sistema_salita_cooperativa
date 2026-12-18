# Implementación V15 — Cuestionario completo del relevamiento inicial

## Objetivo

Crear una nueva versión del formulario INICIAL con todas las preguntas que compartió la cooperativa, manteniendo la versión publicada anterior como historial. La nueva versión se crea en estado `BORRADOR` para poder inspeccionarla antes de publicarla.

## Qué incorpora

### 1. Nueva versión del formulario inicial

La migración `V15__crear_version_completa_relevamiento_inicial.sql` busca el formulario activo cuyo código es `RELEVAMIENTO_GENERAL_234107` y crea la siguiente versión disponible. En la base que venimos probando, corresponde a la versión 3.

La versión anterior no se modifica ni se retira automáticamente. La nueva versión queda en `BORRADOR`; la operación seguirá ofreciendo la última versión publicada hasta que un administrador revise y publique la nueva.

### 2. Preguntas incluidas

Todas las preguntas recibidas del cuestionario original permanecen en el relevamiento inicial. Las preguntas de encuesta se configuran con alcance `PERSONA`:

1. Procedencia — selección única: GBA, CABA, Interior, Exterior, No quiere responder, No se le preguntó.
2. Situación laboral actual — selección única obligatoria: En blanco, En negro, Changa, Desocupado, Jubilado, Otros, No quiere responder, No se le preguntó.
3. Lugar de trabajo — texto.
4. Rama — texto.
5. Observaciones — texto (observaciones laborales del cuestionario original).
6. Situación educativa actual — selección única obligatoria: PI, PC, SI, SC, TI, TC, UI, UC, No quiere responder, No se le preguntó.
7. ¿Qué piensa de la situación del país? — texto.
8. ¿Qué hay que hacer para mejorar la situación actual? — texto.
9. ¿Tenés experiencia de organización en el barrio o en el trabajo? — texto.
10. Hay acuerdo para — selección múltiple: Mesa Política, Salud, Educación, Olla, No quiere responder, No se le preguntó.

Procedencia y Hay acuerdo para también se configuran como obligatorias porque son preguntas de opciones cerradas. Las dos opciones especiales permiten registrar los casos en que no se obtuvo una respuesta.

Las preguntas abiertas quedan opcionales porque todavía no se indicó que deban bloquear el envío a revisión cuando no haya texto.

### 3. Información que no se repite como pregunta

- Apellido y nombre y año de nacimiento se obtienen del registro de `Persona`.
- Teléfono se registra mediante el módulo de `Contactos` de la persona.
- Barrio, cuadrícula, manzana, frente, calle, altura y departamento corresponden al territorio, la jornada, la visita y la casa; no se incluyen como preguntas del formulario.
- Cantidad de habitantes mayores y menores se registra una sola vez por hogar y visita mediante `RelevamientoHogar`. El backend ya exige ambas cantidades antes de crear la ficha individual.

### 4. Observaciones por respuesta

El soporte ya está implementado en V14: `RespuestaGuardarRequest` recibe `observaciones`, `RespuestaResponse` lo devuelve, `Respuesta` lo persiste y la migración V14 agregó la columna. No se duplica esa estructura en V15.

El campo de observaciones de cada respuesta es independiente del campo abierto “Observaciones” de la sección Trabajo.

### 5. Opciones especiales en selección múltiple

`RespuestaService` ahora impide combinar `No quiere responder` o `No se le preguntó` con opciones sustantivas en una pregunta de selección múltiple. Cada opción especial debe seleccionarse sola.

## Codificación

La migración V15 está guardada en UTF-8 e inserta los textos del nuevo cuestionario con sus tildes y signos correctamente. No modifica las versiones históricas ni intenta reinterpretar automáticamente el texto de la versión 2. Luego de aplicar V15, se debe consultar el detalle de la nueva versión para confirmar cómo devuelve los caracteres el servidor. Si la versión nueva también aparece dañada, habrá que revisar la codificación de conexión/respuesta, no reescribir datos históricos a ciegas.

## Archivos incluidos

- `backend/src/main/resources/db/migration/V15__crear_version_completa_relevamiento_inicial.sql`
- `backend/src/main/java/com/salita/cooperativa/backend/respuestas/application/RespuestaService.java`

## Aplicación en Windows

1. Detener Spring Boot con `Ctrl + C`.
2. Colocar el ZIP en `C:\salita_v12_link` y extraerlo sobre esa carpeta.
3. Entrar a `C:\salita_v12_link\backend`.
4. Ejecutar:

```powershell
.\mvnw.cmd -Pquality spotless:apply
.\mvnw.cmd "-Duser.timezone=America/Argentina/Buenos_Aires" clean verify
```

Flyway debe validar 15 migraciones y aplicar V15.

## Verificación posterior

Con el backend iniciado y una sesión de administrador, consultar:

- `GET /api/formularios/1/versiones` para identificar el nuevo número de versión.
- `GET /api/formularios/1/versiones/{versionId}` para revisar las 10 preguntas, sus tipos, alcances, obligatoriedad y opciones.
- `GET /api/operacion/formularios-publicados?tipo=INICIAL` debe continuar devolviendo la versión 2 mientras la versión nueva siga como borrador.

No publicar la nueva versión hasta revisar su contenido.
