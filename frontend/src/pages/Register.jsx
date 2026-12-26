import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';
import { HeartHandshake, UserPlus, MapPin } from 'lucide-react';

export const Register = () => {
  const [formData, setFormData] = useState({
    email: '',
    password: '',
    fullName: '',
    role: 'ROLE_DONOR',
    phone: '',
    organizationName: '',
    address: '100 MG Road, Bengaluru',
    latitude: 12.9716,
    longitude: 77.5946,
    capacityKg: 50.0,
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { register } = useAuth();
  const { addToast } = useNotifications();
  const navigate = useNavigate();

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: (name === 'latitude' || name === 'longitude' || name === 'capacityKg') ? parseFloat(value) : value,
    }));
  };

  const handlePresetLocation = (name, lat, lng, addr) => {
    setFormData((prev) => ({
      ...prev,
      address: addr,
      latitude: lat,
      longitude: lng,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const user = await register(formData);
      addToast(`Account created for ${user.fullName}!`, 'success');
      if (user.role === 'ROLE_DONOR') navigate('/donor');
      else if (user.role === 'ROLE_RECEIVER') navigate('/receiver');
      else if (user.role === 'ROLE_VOLUNTEER') navigate('/volunteer');
      else navigate('/');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Please check inputs.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container" style={{ maxWidth: 560, padding: '3rem 1.25rem' }}>
      <div className="card" style={{ padding: '2.5rem' }}>
        <div style={{ textAlign: 'center', marginBottom: '1.75rem' }}>
          <div className="logo-badge" style={{ margin: '0 auto 1rem auto', width: 48, height: 48 }}>
            <HeartHandshake size={28} />
          </div>
          <h2 style={{ fontSize: '1.75rem', fontWeight: 800, color: 'var(--gray-900)' }}>Create an Account</h2>
          <p style={{ color: 'var(--gray-500)', fontSize: '0.9rem', marginTop: 4 }}>
            Join the Intelligent Food Redistribution Framework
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

        <form onSubmit={handleSubmit}>
          {/* Role Picker */}
          <div className="form-group">
            <label className="form-label">I want to participate as:</label>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '0.5rem' }}>
              {[
                { role: 'ROLE_DONOR', label: 'Food Donor' },
                { role: 'ROLE_RECEIVER', label: 'NGO Receiver' },
                { role: 'ROLE_VOLUNTEER', label: 'Volunteer' },
              ].map((r) => (
                <button
                  type="button"
                  key={r.role}
                  onClick={() => setFormData({ ...formData, role: r.role })}
                  className={`btn btn-sm ${formData.role === r.role ? 'btn-primary' : 'btn-outline'}`}
                  style={{ width: '100%' }}
                >
                  {r.label}
                </button>
              ))}
            </div>
          </div>

          <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
            <div className="form-group">
              <label className="form-label">Full Name</label>
              <input
                type="text"
                name="fullName"
                className="form-input"
                value={formData.fullName}
                onChange={handleChange}
                placeholder="e.g. John Doe"
                required
              />
            </div>
            <div className="form-group">
              <label className="form-label">Organization Name</label>
              <input
                type="text"
                name="organizationName"
                className="form-input"
                value={formData.organizationName}
                onChange={handleChange}
                placeholder={formData.role === 'ROLE_DONOR' ? 'Hotel / Restaurant' : 'Charity / NGO'}
              />
            </div>
          </div>

          <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
            <div className="form-group">
              <label className="form-label">Email Address</label>
              <input
                type="email"
                name="email"
                className="form-input"
                value={formData.email}
                onChange={handleChange}
                placeholder="user@example.com"
                required
              />
            </div>
            <div className="form-group">
              <label className="form-label">Password (min 6 chars)</label>
              <input
                type="password"
                name="password"
                className="form-input"
                value={formData.password}
                onChange={handleChange}
                placeholder="••••••••"
                required
                minLength={6}
              />
            </div>
          </div>

          <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
            <div className="form-group">
              <label className="form-label">Phone Number</label>
              <input
                type="tel"
                name="phone"
                className="form-input"
                value={formData.phone}
                onChange={handleChange}
                placeholder="+91-9876543210"
                required
              />
            </div>
            {formData.role === 'ROLE_RECEIVER' && (
              <div className="form-group">
                <label className="form-label">Intake Capacity (kg)</label>
                <input
                  type="number"
                  name="capacityKg"
                  className="form-input"
                  value={formData.capacityKg}
                  onChange={handleChange}
                  min={5}
                  max={1000}
                  required
                />
              </div>
            )}
          </div>

          <div className="form-group">
            <label className="form-label">Address</label>
            <input
              type="text"
              name="address"
              className="form-input"
              value={formData.address}
              onChange={handleChange}
              placeholder="Physical street address"
              required
            />
          </div>

          {/* Quick presets for GPS coordinates */}
          <div className="form-group">
            <label className="form-label" style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span>Map Coordinates (Latitude, Longitude)</span>
              <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>Quick City Center Presets:</span>
            </label>
            <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.5rem', flexWrap: 'wrap' }}>
              <button
                type="button"
                onClick={() => handlePresetLocation('MG Road', 12.9716, 77.5946, 'MG Road, Bengaluru')}
                className="btn btn-secondary btn-sm"
              >
                <MapPin size={12} /> Central (MG Road)
              </button>
              <button
                type="button"
                onClick={() => handlePresetLocation('Koramangala', 12.9352, 77.6245, 'Koramangala 5th Block, Bengaluru')}
                className="btn btn-secondary btn-sm"
              >
                <MapPin size={12} /> Koramangala
              </button>
              <button
                type="button"
                onClick={() => handlePresetLocation('Indiranagar', 12.9784, 77.6408, '100ft Road, Indiranagar, Bengaluru')}
                className="btn btn-secondary btn-sm"
              >
                <MapPin size={12} /> Indiranagar
              </button>
            </div>
            <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
              <input
                type="number"
                step="0.0001"
                name="latitude"
                className="form-input"
                value={formData.latitude}
                onChange={handleChange}
                placeholder="Latitude"
                required
              />
              <input
                type="number"
                step="0.0001"
                name="longitude"
                className="form-input"
                value={formData.longitude}
                onChange={handleChange}
                placeholder="Longitude"
                required
              />
            </div>
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            disabled={loading}
            style={{ width: '100%', marginTop: '1rem' }}
          >
            {loading ? 'Creating Account...' : (
              <>
                <UserPlus size={18} /> Complete Registration
              </>
            )}
          </button>
        </form>

        <p style={{ textAlign: 'center', marginTop: '1.5rem', fontSize: '0.85rem', color: 'var(--gray-600)' }}>
          Already registered?{' '}
          <Link to="/login" style={{ color: 'var(--primary)', fontWeight: 700, textDecoration: 'none' }}>
            Sign In here
          </Link>
        </p>
      </div>
    </div>
  );
};
