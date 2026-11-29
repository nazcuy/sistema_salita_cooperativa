# Migraciones Flyway

La carpeta final de migraciones del backend será:

`backend/src/main/resources/db/migration/`

Todavía no se agrega una `V1__...sql` ejecutable porque primero hay que aprobar el modelo v3. La primera migración de dominio deberá crear las tablas, claves, restricciones e índices espaciales sobre el esquema `app`.

Reglas:

- Las migraciones aplicadas no se editan: cualquier cambio posterior va en una nueva migración.
- Flyway administra el esquema; Hibernate debe usar `ddl-auto=validate`.
- El usuario de aplicación `salita_app` es propietario del esquema `app`.
- La extensión PostGIS se crea durante la inicialización del contenedor, fuera del esquema `app` (normalmente en `public`).
