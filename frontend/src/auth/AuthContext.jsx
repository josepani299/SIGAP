import { createContext, useContext, useEffect, useMemo, useState } from 'react';

import { clearSession, getSession, saveSession, SESSION_EXPIRED } from '../services/session.js';

const AuthContext = createContext(null);

export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(getSession);

  useEffect(() => {
    const onExpired = () => setSession(null);
    window.addEventListener(SESSION_EXPIRED, onExpired);
    return () => window.removeEventListener(SESSION_EXPIRED, onExpired);
  }, []);

  const value = useMemo(() => ({
    session,
    // HU-002: llamar con { token, name, role } cuando el backend valide las credenciales
    login(newSession) {
      saveSession(newSession);
      setSession(newSession);
    },
    logout() {
      clearSession();
      setSession(null);
    },
  }), [session]);

  return <AuthContext value={value}>{children}</AuthContext>;
}
