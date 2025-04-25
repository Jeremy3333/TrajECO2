"use client";
import { z } from "zod";
import { useCallback, useState, useEffect } from "react";
import FormRenderer from "@/components/forms/FormRenderer";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter, useSearchParams } from "next/navigation";
import { toast } from "@/components/ui/use-toast";
import apiClient from "@/lib/axios";
import { Button } from "@/components/ui/button";
import { Loader2 } from "lucide-react";
import { useUserStore } from "@/store/userStore";

const validationSchema = z.object({
  otp: z
    .string()
    .min(1, "Le code de vérification est requis")
    .length(6, "Le code de vérification doit contenir 6 chiffres")
    .regex(/^\d+$/, "Le code de vérification ne peut contenir que des chiffres"),
});

type FormData = z.infer<typeof validationSchema>;

export default function VerifyEmail() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const email = searchParams.get("email");
  const [isResending, setIsResending] = useState(false);
  const [countdown, setCountdown] = useState(0);
  const userStore = useUserStore();

  // Handle countdown timer
  useEffect(() => {
    if (countdown > 0) {
      const timer = setTimeout(() => setCountdown(countdown - 1), 1000);
      return () => clearTimeout(timer);
    }
  }, [countdown]);

  // Redirect if no email is provided
  useEffect(() => {
    if (!email) {
      toast({
        title: "Erreur",
        description: "Adresse email manquante. Veuillez vous inscrire à nouveau.",
        variant: "destructive",
      });
      router.push("/signup");
    }
  }, [email, router]);

  const handleFormSubmit = useCallback(
    async (data: FormData) => {
      try {
        const response = await apiClient.post("/api/otp/verify", {
          email,
          otp: data.otp,
        });

        if (response.data.success) {
          toast({
            title: "Email vérifié",
            description: "Votre email a été vérifié avec succès. Vous pouvez maintenant vous connecter.",
          });
          userStore.setEmailVerified(true);
          router.push("/login");
        } else {
          toast({
            title: "Erreur de vérification",
            description: response.data.message || "Code de vérification invalide ou expiré.",
            variant: "destructive",
          });
        }
      } catch (error: any) {
        console.error("Error verifying email:", error);
        toast({
          title: "Erreur de vérification",
          description: error.response?.data?.message || "Une erreur est survenue lors de la vérification de votre email.",
          variant: "destructive",
        });
      }
    },
    [email, router, userStore]
  );

  const handleResendOtp = useCallback(async () => {
    if (countdown > 0) return;
    
    setIsResending(true);
    try {
      const response = await apiClient.post("/api/otp/send", { email });
      
      if (response.data.success) {
        toast({
          title: "Code envoyé",
          description: "Un nouveau code de vérification a été envoyé à votre adresse email.",
        });
        setCountdown(60); // 60 seconds cooldown
      } else {
        toast({
          title: "Erreur",
          description: response.data.message || "Impossible d'envoyer le code de vérification.",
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

  if (!email) {
    return null; // Will redirect in useEffect
  }

  return (
    <Container className="w-full items-center justify-center gap-8 py-5 md:py-8">
      <Container>
        <Heading>Vérification de l&apos;email</Heading>
        <SubHeading>
          Un code de vérification a été envoyé à <span className="font-medium">{email}</span>
        </SubHeading>
      </Container>
      
      <FormRenderer
        validationSchema={validationSchema}
        fields={[
          {
            name: "otp",
            label: "Code de vérification",
            type: "otp",
            placeholder: "Entrez le code à 6 chiffres",
          },
        ]}
        handleFormSubmit={handleFormSubmit}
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
