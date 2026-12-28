import { request } from './http.js';

export const getAvailabilities = () => request('/availabilities');
export const createAvailability = (slot) => request('/availabilities', { method: 'POST', body: slot });
export const updateAvailability = (id, slot) => request(`/availabilities/${id}`, { method: 'PUT', body: slot });
export const deleteAvailability = (id) => request(`/availabilities/${id}`, { method: 'DELETE' });
