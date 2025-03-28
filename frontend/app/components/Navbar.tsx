"use client";
import Link from "next/link";
import Image from "next/image";
import { useState } from "react";
import { X, Menu } from "lucide-react";
import { NavItem } from "@/app/types/navigation";

function classNames(...classes: string[]) {
  return classes.filter(Boolean).join(" ");
}

export default function Navbar({ navigation }: { navigation: NavItem[] }) {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  return (
    <nav className='bg-[#F2EDE4] dark:bg-[#1A1A1A] transition-colors duration-300'>
      <div className='mx-auto max-w-7xl px-4 sm:px-6 lg:px-8'>
        <div className='flex h-16 items-center justify-between'>
          {/* Logo */}
          <div className='flex items-center'>
            <Link href='/' className='flex-shrink-0'>
              <div className='flex items-center gap-2.5'>
                <Image
                  src='/brand/logo.svg'
                  alt='TrajEco Logo'
                  width={40}
                  height={40}
                  priority
                />
                <Image
                  src='/brand/label.svg'
                  alt='TrajEco'
                  width={24}
                  height={24}
                  priority
                />
              </div>
            </Link>
          </div>

          {/* Desktop Navigation */}
          <div className='hidden sm:block'>
            <div className='flex space-x-4'>
              {navigation.map((item) => (
                <Link
                  key={item.name}
                  href={item.href}
                  className={classNames(
                    item.current
                      ? "bg-[#6C8E6B] text-white dark:bg-[#6C8E6B] dark:text-[#1A1A1A]"
                      : "text-[#6C8E6B] hover:bg-[#6C8E6B]/10 dark:text-[#B8D8B8] dark:hover:bg-[#6C8E6B]/20",
                    "rounded-md px-3 py-2 text-sm font-medium transition-colors duration-200"
                  )}
                  aria-current={item.current ? "page" : undefined}
                >
                  {item.name}
                </Link>
              ))}
            </div>
          </div>

          {/* Authentication Buttons */}
          <div className='hidden sm:block'>
            <div className='flex items-center space-x-4'>
              <Link
                href='/login'
                className='text-[#6C8E6B] hover:bg-[#6C8E6B]/10 dark:text-[#B8D8B8] dark:hover:bg-[#6C8E6B]/20 px-3 py-2 rounded-md text-sm font-medium transition-colors duration-200'
              >
                Se connecter
              </Link>
              <Link
                href='/signup'
                className='bg-[#6C8E6B] text-white dark:text-[#1A1A1A] px-3 py-2 rounded-md text-sm font-medium hover:bg-[#6C8E6B]/90 transition-colors duration-200'
              >
                Cr&eacute;er un compte
              </Link>
            </div>
          </div>

          {/* Mobile menu button */}
          <div className='flex sm:hidden'>
            <button
              type='button'
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              className='inline-flex items-center justify-center rounded-md p-2 text-[#6C8E6B] dark:text-[#B8D8B8] hover:bg-[#6C8E6B]/10 dark:hover:bg-[#6C8E6B]/20 focus:outline-none transition-colors duration-200'
            >
              <span className='sr-only'>Open main menu</span>
              {mobileMenuOpen ? (
                <X className='h-6 w-6' aria-hidden='true' />
              ) : (
                <Menu className='h-6 w-6' aria-hidden='true' />
              )}
            </button>
          </div>
        </div>

        {/* Mobile menu */}
        {mobileMenuOpen && (
          <div className='sm:hidden'>
            <div className='space-y-1 px-2 pt-2 pb-3'>
              {navigation.map((item) => (
                <Link
                  key={item.name}
                  href={item.href}
                  className={classNames(
                    item.current
                      ? "bg-[#6C8E6B] text-white dark:bg-[#6C8E6B] dark:text-[#1A1A1A]"
                      : "text-[#6C8E6B] hover:bg-[#6C8E6B]/10 dark:text-[#B8D8B8] dark:hover:bg-[#6C8E6B]/20",
                    "block rounded-md px-3 py-2 text-base font-medium transition-colors duration-200"
                  )}
                  aria-current={item.current ? "page" : undefined}
                >
                  {item.name}
                </Link>
              ))}
            </div>
            <div className='border-t border-[#6C8E6B]/20 dark:border-[#6C8E6B]/30 pb-3 pt-4'>
              <div className='space-y-1 px-2'>
                <Link
                  href='/login'
                  className='block rounded-md px-3 py-2 text-base font-medium text-[#6C8E6B] hover:bg-[#6C8E6B]/10 dark:text-[#B8D8B8] dark:hover:bg-[#6C8E6B]/20 transition-colors duration-200'
                >
                  Se connecter
                </Link>
                <Link
                  href='/signup'
                  className='block rounded-md px-3 py-2 text-base font-medium bg-[#6C8E6B] text-white dark:text-[#1A1A1A] hover:bg-[#6C8E6B]/90 transition-colors duration-200'
                >
                  Cr&eacute;er un compte
                </Link>
              </div>
            </div>
          </div>
        )}
      </div>
    </nav>
  );
}
