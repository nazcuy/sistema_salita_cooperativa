function ManzanaPanel({
  barrio,
  cuadricula,
  manzanas,
  selectedId,
  onSelect,
  onCreate,
  onRefresh,
  onDeactivate,
  loading,
  deactivatingId,
}) {
  const selected = manzanas.find((item) => item.id === selectedId) || null;

  return (
    <section className="territory-panel territory-child-panel">
      <div className="territory-panel-heading">
        <div>
          <p className="eyebrow">NIVEL 03 / DISTRIBUCIÓN</p>
          <h2>Manzanas</h2>
          <p className="muted-text">{cuadricula ? `Cuadrícula ${cuadricula.numero}` : 'Seleccioná una cuadrícula.'}</p>
        </div>
        <button type="button" className="icon-button" onClick={onRefresh} disabled={!cuadricula || loading} title="Actualizar manzanas" aria-label="Actualizar manzanas">
          <span className={`material-symbols-outlined ${loading ? 'spin-icon' : ''}`} aria-hidden="true">refresh</span>
        </button>
      </div>

      <button type="button" className="button button-primary child-create-button" onClick={onCreate} disabled={!cuadricula}>
        <span className="material-symbols-outlined" aria-hidden="true">add</span>
        Nueva manzana
      </button>

      {!cuadricula ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">touch_app</span>
          <strong>Seleccioná una cuadrícula</strong>
          <span>Las manzanas se agrupan dentro de una cuadrícula.</span>
        </div>
      ) : loading ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined spin-icon" aria-hidden="true">progress_activity</span>
          <strong>Cargando manzanas</strong>
          <span>Consultando las manzanas activas de la cuadrícula.</span>
        </div>
      ) : manzanas.length === 0 ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">view_module</span>
          <strong>Sin manzanas registradas</strong>
          <span>Creá una manzana para comenzar a registrar sus cuadras.</span>
        </div>
      ) : (
        <div className="child-entity-list" role="list" aria-label="Manzanas de la cuadrícula">
          {manzanas.map((manzana) => (
            <button
              type="button"
              role="listitem"
              key={manzana.id}
              className={`child-entity-item ${selectedId === manzana.id ? 'child-entity-item-active' : ''}`}
              onClick={() => onSelect(manzana)}
            >
              <span className="child-entity-index">{String(manzana.numero).padStart(2, '0')}</span>
              <span className="child-entity-copy">
                <strong>Manzana {manzana.numero}</strong>
                <small>Registro #{manzana.id}</small>
              </span>
              <span className="material-symbols-outlined child-entity-arrow" aria-hidden="true">chevron_right</span>
            </button>
          ))}
        </div>
      )}

      <div className="territory-list-footer">
        <span>{manzanas.length} {manzanas.length === 1 ? 'manzana activa' : 'manzanas activas'}</span>
        <span>{barrio ? barrio.codigo : '—'}</span>
      </div>

      {selected && (
        <div className="child-selected-detail">
          <div className="child-selected-heading">
            <div><span>SELECCIÓN ACTUAL</span><strong>Manzana {selected.numero}</strong></div>
            <span className="entity-status entity-status-active"><span /> ACTIVA</span>
          </div>
          <div className="child-detail-row"><span>Barrio</span><strong>{selected.barrioNombre || barrio?.nombre || '—'}</strong></div>
          <div className="child-detail-row"><span>Cuadrícula</span><strong>{selected.cuadriculaNumero ?? cuadricula.numero}</strong></div>
          <div className="child-detail-row"><span>Identificador</span><strong>#{selected.id}</strong></div>
          <p className="child-rule-note">La numeración de las manzanas es única en todo el barrio, no se reinicia en cada cuadrícula. Solo puede desactivarse si no tiene cuadras activas.</p>
          <button
            type="button"
            className="button button-danger-outline child-deactivate-button"
            onClick={() => onDeactivate(selected)}
            disabled={deactivatingId === selected.id}
          >
            <span className="material-symbols-outlined" aria-hidden="true">block</span>
            {deactivatingId === selected.id ? 'Desactivando…' : 'Desactivar manzana'}
          </button>
        </div>
      )}
    </section>
  );
}

export default ManzanaPanel;
