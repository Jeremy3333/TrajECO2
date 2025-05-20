"use client";
import { z } from "zod";
import { useCallback } from "react";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter } from "next/navigation";
import { toast } from "@/components/ui/use-toast";
import apiClient from "@/lib/axios";

// Placeholder: Replace with your actual JWT user extraction logic
function getUserFromJWT() {
  // Get JWT token from cookies and extract the 'sub' claim
  const token = document.cookie
    .split("; ")
    .find((row) => row.startsWith("token="))
    ?.split("=")[1];

  if (!token) return null;

  // Decode JWT payload
  function parseJwt(token: string) {
    try {
      const base64Url = token.split(".")[1];
      const base64 = base64Url.replace(/-/g, "+").replace(/_/g, "/");
      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split("")
          .map((c) => "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2))
          .join("")
      );
      return JSON.parse(jsonPayload);
    } catch {
      return null;
    }
  }

  const payload = parseJwt(token);
  if (!payload || !payload.sub) return null;
  return payload.sub;
}
const validationSchema = z.object({
  mode: z.string().min(1, "Veuillez sélectionner un mode de transport"),
  vehicleName: z.string().optional(),
  co2Emission: z.string().optional(),
});

type FormData = z.infer<typeof validationSchema>;

export default function EnrichirPage() {
  const { push } = useRouter();

  const handleFormSubmit = useCallback(async (data: FormData) => {
    try {
      const user = getUserFromJWT();
      if (!user) {
        toast({
          title: "Utilisateur non authentifié",
          description: "Veuillez vous connecter pour soumettre des données.",
          variant: "destructive",
        });
        return;
      }

      const payload = {
        ...data,
        user,
      };

      const response = await apiClient.post("/emissions", payload);

      if (response.status === 200) {
        toast({
          title: "Données soumises",
          description: "Merci pour votre contribution !",
        });
        push("/");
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

  const fields = [
    {
      name: "mode",
      label: "Mode de transport",
      type: "select",
      options: [
        { label: "Bus", value: "bus" },
        { label: "Métro", value: "subway" },
        { label: "Train", value: "train" },
        { label: "Tram", value: "tram" },
        { label: "Vélo", value: "bicycling" },
        { label: "Marche", value: "walking" },
        { label: "Voiture", value: "driving" },
      ],
      placeholder: "Sélectionnez un mode",
      required: true,
    },
    {
      name: "vehicleName",
      label: "Nom du véhicule",
      type: "text",
      placeholder: "e.g. Peugeot 3008",
    },
    {
      name: "co2Emission",
      label: "Émission de CO2",
      type: "text",
      placeholder: "e.g. 140 g/km",
    },
  ];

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
        //@ts-ignore
        fields={fields}
        handleFormSubmit={handleFormSubmit}
        initialValues={{}}
        readOnly={false}
        className="w-full max-w-md"
      />
    </Container>
  );
}