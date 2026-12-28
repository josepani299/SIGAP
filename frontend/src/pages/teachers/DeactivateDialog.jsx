import { useEffect, useRef, useState } from 'react';

import Message from '../../components/Message.jsx';

export default function DeactivateDialog({ teacher, onConfirm, onClose }) {
  const ref = useRef(null);
  const [message, setMessage] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!ref.current.open) ref.current.showModal();
  }, []);

  async function handleConfirm() {
    setSaving(true);
    try {
      await onConfirm();
    } catch (error) {
      setMessage({ text: error.message, error: true });
      setSaving(false);
    }
  }

  return (
    <dialog ref={ref} className="dialog" aria-labelledby="deactivate-title" onClose={onClose}>
      <h2 id="deactivate-title">¿Dar de baja a {teacher.firstName} {teacher.lastName}?</h2>
      <p>No va a estar disponible para nuevas reservas. Su historial se conserva.</p>
      <Message message={message} />
      <div className="actions">
        <button type="button" className="button button-secondary" onClick={onClose}>Cancelar</button>
        <button type="button" className="button button-danger" onClick={handleConfirm} disabled={saving}>
          Dar de baja
        </button>
      </div>
    </dialog>
  );
}
