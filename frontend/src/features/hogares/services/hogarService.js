import { apiRequest } from '../../../shared/api/apiClient.js';
const RESOURCE = '/api/territorio/hogares';
export const hogarService = {
  listar(casaId) { const q = casaId ? `?casaId=${encodeURIComponent(casaId)}` : ''; return apiRequest(`${RESOURCE}${q}`); },
  obtener(id) { return apiRequest(`${RESOURCE}/${id}`); },
  crear(data) { return apiRequest(RESOURCE, { method: 'POST', body: { casaId: Number(data.casaId), codigo: data.codigo.trim(), observaciones: data.observaciones?.trim() || null } }); },
  desactivar(id) { return apiRequest(`${RESOURCE}/${id}/desactivar`, { method: 'PATCH' }); },
};
