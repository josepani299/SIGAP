import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, expect, test, vi } from 'vitest';

import * as service from '../../services/availabilityService.js';
import { ApiError } from '../../services/http.js';
import AvailabilityPage from './AvailabilityPage.jsx';
import { visibleWeek } from './schedule.js';

vi.mock('../../services/availabilityService.js');

const monday = { id: 1, dayOfWeek: 'MONDAY', startTime: '14:00', endTime: '18:00' };

beforeEach(() => {
  vi.resetAllMocks();
  service.getAvailabilities.mockResolvedValue([monday]);
});

test('agrega un horario con el formato que espera el backend', async () => {
  const user = userEvent.setup();
  service.createAvailability.mockResolvedValue({});
  render(<AvailabilityPage />);

  await user.selectOptions(await screen.findByLabelText('Día'), 'Martes');
  await user.selectOptions(screen.getByLabelText('Desde'), '8:00');
  await user.selectOptions(screen.getByLabelText('Hasta'), '10:00');
  await user.click(screen.getByRole('button', { name: 'Agregar horario' }));

  expect(await screen.findByText('Horario agregado.')).toBeInTheDocument();
  expect(service.createAvailability).toHaveBeenCalledWith({
    dayOfWeek: 'TUESDAY', startTime: '08:00', endTime: '10:00',
  });
});

test('no envía un rango inválido', async () => {
  const user = userEvent.setup();
  render(<AvailabilityPage />);

  await user.selectOptions(await screen.findByLabelText('Hasta'), '9:00');
  await user.click(screen.getByRole('button', { name: 'Agregar horario' }));

  expect(screen.getByText('La hora de inicio debe ser anterior a la de finalización.')).toBeInTheDocument();
  expect(service.createAvailability).not.toHaveBeenCalled();
});

test('muestra el motivo si el horario se superpone', async () => {
  const user = userEvent.setup();
  service.createAvailability.mockRejectedValue(new ApiError(409, 'Ya hay una disponibilidad cargada en ese horario'));
  render(<AvailabilityPage />);

  await user.click(await screen.findByRole('button', { name: 'Agregar horario' }));
  expect(await screen.findByText('Ya hay una disponibilidad cargada en ese horario')).toBeInTheDocument();
});

test('modifica un horario', async () => {
  const user = userEvent.setup();
  service.updateAvailability.mockResolvedValue({});
  render(<AvailabilityPage />);

  await user.click(await screen.findByRole('button', { name: 'Editar Lunes de 14:00 a 18:00' }));
  await user.selectOptions(screen.getByLabelText('Hasta'), '20:00');
  await user.click(screen.getByRole('button', { name: 'Guardar cambios' }));

  expect(await screen.findByText('Cambios guardados.')).toBeInTheDocument();
  expect(service.updateAvailability).toHaveBeenCalledWith(1, {
    dayOfWeek: 'MONDAY', startTime: '14:00', endTime: '20:00',
  });
});

test('elimina un horario, o explica por qué no se puede', async () => {
  const user = userEvent.setup();
  service.deleteAvailability.mockRejectedValueOnce(new ApiError(409, 'Hay clases reservadas'));
  service.deleteAvailability.mockResolvedValueOnce(null);
  render(<AvailabilityPage />);

  const button = await screen.findByRole('button', { name: 'Eliminar Lunes de 14:00 a 18:00' });
  await user.click(button);
  expect(await screen.findByText('Hay clases reservadas')).toBeInTheDocument();
  service.getAvailabilities.mockResolvedValue([]);
  await user.click(button);
  expect(await screen.findByText('Horario eliminado.')).toBeInTheDocument();
  expect(await screen.findByText('Todavía no cargaste horarios.')).toBeInTheDocument();
});

test('la semana se amplía si hay horarios fuera del rango habitual', () => {
  expect(visibleWeek([monday])).toMatchObject({ firstHour: 8, lastHour: 20, days: { length: 6 } });
  const sunday = { dayOfWeek: 'SUNDAY', startTime: '07:00', endTime: '22:00' };
  expect(visibleWeek([sunday])).toMatchObject({ firstHour: 7, lastHour: 22, days: { length: 7 } });
});
