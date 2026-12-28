import { useState } from 'react';

import ListState from '../../components/ListState.jsx';
import Message from '../../components/Message.jsx';
import useList from '../../components/useList.js';
import {
  createAvailability, deleteAvailability, getAvailabilities, updateAvailability,
} from '../../services/availabilityService.js';
import AvailabilityForm from './AvailabilityForm.jsx';
import WeekGrid from './WeekGrid.jsx';
import { dayName, rangeText, sortSlots, visibleWeek } from './schedule.js';

export default function AvailabilityPage() {
  const list = useList(getAvailabilities);
  const [editing, setEditing] = useState(null);
  const [message, setMessage] = useState(null);
  const [deletingId, setDeletingId] = useState(null);

  const slots = sortSlots(list.items ?? []);
  const week = visibleWeek(slots);

  async function handleSave(slot) {
    setMessage(null);
    if (editing) await updateAvailability(editing.id, slot);
    else await createAvailability(slot);
    setMessage({ text: editing ? 'Cambios guardados.' : 'Horario agregado.' });
    setEditing(null);
    await list.reload();
  }

  async function handleDelete(slot) {
    setDeletingId(slot.id);
    try {
      await deleteAvailability(slot.id);
      setMessage({ text: 'Horario eliminado.' });
      if (editing?.id === slot.id) setEditing(null);
      await list.reload();
    } catch (error) {
      setMessage({ text: error.message, error: true });
    } finally {
      setDeletingId(null);
    }
  }

  return (
    <>
      <div className="page-heading">
        <h1>Mi disponibilidad</h1>
        <p>Estos horarios se repiten todas las semanas. Los alumnos reservan de a una hora.</p>
      </div>
      <ListState list={list}>
        <div className="columns">
          <section className="card card-main" aria-label="Semana"><WeekGrid slots={slots} week={week} /></section>
          <div className="card-side side-stack">
            <AvailabilityForm key={editing?.id ?? 'new'} slot={editing} week={week}
              onSave={handleSave} onCancel={() => setEditing(null)} />
            <section className="card">
              <h2>Horarios cargados</h2>
              <Message message={message} />
              {slots.length === 0 ? <p className="list-state">Todavía no cargaste horarios.</p> : (
                <ul className="slots">
                  {slots.map((slot) => {
                    const name = `${dayName(slot.dayOfWeek)} de ${rangeText(slot)}`;
                    return (
                      <li key={slot.id}>
                        <span><strong>{dayName(slot.dayOfWeek)}</strong><br />{rangeText(slot)}</span>
                        <div className="row-actions">
                          <button type="button" className="button button-secondary button-small"
                            aria-label={`Editar ${name}`} onClick={() => setEditing(slot)}>
                            Editar
                          </button>
                          <button type="button" className="button button-secondary button-small"
                            aria-label={`Eliminar ${name}`} disabled={deletingId === slot.id}
                            onClick={() => handleDelete(slot)}>
                            Eliminar
                          </button>
                        </div>
                      </li>
                    );
                  })}
                </ul>
              )}
            </section>
          </div>
        </div>
      </ListState>
    </>
  );
}
