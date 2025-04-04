// app/carte/page.tsx
"use client";

import dynamic from "next/dynamic";

// Dynamically import the CarteClient component with SSR disabled
const CarteClient = dynamic(
  () => import("@/app/carte/CarteComponent"),
  { ssr: false } // This prevents the component from being rendered on the server
);

export default function CartePage() {
  return <CarteClient />;
}