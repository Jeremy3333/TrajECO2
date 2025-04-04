"use client";
import { z } from "zod";
import FormRenderer from "../components/forms/FormRenderer";
import { moyensTransportOptions } from "@/lib/utils";
import { Heading, SubHeading } from "../components/common/Heading";
import Container from "../components/common/Container";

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
  async function handleFormSubmit(data: FormData) {
    console.log(data);
  }

  return (
    <Container className='w-full items-center justify-center gap-12 py-5 md:py-8'>
      <Container >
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
