import { useState } from 'react';

function CuadraForm({ barrio, cuadricula, manzana, onSubmit, onCancel, saving, error }) {
  const [lado, setLado] = useState('');
  const [nombreOriginalCalle, setNombreOriginalCalle] = useState('');
  const ladoNormalizado = lado.trim().toUpperCase();
  const ladoValido = ladoNormalizado.length > 0 && ladoNormalizado.length <= 10;

  const submit = async (event) => {
    event.preventDefault();
    if (!ladoValido) return;
    await onSubmit({
      lado: ladoNormalizado,
      nombreOriginalCalle: nombreOriginalCalle.trim(),
    });
  };

  return (
    <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget && !saving) onCancel();
    }}>
      <section className="territory-dialog" role="dialog" aria-modal="true" aria-labelledby="cuadra-dialog-title">
        <div className="dialog-heading">
          <div>
            <p className="eyebrow">ESTRUCTURA TERRITORIAL / NIVEL 04</p>
            <h2 id="cuadra-dialog-title">Nueva cuadra</h2>
          </div>
          <button type="button" className="icon-button" onClick={onCancel} disabled={saving} aria-label="Cerrar">
            <span className="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        <div className="territory-parent-context">
          <span className="material-symbols-outlined" aria-hidden="true">view_module</span>
          <div>
            <span>Ubicación de la cuadra</span>
            <strong>{barrio.nombre} / Cuadrícula {cuadricula.numero} / Manzana {manzana.numero}</strong>
            <small>{barrio.codigo}</small>
          </div>
        </div>

        <div className="territory-form-hint">
          <span className="material-symbols-outlined" aria-hidden="true">info</span>
          <span>La cuadra representa un lado de la manzana. El identificador se normaliza en mayúsculas y no puede repetirse dentro de la misma manzana.</span>
        </div>

        <form onSubmit={submit}>
          <label className="form-field">
            <span>Lado o identificador <b aria-hidden="true">*</b></span>
            <input
              value={lado}
              onChange={(event) => setLado(event.target.value)}
              placeholder="Ej. A"
              maxLength={10}
              autoFocus
              required
            />
            <small>Podés usar A, B, C, D u otro código alfanumérico.</small>
          </label>

          <label className="form-field">
            <span>Nombre original de la calle</span>
            <input
              value={nombreOriginalCalle}
              onChange={(event) => setNombreOriginalCalle(event.target.value)}
              placeholder="Ej. Calle San Martín"
              maxLength={200}
            />
          </label>

          {error && <div className="form-alert" role="alert">{error}</div>}

          <div className="dialog-actions">
            <button type="button" className="button button-secondary" onClick={onCancel} disabled={saving}>Cancelar</button>
            <button type="submit" className="button button-primary" disabled={saving || !ladoValido}>
              {saving ? 'Guardando…' : 'Guardar cuadra'}
              <span className="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}

export default CuadraForm;
