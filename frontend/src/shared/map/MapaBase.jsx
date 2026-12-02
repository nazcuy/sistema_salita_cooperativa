import { useState } from 'react';
import L from 'leaflet';
import { MapContainer, Marker, TileLayer, useMapEvents } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';

L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
});

const DEFAULT_CENTER = [-34.6037, -58.3816];
const OPEN_STREET_MAP_TILES = 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png';

function MapClickHandler({ onPointSelect }) {
  useMapEvents({
    click(event) {
      onPointSelect?.({ lat: event.latlng.lat, lng: event.latlng.lng });
    },
  });
  return null;
}

function MapaBase({ center = DEFAULT_CENTER, zoom = 13, selectedPoint, onPointSelect, className = '' }) {
  return (
    <div className={`map-frame ${className}`}>
      <MapContainer
        center={center}
        zoom={zoom}
        scrollWheelZoom
        className="map-leaflet"
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors'
          url={OPEN_STREET_MAP_TILES}
        />
        {onPointSelect && <MapClickHandler onPointSelect={onPointSelect} />}
        {selectedPoint && <Marker position={[selectedPoint.lat, selectedPoint.lng]} />}
      </MapContainer>
      <div className="map-provider-tag">
        <span className="status-dot" />
        OpenStreetMap
      </div>
    </div>
  );
}

export function useMapPoint() {
  const [selectedPoint, setSelectedPoint] = useState(null);
  return { selectedPoint, setSelectedPoint };
}

export default MapaBase;
