// app/calcul-trajet/page.tsx
"use client";

import { z } from "zod";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouteStore } from "@/store/routeStore";
import { getRouteData, getGeoCoordinates } from "@/lib/api/map";
import { useRouter, useSearchParams } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import apiClient from "@/lib/axios";
import {VehicleEmission} from "@/types/api";

const validationSchema = z.object({
  pointDepart: z.string().min(1, "Le point de départ est requis"),
  pointArrivee: z.string().min(1, "Le point d'arrivée est requis"),
  typeTrajet: z.enum(["terrestre", "maritime"], {
    errorMap: () => ({ message: "Le type de trajet est requis" }),
  }),
  moyenTransport: z.string()
});

type FormData = z.infer<typeof validationSchema>;

export default function CalculTrajet() {
  const { setTrajetData } = useRouteStore();
  const { push } = useRouter();
  const searchParams = useSearchParams(); // Hook pour lire les paramètres d'URL

  // Nouveau state pour les valeurs initiales du formulaire
  const [initialFormValues, setInitialFormValues] = useState<FormData>({
    pointDepart: "",
    pointArrivee: "",
    typeTrajet: "terrestre", // Ou une autre valeur par défaut si tu en as une
    moyenTransport: "voiture", // Ou une autre valeur par défaut
  });

  // useEffect pour lire les paramètres d'URL et mettre à jour initialFormValues
  useEffect(() => {
    console.log("useEffect dans CalculTrajetPage est déclenché."); // Nouveau log

    const departParam = searchParams.get("depart");
    const arriveeParam = searchParams.get("arrivee");
    const typeTrajetParam = searchParams.get("typeTrajet");
    const openMoyenTransportParam = searchParams.get("openMoyenTransport");

    console.log("Paramètre 'depart' lu de l'URL:", departParam); // Nouveau log
    console.log("Paramètre 'arrivee' lu de l'URL:", arriveeParam); // Nouveau log
    console.log("Paramètre 'typeTrajet' lu de l'URL:", typeTrajetParam); // Nouveau log
    console.log("Paramètre 'openMoyenTransport' lu de l'URL:", openMoyenTransportParam); // Nouveau log

    const newInitialValues: Partial<FormData> = {};
    
    if (departParam) {
      newInitialValues.pointDepart = decodeURIComponent(departParam);
    }
    if (arriveeParam) {
      newInitialValues.pointArrivee = decodeURIComponent(arriveeParam);
    }
    if (typeTrajetParam) {
      const normalizedTypeTrajet = typeTrajetParam.toLowerCase() as "terrestre" | "maritime";
      if (validationSchema.shape.typeTrajet.options.includes(normalizedTypeTrajet)) {
        newInitialValues.typeTrajet = normalizedTypeTrajet;
      }
    }

    console.log("newInitialValues préparées :", newInitialValues); // Nouveau log

    setInitialFormValues((prevValues) => {
      const finalValues = {
        ...prevValues,
        ...newInitialValues,
      };
      console.log("Valeurs initiales finales du formulaire (initialFormValues):", finalValues); // Nouveau log
      return finalValues;
    });

  }, [searchParams]);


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
        getGeoCoordinates(data.pointArrivee),
      ]);
      const vehicle :any = vehicles.find(
        (vehicle) => vehicle.vehicleName === data.moyenTransport
      );
      console.log("Vehicle data:", vehicle);
      
      const routeData = await getRouteData(
        departCoords as [number, number],
        arriveCoords as [number, number],
        data.moyenTransport as any // Cast temporaire si TransportMode est plus large que data.moyenTransport
      );
      

      if (
        !routeData ||
        !routeData.features ||
        routeData.features.length === 0
      ) {
        console.error("No route data found");
        // Tu pourrais afficher un message d'erreur à l'utilisateur ici
        return;
      }

      // Extract raw data for display
      const rawData = routeData.features[0].properties.rawData;
      
      const trajetDataToStore = {
        origin: data.pointDepart,
        destination: data.pointArrivee,
        startCoords: departCoords as [number, number],
        endCoords: arriveCoords as [number, number],
        distance: routeData.features[0].properties.summary.distance,
        duration: routeData.features[0].properties.summary.duration,
        emissions: rawData.co2Emission,
        routeGeometry: routeData.features[0],
        transportMode: data.moyenTransport,
        // Add text versions for display
        distanceText: rawData.distanceText,
        durationText: rawData.durationText,
        type: data.typeTrajet, // AJOUTE CETTE LIGNE - Enregistre le type de trajet dans le store
      };
      
      // @ts-ignore
      setTrajetData(trajetDataToStore);

      // Navigate to the map page after a small delay to ensure state is updated
      setTimeout(() => {
        push("/carte");
      }, 100);
    } catch (error) {
      console.error("Error calculating route:", error);
      // Gérer l'erreur, par exemple, afficher un message à l'utilisateur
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
        key={`<span class="math-inline">\{initialFormValues\.pointDepart\}\-</span>{initialFormValues.pointArrivee}`}
        validationSchema={validationSchema}
        fields={[
          {
            name: "pointDepart",
            label: "Point de départ",
            type: "address",
            placeholder: "Entrez le point de départ",
          },
          {
            name: "pointArrivee", 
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
        initialValues={initialFormValues} // UTILISE LE NOUVEL ÉTAT ICI
        readOnly={false}
        className='w-full max-w-md'
        hasGridLayout={false}
      />
    </Container>
  );
}