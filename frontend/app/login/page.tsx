"use client";
import { z } from "zod";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter } from "next/navigation";
import { useUserStore } from "@/store/userStore";
import { useCallback, useState } from "react";
import apiClient from "@/lib/axios";
import { toast } from "@/components/ui/use-toast";
import { Button } from "@/components/ui/button";
import Link from "next/link";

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

export default function Login() {
  const { login } = useUserStore();
  const { push } = useRouter();
  const [unverifiedEmail, setUnverifiedEmail] = useState<string | null>(null);
  const [loginError, setLoginError] = useState<string | null>(null);

  const handleFormSubmit = useCallback(
    async (data: FormData) => {
      // Clear previous errors
      setLoginError(null);
      setUnverifiedEmail(null);
      
      try {
        const response = await apiClient.post("/users/login", {
          login: data.login,
          password: data.password,
        });

        if (response.data.success) {
          const token = response.headers["authorization"].split(" ")[1];
          if (token) {
            login(token, data.login);
            
            toast({
              title: "Connexion réussie",
              description: "Vous êtes maintenant connecté.",
            });

            push("/");
          } else {
            const errorMsg = "Token non trouvé dans les en-têtes de réponse";
            setLoginError(errorMsg);
            throw new Error(errorMsg);
          }
        } else {
          // Handle specific error messages
          if (response.data.message && response.data.message.includes("Email non vérifié")) {
            // Extract email from the response if available, or use a default message
            const emailMatch = response.data.message.match(/email\s+([^\s]+@[^\s]+)/i);
            const email = emailMatch ? emailMatch[1] : null;
            
            setUnverifiedEmail(email);
            
            const errorMsg = "Vous devez vérifier votre adresse email avant de vous connecter.";
            setLoginError(errorMsg);
            
            toast({
              title: "Email non vérifié",
              description: errorMsg,
              variant: "destructive",
            });
          } else {
            const errorMsg = response.data.message || "Identifiants incorrects";
            setLoginError(errorMsg);
            
            toast({
              title: "Erreur de connexion",
              description: errorMsg,
              variant: "destructive",
            });
          }
        }
      } catch (error: any) {
        console.error("Error during login:", error);
        
        // Check for email verification error
        if (error.response?.data?.message && error.response.data.message.includes("Email non vérifié")) {
          // Extract email from the error message if available
          const emailMatch = error.response.data.message.match(/email\s+([^\s]+@[^\s]+)/i);
          const email = emailMatch ? emailMatch[1] : data.login;
          
          setUnverifiedEmail(email);
          
          const errorMsg = "Vous devez vérifier votre adresse email avant de vous connecter. Un nouveau code a été envoyé.";
          setLoginError(errorMsg);
          
          toast({
            title: "Email non vérifié",
            description: errorMsg,
            variant: "destructive",
          });
        } else {
          const errorMsg = error.response?.data?.message || error.message || "Une erreur est survenue lors de la connexion";
          setLoginError(errorMsg);
          
          toast({
            title: "Erreur de connexion",
            description: errorMsg,
            variant: "destructive",
          });
        }
      }
    },
    [login, push]
  );

  const handleVerifyEmail = useCallback(() => {
    if (unverifiedEmail) {
      push(`/verify-email?email=${encodeURIComponent(unverifiedEmail)}`);
    }
  }, [unverifiedEmail, push]);

  return (
    <Container className='w-full items-center justify-center gap-12 py-5 md:py-8'>
      <Container>
        <Heading>Connexion</Heading>
        <SubHeading>
          Connectez-vous pour suivre votre empreinte carbone et optimiser vos
          trajets
        </SubHeading>
      </Container>
      
      {unverifiedEmail ? (
        <div className="flex flex-col items-center gap-4 w-full max-w-md">
          <div className="bg-amber-50 border border-amber-200 rounded-lg p-4 text-amber-800">
            <p className="font-medium mb-2">Email non vérifié</p>
            <p className="text-sm mb-4">
              Votre adresse email n&apos;a pas été vérifiée. Un nouveau code de vérification a été envoyé à votre adresse email.
            </p>
            <Button 
              onClick={handleVerifyEmail}
              className="w-full bg-amber-600 hover:bg-amber-700"
            >
              Vérifier mon email
            </Button>
          </div>
        </div>
      ) : (
        <>
          {loginError && (
            <div className="w-full max-w-md mb-4 p-3 border border-red-300 bg-red-50 rounded-md text-red-800">
              <p className="text-sm font-medium flex items-center">
                <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 mr-2" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                </svg>
                {loginError}
              </p>
            </div>
          )}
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
                placeholder: "Entrez votre mot de passe",
              },
            ]}
            handleFormSubmit={handleFormSubmit}
            initialValues={{}}
            readOnly={false}
            className='w-full max-w-md'
            hasGridLayout={false}
          />
        </>
      )}
      
      <Link href='/reset-password' className='text-blue-700 font-medium'>
        Mot de passe oublié ?
      </Link>
      <p>
        Pas encore de compte ?{" "}
        <Link href='/signup' className='text-blue-700 font-medium'>
          Inscription
        </Link>
      </p>
    </Container>
  );
}
