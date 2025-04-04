import type { Metadata } from "next";
import { Montserrat } from "next/font/google";
import "./globals.css";
import AppLayout from "./components/layout/AppLayout";
import ThemeProvider from "./theme/theme-provider";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import QueryProvider from "./provider/QueryProvider";

const montserrat = Montserrat({
  subsets: ["latin"],
  variable: "--font-montserrat",
  weight: ["400", "500", "600", "700", "800", "900"],
});

export const metadata: Metadata = {
  title: "TrajEco",
  description:
    "Une plateforme collaborative permettant aux utilisateurs de calculer, comparer et réduire les émissions de CO₂ des différents modes de transport pour leurs trajets.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang='en' suppressHydrationWarning>
      <body className={montserrat.className}>
        <QueryProvider>
          <ThemeProvider
            attribute='class'
            defaultTheme='system'
            enableSystem
            disableTransitionOnChange
          >
            <AppLayout>{children}</AppLayout>
          </ThemeProvider>
        </QueryProvider>
      </body>
    </html>
  );
}
