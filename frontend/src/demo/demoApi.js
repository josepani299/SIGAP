import { ApiError } from '../services/http.js';

// Imita las respuestas del backend para mostrar las pantallas sin login ni base de datos.
// Solo se usa con "npm run demo"; los datos se reinician al recargar la página.
let nextId = 100;
const teacher = (id, lastName, firstName, email, phone, active = true) =>
  ({ id, firstName, lastName, email, phone, active });
const slot = (id, dayOfWeek, startTime, endTime) => ({ id, dayOfWeek, startTime, endTime });

let teachers = [
  teacher(1, 'Acosta', 'Pablo', 'pablo.acosta@ejemplo.com', '353 555-0142'),
  teacher(2, 'Benítez', 'Carla', 'carla.benitez@ejemplo.com', '353 555-0118'),
  teacher(3, 'Ferreyra', 'Diego', 'diego.ferreyra@ejemplo.com', null),
  teacher(4, 'Luna', 'Sofía', 'sofia.luna@ejemplo.com', '353 555-0167'),
  teacher(5, 'Sosa', 'Elena', 'elena.sosa@ejemplo.com', '353 555-0109', false),
];
let slots = [
  slot(1, 'MONDAY', '14:00', '18:00'),
  slot(2, 'WEDNESDAY', '09:00', '13:00'),
  slot(3, 'THURSDAY', '15:00', '19:00'),
  slot(4, 'FRIDAY', '09:00', '12:00'),
  slot(5, 'SATURDAY', '09:00', '11:00'),
];

function saveTeacher(id, { password, ...data }) {
  if (teachers.some((t) => t.id !== id && t.email.toLowerCase() === data.email.toLowerCase())) {
    throw new ApiError(409, 'Ya existe un usuario registrado con ese email');
  }
  const saved = { ...data, id: id ?? nextId++, active: true };
  teachers = [...teachers.filter((t) => t.id !== id), saved]
    .sort((a, b) => a.lastName.localeCompare(b.lastName) || a.firstName.localeCompare(b.firstName));
  return saved;
}

function saveSlot(id, data) {
  if (data.startTime >= data.endTime) {
    throw new ApiError(400, 'La hora de inicio debe ser anterior a la de finalización');
  }
  if (slots.some((s) => s.id !== id && s.dayOfWeek === data.dayOfWeek
      && s.startTime < data.endTime && data.startTime < s.endTime)) {
    throw new ApiError(409, 'Ya hay una disponibilidad cargada en ese horario');
  }
  const saved = { ...data, id: id ?? nextId++ };
  slots = [...slots.filter((s) => s.id !== id), saved];
  return saved;
}

export async function demoRequest(method, path, body) {
  await new Promise((resolve) => setTimeout(resolve, 250));
  const [, resource, idText] = path.split('?')[0].split('/');
  const id = idText && Number(idText);
  if (resource === 'teachers') {
    if (method === 'GET') return teachers;
    if (method === 'DELETE') {
      teachers = teachers.map((t) => (t.id === id ? { ...t, active: false } : t));
      return null;
    }
    return saveTeacher(id, body);
  }
  if (method === 'GET') return slots;
  if (method === 'DELETE') {
    slots = slots.filter((s) => s.id !== id);
    return null;
  }
  return saveSlot(id, body);
}
