import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import L from 'leaflet';
import {
  CircleMarker,
  MapContainer,
  Polygon,
  Polyline,
  Popup,
  TileLayer,
  useMap,
  useMapEvents,
} from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import PageHeader from '../../../shared/components/PageHeader.jsx';
import { barrioService } from '../../territorio/services/barrioService.js';
import { cuadriculaService } from '../../territorio/services/cuadriculaService.js';
import { manzanaService } from '../../territorio/services/manzanaService.js';
import { cuadraService } from '../../territorio/services/cuadraService.js';
import { frenteService } from '../../territorio/services/frenteService.js';
import { casaService } from '../../territorio/services/casaService.js';
import { geometriaTerritorialService } from '../services/geometriaTerritorialService.js';
import { mapaOperativoService } from '../services/mapaOperativoService.js';

const LEGACY_STORAGE_KEY = 'salita.mapa.geometrias.v1';
const DEFAULT_CENTER = [-34.6037, -58.3816];
const TILE_URL = 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png';

const ENTITY_TYPES = [
  { value: 'BARRIO', label: 'Barrio', geometry: 'Polygon', geometryLabel: 'Polígono' },
  { value: 'CUADRICULA', label: 'Cuadrícula', geometry: 'Polygon', geometryLabel: 'Polígono' },
  { value: 'MANZANA', label: 'Manzana', geometry: 'Polygon', geometryLabel: 'Polígono' },
  { value: 'CUADRA', label: 'Cuadra', geometry: 'LineString', geometryLabel: 'Línea' },
  { value: 'FRENTE', label: 'Frente', geometry: 'Point', geometryLabel: 'Punto' },
  { value: 'CASA', label: 'Casa', geometry: 'Point', geometryLabel: 'Punto' },
];

function readLegacyFeatures() {
  try {
    const raw = window.localStorage.getItem(LEGACY_STORAGE_KEY);
    const parsed = raw ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? parsed.filter(isValidFeature) : [];
  } catch {
    return [];
  }
}

function isValidFeature(feature) {
  return feature?.type === 'Feature'
    && feature.geometry
    && ['Point', 'LineString', 'MultiLineString', 'Polygon', 'MultiPolygon'].includes(feature.geometry.type);
}

function labelForEntity(type, item) {
  if (!item) return '';
  if (type === 'BARRIO') return `${item.codigo || 'Barrio'} · ${item.nombre || ''}`.trim();
  if (type === 'CUADRICULA') return `Cuadrícula ${item.numero}`;
  if (type === 'MANZANA') return `Manzana ${item.numero}`;
  if (type === 'CUADRA') return `Cuadra ${item.lado}`;
  if (type === 'FRENTE') return `Frente ${item.numero}`;
  return `Casa ${item.numeroEnFrente}${item.alturaDomiciliaria ? ` · ${item.alturaDomiciliaria}` : ''}`;
}

function toLatLngs(coordinates) {
  return coordinates.map(([lng, lat]) => [lat, lng]);
}


function MapClickCapture({ enabled, onMapClick }) {
  useMapEvents({
    click(event) {
      if (enabled) onMapClick({ lat: event.latlng.lat, lng: event.latlng.lng });
    },
  });
  return null;
}

function FitMapToFeatures({ features }) {
  const map = useMap();
  useEffect(() => {
    const bounds = L.latLngBounds([]);
    features.forEach((feature) => {
      const geometry = feature.geometry;
      if (!geometry) return;
      if (geometry.type === 'Point') {
        bounds.extend([geometry.coordinates[1], geometry.coordinates[0]]);
      } else if (geometry.type === 'LineString') {
        geometry.coordinates.forEach(([lng, lat]) => bounds.extend([lat, lng]));
      } else if (geometry.type === 'MultiLineString') {
        geometry.coordinates.flat().forEach(([lng, lat]) => bounds.extend([lat, lng]));
      } else if (geometry.type === 'Polygon') {
        (geometry.coordinates[0] || []).forEach(([lng, lat]) => bounds.extend([lat, lng]));
      } else if (geometry.type === 'MultiPolygon') {
        geometry.coordinates.flat(2).forEach(([lng, lat]) => bounds.extend([lat, lng]));
      }
    });
    if (bounds.isValid()) map.fitBounds(bounds.pad(0.12), { maxZoom: 18 });
  }, [features, map]);
  return null;
}

const OPERATIONAL_STATUSES = {
  SIN_VISITA: { label: 'Sin visita válida', color: '#8b949e' },
  EN_VISITA: { label: 'Visita abierta', color: '#2563eb' },
  CONTACTO: { label: 'Contacto', color: '#23834a' },
  SIN_RESPUESTA: { label: 'Sin respuesta', color: '#c18417' },
  REPROGRAMAR: { label: 'Reprogramar', color: '#7c4dbe' },
  RECHAZADA: { label: 'Rechazada', color: '#b33a3a' },
  OTRO: { label: 'Otro resultado', color: '#586575' },
};

function operationalStatus(visit) {
  if (!visit || visit.estado === 'CANCELADA') return 'SIN_VISITA';
  if (visit.estado === 'ABIERTA') return 'EN_VISITA';
  return OPERATIONAL_STATUSES[visit.resultado] ? visit.resultado : 'OTRO';
}

function visitTimestamp(visit) {
  const value = visit?.fechaHoraFin || visit?.fechaHoraInicio;
  const parsed = value ? new Date(value).getTime() : 0;
  return Number.isFinite(parsed) ? parsed : 0;
}

function assignmentMatchesHouse(assignment, house) {
  if (String(assignment.barrioId) !== String(house.barrioId)) return false;
  if (assignment.alcanceCompleto) return true;
  return (assignment.sectores || []).some((sector) => (
    (sector.tipo === 'MANZANA' && String(sector.id) === String(house.manzanaId))
    || (sector.tipo === 'FRENTE' && String(sector.id) === String(house.frenteId))
  ));
}

function housesForFeature(feature, houses) {
  const properties = feature?.properties || {};
  const type = properties.entidadTipo;
  const id = properties.entidadId;
  if (!type || id == null) return [];
  if (type === 'CASA') return houses.filter((house) => String(house.id) === String(id));
  const parentKey = {
    BARRIO: 'barrioId',
    CUADRICULA: 'cuadriculaId',
    MANZANA: 'manzanaId',
    CUADRA: 'cuadraId',
    FRENTE: 'frenteId',
  }[type];
  if (!parentKey) return [];
  return houses.filter((house) => String(house[parentKey]) === String(id));
}

function assignmentsForFeature(feature, houses, assignments) {
  const properties = feature?.properties || {};
  if (!properties.entidadTipo || properties.barrioId == null) return [];
  const descendants = housesForFeature(feature, houses);
  return assignments.filter((assignment) => {
    if (String(assignment.barrioId) !== String(properties.barrioId) || assignment.vigente === false) return false;
    if (assignment.alcanceCompleto) return true;
    if (properties.entidadTipo === 'BARRIO') return true;
    if (descendants.some((house) => assignmentMatchesHouse(assignment, house))) return true;
    const sectors = assignment.sectores || [];
    return sectors.some((sector) => (
      (sector.tipo === 'MANZANA' && properties.manzanaId != null && String(sector.id) === String(properties.manzanaId))
      || (sector.tipo === 'FRENTE' && properties.frenteId != null && String(sector.id) === String(properties.frenteId))
    ));
  });
}

function formatDateTime(value) {
  if (!value) return 'Sin fecha registrada';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return 'Sin fecha registrada';
  return date.toLocaleString('es-AR', { dateStyle: 'short', timeStyle: 'short' });
}

