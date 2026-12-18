import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router';
import PageHeader from '../../../shared/components/PageHeader.jsx';
import JornadaForm from '../components/JornadaForm.jsx';
import VisitaForm from '../components/VisitaForm.jsx';
import QuickTerritoryForm from '../components/QuickTerritoryForm.jsx';
import HogarQuickForm from '../components/HogarQuickForm.jsx';
import { jornadaService } from '../services/jornadaService.js';
import { visitaService } from '../services/visitaService.js';
import { campoService } from '../services/campoService.js';
import './VisitasPage.css';

const ESTADOS_JORNADA = {
  PLANIFICADA: 'Planificada',
  EN_CURSO: 'En curso',
  FINALIZADA: 'Finalizada',
  CANCELADA: 'Cancelada',
};

const ESTADOS_VISITA = {
  ABIERTA: 'Abierta',
  FINALIZADA: 'Finalizada',
  CANCELADA: 'Cancelada',
};

const RESULTADOS_VISITA = {
  CONTACTO: 'Contacto',
  SIN_RESPUESTA: 'Sin respuesta',
  RECHAZADA: 'Rechazada',
};

function fechaLegible(value) {
  if (!value) return '—';
  const date = new Date(`${value}T12:00:00`);
  return Number.isNaN(date.getTime()) ? value : new Intl.DateTimeFormat('es-AR', { dateStyle: 'medium' }).format(date);
}

function horaLegible(value) {
  if (!value) return '—';
  const date = new Date(value);
  return Number.isNaN(date.getTime())
    ? value
    : new Intl.DateTimeFormat('es-AR', { dateStyle: 'short', timeStyle: 'short' }).format(date);
}

function jornadaSectoresTexto(jornada) {
  if (jornada.alcanceCompleto) return 'Barrio completo';
  if (!jornada.sectores?.length) return 'Sin sectores definidos';
  return jornada.sectores.map((sector) => sector.descripcion || `${sector.tipo === 'MANZANA' ? 'Manzana' : 'Frente'} ${sector.id}`).join(', ');
}

function casaDentroDelAlcance(casa, jornada) {
  const sectores = jornada.sectores || [];
  if (jornada.alcanceCompleto) return true;
  if (sectores.length === 0) return false;
  return sectores.some((sector) => (
    (sector.tipo === 'MANZANA' && Number(casa.manzanaId) === Number(sector.id))
    || (sector.tipo === 'FRENTE' && Number(casa.frenteId) === Number(sector.id))
  ));
}

function EstadoPill({ estado, tipo = 'jornada' }) {
  const label = tipo === 'visita' ? ESTADOS_VISITA[estado] : ESTADOS_JORNADA[estado];
  const clase = String(estado || '').toLowerCase().replaceAll('_', '-');
  return <span className={`ops-state-pill ops-state-${clase}`}>{label || estado || 'Sin estado'}</span>;
}

function ResumenCard({ label, value, icon, note }) {
  return (
    <article className="ops-summary-card">
      <div className="ops-summary-top">
        <span>{label}</span>
        <span className="material-symbols-outlined" aria-hidden="true">{icon}</span>
      </div>
      <strong>{value}</strong>
      <small>{note}</small>
    </article>
  );
}

