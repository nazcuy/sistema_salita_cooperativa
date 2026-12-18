import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/visitas';

export const visitaService = {
  listarPorJornada(jornadaId) {
    return apiRequest(`${RESOURCE}?jornadaId=${encodeURIComponent(jornadaId)}`);
  },

  crear(jornadaId, datos) {
    return apiRequest(`/api/jornadas/${jornadaId}/visitas`, {
      method: 'POST',
      body: datos,
    });
  },

  finalizar(id, datos) {
    return apiRequest(`${RESOURCE}/${id}/finalizar`, {
      method: 'PATCH',
      body: datos,
    });
  },

  cancelar(id, motivo) {
    return apiRequest(`${RESOURCE}/${id}/cancelar`, {
      method: 'PATCH',
      body: { motivo },
    });
  },
};
