"use client";

import { ReactNode, useCallback, useMemo, useEffect, useState } from "react";
import Navbar from "../Navbar";
import { redirect, usePathname } from "next/navigation";
import { NavItem } from "@/app/types/navigation";
import ThemeToggle from "../ThemeToggle";

const navigation: NavItem[] = [
  { name: "Accueil", href: "/", current: true },
  { name: "Carte", href: "/carte", current: false },
  { name: "Enrichir", href: "/enrichir", current: false },
  { name: "Contact", href: "/contact", current: false },
] as const;

export default function AppLayout({ children }: { children: ReactNode }) {
  const pathname = usePathname();

  const handleLogout = useCallback(() => {
    // -> Remove user session
    redirect("/");
  }, []);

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
    <div className='flex flex-col min-h-screen bg-gray-50 dark:bg-gray-900'>
      <Navbar navigation={memoizedNavigation} />
      <main className='flex-grow container mx-auto px-4 sm:px-6 lg:px-8 py-8'>
        {children}
      </main>
      <div className='fixed bottom-4 right-4'>
        <ThemeToggle />
      </div>
      <footer className='bg-[#6C8E6B] text-white py-6'>
        <div className='container mx-auto px-4 sm:px-6 lg:px-8 text-center'>
          <p>© 2025 TrajEco. Tous droits réservés.</p>
        </div>
      </footer>
    </div>
  );
}
