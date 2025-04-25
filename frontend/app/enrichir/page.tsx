"use client";
import { z } from "zod";
import { useCallback } from "react";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter } from "next/navigation";
import { toast } from "@/components/ui/use-toast";
import apiClient from "@/lib/axios";

const validationSchema = z.object({
  typeInformation: z.string().min(1, "Le type d'information est requis"),
  ville: z.string().min(1, "La ville est requise"),
  co2Generation: z.string().min(1, "La génération CO2 est requise"),
  sourceInformation: z.string().optional(),
});

type FormData = z.infer<typeof validationSchema>;

export default function EnrichirPage() {
  const { push } = useRouter();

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

  return (
    <Container className="w-full h-full mt-8 md:mt-12 items-center justify-center gap-12 py-5 md:py-8">
      <Container>
        <Heading>Partager vos données environnementales</Heading>
        <SubHeading>
          Contribuez à notre base de données écologique
        </SubHeading>
      </Container>
      <FormRenderer
        validationSchema={validationSchema}
        fields={[
          {
            name: "typeInformation",
            label: "Type d'information",
            type: "radio",
            options: [
              { label: "Emission électrique locale", value: "Emission électrique locale" },
              { label: "Données de mon véhicule", value: "Données de mon véhicule" },
            ],
          },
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
          },
        ]}
        handleFormSubmit={handleFormSubmit}
        initialValues={{}}
        readOnly={false}
        className="w-full max-w-md"
      />
    </Container>
  );
}