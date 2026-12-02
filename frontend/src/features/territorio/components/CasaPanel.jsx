function CasaPanel({
  barrio,
  cuadricula,
  manzana,
  cuadra,
  frente,
  casas,
  selectedId,
  onSelect,
  onCreate,
  onRefresh,
  onDeactivate,
  loading,
  deactivatingId,
}) {
  const selected = casas.find((item) => item.id === selectedId) || null;

  return (
    <section className="territory-panel territory-child-panel">
      <div className="territory-panel-heading">
        <div>
          <p className="eyebrow">NIVEL 06 / VIVIENDAS</p>
          <h2>Casas</h2>
          <p className="muted-text">{frente ? `Frente ${frente.numero}` : 'Seleccioná un frente.'}</p>
        </div>
        <button type="button" className="icon-button" onClick={onRefresh} disabled={!frente || loading} title="Actualizar casas" aria-label="Actualizar casas">
          <span className={`material-symbols-outlined ${loading ? 'spin-icon' : ''}`} aria-hidden="true">refresh</span>
        </button>
      </div>

      <button type="button" className="button button-primary child-create-button" onClick={onCreate} disabled={!frente}>
        <span className="material-symbols-outlined" aria-hidden="true">add</span>
        Nueva casa
      </button>

      {!frente ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">touch_app</span>
          <strong>Seleccioná un frente</strong>
          <span>Las casas se registran dentro de cada frente.</span>
        </div>
      ) : loading ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined spin-icon" aria-hidden="true">progress_activity</span>
          <strong>Cargando casas</strong>
          <span>Consultando las viviendas registradas.</span>
        </div>
      ) : casas.length === 0 ? (
        <div className="territory-empty-state child-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">home</span>
          <strong>Sin casas registradas</strong>
          <span>Creá la primera vivienda física de este frente.</span>
        </div>
      ) : (
        <div className="child-entity-list" role="list" aria-label="Casas del frente">
          {casas.map((casa) => (
            <button
              type="button"
              role="listitem"
              key={casa.id}
              className={`child-entity-item ${selectedId === casa.id ? 'child-entity-item-active' : ''}`}
              onClick={() => onSelect(casa)}
            >
              <span className="child-entity-index">{String(casa.numeroEnFrente).padStart(2, '0')}</span>
              <span className="child-entity-copy">
                <strong>Casa {casa.numeroEnFrente}</strong>
                <small>{casa.alturaDomiciliaria || 'Altura s/n'}{casa.detalleDomicilio ? ` · ${casa.detalleDomicilio}` : ''}</small>
              </span>
              <span className="material-symbols-outlined child-entity-arrow" aria-hidden="true">chevron_right</span>
            </button>
          ))}
        </div>
      )}

      <div className="territory-list-footer">
        <span>{casas.length} {casas.length === 1 ? 'casa activa' : 'casas activas'}</span>
        <span>{frente ? `Frente ${frente.numero}` : '—'}</span>
      </div>

      {selected && (
        <div className="child-selected-detail">
          <div className="child-selected-heading">
            <div><span>SELECCIÓN ACTUAL</span><strong>Casa {selected.numeroEnFrente}</strong></div>
            <span className="entity-status entity-status-active"><span /> ACTIVA</span>
          </div>
          <div className="child-detail-row"><span>Barrio</span><strong>{selected.barrioNombre || barrio?.nombre || '—'}</strong></div>
          <div className="child-detail-row"><span>Cuadrícula</span><strong>{selected.cuadriculaNumero ?? cuadricula?.numero ?? '—'}</strong></div>
          <div className="child-detail-row"><span>Manzana</span><strong>{selected.manzanaNumero ?? manzana?.numero ?? '—'}</strong></div>
          <div className="child-detail-row"><span>Cuadra</span><strong>{selected.cuadraLado || cuadra?.lado || '—'}</strong></div>
          <div className="child-detail-row"><span>Frente</span><strong>{selected.frenteNumero ?? frente?.numero ?? '—'}</strong></div>
          <div className="child-detail-row"><span>Número interno</span><strong>{selected.numeroEnFrente}</strong></div>
          <div className="child-detail-row"><span>Altura domiciliaria</span><strong>{selected.alturaDomiciliaria || 'Sin altura / s/n'}</strong></div>
          <div className="child-detail-row"><span>Detalle</span><strong>{selected.detalleDomicilio || 'Sin detalle registrado'}</strong></div>
          <div className="child-detail-row"><span>Identificador</span><strong>#{selected.id}</strong></div>
          <p className="child-rule-note">La casa representa una vivienda física y puede contener varios hogares. El número interno es único dentro del frente. No se puede desactivar mientras tenga hogares activos.</p>
          <button
            type="button"
            className="button button-danger-outline child-deactivate-button"
            onClick={() => onDeactivate(selected)}
            disabled={deactivatingId === selected.id}
          >
            <span className="material-symbols-outlined" aria-hidden="true">block</span>
            {deactivatingId === selected.id ? 'Desactivando…' : 'Desactivar casa'}
          </button>
        </div>
      )}
    </section>
  );
}

export default CasaPanel;
