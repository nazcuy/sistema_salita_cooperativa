import { apiRequest } from '../../../shared/api/apiClient.js';

const RESOURCE = '/api/territorio/geometrias';

export const geometriaTerritorialService = {
  listar() {
    return apiRequest(RESOURCE);
  },

  guardar(entidadTipo, entidadId, geometry) {
    return apiRequest(`${RESOURCE}/${encodeURIComponent(entidadTipo)}/${encodeURIComponent(entidadId)}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/geo+json' },
      // apiRequest conserva el string sin volver a serializarlo: el backend recibe GeoJSON puro.
      body: JSON.stringify(geometry),
    });
  },

  eliminar(entidadTipo, entidadId) {
    return apiRequest(`${RESOURCE}/${encodeURIComponent(entidadTipo)}/${encodeURIComponent(entidadId)}`, {
      method: 'DELETE',
    });
  },
};
