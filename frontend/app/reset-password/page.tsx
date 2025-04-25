"use client";
import { z } from "zod";
import { useCallback, useState, useEffect } from "react";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter } from "next/navigation";
import { toast } from "@/components/ui/use-toast";
import apiClient from "@/lib/axios";
import { Button } from "@/components/ui/button";
import { Loader2 } from "lucide-react";

// Step 1: Initial email form
const emailValidationSchema = z.object({
  email: z
    .string()
    .min(1, "L'adresse email est requise")
    .email("Veuillez entrer une adresse email valide"),
});

// Step 2: OTP and new password form
const resetValidationSchema = z.object({
  otp: z
    .string()
    .min(1, "Le code de vérification est requis")
    .length(6, "Le code de vérification doit contenir 6 chiffres")
    .regex(/^\d+$/, "Le code de vérification ne peut contenir que des chiffres"),
  newPassword: z
    .string()
    .min(1, "Le nouveau mot de passe est requis")
    .min(4, "Le mot de passe doit contenir au moins 4 caractères"),
  confirmPassword: z.string().min(1, "Veuillez confirmer votre mot de passe"),
}).refine((data) => data.newPassword === data.confirmPassword, {
  message: "Les mots de passe ne correspondent pas",
  path: ["confirmPassword"],
});

type EmailFormData = z.infer<typeof emailValidationSchema>;
type ResetFormData = z.infer<typeof resetValidationSchema>;

