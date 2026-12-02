import { useState } from 'react';

function CasaForm({ barrio, cuadricula, manzana, cuadra, frente, onSubmit, onCancel, saving, error }) {
  const [numeroEnFrente, setNumeroEnFrente] = useState('');
  const [alturaDomiciliaria, setAlturaDomiciliaria] = useState('');
  const [detalleDomicilio, setDetalleDomicilio] = useState('');

  const parsedNumero = Number(numeroEnFrente);
  const numeroValido = numeroEnFrente.trim() !== ''
    && Number.isInteger(parsedNumero)
    && parsedNumero > 0;

  const submit = async (event) => {
    event.preventDefault();
    if (!numeroValido) return;
    await onSubmit({
      numeroEnFrente: parsedNumero,
      alturaDomiciliaria: alturaDomiciliaria.trim(),
      detalleDomicilio: detalleDomicilio.trim(),
    });
  };

  return (
    <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget && !saving) onCancel();
    }}>
      <section className="territory-dialog" role="dialog" aria-modal="true" aria-labelledby="casa-dialog-title">
        <div className="dialog-heading">
          <div>
            <p className="eyebrow">ESTRUCTURA TERRITORIAL / NIVEL 06</p>
            <h2 id="casa-dialog-title">Nueva casa</h2>
          </div>
          <button type="button" className="icon-button" onClick={onCancel} disabled={saving} aria-label="Cerrar">
            <span className="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        <div className="territory-parent-context">
          <span className="material-symbols-outlined" aria-hidden="true">home</span>
          <div>
            <span>Ubicación de la casa</span>
            <strong>{barrio.nombre} / C{cuadricula.numero} / M{manzana.numero} / Lado {cuadra.lado} / Frente {frente.numero}</strong>
            <small>{cuadra.nombreOriginalCalle || 'Calle sin nombre registrada'} · {frente.referencia || 'Sin referencia de frente'}</small>
          </div>
        </div>

        <div className="territory-form-hint">
          <span className="material-symbols-outlined" aria-hidden="true">info</span>
          <span>El número interno identifica la vivienda dentro del frente. La altura domiciliaria es independiente y admite valores como 123, 123 bis o s/n. Una casa puede contener varios hogares.</span>
        </div>

        <form onSubmit={submit}>
          <label className="form-field">
            <span>Número interno dentro del frente <b aria-hidden="true">*</b></span>
            <input
              type="number"
              min="1"
              step="1"
              value={numeroEnFrente}
              onChange={(event) => setNumeroEnFrente(event.target.value)}
              placeholder="Ej. 1"
              autoFocus
              required
            />
          </label>

          <label className="form-field">
            <span>Altura domiciliaria</span>
            <input
              value={alturaDomiciliaria}
              onChange={(event) => setAlturaDomiciliaria(event.target.value)}
              placeholder="Ej. 123, 123 bis o s/n"
            />
            <small>Se conserva como texto para admitir alturas no numéricas.</small>
          </label>

          <label className="form-field">
            <span>Detalle del domicilio</span>
            <textarea
              value={detalleDomicilio}
              onChange={(event) => setDetalleDomicilio(event.target.value)}
              placeholder="Ej. Piso 2, departamento B, casa del fondo, pasillo…"
              rows={3}
            />
          </label>

          {error && <div className="form-alert" role="alert">{error}</div>}

          <div className="dialog-actions">
            <button type="button" className="button button-secondary" onClick={onCancel} disabled={saving}>Cancelar</button>
            <button type="submit" className="button button-primary" disabled={saving || !numeroValido}>
              {saving ? 'Guardando…' : 'Guardar casa'}
              <span className="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}

export default CasaForm;
