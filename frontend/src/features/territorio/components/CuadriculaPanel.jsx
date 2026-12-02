function CuadriculaPanel({
  barrio,
  cuadriculas,
  selectedId,
  onSelect,
  onCreate,
  onRefresh,
  onDeactivate,
  loading,
  deactivatingId,
}) {
  const selected = cuadriculas.find((item) => item.id === selectedId) || null;

  return (
    <section className="territory-panel territory-child-panel">
      <div className="territory-panel-heading">
        <div>
          <p className="eyebrow">NIVEL 02 / ORGANIZACIÓN</p>
          <h2>Cuadrículas</h2>
          <p className="muted-text">{barrio ? `Barrio: ${barrio.nombre}` : 'Primero seleccioná un barrio.'}</p>
        </div>
        <button type="button" className="icon-button" onClick={onRefresh} disabled={!barrio || loading} title="Actualizar cuadrículas" aria-label="Actualizar cuadrículas">
          <span className={`material-symbols-outlined ${loading ? 'spin-icon' : ''}`} aria-hidden="true">refresh</span>
        </button>
      </div>

      <button type="button" className="button button-primary child-create-button" onClick={onCreate} disabled={!barrio}>
        <span className="material-symbols-outlined" aria-hidden="true">add</span>
        Nueva cuadrícula
      </button>

      {!barrio ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">touch_app</span>
          <strong>Seleccioná un barrio</strong>
          <span>Las cuadrículas se administran dentro de cada barrio.</span>
        </div>
      ) : loading ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined spin-icon" aria-hidden="true">progress_activity</span>
          <strong>Cargando cuadrículas</strong>
          <span>Consultando las cuadrículas activas del barrio.</span>
        </div>
      ) : cuadriculas.length === 0 ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">grid_view</span>
          <strong>Sin cuadrículas registradas</strong>
          <span>Creá la primera cuadrícula para comenzar a distribuir las manzanas.</span>
        </div>
      ) : (
        <div className="child-entity-list" role="list" aria-label="Cuadrículas del barrio">
          {cuadriculas.map((cuadricula) => (
            <button
              type="button"
              role="listitem"
              key={cuadricula.id}
              className={`child-entity-item ${selectedId === cuadricula.id ? 'child-entity-item-active' : ''}`}
              onClick={() => onSelect(cuadricula)}
            >
              <span className="child-entity-index">{String(cuadricula.numero).padStart(2, '0')}</span>
              <span className="child-entity-copy">
                <strong>Cuadrícula {cuadricula.numero}</strong>
                <small>Registro #{cuadricula.id}</small>
              </span>
              <span className="material-symbols-outlined child-entity-arrow" aria-hidden="true">chevron_right</span>
            </button>
          ))}
        </div>
      )}

      <div className="territory-list-footer">
        <span>{cuadriculas.length} {cuadriculas.length === 1 ? 'cuadrícula activa' : 'cuadrículas activas'}</span>
        <span>{barrio ? barrio.codigo : '—'}</span>
      </div>

      {selected && (
        <div className="child-selected-detail">
          <div className="child-selected-heading">
            <div><span>SELECCIÓN ACTUAL</span><strong>Cuadrícula {selected.numero}</strong></div>
            <span className="entity-status entity-status-active"><span /> ACTIVA</span>
          </div>
          <div className="child-detail-row"><span>Barrio</span><strong>{selected.barrioNombre || barrio.nombre}</strong></div>
          <div className="child-detail-row"><span>Identificador</span><strong>#{selected.id}</strong></div>
          <p className="child-rule-note">La cuadrícula se conserva en el historial. Solo puede desactivarse cuando no tiene manzanas activas.</p>
          <button
            type="button"
            className="button button-danger-outline child-deactivate-button"
            onClick={() => onDeactivate(selected)}
            disabled={deactivatingId === selected.id}
          >
            <span className="material-symbols-outlined" aria-hidden="true">block</span>
            {deactivatingId === selected.id ? 'Desactivando…' : 'Desactivar cuadrícula'}
          </button>
        </div>
      )}
    </section>
  );
}

export default CuadriculaPanel;