export default function ResetPassword() {
  const router = useRouter();
  const [step, setStep] = useState<1 | 2>(1);
  const [email, setEmail] = useState("");
  const [isResending, setIsResending] = useState(false);
  const [countdown, setCountdown] = useState(0);
  const [emailError, setEmailError] = useState<string | null>(null);

  // Handle countdown timer
  useEffect(() => {
    let timer: NodeJS.Timeout;
    if (countdown > 0) {
      timer = setTimeout(() => setCountdown(countdown - 1), 1000);
    }
    return () => {
      if (timer) clearTimeout(timer);
    };
  }, [countdown]);

  // Step 1: Handle email submission
  const handleEmailSubmit = useCallback(
    async (data: EmailFormData) => {
      // Clear any previous errors
      setEmailError(null);
      
      try {
        const response = await apiClient.post("/api/password/reset-request", {
          email: data.email,
        });

        if (response.data.success) {
          toast({
            title: "Code envoyé",
            description: "Un code de réinitialisation a été envoyé à votre adresse email.",
          });
          setEmail(data.email);
          setStep(2);
          setCountdown(60); // Start countdown for resend button
        } else {
          setEmailError(response.data.message || "Une erreur est survenue lors de la demande de réinitialisation.");
          toast({
            title: "Erreur",
            description: response.data.message || "Une erreur est survenue lors de la demande de réinitialisation.",
            variant: "destructive",
          });
        }
      } catch (error: any) {
        console.error("Error requesting password reset:", error);
        
        // Check if the error is due to email not being registered
        if (error.response?.data?.message?.includes("not be registered")) {
          const errorMsg = "Aucun compte n'existe avec cette adresse email.";
          setEmailError(errorMsg);
          toast({
            title: "Email non trouvé",
            description: errorMsg,
            variant: "destructive",
          });
        } else {
          // For security reasons, don't reveal specific errors
          const errorMsg = "Une erreur est survenue lors de la demande de réinitialisation.";
          setEmailError(errorMsg);
          toast({
            title: "Erreur",
            description: errorMsg,
            variant: "destructive",
          });
        }
      }
    },
    []
  );

  // Step 2: Handle OTP and new password submission
  const handleResetSubmit = useCallback(
    async (data: ResetFormData) => {
      try {
        const response = await apiClient.post("/api/password/reset-complete", {
          email,
          otp: data.otp,
          newPassword: data.newPassword,
        });

        if (response.data.success) {
          toast({
            title: "Mot de passe réinitialisé",
            description: "Votre mot de passe a été réinitialisé avec succès. Vous pouvez maintenant vous connecter.",
          });
          router.push("/login");
        } else {
          toast({
            title: "Erreur de réinitialisation",
            description: response.data.message || "Code de vérification invalide ou expiré.",
            variant: "destructive",
          });
        }
      } catch (error: any) {
        console.error("Error resetting password:", error);
        toast({
          title: "Erreur de réinitialisation",
          description: error.response?.data?.message || "Une erreur est survenue lors de la réinitialisation de votre mot de passe.",
          variant: "destructive",
        });
      }
    },
    [email, router]
  );

  // Handle resend OTP
  const handleResendOtp = useCallback(async () => {
    if (countdown > 0) return;
    
    setIsResending(true);
    try {
      const response = await apiClient.post("/api/password/reset-request", { email });
      
      if (response.data.success) {
        toast({
          title: "Code envoyé",
          description: "Un nouveau code de réinitialisation a été envoyé à votre adresse email.",
        });
        setCountdown(60); // 60 seconds cooldown
      } else {
        toast({
          title: "Erreur",
          description: response.data.message || "Impossible d'envoyer le code de réinitialisation.",
          variant: "destructive",
        });
      }
    } catch (error: any) {
      console.error("Error resending OTP:", error);
      toast({
        title: "Erreur",
        description: error.response?.data?.message || "Une erreur est survenue lors de l'envoi du code.",
        variant: "destructive",
      });
    } finally {
      setIsResending(false);
    }
  }, [email, countdown]);

  return (
    <Container className="w-full items-center justify-center gap-8 py-5 md:py-8">
      <Container>
        <Heading>Réinitialisation du mot de passe</Heading>
        {step === 1 ? (
          <SubHeading>
            Entrez votre adresse email pour recevoir un code de réinitialisation
          </SubHeading>
        ) : (
          <SubHeading>
            Un code de réinitialisation a été envoyé à <span className="font-medium">{email}</span>
          </SubHeading>
        )}
      </Container>
      
      {step === 1 ? (
        <>
          {emailError && (
            <div className="w-full max-w-md mb-4 p-3 border border-red-300 bg-red-50 rounded-md text-red-800">
              <p className="text-sm font-medium flex items-center">
                <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 mr-2" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                </svg>
                {emailError}
              </p>
            </div>
          )}
          <FormRenderer
            validationSchema={emailValidationSchema}
            fields={[
              {
                name: "email",
                label: "Adresse email",
                type: "email",
                placeholder: "Entrez votre adresse email",
              },
            ]}
            handleFormSubmit={handleEmailSubmit}
            initialValues={{}}
            readOnly={false}
            className="w-full max-w-md"
            hasGridLayout={false}
          />
        </>
      ) : (
        <>
          <FormRenderer
            validationSchema={resetValidationSchema}
            fields={[
              {
                name: "otp",
                label: "Code de vérification",
                type: "otp",
                placeholder: "Entrez le code à 6 chiffres",
              },
              {
                name: "newPassword",
                label: "Nouveau mot de passe",
                type: "password",
                placeholder: "Créez un nouveau mot de passe",
              },
              {
                name: "confirmPassword",
                label: "Confirmer le mot de passe",
                type: "password",
                placeholder: "Confirmez votre nouveau mot de passe",
              },
            ]}
            handleFormSubmit={handleResetSubmit}
            initialValues={{}}
            readOnly={false}
            className="w-full max-w-md"
            hasGridLayout={false}
          />
          
          <div className="flex flex-col items-center gap-2">
            <p className="text-sm text-gray-600">
              Vous n&apos;avez pas reçu de code ?
            </p>
            <Button
              type="button"
              variant="outline"
              onClick={handleResendOtp}
              disabled={isResending || countdown > 0}
              className="mt-1"
            >
              {isResending ? (
                <>
                  <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                  Envoi en cours...
                </>
              ) : countdown > 0 ? (
                `Renvoyer le code (${countdown}s)`
              ) : (
                "Renvoyer le code"
              )}
            </Button>
          </div>
        </>
      )}
      
      <div className="mt-4 text-center">
        <p>
          Retour à la{" "}
          <a href="/login" className="text-blue-600 font-semibold hover:underline">
            connexion
          </a>
        </p>
      </div>
    </Container>
  );
}