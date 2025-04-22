"use client";
import { z } from "zod";
import FormRenderer from "@/components/forms/FormRenderer";
import { moyensTransportOptions } from "@/lib/utils";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouteStore } from "@/store/routeStore";
import { calculateTrajetData, transportModeMapping } from "@/lib/api/trajet";
import { useRouter } from "next/navigation";

const validationSchema = z.object({
  pointDepart: z.string().min(1, "Le point de départ est requis"),
  pointArrive: z.string().min(1, "Le point d'arrivée est requis"),
  typeTrajet: z.enum(["terrestre", "maritime"], {
    errorMap: () => ({ message: "Le type de trajet est requis" }),
  }),
  moyenTransport: z.enum(
    [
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
    ],
    {
      errorMap: () => ({ message: "Le moyen de transport est requis" }),
    }
  ),
});

type FormData = z.infer<typeof validationSchema>;

export default function CalculTrajet() {
  const { setTrajetData } = useRouteStore();
  const { push } = useRouter();
  async function handleFormSubmit(data: FormData) {
    try {
      const [departCoords, arriveCoords] = await Promise.all([
        getCoordinates(data.pointDepart),
        getCoordinates(data.pointArrive),
      ]);

      console.log("Departure coordinates:", departCoords);
      console.log("Arrival coordinates:", arriveCoords);

      const routeDate = await calculateTrajetData(
        departCoords as [number, number],
        arriveCoords as [number, number],
        data.moyenTransport as any
      );

      if (
        !routeDate ||
        !routeDate.features ||
        routeDate.features.length === 0
      ) {
        console.error("No route data found");
        return;
      }

      setTrajetData({
        startCoords: departCoords as [number, number],
        endCoords: arriveCoords as [number, number],
        distance: routeDate?.features[0]?.properties?.summary
          ?.distance as number,
        duration: routeDate?.features[0]?.properties?.summary
          ?.duration as number,
        emissions: 0,
        routeGeometry: routeDate?.features[0],
        transportMode: transportModeMapping[data.moyenTransport] as any,
      });

      push("/carte");

      // Continue with the rest of your logic using these coordinates
    } catch (error) {
      console.error("Error geocoding addresses:", error);
    }

    async function getCoordinates(address: string) {
      const response = await fetch(
        `https://nominatim.openstreetmap.org/search?format=json&limit=1&q=${encodeURIComponent(
          address
        )}`
      );
      const data = await response.json();

      if (data.length > 0) {
        return [parseFloat(data[0].lon), parseFloat(data[0].lat)]; // Note: ORS uses [lon, lat] format
      }
      throw new Error("Address not found");
    }
  }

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
            type: "text",
            placeholder: "Entrez le point de départ",
          },
          {
            name: "pointArrive",
            label: "Point d'arrivée",
            type: "text",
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
            options: moyensTransportOptions,
          },
        ]}
        handleFormSubmit={handleFormSubmit}
        initialValues={{}}
        readOnly={false}
        className='w-full max-w-md'
        hasGridLayout={false}
        updating={false}
      />
    </Container>
  );
}
