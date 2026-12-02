import PageHeader from './PageHeader.jsx';

function ModuleLandingPage({ eyebrow, title, description, icon, capabilities, note }) {
  return (
    <div className="page-stack">
      <PageHeader eyebrow={eyebrow} title={title} description={description} />

      <section className="module-intro-card">
        <div className="module-intro-icon">
          <span className="material-symbols-outlined" aria-hidden="true">{icon}</span>
        </div>
        <div className="module-intro-copy">
          <span className="status-label">MÓDULO PLANIFICADO</span>
          <h2>Un espacio de trabajo propio</h2>
          <p>{note || 'Esta sección se va a conectar con los servicios del backend y tendrá sus operaciones, filtros y estados propios.'}</p>
        </div>
      </section>

      <section className="section-block">
        <div className="section-heading">
          <div>
            <p className="eyebrow">ALCANCE DEL MÓDULO</p>
            <h2>Funciones previstas</h2>
          </div>
          <span className="section-count">{String(capabilities.length).padStart(2, '0')} FUNCIONES</span>
        </div>
        <div className="capability-grid">
          {capabilities.map((capability, index) => (
            <article className="capability-card" key={capability.title}>
              <span className="capability-number">{String(index + 1).padStart(2, '0')}</span>
              <div>
                <h3>{capability.title}</h3>
                <p>{capability.description}</p>
              </div>
            </article>
          ))}
        </div>
      </section>

      <div className="integration-notice">
        <span className="material-symbols-outlined" aria-hidden="true">integration_instructions</span>
        <div>
          <strong>Interfaz preparada; datos reales pendientes de conexión</strong>
          <p>Los listados, formularios y acciones se incorporarán al verificar los contratos de la API correspondiente.</p>
        </div>
      </div>
    </div>
  );
}

export default ModuleLandingPage;
