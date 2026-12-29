import { Navigate } from 'react-router';

import { useAuth } from '../auth/AuthContext.jsx';

// Provisoria: HU-002 la reemplaza por el formulario de inicio de sesión
export default function LoginPage() {
  const { session, login } = useAuth();
  if (session) return <Navigate to="/" replace />;
  return (
    <main>
      <div className="page-heading">
        <h1>Ingresar</h1>
        {import.meta.env.MODE === 'demo'
          ? <p>Demostración con datos de ejemplo. Elegí con qué rol entrar.</p>
          : <p>El inicio de sesión todavía no está disponible.</p>}
      </div>
      {import.meta.env.MODE === 'demo' && (
        <div className="actions">
          <button type="button" className="button"
            onClick={() => login({ token: 'demo', name: 'Administración', role: 'ADMIN' })}>
            Entrar como administrador
          </button>
          <button type="button" className="button button-secondary"
            onClick={() => login({ token: 'demo', name: 'Carla Benítez', role: 'PROFESOR' })}>
            Entrar como profesor
          </button>
        </div>
      )}
    </main>
  );
}
