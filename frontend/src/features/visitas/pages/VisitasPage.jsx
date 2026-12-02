import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function VisitasPage() {
  return (
    <ModuleLandingPage
      eyebrow="TRABAJO DE CAMPO / PLANIFICACIÓN"
      title="Visitas"
      description="Organización y seguimiento de las jornadas de trabajo territorial de cada cuadrilla."
      icon="route"
      capabilities={[
        { title: 'Planificación', description: 'Consulta de visitas por fecha, barrio y cuadrilla.' },
        { title: 'Equipo participante', description: 'Responsable y acompañantes asignados a cada visita.' },
        { title: 'Estado de la visita', description: 'Seguimiento de jornadas abiertas, finalizadas o canceladas.' },
        { title: 'Acceso al territorio', description: 'Consulta del sector asignado y de los relevamientos asociados.' },
      ]}
    />
  );
}
export default VisitasPage;
