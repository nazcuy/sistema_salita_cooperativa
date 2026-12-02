import { useState } from 'react';

function FrenteForm({ barrio, cuadricula, manzana, cuadra, onSubmit, onCancel, saving, error }) {
  const [numero, setNumero] = useState('');
  const [referencia, setReferencia] = useState('');
  const parsedNumero = Number(numero);
  const numeroValido = numero.trim() !== '' && Number.isInteger(parsedNumero) && parsedNumero > 0;

  const submit = async (event) => {
    event.preventDefault();
    if (!numeroValido) return;
    await onSubmit({ numero: parsedNumero, referencia: referencia.trim() });
  };

  return (
    <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget && !saving) onCancel();
    }}>
      <section className="territory-dialog" role="dialog" aria-modal="true" aria-labelledby="frente-dialog-title">
        <div className="dialog-heading">
          <div>
            <p className="eyebrow">ESTRUCTURA TERRITORIAL / NIVEL 05</p>
            <h2 id="frente-dialog-title">Nuevo frente</h2>
          </div>
          <button type="button" className="icon-button" onClick={onCancel} disabled={saving} aria-label="Cerrar">
            <span className="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        <div className="territory-parent-context">
          <span className="material-symbols-outlined" aria-hidden="true">door_front</span>
          <div>
            <span>Ubicación del frente</span>
            <strong>{barrio.nombre} / C{cuadricula.numero} / M{manzana.numero} / Lado {cuadra.lado}</strong>
            <small>{cuadra.nombreOriginalCalle || 'Calle sin nombre registrado'}</small>
          </div>
        </div>

        <div className="territory-form-hint">
          <span className="material-symbols-outlined" aria-hidden="true">info</span>
          <span>El número identifica el frente dentro de esta cuadra. Un frente puede agrupar una o varias casas.</span>
        </div>

        <form onSubmit={submit}>
          <label className="form-field">
            <span>Número de frente <b aria-hidden="true">*</b></span>
            <input
              type="number"
              min="1"
              step="1"
              value={numero}
              onChange={(event) => setNumero(event.target.value)}
              placeholder="Ej. 1"
              autoFocus
              required
            />
          </label>

          <label className="form-field">
            <span>Referencia</span>
            <textarea
              value={referencia}
              onChange={(event) => setReferencia(event.target.value)}
              placeholder="Ej. Entrada lateral, portón azul, pasillo…"
              rows={3}
              maxLength={255}
            />
          </label>

          {error && <div className="form-alert" role="alert">{error}</div>}

          <div className="dialog-actions">
            <button type="button" className="button button-secondary" onClick={onCancel} disabled={saving}>Cancelar</button>
            <button type="submit" className="button button-primary" disabled={saving || !numeroValido}>
              {saving ? 'Guardando…' : 'Guardar frente'}
              <span className="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}

export default FrenteForm;
