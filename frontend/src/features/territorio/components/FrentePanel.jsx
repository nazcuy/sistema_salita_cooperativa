function FrentePanel({
  barrio,
  cuadricula,
  manzana,
  cuadra,
  frentes,
  selectedId,
  onSelect,
  onCreate,
  onRefresh,
  onDeactivate,
  loading,
  deactivatingId,
}) {
  const selected = frentes.find((item) => item.id === selectedId) || null;

  return (
    <section className="territory-panel territory-child-panel">
      <div className="territory-panel-heading">
        <div>
          <p className="eyebrow">NIVEL 05 / ACCESOS</p>
          <h2>Frentes</h2>
          <p className="muted-text">{cuadra ? `Lado ${cuadra.lado}` : 'Seleccioná una cuadra.'}</p>
        </div>
        <button type="button" className="icon-button" onClick={onRefresh} disabled={!cuadra || loading} title="Actualizar frentes" aria-label="Actualizar frentes">
          <span className={`material-symbols-outlined ${loading ? 'spin-icon' : ''}`} aria-hidden="true">refresh</span>
        </button>
      </div>

      <button type="button" className="button button-primary child-create-button" onClick={onCreate} disabled={!cuadra}>
        <span className="material-symbols-outlined" aria-hidden="true">add</span>
        Nuevo frente
      </button>

      {!cuadra ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">touch_app</span>
          <strong>Seleccioná una cuadra</strong>
          <span>Los frentes se numeran dentro de cada lado.</span>
        </div>
      ) : loading ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined spin-icon" aria-hidden="true">progress_activity</span>
          <strong>Cargando frentes</strong>
          <span>Consultando los accesos registrados.</span>
        </div>
      ) : frentes.length === 0 ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">door_front</span>
          <strong>Sin frentes registrados</strong>
          <span>Creá el primer frente para comenzar a registrar casas.</span>
        </div>
      ) : (
        <div className="child-entity-list" role="list" aria-label="Frentes de la cuadra">
          {frentes.map((frente) => (
            <button
              type="button"
              role="listitem"
              key={frente.id}
              className={`child-entity-item ${selectedId === frente.id ? 'child-entity-item-active' : ''}`}
              onClick={() => onSelect(frente)}
            >
              <span className="child-entity-index">{String(frente.numero).padStart(2, '0')}</span>
              <span className="child-entity-copy">
                <strong>Frente {frente.numero}</strong>
                <small>{frente.referencia || `Registro #${frente.id}`}</small>
              </span>
              <span className="material-symbols-outlined child-entity-arrow" aria-hidden="true">chevron_right</span>
            </button>
          ))}
        </div>
      )}

      <div className="territory-list-footer">
        <span>{frentes.length} {frentes.length === 1 ? 'frente activo' : 'frentes activos'}</span>
        <span>{cuadra ? `Lado ${cuadra.lado}` : '—'}</span>
      </div>

      {selected && (
        <div className="child-selected-detail">
          <div className="child-selected-heading">
            <div><span>SELECCIÓN ACTUAL</span><strong>Frente {selected.numero}</strong></div>
            <span className="entity-status entity-status-active"><span /> ACTIVO</span>
          </div>
          <div className="child-detail-row"><span>Barrio</span><strong>{selected.barrioNombre || barrio?.nombre || '—'}</strong></div>
          <div className="child-detail-row"><span>Cuadrícula</span><strong>{selected.cuadriculaNumero ?? cuadricula?.numero ?? '—'}</strong></div>
          <div className="child-detail-row"><span>Manzana</span><strong>{selected.manzanaNumero ?? manzana?.numero ?? '—'}</strong></div>
          <div className="child-detail-row"><span>Cuadra</span><strong>{selected.cuadraLado || cuadra?.lado || '—'}</strong></div>
          <div className="child-detail-row"><span>Referencia</span><strong>{selected.referencia || 'Sin referencia registrada'}</strong></div>
          <div className="child-detail-row"><span>Identificador</span><strong>#{selected.id}</strong></div>
          <p className="child-rule-note">El número de frente es único dentro de su cuadra. Un frente puede contener varias casas; no se puede desactivar mientras tenga casas activas.</p>
          <button
            type="button"
            className="button button-danger-outline child-deactivate-button"
            onClick={() => onDeactivate(selected)}
            disabled={deactivatingId === selected.id}
          >
            <span className="material-symbols-outlined" aria-hidden="true">block</span>
            {deactivatingId === selected.id ? 'Desactivando…' : 'Desactivar frente'}
          </button>
        </div>
      )}
    </section>
  );
}

export default FrentePanel;
