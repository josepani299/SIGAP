import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, expect, test, vi } from 'vitest';

import { ApiError } from '../../services/http.js';
import * as service from '../../services/teacherService.js';
import TeachersPage from './TeachersPage.jsx';

vi.mock('../../services/teacherService.js');

const ana = { id: 1, firstName: 'Ana', lastName: 'Gómez', email: 'ana@sigap.test', phone: null, active: true };
const elena = { id: 2, firstName: 'Elena', lastName: 'Sosa', email: 'elena@sigap.test', phone: '353', active: false };

beforeEach(() => {
  vi.resetAllMocks();
  service.getTeachers.mockResolvedValue([ana, elena]);
});

async function fillNewTeacher(user) {
  await user.type(screen.getByLabelText('Nombre'), 'Luis');
  await user.type(screen.getByLabelText('Apellido'), 'Paz');
  await user.type(screen.getByLabelText('Email'), 'luis@sigap.test');
  await user.type(screen.getByLabelText('Contraseña inicial'), 'clave-de-prueba');
}

test('muestra los activos y, si se pide, los dados de baja', async () => {
  const user = userEvent.setup();
  render(<TeachersPage />);

  expect(await screen.findByText('Gómez, Ana')).toBeInTheDocument();
  expect(screen.getByText(/1 activo\./)).toBeInTheDocument();
  expect(screen.queryByText('Sosa, Elena')).not.toBeInTheDocument();

  await user.click(screen.getByLabelText('Mostrar dados de baja'));
  const row = screen.getByRole('row', { name: /Sosa, Elena/ });
  expect(within(row).getByText('De baja')).toBeInTheDocument();
  expect(within(row).queryByRole('button')).not.toBeInTheDocument();
});

test('busca sin distinguir tildes', async () => {
  const user = userEvent.setup();
  render(<TeachersPage />);
  await screen.findByText('Gómez, Ana');

  await user.type(screen.getByLabelText('Buscar por nombre o email'), 'gomez ana');
  expect(screen.getByText('Gómez, Ana')).toBeInTheDocument();
  await user.type(screen.getByLabelText('Buscar por nombre o email'), 'x');
  expect(screen.getByText('Ningún profesor coincide con la búsqueda.')).toBeInTheDocument();
});

test('no envía el alta si faltan datos', async () => {
  const user = userEvent.setup();
  render(<TeachersPage />);

  await user.click(screen.getByRole('button', { name: 'Registrar profesor' }));

  expect(screen.getByText('El nombre es obligatorio')).toBeInTheDocument();
  expect(screen.getByLabelText('Nombre')).toHaveFocus();
  expect(service.createTeacher).not.toHaveBeenCalled();
});

test('registra un profesor y vacía el formulario', async () => {
  const user = userEvent.setup();
  service.createTeacher.mockResolvedValue({ id: 3 });
  render(<TeachersPage />);

  await fillNewTeacher(user);
  await user.click(screen.getByRole('button', { name: 'Registrar profesor' }));

  expect(await screen.findByText('Profesor registrado.')).toBeInTheDocument();
  expect(service.createTeacher).toHaveBeenCalledWith({
    firstName: 'Luis', lastName: 'Paz', email: 'luis@sigap.test', phone: null, password: 'clave-de-prueba',
  });
  expect(screen.getByLabelText('Nombre')).toHaveValue('');
});

test('si el email ya existe, avisa y conserva lo escrito', async () => {
  const user = userEvent.setup();
  service.createTeacher.mockRejectedValue(new ApiError(409, 'Ya existe un usuario registrado con ese email'));
  render(<TeachersPage />);

  await fillNewTeacher(user);
  await user.click(screen.getByRole('button', { name: 'Registrar profesor' }));

  expect(await screen.findByText('Ya existe un usuario registrado con ese email')).toBeInTheDocument();
  expect(screen.getByLabelText('Nombre')).toHaveValue('Luis');
});

test('modifica un profesor sin pedir contraseña', async () => {
  const user = userEvent.setup();
  service.updateTeacher.mockResolvedValue(ana);
  render(<TeachersPage />);

  await user.click(await screen.findByRole('button', { name: 'Editar a Gómez, Ana' }));
  expect(screen.queryByLabelText('Contraseña inicial')).not.toBeInTheDocument();
  await user.type(screen.getByLabelText('Teléfono (opcional)'), '3534');
  await user.click(screen.getByRole('button', { name: 'Guardar cambios' }));

  expect(await screen.findByText('Cambios guardados.')).toBeInTheDocument();
  expect(service.updateTeacher).toHaveBeenCalledWith(1, {
    firstName: 'Ana', lastName: 'Gómez', email: 'ana@sigap.test', phone: '3534',
  });
});

test('pide confirmación antes de dar de baja', async () => {
  const user = userEvent.setup();
  service.deactivateTeacher.mockResolvedValue(null);
  render(<TeachersPage />);

  await user.click(await screen.findByRole('button', { name: 'Dar de baja a Gómez, Ana' }));
  expect(service.deactivateTeacher).not.toHaveBeenCalled();
  await user.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Dar de baja' }));

  expect(await screen.findByText('Se dio de baja a Ana Gómez.')).toBeInTheDocument();
  expect(service.deactivateTeacher).toHaveBeenCalledWith(1);
});

test('si falla la carga, permite reintentar', async () => {
  const user = userEvent.setup();
  service.getTeachers.mockRejectedValueOnce(new ApiError(500, 'Ocurrió un error inesperado'));
  render(<TeachersPage />);

  await user.click(await screen.findByRole('button', { name: 'Reintentar' }));
  expect(await screen.findByText('Gómez, Ana')).toBeInTheDocument();
});
