"use client";

import { useEffect, useRef, useState } from "react";
import {
  //   MapContainer,
  //   TileLayer,
  //   Marker,
  // Polyline,
  useMap,
  // Popup,
} from "react-leaflet";
import "leaflet/dist/leaflet.css";
import L from "leaflet";
import Container from "../components/common/Container";
import { Heading, SubHeading } from "../components/common/Heading";
import Bicycle from "@/public/icons/bike.svg";
import Heater from "@/public/icons/heater.svg";
import Tram from "@/public/icons/tram.svg";
import dynamic from "next/dynamic";
import Recycle from "@/public/icons/recycle.svg";
import TimeLight from "@/public/icons/time_light.svg";
import RoadFill from "@/public/icons/road_fill.svg";
import Diesel from "@/public/icons/diesel.svg";
import CompareArrow from "@/public/icons/compare_arrow.svg";
import Image from "next/image";
import { Button } from "../components/ui/button";
import { useRouteStore } from "@/store/routeStore";

function getRouteColor(mode: string) {
  const colors = {
    "foot-walking": "#3388ff",
    "cycling-regular": "#ff8833",
    "driving-car": "#ff3333",
    wheelchair: "#33ff88",
    "cycling-mountain": "#885500",
    "cycling-electric": "#ff00ff",
  };

  //@ts-ignore
  return colors[mode] || "#3388ff";
}

// Dynamically import the map components
const MapContainer = dynamic(
  () => import("react-leaflet").then((mod) => mod.MapContainer),
  { ssr: false }
);

const TileLayer = dynamic(
  () => import("react-leaflet").then((mod) => mod.TileLayer),
  { ssr: false }
);

const Marker = dynamic(
  () => import("react-leaflet").then((mod) => mod.Marker),
  { ssr: false }
);

const Polyline = dynamic(
  () => import("react-leaflet").then((mod) => mod.Polyline),
  { ssr: false }
);
const Popup = dynamic(() => import("react-leaflet").then((mod) => mod.Popup), {
  ssr: false,
});

// Rest of your component...
function MapUpdater({
  bounds,
  startMarker,
  shouldFocusOnStart,
}: {
  bounds: L.LatLngBoundsExpression | null;
  startMarker: { position: [number, number]; popup: string } | null;
  shouldFocusOnStart: boolean;
}) {
  const map = useMap();

  useEffect(() => {
    if (shouldFocusOnStart && startMarker) {
      // Focus on start marker with some padding
      map.setView(startMarker.position, 13, {
        animate: true,
      });
      return;
    }

    if (!bounds) return;

    try {
      // Handle different bounds formats
      if (bounds instanceof L.LatLngBounds) {
        if (bounds.isValid()) {
          map.fitBounds(bounds, { padding: [50, 50] });
        }
      } else {
        const latLngBounds = L.latLngBounds(bounds);
        if (latLngBounds.isValid()) {
          map.fitBounds(latLngBounds, { padding: [50, 50] });
        }
      }
    } catch (error) {
      console.error("Error fitting bounds:", error);
    }
  }, [bounds, map, startMarker, shouldFocusOnStart]);

  return null;
}

function Legend() {
  const transportModes = [
    { mode: "foot-walking", name: "Walking", color: "#3388ff" },
    { mode: "cycling-regular", name: "Biking", color: "#ff8833" },
    { mode: "driving-car", name: "Car", color: "#ff3333" },
    { mode: "wheelchair", name: "Wheelchair", color: "#33ff88" },
    { mode: "cycling-mountain", name: "Mountain Bike", color: "#885500" },
    { mode: "cycling-electric", name: "E-Bike", color: "#ff00ff" },
  ];

  return (
    <div className='absolute bottom-5 right-5 bg-white p-3 shadow-lg rounded-lg text-sm'>
      <h4 className='font-semibold mb-2'>Transport Modes</h4>
      {transportModes.map((item) => (
        <div key={item.mode} className='flex items-center gap-2'>
          <span
            className='w-5 h-[3px] block'
            style={{ backgroundColor: item.color }}
          />
          {item.name}
        </div>
      ))}
    </div>
  );
}

