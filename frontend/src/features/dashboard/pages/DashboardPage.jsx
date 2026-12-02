import { Link } from 'react-router';
import PageHeader from '../../../shared/components/PageHeader.jsx';
import MetricCard from '../../../shared/components/MetricCard.jsx';

const quickLinks = [
  { to: '/territorio', icon: 'map', title: 'Explorar territorio', description: 'Consultar barrios y estructura territorial.' },
  { to: '/cuadrillas', icon: 'diversity_3', title: 'Organizar cuadrillas', description: 'Equipos de trabajo e integrantes.' },
  { to: '/visitas', icon: 'route', title: 'Gestionar visitas', description: 'Planificación y seguimiento del trabajo de campo.' },
  { to: '/revision', icon: 'fact_check', title: 'Revisar relevamientos', description: 'Validación, rechazo y seguimiento.' },
];

function DashboardPage() {
  return (
    <div className="page-stack">
      <PageHeader
        eyebrow="PANEL GENERAL / SALITA"
        title="Centro de operaciones"
        description="Una vista común para organizar el territorio y acompañar el trabajo de las cuadrillas."
      />

      <section className="metrics-grid">
        <MetricCard label="Barrios registrados" icon="location_city" note="Dato pendiente de conexión" />
        <MetricCard label="Cuadrillas activas" icon="groups" note="Dato pendiente de conexión" />
        <MetricCard label="Visitas en curso" icon="route" note="Dato pendiente de conexión" />
        <MetricCard label="Para revisar" icon="fact_check" note="Dato pendiente de conexión" />
      </section>

      <section className="section-block">
        <div className="section-heading">
          <div>
            <p className="eyebrow">ACCESOS DIRECTOS</p>
            <h2>¿Qué necesitás hacer?</h2>
          </div>
          <span className="section-count">MÓDULOS DEL SISTEMA</span>
        </div>
        <div className="quick-link-grid">
          {quickLinks.map((item, index) => (
            <Link to={item.to} className="quick-link-card" key={item.to}>
              <div className="quick-link-top">
                <span className="material-symbols-outlined" aria-hidden="true">{item.icon}</span>
                <span className="capability-number">0{index + 1}</span>
              </div>
              <h3>{item.title}</h3>
              <p>{item.description}</p>
              <span className="quick-link-action">ABRIR MÓDULO <span aria-hidden="true">↗</span></span>
            </Link>
          ))}
        </div>
      </section>

      <div className="integration-notice">
        <span className="material-symbols-outlined" aria-hidden="true">database</span>
        <div>
          <strong>Panel visual inicial</strong>
          <p>Los indicadores se completarán cuando conectemos los endpoints de consulta. No se muestran cifras de ejemplo para evitar confundirlas con datos reales.</p>
        </div>
      </div>
    </div>
  );
}

export default DashboardPage;
