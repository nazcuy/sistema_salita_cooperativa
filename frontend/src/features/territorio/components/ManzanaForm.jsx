import { useState } from 'react';

function ManzanaForm({ barrio, cuadricula, onSubmit, onCancel, saving, error }) {
  const [numero, setNumero] = useState('');
  const numeroValido = Number.isInteger(Number(numero)) && Number(numero) > 0;

  const submit = async (event) => {
    event.preventDefault();
    if (!numeroValido) return;
    await onSubmit({ numero: Number(numero) });
  };

  return (
    <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget && !saving) onCancel();
    }}>
      <section className="territory-dialog" role="dialog" aria-modal="true" aria-labelledby="manzana-dialog-title">
        <div className="dialog-heading">
          <div>
            <p className="eyebrow">ESTRUCTURA TERRITORIAL / NIVEL 03</p>
            <h2 id="manzana-dialog-title">Nueva manzana</h2>
          </div>
          <button type="button" className="icon-button" onClick={onCancel} disabled={saving} aria-label="Cerrar">
            <span className="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        <div className="territory-parent-context">
          <span className="material-symbols-outlined" aria-hidden="true">grid_view</span>
          <div>
            <span>Ubicación de la manzana</span>
            <strong>{barrio.nombre} / Cuadrícula {cuadricula.numero}</strong>
            <small>{barrio.codigo}</small>
          </div>
        </div>

        <div className="territory-form-hint">
          <span className="material-symbols-outlined" aria-hidden="true">info</span>
          <span>El número de manzana debe ser único en todo el barrio, aunque las manzanas estén distribuidas en distintas cuadrículas.</span>
        </div>

        <form onSubmit={submit}>
          <label className="form-field">
            <span>Número de manzana <b aria-hidden="true">*</b></span>
            <input
              type="number"
              min="1"
              step="1"
              value={numero}
              onChange={(event) => setNumero(event.target.value)}
              placeholder="Ej. 12"
              autoFocus
              required
            />
          </label>

          {error && <div className="form-alert" role="alert">{error}</div>}

          <div className="dialog-actions">
            <button type="button" className="button button-secondary" onClick={onCancel} disabled={saving}>Cancelar</button>
            <button type="submit" className="button button-primary" disabled={saving || !numeroValido}>
              {saving ? 'Guardando…' : 'Guardar manzana'}
              <span className="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}

export default ManzanaForm;
