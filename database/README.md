# PostgreSQL + PostGIS para Sistema Salita

Esta configuración levanta solamente la base de datos. No reemplaza ni modifica el backend actual.

## Requisitos

- Docker Desktop iniciado.
- Docker Compose v2 (`docker compose`).
- Windows x64 / Linux x86-64 para la imagen oficial seleccionada.

## 1. Preparar variables locales

Desde la carpeta raíz del proyecto, copiá `.env.example` como `.env`:

```powershell
Copy-Item .env.example .env
notepad .env
```

Reemplazá `POSTGRES_ADMIN_PASSWORD` y `APP_DB_PASSWORD` por dos contraseñas distintas. No compartas el `.env` ni lo subas a Git.

## 2. Iniciar PostgreSQL + PostGIS

Desde la raíz del proyecto:

```powershell
docker compose up -d db
```

La primera descarga de la imagen puede tardar. Después comprobá el estado:

```powershell
docker compose ps
```

Para ver los mensajes de inicio:

```powershell
docker compose logs -f db
```

Salí de la vista de logs con `Ctrl+C`; eso no detiene el contenedor.

## 3. Comprobar PostgreSQL y PostGIS

Con los valores del `.env.example` sin cambiar los nombres de usuario ni de base:

```powershell
docker compose exec db psql -U salita_admin -d salita -c "SELECT version();"
docker compose exec db psql -U salita_admin -d salita -c "SELECT PostGIS_Full_Version();"
docker compose exec db psql -U salita_admin -d salita -c "SELECT schema_name FROM information_schema.schemata WHERE schema_name = 'app';"
```

La última consulta debe devolver el esquema `app`. El usuario de aplicación que utilizará Spring será `salita_app`, no el administrador.

## 4. Datos de conexión para el backend

Cuando el `pom.xml` se actualice en la siguiente etapa, Spring Boot se conectará desde Windows mediante:

- URL: `jdbc:postgresql://localhost:5433/salita`
- Usuario: `salita_app`
- Contraseña: el valor de `APP_DB_PASSWORD` en `.env`
- Esquema: `app`

Si modificás `POSTGRES_PORT`, cambiá también el puerto de `DB_URL`.

La plantilla de perfil local está en `backend-config/application-local.properties.example`. No la actives todavía: antes hay que actualizar las dependencias del backend y preparar la primera migración Flyway.

## 5. Detener y volver a iniciar

Detener los contenedores sin borrar la base:

```powershell
docker compose down
```

Volver a iniciar:

```powershell
docker compose up -d db
```

**No ejecutes `docker compose down -v`** salvo que realmente quieras borrar el volumen y perder todos los datos de esta base local.

## Decisiones técnicas

- Imagen: `postgis/postgis:18-3.7`.
- Puerto host: `5433`, para reducir conflictos con instalaciones locales que ya usan `5432`.
- El puerto queda publicado únicamente en `127.0.0.1`.
- Volumen persistente: `sistema-salita-postgis-data`.
- PostgreSQL 18 utiliza `/var/lib/postgresql` como ruta del volumen.
- Se crea un usuario administrador para inicialización y un usuario separado `salita_app` para la aplicación.
- Se crea la extensión `postgis` y el esquema `app` al inicializar por primera vez el volumen.

Los scripts de `docker-entrypoint-initdb.d` se ejecutan solamente cuando PostgreSQL inicializa un directorio de datos vacío. Cambiar las variables del `.env` después de crear el volumen no cambia automáticamente las contraseñas o roles existentes.
