"use client";
import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useUserStore } from "@/store/userStore";

export default function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, syncFromCookie } = useUserStore();
  const router = useRouter();

  useEffect(() => {
    syncFromCookie();
    
    if (!isAuthenticated) {
      router.push("/login");
    }
  }, [isAuthenticated, router, syncFromCookie]);

  if (!isAuthenticated) {
    return null; // Or a loading indicator
  }

  return <>{children}</>;
}