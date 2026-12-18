import { useMemo, useState } from 'react';

function formatCasa(casa) {
  const partes = [
    `Frente ${casa.frenteNumero ?? '—'}`,
    `Casa ${casa.numeroEnFrente ?? '—'}`,
  ];
  if (casa.alturaDomiciliaria) partes.push(`Altura ${casa.alturaDomiciliaria}`);
  if (casa.cuadraLado) partes.push(`Lado ${casa.cuadraLado}`);
  if (casa.manzanaNumero !== undefined && casa.manzanaNumero !== null) partes.push(`Manzana ${casa.manzanaNumero}`);
  return partes.join(' · ');
}

function VisitaForm({ casas, integrantes, onCancel, onSubmit, saving, onAddTerritory }) {
  const integrantesIniciales = (integrantes || [])
    .filter((item) => item.vigente !== false)
    .slice()
    .sort((a, b) => (a.rol === 'RESPONSABLE' ? -1 : 0) - (b.rol === 'RESPONSABLE' ? -1 : 0) || (a.posicion ?? 99) - (b.posicion ?? 99))
    .slice(0, 4);
  const participantesIniciales = integrantesIniciales.map((item) => String(item.id));
  const responsableInicial = integrantesIniciales.find((item) => item.rol === 'RESPONSABLE') || integrantesIniciales[0];

  const [casaId, setCasaId] = useState('');
  const [busqueda, setBusqueda] = useState('');
  const [participantes, setParticipantes] = useState(participantesIniciales);
  const [responsableId, setResponsableId] = useState(responsableInicial ? String(responsableInicial.id) : '');
  const [motivoDelegacion, setMotivoDelegacion] = useState('');
  const [observaciones, setObservaciones] = useState('');
  const [error, setError] = useState('');

  const integrantesActivos = useMemo(
    () => (integrantes || [])
      .filter((item) => item.vigente !== false)
      .slice()
      .sort((a, b) => (a.rol === 'RESPONSABLE' ? -1 : 0) - (b.rol === 'RESPONSABLE' ? -1 : 0) || (a.posicion ?? 99) - (b.posicion ?? 99)),
    [integrantes],
  );

  const casasFiltradas = useMemo(() => {
    const termino = busqueda.trim().toLocaleLowerCase('es-AR');
    const activas = (casas || []).filter((item) => item.activo !== false);
    if (!termino) return activas;
    return activas.filter((casa) => (
      `${formatCasa(casa)} ${casa.detalleDomicilio || ''}`.toLocaleLowerCase('es-AR').includes(termino)
    ));
  }, [casas, busqueda]);

  const alternarParticipante = (id) => {
    const key = String(id);
    if (participantes.includes(key)) {
      const siguientes = participantes.filter((item) => item !== key);
      setParticipantes(siguientes);
      if (key === responsableId) setResponsableId(siguientes[0] || '');
      return;
    }
    if (participantes.length < 4) setParticipantes([...participantes, key]);
  };

  const enviar = async (event) => {
    event.preventDefault();
    setError('');
    if (!casaId) {
      setError('Seleccioná la casa donde se realizará el intento.');
      return;
    }
    if (participantes.length === 0) {
      setError('Seleccioná al menos un integrante de la cuadrilla.');
      return;
    }
    if (!responsableId || !participantes.includes(responsableId)) {
      setError('Seleccioná quién será responsable operativo de esta visita.');
      return;
    }
    const responsable = integrantesActivos.find((item) => String(item.id) === responsableId);
    const delegado = responsable?.rol !== 'RESPONSABLE';
    if (delegado && motivoDelegacion.trim().length < 5) {
      setError('Indicá el motivo de la delegación (mínimo 5 caracteres).');
      return;
    }

    await onSubmit({
      casaId: Number(casaId),
      integrantesCuadrillaIds: participantes.map(Number),
      responsableOperativoIntegranteCuadrillaId: Number(responsableId),
      motivoDelegacion: delegado ? motivoDelegacion.trim() : null,
      observaciones: observaciones.trim() || null,
    });
  };

  const responsableSeleccionado = integrantesActivos.find((item) => String(item.id) === responsableId);
  const delegado = responsableSeleccionado && responsableSeleccionado.rol !== 'RESPONSABLE';

  return (
    <form className="ops-form-card" onSubmit={enviar}>
      <div className="ops-form-heading">
        <div>
          <p className="eyebrow">TRABAJO DE CAMPO</p>
          <h2>Registrar intento de visita</h2>
          <p className="muted-text">Cada visita registra un intento individual en una casa.</p>
        </div>
        <button type="button" className="button button-secondary button-small" onClick={onCancel}>Cerrar</button>
      </div>

      {error && <div className="form-alert" role="alert">{error}</div>}

      <label className="form-field">
        <span>Buscar casa</span>
        <input value={busqueda} onChange={(event) => setBusqueda(event.target.value)} placeholder="Frente, casa, altura, manzana…" />
      </label>
      <label className="form-field">
        <span>Casa</span>
        <select value={casaId} onChange={(event) => setCasaId(event.target.value)} required>
          <option value="">Seleccionar casa del barrio asignado</option>
          {casasFiltradas.map((casa) => (
            <option key={casa.id} value={casa.id}>
              {formatCasa(casa)}{casa.detalleDomicilio ? ` · ${casa.detalleDomicilio}` : ''}
            </option>
          ))}
        </select>
        <small className="ops-help">Se muestran las casas activas dentro del barrio y los sectores de esta jornada.</small>
      </label>

      {casasFiltradas.length === 0 && (
        <div className="ops-inline-notice">
          <span>No hay casas disponibles con esa búsqueda.</span>
          <button type="button" className="text-button" onClick={onAddTerritory}>Agregar frente o casa</button>
        </div>
      )}

      <div className="ops-field-group">
        <div className="ops-inline-heading">
          <strong>Integrantes que participan</strong>
          <span className="ops-mini-tag">Hasta 4 personas</span>
        </div>
        {integrantesActivos.length === 0 ? (
          <p className="ops-help">La cuadrilla no tiene integrantes vigentes. Hay que configurarlos antes de registrar una visita.</p>
        ) : (
          <div className="ops-team-list">
            {integrantesActivos.slice(0, 4).map((item) => {
              const checked = participantes.includes(String(item.id));
              const nombre = `${item.apellidos || ''}, ${item.nombres || ''}`.trim().replace(/^, |, $/g, '');
              return (
                <label className="ops-team-option" key={item.id}>
                  <input type="checkbox" checked={checked} onChange={() => alternarParticipante(item.id)} />
                  <span className="ops-team-copy">
                    <strong>{nombre || item.nombreUsuario || `Integrante ${item.integranteId}`}</strong>
                    <small>{item.rol === 'RESPONSABLE' ? 'Responsable de cuadrilla' : 'Aprendiz'}</small>
                  </span>
                  {checked && <span className="ops-mini-tag">Participa</span>}
                </label>
              );
            })}
          </div>
        )}
      </div>

      <label className="form-field">
        <span>Responsable operativo de esta visita</span>
        <select value={responsableId} onChange={(event) => setResponsableId(event.target.value)} disabled={participantes.length === 0} required>
          <option value="">Seleccionar responsable</option>
          {integrantesActivos.filter((item) => participantes.includes(String(item.id))).map((item) => (
            <option key={item.id} value={item.id}>
              {`${item.apellidos || ''}, ${item.nombres || ''}`.trim().replace(/^, |, $/g, '') || item.nombreUsuario || `Integrante ${item.integranteId}`} · {item.rol === 'RESPONSABLE' ? 'Responsable' : 'Aprendiz'}
            </option>
          ))}
        </select>
      </label>

      {delegado && (
        <label className="form-field">
          <span>Motivo de delegación</span>
          <textarea value={motivoDelegacion} onChange={(event) => setMotivoDelegacion(event.target.value)} rows="2" minLength="5" maxLength="2000" required />
        </label>
      )}

      <label className="form-field">
        <span>Observaciones (opcional)</span>
        <textarea value={observaciones} onChange={(event) => setObservaciones(event.target.value)} rows="2" maxLength="2000" />
      </label>

      <div className="ops-form-actions">
        <button type="button" className="button button-secondary" onClick={onCancel}>Cancelar</button>
        <button type="submit" className="button button-primary" disabled={saving || integrantesActivos.length === 0}>
          {saving ? 'Guardando…' : 'Registrar visita'}
        </button>
      </div>
    </form>
  );
}

export default VisitaForm;
