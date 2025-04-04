export const moyensTransport = [
  "voiture",
  "voiture_electrique",
  "train",
  "tram",
  "bus",
  "velo",
  "pieton",
  "bateau",
  "avion",
  "moto",
  "trottinette",
  "velo_electrique",
  "metro",
] as const;

export type TransportMode = (typeof moyensTransport)[number];
