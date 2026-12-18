import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/jornadas';

export const jornadaService = {
  listar() {
    return apiRequest(RESOURCE);
  },

  obtener(id) {
    return apiRequest(`${RESOURCE}/${id}`);
  },

  crear(datos) {
    return apiRequest(RESOURCE, { method: 'POST', body: datos });
  },

  iniciar(id) {
    return apiRequest(`${RESOURCE}/${id}/iniciar`, { method: 'PATCH' });
  },

  finalizar(id) {
    return apiRequest(`${RESOURCE}/${id}/finalizar`, { method: 'PATCH' });
  },

  cancelar(id, motivo) {
    return apiRequest(`${RESOURCE}/${id}/cancelar`, {
      method: 'PATCH',
      body: { motivo },
    });
  },

  listarCuadrillas() {
    return apiRequest('/api/cuadrillas');
  },

  listarAsignaciones(cuadrillaId) {
    return apiRequest(`/api/cuadrillas/${cuadrillaId}/asignaciones-territoriales?soloVigentes=true`);
  },

  listarIntegrantes(cuadrillaId) {
    return apiRequest(`/api/cuadrillas/${cuadrillaId}/integrantes?soloVigentes=true`);
  },
};
