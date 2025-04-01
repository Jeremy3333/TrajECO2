"use client";

import { Facebook, Instagram, Twitter, Youtube } from "lucide-react";
import Image from "next/image";
import { Button } from "@/components/ui/button";

export default function Home() {
  return (
    <main>
      {/* Hero Section */}
      <section className='pt-8 pb-5 px-4 sm:px-6 lg:px-8 max-w-7xl mx-auto'>
        <div className='grid grid-cols-1 lg:grid-cols-2 gap-12 items-center'>
          <div className='relative'>
            <Image
              src='/images/hero.svg'
              alt='Sustainable Transportation'
              // fill
              width={1000}
              height={667}
            />
          </div>
          <div className='-mt-24'>
            <h1 className='text-5xl leading-normal font-bold text-gray-900 mb-6 dark:text-white'>
              Optimisez vos trajets avec TrajECO2
            </h1>
            <p className='text-xl text-gray-600 mb-8 dark:text-gray-300'>
              Comparez les émissions de CO<sub>2</sub> de vos trajets et
              choisissez le transport le plus écologique
            </p>
            <div className='flex flex-col sm:flex-row gap-4'>
              <Button
                className='bg-secondary hover:bg-primary text-lg py-6 rounded-xl text-white'
                variant={"default"}
              >
                Calculer mes émissions
              </Button>
              <Button
                variant='outline'
                className='text-lg py-6 rounded-xl border-2 border-secondary hover:border-primary'
              >
                Comparer les trajets
              </Button>
            </div>
          </div>
        </div>
      </section>

      {/* Features Section */}

      <div className='max-w-7xl mx-auto mt-8 lg:mt-24'>
        <h2 className='text-3xl font-bold text-center mb-12'>
          Nos fonctionnalités
        </h2>
        <div className='grid grid-cols-1 md:grid-cols-3 gap-8 mt-3 lg:mt-12'>
          <FeatureCard
            iconSrc='/icons/co2.png'
            iconAlt='CO2'
            title='Réduisez votre empreinte carbone'
            description={
              <>
                Comparez les émissions de CO<sub>2</sub> de différents modes de
                transport pour vos trajets quotidiens et faites des choix plus
                responsables pour la planète.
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
                CO
                <sub>2</sub> pour chaque option de transport afin de prendre des
                décisions éclairées.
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
      </div>
      {/* Footer */}
      {/* <footer className='bg-white border-t'>
        <div className='max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12'>
          <div className='flex flex-col md:flex-row justify-between items-center'>
            <div className='flex space-x-6 mb-6 md:mb-0'>
              <Link href='#' className='text-gray-400 hover:text-gray-500'>
                <Instagram className='h-6 w-6' />
              </Link>
              <Link href='#' className='text-gray-400 hover:text-gray-500'>
                <Facebook className='h-6 w-6' />
              </Link>
              <Link href='#' className='text-gray-400 hover:text-gray-500'>
                <Twitter className='h-6 w-6' />
              </Link>
              <Link href='#' className='text-gray-400 hover:text-gray-500'>
                <Youtube className='h-6 w-6' />
              </Link>
            </div>
            <div className='flex flex-wrap justify-center space-x-6'>
              <Link href='#' className='text-gray-500 hover:text-gray-900'>
                Vie privée
              </Link>
              <Link href='#' className='text-gray-500 hover:text-gray-900'>
                Conditions d&apos;utilisation
              </Link>
              <Link href='#' className='text-gray-500 hover:text-gray-900'>
                Autres projets
              </Link>
              <Link href='#' className='text-gray-500 hover:text-gray-900'>
                Centre d&apos;aide
              </Link>
            </div>
            <div className='mt-6 md:mt-0'>
              <p className='text-gray-500'>© TrajEco- Tous droits réservés</p>
            </div>
          </div>
        </div>
      </footer> */}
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
    <div className='p-4'>
      <div className='w-12 h-12 mb-4'>
        <Image
          src={iconSrc}
          alt={iconAlt}
          width={48}
          height={48}
          priority={iconAlt === "CO2"}
        />
      </div>
      <h3 className='text-xl font-semibold mb-3'>{title}</h3>
      <p className='text-gray-600'>{description}</p>
    </div>
  );
};
