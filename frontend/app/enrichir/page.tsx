"use client";
import { z } from "zod";
import { useCallback, useEffect, useMemo, useState } from "react";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter } from "next/navigation";
import { toast } from "@/components/ui/use-toast";
import apiClient from "@/lib/axios";
import NaiveRadio from "@/components/forms/NaiveRadio";

const validationSchema = z.object({
  typeInformation: z.string().min(1, "Le type d'information est requis"),
  ville: z.string().optional(),
  co2Generation: z.string().optional(),
  sourceInformation: z.string().optional(),
  voiture: z.string().optional(),
  co2Emission: z.string().optional(),
});

type FormData = z.infer<typeof validationSchema>;

export default function EnrichirPage() {
  const { push } = useRouter();
  const [selectedType, setSelectedType] = useState("Emission électrique locale");

  const handleFormSubmit = useCallback(async (data: FormData) => {
    try {
      const response = await apiClient.post("/environmental-data", data);

      if (response.status === 200) {
        toast({
          title: "Données soumises",
          description: "Merci pour votre contribution !",
        });

        push("/"); // Redirect to the home page or another relevant page
      }
    } catch (error: any) {
      console.error("Error during data submission:", error);
      toast({
        title: "Erreur de soumission",
        description:
          error.response?.data?.message ||
          "Une erreur est survenue lors de la soumission des données",
        variant: "destructive",
      });
    }
  }, [push]);

  const fields = useMemo(() => {
  return selectedType === "Emission électrique locale"
      ? [
          {
            name: "ville",
            label: "Ville",
            type: "text",
            placeholder: "e.g. Lyon",
          },
          {
            name: "co2Generation",
            label: "Génération CO2 pour la ville",
            type: "text",
            placeholder: "e.g. 10 g/kWh",
          },
          {
            name: "sourceInformation",
            label: "Source d'information",
            type: "text",
            placeholder: "e.g. insee.fr",
            optional : true,
          },
        ]
      : [
          {
            name: "voiture",
            label: "Votre voiture",
            type: "text",
            placeholder: "e.g. Peugeot 3008",
          },
          {
            name: "co2Emission",
            label: "Émission de CO2",
            type: "text",
            placeholder: "e.g. 140 g/km",
          },
          {
            name: "sourceInformation",
            label: "Source d'information",
            type: "text",
            placeholder: "e.g. insee.fr",
            optional : true,
          },
        ]
      }, [selectedType]);

      console.log("selectedType", selectedType);
  return (
    <Container className="w-full h-full mt-8 md:mt-12 items-center justify-center gap-12 py-5 md:py-8">
      <Container>
        <Heading>Partager vos données environnementales</Heading>
        <SubHeading>
          Contribuez à notre base de données écologique
        </SubHeading>
      </Container>
      <NaiveRadio
        name="typeInformation"
        label="Type d'information"
        value={selectedType}
        onChange={(e) => setSelectedType(e.target.value)}
        options={[
          { value: "Emission électrique locale", label: "Émission électrique locale" },
          { value: "Emission voiture", label: "Émission voiture" },
        ]}
      />
      <FormRenderer
        validationSchema={validationSchema}
        //@ts-ignore
        fields={fields}
        handleFormSubmit={handleFormSubmit}
        initialValues={{ typeInformation: "Emission électrique locale" }}
        readOnly={false}
        className="w-full max-w-md"
        disableSubmit={true}
      />
    </Container>
  );
}