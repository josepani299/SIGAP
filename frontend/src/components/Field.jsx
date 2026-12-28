import { useId } from 'react';

// Campo con etiqueta, ayuda y error asociados para lectores de pantalla
export default function Field({ label, error, hint, as: Control = 'input', ...props }) {
  const id = useId();
  const messageId = `${id}-message`;
  const message = error ?? hint;
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <Control id={id} aria-invalid={error ? true : undefined}
        aria-describedby={message ? messageId : undefined} {...props} />
      {message && <span id={messageId} className={error ? 'field-error' : 'field-hint'}>{message}</span>}
    </div>
  );
}
