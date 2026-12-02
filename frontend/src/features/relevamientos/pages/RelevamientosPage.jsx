import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function RelevamientosPage() {
  return (
    <ModuleLandingPage
      eyebrow="TRABAJO DE CAMPO / REGISTRO"
      title="Relevamientos"
      description="Carga, consulta y seguimiento de la información obtenida durante las visitas domiciliarias."
      icon="assignment"
      capabilities={[
        { title: 'Nuevo relevamiento', description: 'Inicio de un relevamiento vinculado a una visita y un hogar.' },
        { title: 'Carga de respuestas', description: 'Formularios dinámicos según la versión publicada.' },
        { title: 'Borradores y envío', description: 'Guardado del trabajo y envío a revisión cuando esté completo.' },
        { title: 'Historial de estados', description: 'Trazabilidad de cambios, observaciones y responsables.' },
      ]}
    />
  );
}
export default RelevamientosPage;