function VisitasPage() {
  const [jornadas, setJornadas] = useState([]);
  const [cuadrillas, setCuadrillas] = useState([]);
  const [jornadaSeleccionadaId, setJornadaSeleccionadaId] = useState('');
  const [jornadaDetalle, setJornadaDetalle] = useState(null);
  const [visitas, setVisitas] = useState([]);
  const [casas, setCasas] = useState([]);
  const [cuadras, setCuadras] = useState([]);
  const [frentes, setFrentes] = useState([]);
  const [integrantes, setIntegrantes] = useState([]);

  const [cargandoInicial, setCargandoInicial] = useState(true);
  const [cargandoDetalle, setCargandoDetalle] = useState(false);
  const [guardando, setGuardando] = useState(false);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');

  const [filtroEstadoJornada, setFiltroEstadoJornada] = useState('TODOS');
  const [filtroEstadoVisita, setFiltroEstadoVisita] = useState('TODOS');
  const [filtroTipo, setFiltroTipo] = useState('TODOS');
  const [busquedaJornada, setBusquedaJornada] = useState('');
  const [mostrarFormularioJornada, setMostrarFormularioJornada] = useState(false);
  const [mostrarFormularioVisita, setMostrarFormularioVisita] = useState(false);
  const [mostrarAltaTerritorial, setMostrarAltaTerritorial] = useState(false);
  const [visitaExpandidaId, setVisitaExpandidaId] = useState('');
  const [accionVisita, setAccionVisita] = useState(null);
  const [resultadoVisita, setResultadoVisita] = useState('CONTACTO');
  const [observacionesVisita, setObservacionesVisita] = useState('');
  const [motivoCancelacionVisita, setMotivoCancelacionVisita] = useState('');
  const [mostrarHogaresVisitaId, setMostrarHogaresVisitaId] = useState('');
  const [motivoCancelacionJornada, setMotivoCancelacionJornada] = useState('');
  const [mostrarCancelacionJornada, setMostrarCancelacionJornada] = useState(false);

  const casasEnAlcance = useMemo(() => {
    if (!jornadaDetalle) return [];
    return casas
      .filter((casa) => casa.activo !== false)
      .filter((casa) => casaDentroDelAlcance(casa, jornadaDetalle));
  }, [casas, jornadaDetalle]);

  const jornadasFiltradas = useMemo(() => {
    const termino = busquedaJornada.trim().toLocaleLowerCase('es-AR');
    return [...jornadas]
      .filter((item) => filtroEstadoJornada === 'TODOS' || item.estado === filtroEstadoJornada)
      .filter((item) => filtroTipo === 'TODOS' || item.tipo === filtroTipo)
      .filter((item) => !termino || `${item.barrioNombre || ''} ${item.cuadrillaNombre || ''} ${item.id}`.toLocaleLowerCase('es-AR').includes(termino))
      .sort((a, b) => String(b.fecha || '').localeCompare(String(a.fecha || '')) || Number(b.id) - Number(a.id));
  }, [jornadas, filtroEstadoJornada, filtroTipo, busquedaJornada]);

  const cargarJornadas = useCallback(async (seleccionarId) => {
    const [jornadasResult, cuadrillasResult] = await Promise.allSettled([
      jornadaService.listar(),
      jornadaService.listarCuadrillas(),
    ]);
    if (jornadasResult.status === 'rejected') throw jornadasResult.reason;
    const listado = jornadasResult.value || [];
    setJornadas(listado);
    setCuadrillas(cuadrillasResult.status === 'fulfilled'
      ? (cuadrillasResult.value || []).filter((item) => item.activa !== false)
      : []);

    const mantener = seleccionarId && listado.some((item) => String(item.id) === String(seleccionarId));
    const preferida = mantener
      ? seleccionarId
      : listado.find((item) => item.estado === 'EN_CURSO')?.id
        ?? listado.find((item) => item.estado === 'PLANIFICADA')?.id
        ?? listado.slice().sort((a, b) => String(b.fecha || '').localeCompare(String(a.fecha || '')) || Number(b.id) - Number(a.id))[0]?.id;
    setJornadaSeleccionadaId(preferida ? String(preferida) : '');
    if (cuadrillasResult.status === 'rejected') {
      setError(cuadrillasResult.reason?.message || 'No se pudieron consultar las cuadrillas disponibles.');
    }
  }, []);

  useEffect(() => {
    let vigente = true;
    Promise.allSettled([jornadaService.listar(), jornadaService.listarCuadrillas()])
      .then(([jornadasResult, cuadrillasResult]) => {
        if (!vigente) return;
        if (jornadasResult.status === 'rejected') {
          setError(jornadasResult.reason?.message || 'No se pudieron cargar las jornadas.');
          return;
        }
        const listado = jornadasResult.value || [];
        setJornadas(listado);
        setCuadrillas(cuadrillasResult.status === 'fulfilled'
          ? (cuadrillasResult.value || []).filter((item) => item.activa !== false)
          : []);
        const preferida = listado.find((item) => item.estado === 'EN_CURSO')?.id
          ?? listado.find((item) => item.estado === 'PLANIFICADA')?.id
          ?? listado.slice().sort((a, b) => String(b.fecha || '').localeCompare(String(a.fecha || '')) || Number(b.id) - Number(a.id))[0]?.id;
        setJornadaSeleccionadaId(preferida ? String(preferida) : '');
        if (cuadrillasResult.status === 'rejected') {
          setError(cuadrillasResult.reason?.message || 'No se pudieron consultar las cuadrillas disponibles.');
        }
      })
      .finally(() => { if (vigente) setCargandoInicial(false); });
    return () => { vigente = false; };
  }, []);

  const cargarDetalle = useCallback(async (id) => {
    if (!id) {
      setJornadaDetalle(null);
      setVisitas([]);
      setCasas([]);
      setCuadras([]);
      setFrentes([]);
      setIntegrantes([]);
      return;
    }
    setCargandoDetalle(true);
    setError('');
    try {
      const detalle = await jornadaService.obtener(id);
      setJornadaDetalle(detalle);
      const barrioId = detalle.barrioId;
      const cuadrillaId = detalle.cuadrillaAsignadaId;
      const resultados = await Promise.allSettled([
        visitaService.listarPorJornada(id),
        barrioId ? campoService.listarCasas(barrioId) : Promise.resolve([]),
        barrioId ? campoService.listarCuadras(barrioId) : Promise.resolve([]),
        barrioId ? campoService.listarFrentes(barrioId) : Promise.resolve([]),
        cuadrillaId ? jornadaService.listarIntegrantes(cuadrillaId) : Promise.resolve([]),
      ]);
      const [visitasResult, casasResult, cuadrasResult, frentesResult, integrantesResult] = resultados;
      setVisitas(visitasResult.status === 'fulfilled' ? (visitasResult.value || []) : []);
      setCasas(casasResult.status === 'fulfilled' ? (casasResult.value || []) : []);
      setCuadras(cuadrasResult.status === 'fulfilled' ? (cuadrasResult.value || []) : []);
      setFrentes(frentesResult.status === 'fulfilled' ? (frentesResult.value || []) : []);
      setIntegrantes(integrantesResult.status === 'fulfilled' ? (integrantesResult.value || []) : []);

      const errorOpcional = resultados.find((item) => item.status === 'rejected');
      if (errorOpcional) setError(errorOpcional.reason?.message || 'Parte de la información complementaria no pudo cargarse.');
    } catch (cause) {
      setError(cause.message || 'No se pudo cargar el detalle de la jornada.');
      setJornadaDetalle(null);
      setVisitas([]);
    } finally {
      setCargandoDetalle(false);
    }
  }, []);

  useEffect(() => {
    if (jornadaSeleccionadaId) cargarDetalle(jornadaSeleccionadaId);
    else {
      setJornadaDetalle(null);
      setVisitas([]);
    }
  }, [jornadaSeleccionadaId, cargarDetalle]);

  const actualizarDespuesDeAccion = async (id = jornadaSeleccionadaId) => {
    setMensaje('');
    await cargarJornadas(id);
    if (id) await cargarDetalle(id);
  };

  const crearJornada = async (datos) => {
    setGuardando(true);
    setError('');
    try {
      const creada = await jornadaService.crear(datos);
      setMostrarFormularioJornada(false);
      setMensaje(`Jornada ${creada.id} creada correctamente. Para registrar visitas, primero iniciá la jornada.`);
      await actualizarDespuesDeAccion(creada.id);
    } catch (cause) {
      setError(cause.message || 'No se pudo crear la jornada.');
    } finally {
      setGuardando(false);
    }
  };

  const iniciarJornada = async () => {
    if (!jornadaSeleccionadaId) return;
    setGuardando(true);
    setError('');
    try {
      await jornadaService.iniciar(jornadaSeleccionadaId);
      setMensaje('La jornada se inició. Ya podés registrar visitas.');
      await actualizarDespuesDeAccion();
    } catch (cause) {
      setError(cause.message || 'No se pudo iniciar la jornada.');
    } finally {
      setGuardando(false);
    }
  };

  const finalizarJornada = async () => {
    if (!jornadaSeleccionadaId || !window.confirm('¿Finalizar esta jornada? Esta acción cierra su etapa operativa.')) return;
    setGuardando(true);
    setError('');
    try {
      await jornadaService.finalizar(jornadaSeleccionadaId);
      setMensaje('La jornada quedó finalizada.');
      await actualizarDespuesDeAccion();
    } catch (cause) {
      setError(cause.message || 'No se pudo finalizar la jornada. Verificá que no queden visitas abiertas.');
    } finally {
      setGuardando(false);
    }
  };

  const cancelarJornada = async (event) => {
    event.preventDefault();
    if (!jornadaSeleccionadaId || motivoCancelacionJornada.trim().length < 5) return;
    setGuardando(true);
    setError('');
    try {
      await jornadaService.cancelar(jornadaSeleccionadaId, motivoCancelacionJornada.trim());
      setMostrarCancelacionJornada(false);
      setMotivoCancelacionJornada('');
      setMensaje('La jornada quedó cancelada.');
      await actualizarDespuesDeAccion();
    } catch (cause) {
      setError(cause.message || 'No se pudo cancelar la jornada.');
    } finally {
      setGuardando(false);
    }
  };

  const crearVisita = async (datos) => {
    if (!jornadaSeleccionadaId) return;
    setGuardando(true);
    setError('');
    try {
      const creada = await visitaService.crear(jornadaSeleccionadaId, datos);
      setMostrarFormularioVisita(false);
      setMensaje(`Visita ${creada.id} registrada. Cada intento queda asociado a esta jornada.`);
      await cargarDetalle(jornadaSeleccionadaId);
      setVisitaExpandidaId(String(creada.id));
    } catch (cause) {
      setError(cause.message || 'No se pudo registrar la visita.');
    } finally {
      setGuardando(false);
    }
  };

  const finalizarVisita = async (event, visitaId) => {
    event.preventDefault();
    setGuardando(true);
    setError('');
    try {
      await visitaService.finalizar(visitaId, {
        resultado: resultadoVisita,
        observaciones: observacionesVisita.trim() || null,
      });
      setAccionVisita(null);
      setObservacionesVisita('');
      setMensaje(resultadoVisita === 'RECHAZADA'
        ? 'Visita finalizada como rechazada. La casa queda excluida de futuros relevamientos iniciales.'
        : 'Visita finalizada correctamente.');
      await cargarDetalle(jornadaSeleccionadaId);
      setVisitaExpandidaId(String(visitaId));
    } catch (cause) {
      setError(cause.message || 'No se pudo finalizar la visita.');
    } finally {
      setGuardando(false);
    }
  };

  const cancelarVisita = async (event, visitaId) => {
    event.preventDefault();
    if (motivoCancelacionVisita.trim().length < 5) return;
    setGuardando(true);
    setError('');
    try {
      await visitaService.cancelar(visitaId, motivoCancelacionVisita.trim());
      setAccionVisita(null);
      setMotivoCancelacionVisita('');
      setMensaje('Visita cancelada.');
      await cargarDetalle(jornadaSeleccionadaId);
    } catch (cause) {
      setError(cause.message || 'No se pudo cancelar la visita.');
    } finally {
      setGuardando(false);
    }
  };

  const recargarFrentes = async () => {
    const actualizados = await campoService.listarFrentes(jornadaDetalle.barrioId);
    setFrentes(actualizados || []);
  };

  const recargarCasas = async () => {
    const actualizadas = await campoService.listarCasas(jornadaDetalle.barrioId);
    setCasas(actualizadas || []);
  };

  const mostrarVisitas = visitas.filter((item) => (
    filtroEstadoVisita === 'TODOS' || item.estado === filtroEstadoVisita
  ));

  const totalAbiertas = visitas.filter((item) => item.estado === 'ABIERTA').length;
  const totalContactos = visitas.filter((item) => item.resultado === 'CONTACTO').length;
  const totalSinRespuesta = visitas.filter((item) => item.resultado === 'SIN_RESPUESTA').length;

  return (
    <div className="page-stack ops-page">
      <PageHeader
        eyebrow="TRABAJO DE CAMPO / PLANIFICACIÓN Y EJECUCIÓN"
        title="Jornadas y visitas"
        description="Organizá jornadas de relevamiento inicial y registrá cada intento en las casas del territorio asignado."
        actions={(
          <button type="button" className="button button-primary" onClick={() => { setError(''); setMostrarFormularioJornada((actual) => !actual); }}>
            <span className="material-symbols-outlined" aria-hidden="true">add</span>
            Nueva jornada
          </button>
        )}
      />

      {error && <div className="ops-alert" role="alert"><strong>No se pudo completar la operación.</strong><span>{error}</span></div>}
      {mensaje && <div className="ops-success" role="status"><span className="material-symbols-outlined" aria-hidden="true">check_circle</span>{mensaje}<button type="button" aria-label="Cerrar aviso" onClick={() => setMensaje('')}>×</button></div>}

      {mostrarFormularioJornada && (
        <JornadaForm
          cuadrillas={cuadrillas}
          onCancel={() => setMostrarFormularioJornada(false)}
          onSubmit={crearJornada}
          saving={guardando}
        />
      )}

      <section className="ops-summary-grid" aria-label="Resumen de la jornada seleccionada">
        <ResumenCard label="Jornadas registradas" value={jornadas.length} icon="event_note" note="Historial disponible" />
        <ResumenCard label="Visitas abiertas" value={totalAbiertas} icon="door_front" note="De la jornada seleccionada" />
        <ResumenCard label="Contactos" value={totalContactos} icon="how_to_reg" note="Casas con contacto positivo" />
        <ResumenCard label="Sin respuesta" value={totalSinRespuesta} icon="home_work" note="Admite otro intento posterior" />
      </section>

      <div className="ops-workspace">
        <aside className="ops-list-panel">
          <div className="ops-panel-heading">
            <div>
              <p className="eyebrow">PLANIFICACIÓN</p>
              <h2>Jornadas</h2>
            </div>
            <span className="ops-count">{jornadasFiltradas.length}</span>
          </div>
          <label className="ops-search-field">
            <span className="material-symbols-outlined" aria-hidden="true">search</span>
            <input value={busquedaJornada} onChange={(event) => setBusquedaJornada(event.target.value)} placeholder="Barrio, cuadrilla o ID…" />
          </label>
          <div className="ops-filter-row">
            <select aria-label="Filtrar jornadas por estado" value={filtroEstadoJornada} onChange={(event) => setFiltroEstadoJornada(event.target.value)}>
              <option value="TODOS">Todos los estados</option>
              {Object.entries(ESTADOS_JORNADA).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
            </select>
            <select aria-label="Filtrar jornadas por tipo" value={filtroTipo} onChange={(event) => setFiltroTipo(event.target.value)}>
              <option value="TODOS">Todos los tipos</option>
              <option value="RELEVAMIENTO">Relevamiento inicial</option>
              <option value="REVISITA">Revisita</option>
            </select>
          </div>

          {cargandoInicial ? <div className="ops-empty"><span className="ops-spinner" />Cargando jornadas…</div> : (
            <div className="ops-jornada-list">
              {jornadasFiltradas.map((item) => (
                <button
                  type="button"
                  key={item.id}
                  className={`ops-jornada-item ${String(item.id) === String(jornadaSeleccionadaId) ? 'ops-jornada-item-active' : ''}`}
                  onClick={() => {
                    setJornadaSeleccionadaId(String(item.id));
                    setMostrarFormularioVisita(false);
                    setMostrarAltaTerritorial(false);
                    setAccionVisita(null);
                    setMostrarCancelacionJornada(false);
                    setVisitaExpandidaId('');
                    setMostrarHogaresVisitaId('');
                  }}
                  aria-pressed={String(item.id) === String(jornadaSeleccionadaId)}
                >
                  <span className="ops-jornada-item-top">
                    <strong>Jornada #{item.id}</strong>
                    <EstadoPill estado={item.estado} />
                  </span>
                  <span className="ops-jornada-item-title">{item.barrioNombre || 'Barrio sin nombre'}</span>
                  <span className="ops-jornada-item-meta">{fechaLegible(item.fecha)} · {item.cuadrillaNombre || 'Sin cuadrilla'}</span>
                  <span className="ops-jornada-item-type">{item.tipo === 'REVISITA' ? 'Revisita' : 'Relevamiento inicial'}</span>
                </button>
              ))}
              {jornadasFiltradas.length === 0 && (
                <div className="ops-empty">
                  <span className="material-symbols-outlined" aria-hidden="true">event_busy</span>
                  <strong>No hay jornadas para mostrar</strong>
                  <span>Creá una jornada o cambiá los filtros.</span>
                </div>
              )}
            </div>
          )}
        </aside>

        <section className="ops-detail-panel">
          {cargandoDetalle ? (
            <div className="ops-empty ops-empty-large"><span className="ops-spinner" />Cargando detalle de jornada…</div>
          ) : !jornadaDetalle ? (
            <div className="ops-empty ops-empty-large">
              <span className="material-symbols-outlined" aria-hidden="true">route</span>
              <strong>Seleccioná una jornada</strong>
              <span>El detalle y los intentos registrados aparecerán en este espacio.</span>
            </div>
          ) : (
            <>
              <div className="ops-detail-heading">
                <div>
                  <p className="eyebrow">{jornadaDetalle.tipo === 'REVISITA' ? 'JORNADA DE REVISITA' : 'JORNADA DE RELEVAMIENTO INICIAL'} · #{jornadaDetalle.id}</p>
                  <h2>{jornadaDetalle.barrioNombre || 'Barrio sin nombre'}</h2>
                  <p className="muted-text">{jornadaDetalle.cuadrillaCodigo} · {jornadaDetalle.cuadrillaNombre} · {fechaLegible(jornadaDetalle.fecha)}</p>
                </div>
                <EstadoPill estado={jornadaDetalle.estado} />
              </div>

              <div className="ops-detail-facts">
                <div><span>Territorio</span><strong>{jornadaSectoresTexto(jornadaDetalle)}</strong></div>
                <div><span>Responsable de planificación</span><strong>{jornadaDetalle.creadaPorNombreUsuario || '—'}</strong></div>
                <div><span>Inicio</span><strong>{horaLegible(jornadaDetalle.fechaHoraSalida)}</strong></div>
                <div><span>Finalización</span><strong>{horaLegible(jornadaDetalle.fechaHoraLlegada)}</strong></div>
              </div>
              {jornadaDetalle.observaciones && <p className="ops-observation">{jornadaDetalle.observaciones}</p>}

              <div className="ops-action-bar">
                {jornadaDetalle.estado === 'PLANIFICADA' && (
                  <button type="button" className="button button-primary" onClick={iniciarJornada} disabled={guardando}>
                    <span className="material-symbols-outlined" aria-hidden="true">play_arrow</span>Iniciar jornada
                  </button>
                )}
                {jornadaDetalle.estado === 'EN_CURSO' && jornadaDetalle.tipo === 'RELEVAMIENTO' && (
                  <button type="button" className="button button-primary" onClick={() => { setMostrarFormularioVisita((actual) => !actual); setMostrarAltaTerritorial(false); }} disabled={guardando}>
                    <span className="material-symbols-outlined" aria-hidden="true">add_home</span>Registrar visita
                  </button>
                )}
                {jornadaDetalle.estado === 'EN_CURSO' && (
                  <button type="button" className="button button-secondary" onClick={finalizarJornada} disabled={guardando}>Finalizar jornada</button>
                )}
                {(jornadaDetalle.estado === 'PLANIFICADA' || jornadaDetalle.estado === 'EN_CURSO') && (
                  <button type="button" className="button button-danger-outline" onClick={() => setMostrarCancelacionJornada((actual) => !actual)} disabled={guardando}>Cancelar jornada</button>
                )}
                {jornadaDetalle.tipo === 'REVISITA' && (
                  <span className="ops-inline-note">La carga de revisitas clínicas se habilitará cuando esté definido y publicado el formulario ampliado.</span>
                )}
              </div>

              {mostrarCancelacionJornada && (
                <form className="ops-inline-action" onSubmit={cancelarJornada}>
                  <label className="form-field">
                    <span>Motivo de cancelación (mínimo 5 caracteres)</span>
                    <textarea value={motivoCancelacionJornada} onChange={(event) => setMotivoCancelacionJornada(event.target.value)} minLength="5" maxLength="2000" rows="2" required />
                  </label>
                  <div className="ops-form-actions">
                    <button type="button" className="button button-secondary" onClick={() => setMostrarCancelacionJornada(false)}>Volver</button>
                    <button type="submit" className="button button-danger-outline" disabled={guardando || motivoCancelacionJornada.trim().length < 5}>Confirmar cancelación</button>
                  </div>
                </form>
              )}

              {mostrarFormularioVisita && jornadaDetalle.estado === 'EN_CURSO' && (
                <VisitaForm
                  casas={casasEnAlcance}
                  integrantes={integrantes}
                  onCancel={() => setMostrarFormularioVisita(false)}
                  onSubmit={crearVisita}
                  saving={guardando}
                  onAddTerritory={() => setMostrarAltaTerritorial((actual) => !actual)}
                />
              )}

              {mostrarAltaTerritorial && jornadaDetalle.estado === 'EN_CURSO' && (
                <QuickTerritoryForm
                  barrioNombre={jornadaDetalle.barrioNombre}
                  alcanceCompleto={jornadaDetalle.alcanceCompleto}
                  sectores={jornadaDetalle.sectores || []}
                  cuadras={cuadras}
                  frentes={frentes}
                  onClose={() => setMostrarAltaTerritorial(false)}
                  onFrontCreated={recargarFrentes}
                  onHouseCreated={async () => {
                    await recargarCasas();
                    setMensaje('Casa agregada al territorio de la jornada. Ya podés seleccionarla al registrar la visita.');
                  }}
                />
              )}

              <div className="ops-visits-section">
                <div className="ops-visits-heading">
                  <div>
                    <p className="eyebrow">REGISTRO DE INTENTOS</p>
                    <h3>Visitas de la jornada</h3>
                  </div>
                  <span className="ops-count">{visitas.length}</span>
                </div>
                <div className="ops-visits-filter">
                  <label>
                    <span>Mostrar</span>
                    <select value={filtroEstadoVisita} onChange={(event) => setFiltroEstadoVisita(event.target.value)}>
                      <option value="TODOS">Todas las visitas</option>
                      {Object.entries(ESTADOS_VISITA).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                    </select>
                  </label>
                  <small>Un nuevo intento en una casa se registra como otra visita.</small>
                </div>

                {mostrarVisitas.length === 0 ? (
                  <div className="ops-empty">
                    <span className="material-symbols-outlined" aria-hidden="true">door_front</span>
                    <strong>No hay visitas para este filtro</strong>
                    <span>{jornadaDetalle.estado === 'EN_CURSO' ? 'Registrá el primer intento de esta jornada.' : 'Cuando se registren intentos, aparecerán acá.'}</span>
                  </div>
                ) : (
                  <div className="ops-visits-list">
                    {mostrarVisitas.map((visita) => {
                      const expanded = String(visitaExpandidaId) === String(visita.id);
                      const responsable = visita.responsableOperativoNombre;
                      return (
                        <article className="ops-visit-card" key={visita.id}>
                          <button type="button" className="ops-visit-summary" onClick={() => { setVisitaExpandidaId(expanded ? '' : String(visita.id)); setAccionVisita(null); }} aria-expanded={expanded}>
                            <span className="ops-visit-number">#{visita.id}</span>
                            <span className="ops-visit-main">
                              <strong>{`Casa ${visita.numeroEnFrente ?? '—'}`}</strong>
                              <small>{visita.alturaDomiciliaria ? `Altura ${visita.alturaDomiciliaria} · ` : ''}{visita.detalleDomicilio ? `${visita.detalleDomicilio} · ` : ''}{visita.barrioNombre || jornadaDetalle.barrioNombre || ''}</small>
                            </span>
                            <span className="ops-visit-state-group">
                              {visita.resultado && <span className={`ops-result-pill ops-result-${visita.resultado.toLowerCase().replaceAll('_', '-')}`}>{RESULTADOS_VISITA[visita.resultado] || visita.resultado}</span>}
                              <EstadoPill estado={visita.estado} tipo="visita" />
                            </span>
                            <span className="material-symbols-outlined ops-expand-icon" aria-hidden="true">{expanded ? 'expand_less' : 'expand_more'}</span>
                          </button>
                          {expanded && (
                            <div className="ops-visit-expanded">
                              <div className="ops-visit-meta-grid">
                                <div><span>Inicio</span><strong>{horaLegible(visita.fechaHoraInicio)}</strong></div>
                                <div><span>Fin</span><strong>{horaLegible(visita.fechaHoraFin)}</strong></div>
                                <div><span>Responsable operativo</span><strong>{responsable || '—'}</strong></div>
                                <div><span>Registrada por</span><strong>{visita.registradaPorNombreUsuario || '—'}</strong></div>
                              </div>
                              {visita.participantes?.length > 0 && (
                                <p className="ops-participants"><strong>Participantes:</strong> {visita.participantes.map((item) => `${item.apellidos || ''}, ${item.nombres || ''}`.trim().replace(/^, |, $/g, '') || item.nombreUsuario || `Integrante ${item.integranteId}`).join(', ')}</p>
                              )}
                              {visita.observaciones && <p className="ops-observation">{visita.observaciones}</p>}

                              {visita.estado === 'ABIERTA' && jornadaDetalle.estado === 'EN_CURSO' && (
                                <div className="ops-visit-actions">
                                  <button type="button" className="button button-primary button-small" onClick={() => { setAccionVisita({ tipo: 'FINALIZAR', id: visita.id }); setResultadoVisita('CONTACTO'); setObservacionesVisita(''); }}>
                                    Finalizar intento
                                  </button>
                                  <button type="button" className="button button-danger-outline button-small" onClick={() => { setAccionVisita({ tipo: 'CANCELAR', id: visita.id }); setMotivoCancelacionVisita(''); }}>
                                    Cancelar visita
                                  </button>
                                </div>
                              )}

                              {accionVisita?.id === visita.id && accionVisita.tipo === 'FINALIZAR' && (
                                <form className="ops-inline-action" onSubmit={(event) => finalizarVisita(event, visita.id)}>
                                  <label className="form-field">
                                    <span>Resultado del intento</span>
                                    <select value={resultadoVisita} onChange={(event) => setResultadoVisita(event.target.value)} required>
                                      <option value="CONTACTO">Contacto</option>
                                      <option value="SIN_RESPUESTA">Sin respuesta</option>
                                      <option value="RECHAZADA">Rechazada</option>
                                    </select>
                                  </label>
                                  <label className="form-field">
                                    <span>Observaciones (opcional)</span>
                                    <textarea value={observacionesVisita} onChange={(event) => setObservacionesVisita(event.target.value)} rows="2" maxLength="2000" />
                                  </label>
                                  {resultadoVisita === 'RECHAZADA' && <p className="ops-warning">La casa quedará excluida de futuros relevamientos iniciales, según la regla operativa vigente.</p>}
                                  <div className="ops-form-actions">
                                    <button type="button" className="button button-secondary" onClick={() => setAccionVisita(null)}>Volver</button>
                                    <button type="submit" className="button button-primary" disabled={guardando}>Guardar resultado</button>
                                  </div>
                                </form>
                              )}

                              {accionVisita?.id === visita.id && accionVisita.tipo === 'CANCELAR' && (
                                <form className="ops-inline-action" onSubmit={(event) => cancelarVisita(event, visita.id)}>
                                  <label className="form-field">
                                    <span>Motivo de cancelación</span>
                                    <textarea value={motivoCancelacionVisita} onChange={(event) => setMotivoCancelacionVisita(event.target.value)} rows="2" maxLength="2000" minLength="5" required />
                                  </label>
                                  <div className="ops-form-actions">
                                    <button type="button" className="button button-secondary" onClick={() => setAccionVisita(null)}>Volver</button>
                                    <button type="submit" className="button button-danger-outline" disabled={guardando || motivoCancelacionVisita.trim().length < 5}>Confirmar cancelación</button>
                                  </div>
                                </form>
                              )}

                              {visita.estado === 'FINALIZADA' && visita.resultado === 'CONTACTO' && (
                                <div className="ops-contact-actions">
                                  <p>Contacto positivo: podés registrar los hogares identificados en esta casa.</p>
                                  <button type="button" className="button button-secondary button-small" onClick={() => setMostrarHogaresVisitaId((actual) => actual === String(visita.id) ? '' : String(visita.id))}>
                                    {mostrarHogaresVisitaId === String(visita.id) ? 'Ocultar hogares' : 'Ver / agregar hogares'}
                                  </button>
                                  {mostrarHogaresVisitaId === String(visita.id) && <HogarQuickForm casaId={visita.casaId} onClose={() => setMostrarHogaresVisitaId('')} />}
                                </div>
                              )}
                              {visita.estado === 'FINALIZADA' && visita.resultado === 'SIN_RESPUESTA' && (
                                <p className="ops-muted-callout">La casa puede volver a incluirse en otra jornada de relevamiento inicial.</p>
                              )}
                              {visita.estado === 'FINALIZADA' && visita.resultado === 'RECHAZADA' && (
                                <p className="ops-warning">Casa rechazada: no se habilitarán nuevos intentos de relevamiento inicial.</p>
                              )}
                            </div>
                          )}
                        </article>
                      );
                    })}
                  </div>
                )}
              </div>

              {jornadaDetalle.tipo === 'RELEVAMIENTO' && jornadaDetalle.estado === 'EN_CURSO' && (
                <div className="ops-territory-footer">
                  <div>
                    <strong>¿Encontraste una casa o un frente que todavía no está registrado?</strong>
                    <span>Podés incorporarlo al territorio desde esta misma jornada.</span>
                  </div>
                  <button type="button" className="button button-secondary button-small" onClick={() => { setMostrarAltaTerritorial((actual) => !actual); setMostrarFormularioVisita(false); }}>
                    {mostrarAltaTerritorial ? 'Ocultar alta territorial' : 'Agregar frente / casa'}
                  </button>
                </div>
              )}
            </>
          )}
        </section>
      </div>

      <div className="ops-module-footnote">
        <span className="material-symbols-outlined" aria-hidden="true">info</span>
        <p>En esta primera entrega se administra la jornada, cada intento de visita y el alta rápida de frentes, casas y hogares. La carga de integrantes del hogar y las fichas individuales se incorpora en el módulo de Relevamientos.</p>
        <Link to="/relevamientos">Ir a Relevamientos</Link>
      </div>
    </div>
  );
}

export default VisitasPage;
