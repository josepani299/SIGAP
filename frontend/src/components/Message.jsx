// Aviso del resultado de una acción: { text, error }
export default function Message({ message }) {
  return (
    <p role="status" className={message?.error ? 'message message-error' : 'message'}>{message?.text}</p>
  );
}
