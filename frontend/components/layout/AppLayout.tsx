"use client";

import { ReactNode, useEffect, useMemo } from "react";
import Navbar from "./Navbar";
import { usePathname, useRouter } from "next/navigation";
import { NavItem } from "@/types/navigation";
import ThemeToggle from "@/lib/theme/theme-toggle";
import { useUserStore } from "@/store/userStore";

const authenticatedRoutes = [
  "/enrichir",
  "/profile",
];

const navigation: NavItem[] = [
  { name: "Accueil", href: "/", current: true },
  { name: "Calculer mon trajet", href: "/calcul-trajet", current: true },
  { name: "Carte", href: "/carte", current: false },
  { name: "Enrichir", href: "/enrichir", current: false, protected: true },
  // git{ name: "Profil", href: "/profile", current: false, protected: true },
  // { name: "Contact", href: "/contact", current: false }, // Added Contact navigation item
] as const;

export default function AppLayout({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const { syncFromCookie, isAuthenticated, isLoading } = useUserStore();

  // Load authentication state from cookie
  useEffect(() => {
    // Sync auth state from cookie when component mounts
    syncFromCookie();
  }, [syncFromCookie]);

  // Handle redirection after authentication state is loaded
  useEffect(() => {
    // Only perform redirection check after loading is complete
    if (!isLoading) {
      console.log("Auth state loaded - isAuthenticated:", isAuthenticated);
      
      // Check if the current route requires authentication
      const isProtectedRoute = authenticatedRoutes.includes(pathname);

      // If user is not authenticated and trying to access a protected route, redirect to login
      if (!isAuthenticated && isProtectedRoute) {
        router.push("/login");
      }
    }
  }, [isLoading, isAuthenticated, pathname, router]);

  const memoizedNavigation = useMemo(() => {
    return navigation.map((item) => {
      const { href } = item;

      // Normalize both paths to handle cases like trailing slashes
      const normalizedPathname = pathname.endsWith("/")
        ? pathname
        : `${pathname}/`;
      const normalizedHref = href.endsWith("/") ? href : `${href}/`;

      // Check if the current pathname matches the item href
      const isActive = normalizedPathname === normalizedHref;

      return {
        ...item,
        current: isActive,
      };
    });
  }, [pathname]);

  if(isLoading) {
    return <main className='w-full h-full pt-12 flex items-center justify-center'>
      <div className='animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-primary dark:border-[#1A1A1A]'></div>
    </main>
  }

  return (
    <div className='flex flex-col min-h-screen bg-accent dark:bg-gray-900'>
      <Navbar navigation={memoizedNavigation} />
      <main className=''>{children}</main>
      <div className='fixed bottom-4 right-4'>
        <ThemeToggle />
      </div>
      <footer className='mt-auto bg-primary text-white py-6 pb-14 sm:pb-6'>
        <div className='flex flex-col lg:flex-row items-center justify-between max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-4 md:space-y-0'>
          <div className='flex justify-center space-x-6 text-xs md:text-sm mb-6 lg:mb-0'>
            <a href='#' className='hover:underline'>
              Vie privée
            </a>
            <a href='#' className='hover:underline'>
              Conditions d&rsquo;utilisation
            </a>
            <a href='#' className='hover:underline'>
              Autres projets
            </a>
            <a href='#' className='hover:underline'>
              Centre d&apos;aide
            </a>
          </div>
          <p className='text-xs sm:text-sm'>
            &copy; 2025 TrajEco. Tous droits réservés.
          </p>
        </div>
      </footer>
    </div>
  );
}
