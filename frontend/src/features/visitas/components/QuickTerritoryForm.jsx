import { useMemo, useState } from 'react';
import { campoService } from '../services/campoService.js';

function QuickTerritoryForm({ barrioNombre, alcanceCompleto, sectores, cuadras, frentes, onClose, onFrontCreated, onHouseCreated }) {
  const [modo, setModo] = useState('CASA');
  const [cuadraId, setCuadraId] = useState('');
  const [numeroFrente, setNumeroFrente] = useState('');
  const [referenciaFrente, setReferenciaFrente] = useState('');
  const [frenteId, setFrenteId] = useState('');
  const [numeroCasa, setNumeroCasa] = useState('');
  const [altura, setAltura] = useState('');
  const [detalle, setDetalle] = useState('');
  const [savingFront, setSavingFront] = useState(false);
  const [savingHouse, setSavingHouse] = useState(false);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');

  const sectoresManzana = useMemo(
    () => (sectores || []).filter((item) => item.tipo === 'MANZANA').map((item) => Number(item.id)),
    [sectores],
  );
  const sectoresFrente = useMemo(
    () => (sectores || []).filter((item) => item.tipo === 'FRENTE').map((item) => Number(item.id)),
    [sectores],
  );
  const permiteCrearFrente = alcanceCompleto || sectoresManzana.length > 0;

  const cuadrasPermitidas = (cuadras || []).filter((item) => (
    item.activo !== false && (alcanceCompleto || sectoresManzana.includes(Number(item.manzanaId)))
  ));
  const frentesPermitidos = (frentes || []).filter((item) => (
    item.activo !== false && (
      alcanceCompleto
      || sectoresFrente.includes(Number(item.id))
      || sectoresManzana.includes(Number(item.manzanaId))
    )
  ));

  const crearFrente = async (event) => {
    event.preventDefault();
    setError('');
    setMensaje('');
    if (!cuadraId || !numeroFrente || Number(numeroFrente) < 1) {
      setError('Seleccioná la cuadra e indicá un número de frente válido.');
      return;
    }
    setSavingFront(true);
    try {
      const creado = await campoService.crearFrente({
        cuadraId: Number(cuadraId),
        numero: Number(numeroFrente),
        referencia: referenciaFrente.trim() || null,
      });
      await onFrontCreated(creado);
      setFrenteId(String(creado.id));
      setModo('CASA');
      setNumeroFrente('');
      setReferenciaFrente('');
      setMensaje(`Frente ${creado.numero} creado. Ahora podés agregarle una casa.`);
    } catch (cause) {
      setError(cause.message || 'No se pudo crear el frente.');
    } finally {
      setSavingFront(false);
    }
  };

  const crearCasa = async (event) => {
    event.preventDefault();
    setError('');
    setMensaje('');
    if (!frenteId || !numeroCasa || Number(numeroCasa) < 1) {
      setError('Seleccioná un frente e indicá un número de casa válido.');
      return;
    }
    setSavingHouse(true);
    try {
      const creada = await campoService.crearCasa({
        frenteId: Number(frenteId),
        numeroEnFrente: Number(numeroCasa),
        alturaDomiciliaria: altura.trim() || null,
        detalleDomicilio: detalle.trim() || null,
      });
      await onHouseCreated(creada);
      setNumeroCasa('');
      setAltura('');
      setDetalle('');
      setMensaje(`Casa ${creada.numeroEnFrente} agregada al territorio.`);
    } catch (cause) {
      setError(cause.message || 'No se pudo crear la casa.');
    } finally {
      setSavingHouse(false);
    }
  };

  return (
    <section className="ops-form-card ops-territory-quick-form">
      <div className="ops-form-heading">
        <div>
          <p className="eyebrow">ALTA DURANTE EL RECORRIDO</p>
          <h2>Agregar al territorio</h2>
          <p className="muted-text">Barrio: {barrioNombre || '—'}. Los nuevos registros quedan disponibles para esta jornada.</p>
        </div>
        <button type="button" className="button button-secondary button-small" onClick={onClose}>Cerrar</button>
      </div>

      <div className="ops-tabs" role="tablist" aria-label="Tipo de alta territorial">
        <button type="button" className={modo === 'CASA' ? 'ops-tab ops-tab-active' : 'ops-tab'} onClick={() => setModo('CASA')}>Agregar casa</button>
        {permiteCrearFrente && (
          <button type="button" className={modo === 'FRENTE' ? 'ops-tab ops-tab-active' : 'ops-tab'} onClick={() => setModo('FRENTE')}>Crear frente</button>
        )}
      </div>

      {error && <div className="form-alert" role="alert">{error}</div>}
      {mensaje && <div className="ops-success" role="status">{mensaje}</div>}

      {modo === 'FRENTE' && permiteCrearFrente && (
        <form onSubmit={crearFrente}>
          <p className="muted-text">Seleccioná la cuadra donde se encontró el nuevo frente.</p>
          <div className="ops-form-grid">
            <label className="form-field">
              <span>Cuadra</span>
              <select value={cuadraId} onChange={(event) => setCuadraId(event.target.value)} required>
                <option value="">Seleccionar cuadra</option>
                {cuadrasPermitidas.map((item) => (
                  <option key={item.id} value={item.id}>
                    Manzana {item.manzanaNumero ?? '—'} · Lado {item.lado || '—'}{item.nombreOriginalCalle ? ` · ${item.nombreOriginalCalle}` : ''}
                  </option>
                ))}
              </select>
            </label>
            <label className="form-field">
              <span>Número de frente</span>
              <input type="number" min="1" step="1" value={numeroFrente} onChange={(event) => setNumeroFrente(event.target.value)} required />
            </label>
          </div>
          <label className="form-field">
            <span>Referencia (opcional)</span>
            <input value={referenciaFrente} onChange={(event) => setReferenciaFrente(event.target.value)} maxLength="1000" placeholder="Entre calles, esquina, referencia…" />
          </label>
          {cuadrasPermitidas.length === 0 && <p className="ops-help">No hay cuadras disponibles dentro del alcance de esta jornada para crear un frente.</p>}
          <div className="ops-form-actions">
            <button type="button" className="button button-secondary" onClick={onClose}>Cancelar</button>
            <button type="submit" className="button button-primary" disabled={savingFront || cuadrasPermitidas.length === 0}>{savingFront ? 'Guardando…' : 'Crear frente'}</button>
          </div>
        </form>
      )}

      {modo === 'CASA' && (
        <form onSubmit={crearCasa}>
          <label className="form-field">
            <span>Frente</span>
            <select value={frenteId} onChange={(event) => setFrenteId(event.target.value)} required>
              <option value="">Seleccionar frente</option>
              {frentesPermitidos.map((item) => (
                <option key={item.id} value={item.id}>
                  Frente {item.numero} · Manzana {item.manzanaNumero ?? '—'} · Lado {item.cuadraLado || '—'}
                </option>
              ))}
            </select>
            <small className="ops-help">Solo se muestran frentes incluidos en el territorio asignado a la jornada.</small>
          </label>
          <div className="ops-form-grid">
            <label className="form-field">
              <span>Número de casa en el frente</span>
              <input type="number" min="1" step="1" value={numeroCasa} onChange={(event) => setNumeroCasa(event.target.value)} required />
            </label>
            <label className="form-field">
              <span>Altura domiciliaria (opcional)</span>
              <input value={altura} onChange={(event) => setAltura(event.target.value)} maxLength="100" />
            </label>
          </div>
          <label className="form-field">
            <span>Detalle del domicilio (opcional)</span>
            <input value={detalle} onChange={(event) => setDetalle(event.target.value)} maxLength="500" placeholder="Casa interna, pasillo, departamento…" />
          </label>
          {frentesPermitidos.length === 0 && <p className="ops-help">No hay frentes disponibles en el alcance asignado. Si la jornada incluye manzanas completas, primero podés crear el frente.</p>}
          <div className="ops-form-actions">
            <button type="button" className="button button-secondary" onClick={onClose}>Cerrar</button>
            <button type="submit" className="button button-primary" disabled={savingHouse || frentesPermitidos.length === 0}>{savingHouse ? 'Guardando…' : 'Agregar casa'}</button>
          </div>
        </form>
      )}
    </section>
  );
}

export default QuickTerritoryForm;
