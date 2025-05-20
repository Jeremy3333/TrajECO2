"use client";

import { useState, useEffect } from "react";
import Container from "@/components/common/Container";
import { Heading } from "@/components/common/Heading";
import FormRenderer from "@/components/forms/FormRenderer";
import { z } from "zod";
import { useUserStore } from "@/store/userStore";
import { getUserProfile, updateUserEmail } from "@/lib/api/user";
import { useRouter } from "next/navigation";
import { Button } from "@/components/ui/button";
import { toast } from "@/components/ui/use-toast";
import { Loader2, Edit, Lock, User, Mail, Shield } from "lucide-react";
import { Card, CardContent, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";

// Utility function for combining class names
function classNames(...classes: string[]) {
  return classes.filter(Boolean).join(" ");
}

// Schéma de validation pour la mise à jour de l'email
const emailUpdateSchema = z.object({
  email: z.string().email("Veuillez entrer une adresse email valide"),
});

type EmailUpdateForm = z.infer<typeof emailUpdateSchema>;

export default function ProfilePage() {
  const { isAuthenticated, username } = useUserStore();
  const [profile, setProfile] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [editMode, setEditMode] = useState(false);
  const router = useRouter();

  // Récupérer le profil utilisateur
  useEffect(() => {
    const fetchProfile = async () => {
      if (!isAuthenticated || !username) {
        router.push("/login");
        return;
      }

      try {
        setLoading(true);
        const userData = await getUserProfile(username);
        setProfile(userData);
      } catch (error: any) {
        toast({
          title: "Erreur",
          description: error.message || "Impossible de récupérer votre profil",
          variant: "destructive",
        });
      } finally {
        setLoading(false);
      }
    };

    fetchProfile();
  }, [isAuthenticated, username, router]);

  // Gérer la mise à jour de l'email
  const handleEmailUpdate = async (data: EmailUpdateForm) => {
    if (!username) return;

    try {
      await updateUserEmail(username, data.email);
      
      toast({
        title: "Email mis à jour",
        description: "Veuillez vérifier votre nouvel email. Un code de vérification a été envoyé.",
      });
      
      // Rediriger vers la page de vérification d'email
      router.push(`/verify-email?email=${encodeURIComponent(data.email)}`);
    } catch (error: any) {
      toast({
        title: "Erreur",
        description: error.message || "Erreur lors de la mise à jour de l'email",
        variant: "destructive",
      });
    }
  };

  // Gérer la réinitialisation du mot de passe
  const handlePasswordReset = async () => {
    if (!profile?.email) {
      toast({
        title: "Erreur",
        description: "Impossible de trouver votre email",
        variant: "destructive",
      });
      return;
    }

    try {
      // Vérifier d'abord si l'email existe et s'il n'y a pas de limitation de taux
      const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080'}/password-reset/reset-request`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email: profile.email }),
      });

      const data = await response.json();

      if (!response.ok) {
        // Vérifier si c'est un problème de limitation de taux ou d'email incorrect
        if (data.message && data.message.includes("rate")) {
          toast({
            title: "Limitation de taux",
            description: "Vous avez fait trop de demandes. Veuillez réessayer plus tard.",
            variant: "destructive",
          });
        } else {
          toast({
            title: "Erreur",
            description: data.message || "Erreur lors de la réinitialisation du mot de passe",
            variant: "destructive",
          });
        }
        return;
      }

      // Si tout va bien, rediriger vers la page de réinitialisation
      router.push(`/reset-password?email=${encodeURIComponent(profile.email)}`);
      
      toast({
        title: "Demande envoyée",
        description: "Un code de réinitialisation a été envoyé à votre adresse email.",
      });
    } catch (error: any) {
      console.error("Erreur lors de la réinitialisation du mot de passe:", error);
      toast({
        title: "Erreur",
        description: "Impossible de contacter le serveur. Veuillez réessayer plus tard.",
        variant: "destructive",
      });
    }
  };

  if (loading) {
    return (
      <Container className="flex min-h-[70vh] items-center justify-center">
        <div className="flex flex-col items-center gap-4">
          <Loader2 className="h-12 w-12 animate-spin text-primary" />
          <p className="text-lg font-medium">Chargement de votre profil...</p>
        </div>
      </Container>
    );
  }

  return (
    <Container className="py-8">
      <div className="mx-auto max-w-3xl">
        <Heading className="mb-6 text-center">Mon Profil</Heading>

        <Card className="mb-8 shadow-md">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <User className="h-5 w-5" />
              Informations Personnelles
            </CardTitle>
          </CardHeader>
          <CardContent>
            {!editMode ? (
              <div className="space-y-4">
                <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
                  <div className="space-y-2">
                    <p className="text-sm font-medium text-muted-foreground">Nom d&apos;utilisateur</p>
                    <p className="flex items-center gap-2 font-medium">
                      <User className="h-4 w-4 text-primary dark:invert" />
                      {profile?.login}
                    </p>
                  </div>
                  <div className="space-y-2">
                    <p className="text-sm font-medium text-muted-foreground">Email</p>
                    <p className="flex items-center gap-2 font-medium">
                      <Mail className="h-4 w-4 text-primary dark:invert" />
                      {profile?.email}
                      {profile?.emailVerified ? (
                        <span className="rounded-full bg-green-100 px-2 py-0.5 text-xs font-medium text-green-800">
                          Vérifié
                        </span>
                      ) : (
                        <span className="rounded-full bg-yellow-100 px-2 py-0.5 text-xs font-medium text-yellow-800">
                          Non vérifié
                        </span>
                      )}
                    </p>
                  </div>
                  <div className="space-y-2">
                    <p className="text-sm font-medium text-muted-foreground">Rôle</p>
                    <p className="flex items-center gap-2 font-medium">
                      <Shield className="h-4 w-4 text-primary dark:invert" />
                      {profile?.type || "Utilisateur"}
                    </p>
                  </div>
                  <div className="space-y-2">
                    <p className="text-sm font-medium text-muted-foreground">Mot de passe</p>
                    <p className="flex items-center gap-2 font-medium">
                      <Lock className="h-4 w-4 text-primary dark:invert" />
                      ••••••••
                    </p>
                  </div>
                </div>
              </div>
            ) : (
              <FormRenderer
                fields={[
                  {
                    name: "email",
                    label: "Email",
                    type: "email",
                    placeholder: "Entrez votre nouvel email",
                    defaultValue: profile?.email,
                    required: true,
                  },
                ]}
                validationSchema={emailUpdateSchema}
                initialValues={{ email: profile?.email }}
                handleFormSubmit={handleEmailUpdate}
                className="w-full"
                hasGridLayout={false}
              />
            )}
          </CardContent>
          <CardFooter className="flex flex-col gap-3 sm:flex-row sm:justify-between">
            <Button
              variant={editMode ? "outline" : "default"}
              onClick={() => setEditMode(!editMode)}
              className={classNames(
                "w-full sm:w-auto cursor-pointer",
                editMode 
                  ? "border-gray-300 text-gray-700 hover:bg-gray-100 dark:border-gray-600 dark:text-gray-300 dark:hover:bg-gray-800" 
                  : "bg-primary text-white hover:bg-primary/90 dark:bg-primary  dark:hover:bg-primary/90"
              )}
            >
              <Edit className="mr-2 h-4 w-4" />
              {editMode ? "Annuler" : "Modifier mon email"}
            </Button>
            <Button
              variant="outline"
              onClick={() => router.push(`/reset-password?email=${encodeURIComponent(profile?.email || "")}`)}
              className="w-full sm:w-auto hover:bg-gray-100 dark:hover:bg-gray-800 cursor-pointer"
            >
              <Lock className="mr-2 h-4 w-4" />
              Réinitialiser mon mot de passe
            </Button>
          </CardFooter>
        </Card>
      </div>
    </Container>
  );
}
