import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function RevisionPage() {
  return (
    <ModuleLandingPage
      eyebrow="CONTROL DE CALIDAD / VALIDACIÓN"
      title="Revisión de relevamientos"
      description="Bandeja de trabajo para revisar la información enviada por las cuadrillas y resolver su estado."
      icon="fact_check"
      capabilities={[
        { title: 'Bandeja de revisión', description: 'Relevamientos pendientes de intervención.' },
        { title: 'Detalle de respuestas', description: 'Lectura del formulario y de la información relevada.' },
        { title: 'Validar o rechazar', description: 'Resolución con observaciones y trazabilidad.' },
        { title: 'Reabrir', description: 'Devolución a borrador cuando corresponda.' },
      ]}
    />
  );
}
export default RevisionPage;
