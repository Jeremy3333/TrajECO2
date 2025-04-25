'use client';

import { useEffect, useRef, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline, useMap } from "react-leaflet";
import "leaflet/dist/leaflet.css";
import "leaflet-defaulticon-compatibility";
import "leaflet-defaulticon-compatibility/dist/leaflet-defaulticon-compatibility.css";
import L from 'leaflet';
import { useRouteStore } from '@/store/routeStore';

// Helper function to determine route color based on transport mode
function getRouteColor(mode: string): string {
  switch (mode) {
    // Ground transportation
    case 'voiture':
      return '#E53935'; // Bright Red
    case 'voiture_electrique':
      return '#43A047'; // Green
    case 'pieton':
      return '#1E88E5'; // Blue
    case 'velo':
      return '#8BC34A'; // Light Green
    case 'velo_electrique':
      return '#26A69A'; // Teal
    case 'trottinette':
      return '#7CB342'; // Lime Green
    case 'moto':
      return '#F4511E'; // Deep Orange
      
    // Public transportation
    case 'bus':
      return '#6A1B9A'; // Purple
    case 'metro':
      return '#8E24AA'; // Deep Purple
    case 'tram':
      return '#D81B60'; // Pink
    case 'train':
      return '#3949AB'; // Indigo
      
    // Other transportation
    case 'bateau':
      return '#0097A7'; // Cyan
    case 'avion':
      return '#00838F'; // Dark Cyan
      
    // Default
    default:
      return '#FF9800'; // Orange as default
  }
}

// MapUpdater component to handle map bounds and focus
function MapUpdater({
  bounds,
  startMarker,
  shouldFocusOnStart,
}: {
  bounds: L.LatLngBoundsExpression | null;
  startMarker: { position: [number, number]; popup: string } | null;
  shouldFocusOnStart: boolean;
}) {
  const map = useMap();

  useEffect(() => {
    if (shouldFocusOnStart && startMarker) {
      // Focus on start marker with some padding
      map.setView(startMarker.position, 13, {
        animate: true,
      });
      return;
    }

    if (!bounds) return;

    try {
      // Handle different bounds formats
      if (bounds instanceof L.LatLngBounds) {
        if (bounds.isValid()) {
          map.fitBounds(bounds, { padding: [50, 50] });
        }
      } else {
        const latLngBounds = L.latLngBounds(bounds);
        if (latLngBounds.isValid()) {
          map.fitBounds(latLngBounds, { padding: [50, 50] });
        }
      }
    } catch (error) {
      console.error("Error fitting bounds:", error);
    }
  }, [bounds, map, startMarker, shouldFocusOnStart]);

  return null;
}

// Legend component
function Legend() {
  const transportModes = [
    { mode: "voiture", name: "Voiture", color: "#E53935" },
    { mode: "voiture_electrique", name: "Voiture électrique", color: "#43A047" },
    { mode: "pieton", name: "À pied", color: "#1E88E5" },
    { mode: "velo", name: "Vélo", color: "#8BC34A" },
    { mode: "velo_electrique", name: "Vélo électrique", color: "#26A69A" },
    { mode: "trottinette", name: "Trottinette", color: "#7CB342" },
    { mode: "moto", name: "Moto", color: "#F4511E" },
    { mode: "bus", name: "Bus", color: "#6A1B9A" },
    { mode: "metro", name: "Métro", color: "#8E24AA" },
    { mode: "tram", name: "Tram", color: "#D81B60" },
    { mode: "train", name: "Train", color: "#3949AB" },
    { mode: "bateau", name: "Bateau", color: "#0097A7" },
    { mode: "avion", name: "Avion", color: "#00838F" },
    { mode: "other", name: "Autre", color: "#FF9800" },
  ];

  return (
    <div className='absolute bottom-5 right-5 bg-white p-3 shadow-lg rounded-lg text-sm'>
      <h4 className='font-semibold mb-2'>Modes de transport</h4>
      {transportModes.map((item) => (
        <div key={item.mode} className='flex items-center gap-2'>
          <span
            className='w-5 h-[3px] block'
            style={{ backgroundColor: item.color }}
          />
          {item.name}
        </div>
      ))}
    </div>
  );
}

export default function Carte() {
  const [startMarker, setStartMarker] = useState<{
    position: [number, number];
    popup: string;
  } | null>(null);
  const [endMarker, setEndMarker] = useState<{
    position: [number, number];
    popup: string;
  } | null>(null);
  const [route, setRoute] = useState<{
    positions: [number, number][];
    color: string;
  } | null>(null);
  const [mapBounds, setMapBounds] = useState<{
    bounds: L.LatLngBoundsExpression;
  } | null>(null);
  const [shouldFocusOnStart, setShouldFocusOnStart] = useState(false);
  const { trajetData } = useRouteStore();
  const mapRef = useRef<L.Map | null>(null);

  // Effect to update map when trajetData changes
  useEffect(() => {
    if (!trajetData) {
      // Reset map if no trajet data
      setStartMarker(null);
      setEndMarker(null);
      setRoute(null);
      setMapBounds(null);
      return;
    }

    // Set start and end markers
    setStartMarker({
      position: [trajetData.startCoords[1], trajetData.startCoords[0]],
      popup: "Départ",
    });

    setEndMarker({
      position: [trajetData.endCoords[1], trajetData.endCoords[0]],
      popup: "Arrivée",
    });

    // Extract route coordinates from GeoJSON
    if (trajetData.routeGeometry?.geometry?.coordinates) {
      const coords = trajetData.routeGeometry.geometry.coordinates;
      // Convert from [lon, lat] to [lat, lon] for Leaflet
      const positions = coords.map(
        (coord) => [coord[1], coord[0]] as [number, number]
      );

      // Set route with color based on transport mode
      setRoute({
        positions,
        color: getRouteColor(trajetData.transportMode),
      });

      // Calculate bounds to fit all points
      const bounds = L.latLngBounds(positions);
      setMapBounds({ bounds });
    }
  }, [trajetData]);

  // Initialize Leaflet icon settings
  useEffect(() => {
    // The leaflet-defaulticon-compatibility package handles this now
    // No need for manual icon initialization
  }, []);

  return (
    <div className='relative h-[600px] w-full'>
      <MapContainer
        center={[46.603354, 1.888334]} // Center of France
        zoom={5}
        className='w-full h-[600px] rounded-lg'
        whenReady={(mapEvent: L.Map) => {
          mapRef.current = mapEvent;
        }}
      >
        <TileLayer url='https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png' />
        {startMarker && (
          <Marker position={startMarker.position}>
            <Popup>{startMarker.popup}</Popup>
          </Marker>
        )}
        {endMarker && (
          <Marker position={endMarker.position}>
            <Popup>{endMarker.popup}</Popup>
          </Marker>
        )}
        {route && (
          <Polyline
            positions={route.positions}
            color={route.color}
            weight={5}
            opacity={0.7}
          />
        )}
        <MapUpdater
          bounds={mapBounds?.bounds || null}
          startMarker={startMarker}
          shouldFocusOnStart={shouldFocusOnStart}
        />
        <Legend />
      </MapContainer>
    </div>
  );
}
