// Estados de carga y error de un listado. Con datos, muestra el contenido
export default function ListState({ list, children }) {
  if (list.error) {
    return (
      <div role="alert" className="list-state">
        <p className="message message-error">{list.error}</p>
        <button type="button" className="button button-secondary" onClick={list.reload}>Reintentar</button>
      </div>
    );
  }
  if (!list.items) return <p className="list-state">Cargando…</p>;
  return children;
}
