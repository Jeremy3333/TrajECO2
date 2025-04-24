"use client";
import { z } from "zod";
import FormRenderer from "@/components/forms/FormRenderer";
import { moyensTransportOptions } from "@/lib/utils";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouteStore } from "@/store/routeStore";
// import { calculateTrajetData, transportModeMapping } from "@/api/trajet";
import { useRouter } from "next/navigation";
import { useUserStore } from "@/store/userStore";
import { useCallback } from "react";
import apiClient from "@/lib/axios";
import { toast } from "@/components/ui/use-toast";

const validationSchema = z.object({
  login: z
    .string()
    .min(1, "Le nom d'utilisateur est requis")
    .regex(
      /^[a-zA-Z0-9_]+$/,
      "Le nom d'utilisateur ne peut contenir que des lettres, des chiffres et des underscores"
    )
    .min(3, "Le nom d'utilisateur doit contenir au moins 3 caractères")
    .max(20, "Le nom d'utilisateur ne peut pas dépasser 20 caractères"),
  password: z
    .string()
    .min(1, "Le mot de passe est requis")
    .min(4, "Le mot de passe doit contenir au moins 4 caractères"),
});

type FormData = z.infer<typeof validationSchema>;

export default function CalculTrajet() {
  const { login } = useUserStore();
  const { push } = useRouter();

  const handleFormSubmit = useCallback(
    async (data: FormData) => {
      try {
        apiClient
          .post("/users/login", {
            login: data.login,
            password: data.password,
          })
          .then((response) => {
            if (response.status === 200) {
              const token = response.headers["authorization"];
              if (token) {
                login(token, data.login);
              } else {
                throw new Error(
                  "Token non trouvé dans les en-têtes de réponse"
                );
              }

              toast({
                title: "Connexion réussie",
                description: "Vous êtes maintenant connecté.",
              });

              push("/");
            }
          })
          .catch((error) => {
            console.error("Error during signup:", error);
            toast({
              title: "Erreur d'inscription",
              description:
                error.response?.data?.message ||
                "Une erreur est survenue lors de l'inscription",
              variant: "destructive",
            });
          });
      } catch (error: any) {
        console.error("Error during signup:", error);
        toast({
          title: "Erreur d'inscription",
          description:
            error.message || "Une erreur est survenue lors de l'inscription",
          variant: "destructive",
        });
      }
    },
    [login, push]
  );

  return (
    <Container className='w-full items-center justify-center gap-12 py-5 md:py-8'>
      <Container>
        <Heading>Connexion</Heading>
        <SubHeading>
          Connectez-vous pour suivre votre empreinte carbone et optimiser vos
          trajets
        </SubHeading>
      </Container>
      <FormRenderer
        validationSchema={validationSchema}
        fields={[
          {
            name: "login",
            label: "Nom d'utilisateur",
            type: "text",
            placeholder: "Entrez votre nom d'utilisateur",
          },
          {
            name: "password",
            label: "Mot de passe",
            type: "password",
            placeholder: "Créez un mot de passe",
          },
        ]}
        handleFormSubmit={handleFormSubmit}
        initialValues={{}}
        readOnly={false}
        className='w-full max-w-md'
        hasGridLayout={false}
      />
      <a href='/reset-password' className='text-blue-700 font-medium'>
        Mot de passe oublié ?
      </a>
      <p>
        Pas encore de compte ? ᠎
        <a href='/signup' className='text-blue-700 font-medium'>
          Inscription
        </a>
      </p>
    </Container>
  );
}
