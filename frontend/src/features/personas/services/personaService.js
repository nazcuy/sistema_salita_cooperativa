import { apiRequest } from '../../../shared/api/apiClient.js';
const RESOURCE = '/api/personas';
export const personaService = {
  listar(busqueda = '') { const q = busqueda.trim() ? `?busqueda=${encodeURIComponent(busqueda.trim())}` : ''; return apiRequest(`${RESOURCE}${q}`); },
  obtener(id) { return apiRequest(`${RESOURCE}/${id}`); },
  crear(data) { return apiRequest(RESOURCE, { method: 'POST', body: { nombres: data.nombres.trim(), apellidos: data.apellidos.trim(), anioNacimiento: data.anioNacimiento ? Number(data.anioNacimiento) : null, observacionesIdentidad: data.observacionesIdentidad?.trim() || null } }); },
  actualizar(id, data) { return apiRequest(`${RESOURCE}/${id}`, { method: 'PUT', body: { nombres: data.nombres.trim(), apellidos: data.apellidos.trim(), anioNacimiento: data.anioNacimiento ? Number(data.anioNacimiento) : null, observacionesIdentidad: data.observacionesIdentidad?.trim() || null } }); },
  desactivar(id) { return apiRequest(`${RESOURCE}/${id}/desactivar`, { method: 'PATCH' }); },
  contactos(id, soloVigentes = false) { return apiRequest(`${RESOURCE}/${id}/contactos?soloVigentes=${soloVigentes}`); },
  crearContacto(id, data) { return apiRequest(`${RESOURCE}/${id}/contactos`, { method: 'POST', body: data }); },
  actualizarContacto(id, contactoId, data) { return apiRequest(`${RESOURCE}/${id}/contactos/${contactoId}`, { method: 'PUT', body: data }); },
  finalizarContacto(id, contactoId) { return apiRequest(`${RESOURCE}/${id}/contactos/${contactoId}/finalizar`, { method: 'PATCH' }); },
  hogares(id, soloVigentes = false) { return apiRequest(`${RESOURCE}/${id}/hogares?soloVigentes=${soloVigentes}`); },
  vincularHogar(id, data) { return apiRequest(`${RESOURCE}/${id}/hogares`, { method: 'POST', body: data }); },
  finalizarVinculacion(id, vinculacionId) { return apiRequest(`${RESOURCE}/${id}/hogares/${vinculacionId}/finalizar`, { method: 'PATCH' }); },
};
