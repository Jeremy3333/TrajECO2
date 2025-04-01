import { clsx, type ClassValue } from "clsx"
import { twMerge } from "tailwind-merge"

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}


export const arrayToOptions = (arr: string[]) => {
  return arr.map((item) => ({
    label: item,
    value: item,
  }))
}

export const moyensTransportOptions = [
  { label: "À pied", value: "pieton" },
  { label: "Avion", value: "avion", disabled: true },
  { label: "Bateau", value: "bateau" , disabled: true},
  { label: "Bus", value: "bus" },
  { label: "Métro", value: "metro" },
  { label: "Moto", value: "moto" },
  { label: "Train", value: "train" },
  { label: "Tram", value: "tram" },
  { label: "Trottinette", value: "trottinette" },
  { label: "Vélo", value: "velo" },
  { label: "Vélo électrique", value: "velo_electrique" },
  { label: "Voiture thermique", value: "voiture_thermique" },
  { label: "Voiture électrique", value: "voiture_electrique" },
];

