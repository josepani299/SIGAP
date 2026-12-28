import { clearSession, getSession, SESSION_EXPIRED } from './session.js';

export class ApiError extends Error {
  // fields: motivo de cada campo inválido, por ejemplo { email: 'El email es obligatorio' }
  constructor(status, message, fields = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fields = fields;
  }
}

export async function request(path, { method = 'GET', body } = {}) {
  // npm run demo: datos de ejemplo en memoria, sin backend
  if (import.meta.env.MODE === 'demo') {
    const { demoRequest } = await import('../demo/demoApi.js');
    return demoRequest(method, path, body);
  }

  const session = getSession();
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  if (session) headers.Authorization = `Bearer ${session.token}`;

  let response;
  try {
    response = await fetch(`/api/v1${path}`, { method, headers, body: body && JSON.stringify(body) });
  } catch {
    throw new ApiError(0, 'No se pudo conectar con el servidor. Revisá tu conexión e intentá de nuevo.');
  }

  if (response.ok) return response.status === 204 ? null : response.json();

  if (response.status === 401 && session) {
    clearSession();
    window.dispatchEvent(new Event(SESSION_EXPIRED));
  }
  const problem = await response.json().catch(() => ({}));
  throw new ApiError(
    response.status,
    problem.detail ?? 'Ocurrió un error inesperado. Intentá de nuevo.',
    problem.errors,
  );
}
