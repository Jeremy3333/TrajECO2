'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useRouteStore } from '../../store/routeStore';

export default function RouteDataProvider({ children }: { children: React.ReactNode }) {
  const { trajetData } = useRouteStore();
  const router = useRouter();

  useEffect(() => {
    // Check if trajetData exists or try to load from localStorage manually as a fallback
    if (!trajetData) {
      try {
        const storedData = localStorage.getItem('trajet-store');
        if (!storedData || !JSON.parse(storedData)?.state?.trajetData) {
          console.log('No route data found, redirecting to calculation page');
          router.push('/calcul-trajet');
        } else {
          console.log('Loaded trajet data from localStorage:', JSON.parse(storedData).state.trajetData);
        }
      } catch (error) {
        console.error('Error accessing localStorage:', error);
        router.push('/calcul-trajet');
      }
    }
  }, [trajetData, router]);

  return <>{children}</>;
}