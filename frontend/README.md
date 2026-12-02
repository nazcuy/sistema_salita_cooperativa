# Frontend Salita — base funcional

Esta entrega reemplaza la pantalla de prueba anterior por una estructura inicial modular. Conserva la identidad visual brutalista y el mapa libre basado en Leaflet + OpenStreetMap.

## Qué incluye

- Autenticación conectada a `POST /api/auth/login` con `nombreUsuario` y `password`.
- Token JWT guardado en `sessionStorage` y enviado como `Authorization: Bearer ...`.
- Rutas protegidas del lado del frontend. La autorización real sigue siendo responsabilidad del backend.
- Navegación principal y pantallas iniciales para dashboard, territorio, personas, hogares, cuadrillas, visitas, relevamientos, revisión, formularios y usuarios.
- Mapa base reutilizable con Leaflet/React Leaflet y teselas de OpenStreetMap. No contiene polígonos ni registros de ejemplo.
- Cliente HTTP compartido configurable mediante `VITE_API_URL`.

## Instalación en Windows / PowerShell

Desde la carpeta `frontend`:

```powershell
pnpm install
pnpm dev
```

La interfaz se abre en `http://localhost:5173` y el backend debe estar levantado en `http://localhost:8080`.

Para cambiar la URL del backend, crear un archivo `.env` en `frontend` con:

```env
VITE_API_URL=http://localhost:8080
```

## Arquitectura

- `app/`: router, layouts y protección de rutas.
- `features/`: módulos funcionales. Cada dominio concentra sus pantallas y lógica.
- `shared/`: cliente HTTP, componentes reutilizables y mapa base.
- `styles/`: identidad visual y estilos globales.

## Estado de esta entrega

Esta es la primera base visual y de navegación. Las pantallas de cada módulo muestran su alcance previsto, pero todavía no realizan operaciones CRUD ni consultan datos salvo el inicio de sesión. Los formularios, listados, filtros y acciones se implementarán módulo por módulo, a partir de los contratos reales de la API.

Los menús se muestran de forma general en esta primera versión. El ocultamiento de opciones según rol se incorporará cuando se conecte el endpoint de perfil del usuario; el backend ya debe seguir aplicando sus permisos independientemente de lo que muestre el frontend.
