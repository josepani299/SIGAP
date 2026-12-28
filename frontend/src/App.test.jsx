import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { expect, test, vi } from 'vitest';

import App from './App.jsx';
import { AuthProvider } from './auth/AuthContext.jsx';
import { saveSession } from './services/session.js';

vi.mock('./services/teacherService.js', () => ({ getTeachers: async () => [] }));
vi.mock('./services/availabilityService.js', () => ({ getAvailabilities: async () => [] }));

const openAs = (role, path) => {
  if (role) saveSession({ token: 't', name: 'Ana', role });
  render(<MemoryRouter initialEntries={[path]}><AuthProvider><App /></AuthProvider></MemoryRouter>);
};

test('sin sesión, lleva al ingreso', () => {
  openAs(null, '/profesores');
  expect(screen.getByRole('heading', { name: 'Ingresar' })).toBeInTheDocument();
});

test.each([['ADMIN', 'Profesores'], ['PROFESOR', 'Mi disponibilidad']])(
  'el inicio de %s es %s', async (role, title) => {
    openAs(role, '/');
    expect(await screen.findByRole('heading', { name: title })).toBeInTheDocument();
  },
);

test.each([['PROFESOR', '/profesores'], ['ALUMNO', '/profesores'], ['ADMIN', '/disponibilidad']])(
  '%s no puede entrar a %s', (role, path) => {
    openAs(role, path);
    expect(screen.getByRole('heading', { name: 'No tenés acceso a esta página' })).toBeInTheDocument();
  },
);
