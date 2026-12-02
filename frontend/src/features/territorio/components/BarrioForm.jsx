import { useState } from 'react';

const initialValues = {
  codigo: '',
  nombre: '',
  descripcion: '',
};

function BarrioForm({ onSubmit, onCancel, saving, error }) {
  const [values, setValues] = useState(initialValues);

  const change = (event) => {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
  };

  const submit = async (event) => {
    event.preventDefault();
    await onSubmit(values);
  };

  return (
    <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget && !saving) onCancel();
    }}>
      <section className="territory-dialog" role="dialog" aria-modal="true" aria-labelledby="barrio-dialog-title">
        <div className="dialog-heading">
          <div>
            <p className="eyebrow">ESTRUCTURA TERRITORIAL / NIVEL 01</p>
            <h2 id="barrio-dialog-title">Nuevo barrio</h2>
          </div>
          <button type="button" className="icon-button" onClick={onCancel} disabled={saving} aria-label="Cerrar">
            <span className="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        <p className="muted-text">Registrá la unidad territorial principal. El código debe ser único.</p>

        <form onSubmit={submit}>
          <label className="form-field">
            <span>Código <b aria-hidden="true">*</b></span>
            <input
              name="codigo"
              value={values.codigo}
              onChange={change}
              placeholder="Ej. B-001"
              maxLength={30}
              autoFocus
              required
            />
          </label>

          <label className="form-field">
            <span>Nombre <b aria-hidden="true">*</b></span>
            <input
              name="nombre"
              value={values.nombre}
              onChange={change}
              placeholder="Nombre del barrio"
              maxLength={150}
              required
            />
          </label>

          <label className="form-field">
            <span>Descripción</span>
            <textarea
              name="descripcion"
              value={values.descripcion}
              onChange={change}
              placeholder="Información complementaria (opcional)"
              rows={3}
            />
          </label>

          {error && <div className="form-alert" role="alert">{error}</div>}

          <div className="dialog-actions">
            <button type="button" className="button button-secondary" onClick={onCancel} disabled={saving}>
              Cancelar
            </button>
            <button type="submit" className="button button-primary" disabled={saving || !values.codigo.trim() || !values.nombre.trim()}>
              {saving ? 'Guardando…' : 'Guardar barrio'}
              <span className="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}

export default BarrioForm;
