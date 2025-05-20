"use client";
import { z } from "zod";
import { useCallback } from "react";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter } from "next/navigation";
import { toast } from "@/components/ui/use-toast";
import Link from "next/link";
import apiClient from "@/lib/axios";

const validationSchema = z
  .object({
    login: z
      .string()
      .min(1, "Le nom d'utilisateur est requis")
      .regex(
        /^[a-zA-Z0-9_]+$/,
        "Le nom d'utilisateur ne peut contenir que des lettres, des chiffres et des underscores"
      )
      .min(3, "Le nom d'utilisateur doit contenir au moins 3 caractères")
      .max(20, "Le nom d'utilisateur ne peut pas dépasser 20 caractères"),
    email: z
      .string()
      .min(1, "L'adresse email est requise")
      .email("Veuillez entrer une adresse email valide"),
    password: z
      .string()
      .min(1, "Le mot de passe est requis")
      .min(4, "Le mot de passe doit contenir au moins 4 caractères"),
    confirmPassword: z.string().min(1, "Veuillez confirmer votre mot de passe"),
  })
  .refine((data) => data.password === data.confirmPassword, {
    message: "Les mots de passe ne correspondent pas",
    path: ["confirmPassword"],
  });

type FormData = z.infer<typeof validationSchema>;

export default function SignUp() {
  const { push } = useRouter();

  const handleFormSubmit = useCallback(
    async (data: FormData) => {
      try {
        const response = await apiClient.post("/users", {
          login: data.login,
          email: data.email,
          password: data.password,
          type: "NORMAL",
        });

        if (response.data.success) {
          toast({
            title: "Inscription réussie",
            description: "Un code de vérification a été envoyé à votre adresse email.",
          });

          // Redirect to email verification page with email parameter
          push(`/verify-email?email=${encodeURIComponent(data.email)}`);
        } else {
          toast({
            title: "Erreur d'inscription",
            description: response.data.message || "Une erreur est survenue lors de l'inscription",
            variant: "destructive",
          });
        }
      } catch (error: any) {
        console.error("Error during signup:", error);
        toast({
          title: "Erreur d'inscription",
          description:
            error.response?.data?.message ||
            error.message ||
            "Une erreur est survenue lors de l'inscription",
          variant: "destructive",
        });
      }
    },
    [push]
  );

  return (
    <Container className='w-full h-full mt-8 md:mt-12 items-center justify-center gap-12 py-5 md:py-8'>
      <Container>
        <Heading>Créer un compte</Heading>
        <SubHeading>
          Inscrivez-vous pour accéder à toutes les fonctionnalités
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
            name: "email",
            label: "Adresse email",
            type: "email",
            placeholder: "Entrez votre adresse email",
          },
          {
            name: "password",
            label: "Mot de passe",
            type: "password",
            placeholder: "Créez un mot de passe",
          },
          {
            name: "confirmPassword",
            label: "Confirmer le mot de passe",
            type: "password",
            placeholder: "Confirmez votre mot de passe",
          },
        ]}
        handleFormSubmit={handleFormSubmit}
        initialValues={{}}
        readOnly={false}
        className='w-full max-w-md'
      />
      <div className='mt-4 text-center'>
        <p>
          Déjà un compte?{" "}
          <Link
            href='/login'
            className='text-blue-600 font-semibold hover:underline'
          >
            Connectez-vous
          </Link>
        </p>
      </div>
    </Container>
  );
}