function FeatureLayer({ feature, drawing, displayMode, operationalInfo }) {
  // Durante el dibujo, las geometrías existentes son referencias visuales y no capturan clics.
  const interactive = !drawing;
  const { geometry, properties = {} } = feature;
  const type = properties.entidadTipo || 'IMPORTADO';
  const typeColor = type === 'BARRIO' ? '#b22300'
    : type === 'CUADRICULA' ? '#a18400'
      : type === 'MANZANA' ? '#087e9a'
        : type === 'CUADRA' ? '#022e40' : '#36764d';
  const info = operationalInfo || null;
  let color = typeColor;
  if (displayMode === 'AVANCE') {
    if (type === 'CASA') {
      color = OPERATIONAL_STATUSES[info?.directStatus || 'SIN_VISITA'].color;
    } else if (!info?.total) {
      color = '#a3aab1';
    } else {
      const ratio = info.visited / info.total;
      color = ratio >= 0.999 ? '#23834a' : ratio >= 0.5 ? '#2563eb' : ratio > 0 ? '#c18417' : '#a3aab1';
    }
  } else if (displayMode === 'ESTADO') {
    color = OPERATIONAL_STATUSES[info?.dominantStatus || 'SIN_VISITA'].color;
  } else if (displayMode === 'ASIGNACION') {
    color = info?.assignments?.length
      ? (info.fullyAssigned ? '#7448b8' : '#a78bca')
      : '#a3aab1';
  }
  const title = properties.nombre || properties.etiqueta || `${type} #${properties.entidadId || ''}`;
  const operationalSummary = info?.total
    ? `${info.visited} de ${info.total} casas con intento (${Math.round((info.visited / info.total) * 100)}%).`
    : 'Sin casas activas asociadas para calcular avance.';
  const statusDistribution = info?.statusCounts
    ? Object.entries(info.statusCounts)
      .filter(([, count]) => count > 0)
      .map(([status, count]) => `${OPERATIONAL_STATUSES[status].label}: ${count}`)
      .join(' · ')
    : '';
  const assignmentSummary = info?.assignments?.length
    ? `Cuadrillas: ${info.assignments.map((item) => `${item.cuadrillaNombre || item.cuadrillaCodigo || `#${item.cuadrillaId}`} (${item.alcanceCompleto ? 'barrio completo' : `${(item.sectores || []).length} sectores`})`).join(', ')}.`
    : 'Sin asignación territorial vigente detectada.';
  const popup = (
    <Popup>
      <div className="map-operational-popup">
        <strong>{title}</strong>
        {info && <span>{operationalSummary}</span>}
        {info?.directStatus && <span>Último estado: {OPERATIONAL_STATUSES[info.directStatus].label}.</span>}
        {statusDistribution && <span>Distribución: {statusDistribution}.</span>}
        {info && <span>{assignmentSummary}</span>}
      </div>
    </Popup>
  );

  if (geometry.type === 'Point') {
    return (
      <CircleMarker center={[geometry.coordinates[1], geometry.coordinates[0]]} radius={type === 'CASA' ? 7 : 8} pathOptions={{ color, fillColor: color, fillOpacity: 0.9, weight: 2 }} interactive={interactive}>
        {popup}
      </CircleMarker>
    );
  }
  if (geometry.type === 'LineString' || geometry.type === 'MultiLineString') {
    const lines = geometry.type === 'LineString' ? [geometry.coordinates] : geometry.coordinates;
    return (
      <Polyline positions={lines.map(toLatLngs)} pathOptions={{ color, weight: displayMode === 'ESTRUCTURA' ? 5 : 6, opacity: 0.95, dashArray: displayMode === 'ASIGNACION' && info?.partialAssignment ? '7 6' : undefined }} interactive={interactive}>
        {popup}
      </Polyline>
    );
  }
  if (geometry.type === 'Polygon' || geometry.type === 'MultiPolygon') {
    const polygons = geometry.type === 'Polygon' ? [geometry.coordinates] : geometry.coordinates;
    const positions = polygons.length === 1 ? polygons[0].map(toLatLngs) : polygons.map((polygon) => polygon.map(toLatLngs));
    return (
      <Polygon positions={positions} pathOptions={{ color, weight: 3, fillColor: color, fillOpacity: displayMode === 'ESTRUCTURA' ? 0.16 : displayMode === 'ASIGNACION' && info?.partialAssignment ? 0.07 : 0.24, dashArray: displayMode === 'ASIGNACION' && info?.partialAssignment ? '7 6' : undefined }} interactive={interactive}>
        {popup}
      </Polygon>
    );
  }
  return null;
}


function DraftLayer({ entityType, points }) {
  if (!points.length) return null;
  const type = ENTITY_TYPES.find((item) => item.value === entityType);
  const positions = points.map((point) => [point.lat, point.lng]);
  const color = entityType === 'BARRIO' ? '#b22300'
    : entityType === 'CUADRICULA' ? '#a18400'
      : entityType === 'MANZANA' ? '#087e9a'
        : entityType === 'CUADRA' ? '#022e40' : '#36764d';

  if (type?.geometry === 'Point') {
    return <CircleMarker center={positions[0]} radius={9} pathOptions={{ color, fillColor: color, fillOpacity: 0.9, weight: 3 }} interactive={false} />;
  }
  if (type?.geometry === 'LineString') {
    return <Polyline positions={positions} pathOptions={{ color, weight: 5, dashArray: '7 7' }} interactive={false} />;
  }
  if (positions.length >= 2) {
    return <Polygon positions={positions} pathOptions={{ color, weight: 3, dashArray: '7 7', fillColor: color, fillOpacity: 0.1 }} interactive={false} />;
  }
  return <CircleMarker center={positions[0]} radius={5} pathOptions={{ color, fillColor: color, fillOpacity: 1 }} interactive={false} />;
}

