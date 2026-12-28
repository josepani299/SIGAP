import { expect, test, vi } from 'vitest';

import { request } from './http.js';
import { getSession, saveSession, SESSION_EXPIRED } from './session.js';

const respond = (status, body) => {
  const fetchMock = vi.fn().mockResolvedValue(new Response(body && JSON.stringify(body), { status }));
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
};

test('envía el token y el cuerpo en JSON', async () => {
  saveSession({ token: 'abc', name: 'Ana', role: 'ADMIN' });
  const fetchMock = respond(201, { id: 1 });

  await expect(request('/teachers', { method: 'POST', body: { firstName: 'Ana' } })).resolves.toEqual({ id: 1 });

  const [url, options] = fetchMock.mock.calls[0];
  expect(url).toBe('/api/v1/teachers');
  expect(options.headers).toEqual({ 'Content-Type': 'application/json', Authorization: 'Bearer abc' });
  expect(options.body).toBe('{"firstName":"Ana"}');
});

test('una respuesta sin contenido devuelve null', async () => {
  respond(204);
  await expect(request('/teachers/1', { method: 'DELETE' })).resolves.toBeNull();
});

test('convierte los errores del backend en mensajes por campo', async () => {
  respond(400, { detail: 'Hay campos inválidos', errors: { email: 'El email es obligatorio' } });
  await expect(request('/teachers')).rejects.toMatchObject({
    status: 400, message: 'Hay campos inválidos', fields: { email: 'El email es obligatorio' },
  });
});

test('un 401 cierra la sesión', async () => {
  saveSession({ token: 'vencido', name: 'Ana', role: 'ADMIN' });
  const onExpired = vi.fn();
  window.addEventListener(SESSION_EXPIRED, onExpired, { once: true });
  respond(401, { detail: 'Usuario no autenticado' });

  await expect(request('/teachers')).rejects.toMatchObject({ status: 401 });

  expect(getSession()).toBeNull();
  expect(onExpired).toHaveBeenCalledOnce();
});

test('avisa si no hay conexión', async () => {
  vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
  await expect(request('/teachers')).rejects.toThrow('No se pudo conectar con el servidor');
});
