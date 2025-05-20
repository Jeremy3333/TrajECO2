"use client";
import { z } from "zod";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouteStore } from "@/store/routeStore";
import { getRouteData, getGeoCoordinates } from "@/lib/api/map";
import { useRouter } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import apiClient from "@/lib/axios";
import {VehicleEmission} from "@/types/api";

const validationSchema = z.object({
  pointDepart: z.string().min(1, "Le point de départ est requis"),
  pointArrive: z.string().min(1, "Le point d'arrivée est requis"),
  typeTrajet: z.enum(["terrestre", "maritime"], {
    errorMap: () => ({ message: "Le type de trajet est requis" }),
  }),
  moyenTransport: z.string()
});

type FormData = z.infer<typeof validationSchema>;

export default function CalculTrajet() {
  const { setTrajetData } = useRouteStore();
  const { push } = useRouter();

  const [vehicles, setVehicles] = useState<VehicleEmission[]>([]);

   useEffect(() => {
    apiClient.get("/emissions")
      .then(res => {
        console.log("Emissions data:", res.data);
        setVehicles(res.data);
      })
      .catch(err => {
        console.error("Error fetching emissions:", err);
      });
  }, []);

  const handleFormSubmit = useCallback(async (data: FormData) => {

    
    try {
      const [departCoords, arriveCoords] = await Promise.all([
        getGeoCoordinates(data.pointDepart),
        getGeoCoordinates(data.pointArrive),
      ]);
      const vehicle :any = vehicles.find(
        (vehicle) => vehicle.vehicleName === data.moyenTransport
      );
      console.log("Vehicle data:", vehicle);
      
      const routeData = await getRouteData(
        departCoords as [number, number],
        arriveCoords as [number, number],
        vehicle
      );
      

      if (
        !routeData ||
        !routeData.features ||
        routeData.features.length === 0
      ) {
        console.error("No route data found");
        return;
      }

      // Extract raw data for display
      const rawData = routeData.features[0].properties.rawData;
      
      const trajetDataToStore = {
        startCoords: departCoords as [number, number],
        endCoords: arriveCoords as [number, number],
        distance: routeData.features[0].properties.summary.distance,
        duration: routeData.features[0].properties.summary.duration,
        emissions: rawData.co2Emission,
        routeGeometry: routeData.features[0],
        transportMode: data.moyenTransport,
        // Add text versions for display
        distanceText: rawData.distanceText,
        durationText: rawData.durationText
      };
      
      // @ts-ignore
      setTrajetData(trajetDataToStore);

      // Navigate to the map page after a small delay to ensure state is updated
      setTimeout(() => {
        push("/carte");
      }, 100);
    } catch (error) {
      console.error("Error calculating route:", error);
    }
  }, [push, setTrajetData, vehicles]);

  return (
    <Container className='w-full items-center justify-center gap-12 py-5 md:py-8'>
      <Container>
        <Heading>Calculer l&rsquo;émission CO2 de son trajet</Heading>
        <SubHeading>
          Évaluez l&apos;empreinte carbone de vos trajets quotidiens
        </SubHeading>
      </Container>
      <FormRenderer
        validationSchema={validationSchema}
        fields={[
          {
            name: "pointDepart",
            label: "Point de départ",
            type: "address",
            placeholder: "Entrez le point de départ",
          },
          {
            name: "pointArrive",
            label: "Point d'arrivée",
            type: "address",
            placeholder: "Entrez le point d'arrivée",
          },
          {
            name: "typeTrajet",
            label: "Type de trajet",
            type: "select",
            options: [
              { value: "terrestre", label: "Terrestre" },
              { value: "maritime", label: "Maritime", disabled: true },
            ],
          },
          {
            name: "moyenTransport",
            label: "Moyen de transport",
            type: "select",
            options: vehicles.map((vehicle: any) => ({
              value: vehicle.vehicleName,
              label: vehicle.vehicleName,
            })),
            placeholder: "Sélectionnez un véhicule",
            required: true,
          },
        ]}
        handleFormSubmit={handleFormSubmit}
        initialValues={{}}
        readOnly={false}
        className='w-full max-w-md'
        hasGridLayout={false}
      />
    </Container>
  );
}
