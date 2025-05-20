"use client";

import Image from "next/image";
import { Button } from "@/components/ui/button";
import { Heading, SubHeading } from "@/components/common/Heading";
import Container from "@/components/common/Container";
import { useRouter } from "next/navigation";
import { useCallback } from "react";

export default function Home() {
  const { push } = useRouter();

  const navigateToCalculTrajet = useCallback(() => {
    push("/calcul-trajet");
  }, [push]);
  
  return (
    <main className="flex flex-col w-full mx-auto pb-8 md:pb-16 lg:pb-20">
      {/* Hero Section */}
      <section className="w-full  dark:from-gray-800 dark:to-gray-900 py-8 sm:py-12 md:py-16">
        <Container className="max-w-7xl px-4 sm:px-6 lg:px-8 mx-auto">
          <div className="flex flex-col md:flex-row gap-6 md:gap-8 lg:gap-12 items-center">
            <div className="w-full md:w-1/2 order-2 md:order-1">
              <Container className="items-center md:items-start gap-3 md:gap-4">
                <Heading className="text-2xl sm:text-3xl md:text-4xl lg:text-5xl leading-tight font-bold text-primary dark:text-highlight/90 text-center md:text-left">
                  Optimisez vos trajets avec TrajECO<sub>2</sub>
                </Heading>
                <SubHeading className="text-sm sm:text-base md:text-lg text-gray-600 mb-4 md:mb-6 dark:text-gray-300 text-center md:text-left max-w-xl">
                  Comparez les équivalents de CO<sub>2</sub> de vos trajets et
                  choisissez le transport le plus écologique
                </SubHeading>
                <div className="flex flex-col sm:flex-row gap-3 sm:gap-4 w-full">
                  <Button
                    className="w-full sm:w-auto bg-secondary hover:bg-primary text-base py-5 px-6 sm:py-6 sm:px-8 rounded-xl text-white font-medium shadow-sm transition-colors"
                    variant={"default"}
                    onClick={navigateToCalculTrajet}
                  >
                    Calculer mes émissions
                  </Button>
                  <Button
                    variant={"default"}
                    className="w-full sm:w-auto text-base py-5 px-6 sm:py-6 sm:px-8 rounded-xl bg-highlight hover:bg-highlight_dark hover:text-accent dark:bg-highlight/80 dark:hover:bg-highlight/90 dark:text-gray-900 font-medium transition-colors"
                  >
                    Comparer les trajets
                  </Button>
                </div>
              </Container>
            </div>
            <div className="w-full md:w-1/2 order-1 md:order-2 mb-6 md:mb-0">
              <div className="relative w-full h-[200px] xs:h-[250px] sm:h-[300px] md:h-[350px] lg:h-[400px]">
                <Image
                  src="/images/hero.svg"
                  alt="Sustainable Transportation"
                  fill
                  style={{ objectFit: "contain" }}
                  priority
                  className="transform scale-90 sm:scale-100"
                />
              </div>
            </div>
          </div>
        </Container>
      </section>

      {/* Features Section */}
      <section className="w-full py-10 md:py-16">
        <Container className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-8 md:mb-12">
            <Heading className="text-xl sm:text-2xl md:text-3xl leading-relaxed font-bold">
              Nos fonctionnalités
            </Heading>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 md:gap-8 lg:gap-10">
            <FeatureCard
              iconSrc="/icons/co2.png"
              iconAlt="CO2"
              title="Réduisez votre empreinte carbone"
              description={
                <>
                  Comparez les émissions de CO<sub>2</sub> de différents modes
                  de transport pour vos trajets quotidiens et faites des choix
                  plus responsables pour la planète.
                </>
              }
            />

            <FeatureCard
              iconSrc="/icons/stopwatch.png"
              iconAlt="Rapid"
              title="Estimation rapide"
              description={
                <>
                  Obtenez instantanément une évaluation précise des émissions de
                  CO<sub>2</sub> pour chaque option de transport afin de prendre
                  des décisions éclairées.
                </>
              }
            />

            <FeatureCard
              iconSrc="/icons/database.png"
              iconAlt="Database"
              title="Contribuez à notre base de données"
              description="Enrichissez notre plateforme collaborative en partageant des
                informations sur les émissions des véhicules et transports publics
                de votre région."
            />
          </div>
        </Container>
      </section>
    </main>
  );
}

type FeatureCardProps = {
  iconSrc: string;
  iconAlt: string;
  title: string;
  description: React.ReactNode;
};

const FeatureCard = ({
  iconSrc,
  iconAlt,
  title,
  description,
}: FeatureCardProps) => {
  return (
    <div className="flex flex-col items-center h-full rounded-xl px-4 sm:px-5 py-6 hover:ring-2 hover:ring-primary hover:shadow-md transition-all duration-200 ease-in-out bg-background-light/50 dark:bg-gray-800/50 dark:hover:bg-gray-800">
      <div className="mb-4 sm:mb-5">
        <div className="p-2 sm:p-3 rounded-full w-16 h-16 sm:w-20 sm:h-20 md:w-24 md:h-24 flex items-center justify-center">
          <Image
            src={iconSrc}
            alt={iconAlt}
            width={96}
            height={96}
            className="w-full h-full object-contain dark:filter dark:invert"
            priority={iconAlt === "CO2"}
          />
        </div>
      </div>
      <h3 className="text-base sm:text-lg md:text-xl text-primary dark:text-highlight/90 font-semibold mb-2 sm:mb-3 text-center">{title}</h3>
      <p className="text-gray-600 dark:text-gray-300 text-sm sm:text-base leading-relaxed text-center">{description}</p>
    </div>
  );
};
