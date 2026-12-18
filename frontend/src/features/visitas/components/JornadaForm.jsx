import { useEffect, useMemo, useState } from 'react';
import { jornadaService } from '../services/jornadaService.js';

function todayLocal() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${now.getFullYear()}-${month}-${day}`;
}

function describeSector(sector) {
  const tipo = sector.tipo === 'MANZANA' ? 'Manzana' : 'Frente';
  return sector.descripcion || `${tipo} ${sector.id}`;
}

function JornadaForm({ cuadrillas, onCancel, onSubmit, saving }) {
  const [cuadrillaId, setCuadrillaId] = useState('');
  const [asignaciones, setAsignaciones] = useState([]);
  const [asignacionId, setAsignacionId] = useState('');
  const [sectoresSeleccionados, setSectoresSeleccionados] = useState([]);
  const [fecha, setFecha] = useState(todayLocal());
  const [observaciones, setObservaciones] = useState('');
  const [loadingAsignaciones, setLoadingAsignaciones] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!cuadrillaId) return undefined;

    let vigente = true;
    jornadaService.listarAsignaciones(cuadrillaId)
      .then((resultado) => {
        if (!vigente) return;
        const activas = (resultado || []).filter((item) => item.vigente !== false);
        setAsignaciones(activas);
        setAsignacionId(activas[0] ? String(activas[0].id) : '');
        setSectoresSeleccionados((activas[0]?.sectores || []).map((sector) => `${sector.tipo}:${sector.id}`));
      })
      .catch((cause) => {
        if (vigente) setError(cause.message || 'No se pudieron consultar las asignaciones territoriales.');
      })
      .finally(() => {
        if (vigente) setLoadingAsignaciones(false);
      });

    return () => { vigente = false; };
  }, [cuadrillaId]);

  const asignacion = useMemo(
    () => asignaciones.find((item) => String(item.id) === asignacionId),
    [asignaciones, asignacionId],
  );

  const alternarSector = (sector) => {
    const key = `${sector.tipo}:${sector.id}`;
    setSectoresSeleccionados((actuales) => (
      actuales.includes(key) ? actuales.filter((item) => item !== key) : [...actuales, key]
    ));
  };

  const enviar = async (event) => {
    event.preventDefault();
    setError('');
    if (!asignacionId) {
      setError('Seleccioná una asignación territorial vigente para esta cuadrilla.');
      return;
    }
    if (!asignacion?.alcanceCompleto && sectoresSeleccionados.length === 0) {
      setError('Seleccioná al menos un sector territorial.');
      return;
    }

    const sectores = asignacion?.alcanceCompleto
      ? []
      : (asignacion.sectores || [])
        .filter((sector) => sectoresSeleccionados.includes(`${sector.tipo}:${sector.id}`))
        .map(({ tipo, id }) => ({ tipo, id }));

    await onSubmit({
      tipo: 'RELEVAMIENTO',
      fecha,
      asignacionTerritorialId: Number(asignacionId),
      sectores,
      observaciones: observaciones.trim() || null,
    });
  };

  return (
    <form className="ops-form-card" onSubmit={enviar}>
      <div className="ops-form-heading">
        <div>
          <p className="eyebrow">PLANIFICACIÓN</p>
          <h2>Nueva jornada de relevamiento</h2>
          <p className="muted-text">La jornada usa una asignación territorial vigente de la cuadrilla.</p>
        </div>
        <button type="button" className="button button-secondary button-small" onClick={onCancel}>Cerrar</button>
      </div>

      {error && <div className="form-alert" role="alert">{error}</div>}
      {cuadrillas.filter((item) => item.activa !== false).length === 0 && (
        <div className="ops-inline-notice">
          <span>No hay cuadrillas activas disponibles. Primero hay que registrar una cuadrilla y asignarle territorio.</span>
        </div>
      )}

      <div className="ops-form-grid">
        <label className="form-field">
          <span>Cuadrilla</span>
          <select value={cuadrillaId} onChange={(event) => {
            const siguiente = event.target.value;
            setCuadrillaId(siguiente);
            setAsignaciones([]);
            setAsignacionId('');
            setSectoresSeleccionados([]);
            setLoadingAsignaciones(Boolean(siguiente));
            setError('');
          }} required>
            <option value="">Seleccionar cuadrilla</option>
            {cuadrillas.filter((item) => item.activa !== false).map((item) => (
              <option key={item.id} value={item.id}>{item.codigo} · {item.nombre}</option>
            ))}
          </select>
        </label>
        <label className="form-field">
          <span>Fecha de la jornada</span>
          <input type="date" value={fecha} onChange={(event) => setFecha(event.target.value)} required />
        </label>
      </div>

      <label className="form-field">
        <span>Asignación territorial</span>
        <select
          value={asignacionId}
          onChange={(event) => {
            const siguienteId = event.target.value;
            setAsignacionId(siguienteId);
            const siguiente = asignaciones.find((item) => String(item.id) === siguienteId);
            setSectoresSeleccionados((siguiente?.sectores || []).map((sector) => `${sector.tipo}:${sector.id}`));
          }}
          disabled={!cuadrillaId || loadingAsignaciones || asignaciones.length === 0}
          required
        >
          <option value="">{loadingAsignaciones ? 'Cargando asignaciones…' : 'Seleccionar asignación'}</option>
          {asignaciones.map((item) => (
            <option key={item.id} value={item.id}>
              {item.barrioNombre} · {item.tipo === 'HABITUAL' ? 'Habitual' : 'Temporal'}
              {item.alcanceCompleto ? ' · Barrio completo' : ' · Sectores específicos'}
            </option>
          ))}
        </select>
        {cuadrillaId && !loadingAsignaciones && asignaciones.length === 0 && (
          <small className="ops-help">Esta cuadrilla no tiene asignaciones territoriales vigentes. Primero hay que configurarlas en Cuadrillas.</small>
        )}
      </label>

      {asignacion && (
        <div className="ops-sector-box">
          <div className="ops-inline-heading">
            <strong>Alcance de la jornada</strong>
            <span className="ops-mini-tag">{asignacion.barrioNombre}</span>
          </div>
          {asignacion.alcanceCompleto ? (
            <p className="muted-text">Se trabajará sobre todo el barrio asignado.</p>
          ) : (
            <>
              <p className="muted-text">La asignación es parcial. Indicá qué sectores se trabajarán en esta jornada.</p>
              <div className="ops-check-grid">
                {(asignacion.sectores || []).map((sector) => {
                  const key = `${sector.tipo}:${sector.id}`;
                  return (
                    <label className="ops-check-option" key={key}>
                      <input
                        type="checkbox"
                        checked={sectoresSeleccionados.includes(key)}
                        onChange={() => alternarSector(sector)}
                      />
                      <span>{describeSector(sector)}</span>
                    </label>
                  );
                })}
              </div>
              {(asignacion.sectores || []).length === 0 && (
                <p className="ops-help">La asignación parcial no informa sectores disponibles. Revisá la asignación territorial.</p>
              )}
            </>
          )}
        </div>
      )}

      <label className="form-field">
        <span>Observaciones de planificación (opcional)</span>
        <textarea value={observaciones} onChange={(event) => setObservaciones(event.target.value)} rows="3" maxLength="2000" />
      </label>

      <div className="ops-form-actions">
        <button type="button" className="button button-secondary" onClick={onCancel}>Cancelar</button>
        <button type="submit" className="button button-primary" disabled={saving || loadingAsignaciones || !asignaciones.length}>
          {saving ? 'Guardando…' : 'Crear jornada'}
        </button>
      </div>
    </form>
  );
}

export default JornadaForm;
