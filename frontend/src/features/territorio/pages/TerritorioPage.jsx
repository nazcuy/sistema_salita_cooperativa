import { useCallback, useEffect, useRef, useState } from 'react';
import PageHeader from '../../../shared/components/PageHeader.jsx';
import MapaBase from '../../../shared/map/MapaBase.jsx';
import BarrioForm from '../components/BarrioForm.jsx';
import BarrioList from '../components/BarrioList.jsx';
import BarrioDetail from '../components/BarrioDetail.jsx';
import CuadriculaForm from '../components/CuadriculaForm.jsx';
import CuadriculaPanel from '../components/CuadriculaPanel.jsx';
import ManzanaForm from '../components/ManzanaForm.jsx';
import ManzanaPanel from '../components/ManzanaPanel.jsx';
import CuadraForm from '../components/CuadraForm.jsx';
import CuadraPanel from '../components/CuadraPanel.jsx';
import FrenteForm from '../components/FrenteForm.jsx';
import FrentePanel from '../components/FrentePanel.jsx';
import CasaForm from '../components/CasaForm.jsx';
import CasaPanel from '../components/CasaPanel.jsx';
import { barrioService } from '../services/barrioService.js';
import { cuadriculaService } from '../services/cuadriculaService.js';
import { manzanaService } from '../services/manzanaService.js';
import { cuadraService } from '../services/cuadraService.js';
import { frenteService } from '../services/frenteService.js';
import { casaService } from '../services/casaService.js';

function messageForError(error, fallback) {
  if (error?.status === 401) return 'Tu sesión no está vigente. Volvé a iniciar sesión.';
  if (error?.status === 403) return 'Tu usuario no tiene permisos para realizar esta operación.';
  if (error?.status === 404) return error.message || 'El registro seleccionado ya no está disponible.';
  if (error?.status === 409) return error.message || 'No se puede completar la operación porque existe un registro relacionado o duplicado.';
  if (error?.status === 400) return error.message || 'Revisá los datos ingresados.';
  return error?.message || fallback;
}

function byNumero(a, b) {
  return Number(a.numero) - Number(b.numero);
}

function byLado(a, b) {
  return String(a.lado).localeCompare(String(b.lado), 'es-AR', { numeric: true });
}

