import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import PageHeader from '../../../shared/components/PageHeader.jsx';
import MapaBase from '../../../shared/map/MapaBase.jsx';
import BarrioForm from '../components/BarrioForm.jsx';
import BarrioList from '../components/BarrioList.jsx';
import BarrioDetail from '../components/BarrioDetail.jsx';
import { barrioService } from '../services/barrioService.js';

function messageForError(error, fallback) {
  if (error?.status === 401) return 'Tu sesión no está vigente. Volvé a iniciar sesión.';
  if (error?.status === 403) return 'Tu usuario no tiene permisos para realizar esta operación.';
  if (error?.status === 409) return error.message || 'Ya existe un registro con esos datos.';
  if (error?.status === 400) return error.message || 'Revisá los datos ingresados.';
  return error?.message || fallback;
}

function TerritorioPage() {
  const [barrios, setBarrios] = useState([]);
  const [selectedBarrio, setSelectedBarrio] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [deactivating, setDeactivating] = useState(false);
  const [error, setError] = useState('');
  const [formError, setFormError] = useState('');
  const [notice, setNotice] = useState('');
  const [search, setSearch] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const detailRequestId = useRef(0);

  const selectedId = selectedBarrio?.id ?? null;
  const totalBarrios = barrios.length;

  const loadBarrios = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const response = await barrioService.listar();
      const rows = Array.isArray(response) ? response : [];
      setBarrios(rows);
      return rows;
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible cargar los barrios.'));
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadBarrios();
  }, [loadBarrios]);

  const latestUpdated = useMemo(() => {
    const dates = barrios.map((barrio) => barrio.updatedAt).filter(Boolean).map((date) => new Date(date).getTime());
    if (dates.length === 0) return '—';
    return new Date(Math.max(...dates)).toLocaleDateString('es-AR');
  }, [barrios]);

  const handleCreate = async (values) => {
    setSaving(true);
    setFormError('');
    try {
      const created = await barrioService.crear(values);
      const rows = await loadBarrios();
      setSelectedBarrio(rows?.find((barrio) => barrio.id === created.id) || created);
      setFormOpen(false);
      setNotice(`El barrio ${created.nombre} se creó correctamente.`);
    } catch (requestError) {
      setFormError(messageForError(requestError, 'No fue posible crear el barrio.'));
    } finally {
      setSaving(false);
    }
  };

  const handleDeactivate = async (barrio) => {
    const confirmed = window.confirm(`¿Querés desactivar el barrio “${barrio.nombre}”? El registro se conservará, pero dejará de aparecer en el listado de barrios activos.`);
    if (!confirmed) return;

    setDeactivating(true);
    setError('');
    setNotice('');
    try {
      await barrioService.desactivar(barrio.id);
      detailRequestId.current += 1;
      setSelectedBarrio(null);
      await loadBarrios();
      setNotice(`El barrio ${barrio.nombre} fue desactivado.`);
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible desactivar el barrio.'));
    } finally {
      setDeactivating(false);
    }
  };

  const selectBarrio = async (barrio) => {
    const requestId = detailRequestId.current + 1;
    detailRequestId.current = requestId;
    setSelectedBarrio(barrio);
    setError('');
    try {
      const detail = await barrioService.obtener(barrio.id);
      if (detailRequestId.current === requestId) setSelectedBarrio(detail);
    } catch (requestError) {
      if (detailRequestId.current === requestId) {
        setError(messageForError(requestError, 'No fue posible consultar el detalle del barrio.'));
      }
    }
  };

  return (
    <div className="page-stack">
      <PageHeader
        eyebrow="GESTIÓN TERRITORIAL / CARTOGRAFÍA"
        title="Territorio"
        description="Administrá la estructura territorial desde cada barrio hasta la unidad domiciliaria."
        actions={(
          <button type="button" className="button button-primary" onClick={() => { setFormError(''); setFormOpen(true); }}>
            <span className="material-symbols-outlined" aria-hidden="true">add</span>
            Nuevo barrio
          </button>
        )}
      />

      <div className="territory-levels" aria-label="Niveles de la estructura territorial">
        <div className="territory-level territory-level-current"><span>01</span><strong>Barrio</strong></div>
        <span className="territory-level-connector" />
        <div className="territory-level territory-level-pending"><span>02</span><strong>Cuadrícula</strong></div>
        <span className="territory-level-connector" />
        <div className="territory-level territory-level-pending"><span>03</span><strong>Manzana</strong></div>
        <span className="territory-level-connector" />
        <div className="territory-level territory-level-pending"><span>04</span><strong>Cuadra</strong></div>
        <span className="territory-level-connector" />
        <div className="territory-level territory-level-pending"><span>05</span><strong>Frente</strong></div>
        <span className="territory-level-connector" />
        <div className="territory-level territory-level-pending"><span>06</span><strong>Casa</strong></div>
      </div>

      <section className="territory-metrics" aria-label="Resumen de barrios">
        <div className="territory-metric-card">
          <span className="material-symbols-outlined" aria-hidden="true">location_city</span>
          <div><strong>{loading ? '…' : totalBarrios}</strong><span>Barrios activos</span></div>
        </div>
        <div className="territory-metric-card">
          <span className="material-symbols-outlined" aria-hidden="true">update</span>
          <div><strong>{loading ? '…' : latestUpdated}</strong><span>Última actualización registrada</span></div>
        </div>
        <div className="territory-metric-card territory-metric-note">
          <span className="material-symbols-outlined" aria-hidden="true">layers</span>
          <div><strong>6 niveles</strong><span>De la organización territorial</span></div>
        </div>
      </section>

      {notice && (
        <div className="territory-alert territory-alert-success" role="status">
          <span className="material-symbols-outlined" aria-hidden="true">check_circle</span>
          <span>{notice}</span>
          <button type="button" onClick={() => setNotice('')} aria-label="Cerrar aviso">×</button>
        </div>
      )}
      {error && (
        <div className="territory-alert territory-alert-error" role="alert">
          <span className="material-symbols-outlined" aria-hidden="true">error</span>
          <span>{error}</span>
          <button type="button" onClick={() => setError('')} aria-label="Cerrar aviso">×</button>
        </div>
      )}

      <div className="territory-workspace">
        <BarrioList
          barrios={barrios}
          selectedId={selectedId}
          onSelect={selectBarrio}
          loading={loading}
          search={search}
          onSearchChange={setSearch}
          onRefresh={loadBarrios}
        />
        <BarrioDetail barrio={selectedBarrio} onDeactivate={handleDeactivate} deactivating={deactivating} />
      </div>

      <section className="territory-map-panel">
        <div className="territory-panel-heading">
          <div>
            <p className="eyebrow">VISOR CARTOGRÁFICO / OPENSTREETMAP</p>
            <h2>Mapa de referencia</h2>
          </div>
          <span className="map-free-badge">MAPA LIBRE</span>
        </div>
        <MapaBase center={[-34.6037, -58.3816]} zoom={12} />
        <p className="map-caption">Se conserva Leaflet + OpenStreetMap. Los barrios todavía no se dibujan sobre el mapa porque el endpoint actual de Barrio no incluye la geometría, aunque la base de datos contempla ese dato. No se muestran límites ni ubicaciones inventadas.</p>
      </section>

      {formOpen && (
        <BarrioForm
          onSubmit={handleCreate}
          onCancel={() => setFormOpen(false)}
          saving={saving}
          error={formError}
        />
      )}
    </div>
  );
}

export default TerritorioPage;
