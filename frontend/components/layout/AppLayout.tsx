"use client";

import { ReactNode, useEffect, useMemo } from "react";
import Navbar from "./Navbar";
import { usePathname, useRouter } from "next/navigation";
import { NavItem } from "@/app/types/navigation";
import ThemeToggle from "@/app/theme/theme-toggle";
import { useUserStore } from "@/store/userStore";

const publicRoutes = [
  "/",
  "/login",
  "/signup",
  "/carte",
  "/calcul-trajet",
  "/contact",
];

const navigation: NavItem[] = [
  { name: "Accueil", href: "/", current: true },
  { name: "Calculer mon trajet", href: "/calcul-trajet", current: true },
  { name: "Carte", href: "/carte", current: false },
  { name: "Enrichir", href: "/enrichir", current: false, protected: true },
  // { name: "Contact", href: "/contact", current: false }, // Added Contact navigation item
] as const;

export default function AppLayout({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const { syncFromCookie, isAuthenticated } = useUserStore();

  // Load authentication state from cookie and handle redirection
  useEffect(() => {
    // Sync auth state from cookie when component mounts
    syncFromCookie();

    // Check if the current route requires authentication
    const isPublicRoute = publicRoutes.includes(pathname);

    // If user is not authenticated and trying to access a protected route, redirect to login
    if (!isAuthenticated && !isPublicRoute) {
      router.push("/login");
    }
  }, [syncFromCookie, isAuthenticated, pathname, router]);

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

  return (
    <div className='flex flex-col min-h-screen bg-accent dark:bg-gray-900'>
      <Navbar navigation={memoizedNavigation} />

      {/* Main content with proper padding to prevent footer overlap */}
      <main className='flex-grow pb-16'>{children}</main>

      <div className='fixed bottom-4 right-4 z-10'>
        <ThemeToggle />
      </div>

      {/* Footer with higher z-index to ensure it's above map components */}
      <footer className='bg-primary text-white py-6 z-20 relative'>
        <div className='flex flex-col lg:flex-row items-center justify-between max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-4 md:space-y-0'>
          <div className='flex flex-wrap justify-center gap-4 text-xs md:text-sm mb-6 lg:mb-0'>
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
            © 2025 TrajEco. Tous droits réservés.
          </p>
        </div>
      </footer>
    </div>
  );
}
