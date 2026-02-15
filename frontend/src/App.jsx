import React from 'react';
import { Link, Navigate, Route, Routes } from 'react-router-dom';
import LoginPage from './pages/LoginPage';
import SignupPage from './pages/SignupPage';
import VolunteerDashboard from './pages/VolunteerDashboard';
import OrganizerDashboard from './pages/OrganizerDashboard';
import { useAuth } from './context/AuthContext';

export default function App() {
  const { role, logout } = useAuth();

  return (
    <div className="container">
      <header>
        <h1>Volunteer Management System</h1>
        <nav>
          <Link to="/login">Login</Link>
          <Link to="/signup">Signup</Link>
          {role && <button onClick={logout}>Logout</button>}
        </nav>
      </header>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/signup" element={<SignupPage />} />
        <Route path="/volunteer" element={role === 'VOLUNTEER' ? <VolunteerDashboard /> : <Navigate to="/login" />} />
        <Route path="/organizer" element={(role === 'ORGANIZER' || role === 'ADMIN') ? <OrganizerDashboard /> : <Navigate to="/login" />} />
        <Route path="*" element={<Navigate to="/login" />} />
      </Routes>
    </div>
  );
}
