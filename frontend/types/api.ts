export type Trajet = {
    point1: string;
    point2: string;
    mode: "transit" | "bicycling" | "walking" | "driving"
    VehicleType?: "Edriving"; // 
    transitMode?: "bus" | "tram" | "train" | "subway" | "rail"; // subway -> metro; rail -> all except bus
}