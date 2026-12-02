import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/territorio/cuadriculas';

export const cuadriculaService = {
  listar(barrioId) {
    const query = barrioId ? `?barrioId=${encodeURIComponent(barrioId)}` : '';
    return apiRequest(`${RESOURCE}${query}`);
  },

  obtener(id) {
    return apiRequest(`${RESOURCE}/${id}`);
  },

  crear({ barrioId, numero }) {
    return apiRequest(RESOURCE, {
      method: 'POST',
      body: {
        barrioId: Number(barrioId),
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
