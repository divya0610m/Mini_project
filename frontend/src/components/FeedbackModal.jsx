import React, { useState } from 'react';
import { X, Star } from 'lucide-react';
import { feedbackApi } from '../api/services';
import { useNotifications } from '../context/NotificationContext';

export const FeedbackModal = ({ isOpen, onClose, donationId, toUserId, toUserName, onSubmitted }) => {
  const [rating, setRating] = useState(5);
  const [hoverRating, setHoverRating] = useState(0);
  const [comments, setComments] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const { addToast } = useNotifications();

  if (!isOpen) return null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await feedbackApi.submit({
        donationId,
        toUserId,
        rating,
        comments,
      });
      addToast('Thank you! Your feedback has been recorded.', 'success');
      if (onSubmitted) onSubmitted();
      onClose();
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to submit feedback', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()} style={{ maxWidth: 480 }}>
        <div className="modal-header">
          <div>
            <h3 style={{ fontSize: '1.2rem', fontWeight: 800 }}>Leave Feedback & Rating</h3>
            <p style={{ fontSize: '0.85rem', color: 'var(--gray-500)', marginTop: 2 }}>
              For: <strong>{toUserName || 'Partner'}</strong>
            </p>
          </div>
          <button className="modal-close" onClick={onClose}>
            <X size={20} />
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          {/* Star Rating Picker */}
          <div style={{ textAlign: 'center', margin: '1.5rem 0' }}>
            <div style={{ display: 'flex', justifyContent: 'center', gap: 8 }}>
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  type="button"
                  key={star}
                  onClick={() => setRating(star)}
                  onMouseEnter={() => setHoverRating(star)}
                  onMouseLeave={() => setHoverRating(0)}
                  style={{
                    background: 'none',
                    border: 'none',
                    cursor: 'pointer',
                    padding: 4,
                  }}
                >
                  <Star
                    size={32}
                    fill={(hoverRating || rating) >= star ? '#f59e0b' : 'none'}
                    color={(hoverRating || rating) >= star ? '#f59e0b' : '#cbd5e1'}
                  />
                </button>
              ))}
            </div>
            <p style={{ fontSize: '0.9rem', fontWeight: 700, color: '#f59e0b', marginTop: 8 }}>
              {rating === 5 && 'Outstanding! (5/5)'}
              {rating === 4 && 'Very Good (4/5)'}
              {rating === 3 && 'Average (3/5)'}
              {rating === 2 && 'Needs Improvement (2/5)'}
              {rating === 1 && 'Poor (1/5)'}
            </p>
          </div>

          <div className="form-group">
            <label className="form-label">Review Comments</label>
            <textarea
              className="form-textarea"
              rows={4}
              value={comments}
              onChange={(e) => setComments(e.target.value)}
              placeholder="Share details about food quality, packaging condition, or timeliness..."
              required
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem' }}>
            <button type="button" onClick={onClose} className="btn btn-secondary">
              Cancel
            </button>
            <button type="submit" disabled={submitting} className="btn btn-primary">
              {submitting ? 'Submitting...' : 'Submit Review'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
