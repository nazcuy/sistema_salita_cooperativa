import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function FormulariosPage() {
  return (
    <ModuleLandingPage
      eyebrow="CONFIGURACIÓN / INSTRUMENTOS DE RELEVAMIENTO"
      title="Formularios"
      description="Diseño y administración de los formularios utilizados para recopilar información en territorio."
      icon="dynamic_form"
      capabilities={[
        { title: 'Formularios', description: 'Listado y administración de instrumentos de relevamiento.' },
        { title: 'Preguntas y opciones', description: 'Organización de preguntas, tipos de respuesta y opciones.' },
        { title: 'Versiones', description: 'Historial de versiones y publicación de cambios.' },
        { title: 'Vigencia', description: 'Control de qué versión se utiliza en cada relevamiento.' },
      ]}
    />
  );
}
export default FormulariosPage;
