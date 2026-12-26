import React, { useEffect } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline, useMap } from 'react-leaflet';
import L from 'leaflet';

// Custom Map Marker Icons using SVGs
const createColoredIcon = (color, label) => {
  return L.divIcon({
    className: 'custom-leaflet-marker',
    html: `
      <div style="
        background-color: ${color};
        width: 32px;
        height: 32px;
        border-radius: 50% 50% 50% 0;
        transform: rotate(-45deg);
        display: flex;
        align-items: center;
        justify-content: center;
        border: 2px solid white;
        box-shadow: 0 4px 8px rgba(0,0,0,0.3);
      ">
        <span style="
          transform: rotate(45deg);
          color: white;
          font-weight: 800;
          font-size: 11px;
        ">${label}</span>
      </div>
    `,
    iconSize: [32, 32],
    iconAnchor: [16, 32],
    popupAnchor: [0, -32],
  });
};

const donorIcon = createColoredIcon('#10b981', 'D');
const ngoIcon = createColoredIcon('#6366f1', 'N');
const volunteerIcon = createColoredIcon('#f59e0b', 'V');

// Helper to re-center map if center prop changes
function ChangeView({ center, zoom }) {
  const map = useMap();
  useEffect(() => {
    if (center && center[0] && center[1]) {
      map.setView(center, zoom);
    }
  }, [center, zoom, map]);
  return null;
}

export const MapComponent = ({
  donations = [],
  receivers = [],
  volunteers = [],
  selectedDonation = null,
  selectedReceiver = null,
  onSelectDonation,
  center = [12.9716, 77.5946], // Default Bengaluru coordinates
  zoom = 12,
  height = '480px'
}) => {
  // Compute route points if both selected
  const routePoints = selectedDonation && selectedReceiver &&
    selectedDonation.pickupLatitude && selectedDonation.pickupLongitude &&
    selectedReceiver.latitude && selectedReceiver.longitude ? [
      [selectedDonation.pickupLatitude, selectedDonation.pickupLongitude],
      [selectedReceiver.latitude, selectedReceiver.longitude]
    ] : null;

  return (
    <div style={{ width: '100%', height, position: 'relative' }}>
      <MapContainer
        center={center}
        zoom={zoom}
        scrollWheelZoom={false}
        style={{ width: '100%', height: '100%', borderRadius: 'var(--radius-lg)' }}
      >
        <ChangeView center={center} zoom={zoom} />
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        {/* Route Line if an NGO and donation are paired */}
        {routePoints && (
          <Polyline
            positions={routePoints}
            color="#6366f1"
            weight={4}
            dashArray="6, 8"
          />
        )}

        {/* Donation Markers */}
        {donations.map((d) => {
          if (!d.pickupLatitude || !d.pickupLongitude) return null;
          return (
            <Marker
              key={`donation-${d.id}`}
              position={[d.pickupLatitude, d.pickupLongitude]}
              icon={donorIcon}
            >
              <Popup>
                <div style={{ minWidth: 200, padding: 4 }}>
                  <span className={`badge badge-${d.status}`} style={{ marginBottom: 6 }}>
                    {d.status}
                  </span>
                  <h4 style={{ margin: '4px 0', fontSize: '0.95rem', fontWeight: 700 }}>{d.title}</h4>
                  <p style={{ fontSize: '0.8rem', color: 'var(--gray-600)', margin: '2px 0' }}>
                    <strong>Category:</strong> {d.foodCategory} ({d.isVegetarian ? 'Veg' : 'Non-Veg'})
                  </p>
                  <p style={{ fontSize: '0.8rem', color: 'var(--gray-600)', margin: '2px 0' }}>
                    <strong>Quantity:</strong> {d.quantityKg} kg ({d.estimatedServings} servings)
                  </p>
                  <p style={{ fontSize: '0.8rem', color: 'var(--gray-600)', margin: '2px 0' }}>
                    <strong>Address:</strong> {d.pickupAddress}
                  </p>
                  {onSelectDonation && (
                    <button
                      onClick={() => onSelectDonation(d)}
                      className="btn btn-primary btn-sm"
                      style={{ marginTop: 8, width: '100%' }}
                    >
                      View Details & Match
                    </button>
                  )}
                </div>
              </Popup>
            </Marker>
          );
        })}

        {/* Receiver NGO Markers */}
        {receivers.map((r) => {
          if (!r.latitude || !r.longitude) return null;
          return (
            <Marker
              key={`receiver-${r.id}`}
              position={[r.latitude, r.longitude]}
              icon={ngoIcon}
            >
              <Popup>
                <div style={{ minWidth: 180, padding: 4 }}>
                  <span className="badge badge-ACCEPTED" style={{ marginBottom: 6 }}>
                    NGO Receiver
                  </span>
                  <h4 style={{ margin: '4px 0', fontSize: '0.95rem', fontWeight: 700 }}>
                    {r.organizationName || r.fullName}
                  </h4>
                  <p style={{ fontSize: '0.8rem', color: 'var(--gray-600)' }}>
                    Intake Capacity: {r.capacityKg || 50} kg
                  </p>
                  <p style={{ fontSize: '0.8rem', color: 'var(--gray-600)' }}>
                    {r.address}
                  </p>
                </div>
              </Popup>
            </Marker>
          );
        })}

        {/* Volunteer Markers */}
        {volunteers.map((v) => {
          if (!v.latitude || !v.longitude) return null;
          return (
            <Marker
              key={`volunteer-${v.id}`}
              position={[v.latitude, v.longitude]}
              icon={volunteerIcon}
            >
              <Popup>
                <div style={{ minWidth: 160, padding: 4 }}>
                  <span className="badge badge-PICKED_UP" style={{ marginBottom: 6 }}>
                    Volunteer
                  </span>
                  <h4 style={{ margin: '4px 0', fontSize: '0.9rem', fontWeight: 700 }}>
                    {v.fullName}
                  </h4>
                  <p style={{ fontSize: '0.8rem', color: 'var(--gray-600)' }}>
                    Active Delivery Driver
                  </p>
                </div>
              </Popup>
            </Marker>
          );
        })}
      </MapContainer>
    </div>
  );
};
