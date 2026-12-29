import { Link, Navigate, Outlet } from 'react-router';

import { useAuth } from './AuthContext.jsx';

// Sin role, alcanza con haber iniciado sesión. El backend valida los permisos igual
export default function RequireRole({ role }) {
  const { session } = useAuth();
  if (!session) return <Navigate to="/login" replace />;
  if (role && session.role !== role) {
    return (
      <div className="page-heading">
        <h1>No tenés acceso a esta página</h1>
        <p><Link to="/">Volver al inicio</Link></p>
      </div>
    );
  }
  return <Outlet />;
}
