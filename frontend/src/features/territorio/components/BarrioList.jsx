function BarrioList({ barrios, selectedId, onSelect, loading, search, onSearchChange, onRefresh }) {
  const normalizedSearch = search.trim().toLocaleLowerCase('es-AR');
  const filtered = barrios.filter((barrio) => (
    `${barrio.codigo} ${barrio.nombre} ${barrio.descripcion || ''}`
      .toLocaleLowerCase('es-AR')
      .includes(normalizedSearch)
  ));

  return (
    <section className="territory-panel territory-list-panel">
      <div className="territory-panel-heading">
        <div>
          <p className="eyebrow">REGISTRO TERRITORIAL</p>
          <h2>Barrios</h2>
          <p className="muted-text">Unidades territoriales activas.</p>
        </div>
        <button type="button" className="icon-button" onClick={onRefresh} disabled={loading} title="Actualizar listado" aria-label="Actualizar listado">
          <span className={`material-symbols-outlined ${loading ? 'spin-icon' : ''}`} aria-hidden="true">refresh</span>
        </button>
      </div>

      <label className="territory-search">
        <span className="material-symbols-outlined" aria-hidden="true">search</span>
        <input
          value={search}
          onChange={(event) => onSearchChange(event.target.value)}
          placeholder="Buscar por código o nombre…"
          aria-label="Buscar barrios"
        />
        {search && <button type="button" onClick={() => onSearchChange('')} aria-label="Limpiar búsqueda">×</button>}
      </label>

      {loading ? (
        <div className="territory-empty-state">
          <span className="material-symbols-outlined spin-icon" aria-hidden="true">progress_activity</span>
          <strong>Cargando barrios</strong>
          <span>Consultando el registro territorial.</span>
        </div>
      ) : filtered.length === 0 ? (
        <div className="territory-empty-state">
          <span className="material-symbols-outlined" aria-hidden="true">location_city</span>
          <strong>{barrios.length === 0 ? 'Todavía no hay barrios' : 'No encontramos coincidencias'}</strong>
          <span>{barrios.length === 0 ? 'Creá el primer barrio para comenzar a organizar el territorio.' : 'Probá con otro código o nombre.'}</span>
        </div>
      ) : (
        <div className="barrio-list" role="list">
          {filtered.map((barrio) => (
            <button
              type="button"
              role="listitem"
              key={barrio.id}
              className={`barrio-list-item ${selectedId === barrio.id ? 'barrio-list-item-active' : ''}`}
              onClick={() => onSelect(barrio)}
            >
              <span className="barrio-list-icon material-symbols-outlined" aria-hidden="true">location_city</span>
              <span className="barrio-list-copy">
                <strong>{barrio.nombre}</strong>
                <span>{barrio.codigo}</span>
              </span>
              <span className="material-symbols-outlined barrio-list-arrow" aria-hidden="true">chevron_right</span>
            </button>
          ))}
        </div>
      )}

      <div className="territory-list-footer">
        <span>{filtered.length} {filtered.length === 1 ? 'barrio visible' : 'barrios visibles'}</span>
        <span>Solo activos</span>
      </div>
    </section>
  );
}

export default BarrioList;
