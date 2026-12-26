import React, { useState, useEffect } from 'react';
import { adminApi } from '../api/services';
import { useNotifications } from '../context/NotificationContext';
import {
  ShieldAlert,
  Users,
  CheckCircle2,
  XCircle,
  BarChart3,
  Utensils,
  Leaf,
  Building2,
  Truck
} from 'lucide-react';

export const AdminDashboard = () => {
  const { addToast } = useNotifications();
  const [analytics, setAnalytics] = useState(null);
  const [users, setUsers] = useState([]);
  const [roleFilter, setRoleFilter] = useState('');
  const [loading, setLoading] = useState(true);

  const fetchData = async () => {
    try {
      const [anData, uData] = await Promise.all([
        adminApi.getAnalytics(),
        adminApi.getUsers(roleFilter ? { role: roleFilter } : {}),
      ]);
      setAnalytics(anData);
      setUsers(uData);
    } catch (err) {
      addToast('Failed to load admin data', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [roleFilter]);

  const handleVerifyNgo = async (userId, approve) => {
    try {
      await adminApi.verifyUser(userId, approve);
      addToast(`NGO ${approve ? 'verified' : 'verification revoked'} successfully!`, 'success');
      fetchData();
    } catch (err) {
      addToast('Failed to update verification', 'error');
    }
  };

  if (loading) {
    return <p style={{ textAlign: 'center', padding: '4rem' }}>Loading platform administration data...</p>;
  }

  const imp = analytics?.impact || {};
  const statusCounts = analytics?.donationsByStatus || {};

  return (
    <div className="container" style={{ padding: '2.5rem 1.25rem' }}>
      {/* Header */}
      <div style={{ marginBottom: '2rem' }}>
        <span className="badge badge-CANCELLED" style={{ marginBottom: 6 }}>
          Platform Governance
        </span>
        <h2 style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--gray-900)' }}>
          Admin Management & Analytics
        </h2>
        <p style={{ color: 'var(--gray-600)', fontSize: '0.9rem' }}>
          Oversight of non-profit verifications, active ecosystem stakeholders, and environmental impact counters.
        </p>
      </div>

      {/* Analytics Counter Grid */}
      <div className="grid grid-cols-4" style={{ marginBottom: '2.5rem' }}>
        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, color: 'var(--primary)' }}>
            <Utensils size={20} />
            <span style={{ fontSize: '0.85rem', fontWeight: 700 }}>Total Meals Saved</span>
          </div>
          <p style={{ fontSize: '2rem', fontWeight: 800, marginTop: 8 }}>
            {(imp.totalMealsSaved || 0).toLocaleString()}
          </p>
          <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
            {(imp.totalKgSaved || 0).toLocaleString()} kg food diverted
          </span>
        </div>

        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, color: '#f59e0b' }}>
            <Leaf size={20} />
            <span style={{ fontSize: '0.85rem', fontWeight: 700 }}>CO2e Avoided</span>
          </div>
          <p style={{ fontSize: '2rem', fontWeight: 800, marginTop: 8 }}>
            {(imp.co2AvoidedKg || 0).toLocaleString()} kg
          </p>
          <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
            Environmental greenhouse offset
          </span>
        </div>

        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, color: '#6366f1' }}>
            <Users size={20} />
            <span style={{ fontSize: '0.85rem', fontWeight: 700 }}>Total Users</span>
          </div>
          <p style={{ fontSize: '2rem', fontWeight: 800, marginTop: 8 }}>
            {analytics?.totalUsers || 0}
          </p>
          <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
            {analytics?.totalDonors} Donors • {analytics?.totalReceivers} NGOs • {analytics?.totalVolunteers} Volunteers
          </span>
        </div>

        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, color: '#ef4444' }}>
            <ShieldAlert size={20} />
            <span style={{ fontSize: '0.85rem', fontWeight: 700 }}>Pending NGOs</span>
          </div>
          <p style={{ fontSize: '2rem', fontWeight: 800, marginTop: 8, color: analytics?.pendingNgoVerifications > 0 ? '#b91c1c' : 'inherit' }}>
            {analytics?.pendingNgoVerifications || 0}
          </p>
          <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
            Awaiting credential verification
          </span>
        </div>
      </div>

      {/* Donation Status Breakdown Chart */}
      <div className="card" style={{ padding: '1.5rem', marginBottom: '2.5rem' }}>
        <h3 style={{ fontSize: '1.15rem', fontWeight: 800, marginBottom: '1.25rem', display: 'flex', alignItems: 'center', gap: 8 }}>
          <BarChart3 size={18} color="var(--primary)" />
          Donation Status Distribution
        </h3>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(130px, 1fr))', gap: '1rem' }}>
          {Object.entries(statusCounts).map(([status, count]) => (
            <div key={status} style={{ backgroundColor: 'var(--gray-50)', padding: '1rem', borderRadius: 'var(--radius-md)', textAlign: 'center' }}>
              <span className={`badge badge-${status}`} style={{ marginBottom: 6 }}>
                {status}
              </span>
              <p style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--gray-900)' }}>{count}</p>
            </div>
          ))}
        </div>
      </div>

      {/* User Management & NGO Verification Queue */}
      <div className="card" style={{ padding: '1.5rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: 10 }}>
          <div>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800 }}>Registered Users & NGO Verification</h3>
            <p style={{ fontSize: '0.85rem', color: 'var(--gray-500)' }}>
              Approve or revoke verification status for non-profit organizations.
            </p>
          </div>

          <div style={{ display: 'flex', gap: '0.5rem' }}>
            {['', 'ROLE_RECEIVER', 'ROLE_DONOR', 'ROLE_VOLUNTEER'].map((r) => (
              <button
                key={r}
                onClick={() => setRoleFilter(r)}
                className={`btn btn-sm ${roleFilter === r ? 'btn-primary' : 'btn-outline'}`}
              >
                {r === '' ? 'All Roles' : r.replace('ROLE_', '')}
              </button>
            ))}
          </div>
        </div>

        <div style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.875rem' }}>
            <thead>
              <tr style={{ borderBottom: '2px solid var(--gray-200)', color: 'var(--gray-600)' }}>
                <th style={{ padding: '0.75rem 0.5rem' }}>User / Org</th>
                <th style={{ padding: '0.75rem 0.5rem' }}>Email & Phone</th>
                <th style={{ padding: '0.75rem 0.5rem' }}>Role</th>
                <th style={{ padding: '0.75rem 0.5rem' }}>Location</th>
                <th style={{ padding: '0.75rem 0.5rem' }}>Verification</th>
                <th style={{ padding: '0.75rem 0.5rem', textAlign: 'right' }}>Action</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id} style={{ borderBottom: '1px solid var(--gray-100)' }}>
                  <td style={{ padding: '0.75rem 0.5rem' }}>
                    <p style={{ fontWeight: 700, color: 'var(--gray-900)' }}>{u.fullName}</p>
                    <p style={{ fontSize: '0.775rem', color: 'var(--gray-500)' }}>{u.organizationName || 'Individual'}</p>
                  </td>
                  <td style={{ padding: '0.75rem 0.5rem' }}>
                    <p>{u.email}</p>
                    <p style={{ fontSize: '0.775rem', color: 'var(--gray-500)' }}>{u.phone || 'N/A'}</p>
                  </td>
                  <td style={{ padding: '0.75rem 0.5rem' }}>
                    <span className="badge badge-CANCELLED">
                      {u.role.replace('ROLE_', '')}
                    </span>
                  </td>
                  <td style={{ padding: '0.75rem 0.5rem', fontSize: '0.8rem', color: 'var(--gray-600)', maxWidth: 200 }}>
                    {u.address}
                  </td>
                  <td style={{ padding: '0.75rem 0.5rem' }}>
                    {u.verified ? (
                      <span className="badge badge-AVAILABLE" style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                        <CheckCircle2 size={12} /> Verified
                      </span>
                    ) : (
                      <span className="badge badge-REQUESTED" style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                        <ShieldAlert size={12} /> Pending
                      </span>
                    )}
                  </td>
                  <td style={{ padding: '0.75rem 0.5rem', textAlign: 'right' }}>
                    {u.role === 'ROLE_RECEIVER' && (
                      u.verified ? (
                        <button
                          onClick={() => handleVerifyNgo(u.id, false)}
                          className="btn btn-outline btn-sm"
                          style={{ color: '#b91c1c' }}
                        >
                          Revoke
                        </button>
                      ) : (
                        <button
                          onClick={() => handleVerifyNgo(u.id, true)}
                          className="btn btn-primary btn-sm"
                        >
                          <CheckCircle2 size={14} /> Verify NGO
                        </button>
                      )
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
