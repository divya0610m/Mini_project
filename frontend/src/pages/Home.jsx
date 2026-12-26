import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { impactApi, donationApi } from '../api/services';
import {
  Utensils,
  Leaf,
  Users,
  ShieldCheck,
  Truck,
  ArrowRight,
  Clock,
  Sparkles,
  HeartHandshake,
  CheckCircle2
} from 'lucide-react';

export const Home = () => {
  const [impact, setImpact] = useState({
    totalKgSaved: 0,
    totalMealsSaved: 0,
    co2AvoidedKg: 0,
    totalDonationsCount: 0,
    completedDeliveriesCount: 0,
  });
  const [activeDonations, setActiveDonations] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      impactApi.getGlobalSummary().catch(() => null),
      donationApi.search({ status: 'AVAILABLE' }).catch(() => []),
    ]).then(([impData, donData]) => {
      if (impData) setImpact(impData);
      if (donData) setActiveDonations(donData.slice(0, 3));
      setLoading(false);
    });
  }, []);

  return (
    <div>
      {/* Hero Section */}
      <section style={{
        background: 'linear-gradient(135deg, #ecfdf5 0%, #f0fdf4 50%, #eff6ff 100%)',
        padding: '5rem 0 4rem 0',
        borderBottom: '1px solid var(--gray-200)'
      }}>
        <div className="container" style={{ textAlign: 'center', maxWidth: 900 }}>
          <div style={{
            display: 'inline-flex',
            alignItems: 'center',
            gap: 6,
            backgroundColor: '#d1fae5',
            color: '#065f46',
            padding: '0.4rem 1rem',
            borderRadius: 9999,
            fontSize: '0.85rem',
            fontWeight: 700,
            marginBottom: '1.5rem',
          }}>
            <Sparkles size={16} /> Intelligent Food Redistribution Framework
          </div>

          <h1 style={{
            fontSize: '3.25rem',
            fontWeight: 800,
            color: 'var(--gray-900)',
            lineHeight: 1.15,
            letterSpacing: '-0.02em',
            marginBottom: '1.25rem'
          }}>
            Connecting Surplus Food to People in Need <br />
            <span style={{ color: 'var(--primary)' }}>Before It Spoils.</span>
          </h1>

          <p style={{
            fontSize: '1.2rem',
            color: 'var(--gray-600)',
            lineHeight: 1.6,
            marginBottom: '2.5rem',
            maxWidth: 720,
            margin: '0 auto 2.5rem auto'
          }}>
            An algorithmic platform matching donors, verified charities, and community delivery volunteers
            with proximity tracking, smart shelf-life prioritisation, and zero food waste.
          </p>

          <div style={{ display: 'flex', justifyContent: 'center', gap: '1rem', flexWrap: 'wrap' }}>
            <Link to="/register" className="btn btn-primary btn-lg">
              Join the Network <ArrowRight size={20} />
            </Link>
            <Link to="/login" className="btn btn-outline btn-lg">
              Explore Demo Logins
            </Link>
          </div>
        </div>
      </section>

      {/* Live Impact Counters */}
      <section style={{ marginTop: '-2.5rem', position: 'relative', zIndex: 20 }}>
        <div className="container">
          <div className="card grid grid-cols-4" style={{
            padding: '2rem',
            borderRadius: 'var(--radius-xl)',
            boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.08)',
            border: '1px solid var(--gray-200)',
            backgroundColor: 'white'
          }}>
            {/* Stat 1 */}
            <div style={{ textAlign: 'center', padding: '0.5rem' }}>
              <div style={{
                width: 48,
                height: 48,
                borderRadius: '50%',
                backgroundColor: '#d1fae5',
                color: '#059669',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                margin: '0 auto 0.75rem auto'
              }}>
                <Utensils size={24} />
              </div>
              <p style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--gray-900)' }}>
                {impact.totalMealsSaved.toLocaleString()}
              </p>
              <p style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--gray-500)' }}>
                Nutritious Meals Saved
              </p>
            </div>

            {/* Stat 2 */}
            <div style={{ textAlign: 'center', padding: '0.5rem' }}>
              <div style={{
                width: 48,
                height: 48,
                borderRadius: '50%',
                backgroundColor: '#e0e7ff',
                color: '#4f46e5',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                margin: '0 auto 0.75rem auto'
              }}>
                <HeartHandshake size={24} />
              </div>
              <p style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--gray-900)' }}>
                {impact.totalKgSaved.toLocaleString()} kg
              </p>
              <p style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--gray-500)' }}>
                Edible Food Diverted
              </p>
            </div>

            {/* Stat 3 */}
            <div style={{ textAlign: 'center', padding: '0.5rem' }}>
              <div style={{
                width: 48,
                height: 48,
                borderRadius: '50%',
                backgroundColor: '#fef3c7',
                color: '#d97706',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                margin: '0 auto 0.75rem auto'
              }}>
                <Leaf size={24} />
              </div>
              <p style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--gray-900)' }}>
                {impact.co2AvoidedKg.toLocaleString()} kg
              </p>
              <p style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--gray-500)' }}>
                CO2 Emissions Avoided
              </p>
            </div>

            {/* Stat 4 */}
            <div style={{ textAlign: 'center', padding: '0.5rem' }}>
              <div style={{
                width: 48,
                height: 48,
                borderRadius: '50%',
                backgroundColor: '#ffedd5',
                color: '#ea580c',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                margin: '0 auto 0.75rem auto'
              }}>
                <CheckCircle2 size={24} />
              </div>
              <p style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--gray-900)' }}>
                {impact.completedDeliveriesCount}
              </p>
              <p style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--gray-500)' }}>
                Fulfilled Rescues
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* How the 4 Roles Work Together */}
      <section style={{ padding: '5rem 0' }}>
        <div className="container">
          <div style={{ textAlign: 'center', marginBottom: '3.5rem' }}>
            <span className="badge badge-ACCEPTED" style={{ marginBottom: 8 }}>
              Collaborative Ecosystem
            </span>
            <h2 style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--gray-900)' }}>
              Four Pillars of Intelligent Redistribution
            </h2>
          </div>

          <div className="grid grid-cols-4">
            {/* Donor */}
            <div className="card card-hover" style={{ textAlign: 'left' }}>
              <div style={{ width: 44, height: 44, borderRadius: 12, backgroundColor: '#d1fae5', color: '#059669', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1rem' }}>
                <Utensils size={22} />
              </div>
              <h3 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '0.5rem' }}>1. Donors</h3>
              <p style={{ fontSize: '0.875rem', color: 'var(--gray-600)', lineHeight: 1.5 }}>
                Restaurants, caterers, hotels, and households post surplus cooked food, bakery items, or groceries with safe consumption windows.
              </p>
            </div>

            {/* NGO */}
            <div className="card card-hover" style={{ textAlign: 'left' }}>
              <div style={{ width: 44, height: 44, borderRadius: 12, backgroundColor: '#e0e7ff', color: '#4f46e5', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1rem' }}>
                <ShieldCheck size={22} />
              </div>
              <h3 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '0.5rem' }}>2. Verified NGOs</h3>
              <p style={{ fontSize: '0.875rem', color: 'var(--gray-600)', lineHeight: 1.5 }}>
                Shelters and soup kitchens browse ranked donations based on proximity, food type, and remaining safe shelf life.
              </p>
            </div>

            {/* Volunteer */}
            <div className="card card-hover" style={{ textAlign: 'left' }}>
              <div style={{ width: 44, height: 44, borderRadius: 12, backgroundColor: '#fef3c7', color: '#d97706', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1rem' }}>
                <Truck size={22} />
              </div>
              <h3 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '0.5rem' }}>3. Volunteers</h3>
              <p style={{ fontSize: '0.875rem', color: 'var(--gray-600)', lineHeight: 1.5 }}>
                Community drivers accept pickup tasks, transport temperature-controlled containers, and verify handoffs with proof photos.
              </p>
            </div>

            {/* Admin */}
            <div className="card card-hover" style={{ textAlign: 'left' }}>
              <div style={{ width: 44, height: 44, borderRadius: 12, backgroundColor: '#ffedd5', color: '#ea580c', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1rem' }}>
                <Users size={22} />
              </div>
              <h3 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '0.5rem' }}>4. Governance</h3>
              <p style={{ fontSize: '0.875rem', color: 'var(--gray-600)', lineHeight: 1.5 }}>
                Platform admins verify NGO non-profit credentials, audit food safety logs, and monitor macro impact metrics.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* Live Available Food Stream */}
      {activeDonations.length > 0 && (
        <section style={{ backgroundColor: 'var(--gray-100)', padding: '4rem 0' }}>
          <div className="container">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
              <div>
                <h3 style={{ fontSize: '1.75rem', fontWeight: 800 }}>Available Surplus Rescues Now</h3>
                <p style={{ color: 'var(--gray-600)', fontSize: '0.9rem' }}>
                  Surfaced first by proximity and closest safe-consumption expiry window.
                </p>
              </div>
              <Link to="/receiver" className="btn btn-primary btn-sm">
                View Full Map & Match <ArrowRight size={16} />
              </Link>
            </div>

            <div className="grid grid-cols-3">
              {activeDonations.map((d) => (
                <div key={d.id} className="card card-hover" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                  <div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                      <span className={`badge ${d.isVegetarian ? 'badge-veg' : 'badge-nonveg'}`}>
                        {d.isVegetarian ? 'Pure Veg' : 'Non-Veg'}
                      </span>
                      <span className="badge badge-AVAILABLE">Available</span>
                    </div>

                    <h4 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: 4 }}>{d.title}</h4>
                    <p style={{ fontSize: '0.825rem', color: 'var(--gray-500)', marginBottom: 12 }}>
                      By: {d.donorOrg || d.donorName}
                    </p>

                    <div style={{ backgroundColor: 'var(--gray-50)', padding: '0.75rem', borderRadius: 'var(--radius-md)', marginBottom: 12 }}>
                      <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', margin: '2px 0' }}>
                        <strong>Category:</strong> {d.foodCategory} ({d.packagingType})
                      </p>
                      <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', margin: '2px 0' }}>
                        <strong>Quantity:</strong> {d.quantityKg} kg ({d.estimatedServings} portions)
                      </p>
                      <p style={{ fontSize: '0.8rem', color: 'var(--gray-700)', margin: '2px 0' }}>
                        <strong>Pickup:</strong> {d.pickupAddress}
                      </p>
                    </div>
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderTop: '1px solid var(--gray-100)', paddingTop: 10 }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 4, color: '#d97706', fontSize: '0.8rem', fontWeight: 700 }}>
                      <Clock size={16} />
                      <span>Expires in {d.minutesRemaining ? Math.round(d.minutesRemaining / 60) : 3}h</span>
                    </div>
                    <Link to="/receiver" className="btn btn-outline btn-sm">
                      Claim Food
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </section>
      )}
    </div>
  );
};
