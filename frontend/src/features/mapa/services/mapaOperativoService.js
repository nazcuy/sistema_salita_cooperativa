import { apiRequest } from '../../../shared/api/apiClient.js';

/** Datos operativos ya publicados por la API del sistema. */
export const mapaOperativoService = {
  listarCasas() {
    return apiRequest('/api/territorio/casas');
  },

  listarVisitas() {
    return apiRequest('/api/visitas');
  },

  listarJornadas() {
    return apiRequest('/api/jornadas');
  },

  listarCuadrillas() {
    return apiRequest('/api/cuadrillas');
  },

  listarAsignaciones(cuadrillaId) {
    return apiRequest(`/api/cuadrillas/${encodeURIComponent(cuadrillaId)}/asignaciones-territoriales?soloVigentes=true`);
  },
};
