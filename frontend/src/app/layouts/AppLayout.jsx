import { useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router';
import { useAuth } from '../../features/auth/hooks/useAuth.js';

const navigationGroups = [
  {
    label: 'General',
    items: [{ to: '/', label: 'Inicio', icon: 'dashboard', end: true }],
  },
  {
    label: 'Territorio y comunidad',
    items: [
      { to: '/territorio', label: 'Territorio', icon: 'map' },
      { to: '/mapa', label: 'Mapa territorial', icon: 'map' },
      { to: '/personas', label: 'Personas', icon: 'groups' },
      { to: '/hogares', label: 'Hogares', icon: 'cottage' },
    ],
  },
  {
    label: 'Trabajo de campo',
    items: [
      { to: '/cuadrillas', label: 'Cuadrillas', icon: 'diversity_3' },
      { to: '/visitas', label: 'Jornadas y visitas', icon: 'route' },
      { to: '/relevamientos', label: 'Relevamientos', icon: 'assignment' },
      { to: '/revision', label: 'Revisión', icon: 'fact_check' },
    ],
  },
  {
    label: 'Configuración',
    items: [
      { to: '/formularios', label: 'Formularios', icon: 'dynamic_form' },
      { to: '/usuarios', label: 'Usuarios', icon: 'manage_accounts' },
    ],
  },
];

const pageTitles = {
  '/': 'Centro de operaciones',
  '/territorio': 'Territorio',
  '/mapa': 'Mapa territorial',
  '/personas': 'Personas',
  '/hogares': 'Hogares',
  '/cuadrillas': 'Cuadrillas',
  '/visitas': 'Jornadas y visitas',
  '/relevamientos': 'Relevamientos',
  '/revision': 'Revisión',
  '/formularios': 'Formularios',
  '/usuarios': 'Usuarios',
};

function AppLayout() {
  const [menuAbierto, setMenuAbierto] = useState(false);
  const { logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const cerrarSesion = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <div className="app-shell">
      <aside className={`sidebar ${menuAbierto ? 'sidebar-open' : ''}`}>
        <div className="brand-block">
          <div className="brand-symbol" aria-hidden="true">SC</div>
          <div className="brand-copy">
            <strong>Salita</strong>
            <span>Gestión comunitaria</span>
          </div>
          <span className="brand-tag">COOP</span>
        </div>

        <div className="sidebar-divider" />

        <nav className="sidebar-navigation" aria-label="Navegación principal">
          {navigationGroups.map((group) => (
            <section className="nav-group" key={group.label}>
              <h2>{group.label}</h2>
              {group.items.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.end}
                  onClick={() => setMenuAbierto(false)}
                  className={({ isActive }) => `nav-link ${isActive ? 'nav-link-active' : ''}`}
                >
                  <span className="material-symbols-outlined" aria-hidden="true">{item.icon}</span>
                  <span>{item.label}</span>
                </NavLink>
              ))}
            </section>
          ))}
        </nav>

        <div className="sidebar-footer">
          <span className="status-dot" />
          <div>
            <strong>API de desarrollo</strong>
            <span>localhost:8080</span>
          </div>
        </div>
      </aside>

      {menuAbierto && (
        <button
          type="button"
          className="sidebar-backdrop"
          aria-label="Cerrar menú"
          onClick={() => setMenuAbierto(false)}
        />
      )}

      <div className="main-column">
        <header className="topbar">
          <div className="topbar-leading">
            <button
              type="button"
              className="icon-button menu-toggle"
              aria-label="Abrir menú"
              aria-expanded={menuAbierto}
              onClick={() => setMenuAbierto((actual) => !actual)}
            >
              <span className="material-symbols-outlined" aria-hidden="true">menu</span>
            </button>
            <div>
              <p className="topbar-kicker">Sistema de relevamiento territorial</p>
              <strong>{pageTitles[location.pathname] ?? 'Salita'}</strong>
            </div>
          </div>

          <div className="topbar-actions">
            <div className="session-indicator">
              <span className="status-dot" />
              <span>Sesión activa</span>
            </div>
            <button type="button" className="user-menu" onClick={cerrarSesion} title="Cerrar sesión">
              <span className="user-avatar">U</span>
              <span className="user-menu-label">Cerrar sesión</span>
              <span className="material-symbols-outlined" aria-hidden="true">logout</span>
            </button>
          </div>
        </header>

        <main className="main-content">
          <Outlet />
          <footer className="app-footer">
            <span>Salita · Sistema de gestión territorial</span>
            <span>Cooperativa de trabajadores informáticos</span>
          </footer>
        </main>
      </div>
    </div>
  );
}

export default AppLayout;
