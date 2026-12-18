import { Route, Routes } from 'react-router';
import AppLayout from '../layouts/AppLayout.jsx';
import ProtectedRoute from '../layouts/ProtectedRoute.jsx';
import LoginPage from '../../features/auth/pages/LoginPage.jsx';
import DashboardPage from '../../features/dashboard/pages/DashboardPage.jsx';
import TerritorioPage from '../../features/territorio/pages/TerritorioPage.jsx';
import PersonasPage from '../../features/personas/pages/PersonasPage.jsx';
import HogaresPage from '../../features/hogares/pages/HogaresPage.jsx';
import CuadrillasPage from '../../features/cuadrillas/pages/CuadrillasPage.jsx';
import VisitasPage from '../../features/visitas/pages/VisitasPage.jsx';
import RelevamientosPage from '../../features/relevamientos/pages/RelevamientosPage.jsx';
import RevisionPage from '../../features/revision/pages/RevisionPage.jsx';
import FormulariosPage from '../../features/formularios/pages/FormulariosPage.jsx';
import UsuariosPage from '../../features/usuarios/pages/UsuariosPage.jsx';
import MapaTerritorialPage from '../../features/mapa/pages/MapaTerritorialPage.jsx';

function NotFoundPage() {
  return (
    <main className="auth-screen">
      <section className="auth-card">
        <p className="eyebrow">ERROR 404</p>
        <h1>Esta página no existe</h1>
        <p>La dirección ingresada no corresponde a una sección del sistema.</p>
        <a className="button button-primary" href="/">Volver al inicio</a>
      </section>
    </main>
  );
}

function AppRouter() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route index element={<DashboardPage />} />
          <Route path="territorio" element={<TerritorioPage />} />
          <Route path="mapa" element={<MapaTerritorialPage />} />
          <Route path="personas" element={<PersonasPage />} />
          <Route path="hogares" element={<HogaresPage />} />
          <Route path="cuadrillas" element={<CuadrillasPage />} />
          <Route path="visitas" element={<VisitasPage />} />
          <Route path="relevamientos" element={<RelevamientosPage />} />
          <Route path="revision" element={<RevisionPage />} />
          <Route path="formularios" element={<FormulariosPage />} />
          <Route path="usuarios" element={<UsuariosPage />} />
        </Route>
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}

export default AppRouter;
