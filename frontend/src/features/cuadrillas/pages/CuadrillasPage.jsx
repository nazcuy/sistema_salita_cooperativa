import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function CuadrillasPage() {
  return (
    <ModuleLandingPage
      eyebrow="ORGANIZACIÓN OPERATIVA / EQUIPOS"
      title="Cuadrillas"
      description="Organización de responsables y aprendices, con historial de integrantes y asignaciones territoriales."
      icon="diversity_3"
      capabilities={[
        { title: 'Equipos de trabajo', description: 'Alta, consulta y estado de cada cuadrilla.' },
        { title: 'Integrantes y roles', description: 'Responsable y hasta tres aprendices por equipo.' },
        { title: 'Historial de integrantes', description: 'Movimientos y cambios de composición de las cuadrillas.' },
        { title: 'Asignaciones territoriales', description: 'Barrios fijos o rotativos según la planificación.' },
      ]}
    />
  );
}
export default CuadrillasPage;
