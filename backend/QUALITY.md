# Calidad de código del backend

Las herramientas se encuentran dentro del perfil Maven `quality`. Esto mantiene el flujo habitual `clean verify` independiente de los nuevos analizadores mientras se obtiene y revisa la primera línea de base.

## 1. Compilación y pruebas

Desde `backend`:

```powershell
.\mvnw.cmd "-Duser.timezone=America/Argentina/Buenos_Aires" "-DargLine=-Duser.timezone=America/Argentina/Buenos_Aires" clean verify
```

## 2. Informes de análisis estático

Ejecutar después de que la compilación haya terminado correctamente:

```powershell
.\mvnw.cmd -Pquality checkstyle:checkstyle pmd:pmd spotbugs:spotbugs
```

Los informes quedan debajo de `target`:

- Checkstyle: `target/site/checkstyle.html`.
- PMD: `target/site/pmd.html`.
- SpotBugs: `target/quality/spotbugs-report` (HTML) y `target/quality/spotbugs-xml` (XML).

## 3. Comprobar formato sin modificar archivos

```powershell
.\mvnw.cmd -Pquality spotless:check
```

Este comando solo informa qué archivos necesitan formato. No los modifica.

## 4. Aplicar formato (solo después de revisar los cambios)

```powershell
.\mvnw.cmd -Pquality spotless:apply
```

Spotless aplica Google Java Format a los fuentes Java de producción y pruebas. La limpieza automática no relacionada con formato está desactivada (`cleanup=false`). Conviene revisar los cambios con Git antes de confirmar el resultado.

## Notas

- El perfil `quality` no se activa automáticamente.
- Checkstyle, PMD y SpotBugs generan informes para identificar problemas reales antes de definir qué reglas deben bloquear futuras compilaciones.
- No se modifica lógica de negocio ni configuración de Spring, JPA, Flyway o seguridad.
