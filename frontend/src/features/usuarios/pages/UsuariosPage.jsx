import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function UsuariosPage() {
  return (
    <ModuleLandingPage
      eyebrow="CONFIGURACIÓN / SEGURIDAD"
      title="Usuarios y permisos"
      description="Administración de las cuentas que acceden al sistema y de sus responsabilidades."
      icon="manage_accounts"
      capabilities={[
        { title: 'Cuentas de acceso', description: 'Consulta y administración de usuarios.' },
        { title: 'Roles globales', description: 'Administradores y revisores del sistema.' },
        { title: 'Roles de cuadrilla', description: 'Responsables y aprendices según su pertenencia al equipo.' },
        { title: 'Estado de acceso', description: 'Control de cuentas activas e inactivas.' },
      ]}
    />
  );
}
export default UsuariosPage;
