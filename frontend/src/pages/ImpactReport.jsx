import React, { useState, useEffect } from 'react';
import { impactApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import {
  Award,
  Leaf,
  Utensils,
  HeartHandshake,
  ShieldCheck,
  CheckCircle2,
  TreePine,
  Car
} from 'lucide-react';

export const ImpactReport = () => {
  const { user } = useAuth();
  const [globalImpact, setGlobalImpact] = useState(null);
  const [myImpact, setMyImpact] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      impactApi.getGlobalSummary().catch(() => null),
      user ? impactApi.getMyImpact().catch(() => null) : Promise.resolve(null),
    ]).then(([globalData, myData]) => {
      setGlobalImpact(globalData);
      setMyImpact(myData);
      setLoading(false);
    });
  }, [user]);

  if (loading) {
    return <p style={{ textAlign: 'center', padding: '4rem' }}>Computing ecological & meal impact metrics...</p>;
  }

  const g = globalImpact || {};
  const m = myImpact || {};

  // Equivalencies:
  // 1 kg food saved = ~2.5 kg CO2e
  // 1 tree absorbs ~20 kg CO2 / year
  // 1 kg CO2e = ~4 km driven in typical petrol car
  const totalKg = m.totalKgSaved || g.totalKgSaved || 0;
  const treesEquiv = Math.round((totalKg * 2.5) / 20);
  const carKmEquiv = Math.round((totalKg * 2.5) * 4);

  return (
    <div className="container" style={{ padding: '3rem 1.25rem', maxWidth: 1000 }}>
      {/* Title */}
      <div style={{ textAlign: 'center', marginBottom: '3rem' }}>
        <span className="badge badge-AVAILABLE" style={{ marginBottom: 8 }}>
          Sustainability & Social Impact
        </span>
        <h2 style={{ fontSize: '2.5rem', fontWeight: 800, color: 'var(--gray-900)' }}>
          Food Waste Diversion & Carbon Offset
        </h2>
        <p style={{ color: 'var(--gray-600)', fontSize: '1rem', maxWidth: 640, margin: '8px auto 0 auto' }}>
          Real-time measurement of surplus food saved from landfills and redirected into nutritious meals.
        </p>
      </div>

      {/* Main Certificate Card */}
      <div
        className="card"
        style={{
          background: 'linear-gradient(135deg, #064e3b 0%, #065f46 50%, #047857 100%)',
          color: 'white',
          padding: '3rem 2.5rem',
          borderRadius: 'var(--radius-xl)',
          boxShadow: 'var(--shadow-xl)',
          marginBottom: '3rem',
          position: 'relative',
          overflow: 'hidden',
        }}
      >
        <div style={{ position: 'relative', zIndex: 10 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12, marginBottom: '2rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
              <div style={{ backgroundColor: 'rgba(255, 255, 255, 0.2)', padding: 10, borderRadius: 12 }}>
                <Award size={32} color="#86efac" />
              </div>
              <div>
                <h3 style={{ fontSize: '1.4rem', fontWeight: 800, letterSpacing: '-0.01em' }}>
                  {user ? `${user.fullName}'s Food Redistribution Certificate` : 'Platform Global Sustainability Milestone'}
                </h3>
                <p style={{ fontSize: '0.85rem', color: '#a7f3d0' }}>
                  Certified by FoodShare Intelligent Framework
                </p>
              </div>
            </div>

            <span style={{ backgroundColor: '#10b981', color: '#064e3b', fontWeight: 800, fontSize: '0.8rem', padding: '0.35rem 0.85rem', borderRadius: 9999 }}>
              VERIFIED IMPACT
            </span>
          </div>

          {/* Big Number Counters */}
          <div className="grid grid-cols-3" style={{ gap: '2rem', borderTop: '1px solid rgba(255, 255, 255, 0.15)', paddingTop: '2rem' }}>
            <div>
              <p style={{ fontSize: '0.9rem', color: '#a7f3d0', fontWeight: 600 }}>SURPLUS FOOD DIVERTED</p>
              <p style={{ fontSize: '3rem', fontWeight: 800, lineHeight: 1.1, margin: '6px 0' }}>
                {totalKg.toLocaleString()} <span style={{ fontSize: '1.25rem' }}>kg</span>
              </p>
              <p style={{ fontSize: '0.8rem', color: '#6ee7b7' }}>Edible surplus saved from decomposition</p>
            </div>

            <div>
              <p style={{ fontSize: '0.9rem', color: '#a7f3d0', fontWeight: 600 }}>MEALS SERVED</p>
              <p style={{ fontSize: '3rem', fontWeight: 800, lineHeight: 1.1, margin: '6px 0' }}>
                {(m.totalMealsSaved || g.totalMealsSaved || 0).toLocaleString()}
              </p>
              <p style={{ fontSize: '0.8rem', color: '#6ee7b7' }}>Based on 400g nutritious portion formula</p>
            </div>

            <div>
              <p style={{ fontSize: '0.9rem', color: '#a7f3d0', fontWeight: 600 }}>CO2 EMISSIONS AVOIDED</p>
              <p style={{ fontSize: '3rem', fontWeight: 800, lineHeight: 1.1, margin: '6px 0' }}>
                {(m.co2AvoidedKg || g.co2AvoidedKg || 0).toLocaleString()} <span style={{ fontSize: '1.25rem' }}>kg</span>
              </p>
              <p style={{ fontSize: '0.8rem', color: '#6ee7b7' }}>Methane & greenhouse emissions prevented</p>
            </div>
          </div>
        </div>
      </div>

      {/* Environmental Equivalencies */}
      <h3 style={{ fontSize: '1.4rem', fontWeight: 800, marginBottom: '1.25rem', textAlign: 'center' }}>
        Real-World Ecological Equivalents
      </h3>

      <div className="grid grid-cols-2" style={{ gap: '1.5rem', marginBottom: '3rem' }}>
        <div className="card" style={{ display: 'flex', alignItems: 'center', gap: '1.25rem', padding: '1.75rem' }}>
          <div style={{ backgroundColor: '#dcfce7', color: '#166534', width: 56, height: 56, borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
            <TreePine size={28} />
          </div>
          <div>
            <h4 style={{ fontSize: '1.35rem', fontWeight: 800 }}>{treesEquiv.toLocaleString()} Trees</h4>
            <p style={{ fontSize: '0.875rem', color: 'var(--gray-600)', marginTop: 2 }}>
              Equivalent carbon sequestration to planting and growing {treesEquiv} urban trees for a full year.
            </p>
          </div>
        </div>

        <div className="card" style={{ display: 'flex', alignItems: 'center', gap: '1.25rem', padding: '1.75rem' }}>
          <div style={{ backgroundColor: '#e0e7ff', color: '#3730a3', width: 56, height: 56, borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
            <Car size={28} />
          </div>
          <div>
            <h4 style={{ fontSize: '1.35rem', fontWeight: 800 }}>{carKmEquiv.toLocaleString()} km</h4>
            <p style={{ fontSize: '0.875rem', color: 'var(--gray-600)', marginTop: 2 }}>
              Equivalent to avoiding the exhaust emissions of driving {carKmEquiv.toLocaleString()} passenger vehicle kilometers.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};
