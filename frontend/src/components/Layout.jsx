import { NavLink, Outlet } from 'react-router';

import { useAuth } from '../auth/AuthContext.jsx';
import Logo from './Logo.jsx';

// Cada historia agrega acá el enlace a su pantalla
const LINKS = {
  ADMIN: [{ to: '/profesores', text: 'Profesores' }],
  PROFESOR: [{ to: '/disponibilidad', text: 'Disponibilidad' }],
};
const ROLE_NAMES = { ADMIN: 'Administrador', PROFESOR: 'Profesor', ALUMNO: 'Alumno' };

export default function Layout() {
  const { session, logout } = useAuth();
  return (
    <>
      <header className="topbar">
        <div className="topbar-content">
          <Logo />
          <nav aria-label="Principal">
            {(LINKS[session.role] ?? []).map(({ to, text }) => <NavLink key={to} to={to}>{text}</NavLink>)}
          </nav>
          <div className="topbar-user">
            <span>{session.name} <span className="topbar-role">· {ROLE_NAMES[session.role]}</span></span>
            <button type="button" className="topbar-logout" onClick={logout}>Salir</button>
          </div>
        </div>
      </header>
      <main><Outlet /></main>
    </>
  );
}
