const DAYS = [
  { value: 'MONDAY', text: 'Lunes' },
  { value: 'TUESDAY', text: 'Martes' },
  { value: 'WEDNESDAY', text: 'Miércoles' },
  { value: 'THURSDAY', text: 'Jueves' },
  { value: 'FRIDAY', text: 'Viernes' },
  { value: 'SATURDAY', text: 'Sábado' },
  { value: 'SUNDAY', text: 'Domingo' },
];

// Horario que muestra la semana; se amplía si hay franjas cargadas fuera de él
const FIRST_HOUR = 8;
const LAST_HOUR = 20;

export const toHour = (time) => Number(time.slice(0, 2));
export const toTime = (hour) => `${String(hour).padStart(2, '0')}:00`;
export const dayName = (value) => DAYS.find((day) => day.value === value).text;
export const rangeText = (slot) => `${toHour(slot.startTime)}:00 a ${toHour(slot.endTime)}:00`;

export function visibleWeek(slots) {
  const hasSunday = slots.some((slot) => slot.dayOfWeek === 'SUNDAY');
  return {
    days: hasSunday ? DAYS : DAYS.slice(0, 6),
    firstHour: Math.min(FIRST_HOUR, ...slots.map((slot) => toHour(slot.startTime))),
    lastHour: Math.max(LAST_HOUR, ...slots.map((slot) => toHour(slot.endTime))),
  };
}

const dayIndex = (slot) => DAYS.findIndex((day) => day.value === slot.dayOfWeek);

export const sortSlots = (slots) =>
  [...slots].sort((a, b) => dayIndex(a) - dayIndex(b) || a.startTime.localeCompare(b.startTime));
