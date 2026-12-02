import ModuleLandingPage from '../../../shared/components/ModuleLandingPage.jsx';

function HogaresPage() {
  return (
    <ModuleLandingPage
      eyebrow="REGISTRO TERRITORIAL / DOMICILIOS"
      title="Hogares"
      description="Administración de los hogares asociados a cada casa y de las personas que los integran."
      icon="cottage"
      capabilities={[
        { title: 'Listado de hogares', description: 'Consulta y filtrado por barrio, manzana y domicilio.' },
        { title: 'Composición del hogar', description: 'Integrantes, vínculos y datos relevantes del grupo conviviente.' },
        { title: 'Historial', description: 'Registro de cambios y pertenencias a lo largo del tiempo.' },
        { title: 'Varios hogares por casa', description: 'Gestión de más de un hogar en una misma unidad domiciliaria.' },
      ]}
    />
  );
}
export default HogaresPage;
