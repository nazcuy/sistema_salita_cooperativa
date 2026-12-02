import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function PersonasPage() {
  return (
    <ModuleLandingPage
      eyebrow="REGISTRO SOCIAL / COMUNIDAD"
      title="Personas"
      description="Consulta y gestión de las personas relevadas, sus datos y sus vínculos dentro del territorio."
      icon="groups"
      capabilities={[
        { title: 'Padrón de personas', description: 'Búsqueda y consulta de personas registradas.' },
        { title: 'Ficha personal', description: 'Datos de identificación y medios de contacto.' },
        { title: 'Vínculos con hogares', description: 'Consulta de pertenencias actuales e históricas.' },
        { title: 'Alertas de duplicidad', description: 'Advertencia cuando una persona figura en más de un hogar simultáneamente.' },
      ]}
    />
  );
}
export default PersonasPage;
