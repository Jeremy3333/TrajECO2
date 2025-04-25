"use client";
import Link from "next/link";
import Image from "next/image";
import { useCallback, useState, useEffect } from "react";
import { X, Menu, User, LogOut, Home, MapPin, Map, Database } from "lucide-react";
import { NavItem } from "@/types/navigation";
import { useUserStore } from "@/store/userStore";
import { Button } from "../ui/button";
import { usePathname } from "next/navigation";

function classNames(...classes: string[]) {
  return classes.filter(Boolean).join(" ");
}

export default function Navbar({ navigation }: { navigation: NavItem[] }) {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [scrolled, setScrolled] = useState(false);
  const { isAuthenticated, username, logout } = useUserStore();
  const pathname = usePathname();

  // Handle scroll effect
  useEffect(() => {
    const handleScroll = () => {
      setScrolled(window.scrollY > 10);
    };
    window.addEventListener("scroll", handleScroll);
    return () => window.removeEventListener("scroll", handleScroll);
  }, []);

  // Close mobile menu when route changes
  useEffect(() => {
    setMobileMenuOpen(false);
  }, [pathname]);

  const handleLogout = useCallback(() => {
    logout();
  }, [logout]);

  // Map navigation items to icons
  const getNavIcon = (name: string) => {
    switch (name.toLowerCase()) {
      case "accueil":
        return <Home className="h-4 w-4 mr-2" />;
      case "calculer mon trajet":
        return <MapPin className="h-4 w-4 mr-2" />;
      case "carte":
        return <Map className="h-4 w-4 mr-2" />;
      case "enrichir":
        return <Database className="h-4 w-4 mr-2" />;
      default:
        return null;
    }
  };

  return (
    <nav 
      className={classNames(
        'sticky top-0 z-50 bg-highlight dark:bg-[#1A1A1A] transition-all duration-300 w-full',
        scrolled ? 'shadow-md' : ''
      )}
    >
      <div className='mx-auto max-w-7xl px-4 sm:px-6 lg:px-8'>
        <div className='flex flex-1 h-16 items-center justify-between'>
          {/* Logo */}
          <div className='flex items-center'>
            <Link href='/' className='flex-shrink-0 group'>
              <div className='flex items-center gap-2.5 transition-transform duration-300 group-hover:scale-105'>
                <Image
                  src='/brand/logo.svg'
                  alt='TrajEco Logo'
                  width={40}
                  height={40}
                  priority
                  className='dark:invert transition-transform duration-300'
                />
                <Image
                  src='/brand/label.svg'
                  alt='TrajEco'
                  height={40}
                  width={100}
                  priority
                  className='dark:invert hidden xs:block transition-opacity duration-300'
                />
              </div>
            </Link>
          </div>

          {/* Desktop Navigation */}
          <div className='hidden md:block'>
            <div className='flex space-x-1 lg:space-x-4'>
              {navigation.map((item) => (
                <Link
                  key={item.name}
                  href={item.href}
                  className={classNames(
                    item.current
                      ? "bg-secondary text-white dark:bg-primary dark:text-[#1A1A1A]"
                      : "text-primary hover:bg-primary/10 dark:text-[#B8D8B8] dark:hover:bg-primary/20",
                    "rounded-md px-2 lg:px-3 py-2 text-sm font-medium transition-colors duration-200 flex items-center"
                  )}
                  aria-current={item.current ? "page" : undefined}
                >
                  {getNavIcon(item.name)}
                  <span>{item.name}</span>
                </Link>
              ))}
            </div>
          </div>

          {/* Authentication Buttons */}
          <div className='hidden md:block'>
            <div className='flex items-center space-x-2 lg:space-x-4'>
              {isAuthenticated ? (
                <>
                  <span className='text-primary dark:text-[#B8D8B8] px-2 lg:px-3 py-2 text-sm font-medium hidden lg:block'>
                    Bonjour, {username}
                  </span>
                  <Link
                    href='/profile'
                    className='text-primary hover:bg-primary/10 dark:text-[#B8D8B8] dark:hover:bg-primary/20 px-3 py-2 rounded-md text-sm font-medium transition-colors duration-200 flex items-center'
                  >
                    <User className="h-4 w-4 mr-2" />
                    <span className="hidden lg:inline">Mon profil</span>
                  </Link>
                  <Button
                    onClick={handleLogout}
                    className='bg-red-500 text-white hover:bg-red-600 dark:bg-red-700 dark:hover:bg-red-800 px-3 py-2 rounded-md text-sm font-medium transition-colors duration-200 flex items-center'
                  >
                    <LogOut className="h-4 w-4 lg:mr-2" />
                    <span className="hidden lg:inline">Déconnexion</span>
                  </Button>
                </>
              ) : (
                <>
                  <Link
                    href='/login'
                    className='text-primary hover:bg-secondary/10 dark:text-[#B8D8B8] dark:hover:bg-secondary/20 px-3 py-2 rounded-md text-sm font-medium transition-colors duration-200'
                  >
                    Se connecter
                  </Link>
                  <Link
                    href='/signup'
                    className='bg-secondary text-white dark:text-[#1A1A1A] px-3 py-2 rounded-md text-sm font-medium hover:bg-primary/90 transition-colors duration-200'
                  >
                    Cr&eacute;er un compte
                  </Link>
                </>
              )}
            </div>
          </div>

          {/* Mobile menu button */}
          <div className='flex md:hidden'>
            <button
              type='button'
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              className='inline-flex items-center justify-center rounded-md p-2 text-secondary dark:text-[#B8D8B8] hover:bg-secondary/10 dark:hover:bg-secondary/20 focus:outline-none transition-colors duration-200'
              aria-expanded={mobileMenuOpen}
            >
              <span className='sr-only'>
                {mobileMenuOpen ? 'Close main menu' : 'Open main menu'}
              </span>
              {mobileMenuOpen ? (
                <X className='h-6 w-6 transition-transform duration-200 rotate-90' aria-hidden='true' />
              ) : (
                <Menu className='h-6 w-6 transition-transform duration-200' aria-hidden='true' />
              )}
            </button>
          </div>
        </div>

        {/* Mobile menu */}
        <div 
          className={classNames(
            'md:hidden overflow-hidden transition-all duration-300 ease-in-out',
            mobileMenuOpen ? 'max-h-[500px] opacity-100' : 'max-h-0 opacity-0'
          )}
        >
          <div className='space-y-1 px-2 pt-2 pb-3'>
            {navigation.map((item) => (
              <Link
                key={item.name}
                href={item.href}
                className={classNames(
                  item.current
                    ? "bg-secondary text-white dark:bg-secondary dark:text-[#1A1A1A]"
                    : "text-secondary hover:bg-secondary/10 dark:text-[#B8D8B8] dark:hover:bg-secondary/20",
                  "block rounded-md px-3 py-2 text-base font-medium transition-colors duration-200 flex items-center"
                )}
                aria-current={item.current ? "page" : undefined}
              >
                {getNavIcon(item.name)}
                {item.name}
              </Link>
            ))}
          </div>
          <div className='border-t border-[#6C8E6B]/20 dark:border-[#6C8E6B]/30 pb-3 pt-4'>
            <div className='space-y-1 px-2'>
              {isAuthenticated ? (
                <>
                  <div className='block px-3 py-2 text-base font-medium text-secondary dark:text-[#B8D8B8] flex items-center'>
                    <User className="h-5 w-5 mr-2 text-primary dark:text-[#B8D8B8]" />
                    Bonjour, {username}
                  </div>
                  <Link
                    href='/profile'
                    className='block w-full text-left rounded-md px-3 py-2 text-base font-medium text-secondary hover:bg-secondary/10 dark:text-[#B8D8B8] dark:hover:bg-secondary/20 transition-colors duration-200 flex items-center'
                  >
                    <User className="h-5 w-5 mr-2" />
                    Mon profil
                  </Link>
                  <button
                    onClick={handleLogout}
                    className='block w-full text-left rounded-md px-3 py-2 text-base font-medium text-red-600 hover:bg-red-50 dark:text-red-400 dark:hover:bg-red-900/20 transition-colors duration-200 flex items-center'
                  >
                    <LogOut className="h-5 w-5 mr-2" />
                    Déconnexion
                  </button>
                </>
              ) : (
                <div className="flex flex-col space-y-2">
                  <Link
                    href='/login'
                    className='block rounded-md px-3 py-2 text-base font-medium text-secondary hover:bg-secondary/10 dark:text-[#B8D8B8] dark:hover:bg-secondary/20 transition-colors duration-200 w-full text-center'
                  >
                    Se connecter
                  </Link>
                  <Link
                    href='/signup'
                    className='block rounded-md px-3 py-2 text-base font-medium bg-secondary text-white dark:text-white hover:bg-secondary/90 transition-colors duration-200 w-full text-center'
                  >
                    Cr&eacute;er un compte
                  </Link>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </nav>
  );
}
