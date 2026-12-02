import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/territorio/barrios';

export const barrioService = {
  listar() {
    return apiRequest(RESOURCE);
  },

  obtener(id) {
    return apiRequest(`${RESOURCE}/${id}`);
  },

  crear(datos) {
    return apiRequest(RESOURCE, {
      method: 'POST',
      body: {
        codigo: datos.codigo.trim(),
        nombre: datos.nombre.trim(),
        descripcion: datos.descripcion?.trim() || null,
      },
    });
  },

  desactivar(id) {
    return apiRequest(`${RESOURCE}/${id}/desactivar`, {
      method: 'PATCH',
    });
  },
};
