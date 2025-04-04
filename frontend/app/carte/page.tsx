"use client";

import { useEffect, useState } from "react";
import {
  MapContainer,
  TileLayer,
  Marker,
  Polyline,
  useMap,
  Popup,
} from "react-leaflet";
import "leaflet/dist/leaflet.css";
import L from "leaflet";
import Container from "../components/common/Container";
import { Heading, SubHeading } from "../components/common/Heading";
import Bicycle from "@/public/icons/bike.svg";
import Heater from "@/public/icons/heater.svg";
import Tram from "@/public/icons/tram.svg";
import Recycle from "@/public/icons/recycle.svg";
import TimeLight from "@/public/icons/time_light.svg";
import RoadFill from "@/public/icons/road_fill.svg";
import Diesel from "@/public/icons/diesel.svg";
import CompareArrow from "@/public/icons/compare_arrow.svg";
import Image from "next/image";
import { Button } from "../components/ui/button";
import { useQuery } from "@tanstack/react-query";

function MapUpdater({ bounds }) {
  const map = useMap();
  useEffect(() => {
    if (bounds) map.fitBounds(bounds);
  }, [bounds, map]);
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
  const [startMarker, setStartMarker] = useState(null);
  const [endMarker, setEndMarker] = useState(null);
  const [route, setRoute] = useState(null);
  const [mapBounds, setMapBounds] = useState(null);

  const { isPending, error, data } = useQuery({
    queryKey: ["repoData"],
    queryFn: () =>
      fetch("https://api.github.com/repos/TanStack/query").then((res) =>
        res.json()
      ),
  });

  useEffect(() => {
    delete L.Icon.Default.prototype._getIconUrl;
    L.Icon.Default.mergeOptions({
      iconRetinaUrl: "/leaflet/marker-icon-2x.png",
      iconUrl: "/leaflet/marker-icon.png",
      shadowUrl: "/leaflet/marker-shadow.png",
    });

    setMapBounds(
      L.latLngBounds([
        [48.85837, 2.294481],
        [48.8606, 2.3376],
      ])
    );
  }, []);

  return (
    <div className='relative h-auto w-full flex flex-col my-7'>
      {/* Header */}
      <Container className='text-center'>
        <Heading>Résultats de votre trajet</Heading>
        <SubHeading>
          Visualisez l'impact environnemental de votre déplacement
        </SubHeading>
      </Container>

      {/* Main Content */}
      <Container className='flex flex-col lg:flex-row lg:gap-x-5 gap-y-5 lg:px-6 px-3 mt-12'>
        {/* Sidebar (Collapsible on Small Screens) */}
        <TripCO2Results />

        {/* Map (Always Full Width) */}
        <div className='relative h-[500px] lg:h-[600px] w-full flex-1 mb-12'>
          <MapContainer
            center={[48.85837, 2.294481]}
            zoom={13}
            className='w-full h-[600px] rounded-lg'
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
            {mapBounds && <MapUpdater bounds={mapBounds} />}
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
          0,3 litre d'essence consommé
        </li>
        <li className='flex items-center gap-4 text-sm'>
          <Image
            src={Heater}
            alt='Time'
            className='w-6 h-6'
            width={24}
            height={24}
          />
          3 heures de chauffage d'une maison moyenne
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
          Saviez-vous qu'en optant pour le vélo, vos émissions de CO₂ seraient
          de 0g ?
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
        COMPARER AVEC D'AUTRES MODES
        <Image src={CompareArrow} alt='Time' className='w-5 h-5 ml-2.5' />
      </Button>
    </div>
  );
}