function MapaTerritorialPage() {
  const [entityType, setEntityType] = useState('BARRIO');
  const [barrios, setBarrios] = useState([]);
  const [cuadriculas, setCuadriculas] = useState([]);
  const [manzanas, setManzanas] = useState([]);
  const [cuadras, setCuadras] = useState([]);
  const [frentes, setFrentes] = useState([]);
  const [casas, setCasas] = useState([]);
  const [selectedBarrioId, setSelectedBarrioId] = useState('');
  const [selectedCuadriculaId, setSelectedCuadriculaId] = useState('');
  const [selectedManzanaId, setSelectedManzanaId] = useState('');
  const [selectedCuadraId, setSelectedCuadraId] = useState('');
  const [selectedFrenteId, setSelectedFrenteId] = useState('');
  const [selectedCasaId, setSelectedCasaId] = useState('');
  const [loading, setLoading] = useState(false);
  const [loadError, setLoadError] = useState('');
  const [notice, setNotice] = useState('');
  const [drawing, setDrawing] = useState(false);
  const [draftPoints, setDraftPoints] = useState([]);
  const [features, setFeatures] = useState([]);
  const [legacyFeatures, setLegacyFeatures] = useState(readLegacyFeatures);
  const [migratingLegacy, setMigratingLegacy] = useState(false);
  const [geometryLoading, setGeometryLoading] = useState(true);
  const [savingGeometry, setSavingGeometry] = useState(false);
  const [deletingFeatureKey, setDeletingFeatureKey] = useState('');
  const fileInputRef = useRef(null);
  const [operationalData, setOperationalData] = useState({ houses: [], visits: [], assignments: [], journeys: [] });
  const [operationalLoading, setOperationalLoading] = useState(true);
  const [operationalError, setOperationalError] = useState('');
  const [displayMode, setDisplayMode] = useState('ESTRUCTURA');
  const [houseStatusFilter, setHouseStatusFilter] = useState('TODOS');
  const [houseSearch, setHouseSearch] = useState('');

  const selectedBarrio = barrios.find((item) => String(item.id) === selectedBarrioId) || null;
  const selectedCuadricula = cuadriculas.find((item) => String(item.id) === selectedCuadriculaId) || null;
  const selectedManzana = manzanas.find((item) => String(item.id) === selectedManzanaId) || null;
  const selectedCuadra = cuadras.find((item) => String(item.id) === selectedCuadraId) || null;
  const selectedFrente = frentes.find((item) => String(item.id) === selectedFrenteId) || null;
  const selectedCasa = casas.find((item) => String(item.id) === selectedCasaId) || null;

  const selectedTarget = useMemo(() => {
    if (entityType === 'BARRIO') return selectedBarrio;
    if (entityType === 'CUADRICULA') return selectedCuadricula;
    if (entityType === 'MANZANA') return selectedManzana;
    if (entityType === 'CUADRA') return selectedCuadra;
    if (entityType === 'FRENTE') return selectedFrente;
    return selectedCasa;
  }, [entityType, selectedBarrio, selectedCuadricula, selectedManzana, selectedCuadra, selectedFrente, selectedCasa]);

  const selectedTypeConfig = ENTITY_TYPES.find((item) => item.value === entityType);
  const selectedFeatureKey = selectedTarget ? `${entityType}:${selectedTarget.id}` : '';
  const selectedFeature = features.find((feature) => `${feature.properties?.entidadTipo}:${feature.properties?.entidadId}` === selectedFeatureKey);
  const selectedLabel = selectedTarget ? labelForEntity(entityType, selectedTarget) : '';

  const loadList = useCallback(async (loader, setter, fallback) => {
    setLoading(true);
    setLoadError('');
    try {
      const response = await loader();
      setter(Array.isArray(response) ? response.filter((item) => item.activo !== false) : []);
    } catch (error) {
      setLoadError(error?.message || fallback);
      setter([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadList(() => barrioService.listar(), setBarrios, 'No se pudieron cargar los barrios.');
  }, [loadList]);

  useEffect(() => {
    setCuadriculas([]);
    setSelectedCuadriculaId('');
    setManzanas([]);
    setSelectedManzanaId('');
    setCuadras([]);
    setSelectedCuadraId('');
    setFrentes([]);
    setSelectedFrenteId('');
    setSelectedCasaId('');
    setCasas([]);
    setDraftPoints([]);
    setDrawing(false);
    if (!selectedBarrioId) return;
    let active = true;
    setLoadError('');
    setLoading(true);
    cuadriculaService.listar(selectedBarrioId)
      .then((response) => { if (active) setCuadriculas(Array.isArray(response) ? response.filter((item) => item.activo !== false) : []); })
      .catch((error) => { if (active) setLoadError(error?.message || 'No se pudieron cargar las cuadrículas.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [selectedBarrioId]);

  useEffect(() => {
    setManzanas([]);
    setSelectedManzanaId('');
    setCuadras([]);
    setSelectedCuadraId('');
    setFrentes([]);
    setSelectedFrenteId('');
    setSelectedCasaId('');
    setCasas([]);
    setDraftPoints([]);
    setDrawing(false);
    if (!selectedCuadriculaId) return;
    let active = true;
    setLoadError('');
    setLoading(true);
    manzanaService.listar({ barrioId: selectedBarrioId, cuadriculaId: selectedCuadriculaId })
      .then((response) => { if (active) setManzanas(Array.isArray(response) ? response.filter((item) => item.activo !== false) : []); })
      .catch((error) => { if (active) setLoadError(error?.message || 'No se pudieron cargar las manzanas.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId]);

  useEffect(() => {
    setCuadras([]);
    setSelectedCuadraId('');
    setFrentes([]);
    setSelectedFrenteId('');
    setSelectedCasaId('');
    setCasas([]);
    setDraftPoints([]);
    setDrawing(false);
    if (!selectedManzanaId) return;
    let active = true;
    setLoadError('');
    setLoading(true);
    cuadraService.listar({ barrioId: selectedBarrioId, cuadriculaId: selectedCuadriculaId, manzanaId: selectedManzanaId })
      .then((response) => { if (active) setCuadras(Array.isArray(response) ? response.filter((item) => item.activo !== false) : []); })
      .catch((error) => { if (active) setLoadError(error?.message || 'No se pudieron cargar las cuadras.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId, selectedManzanaId]);

  useEffect(() => {
    setFrentes([]);
    setSelectedFrenteId('');
    setSelectedCasaId('');
    setCasas([]);
    setDraftPoints([]);
    setDrawing(false);
    if (!selectedCuadraId) return;
    let active = true;
    setLoadError('');
    setLoading(true);
    frenteService.listar({ barrioId: selectedBarrioId, cuadriculaId: selectedCuadriculaId, manzanaId: selectedManzanaId, cuadraId: selectedCuadraId })
      .then((response) => { if (active) setFrentes(Array.isArray(response) ? response.filter((item) => item.activo !== false) : []); })
      .catch((error) => { if (active) setLoadError(error?.message || 'No se pudieron cargar los frentes.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId, selectedManzanaId, selectedCuadraId]);

  useEffect(() => {
    setCasas([]);
    setSelectedCasaId('');
    setDraftPoints([]);
    setDrawing(false);
    if (!selectedFrenteId) return;
    let active = true;
    setLoadError('');
    setLoading(true);
    casaService.listar({ barrioId: selectedBarrioId, cuadriculaId: selectedCuadriculaId, manzanaId: selectedManzanaId, cuadraId: selectedCuadraId, frenteId: selectedFrenteId })
      .then((response) => { if (active) setCasas(Array.isArray(response) ? response.filter((item) => item.activo !== false) : []); })
      .catch((error) => { if (active) setLoadError(error?.message || 'No se pudieron cargar las casas.'); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [selectedBarrioId, selectedCuadriculaId, selectedManzanaId, selectedCuadraId, selectedFrenteId]);

  const recargarGeometrias = useCallback(async () => {
    const collection = await geometriaTerritorialService.listar();
    setFeatures(Array.isArray(collection?.features) ? collection.features : []);
  }, []);

  useEffect(() => {
    let active = true;
    geometriaTerritorialService.listar()
      .then((collection) => {
        if (active) setFeatures(Array.isArray(collection?.features) ? collection.features : []);
      })
      .catch((error) => {
        if (active) setLoadError(error?.message || 'No se pudieron cargar las geometrías desde PostGIS.');
      })
      .finally(() => {
        if (active) setGeometryLoading(false);
      });
    return () => { active = false; };
  }, []);

  const recargarDatosOperativos = useCallback(async () => {
    setOperationalLoading(true);
    setOperationalError('');
    const [housesResult, visitsResult, journeysResult, squadsResult] = await Promise.allSettled([
      mapaOperativoService.listarCasas(),
      mapaOperativoService.listarVisitas(),
      mapaOperativoService.listarJornadas(),
      mapaOperativoService.listarCuadrillas(),
    ]);
    const warnings = [];
    const houses = housesResult.status === 'fulfilled' && Array.isArray(housesResult.value)
      ? housesResult.value.filter((item) => item.activo !== false) : [];
    const visits = visitsResult.status === 'fulfilled' && Array.isArray(visitsResult.value)
      ? visitsResult.value : [];
    const journeys = journeysResult.status === 'fulfilled' && Array.isArray(journeysResult.value)
      ? journeysResult.value : [];
    const squads = squadsResult.status === 'fulfilled' && Array.isArray(squadsResult.value)
      ? squadsResult.value.filter((item) => item.activa !== false) : [];

    if (housesResult.status === 'rejected') warnings.push('casas');
    if (visitsResult.status === 'rejected') warnings.push('visitas');
    if (journeysResult.status === 'rejected') warnings.push('jornadas');
    if (squadsResult.status === 'rejected') warnings.push('cuadrillas');

    const assignmentResults = await Promise.allSettled(
      squads.map((squad) => mapaOperativoService.listarAsignaciones(squad.id)),
    );
    const assignments = [];
    assignmentResults.forEach((result) => {
      if (result.status === 'fulfilled' && Array.isArray(result.value)) {
        assignments.push(...result.value.filter((item) => item.vigente !== false));
      } else if (result.status === 'rejected') {
        warnings.push('asignaciones de cuadrillas');
      }
    });

    setOperationalData({ houses, visits, assignments, journeys });
    setOperationalError(warnings.length
      ? `Información parcial: no se pudieron consultar ${[...new Set(warnings)].join(', ')}.`
      : '');
    setOperationalLoading(false);
  }, []);

  useEffect(() => {
    let active = true;
    Promise.resolve().then(() => {
      if (active) recargarDatosOperativos();
    });
    return () => { active = false; };
  }, [recargarDatosOperativos]);

  const latestVisitByHouse = useMemo(() => {
    const latest = new Map();
    operationalData.visits.filter((visit) => visit.estado !== 'CANCELADA').forEach((visit) => {
      const key = String(visit.casaId);
      const current = latest.get(key);
      if (!current || visitTimestamp(visit) >= visitTimestamp(current)) latest.set(key, visit);
    });
    return latest;
  }, [operationalData.visits]);

  const houseRows = useMemo(() => operationalData.houses.map((house) => {
    const visit = latestVisitByHouse.get(String(house.id)) || null;
    const status = operationalStatus(visit);
    const assignments = operationalData.assignments.filter((assignment) => assignmentMatchesHouse(assignment, house));
    return { ...house, visit, status, assignments };
  }), [operationalData.houses, operationalData.assignments, latestVisitByHouse]);

  const operationalCounts = useMemo(() => {
    const counts = { total: houseRows.length };
    Object.keys(OPERATIONAL_STATUSES).forEach((status) => { counts[status] = 0; });
    houseRows.forEach((house) => { counts[house.status] = (counts[house.status] || 0) + 1; });
    counts.withAttempt = counts.total - counts.SIN_VISITA;
    counts.georeferenced = features.filter((feature) => feature.properties?.entidadTipo === 'CASA').length;
    return counts;
  }, [houseRows, features]);

  const filteredHouseRows = useMemo(() => {
    const query = houseSearch.trim().toLocaleLowerCase('es-AR');
    return houseRows
      .filter((house) => houseStatusFilter === 'TODOS' || house.status === houseStatusFilter)
      .filter((house) => !query || [
        house.barrioNombre, house.barrioCodigo, house.cuadraLado,
        house.alturaDomiciliaria, house.detalleDomicilio,
        `casa ${house.numeroEnFrente}`, `manzana ${house.manzanaNumero}`,
        `frente ${house.frenteNumero}`, `cuadricula ${house.cuadriculaNumero}`,
      ].filter(Boolean).join(' ').toLocaleLowerCase('es-AR').includes(query))
      .sort((a, b) => visitTimestamp(b.visit) - visitTimestamp(a.visit));
  }, [houseRows, houseStatusFilter, houseSearch]);

  const featureOperationalInfo = useMemo(() => {
    const info = new Map();
    features.forEach((feature) => {
      const key = `${feature.properties?.entidadTipo}:${feature.properties?.entidadId}`;
      const descendants = housesForFeature(feature, operationalData.houses);
      const statuses = descendants.map((house) => operationalStatus(latestVisitByHouse.get(String(house.id)) || null));
      const visited = statuses.filter((status) => status !== 'SIN_VISITA').length;
      const statusCounts = Object.keys(OPERATIONAL_STATUSES).reduce((counts, status) => {
        counts[status] = statuses.filter((item) => item === status).length;
        return counts;
      }, {});
      const dominantStatus = Object.keys(statusCounts).reduce((best, status) => (
        statusCounts[status] > statusCounts[best] ? status : best
      ), 'SIN_VISITA');
      const directStatus = feature.properties?.entidadTipo === 'CASA' && statuses.length
        ? statuses[0] : null;
      const featureAssignments = assignmentsForFeature(feature, operationalData.houses, operationalData.assignments);
      const assignedHouseCount = descendants.filter((house) => (
        featureAssignments.some((assignment) => assignmentMatchesHouse(assignment, house))
      )).length;
      const fullyAssigned = featureAssignments.some((assignment) => assignment.alcanceCompleto)
        || (descendants.length > 0 && assignedHouseCount === descendants.length);
      info.set(key, {
        total: descendants.length,
        visited,
        statusCounts,
        dominantStatus,
        directStatus,
        assignments: featureAssignments,
        assignedHouseCount,
        fullyAssigned,
        partialAssignment: featureAssignments.length > 0 && !fullyAssigned,
      });
    });
    return info;
  }, [features, operationalData.houses, operationalData.assignments, latestVisitByHouse]);

  const currentJourneys = useMemo(() => operationalData.journeys
    .filter((journey) => ['PLANIFICADA', 'EN_CURSO'].includes(journey.estado))
    .sort((a, b) => String(a.fecha || '').localeCompare(String(b.fecha || ''))), [operationalData.journeys]);

  const resetLowerSelection = (level) => {
    if (level <= 1) {
      setSelectedCuadriculaId(''); setSelectedManzanaId(''); setSelectedCuadraId(''); setSelectedFrenteId(''); setSelectedCasaId('');
    } else if (level === 2) {
      setSelectedManzanaId(''); setSelectedCuadraId(''); setSelectedFrenteId(''); setSelectedCasaId('');
    } else if (level === 3) {
      setSelectedCuadraId(''); setSelectedFrenteId(''); setSelectedCasaId('');
    } else if (level === 4) {
      setSelectedFrenteId(''); setSelectedCasaId('');
    }
    setDraftPoints([]);
    setDrawing(false);
  };

  const handleEntityTypeChange = (value) => {
    setEntityType(value);
    setDraftPoints([]);
    setDrawing(false);
    setNotice('');
  };

  const handleMapClick = (point) => {
    if (!drawing || !selectedTarget) return;
    if (selectedTypeConfig.geometry === 'Point') {
      setDraftPoints([point]);
      setDrawing(false);
      return;
    }
    setDraftPoints((current) => [...current, point]);
  };

  const makeGeoJsonGeometry = () => {
    if (!selectedTypeConfig || !draftPoints.length) return null;
    const coordinates = draftPoints.map((point) => [point.lng, point.lat]);
    if (selectedTypeConfig.geometry === 'Point') return coordinates.length === 1 ? { type: 'Point', coordinates: coordinates[0] } : null;
    if (selectedTypeConfig.geometry === 'LineString') return coordinates.length >= 2 ? { type: 'MultiLineString', coordinates: [coordinates] } : null;
    if (coordinates.length < 3) return null;
    const ring = [...coordinates, coordinates[0]];
    return { type: 'MultiPolygon', coordinates: [[ring]] };
  };

  const saveGeometry = async () => {
    if (!selectedTarget) {
      setNotice('Seleccioná primero el elemento territorial que vas a ubicar.');
      return;
    }
    const geometry = makeGeoJsonGeometry();
    if (!geometry) {
      setNotice(selectedTypeConfig.geometry === 'Polygon'
        ? 'Para guardar un polígono necesitás marcar al menos tres puntos.'
        : selectedTypeConfig.geometry === 'LineString'
          ? 'Para guardar una línea necesitás marcar al menos dos puntos.'
          : 'Marcá un punto en el mapa antes de guardar.');
      return;
    }

    setSavingGeometry(true);
    setLoadError('');
    try {
      await geometriaTerritorialService.guardar(entityType, selectedTarget.id, geometry);
      await recargarGeometrias();
      setDraftPoints([]);
      setDrawing(false);
      setNotice(`Geometría de ${selectedLabel} guardada en la base central PostGIS.`);
    } catch (error) {
      setLoadError(error?.message || 'No se pudo guardar la geometría en PostGIS.');
    } finally {
      setSavingGeometry(false);
    }
  };

  const deleteGeometry = async (feature) => {
    const tipo = feature.properties?.entidadTipo;
    const id = feature.properties?.entidadId;
    const key = `${tipo}:${id}`;
    if (!ENTITY_TYPES.some((item) => item.value === tipo) || !id) {
      setNotice('Esta geometría no está vinculada a un elemento territorial del sistema.');
      return;
    }
    const nombre = feature.properties?.nombre || `${tipo} #${id}`;
    if (!window.confirm(`¿Quitar la geometría de ${nombre}? El elemento territorial no se elimina.`)) return;

    setDeletingFeatureKey(key);
    setLoadError('');
    try {
      await geometriaTerritorialService.eliminar(tipo, id);
      await recargarGeometrias();
      setNotice(`Se quitó la geometría de ${nombre}. El registro territorial sigue activo.`);
    } catch (error) {
      setLoadError(error?.message || 'No se pudo quitar la geometría.');
    } finally {
      setDeletingFeatureKey('');
    }
  };

  const exportGeoJson = () => {
    const collection = { type: 'FeatureCollection', name: 'salita_geometrias_territoriales', features };
    const blob = new Blob([JSON.stringify(collection, null, 2)], { type: 'application/geo+json;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'salita_geometrias_territoriales.geojson';
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
    setNotice('GeoJSON exportado. Conservá ese archivo como respaldo.');
  };

  const migrarGeometriasLocales = async () => {
    const importables = legacyFeatures.filter((feature) =>
      isValidFeature(feature)
      && ENTITY_TYPES.some((item) => item.value === feature.properties?.entidadTipo)
      && Number.isInteger(Number(feature.properties?.entidadId))
      && Number(feature.properties.entidadId) > 0);

    if (!importables.length) {
      setNotice('No hay geometrías locales vinculadas a elementos territoriales que se puedan migrar.');
      return;
    }
    const confirmar = window.confirm(
      `Se encontraron ${importables.length} geometrías guardadas en la versión anterior del mapa. `
      + 'Revisá que no sean ubicaciones ficticias de prueba. ¿Enviar estas geometrías a PostGIS?',
    );
    if (!confirmar) return;

    setMigratingLegacy(true);
    setLoadError('');
    let importedCount = 0;
    let failedCount = 0;
    try {
      for (const feature of importables) {
        try {
          await geometriaTerritorialService.guardar(
            feature.properties.entidadTipo,
            feature.properties.entidadId,
            feature.geometry,
          );
          importedCount += 1;
        } catch {
          failedCount += 1;
        }
      }
      await recargarGeometrias();
      if (failedCount === 0) {
        window.localStorage.removeItem(LEGACY_STORAGE_KEY);
        setLegacyFeatures([]);
      }
      setNotice(`Migración local finalizada: ${importedCount} guardadas y ${failedCount} rechazadas. ${failedCount ? 'El respaldo local se conservó.' : 'El respaldo anterior ya fue migrado.'}`);
    } catch (error) {
      setLoadError(error?.message || 'No se pudieron migrar las geometrías locales. El respaldo anterior se conservó.');
    } finally {
      setMigratingLegacy(false);
    }
  };

  const importGeoJson = async (event) => {
    const file = event.target.files?.[0];
    if (!file) return;
    try {
      const parsed = JSON.parse(await file.text());
      if (parsed?.type !== 'FeatureCollection' || !Array.isArray(parsed.features)) {
        throw new Error('El archivo no contiene una FeatureCollection GeoJSON válida.');
      }
      const importables = parsed.features.filter((feature) =>
        isValidFeature(feature)
        && ENTITY_TYPES.some((item) => item.value === feature.properties?.entidadTipo)
        && Number.isInteger(Number(feature.properties?.entidadId))
        && Number(feature.properties.entidadId) > 0);

      if (!importables.length) {
        throw new Error('El archivo no contiene geometrías vinculadas a elementos territoriales del sistema.');
      }
      const reemplazables = importables.filter((feature) => features.some((current) =>
        current.properties?.entidadTipo === feature.properties.entidadTipo
        && String(current.properties?.entidadId) === String(feature.properties.entidadId))).length;
      const confirmar = window.confirm(
        `Se importarán ${importables.length} geometrías en la base central. `
        + `${reemplazables} ya existen y serán reemplazadas. ¿Continuar?`,
      );
      if (!confirmar) return;

      setSavingGeometry(true);
      setLoadError('');
      let importedCount = 0;
      let failedCount = 0;
      for (const feature of importables) {
        try {
          await geometriaTerritorialService.guardar(
            feature.properties.entidadTipo,
            feature.properties.entidadId,
            feature.geometry,
          );
          importedCount += 1;
        } catch {
          failedCount += 1;
        }
      }
      await recargarGeometrias();
      setDraftPoints([]);
      setDrawing(false);
      setNotice(`Importación finalizada: ${importedCount} guardadas y ${failedCount} rechazadas.`);
    } catch (error) {
      setLoadError(error?.message || 'No se pudo importar el GeoJSON.');
    } finally {
      setSavingGeometry(false);
      event.target.value = '';
    }
  };

  const startDrawing = () => {
    if (!selectedTarget) {
      setNotice('Elegí un elemento territorial antes de dibujar.');
      return;
    }
    setDraftPoints([]);
    setDrawing(true);
    setNotice(selectedTypeConfig.geometry === 'Point'
      ? 'Hacé clic sobre la ubicación exacta del elemento.'
      : selectedTypeConfig.geometry === 'LineString'
        ? 'Hacé clic en el mapa para marcar los extremos y los quiebres de la cuadra.'
        : 'Hacé clic alrededor del límite. Marcá al menos tres puntos y terminá el dibujo.');
  };

  const canSaveDraft = Boolean(makeGeoJsonGeometry());

  return (
    <div className="territory-map-page">
      <style>{`
        /* Mientras se dibuja, las geometrías existentes son una referencia visual.
           Se deshabilita la captura de puntero en el panel vectorial completo para
           que los clics lleguen al mapa aunque Leaflet ya haya montado las capas. */
        .map-canvas-drawing .leaflet-overlay-pane,
        .map-canvas-drawing .leaflet-marker-pane {
          pointer-events: none !important;
        }
        .map-canvas-drawing .leaflet-overlay-pane *,
        .map-canvas-drawing .leaflet-marker-pane * { pointer-events: none !important; }
        .map-operations-panel { display:flex; flex-direction:column; gap:14px; padding:18px; background:#fff; border:2px solid var(--ink); box-shadow:4px 4px 0 var(--ink); }
        .map-operations-heading { display:flex; justify-content:space-between; align-items:flex-end; gap:18px; }
        .map-operations-heading h2 { margin:2px 0 4px; color:var(--ink); font:700 20px 'Space Grotesk',sans-serif; }
        .map-operations-heading p:not(.eyebrow) { margin:0; max-width:740px; color:#657178; font-size:11px; line-height:1.5; }
        .map-operations-actions { display:flex; align-items:flex-end; gap:10px; flex-wrap:wrap; }
        .map-ops-mode { display:flex; flex-direction:column; gap:5px; }
        .map-ops-mode span { color:#66737a; font:700 9px 'Space Grotesk',sans-serif; letter-spacing:.07em; text-transform:uppercase; }
        .map-ops-mode select,.map-house-filters select,.map-house-filters input { min-height:38px; padding:7px 10px; border:1px solid #85959a; background:#fff; color:var(--ink); font-size:11px; }
        .map-ops-warning { padding:9px 11px; color:#80520b; background:#fff7df; border:1px solid #e2c77f; font-size:11px; }
        .map-ops-metrics { display:grid; grid-template-columns:repeat(6,minmax(0,1fr)); gap:9px; }
        .map-ops-metric { display:flex; flex-direction:column; gap:5px; min-width:0; padding:11px; background:#f3f3f1; border-top:3px solid #737f89; }
        .map-ops-metric span { color:#5c6871; font:700 9px 'Space Grotesk',sans-serif; letter-spacing:.06em; text-transform:uppercase; }
        .map-ops-metric strong { color:var(--ink); font:700 24px 'Space Grotesk',sans-serif; line-height:1; }
        .map-ops-metric small { color:#768087; font-size:9px; }
        .map-ops-metric.status-blue { border-color:#2563eb; }
        .map-ops-metric.status-green { border-color:#23834a; }
        .map-ops-metric.status-amber { border-color:#c18417; }
        .map-ops-metric.status-red { border-color:#b33a3a; }
        .map-operations-grid { display:grid; grid-template-columns:minmax(0,1.15fr) minmax(320px,.85fr); gap:12px; }
        .map-ops-side { display:flex; flex-direction:column; gap:12px; min-width:0; }
        .map-ops-card { min-width:0; padding:13px; background:#fafaf8; border:1px solid #d5d9d7; }
        .map-ops-card-heading { display:flex; justify-content:space-between; align-items:flex-start; gap:10px; margin-bottom:10px; }
        .map-ops-card-heading h3 { margin:0; color:var(--ink); font:700 13px 'Space Grotesk',sans-serif; }
        .map-ops-card-heading p { margin:3px 0 0; color:#748087; font-size:10px; }
        .map-house-filters { display:grid; grid-template-columns:minmax(0,1fr) 160px; gap:7px; margin-bottom:7px; }
        .map-house-list,.map-assignment-list { display:flex; flex-direction:column; max-height:330px; overflow:auto; }
        .map-house-row,.map-assignment-row { display:flex; justify-content:space-between; align-items:flex-start; gap:10px; padding:9px 2px; border-bottom:1px solid #e2e5e2; }
        .map-house-copy,.map-assignment-row > div { display:flex; flex-direction:column; gap:3px; min-width:0; }
        .map-house-copy strong,.map-assignment-row strong { color:var(--ink); font:700 11px 'Space Grotesk',sans-serif; }
        .map-house-copy small,.map-assignment-row small { color:#778188; font-size:9px; line-height:1.35; }
        .map-status-pill,.map-assignment-type { flex-shrink:0; padding:4px 7px; color:#46515a; background:#e7e9eb; border-radius:20px; font:700 8px 'Space Grotesk',sans-serif; white-space:nowrap; }
        .map-status-en_visita { color:#17459b; background:#e4edff; }
        .map-status-contacto { color:#17643a; background:#e3f3e8; }
        .map-status-sin_respuesta { color:#80550d; background:#fff1d5; }
        .map-status-reprogramar { color:#633b9a; background:#f0e8fb; }
        .map-status-rechazada { color:#922d2d; background:#fae6e6; }
        .map-status-otro { color:#46515a; background:#e8edf1; }
        .map-assignment-type { color:#215a39; background:#e4f1e7; }
        .map-assignment-type.temporary { color:#76510c; background:#fff1d5; }
        .map-assignment-type.in-progress { color:#19499d; background:#e4edff; }
        .map-house-more { margin:8px 0 0; color:#7b858b; font-size:9px; }
        .map-operational-popup { display:flex; flex-direction:column; gap:5px; min-width:175px; }
        .map-operational-popup strong { font-size:12px; }
        .map-operational-popup span { font-size:10px; line-height:1.35; }
        .map-legend-swatch { display:inline-block; width:9px; height:9px; margin-right:5px; border-radius:50%; }
        @media (max-width:1250px) { .map-ops-metrics { grid-template-columns:repeat(3,minmax(0,1fr)); } }
        @media (max-width:900px) { .map-operations-heading { align-items:flex-start; flex-direction:column; } .map-operations-grid { grid-template-columns:1fr; } }
        @media (max-width:600px) { .map-ops-metrics { grid-template-columns:repeat(2,minmax(0,1fr)); } .map-house-filters { grid-template-columns:1fr; } .map-house-row,.map-assignment-row { flex-direction:column; } }
      `}</style>
      <PageHeader
        eyebrow="TERRITORIO / CARTOGRAFÍA"
        title="Mapa territorial"
        description="Ubicá los elementos territoriales sobre OpenStreetMap y guardá sus geometrías en la base central."
        actions={(
          <div className="map-page-actions">
            <button type="button" className="button button-secondary" onClick={() => fileInputRef.current?.click()}>
              <span className="material-symbols-outlined" aria-hidden="true">upload_file</span> Importar GeoJSON
            </button>
            <button type="button" className="button button-primary" onClick={exportGeoJson} disabled={!features.length}>
              <span className="material-symbols-outlined" aria-hidden="true">download</span> Exportar GeoJSON
            </button>
            <input ref={fileInputRef} type="file" accept=".geojson,.json,application/geo+json,application/json" onChange={importGeoJson} hidden />
          </div>
        )}
      />

      <div className="map-storage-notice">
        <span className="material-symbols-outlined" aria-hidden="true">info</span>
        <div>
          <strong>Geometrías centralizadas en PostGIS</strong>
          <p>Los dibujos se guardan en la base de datos y quedan disponibles para los usuarios autorizados. Exportá GeoJSON para conservar un respaldo.</p>
        </div>
        <span className="map-storage-count">{geometryLoading ? 'Cargando…' : `${features.length} geometrías`}</span>
      </div>

      {legacyFeatures.length > 0 && (
        <div className="map-storage-notice">
          <span className="material-symbols-outlined" aria-hidden="true">archive</span>
          <div>
            <strong>Hay {legacyFeatures.length} geometrías de la versión local anterior</strong>
            <p>Podés migrarlas a PostGIS. Antes, verificá que no sean puntos o trazados ficticios usados durante las pruebas.</p>
          </div>
          <button type="button" className="button button-secondary" onClick={migrarGeometriasLocales} disabled={migratingLegacy}>
            {migratingLegacy ? 'Migrando…' : 'Migrar a PostGIS'}
          </button>
        </div>
      )}

      {(loadError || notice) && (
        <div className={`map-feedback ${loadError ? 'map-feedback-error' : ''}`} role="status">
          <span className="material-symbols-outlined" aria-hidden="true">{loadError ? 'error' : 'info'}</span>
          <span>{loadError || notice}</span>
          <button type="button" onClick={() => { setNotice(''); setLoadError(''); }} aria-label="Cerrar aviso">×</button>
        </div>
      )}

      <section className="map-operations-panel">
        <div className="map-operations-heading">
          <div>
            <p className="eyebrow">04 / OPERACIÓN TERRITORIAL</p>
            <h2>Estado del territorio y asignaciones</h2>
            <p>El estado por casa se calcula a partir del último intento no cancelado registrado. Las asignaciones provienen de las cuadrillas vigentes.</p>
          </div>
          <div className="map-operations-actions">
            <label className="map-ops-mode">
              <span>Colorear mapa por</span>
              <select value={displayMode} onChange={(event) => setDisplayMode(event.target.value)}>
                <option value="ESTRUCTURA">Tipo territorial</option>
                <option value="AVANCE">Avance de visitas</option>
                <option value="ESTADO">Estado más frecuente</option>
                <option value="ASIGNACION">Asignaciones</option>
              </select>
            </label>
            <button type="button" className="button button-secondary" onClick={recargarDatosOperativos} disabled={operationalLoading}>
              <span className="material-symbols-outlined" aria-hidden="true">refresh</span>
              {operationalLoading ? 'Actualizando…' : 'Actualizar datos'}
            </button>
          </div>
        </div>

        {operationalError && <div className="map-ops-warning" role="status">{operationalError} Los datos que sí respondieron se muestran igualmente.</div>}

        <div className="map-ops-metrics">
          <article className="map-ops-metric"><span>Casas activas</span><strong>{operationalLoading ? '…' : operationalCounts.total}</strong><small>{operationalCounts.georeferenced} con punto en el mapa</small></article>
          <article className="map-ops-metric status-neutral"><span>Sin intento</span><strong>{operationalLoading ? '…' : operationalCounts.SIN_VISITA}</strong><small>Sin resultado no cancelado</small></article>
          <article className="map-ops-metric status-blue"><span>Visita abierta</span><strong>{operationalLoading ? '…' : operationalCounts.EN_VISITA}</strong><small>En trabajo de campo</small></article>
          <article className="map-ops-metric status-green"><span>Contacto</span><strong>{operationalLoading ? '…' : operationalCounts.CONTACTO}</strong><small>Último resultado</small></article>
          <article className="map-ops-metric status-amber"><span>Sin respuesta</span><strong>{operationalLoading ? '…' : operationalCounts.SIN_RESPUESTA}</strong><small>Admite otro intento</small></article>
          <article className="map-ops-metric status-red"><span>Rechazada</span><strong>{operationalLoading ? '…' : operationalCounts.RECHAZADA}</strong><small>Último resultado</small></article>
        </div>

        <div className="map-operations-grid">
          <section className="map-ops-card">
            <div className="map-ops-card-heading">
              <div><h3>Estado por casa</h3><p>{filteredHouseRows.length} resultados · {operationalCounts.withAttempt || 0} casas con intento</p></div>
              <span className="map-storage-count">{houseRows.length}</span>
            </div>
            <div className="map-house-filters">
              <input type="search" value={houseSearch} onChange={(event) => setHouseSearch(event.target.value)} placeholder="Buscar barrio, manzana, casa o altura…" aria-label="Buscar casas" />
              <select value={houseStatusFilter} onChange={(event) => setHouseStatusFilter(event.target.value)} aria-label="Filtrar por estado">
                <option value="TODOS">Todos los estados</option>
                {Object.entries(OPERATIONAL_STATUSES).map(([value, item]) => <option key={value} value={value}>{item.label}</option>)}
              </select>
            </div>
            <div className="map-house-list">
              {filteredHouseRows.slice(0, 12).map((house) => (
                <article className="map-house-row" key={house.id}>
                  <div className="map-house-copy">
                    <strong>Casa {house.numeroEnFrente}{house.alturaDomiciliaria ? ` · ${house.alturaDomiciliaria}` : ''}</strong>
                    <small>{house.barrioNombre || 'Barrio'} · C{house.cuadriculaNumero ?? '—'} · M{house.manzanaNumero ?? '—'} · Lado {house.cuadraLado || '—'} · F{house.frenteNumero ?? '—'}</small>
                    <small>{house.visit ? `Último intento: ${formatDateTime(house.visit.fechaHoraFin || house.visit.fechaHoraInicio)}` : 'Sin intento válido registrado'}</small>
                    <small>{house.assignments.length ? `Cuadrilla: ${house.assignments.map((item) => item.cuadrillaNombre || item.cuadrillaCodigo).filter(Boolean).join(', ')}` : 'Sin asignación vigente'}</small>
                  </div>
                  <span className={`map-status-pill map-status-${house.status.toLowerCase()}`}>{OPERATIONAL_STATUSES[house.status].label}</span>
                </article>
              ))}
              {!filteredHouseRows.length && <p className="map-empty-list">No hay casas que coincidan con estos filtros.</p>}
              {filteredHouseRows.length > 12 && <p className="map-house-more">Se muestran 12 de {filteredHouseRows.length}. Usá los filtros para acotar la lista.</p>}
            </div>
          </section>

          <div className="map-ops-side">
            <section className="map-ops-card">
              <div className="map-ops-card-heading"><div><h3>Asignaciones vigentes</h3><p>Cuadrillas y sectores a cargo</p></div><span className="map-storage-count">{operationalData.assignments.length}</span></div>
              <div className="map-assignment-list">
                {operationalData.assignments.slice(0, 8).map((assignment) => (
                  <article className="map-assignment-row" key={`${assignment.cuadrillaId}-${assignment.id}`}>
                    <div><strong>{assignment.cuadrillaNombre || assignment.cuadrillaCodigo || `Cuadrilla #${assignment.cuadrillaId}`}</strong><small>{assignment.barrioCodigo ? `${assignment.barrioCodigo} · ` : ''}{assignment.barrioNombre || 'Barrio sin nombre'}</small><small>{assignment.alcanceCompleto ? 'Barrio completo' : `${(assignment.sectores || []).length} sectores específicos`}</small></div>
                    <span className={`map-assignment-type ${assignment.tipo === 'TEMPORAL' ? 'temporary' : ''}`}>{assignment.tipo === 'TEMPORAL' ? 'Temporal' : 'Habitual'}</span>
                  </article>
                ))}
                {!operationalLoading && !operationalData.assignments.length && <p className="map-empty-list">No hay asignaciones territoriales vigentes.</p>}
                {operationalData.assignments.length > 8 && <p className="map-house-more">Se muestran 8 de {operationalData.assignments.length} asignaciones.</p>}
              </div>
            </section>

            <section className="map-ops-card">
              <div className="map-ops-card-heading"><div><h3>Jornadas planificadas y en curso</h3><p>Próximas actividades registradas</p></div><span className="map-storage-count">{currentJourneys.length}</span></div>
              <div className="map-assignment-list">
                {currentJourneys.slice(0, 6).map((journey) => (
                  <article className="map-assignment-row" key={journey.id}>
                    <div><strong>{journey.tipo === 'REVISITA' ? 'Jornada de revisita' : 'Jornada de relevamiento'} · #{journey.id}</strong><small>{journey.fecha || 'Sin fecha'} · {journey.barrioNombre || 'Barrio sin nombre'}</small><small>{journey.cuadrillaNombre || journey.cuadrillaCodigo || 'Sin cuadrilla'}</small><small>{journey.alcanceCompleto ? 'Alcance: barrio completo' : `Alcance: ${(journey.sectores || []).length} sectores seleccionados`}</small></div>
                    <span className={`map-assignment-type ${journey.estado === 'EN_CURSO' ? 'in-progress' : ''}`}>{journey.estado === 'EN_CURSO' ? 'En curso' : 'Planificada'}</span>
                  </article>
                ))}
                {!operationalLoading && !currentJourneys.length && <p className="map-empty-list">No hay jornadas planificadas ni en curso.</p>}
              </div>
            </section>
          </div>
        </div>
      </section>

      <div className="map-editor-layout">
        <aside className="map-editor-panel">
          <div className="map-editor-heading">
            <p className="eyebrow">01 / ELEMENTO A UBICAR</p>
            <h2>Selección territorial</h2>
          </div>

          <label className="map-field">
            <span>Tipo de elemento</span>
            <select value={entityType} onChange={(event) => handleEntityTypeChange(event.target.value)}>
              {ENTITY_TYPES.map((item) => <option key={item.value} value={item.value}>{item.label} · {item.geometryLabel}</option>)}
            </select>
          </label>

          <label className="map-field">
            <span>Barrio</span>
            <select value={selectedBarrioId} onChange={(event) => { setSelectedBarrioId(event.target.value); resetLowerSelection(1); }}>
              <option value="">Seleccionar barrio</option>
              {barrios.map((item) => <option key={item.id} value={item.id}>{item.codigo} · {item.nombre}</option>)}
            </select>
          </label>

          {entityType !== 'BARRIO' && (
            <label className="map-field">
              <span>Cuadrícula</span>
              <select value={selectedCuadriculaId} onChange={(event) => { setSelectedCuadriculaId(event.target.value); resetLowerSelection(2); }} disabled={!selectedBarrioId}>
                <option value="">Seleccionar cuadrícula</option>
                {cuadriculas.map((item) => <option key={item.id} value={item.id}>Cuadrícula {item.numero}</option>)}
              </select>
            </label>
          )}

          {['MANZANA', 'CUADRA', 'FRENTE', 'CASA'].includes(entityType) && (
            <label className="map-field">
              <span>Manzana</span>
              <select value={selectedManzanaId} onChange={(event) => { setSelectedManzanaId(event.target.value); resetLowerSelection(3); }} disabled={!selectedCuadriculaId}>
                <option value="">Seleccionar manzana</option>
                {manzanas.map((item) => <option key={item.id} value={item.id}>Manzana {item.numero}</option>)}
              </select>
            </label>
          )}

          {['CUADRA', 'FRENTE', 'CASA'].includes(entityType) && (
            <label className="map-field">
              <span>Cuadra</span>
              <select value={selectedCuadraId} onChange={(event) => { setSelectedCuadraId(event.target.value); resetLowerSelection(4); }} disabled={!selectedManzanaId}>
                <option value="">Seleccionar cuadra</option>
                {cuadras.map((item) => <option key={item.id} value={item.id}>Lado {item.lado}</option>)}
              </select>
            </label>
          )}

          {['FRENTE', 'CASA'].includes(entityType) && (
            <label className="map-field">
              <span>Frente</span>
              <select value={selectedFrenteId} onChange={(event) => { setSelectedFrenteId(event.target.value); setDraftPoints([]); setDrawing(false); }} disabled={!selectedCuadraId}>
                <option value="">Seleccionar frente</option>
                {frentes.map((item) => <option key={item.id} value={item.id}>Frente {item.numero}</option>)}
              </select>
            </label>
          )}

          {entityType === 'CASA' && (
            <label className="map-field">
              <span>Casa</span>
              <select value={selectedCasaId} onChange={(event) => { setSelectedCasaId(event.target.value); setDraftPoints([]); setDrawing(false); }} disabled={!selectedFrenteId}>
                <option value="">Elegir casa desde el listado del frente</option>
                {casas.map((item) => <option key={item.id} value={item.id}>Casa {item.numeroEnFrente} · {item.alturaDomiciliaria || 'sin altura'}</option>)}
              </select>
            </label>
          )}

          <div className="map-selected-card">
            <span>Elemento seleccionado</span>
            {selectedTarget ? <strong>{selectedLabel}</strong> : <strong className="map-unselected">Todavía no seleccionado</strong>}
            {selectedTarget && <small>ID #{selectedTarget.id} · {selectedTypeConfig.geometryLabel}</small>}
            {loading && <small>Cargando jerarquía...</small>}
          </div>

          <div className="map-editor-divider" />
          <div className="map-editor-heading">
            <p className="eyebrow">02 / DIBUJO</p>
            <h2>Georreferenciación</h2>
          </div>
          <p className="map-instructions">
            {entityType === 'BARRIO' || entityType === 'CUADRICULA' || entityType === 'MANZANA'
              ? 'Marcá el contorno con al menos tres clics. Al terminar se cierra el polígono.'
              : entityType === 'CUADRA'
                ? 'Marcá los extremos y los quiebres para trazar la línea de la cuadra.'
                : 'Hacé clic en el mapa para colocar el punto exacto.'}
          </p>
          <div className="map-draw-actions">
            <button type="button" className="button button-primary" onClick={startDrawing} disabled={!selectedTarget || drawing}>
              <span className="material-symbols-outlined" aria-hidden="true">edit_location_alt</span> Iniciar dibujo
            </button>
            {drawing && selectedTypeConfig.geometry !== 'Point' && (
              <button type="button" className="button button-secondary" onClick={() => setDrawing(false)}>Terminar dibujo</button>
            )}
            <button type="button" className="button button-quiet" onClick={() => setDraftPoints((current) => current.slice(0, -1))} disabled={!draftPoints.length || !drawing}>
              Deshacer punto
            </button>
            <button type="button" className="button button-quiet" onClick={() => { setDraftPoints([]); setDrawing(false); }} disabled={!draftPoints.length}>
              Limpiar dibujo
            </button>
            <button type="button" className="button button-save-geometry" onClick={saveGeometry} disabled={!canSaveDraft || drawing || savingGeometry}>
              <span className="material-symbols-outlined" aria-hidden="true">save</span> {savingGeometry ? 'Guardando…' : 'Guardar geometría'}
            </button>
          </div>
          <div className="map-coordinate-count">
            <span>{draftPoints.length} puntos marcados</span>
            <span>{drawing ? 'Dibujo activo' : selectedFeature ? 'Ya existe una geometría' : 'Sin geometría nueva'}</span>
          </div>
        </aside>

        <section className="map-canvas-panel">
          <div className="map-canvas-heading">
            <div>
              <p className="eyebrow">03 / VISOR CARTOGRÁFICO</p>
              <h2>OpenStreetMap</h2>
            </div>
            <span className={`map-drawing-status ${drawing ? 'map-drawing-status-active' : ''}`}>
              <span /> {drawing ? 'Hacé clic en el mapa' : 'Navegación libre'}
            </span>
          </div>
          <div className={`map-canvas ${drawing ? 'map-canvas-drawing' : ''}`}>
            <MapContainer center={DEFAULT_CENTER} zoom={13} scrollWheelZoom className="map-leaflet" preferCanvas>
              <TileLayer
                attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors'
                url={TILE_URL}
              />
              <MapClickCapture enabled={drawing} onMapClick={handleMapClick} />
              <FitMapToFeatures features={features} />
              {features.map((feature, index) => <FeatureLayer key={feature.id || `${feature.properties?.entidadTipo}-${index}`} feature={feature} drawing={drawing} displayMode={displayMode} operationalInfo={featureOperationalInfo.get(`${feature.properties?.entidadTipo}:${feature.properties?.entidadId}`)} />)}
              <DraftLayer entityType={entityType} points={draftPoints} />
            </MapContainer>
            <div className="map-legend">
              {displayMode === 'ESTRUCTURA' ? <>
                <span><i className="map-legend-dot map-legend-point" /> Puntos</span>
                <span><i className="map-legend-line" /> Cuadras</span>
                <span><i className="map-legend-area" /> Áreas</span>
              </> : displayMode === 'AVANCE' ? <>
                <span><i className="map-legend-swatch" style={{ background: '#a3aab1' }} /> Sin visitas</span>
                <span><i className="map-legend-swatch" style={{ background: '#c18417' }} /> Avance inicial</span>
                <span><i className="map-legend-swatch" style={{ background: '#2563eb' }} /> En curso</span>
                <span><i className="map-legend-swatch" style={{ background: '#23834a' }} /> Completo</span>
              </> : displayMode === 'ESTADO' ? Object.entries(OPERATIONAL_STATUSES).map(([key, status]) => (
                <span key={key}><i className="map-legend-swatch" style={{ background: status.color }} /> {status.label}</span>
              )) : <>
                <span><i className="map-legend-swatch" style={{ background: '#7448b8' }} /> Con asignación vigente</span>
                <span><i className="map-legend-swatch" style={{ background: '#a3aab1' }} /> Sin asignación</span>
              </>}
            </div>
          </div>
          <div className="map-canvas-footer">
            <span>{geometryLoading ? 'Cargando geometrías…' : `${features.length} geometrías cargadas`}</span>
            <span>PostGIS · SRID 4326 · GeoJSON</span>
          </div>
        </section>
      </div>

      <section className="map-feature-list-panel">
        <div className="map-canvas-heading">
          <div>
            <p className="eyebrow">04 / REGISTRO CENTRAL</p>
            <h2>Geometrías en PostGIS</h2>
          </div>
          <span className="map-storage-count">{features.length}</span>
        </div>
        {features.length ? (
          <div className="map-feature-list">
            {features.map((feature, index) => (
              <div className="map-feature-item" key={feature.id || index}>
                <span className={`map-feature-type map-feature-type-${String(feature.properties?.entidadTipo || 'importado').toLowerCase()}`}>
                  {feature.properties?.entidadTipo || 'IMPORTADO'}
                </span>
                <strong>{feature.properties?.nombre || feature.properties?.etiqueta || `Geometría ${index + 1}`}</strong>
                <small>ID {feature.properties?.entidadId ? `#${feature.properties.entidadId}` : 'externo'}</small>
                <button type="button" className="map-feature-remove" onClick={() => deleteGeometry(feature)} disabled={deletingFeatureKey === `${feature.properties?.entidadTipo}:${feature.properties?.entidadId}`} aria-label={`Quitar geometría ${feature.properties?.nombre || index + 1}`} title="Quitar geometría de PostGIS">×</button>
              </div>
            ))}
          </div>
        ) : (
          <p className="map-empty-list">{geometryLoading ? 'Consultando las geometrías de PostGIS…' : 'Todavía no hay geometrías registradas. Elegí un elemento territorial, ubicá su forma o punto en el mapa y guardalo.'}</p>
        )}
      </section>
    </div>
  );
}

export default MapaTerritorialPage;
