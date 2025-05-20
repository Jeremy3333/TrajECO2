import { VehicleEmission } from '@/types/api';
import apiClient from '../axios';

// Map frontend transport modes to backend transport modes
export const transportModeMapping = {
  pieton: "walking",
  voiture: "driving",
  voiture_electrique: "driving",
  velo: "bicycling",
  velo_electrique: "bicycling",
  bus: "transit",
  tram: "transit",
  metro: "transit",
  train: "transit",
  avion: "flying", // This might need special handling
  bateau: "driving", // Default fallback
  moto: "driving",
  trottinette: "bicycling",
};

// Map frontend transport modes to vehicle types for emission calculation
export const vehicleTypeMapping = {
  pieton: "pedestrian",
  voiture: "car",
  voiture_electrique: "electric_car",
  velo: "bicycle",
  velo_electrique: "electric_bicycle",
  bus: "bus",
  tram: "tram",
  metro: "subway",
  train: "train",
  avion: "plane",
  bateau: "boat",
  moto: "moto",
  trottinette: "scooter",
};

// Map transit modes for public transportation
export const transitModeMapping = {
  bus: "bus",
  tram: "tram",
  metro: "subway",
  train: "train",
};

/**
 * Get geocoordinates from an address using the backend API
 */
export async function getGeoCoordinates(address: string) {
  try {
    // The backend now uses POST for the geoCoords endpoint
    const response = await apiClient.post('/map/geoCoords', {
      address
    });
    
    if (response.status === 200 && response.data) {
      // Return coordinates in [lon, lat] format to match the existing frontend code
      return [parseFloat(response.data.lon), parseFloat(response.data.lat)];
    }
    throw new Error("Address not found");
  } catch (error) {
    console.error("Error getting geocoordinates:", error);
    throw error;
  }
}

/**
 * Calculate route data using the backend Google Maps API
 */
export async function getRouteData(
  startCoords: [number, number] | null,
  endCoords: [number, number] | null,
  vehicle: VehicleEmission | null,
) {
  if (!startCoords || !endCoords || !vehicle) {
    return null;
  }

  try {
    // Convert coordinates to address strings (Google Maps API can handle coordinates directly)
    const point1 = `${startCoords[1]},${startCoords[0]}`; // Convert from [lon, lat] to "lat,lon"
    const point2 = `${endCoords[1]},${endCoords[0]}`;
    

    const vehicleType = vehicle.vehicleName || "car";
   
    const mode = (vehicle.mode === "train"|| vehicle.mode ===  "subway" || vehicle.mode === "tram"
      || vehicle.mode ==="bus") ? "transit" : vehicle.mode;
    console.log("Mode:", mode);
    
    const transitMode = vehicle.mode in transitModeMapping ? vehicle.mode : undefined;

    const response = await apiClient.post('/map/directions', {
      point1,
      point2,
      mode,
      transitMode,
      VehicleType: vehicleType
    });

    if (response.status === 200 && response.data) {
      // Convert the Google Maps polyline to GeoJSON format expected by the frontend
      const polylinePoints = decodePolyline(response.data.encodedPolyline);
      
      // Create a GeoJSON feature from the polyline
      const feature = {
        type: "Feature",
        properties: {
          summary: {
            distance: parseDistance(response.data.distance),
            duration: parseDuration(response.data.duration),
            emission: response.data.co2Emission
          },
          segments: [
            {
              distance: parseDistance(response.data.distance),
              duration: parseDuration(response.data.duration),
              steps: response.data.steps.map((step: any) => ({
                distance: parseDistance(step.distance),
                duration: parseDuration(step.duration),
                instruction: step.instructions,
                type: step.mode.toLowerCase()
              }))
            }
          ],
          rawData: {
            distanceText: response.data.distance,
            durationText: response.data.duration,
            co2Emission: response.data.co2Emission,
            transportMode: response.data.transportMode
          }
        },
        geometry: {
          type: "LineString",
          coordinates: polylinePoints
        }
      };

      return {
        type: "FeatureCollection",
        features: [feature]
      };
    }

    throw new Error("Failed to get route data");
  } catch (error) {
    console.error("Error calculating route:", error);
    throw error;
  }
}

// Helper function to decode Google Maps polyline
function decodePolyline(encoded: string) {
  const points: [number, number][] = [];
  let index = 0, lat = 0, lng = 0;

  while (index < encoded.length) {
    let b, shift = 0, result = 0;
    do {
      b = encoded.charCodeAt(index++) - 63;
      result |= (b & 0x1f) << shift;
      shift += 5;
    } while (b >= 0x20);
    const dlat = ((result & 1) ? ~(result >> 1) : (result >> 1));
    lat += dlat;

    shift = 0;
    result = 0;
    do {
      b = encoded.charCodeAt(index++) - 63;
      result |= (b & 0x1f) << shift;
      shift += 5;
    } while (b >= 0x20);
    const dlng = ((result & 1) ? ~(result >> 1) : (result >> 1));
    lng += dlng;

    // Note: we return [lng, lat] to match the format expected by the frontend
    points.push([lng * 1e-5, lat * 1e-5] as [number, number]);
  }

  return points;
}

// Helper function to parse distance string to number (in meters)
function parseDistance(distanceStr: string): number {
  const match = distanceStr.match(/(\d+(\.\d+)?)\s*(km|m)/i);
  if (!match) return 0;
  
  const value = parseFloat(match[1]);
  const unit = match[3].toLowerCase();
  
  return unit === 'km' ? value * 1000 : value;
}

// Helper function to parse duration string to number (in seconds)
function parseDuration(durationStr: string): number {
  let totalSeconds = 0;
  
  // Parse hours
  const hoursMatch = durationStr.match(/(\d+)\s*hour/i);
  if (hoursMatch) {
    totalSeconds += parseInt(hoursMatch[1]) * 3600;
  }
  
  // Parse minutes
  const minutesMatch = durationStr.match(/(\d+)\s*min/i);
  if (minutesMatch) {
    totalSeconds += parseInt(minutesMatch[1]) * 60;
  }
  
  // Parse seconds
  const secondsMatch = durationStr.match(/(\d+)\s*sec/i);
  if (secondsMatch) {
    totalSeconds += parseInt(secondsMatch[1]);
  }
  
  return totalSeconds;
}