function TerritorioPage() {
  const [barrios, setBarrios] = useState([]);
  const [cuadriculas, setCuadriculas] = useState([]);
  const [manzanas, setManzanas] = useState([]);
  const [cuadras, setCuadras] = useState([]);
  const [frentes, setFrentes] = useState([]);
  const [casas, setCasas] = useState([]);

  const [selectedBarrio, setSelectedBarrio] = useState(null);
  const [selectedCuadricula, setSelectedCuadricula] = useState(null);
  const [selectedManzanaId, setSelectedManzanaId] = useState(null);
  const [selectedCuadraId, setSelectedCuadraId] = useState(null);
  const [selectedFrenteId, setSelectedFrenteId] = useState(null);
  const [selectedCasaId, setSelectedCasaId] = useState(null);

  const [loadingBarrios, setLoadingBarrios] = useState(true);
  const [loadingCuadriculas, setLoadingCuadriculas] = useState(false);
  const [loadingManzanas, setLoadingManzanas] = useState(false);
  const [loadingCuadras, setLoadingCuadras] = useState(false);
  const [loadingFrentes, setLoadingFrentes] = useState(false);
  const [loadingCasas, setLoadingCasas] = useState(false);
  const [saving, setSaving] = useState(false);

  const [deactivatingBarrio, setDeactivatingBarrio] = useState(false);
  const [deactivatingCuadriculaId, setDeactivatingCuadriculaId] = useState(null);
  const [deactivatingManzanaId, setDeactivatingManzanaId] = useState(null);
  const [deactivatingCuadraId, setDeactivatingCuadraId] = useState(null);
  const [deactivatingFrenteId, setDeactivatingFrenteId] = useState(null);
  const [deactivatingCasaId, setDeactivatingCasaId] = useState(null);

  const [error, setError] = useState('');
  const [formError, setFormError] = useState('');
  const [notice, setNotice] = useState('');
  const [search, setSearch] = useState('');
  const [formMode, setFormMode] = useState(null);

  const [cuadriculaReload, setCuadriculaReload] = useState(0);
  const [manzanaReload, setManzanaReload] = useState(0);
  const [cuadraReload, setCuadraReload] = useState(0);
  const [frenteReload, setFrenteReload] = useState(0);
  const [casaReload, setCasaReload] = useState(0);
  const barrioDetailRequestId = useRef(0);

  const selectedBarrioId = selectedBarrio?.id ?? null;
  const selectedCuadriculaId = selectedCuadricula?.id ?? null;
  const selectedManzana = manzanas.find((item) => item.id === selectedManzanaId) || null;
  const selectedCuadra = cuadras.find((item) => item.id === selectedCuadraId) || null;
  const selectedFrente = frentes.find((item) => item.id === selectedFrenteId) || null;
  const selectedCasa = casas.find((item) => item.id === selectedCasaId) || null;

  const loadBarrios = useCallback(async () => {
    setLoadingBarrios(true);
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
      setLoadingBarrios(false);
    }
  }, []);

  useEffect(() => {
    loadBarrios();
  }, [loadBarrios]);

  useEffect(() => {
    if (!selectedBarrioId) {
      setCuadriculas([]);
      setLoadingCuadriculas(false);
      return undefined;
    }

    let active = true;
    setLoadingCuadriculas(true);
    setError('');

    cuadriculaService.listar(selectedBarrioId)
      .then((response) => {
        if (active) setCuadriculas(Array.isArray(response) ? response : []);
      })
      .catch((requestError) => {
        if (active) setError(messageForError(requestError, 'No fue posible cargar las cuadrículas del barrio.'));
      })
      .finally(() => {
        if (active) setLoadingCuadriculas(false);
      });

    return () => { active = false; };
  }, [selectedBarrioId, cuadriculaReload]);

  useEffect(() => {
    if (!selectedBarrioId || !selectedCuadriculaId) {
      setManzanas([]);
      setLoadingManzanas(false);
      return undefined;
    }

    let active = true;
    setLoadingManzanas(true);
    setError('');

    manzanaService.listar({ barrioId: selectedBarrioId, cuadriculaId: selectedCuadriculaId })
      .then((response) => {
        if (active) setManzanas(Array.isArray(response) ? response : []);
      })
      .catch((requestError) => {
        if (active) setError(messageForError(requestError, 'No fue posible cargar las manzanas de la cuadrícula.'));
      })
      .finally(() => {
        if (active) setLoadingManzanas(false);
      });

    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId, manzanaReload]);

  useEffect(() => {
    if (!selectedBarrioId || !selectedCuadriculaId || !selectedManzanaId) {
      setCuadras([]);
      setLoadingCuadras(false);
      return undefined;
    }

    let active = true;
    setLoadingCuadras(true);
    setError('');

    cuadraService.listar({
      barrioId: selectedBarrioId,
      cuadriculaId: selectedCuadriculaId,
      manzanaId: selectedManzanaId,
    })
      .then((response) => {
        if (active) setCuadras(Array.isArray(response) ? response : []);
      })
      .catch((requestError) => {
        if (active) setError(messageForError(requestError, 'No fue posible cargar las cuadras de la manzana.'));
      })
      .finally(() => {
        if (active) setLoadingCuadras(false);
      });

    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId, selectedManzanaId, cuadraReload]);

  useEffect(() => {
    if (!selectedBarrioId || !selectedCuadriculaId || !selectedManzanaId || !selectedCuadraId) {
      setFrentes([]);
      setLoadingFrentes(false);
      return undefined;
    }

    let active = true;
    setLoadingFrentes(true);
    setError('');

    frenteService.listar({
      barrioId: selectedBarrioId,
      cuadriculaId: selectedCuadriculaId,
      manzanaId: selectedManzanaId,
      cuadraId: selectedCuadraId,
    })
      .then((response) => {
        if (active) setFrentes(Array.isArray(response) ? response : []);
      })
      .catch((requestError) => {
        if (active) setError(messageForError(requestError, 'No fue posible cargar los frentes de la cuadra.'));
      })
      .finally(() => {
        if (active) setLoadingFrentes(false);
      });

    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId, selectedManzanaId, selectedCuadraId, frenteReload]);

  useEffect(() => {
    if (!selectedBarrioId || !selectedCuadriculaId || !selectedManzanaId || !selectedCuadraId || !selectedFrenteId) {
      setCasas([]);
      setLoadingCasas(false);
      return undefined;
    }

    let active = true;
    setLoadingCasas(true);
    setError('');

    casaService.listar({
      barrioId: selectedBarrioId,
      cuadriculaId: selectedCuadriculaId,
      manzanaId: selectedManzanaId,
      cuadraId: selectedCuadraId,
      frenteId: selectedFrenteId,
    })
      .then((response) => {
        if (active) setCasas(Array.isArray(response) ? response : []);
      })
      .catch((requestError) => {
        if (active) setError(messageForError(requestError, 'No fue posible cargar las casas del frente.'));
      })
      .finally(() => {
        if (active) setLoadingCasas(false);
      });

    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId, selectedManzanaId, selectedCuadraId, selectedFrenteId, casaReload]);

  const clearFeedback = () => {
    setError('');
    setFormError('');
    setNotice('');
  };

  const clearFromFrente = () => {
    setSelectedCasaId(null);
    setCasas([]);
  };

  const clearFromCuadra = () => {
    setSelectedFrenteId(null);
    clearFromFrente();
    setFrentes([]);
  };

  const clearFromManzana = () => {
    setSelectedCuadraId(null);
    clearFromCuadra();
    setCuadras([]);
  };

  const clearFromCuadricula = () => {
    setSelectedManzanaId(null);
    clearFromManzana();
    setManzanas([]);
  };

  const clearFromBarrio = () => {
    setSelectedCuadricula(null);
    clearFromCuadricula();
    setCuadriculas([]);
  };

  const selectBarrio = async (barrio) => {
    const requestId = barrioDetailRequestId.current + 1;
    barrioDetailRequestId.current = requestId;
    if (selectedBarrioId !== barrio.id) {
      setSelectedBarrio(barrio);
      clearFromBarrio();
    }
    setError('');
    setNotice('');

    try {
      const detail = await barrioService.obtener(barrio.id);
      if (barrioDetailRequestId.current === requestId) setSelectedBarrio(detail);
    } catch (requestError) {
      if (barrioDetailRequestId.current === requestId) {
        setError(messageForError(requestError, 'No fue posible consultar el detalle del barrio.'));
      }
    }
  };

  const handleCreateBarrio = async (values) => {
    setSaving(true);
    setFormError('');
    try {
      const created = await barrioService.crear(values);
      setBarrios((current) => [...current, created].sort((a, b) => a.nombre.localeCompare(b.nombre, 'es-AR')));
      setSelectedBarrio(created);
      clearFromBarrio();
      setFormMode(null);
      setNotice(`El barrio ${created.nombre} se creó correctamente.`);
    } catch (requestError) {
      setFormError(messageForError(requestError, 'No fue posible crear el barrio.'));
    } finally {
      setSaving(false);
    }
  };

  const handleCreateCuadricula = async ({ numero }) => {
    if (!selectedBarrioId) return;
    setSaving(true);
    setFormError('');
    try {
      const created = await cuadriculaService.crear({ barrioId: selectedBarrioId, numero });
      setCuadriculas((current) => [...current, created].sort(byNumero));
      setSelectedCuadricula(created);
      clearFromCuadricula();
      setFormMode(null);
      setNotice(`La cuadrícula ${created.numero} se creó en ${selectedBarrio.nombre}.`);
    } catch (requestError) {
      setFormError(messageForError(requestError, 'No fue posible crear la cuadrícula.'));
    } finally {
      setSaving(false);
    }
  };

  const handleCreateManzana = async ({ numero }) => {
    if (!selectedCuadriculaId) return;
    setSaving(true);
    setFormError('');
    try {
      const created = await manzanaService.crear({ cuadriculaId: selectedCuadriculaId, numero });
      setManzanas((current) => [...current, created].sort(byNumero));
      setSelectedManzanaId(created.id);
      clearFromManzana();
      setFormMode(null);
      setNotice(`La manzana ${created.numero} se creó en la cuadrícula ${selectedCuadricula.numero}.`);
    } catch (requestError) {
      setFormError(messageForError(requestError, 'No fue posible crear la manzana.'));
    } finally {
      setSaving(false);
    }
  };

  const handleCreateCuadra = async ({ lado, nombreOriginalCalle }) => {
    if (!selectedManzanaId) return;
    setSaving(true);
    setFormError('');
    try {
      const created = await cuadraService.crear({
        manzanaId: selectedManzanaId,
        lado,
        nombreOriginalCalle,
      });
      setCuadras((current) => [...current, created].sort(byLado));
      setSelectedCuadraId(created.id);
      clearFromCuadra();
      setFormMode(null);
      setNotice(`La cuadra del lado ${created.lado} se creó en la manzana ${selectedManzana.numero}.`);
    } catch (requestError) {
      setFormError(messageForError(requestError, 'No fue posible crear la cuadra.'));
    } finally {
      setSaving(false);
    }
  };

  const handleCreateFrente = async ({ numero, referencia }) => {
    if (!selectedCuadraId) return;
    setSaving(true);
    setFormError('');
    try {
      const created = await frenteService.crear({ cuadraId: selectedCuadraId, numero, referencia });
      setFrentes((current) => [...current, created].sort(byNumero));
      setSelectedFrenteId(created.id);
      clearFromFrente();
      setFormMode(null);
      setNotice(`El frente ${created.numero} se creó en la cuadra ${selectedCuadra.lado}.`);
    } catch (requestError) {
      setFormError(messageForError(requestError, 'No fue posible crear el frente.'));
    } finally {
      setSaving(false);
    }
  };

  const handleCreateCasa = async ({ numeroEnFrente, alturaDomiciliaria, detalleDomicilio }) => {
    if (!selectedFrenteId) return;
    setSaving(true);
    setFormError('');
    try {
      const created = await casaService.crear({
        frenteId: selectedFrenteId,
        numeroEnFrente,
        alturaDomiciliaria,
        detalleDomicilio,
      });
      setCasas((current) => [...current, created].sort((a, b) => Number(a.numeroEnFrente) - Number(b.numeroEnFrente)));
      setSelectedCasaId(created.id);
      setFormMode(null);
      setNotice(`La casa ${created.numeroEnFrente} se creó en el frente ${selectedFrente.numero}.`);
    } catch (requestError) {
      setFormError(messageForError(requestError, 'No fue posible crear la casa.'));
    } finally {
      setSaving(false);
    }
  };

  const handleDeactivateBarrio = async (barrio) => {
    const confirmed = window.confirm(`¿Querés desactivar el barrio “${barrio.nombre}”? El backend no permitirá hacerlo mientras conserve cuadrículas activas.`);
    if (!confirmed) return;

    setDeactivatingBarrio(true);
    clearFeedback();
    try {
      await barrioService.desactivar(barrio.id);
      barrioDetailRequestId.current += 1;
      setBarrios((current) => current.filter((item) => item.id !== barrio.id));
      setSelectedBarrio(null);
      clearFromBarrio();
      setNotice(`El barrio ${barrio.nombre} fue desactivado.`);
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible desactivar el barrio.'));
    } finally {
      setDeactivatingBarrio(false);
    }
  };

  const handleDeactivateCuadricula = async (cuadricula) => {
    const confirmed = window.confirm(`¿Querés desactivar la cuadrícula ${cuadricula.numero}? Primero deben desactivarse sus manzanas activas.`);
    if (!confirmed) return;

    setDeactivatingCuadriculaId(cuadricula.id);
    clearFeedback();
    try {
      await cuadriculaService.desactivar(cuadricula.id);
      setCuadriculas((current) => current.filter((item) => item.id !== cuadricula.id));
      if (selectedCuadriculaId === cuadricula.id) {
        setSelectedCuadricula(null);
        clearFromCuadricula();
      }
      setNotice(`La cuadrícula ${cuadricula.numero} fue desactivada.`);
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible desactivar la cuadrícula.'));
    } finally {
      setDeactivatingCuadriculaId(null);
    }
  };

  const handleDeactivateManzana = async (manzana) => {
    const confirmed = window.confirm(`¿Querés desactivar la manzana ${manzana.numero}? Primero deben desactivarse sus cuadras activas.`);
    if (!confirmed) return;

    setDeactivatingManzanaId(manzana.id);
    clearFeedback();
    try {
      await manzanaService.desactivar(manzana.id);
      setManzanas((current) => current.filter((item) => item.id !== manzana.id));
      if (selectedManzanaId === manzana.id) {
        setSelectedManzanaId(null);
        clearFromManzana();
      }
      setNotice(`La manzana ${manzana.numero} fue desactivada.`);
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible desactivar la manzana.'));
    } finally {
      setDeactivatingManzanaId(null);
    }
  };

  const handleDeactivateCuadra = async (cuadra) => {
    const confirmed = window.confirm(`¿Querés desactivar la cuadra del lado ${cuadra.lado}? Primero deben desactivarse sus frentes activos.`);
    if (!confirmed) return;

    setDeactivatingCuadraId(cuadra.id);
    clearFeedback();
    try {
      await cuadraService.desactivar(cuadra.id);
      setCuadras((current) => current.filter((item) => item.id !== cuadra.id));
      if (selectedCuadraId === cuadra.id) {
        setSelectedCuadraId(null);
        clearFromCuadra();
      }
      setNotice(`La cuadra del lado ${cuadra.lado} fue desactivada.`);
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible desactivar la cuadra.'));
    } finally {
      setDeactivatingCuadraId(null);
    }
  };

  const handleDeactivateFrente = async (frente) => {
    const confirmed = window.confirm(`¿Querés desactivar el frente ${frente.numero}? Primero deben desactivarse sus casas activas.`);
    if (!confirmed) return;

    setDeactivatingFrenteId(frente.id);
    clearFeedback();
    try {
      await frenteService.desactivar(frente.id);
      setFrentes((current) => current.filter((item) => item.id !== frente.id));
      if (selectedFrenteId === frente.id) {
        setSelectedFrenteId(null);
        clearFromFrente();
      }
      setNotice(`El frente ${frente.numero} fue desactivado.`);
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible desactivar el frente.'));
    } finally {
      setDeactivatingFrenteId(null);
    }
  };

  const handleDeactivateCasa = async (casa) => {
    const confirmed = window.confirm(`¿Querés desactivar la casa ${casa.numeroEnFrente}? La operación conserva el registro histórico y el backend impedirá desactivarla si todavía tiene hogares activos.`);
    if (!confirmed) return;

    setDeactivatingCasaId(casa.id);
    clearFeedback();
    try {
      await casaService.desactivar(casa.id);
      setCasas((current) => current.filter((item) => item.id !== casa.id));
      if (selectedCasaId === casa.id) setSelectedCasaId(null);
      setNotice(`La casa ${casa.numeroEnFrente} fue desactivada.`);
    } catch (requestError) {
      setError(messageForError(requestError, 'No fue posible desactivar la casa.'));
    } finally {
      setDeactivatingCasaId(null);
    }
  };

  const openForm = (mode) => {
    setFormError('');
    setFormMode(mode);
  };

  const activeLevel = (level) => {
    if (level === 'barrio') return !selectedBarrio;
    if (level === 'cuadricula') return Boolean(selectedBarrio) && !selectedCuadricula;
    if (level === 'manzana') return Boolean(selectedCuadricula) && !selectedManzana;
    if (level === 'cuadra') return Boolean(selectedManzana) && !selectedCuadra;
    if (level === 'frente') return Boolean(selectedCuadra) && !selectedFrente;
    if (level === 'casa') return Boolean(selectedFrente) && !selectedCasa;
    return false;
  };

  return (
    <div className="page-stack">
      <PageHeader
        eyebrow="GESTIÓN TERRITORIAL / CARTOGRAFÍA"
        title="Territorio"
        description="Administrá la estructura territorial desde cada barrio hasta la unidad domiciliaria."
        actions={(
          <button type="button" className="button button-primary" onClick={() => openForm('barrio')}>
            <span className="material-symbols-outlined" aria-hidden="true">add</span>
            Nuevo barrio
          </button>
        )}
      />

      <div className="territory-levels" aria-label="Niveles de la estructura territorial">
        <div className={`territory-level ${activeLevel('barrio') ? 'territory-level-current' : selectedBarrio ? 'territory-level-done' : 'territory-level-pending'}`}><span>01</span><strong>Barrio</strong></div>
        <span className="territory-level-connector" />
        <div className={`territory-level ${activeLevel('cuadricula') ? 'territory-level-current' : selectedCuadricula ? 'territory-level-done' : 'territory-level-pending'}`}><span>02</span><strong>Cuadrícula</strong></div>
        <span className="territory-level-connector" />
        <div className={`territory-level ${activeLevel('manzana') ? 'territory-level-current' : selectedManzana ? 'territory-level-done' : 'territory-level-pending'}`}><span>03</span><strong>Manzana</strong></div>
        <span className="territory-level-connector" />
        <div className={`territory-level ${activeLevel('cuadra') ? 'territory-level-current' : selectedCuadra ? 'territory-level-done' : 'territory-level-pending'}`}><span>04</span><strong>Cuadra</strong></div>
        <span className="territory-level-connector" />
        <div className={`territory-level ${activeLevel('frente') ? 'territory-level-current' : selectedFrente ? 'territory-level-done' : 'territory-level-pending'}`}><span>05</span><strong>Frente</strong></div>
        <span className="territory-level-connector" />
        <div className={`territory-level ${activeLevel('casa') ? 'territory-level-current' : selectedCasa ? 'territory-level-done' : 'territory-level-pending'}`}><span>06</span><strong>Casa</strong></div>
      </div>

      <section className="territory-metrics territory-metrics-expanded" aria-label="Resumen territorial">
        <div className="territory-metric-card">
          <span className="material-symbols-outlined" aria-hidden="true">location_city</span>
          <div><strong>{loadingBarrios ? '…' : barrios.length}</strong><span>Barrios activos</span></div>
        </div>
        <div className="territory-metric-card">
          <span className="material-symbols-outlined" aria-hidden="true">grid_view</span>
          <div><strong>{loadingCuadriculas ? '…' : selectedBarrio ? cuadriculas.length : '—'}</strong><span>Cuadrículas</span></div>
        </div>
        <div className="territory-metric-card">
          <span className="material-symbols-outlined" aria-hidden="true">view_module</span>
          <div><strong>{loadingManzanas ? '…' : selectedCuadricula ? manzanas.length : '—'}</strong><span>Manzanas</span></div>
        </div>
        <div className="territory-metric-card">
          <span className="material-symbols-outlined" aria-hidden="true">signpost</span>
          <div><strong>{loadingCuadras ? '…' : selectedManzana ? cuadras.length : '—'}</strong><span>Cuadras</span></div>
        </div>
        <div className="territory-metric-card territory-metric-note">
          <span className="material-symbols-outlined" aria-hidden="true">door_front</span>
          <div><strong>{loadingFrentes ? '…' : selectedCuadra ? frentes.length : '—'}</strong><span>Frentes</span></div>
        </div>
        <div className="territory-metric-card">
          <span className="material-symbols-outlined" aria-hidden="true">home</span>
          <div><strong>{loadingCasas ? '…' : selectedFrente ? casas.length : '—'}</strong><span>Casas</span></div>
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

      <div className="territory-hierarchy-grid territory-hierarchy-grid-six">
        <div className="territory-hierarchy-column">
          <BarrioList
            barrios={barrios}
            selectedId={selectedBarrioId}
            onSelect={selectBarrio}
            loading={loadingBarrios}
            search={search}
            onSearchChange={setSearch}
            onRefresh={loadBarrios}
          />
          <BarrioDetail
            barrio={selectedBarrio}
            onDeactivate={handleDeactivateBarrio}
            deactivating={deactivatingBarrio}
          />
        </div>

        <CuadriculaPanel
          barrio={selectedBarrio}
          cuadriculas={cuadriculas}
          selectedId={selectedCuadriculaId}
          onSelect={(cuadricula) => {
            if (selectedCuadriculaId !== cuadricula.id) {
              setSelectedCuadricula(cuadricula);
              clearFromCuadricula();
            }
          }}
          onCreate={() => openForm('cuadricula')}
          onRefresh={() => setCuadriculaReload((value) => value + 1)}
          onDeactivate={handleDeactivateCuadricula}
          loading={loadingCuadriculas}
          deactivatingId={deactivatingCuadriculaId}
        />

        <ManzanaPanel
          barrio={selectedBarrio}
          cuadricula={selectedCuadricula}
          manzanas={manzanas}
          selectedId={selectedManzanaId}
          onSelect={(manzana) => {
            if (selectedManzanaId !== manzana.id) {
              setSelectedManzanaId(manzana.id);
              clearFromManzana();
            }
          }}
          onCreate={() => openForm('manzana')}
          onRefresh={() => setManzanaReload((value) => value + 1)}
          onDeactivate={handleDeactivateManzana}
          loading={loadingManzanas}
          deactivatingId={deactivatingManzanaId}
        />

        <CuadraPanel
          barrio={selectedBarrio}
          cuadricula={selectedCuadricula}
          manzana={selectedManzana}
          cuadras={cuadras}
          selectedId={selectedCuadraId}
          onSelect={(cuadra) => {
            if (selectedCuadraId !== cuadra.id) {
              setSelectedCuadraId(cuadra.id);
              clearFromCuadra();
            }
          }}
          onCreate={() => openForm('cuadra')}
          onRefresh={() => setCuadraReload((value) => value + 1)}
          onDeactivate={handleDeactivateCuadra}
          loading={loadingCuadras}
          deactivatingId={deactivatingCuadraId}
        />

        <FrentePanel
          barrio={selectedBarrio}
          cuadricula={selectedCuadricula}
          manzana={selectedManzana}
          cuadra={selectedCuadra}
          frentes={frentes}
          selectedId={selectedFrenteId}
          onSelect={(frente) => {
            if (selectedFrenteId !== frente.id) {
              setSelectedFrenteId(frente.id);
              clearFromFrente();
            }
          }}
          onCreate={() => openForm('frente')}
          onRefresh={() => setFrenteReload((value) => value + 1)}
          onDeactivate={handleDeactivateFrente}
          loading={loadingFrentes}
          deactivatingId={deactivatingFrenteId}
        />

        <CasaPanel
          barrio={selectedBarrio}
          cuadricula={selectedCuadricula}
          manzana={selectedManzana}
          cuadra={selectedCuadra}
          frente={selectedFrente}
          casas={casas}
          selectedId={selectedCasaId}
          onSelect={(casa) => setSelectedCasaId(casa.id)}
          onCreate={() => openForm('casa')}
          onRefresh={() => setCasaReload((value) => value + 1)}
          onDeactivate={handleDeactivateCasa}
          loading={loadingCasas}
          deactivatingId={deactivatingCasaId}
        />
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
        <p className="map-caption">Se conserva Leaflet + OpenStreetMap. La API territorial todavía no devuelve geometrías para los niveles territoriales; por eso el mapa funciona como referencia y no dibuja límites ni ubicaciones ficticias.</p>
      </section>

      {formMode === 'barrio' && (
        <BarrioForm onSubmit={handleCreateBarrio} onCancel={() => setFormMode(null)} saving={saving} error={formError} />
      )}
      {formMode === 'cuadricula' && selectedBarrio && (
        <CuadriculaForm barrio={selectedBarrio} onSubmit={handleCreateCuadricula} onCancel={() => setFormMode(null)} saving={saving} error={formError} />
      )}
      {formMode === 'manzana' && selectedBarrio && selectedCuadricula && (
        <ManzanaForm barrio={selectedBarrio} cuadricula={selectedCuadricula} onSubmit={handleCreateManzana} onCancel={() => setFormMode(null)} saving={saving} error={formError} />
      )}
      {formMode === 'cuadra' && selectedBarrio && selectedCuadricula && selectedManzana && (
        <CuadraForm barrio={selectedBarrio} cuadricula={selectedCuadricula} manzana={selectedManzana} onSubmit={handleCreateCuadra} onCancel={() => setFormMode(null)} saving={saving} error={formError} />
      )}
      {formMode === 'frente' && selectedBarrio && selectedCuadricula && selectedManzana && selectedCuadra && (
        <FrenteForm barrio={selectedBarrio} cuadricula={selectedCuadricula} manzana={selectedManzana} cuadra={selectedCuadra} onSubmit={handleCreateFrente} onCancel={() => setFormMode(null)} saving={saving} error={formError} />
      )}
      {formMode === 'casa' && selectedBarrio && selectedCuadricula && selectedManzana && selectedCuadra && selectedFrente && (
        <CasaForm barrio={selectedBarrio} cuadricula={selectedCuadricula} manzana={selectedManzana} cuadra={selectedCuadra} frente={selectedFrente} onSubmit={handleCreateCasa} onCancel={() => setFormMode(null)} saving={saving} error={formError} />
      )}
    </div>
  );
}

export default TerritorioPage;
