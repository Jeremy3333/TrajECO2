// app/carte/page.tsx
"use client";

import dynamic from "next/dynamic";
import { useRouteStore } from "@/store/routeStore";
import Container from "@/components/common/Container";
import { Heading, SubHeading } from "@/components/common/Heading";
import Image from "next/image";
import { Button } from "@/components/ui/button";
import { useRouter } from "next/navigation"; // YANIS 

// Import icons
import Bicycle from "@/public/icons/bike.svg";
import Heater from "@/public/icons/heater.svg";
import Tram from "@/public/icons/tram.svg";
import Recycle from "@/public/icons/recycle.svg";
import TimeLight from "@/public/icons/time_light.svg";
import RoadFill from "@/public/icons/road_fill.svg";
import Diesel from "@/public/icons/diesel.svg";
import CompareArrow from "@/public/icons/compare_arrow.svg";

// Dynamically import the CarteClient component with SSR disabled
const CarteClient = dynamic(
  () => import("@/app/carte/CarteComponent"),
  { ssr: false } // This prevents the component from being rendered on the server
);

function TripCO2Results() {
  const { trajetData } = useRouteStore();
  const router = useRouter(); // YANIS

  // If no trajet data is available, show a message
  if (!trajetData) {
    return (
      <div className='flex flex-col w-full lg:h-[600px] max-w-md mx-auto border border-green-900 rounded-lg p-6 shadow-md bg-white'>
        <p className='text-center text-gray-700'>Aucun trajet sélectionné</p>
      </div>
    );
  }

    const handleCompareModes = () => {
    if (trajetData) {
      console.log("handleCompareModes appelé."); // Nouveau log
      console.log("trajetData:", trajetData); // Nouveau log

      const encodedDepart = encodeURIComponent(trajetData.origin);
      const encodedArrivee = encodeURIComponent(trajetData.destination);

      console.log("Valeur de trajetData.origin:", trajetData.origin); // Nouveau log
      console.log("Valeur de trajetData.destination:", trajetData.destination); // Nouveau log
      console.log("encodedDepart:", encodedDepart); // Nouveau log
      console.log("encodedArrivee:", encodedArrivee); // Nouveau log


      const typeTrajetFromMode = (mode: string) => {
        if (['avion'].includes(mode)) return 'Aérien';
        if (['bateau'].includes(mode)) return 'Maritime';
        return 'Terrestre';
      };
      
      const typeTrajetValue = (trajetData as any).type || typeTrajetFromMode(trajetData.transportMode);
      const encodedTypeTrajet = encodeURIComponent(typeTrajetValue);
      
      console.log("typeTrajetValue (avant encodage) :", typeTrajetValue); // Nouveau log
      console.log("encodedTypeTrajet :", encodedTypeTrajet); // Nouveau log


      const url = `/calcul-trajet?depart=${encodedDepart}&arrivee=${encodedArrivee}&typeTrajet=${encodedTypeTrajet}&openMoyenTransport=true`;
      
      console.log("URL générée pour la redirection:", url); // Nouveau log

      router.push(url);
    }
  };

  // Get transport mode in French
  const getTransportModeName = (mode: string) => {
    const modeNames: Record<string, string> = {
      voiture: "la voiture",
      voiture_electrique: "la voiture électrique",
      velo: "le vélo",
      velo_electrique: "le vélo électrique",
      pieton: "la marche",
      bus: "le bus",
      tram: "le tram",
      metro: "le métro",
      train: "le train",
      bateau: "le bateau",
      avion: "l'avion",
      moto: "la moto",
      trottinette: "la trottinette",
    };
    return modeNames[mode] || mode;
  };

  return (
    <div className='flex flex-col w-full lg:h-[600px] max-w-md mx-auto border border-green-900 rounded-lg p-6 shadow-md bg-white'>
      {/* Title */}
      <h2 className='text-lg font-semibold text-green-900 text-center'>
        Vous avez choisi {getTransportModeName(trajetData.transportMode)} pour
        ce trajet
      </h2>

      {/* Distance & Time */}
      <div className='flex items-center justify-center gap-x-10 my-4'>
        <div className='flex items-center gap-2 text-gray-700'>
          <Image
            src={RoadFill}
            alt='Road'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          <span className='font-semibold'>
            {trajetData.distanceText || `${trajetData.distance.toFixed(1)} km`}
          </span>
        </div>
        <div className='flex items-center gap-2 text-gray-700'>
          <Image
            src={TimeLight}
            alt='Time'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          <span className='font-semibold'>
            {trajetData.durationText ||
              `${Math.round(trajetData.duration / 60)} minutes`}
          </span>
        </div>
      </div>

      {/* CO2 Emission */}
      <p className='text-gray-800 mt-3'>
        ➝ <strong>Émission de CO₂ :</strong> {trajetData.emissions.toFixed(2)}{" "}
        kg
      </p>

      {/* Equivalence */}
      <p className='text-gray-800 mt-2'>➝ Cela équivaut à :</p>
      <ul className='mt-8 flex flex-col gap-3 items-start dark:text-gray-800'>
        <li className='flex items-center gap-4 text-sm'>
          <Image
            src={Diesel}
            alt='Diesel'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          {(trajetData.emissions * 0.42).toFixed(2)} litre d&apos;essence
          consommé
        </li>
        <li className='flex items-center gap-4 text-sm'>
          <Image
            src={Heater}
            alt='Time'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          {Math.round(trajetData.emissions * 4)} heures de chauffage d&apos;une
          maison moyenne
        </li>
        <li className='flex items-center gap-4 text-sm'>
          <Image
            src={Recycle}
            alt='Recycle'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          {(trajetData.emissions * 0.55).toFixed(2)} kg de déchets ménagers
          incinérés
        </li>
      </ul>

      {/* Divider */}
      <hr className='my-8 border-gray-300' />

      {/* Alternative Suggestions */}
      <div className='space-y-3 mb-8'>
        <p className='flex items-center gap-4 text-green-900 font-semibold'>
          <Image
            src={Bicycle}
            alt='Bicycle'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          Saviez-vous qu&apos;en optant pour le vélo, vos émissions de CO₂
          seraient de 0g ?
        </p>
        <p className='flex items-center gap-4 text-gray-800'>
          <Image
            src={Tram}
            alt='Tram'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          En prenant les transports en commun, vous pourriez réduire vos
          émissions de CO₂ de 40% par rapport à la voiture.
        </p>
      </div>

      {/* Compare Button */}
      <Button // YANIS MODIF
  className='w-full mt-auto font-semibold bg-secondary hover:bg-primary py-6 px-3 cursor-pointer rounded-md text-white '
  onClick={handleCompareModes} // <-- DÉPLACE CETTE LIGNE ICI
  >
  COMPARER AVEC D&apos;AUTRES MODES
  <Image src={CompareArrow} alt='Time' className='w-5 h-5 ml-2.5' />
</Button>
    </div>
  );
}

export default function CartePage() {
  return (
    <div className='relative h-auto w-full flex flex-col my-7'>
      <Container className='text-center'>
        <Heading>Résultats de votre trajet</Heading>
        <SubHeading>
          Visualisez l&apos;impact environnemental de votre déplacement
        </SubHeading>
      </Container>

      <Container className='flex flex-col lg:flex-row lg:gap-x-5 gap-y-5 lg:px-6 px-3 mt-12'>
        <div className='lg:w-1/3 w-full'>
          <TripCO2Results />
        </div>

        <div className='lg:w-2/3 w-full'>
          <CarteClient />
        </div>
      </Container>
    </div>
  );
}
