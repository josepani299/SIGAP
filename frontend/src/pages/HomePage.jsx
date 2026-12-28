import { Navigate } from 'react-router';

import { useAuth } from '../auth/AuthContext.jsx';

const HOME = { ADMIN: '/profesores', PROFESOR: '/disponibilidad' };

export default function HomePage() {
  const { session } = useAuth();
  const home = HOME[session.role];
  if (home) return <Navigate to={home} replace />;
  return <div className="page-heading"><h1>Todavía no hay pantallas para tu rol</h1></div>;
}
