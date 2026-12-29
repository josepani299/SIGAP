import { useState } from 'react';

import Field from '../../components/Field.jsx';
import ListState from '../../components/ListState.jsx';
import Message from '../../components/Message.jsx';
import useList from '../../components/useList.js';
import { createTeacher, deactivateTeacher, getTeachers, updateTeacher } from '../../services/teacherService.js';
import DeactivateDialog from './DeactivateDialog.jsx';
import TeacherForm from './TeacherForm.jsx';

// Para buscar sin distinguir mayúsculas ni tildes
const normalize = (text) => text.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();

const fullName = (teacher) => `${teacher.lastName}, ${teacher.firstName}`;

export default function TeachersPage() {
  const list = useList(getTeachers);
  const [search, setSearch] = useState('');
  const [showInactive, setShowInactive] = useState(false);
  const [editing, setEditing] = useState(null);
  const [deactivating, setDeactivating] = useState(null);
  const [message, setMessage] = useState(null);
  // Cambia después de cada alta para vaciar el formulario
  const [formVersion, setFormVersion] = useState(0);

  const teachers = list.items ?? [];
  const activeCount = teachers.filter((teacher) => teacher.active).length;
  const words = normalize(search).split(/\s+/).filter(Boolean);
  const visible = teachers.filter((teacher) => {
    const text = normalize(`${teacher.firstName} ${teacher.lastName} ${teacher.email}`);
    return (showInactive || teacher.active) && words.every((word) => text.includes(word));
  });

  async function handleSave(data) {
    setMessage(null);
    if (editing) await updateTeacher(editing.id, data);
    else await createTeacher(data);
    setMessage({ text: editing ? 'Cambios guardados.' : 'Profesor registrado.' });
    setEditing(null);
    setFormVersion((version) => version + 1);
    await list.reload();
  }

  async function handleDeactivate() {
    await deactivateTeacher(deactivating.id);
    setMessage({ text: `Se dio de baja a ${deactivating.firstName} ${deactivating.lastName}.` });
    if (editing?.id === deactivating.id) setEditing(null);
    setDeactivating(null);
    await list.reload();
  }

  return (
    <>
      <div className="page-heading">
        <h1>Profesores</h1>
        <p>
          {list.items && `${activeCount} ${activeCount === 1 ? 'activo' : 'activos'}. `}
          Al dar de baja a un profesor se conserva su historial.
        </p>
      </div>
      <div className="columns">
        <section className="card card-main" aria-label="Listado de profesores">
          <div className="filters">
            <Field label="Buscar por nombre o email" type="search" value={search}
              onChange={(event) => setSearch(event.target.value)} />
            <label className="checkbox">
              <input type="checkbox" checked={showInactive}
                onChange={(event) => setShowInactive(event.target.checked)} />
              Mostrar dados de baja
            </label>
          </div>
          <Message message={message} />
          <ListState list={list}>
            {visible.length === 0 ? (
              <p className="list-state">
                {words.length > 0 ? 'Ningún profesor coincide con la búsqueda.' : 'No hay profesores para mostrar.'}
              </p>
            ) : (
              <table className="teachers">
                <thead>
                  <tr>
                    <th scope="col">Profesor</th>
                    <th scope="col">Teléfono</th>
                    <th scope="col">Estado</th>
                    <th scope="col"><span className="visually-hidden">Acciones</span></th>
                  </tr>
                </thead>
                <tbody>
                  {visible.map((teacher) => (
                    <tr key={teacher.id}>
                      <th scope="row">{fullName(teacher)}<span className="teacher-email">{teacher.email}</span></th>
                      <td>{teacher.phone ?? <span className="muted">Sin teléfono</span>}</td>
                      <td>
                        <span className={teacher.active ? 'badge' : 'badge badge-inactive'}>
                          {teacher.active ? 'Activo' : 'De baja'}
                        </span>
                      </td>
                      <td>
                        {teacher.active && (
                          <div className="row-actions">
                            <button type="button" className="button button-secondary button-small"
                              aria-label={`Editar a ${fullName(teacher)}`} onClick={() => setEditing(teacher)}>
                              Editar
                            </button>
                            <button type="button" className="button button-secondary button-small"
                              aria-label={`Dar de baja a ${fullName(teacher)}`}
                              onClick={() => setDeactivating(teacher)}>
                              Dar de baja
                            </button>
                          </div>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </ListState>
        </section>
        <TeacherForm key={editing ? `edit-${editing.id}` : `new-${formVersion}`} teacher={editing}
          onSave={handleSave} onCancel={() => setEditing(null)} />
      </div>
      {deactivating && (
        <DeactivateDialog teacher={deactivating} onConfirm={handleDeactivate}
          onClose={() => setDeactivating(null)} />
      )}
    </>
  );
}
