import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/territorio/casas';

export const casaService = {
  listar({ barrioId, cuadriculaId, manzanaId, cuadraId, frenteId } = {}) {
    const params = new URLSearchParams();
    if (barrioId) params.set('barrioId', String(barrioId));
    if (cuadriculaId) params.set('cuadriculaId', String(cuadriculaId));
    if (manzanaId) params.set('manzanaId', String(manzanaId));
    if (cuadraId) params.set('cuadraId', String(cuadraId));
    if (frenteId) params.set('frenteId', String(frenteId));
    const query = params.toString();
    return apiRequest(`${RESOURCE}${query ? `?${query}` : ''}`);
  },

  obtener(id) {
    return apiRequest(`${RESOURCE}/${id}`);
  },

  crear({ frenteId, numeroEnFrente, alturaDomiciliaria, detalleDomicilio }) {
    return apiRequest(RESOURCE, {
      method: 'POST',
      body: {
        frenteId: Number(frenteId),
        numeroEnFrente: Number(numeroEnFrente),
        alturaDomiciliaria: alturaDomiciliaria?.trim() || null,
        detalleDomicilio: detalleDomicilio?.trim() || null,
      },
    });
  },

  desactivar(id) {
    return apiRequest(`${RESOURCE}/${id}/desactivar`, { method: 'PATCH' });
  },
};
