import Image from "next/image";
import Link from "next/link";

export default function NotFound() {
    return (
        <div className="flex flex-col items-center h-screen text-center">
            <Image
                src={"/images/404.svg"}
                alt={"Page not found"}
                width={500}
                height={500}
                className='w-96 h-auto dark:invert'
            />
            <h1 className='text-4xl leading-normal font-bold text-gray-900 mb-3 dark:text-white'>
                Page non trouvée
            </h1>
            <p className='text-gray-700 mb-6 dark:text-gray-300'>
                Désolé, la page que vous recherchez n&#39;existe pas ou a été déplacée.
            </p>

            <Link href='/' className='text-primary font-semibold dark:text-accent hover:underline'>
                Retour à l&#39;accueil
            </Link>
        </div>
    );
}
 