export default function Carte() {
  const [startMarker, setStartMarker] = useState<{
    position: [number, number];
    popup: string;
  } | null>(null);
  const [endMarker, setEndMarker] = useState<{
    position: [number, number];
    popup: string;
  } | null>(null);
  const [route, setRoute] = useState(null);
  const [mapBounds, setMapBounds] = useState<{
    bounds: L.LatLngBoundsExpression;
  } | null>(null);
  const [shouldFocusOnStart, setShouldFocusOnStart] = useState(false);
  const { trajetData, reset } = useRouteStore();
  const mapRef = useRef<any>(null);

  useEffect(() => {
    delete L.Icon.Default.prototype._getIconUrl;
    L.Icon.Default.mergeOptions({
      iconRetinaUrl: "/leaflet/marker-icon-2x.png",
      iconUrl: "/leaflet/marker-icon.png",
      shadowUrl: "/leaflet/marker-shadow.png",
    });

    if (trajetData && trajetData?.routeGeometry.geometry?.coordinates) {
      const routeCoordinates: Array<[number, number]> = [];
      const routeGeometry = trajetData.routeGeometry?.geometry?.coordinates;
      console.log("Route Geometry", routeGeometry);

      routeGeometry.forEach((point) => {
        routeCoordinates.push([point[1], point[0]]);
      });

      if (trajetData.startCoords && trajetData.startCoords.length === 2) {
        setStartMarker({
          position: [
            trajetData.startCoords[1] as number,
            trajetData.startCoords[0] as number,
          ],
          popup: "Départ",
        });
      }

      if (trajetData.endCoords && trajetData.endCoords.length === 2) {
        setEndMarker({
          position: [
            trajetData.endCoords[1] as number,
            trajetData.endCoords[0] as number,
          ],
          popup: "Arrivée",
        });
      }

      if (
        trajetData.startCoords &&
        trajetData.startCoords.length === 2 &&
        trajetData.endCoords &&
        trajetData.endCoords.length === 2
      ) {
        // Create proper LatLng objects
        const startLatLng = L.latLng(
          trajetData.startCoords[1],
          trajetData.startCoords[0]
        );
        const endLatLng = L.latLng(
          trajetData.endCoords[1],
          trajetData.endCoords[0]
        );

        // Create bounds from valid LatLng objects
        setMapBounds({
          bounds: L.latLngBounds([startLatLng, endLatLng]),
        });
      }

      if (routeCoordinates.length > 0) {
        setRoute({
          positions: routeCoordinates,
          color: getRouteColor(trajetData.transportMode),
        });
        // Set flag to focus on start marker when polyline is created
        setShouldFocusOnStart(true);
      }
    }

    return () => {
      reset();
    };
  }, [trajetData, reset]);

  return (
    <div className='relative h-auto w-full flex flex-col my-7'>
      {/* Header */}
      <Container className='text-center'>
        <Heading>Résultats de votre trajet</Heading>
        <SubHeading>
          Visualisez l&apos;impact environnemental de votre déplacement
        </SubHeading>
      </Container>

      {/* Main Content */}
      <Container className='flex flex-col lg:flex-row lg:gap-x-5 gap-y-5 lg:px-6 px-3 mt-12'>
        {/* Sidebar (Collapsible on Small Screens) */}
        {trajetData && <TripCO2Results />}

        {/* Map (Always Full Width) */}
        <div className='relative h-[500px] lg:h-[600px] w-full flex-1 mb-12'>
          <MapContainer
            center={[48.85837, 2.294481]}
            zoom={13}
            className='w-full h-[600px] rounded-lg'
            whenCreated={(map) => {
              mapRef.current = map;
            }}
          >
            <TileLayer url='https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png' />
            {startMarker && (
              <Marker position={startMarker.position}>
                <Popup>{startMarker.popup}</Popup>
              </Marker>
            )}
            {endMarker && (
              <Marker position={endMarker.position}>
                <Popup>{endMarker.popup}</Popup>
              </Marker>
            )}
            {route && (
              <Polyline
                positions={route.positions}
                color={route.color}
                weight={5}
                opacity={0.7}
              />
            )}
            <MapUpdater
              bounds={mapBounds?.bounds || null}
              startMarker={startMarker}
              shouldFocusOnStart={shouldFocusOnStart}
            />
            <Legend />
          </MapContainer>
        </div>
      </Container>
    </div>
  );
}

function TripCO2Results() {
  return (
    <div className='flex flex-col w-full lg:h-[600px] max-w-md mx-auto border border-green-900 rounded-lg p-6 shadow-md bg-white'>
      {/* Title */}
      <h2 className='text-lg font-semibold text-green-900 text-center'>
        Vous avez choisi la voiture pour ce trajet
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
          <span className='font-semibold'>4,5 km</span>
        </div>
        <div className='flex items-center gap-2 text-gray-700'>
          <Image
            src={TimeLight}
            alt='Time'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          <span className='font-semibold'>12 minutes</span>
        </div>
      </div>

      {/* CO2 Emission */}
      <p className='text-gray-800 mt-3'>
        ➝ <strong>Émission de CO₂ :</strong> 0,72 kg
      </p>

      {/* Equivalence */}
      <p className='text-gray-800 mt-2'>➝ Cela équivaut à :</p>
      <ul className='mt-8 flex flex-col gap-3 items-start'>
        <li className='flex items-center gap-4 text-sm'>
          <Image
            src={Diesel}
            alt='Diesel'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          0,3 litre d&apos;essence consommé
        </li>
        <li className='flex items-center gap-4 text-sm'>
          <Image
            src={Heater}
            alt='Time'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          3 heures de chauffage d&apos;une maison moyenne
        </li>
        <li className='flex items-center gap-4 text-sm'>
          <Image
            src={Recycle}
            alt='Recycle'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          0,4 kg de déchets ménagers incinérés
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
      <Button className='w-full mt-auto font-semibold bg-secondary hover:bg-primary py-6 px-3 cursor-pointer rounded-md text-white '>
        COMPARER AVEC D&apos;AUTRES MODES
        <Image src={CompareArrow} alt='Time' className='w-5 h-5 ml-2.5' />
      </Button>
    </div>
  );
}
