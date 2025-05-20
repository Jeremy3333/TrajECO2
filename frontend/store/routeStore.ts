import { create } from "zustand";
import { TransportMode } from "@/types/common";

type RouteStep = {
  // Add properties based on the actual step structure
  // Example: instruction: string, distance: number, etc.
};

type RouteSegment = {
  distance: number; // meters
  duration: number; // seconds
  steps: RouteStep[];
};

type RouteSummary = {
  distance: number;
  duration: number;
};

type RouteGeometry = {
  type: string;
  coordinates: [number, number][];
};

type RouteData = {
  origin: string; 
  destination: string; 
  startCoords: [number, number];
  endCoords: [number, number];
  type: 'terrestre' | 'maritime' | 'aérien';
  transportMode: TransportMode;
  distance: number;
  duration: number;
  emissions: number;
  routeGeometry: {
    geometry: RouteGeometry;
    properties: {
      segments: RouteSegment[];
      summary: RouteSummary;
    };
  };
  // Text representations for UI display
  distanceText?: string;
  durationText?: string;
};

type RouteStoreState = {
  trajetData: RouteData | null;
  setTrajetData: (data: RouteData) => void;
  reset: () => void;
};

// Load initial state from localStorage if available
const getInitialState = (): RouteData | null => {
  if (typeof window === 'undefined') return null;
  
  try {
    const savedData = localStorage.getItem('trajetData');
    return savedData ? JSON.parse(savedData) : null;
  } catch (error) {
    console.error('Failed to load trajet data from localStorage:', error);
    return null;
  }
};

export const useRouteStore = create<RouteStoreState>((set) => ({
  trajetData: getInitialState(),
  setTrajetData: (data: RouteData) => {
    // Save to localStorage
    if (typeof window !== 'undefined') {
      try {
        localStorage.setItem('trajetData', JSON.stringify(data));
      } catch (error) {
        console.error('Failed to save trajet data to localStorage:', error);
      }
    }
    set({ trajetData: data });
  },
  reset: () => {
    // Remove from localStorage
    if (typeof window !== 'undefined') {
      localStorage.removeItem('trajetData');
    }
    set({ trajetData: null });
  },
}));
