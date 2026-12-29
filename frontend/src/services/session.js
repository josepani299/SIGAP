const KEY = 'sigap.session';

export const SESSION_EXPIRED = 'sigap:session-expired';

// Sesión: { token, name, role }, con role ADMIN, PROFESOR o ALUMNO
export function getSession() {
  try {
    return JSON.parse(sessionStorage.getItem(KEY));
  } catch {
    return null;
  }
}

export function saveSession(session) {
  sessionStorage.setItem(KEY, JSON.stringify(session));
}

export function clearSession() {
  sessionStorage.removeItem(KEY);
}
