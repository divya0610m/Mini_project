import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';
import {
  HeartHandshake,
  Bell,
  LogOut,
  User,
  ShieldCheck,
  Truck,
  Building2,
  BarChart3,
  CheckCheck
} from 'lucide-react';

export const Navbar = () => {
  const { user, logout, isDonor, isReceiver, isVolunteer, isAdmin } = useAuth();
  const { notifications, unreadCount, markAsRead, markAllAsRead } = useNotifications();
  const [showNotifications, setShowNotifications] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const roleBadge = () => {
    if (isAdmin) return <span className="badge badge-CANCELLED">Admin</span>;
    if (isDonor) return <span className="badge badge-AVAILABLE">Donor</span>;
    if (isReceiver) return <span className="badge badge-ACCEPTED">NGO</span>;
    if (isVolunteer) return <span className="badge badge-PICKED_UP">Volunteer</span>;
    return null;
  };

  return (
    <nav className="navbar">
      <div className="container nav-container">
        {/* Brand Logo */}
        <Link to="/" className="logo">
          <div className="logo-badge">
            <HeartHandshake size={22} />
          </div>
          <div>
            <span>FoodShare</span>
            <span style={{ fontSize: '0.75rem', fontWeight: 500, color: 'var(--gray-500)', display: 'block', marginTop: '-4px' }}>
              Intelligent Redistribution
            </span>
          </div>
        </Link>

        {/* Navigation Links */}
        <div className="nav-links">
          <Link to="/" className="nav-link">Home</Link>
          <Link to="/impact" className="nav-link">Impact Report</Link>

          {isDonor && (
            <Link to="/donor" className="nav-link">
              <Building2 size={16} style={{ display: 'inline', marginRight: 4, verticalAlign: 'text-bottom' }} />
              Donor Dashboard
            </Link>
          )}

          {isReceiver && (
            <Link to="/receiver" className="nav-link">
              <ShieldCheck size={16} style={{ display: 'inline', marginRight: 4, verticalAlign: 'text-bottom' }} />
              NGO Portal & Map
            </Link>
          )}

          {isVolunteer && (
            <Link to="/volunteer" className="nav-link">
              <Truck size={16} style={{ display: 'inline', marginRight: 4, verticalAlign: 'text-bottom' }} />
              Volunteer Tasks
            </Link>
          )}

          {isAdmin && (
            <Link to="/admin" className="nav-link">
              <BarChart3 size={16} style={{ display: 'inline', marginRight: 4, verticalAlign: 'text-bottom' }} />
              Admin Portal
            </Link>
          )}
        </div>

        {/* User / Auth Actions */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          {user ? (
            <>
              {/* Notification Bell */}
              <div style={{ position: 'relative' }}>
                <button
                  onClick={() => setShowNotifications(!showNotifications)}
                  style={{
                    background: 'var(--gray-100)',
                    border: 'none',
                    borderRadius: '50%',
                    width: 40,
                    height: 40,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    cursor: 'pointer',
                    position: 'relative'
                  }}
                >
                  <Bell size={18} color="var(--gray-700)" />
                  {unreadCount > 0 && (
                    <span
                      style={{
                        position: 'absolute',
                        top: -2,
                        right: -2,
                        backgroundColor: 'var(--danger)',
                        color: 'white',
                        fontSize: '0.7rem',
                        fontWeight: 700,
                        width: 18,
                        height: 18,
                        borderRadius: '50%',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center'
                      }}
                    >
                      {unreadCount}
                    </span>
                  )}
                </button>

                {/* Notifications Dropdown */}
                {showNotifications && (
                  <div
                    style={{
                      position: 'absolute',
                      right: 0,
                      top: 48,
                      width: 340,
                      backgroundColor: 'white',
                      borderRadius: 'var(--radius-lg)',
                      boxShadow: 'var(--shadow-xl)',
                      border: '1px solid var(--gray-200)',
                      zIndex: 2000,
                      overflow: 'hidden'
                    }}
                  >
                    <div style={{ padding: '0.85rem 1rem', borderBottom: '1px solid var(--gray-200)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <span style={{ fontWeight: 700, fontSize: '0.9rem' }}>Notifications</span>
                      {unreadCount > 0 && (
                        <button
                          onClick={markAllAsRead}
                          style={{ background: 'none', border: 'none', color: 'var(--primary)', fontSize: '0.75rem', fontWeight: 600, cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 4 }}
                        >
                          <CheckCheck size={14} /> Mark all read
                        </button>
                      )}
                    </div>
                    <div style={{ maxHeight: 320, overflowY: 'auto' }}>
                      {notifications.length === 0 ? (
                        <p style={{ padding: '1.5rem', textAlign: 'center', color: 'var(--gray-400)', fontSize: '0.85rem' }}>
                          No notifications yet
                        </p>
                      ) : (
                        notifications.slice(0, 10).map((n) => (
                          <div
                            key={n.id}
                            onClick={() => markAsRead(n.id)}
                            style={{
                              padding: '0.75rem 1rem',
                              borderBottom: '1px solid var(--gray-100)',
                              backgroundColor: n.read ? 'white' : '#f0fdf4',
                              cursor: 'pointer'
                            }}
                          >
                            <p style={{ fontWeight: 600, fontSize: '0.85rem', color: 'var(--gray-800)' }}>{n.title}</p>
                            <p style={{ fontSize: '0.775rem', color: 'var(--gray-600)', marginTop: 2 }}>{n.message}</p>
                            <span style={{ fontSize: '0.7rem', color: 'var(--gray-400)', marginTop: 4, display: 'block' }}>
                              {new Date(n.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                            </span>
                          </div>
                        ))
                      )}
                    </div>
                  </div>
                )}
              </div>

              {/* User Pill */}
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <div style={{ textAlign: 'right', display: 'none', md: 'block' }}>
                  <p style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--gray-800)', lineHeight: 1.2 }}>
                    {user.fullName}
                  </p>
                  <p style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
                    {user.organizationName || user.email}
                  </p>
                </div>
                {roleBadge()}
              </div>

              {/* Logout Button */}
              <button onClick={handleLogout} className="btn btn-secondary btn-sm" title="Log Out">
                <LogOut size={16} />
              </button>
            </>
          ) : (
            <div style={{ display: 'flex', gap: '0.75rem' }}>
              <Link to="/login" className="btn btn-outline btn-sm">Log In</Link>
              <Link to="/register" className="btn btn-primary btn-sm">Get Started</Link>
            </div>
          )}
        </div>
      </div>
    </nav>
  );
};
