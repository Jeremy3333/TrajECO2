"use client";
import { MoonIcon, SunIcon } from "lucide-react";
import { useTheme } from "next-themes";
import { useCallback } from "react";

export default function ThemeToggle() {
  const { theme, setTheme } = useTheme();

  const handleThemeToggle = useCallback(() => {
    setTheme(theme === "light" ? "dark" : "light");
  }, [theme, setTheme]);

  return (
    <button
      onClick={handleThemeToggle}
      className='p-3 bg-gray-200 dark:bg-gray-800 text-black dark:text-white rounded-full shadow-lg transition-transform hover:scale-110 cursor-pointer'
    >
      {theme === "light" ? <SunIcon /> : <MoonIcon />}
    </button>
  );
}
