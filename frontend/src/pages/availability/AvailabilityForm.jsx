import { useState } from 'react';

import Field from '../../components/Field.jsx';
import Message from '../../components/Message.jsx';
import { toTime } from './schedule.js';

// Alta (sin slot) o modificación. onSave recibe la franja y puede lanzar un ApiError
export default function AvailabilityForm({ slot, week, onSave, onCancel }) {
  const [values, setValues] = useState({
    dayOfWeek: slot?.dayOfWeek ?? 'MONDAY',
    startTime: slot?.startTime ?? '09:00',
    endTime: slot?.endTime ?? '12:00',
  });
  const [message, setMessage] = useState(null);
  const [saving, setSaving] = useState(false);

  const hours = Array.from({ length: week.lastHour - week.firstHour + 1 }, (_, index) => week.firstHour + index);
  const hourOptions = hours.map((hour) => <option key={hour} value={toTime(hour)}>{hour}:00</option>);
  const field = (name) => ({
    as: 'select',
    name,
    value: values[name],
    onChange: (event) => {
      setValues({ ...values, [name]: event.target.value });
      setMessage(null);
    },
  });

  async function handleSubmit(event) {
    event.preventDefault();
    // Con el formato HH:mm, comparar los textos equivale a comparar las horas
    if (values.startTime >= values.endTime) {
      setMessage({ text: 'La hora de inicio debe ser anterior a la de finalización.', error: true });
      return;
    }
    setSaving(true);
    setMessage(null);
    try {
      await onSave(values);
    } catch (error) {
      setMessage({ text: error.message, error: true });
    } finally {
      setSaving(false);
    }
  }

  return (
    <form className="card form" onSubmit={handleSubmit}>
      <h2>{slot ? 'Editar horario' : 'Agregar horario'}</h2>
      <Field label="Día" autoFocus={Boolean(slot)} {...field('dayOfWeek')}>
        {week.days.map((day) => <option key={day.value} value={day.value}>{day.text}</option>)}
      </Field>
      <div className="field-row">
        <Field label="Desde" {...field('startTime')}>{hourOptions}</Field>
        <Field label="Hasta" {...field('endTime')}>{hourOptions}</Field>
      </div>
      <button type="submit" className="button" disabled={saving}>
        {slot ? 'Guardar cambios' : 'Agregar horario'}
      </button>
      {slot && <button type="button" className="button button-secondary" onClick={onCancel}>Cancelar</button>}
      <Message message={message} />
    </form>
  );
}
