import { request } from './http.js';

export const getTeachers = () => request('/teachers?includeInactive=true');
export const createTeacher = (teacher) => request('/teachers', { method: 'POST', body: teacher });
export const updateTeacher = (id, teacher) => request(`/teachers/${id}`, { method: 'PUT', body: teacher });
export const deactivateTeacher = (id) => request(`/teachers/${id}`, { method: 'DELETE' });
