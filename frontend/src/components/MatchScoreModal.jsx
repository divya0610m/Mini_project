import React from 'react';
import { X, Award, Navigation, Clock, Box, ShieldCheck } from 'lucide-react';

export const MatchScoreModal = ({ isOpen, onClose, match, donationTitle }) => {
  if (!isOpen || !match) return null;

  const b = match.breakdown || {};

  const getScoreColor = (score) => {
    if (score >= 80) return '#10b981';
    if (score >= 60) return '#3b82f6';
    if (score >= 40) return '#f59e0b';
    return '#ef4444';
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        {/* Header */}
        <div className="modal-header">
          <div>
            <span className="badge badge-ACCEPTED" style={{ marginBottom: 4 }}>
              Intelligent Matching Analysis
            </span>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, color: 'var(--gray-900)' }}>
              {match.organizationName || match.receiverName}
            </h3>
            {donationTitle && (
              <p style={{ fontSize: '0.85rem', color: 'var(--gray-500)', marginTop: 2 }}>
                Matched against: <strong>{donationTitle}</strong>
              </p>
            )}
          </div>
          <button className="modal-close" onClick={onClose}>
            <X size={20} />
          </button>
        </div>

        {/* Algorithm 1 Compatibility Check */}
        <div
          style={{
            padding: '0.85rem 1rem',
            borderRadius: 'var(--radius-md)',
            marginBottom: '1.25rem',
            backgroundColor: match.eligible !== false ? '#f0fdf4' : '#fef2f2',
            border: `1px solid ${match.eligible !== false ? '#86efac' : '#fca5a5'}`,
            display: 'flex',
            alignItems: 'center',
            gap: 10
          }}
        >
          {match.eligible !== false ? (
            <span style={{ color: '#15803d', fontWeight: 700, fontSize: '0.85rem' }}>
              ✓ Algorithm 1 Feasible: {match.feasibilityReason || 'Verified Organization with adequate intake capacity and timely transit arrival'}
            </span>
          ) : (
            <span style={{ color: '#b91c1c', fontWeight: 700, fontSize: '0.85rem' }}>
              ⚠️ Algorithm 1 Filter Violation: {match.feasibilityReason || 'Candidate intake capacity exceeded or transit arrives after safe expiry'}
            </span>
          )}
        </div>

        {/* Spoilage Risk Index Card (Eq. 1) */}
        {match.spoilageRiskScore != null && (
          <div
            style={{
              padding: '0.75rem 1rem',
              borderRadius: 'var(--radius-md)',
              backgroundColor: '#f8fafc',
              border: '1px solid var(--gray-200)',
              marginBottom: '1.25rem',
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center'
            }}
          >
            <div>
              <span style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--gray-700)' }}>
                Spoilage-Risk Index S_i(t) (Equation 1)
              </span>
              <p style={{ fontSize: '0.75rem', color: 'var(--gray-500)', margin: '2px 0 0 0' }}>
                Weights: 0.50 Urgency + 0.30 Food Perishability + 0.20 Storage Condition
              </p>
            </div>
            <span className="badge" style={{
              backgroundColor: match.spoilageRiskLevel === 'HIGH' ? '#fee2e2' : match.spoilageRiskLevel === 'MODERATE' ? '#fef3c7' : '#dcfce7',
              color: match.spoilageRiskLevel === 'HIGH' ? '#b91c1c' : match.spoilageRiskLevel === 'MODERATE' ? '#b45309' : '#15803d',
              fontWeight: 800
            }}>
              {Math.round(match.spoilageRiskScore * 100)}% ({match.spoilageRiskLevel || 'MODERATE'})
            </span>
          </div>
        )}

        {/* Overall Score Banner */}
        <div
          style={{
            background: 'linear-gradient(135deg, #f0fdf4 0%, #e0e7ff 100%)',
            padding: '1.25rem',
            borderRadius: 'var(--radius-lg)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            marginBottom: '1.5rem',
            border: '1px solid var(--gray-200)',
          }}
        >
          <div>
            <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--gray-600)' }}>
              OVERALL COMPOSITE MATCH SCORE (Equation 3)
            </span>
            <p style={{ fontSize: '0.8rem', color: 'var(--gray-500)', marginTop: 2 }}>
              M(i, r) = 0.35 * Proximity + 0.30 * Urgency + 0.20 * Capacity + 0.15 * Reliability
            </p>
          </div>
          <div
            style={{
              fontSize: '2rem',
              fontWeight: 800,
              color: getScoreColor(match.totalScore),
              display: 'flex',
              alignItems: 'center',
              gap: 4,
            }}
          >
            <Award size={28} />
            <span>{match.totalScore}%</span>
          </div>
        </div>

        {/* Multi-Criteria Breakdown */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
          {/* 1. Distance */}
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
              <span style={{ fontSize: '0.85rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: 6 }}>
                <Navigation size={16} color="var(--primary)" />
                Proximity (35% weight)
              </span>
              <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--gray-700)' }}>
                {b.distanceScore || 0}% ({b.distanceKm || 0} km away)
              </span>
            </div>
            <div className="progress-bar">
              <div className="progress-fill" style={{ width: `${b.distanceScore || 0}%` }} />
            </div>
          </div>

          {/* 2. Urgency */}
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
              <span style={{ fontSize: '0.85rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: 6 }}>
                <Clock size={16} color="#f59e0b" />
                Shelf-Life Urgency (30% weight)
              </span>
              <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--gray-700)' }}>
                {b.urgencyScore || 0}% ({b.hoursRemaining || 0}h remaining)
              </span>
            </div>
            <div className="progress-bar">
              <div
                className="progress-fill"
                style={{
                  width: `${b.urgencyScore || 0}%`,
                  background: 'linear-gradient(90deg, #f59e0b 0%, #ea580c 100%)',
                }}
              />
            </div>
          </div>

          {/* 3. Capacity */}
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
              <span style={{ fontSize: '0.85rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: 6 }}>
                <Box size={16} color="#6366f1" />
                Storage / Distribution Capacity (20% weight)
              </span>
              <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--gray-700)' }}>
                {b.capacityScore || 0}% (Intake limit: {match.capacityKg || 50} kg)
              </span>
            </div>
            <div className="progress-bar">
              <div
                className="progress-fill"
                style={{
                  width: `${b.capacityScore || 0}%`,
                  background: 'linear-gradient(90deg, #6366f1 0%, #4f46e5 100%)',
                }}
              />
            </div>
          </div>

          {/* 4. History / Reliability */}
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
              <span style={{ fontSize: '0.85rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: 6 }}>
                <ShieldCheck size={16} color="#10b981" />
                NGO Reliability & Verification (15% weight)
              </span>
              <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--gray-700)' }}>
                {b.historyScore || 0}% ({match.verified ? 'Verified NGO' : 'Unverified'})
              </span>
            </div>
            <div className="progress-bar">
              <div className="progress-fill" style={{ width: `${b.historyScore || 0}%` }} />
            </div>
          </div>
        </div>

        {/* Footer info note */}
        <p style={{ marginTop: '1.5rem', fontSize: '0.75rem', color: 'var(--gray-400)', textAlign: 'center' }}>
          Formula: Total = 0.35 * Distance + 0.30 * Urgency + 0.20 * Capacity + 0.15 * Reliability
        </p>

        <div style={{ marginTop: '1.5rem', display: 'flex', justifyContent: 'flex-end' }}>
          <button onClick={onClose} className="btn btn-secondary">
            Close Analysis
          </button>
        </div>
      </div>
    </div>
  );
};
