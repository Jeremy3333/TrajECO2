import { TransportMode } from "../types/common";

export type ValidTransportMode =
  | "foot-walking"
  | "cycling-regular"
  | "driving-car"
  | "wheelchair"
  | "cycling-mountain"
  | "cycling-electric";

export const transportModeMapping = {
  pieton: "foot-walking",
  voiture: "driving-car",
  voiture_electrique: "driving-car",
  velo: "cycling-regular",
  velo_electrique: "cycling-electric",
};

export async function calculateTrajetData(
  startCoords: [number, number] | null,
  endCoords: [number, number] | null,
  transportMode: TransportMode | null
) {
  if (!startCoords || !endCoords || !transportMode) {
    return;
  }

  // @ts-ignore
  const transportModeKey = transportModeMapping[transportMode] || "driving-car";
  const apiKey =
    process.env.ORS_API_KEY ||
    "5b3ce3597851110001cf624882318f1970e4499f8ccb99897d005893";

  try {
    // Get route from OpenRouteService
    const url = `https://api.openrouteservice.org/v2/directions/${transportModeKey}/geojson`;

    const requestBody = {
      coordinates: [startCoords, endCoords],
      preference: "recommended",
      units: "km",
      language: "en",
    };

    const response = await fetch(url, {
      method: "POST",
      body: JSON.stringify(requestBody),
      headers: {
        Authorization: apiKey,
        "Content-Type": "application/json; charset=utf-8",
      },
    });

    if (!response.ok) {
      throw new Error(`API error: ${response.status}`);
    }

    const data = await response.json();

    console.log("Route data:", data);

    return data;
  } catch (error) {
    console.error("Error:", error);

    // If it's an API key error, provide help
    if (!apiKey) {
      console.error(
        "You need to sign up for a free API key at OpenRouteService.org and replace the placeholder in the code."
      );
    } else {
      // @ts-ignore
      console.error("Error calculating route: " + error?.message);
    }
  }
}
