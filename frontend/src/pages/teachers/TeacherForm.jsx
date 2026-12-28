import { useState } from 'react';

import Field from '../../components/Field.jsx';
import Message from '../../components/Message.jsx';

const EMAIL = /^[^\s@]+@[^\s@]+$/;

function validate(values, isNew) {
  const errors = {};
  if (!values.firstName.trim()) errors.firstName = 'El nombre es obligatorio';
  if (!values.lastName.trim()) errors.lastName = 'El apellido es obligatorio';
  if (!values.email.trim()) errors.email = 'El email es obligatorio';
  else if (!EMAIL.test(values.email.trim())) errors.email = 'El email no tiene un formato válido';
  if (isNew && values.password.length < 8) {
    errors.password = 'La contraseña debe tener al menos 8 caracteres';
  }
  return errors;
}

// Alta (sin teacher) o modificación. onSave recibe los datos y puede lanzar un ApiError
export default function TeacherForm({ teacher, onSave, onCancel }) {
  const isNew = !teacher;
  const [values, setValues] = useState({
    firstName: teacher?.firstName ?? '',
    lastName: teacher?.lastName ?? '',
    email: teacher?.email ?? '',
    phone: teacher?.phone ?? '',
    ...(isNew && { password: '' }),
  });
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState(null);
  const [saving, setSaving] = useState(false);

  const field = (name) => ({
    name,
    value: values[name],
    error: errors[name],
    onChange: (event) => {
      setValues({ ...values, [name]: event.target.value });
      setErrors({ ...errors, [name]: undefined });
    },
  });

  async function handleSubmit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const found = validate(values, isNew);
    setErrors(found);
    setMessage(null);
    const [firstInvalid] = Object.keys(found);
    if (firstInvalid) {
      form.elements[firstInvalid].focus();
      return;
    }
    setSaving(true);
    try {
      await onSave({ ...values, email: values.email.trim(), phone: values.phone.trim() || null });
    } catch (error) {
      setErrors(error.fields ?? {});
      setMessage({ text: error.message, error: true });
      setSaving(false);
    }
  }

  return (
    <form className="card card-side form" onSubmit={handleSubmit} noValidate>
      <h2>{isNew ? 'Nuevo profesor' : 'Editar profesor'}</h2>
      <Field label="Nombre" maxLength={255} autoFocus={!isNew} {...field('firstName')} />
      <Field label="Apellido" maxLength={255} {...field('lastName')} />
      <Field label="Email" type="email" maxLength={255} {...field('email')} />
      <Field label="Teléfono (opcional)" type="tel" maxLength={30} {...field('phone')} />
      {isNew && (
        <Field label="Contraseña inicial" type="password" autoComplete="new-password"
          hint="Al menos 8 caracteres." {...field('password')} />
      )}
      <button type="submit" className="button" disabled={saving}>
        {isNew ? 'Registrar profesor' : 'Guardar cambios'}
      </button>
      {!isNew && (
        <button type="button" className="button button-secondary" onClick={onCancel}>Cancelar</button>
      )}
      <Message message={message} />
    </form>
  );
}
