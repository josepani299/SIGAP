import { Navigate, Route, Routes } from 'react-router';

import RequireRole from './auth/RequireRole.jsx';
import Layout from './components/Layout.jsx';
import HomePage from './pages/HomePage.jsx';
import LoginPage from './pages/LoginPage.jsx';
import AvailabilityPage from './pages/availability/AvailabilityPage.jsx';
import TeachersPage from './pages/teachers/TeachersPage.jsx';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RequireRole />}>
        <Route element={<Layout />}>
          <Route index element={<HomePage />} />
          <Route element={<RequireRole role="ADMIN" />}>
            <Route path="/profesores" element={<TeachersPage />} />
          </Route>
          <Route element={<RequireRole role="PROFESOR" />}>
            <Route path="/disponibilidad" element={<AvailabilityPage />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
