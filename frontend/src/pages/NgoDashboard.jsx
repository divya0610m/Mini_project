import React, { useState, useEffect } from 'react';
import { donationApi, requestApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';
import { MapComponent } from '../components/MapComponent';
import { MatchScoreModal } from '../components/MatchScoreModal';
import { FeedbackModal } from '../components/FeedbackModal';
import {
  Search,
  Filter,
  Clock,
  MapPin,
  Sparkles,
  ShieldAlert,
  Send,
  Star,
  CheckCircle,
  XCircle,
  Truck,
  Check
} from 'lucide-react';

export const NgoDashboard = () => {
  const { user } = useAuth();
  const { addToast } = useNotifications();

  const [activeTab, setActiveTab] = useState('browse'); // 'browse' | 'requests'
  const [donations, setDonations] = useState([]);
  const [myRequests, setMyRequests] = useState([]);
  const [loading, setLoading] = useState(true);

  // Filters
  const [category, setCategory] = useState('ALL');
  const [dietary, setDietary] = useState('ALL'); // 'ALL' | 'VEG' | 'NONVEG'
  const [radiusKm, setRadiusKm] = useState(25);
  const [searchQuery, setSearchQuery] = useState('');

  // Modals
  const [requestModalDonation, setRequestModalDonation] = useState(null);
  const [requestedServings, setRequestedServings] = useState(30);
  const [receiverNotes, setReceiverNotes] = useState('');
  const [submittingRequest, setSubmittingRequest] = useState(false);

  // Match breakdown modal
  const [selectedMatch, setSelectedMatch] = useState(null);
  const [showMatchModal, setShowMatchModal] = useState(false);

  // Feedback modal
  const [feedbackDonation, setFeedbackDonation] = useState(null);
  const [showFeedbackModal, setShowFeedbackModal] = useState(false);

  // In-flight dismissals to prevent double-clicks
  const [dismissingIds, setDismissingIds] = useState(new Set());

  const handleMarkSeen = async (requestId) => {
    if (dismissingIds.has(requestId)) return;

    setDismissingIds(prev => new Set(prev).add(requestId));

    // Optimistic UI update: instantly remove from list
    const previousRequests = [...myRequests];
    setMyRequests(prev => prev.filter(r => r.id !== requestId));

    try {
      await requestApi.markSeen(requestId);
      addToast('Completed request marked as seen and dismissed.', 'success');
    } catch (err) {
      // Rollback on failure
      setMyRequests(previousRequests);
      addToast(err.response?.data?.message || 'Failed to dismiss request. Restored.', 'error');
    } finally {
      setDismissingIds(prev => {
        const next = new Set(prev);
        next.delete(requestId);
        return next;
      });
    }
  };

  const fetchAvailableDonations = async () => {
    try {
      const params = {
        status: 'AVAILABLE',
        category: category !== 'ALL' ? category : undefined,
        isVegetarian: dietary === 'VEG' ? true : dietary === 'NONVEG' ? false : undefined,
        userLat: user?.latitude || 12.9716,
        userLng: user?.longitude || 77.5946,
        radiusKm: radiusKm,
        query: searchQuery || undefined,
      };
      const data = await donationApi.search(params);
      setDonations(data);
    } catch (err) {
      addToast('Failed to load donations', 'error');
    } finally {
      setLoading(false);
    }
  };

  const fetchMyRequests = async () => {
    try {
      const data = await requestApi.getMy();
      setMyRequests(data);
    } catch (err) {
      addToast('Failed to load request history', 'error');
    }
  };

  useEffect(() => {
    fetchAvailableDonations();
    fetchMyRequests();
  }, [category, dietary, radiusKm]);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    fetchAvailableDonations();
  };

  const handleOpenRequestModal = (donation) => {
    if (!user?.verified) {
      addToast('Your organization is pending administrator verification before claiming food.', 'error');
      return;
    }
    setRequestModalDonation(donation);
    setRequestedServings(donation.estimatedServings || 20);
    setReceiverNotes('');
  };

  const handleSubmitRequest = async (e) => {
    e.preventDefault();
    setSubmittingRequest(true);
    try {
      await requestApi.submit({
        donationId: requestModalDonation.id,
        requestedServings: parseInt(requestedServings),
        receiverNotes: receiverNotes,
      });
      addToast('Request submitted! The donor has been notified.', 'success');
      setRequestModalDonation(null);
      fetchAvailableDonations();
      fetchMyRequests();
    } catch (err) {
      addToast(err.response?.data?.message || 'Error submitting request', 'error');
    } finally {
      setSubmittingRequest(false);
    }
  };

  const viewMatchBreakdown = async (donation) => {
    try {
      const matches = await donationApi.getMatches(donation.id);
      // Find our own match or use top
      const myMatch = matches.find((m) => m.receiverId === user?.id) || matches[0];
      if (myMatch) {
        setSelectedMatch(myMatch);
        setShowMatchModal(true);
      }
    } catch (err) {
      addToast('Failed to load match calculation', 'error');
    }
  };

  return (
    <div className="container" style={{ padding: '2.5rem 1.25rem' }}>
      {/* Top Banner & Verification Status */}
      <div style={{ marginBottom: '2rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
          <div>
            <span className="badge badge-ACCEPTED" style={{ marginBottom: 6 }}>
              NGO Food Rescue Portal
            </span>
            <h2 style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--gray-900)' }}>
              Nearby Surplus Food Discoveries
            </h2>
            <p style={{ color: 'var(--gray-600)', fontSize: '0.9rem' }}>
              Intelligently prioritized by shelf-life urgency and proximity to your charity location.
            </p>
          </div>

          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              onClick={() => setActiveTab('browse')}
              className={`btn btn-sm ${activeTab === 'browse' ? 'btn-primary' : 'btn-outline'}`}
            >
              Browse Surplus Map & Feed
            </button>
            <button
              onClick={() => setActiveTab('requests')}
              className={`btn btn-sm ${activeTab === 'requests' ? 'btn-primary' : 'btn-outline'}`}
            >
              My Requests ({myRequests.length})
            </button>
          </div>
        </div>

        {/* Verification Alert if Pending */}
        {!user?.verified && (
          <div style={{
            marginTop: '1.25rem',
            backgroundColor: '#fffbeb',
            border: '1px solid #fef3c7',
            padding: '1rem 1.25rem',
            borderRadius: 'var(--radius-lg)',
            display: 'flex',
            alignItems: 'center',
            gap: 12
          }}>
            <ShieldAlert size={24} color="#d97706" />
            <div>
              <p style={{ fontWeight: 700, fontSize: '0.9rem', color: '#92400e' }}>
                Organization Verification Pending
              </p>
              <p style={{ fontSize: '0.8rem', color: '#b45309' }}>
                Your non-profit profile is under verification by platform admins. You can browse live surplus food and map markers right now; request features unlock upon approval.
              </p>
            </div>
          </div>
        )}
      </div>

      {activeTab === 'browse' ? (
        <>
          {/* Interactive Leaflet Map View */}
          <div className="card" style={{ padding: '1rem', marginBottom: '2rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <span style={{ fontWeight: 700, fontSize: '1rem' }}>Interactive Proximity Map</span>
                <span className="badge badge-AVAILABLE" style={{ fontSize: '0.7rem' }}>
                  {donations.length} Active Surplus Pins
                </span>
              </div>
              <div style={{ display: 'flex', gap: 12, fontSize: '0.8rem', color: 'var(--gray-600)' }}>
                <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                  <span style={{ width: 10, height: 10, borderRadius: '50%', backgroundColor: '#10b981' }} /> Donor
                </span>
                <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                  <span style={{ width: 10, height: 10, borderRadius: '50%', backgroundColor: '#6366f1' }} /> Your NGO
                </span>
              </div>
            </div>

            <MapComponent
              donations={donations}
              receivers={user ? [user] : []}
              center={[user?.latitude || 12.9716, user?.longitude || 77.5946]}
              onSelectDonation={(d) => handleOpenRequestModal(d)}
            />
          </div>

          {/* Filter Bar */}
          <div className="card" style={{ padding: '1.25rem', marginBottom: '2rem' }}>
            <form onSubmit={handleSearchSubmit} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '1rem', alignItems: 'end' }}>
              <div>
                <label className="form-label">Search Query</label>
                <div style={{ position: 'relative' }}>
                  <input
                    type="text"
                    className="form-input"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    placeholder="Search food, hotel..."
                    style={{ paddingLeft: '2.25rem' }}
                  />
                  <Search size={16} color="var(--gray-400)" style={{ position: 'absolute', left: 10, top: 11 }} />
                </div>
              </div>

              <div>
                <label className="form-label">Food Category</label>
                <select className="form-select" value={category} onChange={(e) => setCategory(e.target.value)}>
                  <option value="ALL">All Categories</option>
                  <option value="Cooked Meals">Cooked Meals</option>
                  <option value="Bakery">Bakery & Breads</option>
                  <option value="Produce">Fresh Produce</option>
                  <option value="Dairy">Dairy</option>
                  <option value="Packaged">Packaged Goods</option>
                </select>
              </div>

              <div>
                <label className="form-label">Dietary Preference</label>
                <select className="form-select" value={dietary} onChange={(e) => setDietary(e.target.value)}>
                  <option value="ALL">All Food</option>
                  <option value="VEG">Vegetarian Only</option>
                  <option value="NONVEG">Non-Vegetarian</option>
                </select>
              </div>

              <div>
                <label className="form-label">Max Proximity Radius</label>
                <select className="form-select" value={radiusKm} onChange={(e) => setRadiusKm(parseFloat(e.target.value))}>
                  <option value="5">Within 5 km</option>
                  <option value="10">Within 10 km</option>
                  <option value="25">Within 25 km</option>
                  <option value="50">Within 50 km</option>
                </select>
              </div>

              <div>
                <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                  Apply Filters
                </button>
              </div>
            </form>
          </div>

          {/* Donations Feed */}
          {loading ? (
            <p style={{ textAlign: 'center', padding: '3rem' }}>Loading surplus postings...</p>
          ) : donations.length === 0 ? (
            <div className="card" style={{ textAlign: 'center', padding: '4rem 2rem' }}>
              <p style={{ fontSize: '1.1rem', fontWeight: 700, color: 'var(--gray-800)' }}>
                No available surplus food found matching your filters.
              </p>
              <p style={{ fontSize: '0.85rem', color: 'var(--gray-500)', marginTop: 4 }}>
                Try expanding the distance radius or checking back soon as donors post fresh surplus.
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-3">
              {donations.map((d) => (
                <div key={d.id} className="card card-hover" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                  <div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8, flexWrap: 'wrap', gap: 4 }}>
                      <div style={{ display: 'flex', gap: 4, alignItems: 'center' }}>
                        <span className={`badge ${d.isVegetarian ? 'badge-veg' : 'badge-nonveg'}`}>
                          {d.isVegetarian ? 'Veg' : 'Non-Veg'}
                        </span>
                        <span className="badge" style={{ backgroundColor: '#e0e7ff', color: '#3730a3', fontWeight: 700, fontSize: '0.72rem' }}>
                          Priority: {d.dynamicPriorityScore || 50}%
                        </span>
                      </div>
                      <span className="badge" style={{
                        backgroundColor: d.spoilageRiskLevel === 'HIGH' ? '#fee2e2' : d.spoilageRiskLevel === 'MODERATE' ? '#fef3c7' : '#dcfce7',
                        color: d.spoilageRiskLevel === 'HIGH' ? '#b91c1c' : d.spoilageRiskLevel === 'MODERATE' ? '#b45309' : '#15803d',
                        fontSize: '0.72rem',
                        fontWeight: 700
                      }}>
                        {d.spoilageRiskLevel === 'HIGH' ? '⚠️ High Risk' : d.spoilageRiskLevel === 'MODERATE' ? '⏳ Mod Risk' : ' Low Risk'}
                      </span>
                    </div>

                    <h3 style={{ fontSize: '1.15rem', fontWeight: 700, color: 'var(--gray-900)' }}>{d.title}</h3>
                    <p style={{ fontSize: '0.8rem', color: 'var(--gray-500)', margin: '2px 0 8px 0' }}>
                      By: <strong>{d.donorOrg || d.donorName}</strong>
                    </p>
                    <p style={{ fontSize: '0.85rem', color: 'var(--gray-600)', marginBottom: 12 }}>{d.description}</p>

                    <div style={{ backgroundColor: 'var(--gray-50)', padding: '0.75rem', borderRadius: 'var(--radius-md)', marginBottom: 12 }}>
                      <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', margin: '2px 0' }}>
                        <strong>Quantity:</strong> {d.quantityKg} kg ({d.estimatedServings} servings)
                      </p>
                      <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', margin: '2px 0' }}>
                        <strong>Category:</strong> {d.foodCategory} ({d.packagingType})
                      </p>
                      <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', margin: '2px 0' }}>
                        <strong>Storage:</strong> {d.storageCondition || 'AMBIENT'}
                      </p>
                      <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', margin: '2px 0' }}>
                        <strong>Address:</strong> {d.pickupAddress}
                      </p>
                      {d.spoilageRiskReason && (
                        <p style={{ fontSize: '0.72rem', color: '#6b7280', margin: '4px 0 0 0', fontStyle: 'italic' }}>
                          ℹ️ {d.spoilageRiskReason}
                        </p>
                      )}
                    </div>
                  </div>

                  <div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderTop: '1px solid var(--gray-100)', paddingTop: 10, marginBottom: 12 }}>
                      <span style={{ fontSize: '0.8rem', color: '#d97706', fontWeight: 700, display: 'flex', alignItems: 'center', gap: 4 }}>
                        <Clock size={14} /> Safe for ~{d.minutesRemaining ? Math.round(d.minutesRemaining / 60) : 4}h
                      </span>
                      <button
                        onClick={() => viewMatchBreakdown(d)}
                        style={{ background: 'none', border: 'none', color: '#6366f1', fontSize: '0.8rem', fontWeight: 700, cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 4 }}
                      >
                        <Sparkles size={14} /> View Match Score
                      </button>
                    </div>

                    <button
                      onClick={() => handleOpenRequestModal(d)}
                      className="btn btn-primary btn-sm"
                      style={{ width: '100%' }}
                    >
                      <Send size={14} /> Request Donation
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </>
      ) : (
        /* My Requests History Tab */
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {myRequests.length === 0 ? (
            <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
              <p style={{ color: 'var(--gray-500)' }}>You haven't requested any surplus food yet.</p>
            </div>
          ) : (
            myRequests.map((r) => {
              const isCompleted = r.donation?.status === 'DELIVERED';
              return (
                <div key={r.id} className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
                      {isCompleted ? (
                        <span className="badge" style={{ backgroundColor: '#ecfdf5', color: '#047857', border: '1px solid #a7f3d0', display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                          <CheckCircle size={13} /> Completed
                        </span>
                      ) : (
                        <span className={`badge badge-${r.status}`}>{r.status}</span>
                      )}
                      <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
                        Requested {new Date(r.requestedAt).toLocaleString([], { dateStyle: 'short', timeStyle: 'short' })}
                      </span>
                      {r.matchScore && (
                        <span className="badge badge-AVAILABLE" style={{ fontSize: '0.7rem' }}>
                          Score: {r.matchScore}%
                        </span>
                      )}
                    </div>
                    <h4 style={{ fontSize: '1.15rem', fontWeight: 700 }}>{r.donationTitle}</h4>
                    <p style={{ fontSize: '0.85rem', color: 'var(--gray-600)' }}>
                      Requested: {r.requestedServings} portions | Note: "{r.receiverNotes || 'Standard request'}"
                    </p>
                  </div>

                  <div>
                    {isCompleted ? (
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                        <button
                          onClick={() => {
                            setFeedbackDonation(r.donation);
                            setShowFeedbackModal(true);
                          }}
                          className="btn btn-primary btn-sm"
                        >
                          <Star size={14} /> Rate Delivery
                        </button>
                        <button
                          onClick={() => handleMarkSeen(r.id)}
                          disabled={dismissingIds.has(r.id)}
                          className="btn btn-outline btn-sm"
                          title="Dismiss completed request from active view"
                          style={{ borderColor: '#d1d5db', color: '#374151' }}
                        >
                          <Check size={14} style={{ marginRight: 4 }} />
                          {dismissingIds.has(r.id) ? 'Dismissing...' : 'Mark as seen'}
                        </button>
                      </div>
                    ) : r.status === 'ACCEPTED' ? (
                      <span className="badge badge-ACCEPTED" style={{ padding: '0.5rem 1rem' }}>
                        <Truck size={14} style={{ marginRight: 4 }} />
                        {r.donation?.status === 'PICKED_UP' ? 'Volunteer in Transit' : 'Awaiting Volunteer Pickup'}
                      </span>
                    ) : r.status === 'PENDING' ? (
                      <span className="badge badge-PENDING" style={{ padding: '0.4rem 0.8rem' }}>
                        Pending Donor Review
                      </span>
                    ) : (
                      <span className={`badge badge-${r.status}`} style={{ padding: '0.4rem 0.8rem' }}>
                        {r.status}
                      </span>
                    )}
                  </div>
                </div>
              );
            })
          )}
        </div>
      )}

      {/* Request Food Modal */}
      {requestModalDonation && (
        <div className="modal-overlay" onClick={() => setRequestModalDonation(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 500 }}>
            <div className="modal-header">
              <div>
                <span className="badge badge-AVAILABLE" style={{ marginBottom: 4 }}>Request Surplus Food</span>
                <h3 style={{ fontSize: '1.25rem', fontWeight: 800 }}>{requestModalDonation.title}</h3>
              </div>
              <button className="modal-close" onClick={() => setRequestModalDonation(null)}>
                <XCircle size={20} />
              </button>
            </div>

            <form onSubmit={handleSubmitRequest}>
              <div className="form-group">
                <label className="form-label">Requested Servings / Portions</label>
                <input
                  type="number"
                  className="form-input"
                  value={requestedServings}
                  onChange={(e) => setRequestedServings(e.target.value)}
                  max={requestModalDonation.estimatedServings}
                  min={1}
                  required
                />
                <span style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
                  Total available: {requestModalDonation.estimatedServings} servings ({requestModalDonation.quantityKg} kg)
                </span>
              </div>

              <div className="form-group">
                <label className="form-label">Notes for Donor (Distribution Plan)</label>
                <textarea
                  className="form-textarea"
                  rows={3}
                  value={receiverNotes}
                  onChange={(e) => setReceiverNotes(e.target.value)}
                  placeholder="e.g. We have 45 residents at Richmond Town shelter prepared for immediate dinner distribution."
                />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem' }}>
                <button type="button" onClick={() => setRequestModalDonation(null)} className="btn btn-secondary">
                  Cancel
                </button>
                <button type="submit" disabled={submittingRequest} className="btn btn-primary">
                  {submittingRequest ? 'Submitting...' : 'Confirm Request'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Match Score Breakdown Modal */}
      <MatchScoreModal
        isOpen={showMatchModal}
        onClose={() => setShowMatchModal(false)}
        match={selectedMatch}
      />

      {/* Delivery Feedback Modal */}
      {feedbackDonation && (
        <FeedbackModal
          isOpen={showFeedbackModal}
          onClose={() => setShowFeedbackModal(false)}
          donationId={feedbackDonation.id}
          toUserId={feedbackDonation.donorId}
          toUserName={feedbackDonation.donorOrg || feedbackDonation.donorName}
          onSubmitted={() => {
            fetchMyRequests();
          }}
        />
      )}
    </div>
  );
};
