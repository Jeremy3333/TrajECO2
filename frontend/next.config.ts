import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  output: "export",
  typescript: {
    ignoreBuildErrors: true,
  },
  reactStrictMode: false,
  images:{
    unoptimized: true,
  }
  /* config options here */
};

export default nextConfig;
