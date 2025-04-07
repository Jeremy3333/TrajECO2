import { create } from "zustand";
import { devtools, persist } from "zustand/middleware";
import { ValidTransportMode } from "@/app/api/trajet";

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
  startCoords: [number, number];
  endCoords: [number, number];
  transportMode: ValidTransportMode;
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
};

type RouteStoreState = {
  trajetData: RouteData | null;
  setTrajetData: (data: RouteData) => void;
  reset: () => void;
};

export const useRouteStore = create<RouteStoreState>()(
  devtools(
    persist(
      (set) => ({
        trajetData: null,
        setTrajetData: (data: RouteData) => set({ trajetData: data }),
        reset: () =>
          set({
            trajetData: null,
          }),
      }),
      {
        name: "trajet-store",
      }
    )
  )
);
