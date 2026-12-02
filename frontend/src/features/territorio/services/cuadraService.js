import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/territorio/cuadras';

export const cuadraService = {
  listar({ barrioId, cuadriculaId, manzanaId } = {}) {
    const params = new URLSearchParams();
    if (barrioId) params.set('barrioId', String(barrioId));
    if (cuadriculaId) params.set('cuadriculaId', String(cuadriculaId));
    if (manzanaId) params.set('manzanaId', String(manzanaId));
    const query = params.toString();
    return apiRequest(`${RESOURCE}${query ? `?${query}` : ''}`);
  },

  obtener(id) {
    return apiRequest(`${RESOURCE}/${id}`);
  },

  crear({ manzanaId, lado, nombreOriginalCalle }) {
    return apiRequest(RESOURCE, {
      method: 'POST',
      body: {
        manzanaId: Number(manzanaId),
        lado: String(lado).trim().toUpperCase(),
        nombreOriginalCalle: nombreOriginalCalle?.trim() || null,
      },
    });
  },

  desactivar(id) {
    return apiRequest(`${RESOURCE}/${id}/desactivar`, { method: 'PATCH' });
  },
};
