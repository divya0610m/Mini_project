import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';
import { HeartHandshake, LogIn, Sparkles, Building2, ShieldCheck, Truck, ShieldAlert } from 'lucide-react';

export const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { login } = useAuth();
  const { addToast } = useNotifications();
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    if (e) e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const user = await login(email, password);
      addToast(`Welcome back, ${user.fullName}!`, 'success');
      // Redirect based on role
      if (user.role === 'ROLE_DONOR') navigate('/donor');
      else if (user.role === 'ROLE_RECEIVER') navigate('/receiver');
      else if (user.role === 'ROLE_VOLUNTEER') navigate('/volunteer');
      else if (user.role === 'ROLE_ADMIN') navigate('/admin');
      else navigate('/');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  const handleQuickLogin = (demoEmail, demoRole) => {
    setEmail(demoEmail);
    setPassword('Password123!');
    setLoading(true);
    login(demoEmail, 'Password123!')
      .then((user) => {
        addToast(`Logged in as ${demoRole}!`, 'success');
        if (user.role === 'ROLE_DONOR') navigate('/donor');
        else if (user.role === 'ROLE_RECEIVER') navigate('/receiver');
        else if (user.role === 'ROLE_VOLUNTEER') navigate('/volunteer');
        else if (user.role === 'ROLE_ADMIN') navigate('/admin');
        else navigate('/');
      })
      .catch((err) => {
        setError(err.response?.data?.message || 'Login failed');
      })
      .finally(() => setLoading(false));
  };

  return (
    <div className="container" style={{ maxWidth: 480, padding: '4rem 1.25rem' }}>
      <div className="card" style={{ padding: '2.5rem' }}>
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div className="logo-badge" style={{ margin: '0 auto 1rem auto', width: 48, height: 48 }}>
            <HeartHandshake size={28} />
          </div>
          <h2 style={{ fontSize: '1.75rem', fontWeight: 800, color: 'var(--gray-900)' }}>Sign In</h2>
          <p style={{ color: 'var(--gray-500)', fontSize: '0.9rem', marginTop: 4 }}>
            Access your FoodShare redistribution portal
          </p>
        </div>

        {error && (
          <div style={{
            backgroundColor: '#fee2e2',
            border: '1px solid #fca5a5',
            color: '#b91c1c',
            padding: '0.75rem 1rem',
            borderRadius: 'var(--radius-md)',
            fontSize: '0.875rem',
            marginBottom: '1.25rem'
          }}>
            {error}
          </div>
        )}

        <form onSubmit={handleLogin}>
          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input
              type="email"
              className="form-input"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="e.g. donor@demo.com"
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password</label>
            <input
              type="password"
              className="form-input"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              required
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            disabled={loading}
            style={{ width: '100%', marginTop: '0.5rem' }}
          >
            {loading ? 'Authenticating...' : (
              <>
                <LogIn size={18} /> Sign In
              </>
            )}
          </button>
        </form>

        {/* Quick Demo Personas */}
        <div style={{ marginTop: '2rem', borderTop: '1px solid var(--gray-200)', paddingTop: '1.5rem' }}>
          <p style={{ fontSize: '0.75rem', fontWeight: 700, color: 'var(--gray-400)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.75rem', textAlign: 'center' }}>
            <Sparkles size={12} style={{ display: 'inline', marginRight: 4 }} />
            One-Click Demo Personas
          </p>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.5rem' }}>
            <button
              type="button"
              onClick={() => handleQuickLogin('donor@demo.com', 'Surplus Donor')}
              className="btn btn-outline btn-sm"
              style={{ justifyContent: 'flex-start' }}
            >
              <Building2 size={15} color="var(--primary)" /> Donor
            </button>
            <button
              type="button"
              onClick={() => handleQuickLogin('ngo@demo.com', 'NGO Charity')}
              className="btn btn-outline btn-sm"
              style={{ justifyContent: 'flex-start' }}
            >
              <ShieldCheck size={15} color="#6366f1" /> NGO Receiver
            </button>
            <button
              type="button"
              onClick={() => handleQuickLogin('volunteer@demo.com', 'Volunteer')}
              className="btn btn-outline btn-sm"
              style={{ justifyContent: 'flex-start' }}
            >
              <Truck size={15} color="#f59e0b" /> Volunteer
            </button>
            <button
              type="button"
              onClick={() => handleQuickLogin('admin@demo.com', 'Administrator')}
              className="btn btn-outline btn-sm"
              style={{ justifyContent: 'flex-start' }}
            >
              <ShieldAlert size={15} color="#ef4444" /> Admin
            </button>
          </div>
        </div>

        <p style={{ textAlign: 'center', marginTop: '1.5rem', fontSize: '0.85rem', color: 'var(--gray-600)' }}>
          Don't have an account yet?{' '}
          <Link to="/register" style={{ color: 'var(--primary)', fontWeight: 700, textDecoration: 'none' }}>
            Register here
          </Link>
        </p>
      </div>
    </div>
  );
};
