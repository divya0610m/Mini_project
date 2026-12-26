import React, { useState, useEffect } from 'react';
import { donationApi, requestApi, taskApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';
import { MatchScoreModal } from '../components/MatchScoreModal';
import {
  Plus,
  Clock,
  MapPin,
  Check,
  X,
  AlertTriangle,
  Sparkles,
  Truck,
  Building2,
  Calendar,
  Utensils
} from 'lucide-react';

export const DonorDashboard = () => {
  const { user } = useAuth();
  const { addToast } = useNotifications();
  const [donations, setDonations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [selectedDonationForRequests, setSelectedDonationForRequests] = useState(null);
  const [requestsList, setRequestsList] = useState([]);
  const [requestsLoading, setRequestsLoading] = useState(false);

  // Match modal state
  const [selectedMatch, setSelectedMatch] = useState(null);
  const [showMatchModal, setShowMatchModal] = useState(false);
  const [suggestedVolunteer, setSuggestedVolunteer] = useState(null);

  // Form State
  const nowIso = new Date().toISOString().slice(0, 16);
  const defaultExpiryIso = new Date(Date.now() + 6 * 3600 * 1000).toISOString().slice(0, 16);

  const [formData, setFormData] = useState({
    title: '',
    description: '',
    foodCategory: 'Cooked Meals',
    quantityKg: 15.0,
    estimatedServings: 35,
    isVegetarian: true,
    packagingType: 'Thermal Sealed Trays',
    storageCondition: 'HOT_HELD',
    cookedTime: nowIso,
    expiryTime: defaultExpiryIso,
    pickupAddress: user?.address || '100 MG Road, Bengaluru',
    pickupLatitude: user?.latitude || 12.9716,
    pickupLongitude: user?.longitude || 77.5946,
    contactPhone: user?.phone || '+91-9876543210',
    imageUrl: '',
  });

  const fetchDonations = async () => {
    try {
      const data = await donationApi.getMy();
      setDonations(data);
    } catch (err) {
      addToast('Failed to load your donations', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDonations();
  }, []);

  const handleCreateSubmit = async (e) => {
    e.preventDefault();
    try {
      await donationApi.create({
        ...formData,
        cookedTime: new Date(formData.cookedTime).toISOString(),
        expiryTime: new Date(formData.expiryTime).toISOString(),
      });
      addToast('Surplus food posted successfully! Matching nearby NGOs.', 'success');
      setShowCreateModal(false);
      fetchDonations();
      // Reset form
      setFormData({
        title: '',
        description: '',
        foodCategory: 'Cooked Meals',
        quantityKg: 15.0,
        estimatedServings: 35,
        isVegetarian: true,
        packagingType: 'Thermal Sealed Trays',
        storageCondition: 'HOT_HELD',
        cookedTime: nowIso,
        expiryTime: defaultExpiryIso,
        pickupAddress: user?.address || '100 MG Road, Bengaluru',
        pickupLatitude: user?.latitude || 12.9716,
        pickupLongitude: user?.longitude || 77.5946,
        contactPhone: user?.phone || '+91-9876543210',
        imageUrl: '',
      });
    } catch (err) {
      addToast(err.response?.data?.message || 'Error creating donation post', 'error');
    }
  };

  const handleCancelDonation = async (id) => {
    if (!window.confirm('Are you sure you want to cancel this donation?')) return;
    try {
      await donationApi.cancel(id);
      addToast('Donation cancelled.', 'info');
      fetchDonations();
    } catch (err) {
      addToast(err.response?.data?.message || 'Could not cancel donation', 'error');
    }
  };

  const openRequests = async (donation) => {
    setSelectedDonationForRequests(donation);
    setRequestsLoading(true);
    try {
      const reqs = await requestApi.getForDonation(donation.id);
      setRequestsList(reqs);
      // Fetch volunteer suggestion as well
      const vol = await donationApi.suggestVolunteer(donation.id);
      setSuggestedVolunteer(vol);
    } catch (err) {
      addToast('Error loading requests', 'error');
    } finally {
      setRequestsLoading(false);
    }
  };

  const handleAcceptRequest = async (requestId) => {
    try {
      await requestApi.accept(requestId);
      addToast('Request accepted! Volunteer pickup task created.', 'success');
      setSelectedDonationForRequests(null);
      fetchDonations();
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to accept request', 'error');
    }
  };

  const handleDeclineRequest = async (requestId) => {
    try {
      await requestApi.decline(requestId);
      addToast('Request declined.', 'info');
      if (selectedDonationForRequests) {
        openRequests(selectedDonationForRequests);
      }
      fetchDonations();
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to decline request', 'error');
    }
  };

  const handleAssignVolunteer = async (donationId, volunteerId) => {
    try {
      await taskApi.assign(donationId, volunteerId);
      addToast('Volunteer assigned directly! They have been notified for pickup.', 'success');
      fetchDonations();
      if (selectedDonationForRequests) {
        setSelectedDonationForRequests(null);
      }
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to assign volunteer', 'error');
    }
  };

  const viewMatches = async (donation) => {
    try {
      const matches = await donationApi.getMatches(donation.id);
      if (matches.length > 0) {
        setSelectedMatch(matches[0]);
        setShowMatchModal(true);
      } else {
        addToast('No registered NGOs currently found within the radius.', 'info');
      }
    } catch (err) {
      addToast('Failed to evaluate matches', 'error');
    }
  };

  return (
    <div className="container" style={{ padding: '2.5rem 1.25rem' }}>
      {/* Top Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
        <div>
          <span className="badge badge-AVAILABLE" style={{ marginBottom: 6 }}>
            Donor Portal
          </span>
          <h2 style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--gray-900)' }}>
            Manage Surplus Food Posts
          </h2>
          <p style={{ color: 'var(--gray-600)', fontSize: '0.9rem' }}>
            List surplus edible food, review algorithmic NGO matches, and track rescues in real-time.
          </p>
        </div>

        <button onClick={() => setShowCreateModal(true)} className="btn btn-primary">
          <Plus size={18} /> Post Surplus Food
        </button>
      </div>

      {/* Main List */}
      {loading ? (
        <p style={{ textAlign: 'center', padding: '3rem', color: 'var(--gray-500)' }}>Loading your donations...</p>
      ) : donations.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '4rem 2rem' }}>
          <Utensils size={48} color="var(--primary)" style={{ margin: '0 auto 1rem auto' }} />
          <h3 style={{ fontSize: '1.25rem', fontWeight: 700 }}>No Food Donations Posted Yet</h3>
          <p style={{ color: 'var(--gray-500)', fontSize: '0.9rem', maxWidth: 460, margin: '0.5rem auto 1.5rem auto' }}>
            Start saving food from landfills! Post surplus buffet items, banquet catering, groceries, or bakery goods.
          </p>
          <button onClick={() => setShowCreateModal(true)} className="btn btn-primary">
            <Plus size={18} /> Post Your First Surplus Donation
          </button>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
          {donations.map((d) => (
            <div key={d.id} className="card card-hover" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1.25rem' }}>
              <div style={{ flex: '1 1 340px' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: 6, flexWrap: 'wrap' }}>
                  <span className={`badge badge-${d.status}`}>{d.status}</span>
                  <span className={`badge ${d.isVegetarian ? 'badge-veg' : 'badge-nonveg'}`}>
                    {d.isVegetarian ? 'Pure Veg' : 'Non-Veg'}
                  </span>
                  <span className="badge" style={{
                    backgroundColor: d.spoilageRiskLevel === 'HIGH' ? '#fee2e2' : d.spoilageRiskLevel === 'MODERATE' ? '#fef3c7' : '#dcfce7',
                    color: d.spoilageRiskLevel === 'HIGH' ? '#b91c1c' : d.spoilageRiskLevel === 'MODERATE' ? '#b45309' : '#15803d',
                    fontWeight: 700
                  }}>
                    {d.spoilageRiskLevel === 'HIGH' ? '⚠️ High Spoilage Risk' : d.spoilageRiskLevel === 'MODERATE' ? '⏳ Moderate Risk' : ' Low Risk'}
                  </span>
                  <span className="badge" style={{ backgroundColor: '#e0e7ff', color: '#3730a3', fontWeight: 700 }}>
                    Priority: {d.dynamicPriorityScore || 50}% ({d.priorityBand || 'MEDIUM'})
                  </span>
                  <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
                    Posted {new Date(d.createdAt).toLocaleDateString()}
                  </span>
                </div>

                <h3 style={{ fontSize: '1.2rem', fontWeight: 700, color: 'var(--gray-900)' }}>{d.title}</h3>
                <p style={{ fontSize: '0.875rem', color: 'var(--gray-600)', margin: '4px 0' }}>{d.description}</p>

                <div style={{ display: 'flex', gap: '1.25rem', marginTop: 8, fontSize: '0.8rem', color: 'var(--gray-600)', flexWrap: 'wrap' }}>
                  <span><strong>Category:</strong> {d.foodCategory}</span>
                  <span><strong>Quantity:</strong> {d.quantityKg} kg (~{d.estimatedServings} servings)</span>
                  <span><strong>Storage:</strong> {d.storageCondition || 'AMBIENT'}</span>
                  <span><strong>Packaging:</strong> {d.packagingType}</span>
                </div>

                {d.spoilageRiskReason && (
                  <p style={{ fontSize: '0.75rem', color: '#6b7280', marginTop: 4, fontStyle: 'italic' }}>
                    ℹ️ {d.spoilageRiskReason}
                  </p>
                )}

                <div style={{ display: 'flex', gap: '1.25rem', marginTop: 6, fontSize: '0.8rem', color: 'var(--gray-500)', flexWrap: 'wrap' }}>
                  <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                    <MapPin size={14} color="var(--primary)" /> {d.pickupAddress}
                  </span>
                  <span style={{ display: 'flex', alignItems: 'center', gap: 4, color: d.status === 'EXPIRED' ? 'var(--danger)' : '#d97706', fontWeight: 600 }}>
                    <Clock size={14} /> Safe Until: {new Date(d.expiryTime).toLocaleString([], { dateStyle: 'short', timeStyle: 'short' })}
                  </span>
                </div>
              </div>

              {/* Action Buttons */}
              <div style={{ display: 'flex', gap: '0.6rem', alignItems: 'center', flexWrap: 'wrap' }}>
                {(d.status === 'AVAILABLE' || d.status === 'REQUESTED') && (
                  <button onClick={() => viewMatches(d)} className="btn btn-outline btn-sm">
                    <Sparkles size={14} color="#6366f1" /> Match Breakdown
                  </button>
                )}

                {d.status === 'REQUESTED' && (
                  <button onClick={() => openRequests(d)} className="btn btn-primary btn-sm">
                    Review NGO Requests
                  </button>
                )}

                {d.status === 'ACCEPTED' && (
                  <button onClick={() => openRequests(d)} className="btn btn-primary btn-sm">
                    <Truck size={14} /> Assign / View Volunteer
                  </button>
                )}

                {(d.status === 'AVAILABLE' || d.status === 'REQUESTED') && (
                  <button onClick={() => handleCancelDonation(d.id)} className="btn btn-danger btn-sm">
                    Cancel Post
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Requests Modal */}
      {selectedDonationForRequests && (
        <div className="modal-overlay" onClick={() => setSelectedDonationForRequests(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 640 }}>
            <div className="modal-header">
              <div>
                <span className="badge badge-REQUESTED" style={{ marginBottom: 4 }}>Pending Requests</span>
                <h3 style={{ fontSize: '1.25rem', fontWeight: 800 }}>Requests for: {selectedDonationForRequests.title}</h3>
              </div>
              <button className="modal-close" onClick={() => setSelectedDonationForRequests(null)}>
                <X size={20} />
              </button>
            </div>

            {/* Nearest Volunteer Auto-Suggestion */}
            {suggestedVolunteer && (
              <div style={{
                backgroundColor: '#eff6ff',
                border: '1px solid #bfdbfe',
                padding: '0.85rem 1rem',
                borderRadius: 'var(--radius-md)',
                marginBottom: '1.25rem',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                flexWrap: 'wrap',
                gap: 10
              }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <Truck size={22} color="#2563eb" />
                  <div>
                    <p style={{ fontSize: '0.85rem', fontWeight: 700, color: '#1e40af' }}>
                      Auto-Suggested Volunteer: {suggestedVolunteer.fullName} ({suggestedVolunteer.phone})
                    </p>
                    <p style={{ fontSize: '0.775rem', color: '#3b82f6' }}>
                      Nearest active delivery driver ready for dispatch.
                    </p>
                  </div>
                </div>

                {selectedDonationForRequests?.status === 'ACCEPTED' && (
                  <button
                    onClick={() => handleAssignVolunteer(selectedDonationForRequests.id, suggestedVolunteer.id)}
                    className="btn btn-primary btn-sm"
                  >
                    <Truck size={14} /> Assign This Volunteer
                  </button>
                )}
              </div>
            )}

            {requestsLoading ? (
              <p style={{ textAlign: 'center', padding: '2rem' }}>Loading requests...</p>
            ) : requestsList.length === 0 ? (
              <p style={{ textAlign: 'center', padding: '2rem', color: 'var(--gray-500)' }}>
                No active requests found for this donation.
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                {requestsList.map((req) => (
                  <div key={req.id} style={{
                    border: '1px solid var(--gray-200)',
                    padding: '1rem',
                    borderRadius: 'var(--radius-md)',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    backgroundColor: req.status === 'PENDING' ? '#fff' : '#f8fafc'
                  }}>
                    <div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                        <h4 style={{ fontWeight: 700, fontSize: '1rem' }}>{req.receiverOrg || req.receiverName}</h4>
                        {req.matchScore && (
                          <span className="badge badge-AVAILABLE" style={{ fontSize: '0.7rem' }}>
                            Match: {req.matchScore}%
                          </span>
                        )}
                      </div>
                      <p style={{ fontSize: '0.825rem', color: 'var(--gray-600)', marginTop: 4 }}>
                        <strong>Requested Portions:</strong> {req.requestedServings}
                      </p>
                      {req.receiverNotes && (
                        <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', fontStyle: 'italic', marginTop: 2 }}>
                          "{req.receiverNotes}"
                        </p>
                      )}
                    </div>

                    {req.status === 'PENDING' && (
                      <div style={{ display: 'flex', gap: '0.5rem' }}>
                        <button onClick={() => handleAcceptRequest(req.id)} className="btn btn-primary btn-sm">
                          <Check size={14} /> Accept
                        </button>
                        <button onClick={() => handleDeclineRequest(req.id)} className="btn btn-outline btn-sm">
                          <X size={14} /> Decline
                        </button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Create Donation Modal */}
      {showCreateModal && (
        <div className="modal-overlay" onClick={() => setShowCreateModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 style={{ fontSize: '1.3rem', fontWeight: 800 }}>Post Surplus Edible Food</h3>
              <button className="modal-close" onClick={() => setShowCreateModal(false)}>
                <X size={20} />
              </button>
            </div>

            <form onSubmit={handleCreateSubmit}>
              <div className="form-group">
                <label className="form-label">Food Title / Menu Description</label>
                <input
                  type="text"
                  className="form-input"
                  value={formData.title}
                  onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                  placeholder="e.g. Cooked Rice, Paneer Curry & Dal Buffet Surplus"
                  required
                />
              </div>

              <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Food Category</label>
                  <select
                    className="form-select"
                    value={formData.foodCategory}
                    onChange={(e) => setFormData({ ...formData, foodCategory: e.target.value })}
                  >
                    <option value="Cooked Meals">Cooked Meals</option>
                    <option value="Bakery">Bakery & Breads</option>
                    <option value="Produce">Fresh Fruits & Vegetables</option>
                    <option value="Dairy">Dairy & Eggs</option>
                    <option value="Packaged">Packaged & Canned Goods</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Dietary Type</label>
                  <select
                    className="form-select"
                    value={formData.isVegetarian ? 'veg' : 'nonveg'}
                    onChange={(e) => setFormData({ ...formData, isVegetarian: e.target.value === 'veg' })}
                  >
                    <option value="veg">Vegetarian</option>
                    <option value="nonveg">Non-Vegetarian</option>
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Estimated Quantity (kg)</label>
                  <input
                    type="number"
                    step="0.5"
                    className="form-input"
                    value={formData.quantityKg}
                    onChange={(e) => {
                      const kg = parseFloat(e.target.value) || 0;
                      setFormData({
                        ...formData,
                        quantityKg: kg,
                        estimatedServings: Math.round(kg / 0.4),
                      });
                    }}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Estimated Servings / Meals</label>
                  <input
                    type="number"
                    className="form-input"
                    value={formData.estimatedServings}
                    onChange={(e) => setFormData({ ...formData, estimatedServings: parseInt(e.target.value) || 0 })}
                    required
                  />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Packaging Type</label>
                <input
                  type="text"
                  className="form-input"
                  value={formData.packagingType}
                  onChange={(e) => setFormData({ ...formData, packagingType: e.target.value })}
                  placeholder="e.g. Thermal boxes, foil trays, individual packs"
                />
              </div>

              <div className="form-group">
                <label className="form-label">Storage Condition (Research Model Equation 1 Factor)</label>
                <select
                  className="form-select"
                  value={formData.storageCondition}
                  onChange={(e) => setFormData({ ...formData, storageCondition: e.target.value })}
                >
                  <option value="HOT_HELD">Hot-Held (Thermal warmers / Bain-marie &gt;60°C)</option>
                  <option value="REFRIGERATED">Refrigerated / Chilled (2°C - 8°C)</option>
                  <option value="AMBIENT">Ambient (Room Temperature)</option>
                  <option value="FROZEN">Frozen (-18°C)</option>
                </select>
                <small style={{ color: 'var(--gray-500)', fontSize: '0.75rem' }}>
                  Calibrates the algorithmic Spoilage-Risk Index S_i(t) and Dynamic Priority Score P_i(t)
                </small>
              </div>

              <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Cooked / Prepared Time</label>
                  <input
                    type="datetime-local"
                    className="form-input"
                    value={formData.cookedTime}
                    onChange={(e) => setFormData({ ...formData, cookedTime: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Safe-Consumption Expiry Time</label>
                  <input
                    type="datetime-local"
                    className="form-input"
                    value={formData.expiryTime}
                    onChange={(e) => setFormData({ ...formData, expiryTime: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Pickup Address</label>
                <input
                  type="text"
                  className="form-input"
                  value={formData.pickupAddress}
                  onChange={(e) => setFormData({ ...formData, pickupAddress: e.target.value })}
                  required
                />
              </div>

              <div className="grid grid-cols-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Contact Phone</label>
                  <input
                    type="tel"
                    className="form-input"
                    value={formData.contactPhone}
                    onChange={(e) => setFormData({ ...formData, contactPhone: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Photo URL (optional)</label>
                  <input
                    type="url"
                    className="form-input"
                    value={formData.imageUrl}
                    onChange={(e) => setFormData({ ...formData, imageUrl: e.target.value })}
                    placeholder="https://..."
                  />
                </div>
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem' }}>
                <button type="button" onClick={() => setShowCreateModal(false)} className="btn btn-secondary">
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Publish Surplus Donation
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Match Score Modal */}
      <MatchScoreModal
        isOpen={showMatchModal}
        onClose={() => setShowMatchModal(false)}
        match={selectedMatch}
      />
    </div>
  );
};
