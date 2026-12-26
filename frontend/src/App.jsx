import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { Navbar } from './components/Navbar';
import { ProtectedRoute } from './components/ProtectedRoute';

import { Home } from './pages/Home';
import { Login } from './pages/Login';
import { Register } from './pages/Register';
import { DonorDashboard } from './pages/DonorDashboard';
import { NgoDashboard } from './pages/NgoDashboard';
import { VolunteerDashboard } from './pages/VolunteerDashboard';
import { AdminDashboard } from './pages/AdminDashboard';
import { ImpactReport } from './pages/ImpactReport';

function App() {
  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      <Navbar />
      <main style={{ flex: 1 }}>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/impact" element={<ImpactReport />} />

          {/* Role Protected Routes */}
          <Route
            path="/donor"
            element={
              <ProtectedRoute allowedRoles={['ROLE_DONOR', 'ROLE_ADMIN']}>
                <DonorDashboard />
              </ProtectedRoute>
            }
          />

          <Route
            path="/receiver"
            element={
              <ProtectedRoute allowedRoles={['ROLE_RECEIVER', 'ROLE_ADMIN']}>
                <NgoDashboard />
              </ProtectedRoute>
            }
          />

          <Route
            path="/volunteer"
            element={
              <ProtectedRoute allowedRoles={['ROLE_VOLUNTEER', 'ROLE_ADMIN']}>
                <VolunteerDashboard />
              </ProtectedRoute>
            }
          />

          <Route
            path="/admin"
            element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <AdminDashboard />
              </ProtectedRoute>
            }
          />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>

      {/* Footer */}
      <footer style={{
        backgroundColor: 'var(--gray-900)',
        color: 'var(--gray-400)',
        padding: '2.5rem 0',
        borderTop: '1px solid var(--gray-800)',
        fontSize: '0.85rem',
        marginTop: 'auto'
      }}>
        <div className="container" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
          <p>© 2026 FoodShare • Intelligent Web-Based Food Redistribution Framework</p>
          <div style={{ display: 'flex', gap: '1.25rem' }}>
            <span>Java 17 + Spring Boot 3</span>
            <span>React + Leaflet Maps</span>
            <span>Zero Food Waste Mission</span>
          </div>
        </div>
      </footer>
    </div>
  );
}

export default App;
