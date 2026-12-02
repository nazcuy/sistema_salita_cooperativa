function BarrioDetail({ barrio, onDeactivate, deactivating }) {
  if (!barrio) {
    return (
      <section className="territory-panel barrio-detail-empty">
        <div className="detail-empty-symbol material-symbols-outlined" aria-hidden="true">ads_click</div>
        <p className="eyebrow">DETALLE DEL REGISTRO</p>
        <h2>Seleccioná un barrio</h2>
        <p className="muted-text">Elegí un barrio del listado para consultar su información y continuar con la estructura territorial.</p>
      </section>
    );
  }

  return (
    <section className="territory-panel barrio-detail-panel">
      <div className="territory-panel-heading">
        <div>
          <p className="eyebrow">DETALLE DEL REGISTRO / #{String(barrio.id).padStart(4, '0')}</p>
          <h2>{barrio.nombre}</h2>
        </div>
        <span className="entity-status entity-status-active"><span /> ACTIVO</span>
      </div>

      <div className="barrio-data-grid">
        <div className="barrio-data-cell">
          <span>Código</span>
          <strong>{barrio.codigo}</strong>
        </div>
        <div className="barrio-data-cell">
          <span>Identificador</span>
          <strong>#{barrio.id}</strong>
        </div>
        <div className="barrio-data-cell barrio-data-cell-wide">
          <span>Descripción</span>
          <strong className={barrio.descripcion ? '' : 'detail-not-provided'}>
            {barrio.descripcion || 'Sin descripción registrada'}
          </strong>
        </div>
        {barrio.createdAt && (
          <div className="barrio-data-cell">
            <span>Fecha de alta</span>
            <strong>{new Date(barrio.createdAt).toLocaleDateString('es-AR')}</strong>
          </div>
        )}
      </div>

      <div className="barrio-detail-note">
        <span className="material-symbols-outlined" aria-hidden="true">account_tree</span>
        <div>
          <strong>Estructura del barrio</strong>
          <p>Las cuadrículas de este barrio se administran en el panel siguiente. No se puede desactivar el barrio mientras conserve cuadrículas activas.</p>
        </div>
      </div>

      <div className="barrio-detail-actions">
        <button type="button" className="button button-danger-outline" onClick={() => onDeactivate(barrio)} disabled={deactivating}>
          <span className="material-symbols-outlined" aria-hidden="true">block</span>
          {deactivating ? 'Desactivando…' : 'Desactivar barrio'}
        </button>
      </div>
    </section>
  );
}

export default BarrioDetail;
