import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/territorio/frentes';

export const frenteService = {
  listar({ barrioId, cuadriculaId, manzanaId, cuadraId } = {}) {
    const params = new URLSearchParams();
    if (barrioId) params.set('barrioId', String(barrioId));
    if (cuadriculaId) params.set('cuadriculaId', String(cuadriculaId));
    if (manzanaId) params.set('manzanaId', String(manzanaId));
    if (cuadraId) params.set('cuadraId', String(cuadraId));
    const query = params.toString();
    return apiRequest(`${RESOURCE}${query ? `?${query}` : ''}`);
  },

  obtener(id) {
    return apiRequest(`${RESOURCE}/${id}`);
  },

  crear({ cuadraId, numero, referencia }) {
    return apiRequest(RESOURCE, {
      method: 'POST',
      body: {
        cuadraId: Number(cuadraId),
        numero: Number(numero),
        referencia: referencia?.trim() || null,
      },
    });
  },

  desactivar(id) {
    return apiRequest(`${RESOURCE}/${id}/desactivar`, { method: 'PATCH' });
  },
};
