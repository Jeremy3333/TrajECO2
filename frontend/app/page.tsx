"use client";

import Image from "next/image";
import { Button } from "@/components/ui/button";
import { Heading, SubHeading } from "./components/common/Heading";
import Container from "./components/common/Container";
import { useRouter } from "next/navigation";
import { useCallback } from "react";

export default function Home() {
  const { push } = useRouter();

  const navigateToCalculTrajet = useCallback(() => {
    push("/calcul-trajet");
  }, [push]);
  
  return (
    <main className='w-full mx-auto'>
      {/* Hero Section */}
      <Container className='max-w-7xl px-4 sm:px-6 lg:px-8 mx-auto py-5 md:py-12 '>
        <div className='flex flex-col md:flex-row gap-8 md:gap-12 items-center'>
          <div className='w-full md:w-1/2'>
            <div className='relative w-full h-[250px] sm:h-[300px] md:h-[350px] lg:h-[400px]'>
              <Image
                src='/images/hero.svg'
                alt='Sustainable Transportation'
                fill
                style={{ objectFit: "contain" }}
                priority
              />
            </div>
          </div>
          <div className='w-full md:w-1/2'>
            <Container className='items-center md:items-start gap-2.5'>
              <Heading className='text-xl md:text-3xl leading-tight font-bold text-primary dark:text-highlight'>
                Optimisez vos trajets avec TrajEco
              </Heading>
              <SubHeading className='text-sm md:text-base text-gray-600 mb-6 dark:text-gray-300'>
                Comparez les émissions de CO<sub>2</sub> de vos trajets et
                choisissez le transport le plus écologique
              </SubHeading>
              <Container className='flex-col sm:flex-row gap-4 w-full'>
                <Button
                  className='w-full sm:w-auto bg-secondary hover:bg-primary text-base md:text-lg py-4 px-6 rounded-xl text-white font-medium shadow-sm transition-colors'
                  variant={"default"}
                  onClick={navigateToCalculTrajet}
                >
                  Calculer mes émissions
                </Button>
                <Button
                  variant='outline'
                  className='w-full sm:w-auto text-base md:text-lg py-4 px-6 rounded-xl border border-secondary hover:border-primary hover:ring ring-primary font-medium transition-colors'
                >
                  Comparer les trajets
                </Button>
              </Container>
            </Container>
          </div>
        </div>
      </Container>

      {/* Features Section */}
      <section className='py-6 md:py-12'>
        <Container className='max-w-7xl mx-auto px-4 sm:px-6 lg:px-8'>
          <div className='text-center mb-12'>
            <Heading className='text-2xl md:text-3xl font-bold'>
              Nos fonctionnalités
            </Heading>
          </div>
          <div className='grid grid-cols-1 md:grid-cols-3 gap-8 lg:gap-12'>
            <FeatureCard
              iconSrc='/icons/co2.png'
              iconAlt='CO2'
              title='Réduisez votre empreinte carbone'
              description={
                <>
                  Comparez les émissions de CO<sub>2</sub> de différents modes
                  de transport pour vos trajets quotidiens et faites des choix
                  plus responsables pour la planète.
                </>
              }
            />

            <FeatureCard
              iconSrc='/icons/stopwatch.png'
              iconAlt='Rapid'
              title='Estimation rapide'
              description={
                <>
                  Obtenez instantanément une évaluation précise des émissions de
                  CO<sub>2</sub> pour chaque option de transport afin de prendre
                  des décisions éclairées.
                </>
              }
            />

            <FeatureCard
              iconSrc='/icons/database.png'
              iconAlt='Database'
              title='Contribuez à notre base de données'
              description='Enrichissez notre plateforme collaborative en partageant des
                informations sur les émissions des véhicules et transports publics
                de votre région.'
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
    <div className='bg-white dark:bg-gray-800 rounded-xl p-6 shadow-sm hover:shadow-md transition-shadow'>
      <div className='mb-5'>
        <div className='bg-gray-100 dark:bg-gray-700 p-3 rounded-full w-14 h-14 flex items-center justify-center'>
          <Image
            src={iconSrc}
            alt={iconAlt}
            width={28}
            height={28}
            priority={iconAlt === "CO2"}
          />
        </div>
      </div>
      <h3 className='text-xl font-semibold mb-3'>{title}</h3>
      <p className='text-gray-600 dark:text-gray-300'>{description}</p>
    </div>
  );
};
