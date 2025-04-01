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
