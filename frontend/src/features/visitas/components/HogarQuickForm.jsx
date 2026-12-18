import { useCallback, useEffect, useState } from 'react';
import { campoService } from '../services/campoService.js';

function HogarQuickForm({ casaId, onClose }) {
  const [hogares, setHogares] = useState([]);
  const [codigo, setCodigo] = useState('');
  const [observaciones, setObservaciones] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');

  const cargar = useCallback(async () => {
    setLoading(true);
    try {
      setHogares(await campoService.listarHogares(casaId));
    } catch (cause) {
      setError(cause.message || 'No se pudieron consultar los hogares de la casa.');
    } finally {
      setLoading(false);
    }
  }, [casaId]);

  useEffect(() => {
    let vigente = true;
    campoService.listarHogares(casaId)
      .then((resultado) => { if (vigente) setHogares(resultado || []); })
      .catch((cause) => { if (vigente) setError(cause.message || 'No se pudieron consultar los hogares de la casa.'); })
      .finally(() => { if (vigente) setLoading(false); });
    return () => { vigente = false; };
  }, [casaId]);

  const crear = async (event) => {
    event.preventDefault();
    setSaving(true);
    setError('');
    setMensaje('');
    try {
      const nuevo = await campoService.crearHogar({
        casaId: Number(casaId),
        codigo: codigo.trim(),
        observaciones: observaciones.trim() || null,
      });
      setCodigo('');
      setObservaciones('');
      setMensaje(`Hogar ${nuevo.codigo} creado.`);
      await cargar();
    } catch (cause) {
      setError(cause.message || 'No se pudo crear el hogar.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <section className="ops-household-box">
      <div className="ops-inline-heading">
        <div>
          <strong>Hogares identificados en esta casa</strong>
          <p className="muted-text">Una casa puede contener más de un hogar.</p>
        </div>
        <button type="button" className="text-button" onClick={onClose}>Ocultar</button>
      </div>
      {error && <div className="form-alert" role="alert">{error}</div>}
      {mensaje && <div className="ops-success" role="status">{mensaje}</div>}
      {loading ? <p className="muted-text">Cargando hogares…</p> : (
        <>
          {hogares.length > 0 ? (
            <ul className="ops-household-list">
              {hogares.filter((item) => item.activo !== false).map((hogar) => (
                <li key={hogar.id}>
                  <strong>{hogar.codigo}</strong>
                  <span>{hogar.observaciones || 'Sin observaciones'}</span>
                </li>
              ))}
            </ul>
          ) : <p className="muted-text">Todavía no hay hogares registrados para esta casa.</p>}
        </>
      )}
      <form className="ops-household-form" onSubmit={crear}>
        <label className="form-field">
          <span>Código del nuevo hogar</span>
          <input value={codigo} onChange={(event) => setCodigo(event.target.value)} maxLength="30" required placeholder="Ej.: H1, H2…" />
        </label>
        <label className="form-field">
          <span>Observaciones (opcional)</span>
          <input value={observaciones} onChange={(event) => setObservaciones(event.target.value)} />
        </label>
        <button type="submit" className="button button-secondary" disabled={saving || loading}>{saving ? 'Guardando…' : 'Agregar hogar'}</button>
      </form>
    </section>
  );
}

export default HogarQuickForm;
