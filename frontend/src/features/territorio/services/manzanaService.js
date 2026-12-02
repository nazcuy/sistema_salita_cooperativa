import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/territorio/manzanas';

export const manzanaService = {
  listar({ barrioId, cuadriculaId } = {}) {
    const params = new URLSearchParams();
    if (barrioId) params.set('barrioId', String(barrioId));
    if (cuadriculaId) params.set('cuadriculaId', String(cuadriculaId));
    const query = params.toString();
    return apiRequest(`${RESOURCE}${query ? `?${query}` : ''}`);
  },

  obtener(id) {
    return apiRequest(`${RESOURCE}/${id}`);
  },

  crear({ cuadriculaId, numero }) {
    return apiRequest(RESOURCE, {
      method: 'POST',
      body: {
        cuadriculaId: Number(cuadriculaId),
        numero: Number(numero),
      },
    });
  },

  desactivar(id) {
    return apiRequest(`${RESOURCE}/${id}/desactivar`, {
      method: 'PATCH',
    });
  },
};
