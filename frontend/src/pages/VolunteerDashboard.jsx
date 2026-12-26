import React, { useState, useEffect } from 'react';
import { taskApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';
import {
  Truck,
  CheckCircle2,
  MapPin,
  Phone,
  Clock,
  PackageCheck,
  Send,
  Camera,
  Navigation
} from 'lucide-react';

export const VolunteerDashboard = () => {
  const { user } = useAuth();
  const { addToast } = useNotifications();

  const [availableTasks, setAvailableTasks] = useState([]);
  const [myTasks, setMyTasks] = useState([]);
  const [loading, setLoading] = useState(true);

  // Status update modal / form
  const [activeTaskToUpdate, setActiveTaskToUpdate] = useState(null);
  const [deliveryNotes, setDeliveryNotes] = useState('');
  const [proofImageUrl, setProofImageUrl] = useState('');
  const [updating, setUpdating] = useState(false);

  const fetchTasks = async () => {
    try {
      const [avail, mine] = await Promise.all([
        taskApi.getAvailable(),
        taskApi.getMy(),
      ]);
      setAvailableTasks(avail);
      setMyTasks(mine);
    } catch (err) {
      addToast('Failed to load volunteer tasks', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTasks();
  }, []);

  const handleClaimTask = async (donationId) => {
    try {
      await taskApi.claim(donationId);
      addToast('Task claimed! Please proceed to the donor pickup address.', 'success');
      fetchTasks();
    } catch (err) {
      addToast(err.response?.data?.message || 'Error claiming task', 'error');
    }
  };

  const handleMarkPickedUp = async (taskId) => {
    try {
      await taskApi.markPickedUp(taskId, {
        deliveryNotes: 'Picked up securely from donor in sanitized food containers.',
      });
      addToast('Status updated: Picked Up. Safe travels to the charity destination!', 'success');
      fetchTasks();
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to update pickup status', 'error');
    }
  };

  const handleMarkDelivered = async (e) => {
    e.preventDefault();
    setUpdating(true);
    try {
      await taskApi.markDelivered(activeTaskToUpdate.id, {
        deliveryNotes: deliveryNotes || 'Delivered safely and handed over to NGO shelter staff.',
        proofImageUrl: proofImageUrl || undefined,
      });
      addToast('Rescue Completed! Delivery verified successfully. Thank you for your service!', 'success');
      setActiveTaskToUpdate(null);
      setDeliveryNotes('');
      setProofImageUrl('');
      fetchTasks();
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to complete delivery', 'error');
    } finally {
      setUpdating(false);
    }
  };

  return (
    <div className="container" style={{ padding: '2.5rem 1.25rem' }}>
      {/* Header */}
      <div style={{ marginBottom: '2rem' }}>
        <span className="badge badge-PICKED_UP" style={{ marginBottom: 6 }}>
          Volunteer Task Center
        </span>
        <h2 style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--gray-900)' }}>
          Community Food Delivery & Logistics
        </h2>
        <p style={{ color: 'var(--gray-600)', fontSize: '0.9rem' }}>
          Connect surplus food to shelters before it expires. Claim pickups and complete verified drop-offs.
        </p>
      </div>

      {/* Active Tasks In Progress */}
      <div style={{ marginBottom: '3rem' }}>
        <h3 style={{ fontSize: '1.35rem', fontWeight: 800, marginBottom: '1.25rem', display: 'flex', alignItems: 'center', gap: 8 }}>
          <Truck size={20} color="var(--primary)" />
          Your Active Deliveries ({myTasks.filter(t => t.taskStatus !== 'DELIVERED').length})
        </h3>

        {myTasks.filter(t => t.taskStatus !== 'DELIVERED').length === 0 ? (
          <div className="card" style={{ padding: '2rem', textAlign: 'center', color: 'var(--gray-500)' }}>
            <p>You have no active deliveries in progress. Browse available pickups below to claim one!</p>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
            {myTasks.filter(t => t.taskStatus !== 'DELIVERED').map((task) => (
              <div key={task.id} className="card" style={{ borderLeft: '4px solid var(--primary)', padding: '1.5rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: 12 }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 6, flexWrap: 'wrap' }}>
                      <span className={`badge badge-${task.taskStatus}`}>{task.taskStatus}</span>
                      {task.donation?.spoilageRiskLevel && (
                        <span className="badge" style={{
                          backgroundColor: task.donation.spoilageRiskLevel === 'HIGH' ? '#fee2e2' : task.donation.spoilageRiskLevel === 'MODERATE' ? '#fef3c7' : '#dcfce7',
                          color: task.donation.spoilageRiskLevel === 'HIGH' ? '#b91c1c' : task.donation.spoilageRiskLevel === 'MODERATE' ? '#b45309' : '#15803d',
                          fontWeight: 700
                        }}>
                          {task.donation.spoilageRiskLevel === 'HIGH' ? '⚠️ High Spoilage Risk' : task.donation.spoilageRiskLevel === 'MODERATE' ? '⏳ Mod Risk' : ' Low Risk'}
                        </span>
                      )}
                      {task.donation?.dynamicPriorityScore && (
                        <span className="badge" style={{ backgroundColor: '#e0e7ff', color: '#3730a3', fontWeight: 700 }}>
                          Priority: {task.donation.dynamicPriorityScore}%
                        </span>
                      )}
                      <span style={{ fontSize: '0.8rem', color: 'var(--gray-500)' }}>
                        Claimed {new Date(task.assignedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </span>
                    </div>

                    <h4 style={{ fontSize: '1.25rem', fontWeight: 800, color: 'var(--gray-900)' }}>
                      {task.donationTitle}
                    </h4>

                    <div style={{ marginTop: 8, display: 'flex', flexDirection: 'column', gap: 4, fontSize: '0.85rem', color: 'var(--gray-700)' }}>
                      <span style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                        <MapPin size={16} color="var(--primary)" />
                        <strong>Pickup Address:</strong> {task.pickupAddress}
                      </span>
                      <span style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                        <Phone size={16} color="var(--gray-500)" />
                        <strong>Donor Contact:</strong> {task.contactPhone}
                      </span>
                      <span style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                        <PackageCheck size={16} color="#6366f1" />
                        <strong>Cargo Load:</strong> {task.quantityKg} kg
                      </span>
                    </div>
                  </div>

                  {/* State Action Buttons */}
                  <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
                    {task.taskStatus === 'ASSIGNED' && (
                      <button onClick={() => handleMarkPickedUp(task.id)} className="btn btn-primary">
                        <PackageCheck size={16} /> Confirm Food Picked Up
                      </button>
                    )}

                    {task.taskStatus === 'PICKED_UP' && (
                      <button onClick={() => setActiveTaskToUpdate(task)} className="btn btn-primary" style={{ backgroundColor: '#059669' }}>
                        <CheckCircle2 size={16} /> Complete Delivery Handover
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Available Accepted Pickups Waiting For Volunteers */}
      <div>
        <h3 style={{ fontSize: '1.35rem', fontWeight: 800, marginBottom: '1.25rem', display: 'flex', alignItems: 'center', gap: 8 }}>
          <PackageCheck size={20} color="#6366f1" />
          Unassigned Pickups Needing Volunteers ({availableTasks.length})
        </h3>

        {loading ? (
          <p style={{ textAlign: 'center', padding: '2rem' }}>Checking dispatch queue...</p>
        ) : availableTasks.length === 0 ? (
          <div className="card" style={{ padding: '2.5rem', textAlign: 'center', color: 'var(--gray-500)' }}>
            <p>All currently accepted donations have been assigned to volunteers. Great job!</p>
          </div>
        ) : (
          <div className="grid grid-cols-2">
            {availableTasks.map((t) => (
              <div key={t.donationId} className="card card-hover" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8, flexWrap: 'wrap', gap: 4 }}>
                    <div style={{ display: 'flex', gap: 4, alignItems: 'center' }}>
                      <span className="badge badge-ACCEPTED">Ready for Pickup</span>
                      {t.donation?.dynamicPriorityScore && (
                        <span className="badge" style={{ backgroundColor: '#e0e7ff', color: '#3730a3', fontWeight: 700, fontSize: '0.72rem' }}>
                          Priority: {t.donation.dynamicPriorityScore}%
                        </span>
                      )}
                    </div>
                    <span style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--primary)' }}>
                      {t.quantityKg} kg Load
                    </span>
                  </div>

                  <h4 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: 4 }}>{t.donationTitle}</h4>

                  <div style={{ backgroundColor: 'var(--gray-50)', padding: '0.75rem', borderRadius: 'var(--radius-md)', margin: '8px 0', fontSize: '0.8rem', color: 'var(--gray-700)' }}>
                    <p style={{ margin: '2px 0' }}><strong>Pickup Location:</strong> {t.pickupAddress}</p>
                    <p style={{ margin: '2px 0' }}><strong>Contact:</strong> {t.contactPhone}</p>
                  </div>
                </div>

                <button
                  onClick={() => handleClaimTask(t.donationId)}
                  className="btn btn-primary btn-sm"
                  style={{ width: '100%', marginTop: 8 }}
                >
                  <Navigation size={14} /> Accept & Start Task
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Delivery Completion Modal */}
      {activeTaskToUpdate && (
        <div className="modal-overlay" onClick={() => setActiveTaskToUpdate(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 480 }}>
            <div className="modal-header">
              <h3 style={{ fontSize: '1.25rem', fontWeight: 800 }}>Confirm Delivery Handover</h3>
              <button className="modal-close" onClick={() => setActiveTaskToUpdate(null)}>
                &times;
              </button>
            </div>

            <form onSubmit={handleMarkDelivered}>
              <div className="form-group">
                <label className="form-label">Delivery Handover Notes</label>
                <textarea
                  className="form-textarea"
                  rows={3}
                  value={deliveryNotes}
                  onChange={(e) => setDeliveryNotes(e.target.value)}
                  placeholder="e.g. Handed over to Sister Mary at Hope Community Kitchen in clean, temperature-safe containers."
                  required
                />
              </div>

              <div className="form-group">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <label className="form-label">Proof Photo URL (optional)</label>
                  <button
                    type="button"
                    onClick={() => setProofImageUrl("https://images.unsplash.com/photo-1593113598332-cd288d649433?w=600")}
                    className="btn btn-outline btn-sm"
                    style={{ fontSize: '0.72rem', padding: '2px 8px' }}
                  >
                    + Use Sample Proof Photo
                  </button>
                </div>
                <input
                  type="url"
                  className="form-input"
                  value={proofImageUrl}
                  onChange={(e) => setProofImageUrl(e.target.value)}
                  placeholder="https://... (or click sample above)"
                />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem' }}>
                <button type="button" onClick={() => setActiveTaskToUpdate(null)} className="btn btn-secondary">
                  Cancel
                </button>
                <button type="submit" disabled={updating} className="btn btn-primary" style={{ backgroundColor: '#059669' }}>
                  {updating ? 'Verifying...' : 'Finalize Delivery'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
