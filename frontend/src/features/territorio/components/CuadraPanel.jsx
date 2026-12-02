function CuadraPanel({
  barrio,
  cuadricula,
  manzana,
  cuadras,
  selectedId,
  onSelect,
  onCreate,
  onRefresh,
  onDeactivate,
  loading,
  deactivatingId,
}) {
  const selected = cuadras.find((item) => item.id === selectedId) || null;

  return (
    <section className="territory-panel territory-child-panel">
      <div className="territory-panel-heading">
        <div>
          <p className="eyebrow">NIVEL 04 / LADOS</p>
          <h2>Cuadras</h2>
          <p className="muted-text">{manzana ? `Manzana ${manzana.numero}` : 'Seleccioná una manzana.'}</p>
        </div>
        <button type="button" className="icon-button" onClick={onRefresh} disabled={!manzana || loading} title="Actualizar cuadras" aria-label="Actualizar cuadras">
          <span className={`material-symbols-outlined ${loading ? 'spin-icon' : ''}`} aria-hidden="true">refresh</span>
        </button>
      </div>

      <button type="button" className="button button-primary child-create-button" onClick={onCreate} disabled={!manzana}>
        <span className="material-symbols-outlined" aria-hidden="true">add</span>
        Nueva cuadra
      </button>

      {!manzana ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">touch_app</span>
          <strong>Seleccioná una manzana</strong>
          <span>Las cuadras representan los lados de una manzana.</span>
        </div>
      ) : loading ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined spin-icon" aria-hidden="true">progress_activity</span>
          <strong>Cargando cuadras</strong>
          <span>Consultando los lados registrados.</span>
        </div>
      ) : cuadras.length === 0 ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">signpost</span>
          <strong>Sin cuadras registradas</strong>
          <span>Creá un lado para comenzar a registrar frentes.</span>
        </div>
      ) : (
        <div className="child-entity-list" role="list" aria-label="Cuadras de la manzana">
          {cuadras.map((cuadra) => (
            <button
              type="button"
              role="listitem"
              key={cuadra.id}
              className={`child-entity-item ${selectedId === cuadra.id ? 'child-entity-item-active' : ''}`}
              onClick={() => onSelect(cuadra)}
            >
              <span className="child-entity-index">{cuadra.lado}</span>
              <span className="child-entity-copy">
                <strong>Lado {cuadra.lado}</strong>
                <small>{cuadra.nombreOriginalCalle || `Registro #${cuadra.id}`}</small>
              </span>
              <span className="material-symbols-outlined child-entity-arrow" aria-hidden="true">chevron_right</span>
            </button>
          ))}
        </div>
      )}

      <div className="territory-list-footer">
        <span>{cuadras.length} {cuadras.length === 1 ? 'cuadra activa' : 'cuadras activas'}</span>
        <span>{manzana ? `M${manzana.numero}` : '—'}</span>
      </div>

      {selected && (
        <div className="child-selected-detail">
          <div className="child-selected-heading">
            <div><span>SELECCIÓN ACTUAL</span><strong>Lado {selected.lado}</strong></div>
            <span className="entity-status entity-status-active"><span /> ACTIVA</span>
          </div>
          <div className="child-detail-row"><span>Barrio</span><strong>{selected.barrioNombre || barrio?.nombre || '—'}</strong></div>
          <div className="child-detail-row"><span>Cuadrícula</span><strong>{selected.cuadriculaNumero ?? cuadricula?.numero ?? '—'}</strong></div>
          <div className="child-detail-row"><span>Manzana</span><strong>{selected.manzanaNumero ?? manzana?.numero ?? '—'}</strong></div>
          <div className="child-detail-row"><span>Calle</span><strong>{selected.nombreOriginalCalle || 'Sin nombre registrado'}</strong></div>
          <div className="child-detail-row"><span>Identificador</span><strong>#{selected.id}</strong></div>
          <p className="child-rule-note">El lado no puede repetirse dentro de la misma manzana. Para desactivar esta cuadra primero deben desactivarse sus frentes activos.</p>
          <button
            type="button"
            className="button button-danger-outline child-deactivate-button"
            onClick={() => onDeactivate(selected)}
            disabled={deactivatingId === selected.id}
          >
            <span className="material-symbols-outlined" aria-hidden="true">block</span>
            {deactivatingId === selected.id ? 'Desactivando…' : 'Desactivar cuadra'}
          </button>
        </div>
      )}
    </section>
  );
}

export default CuadraPanel;
