import { apiRequest } from '../../../shared/api/apiClient.js';

export const campoService = {
  listarCasas(barrioId) {
    return apiRequest(`/api/territorio/casas?barrioId=${encodeURIComponent(barrioId)}`);
  },

  listarCuadras(barrioId) {
    return apiRequest(`/api/territorio/cuadras?barrioId=${encodeURIComponent(barrioId)}`);
  },

  listarFrentes(barrioId) {
    return apiRequest(`/api/territorio/frentes?barrioId=${encodeURIComponent(barrioId)}`);
  },

  crearFrente(datos) {
    return apiRequest('/api/territorio/frentes', { method: 'POST', body: datos });
  },

  crearCasa(datos) {
    return apiRequest('/api/territorio/casas', { method: 'POST', body: datos });
  },

  listarHogares(casaId) {
    return apiRequest(`/api/territorio/hogares?casaId=${encodeURIComponent(casaId)}`);
  },

  crearHogar(datos) {
    return apiRequest('/api/territorio/hogares', { method: 'POST', body: datos });
  },
};
