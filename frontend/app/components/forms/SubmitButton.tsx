"use client";

import { PlaneTakeoff } from "lucide-react";
import Loading from "../common/Loading";
import { useMemo } from "react";
import { cn } from "@/app/lib/utils";
import { Button } from "../ui/button";

const SubmitButton = ({
  title = "Submit",
  disabled = false,
  hidden = false,
  loading = false,
  fullWidth = false,
  className = "",
  variant = "solid",
}: {
  disabled?: boolean;
  title?: string;
  hidden?: boolean;
  loading?: boolean;
  onSubmit?: () => void;
  fullWidth?: boolean;
  className?: string;
  variant?: "solid" | "outline";
}) => {
  if (hidden) return null;



  return (
    <Button
      className={cn(
        fullWidth ? "w-full" : "",
        variant === "solid"
          ? "bg-primary text-white hover:bg-primary_bold cursor-pointer"
          : "border border-primary text-primry hover:bg-blue-50",
        disabled && "opacity-50 cursor-not-allowed",
        className
      )}
      disabled={disabled}
      type="submit"
    >
      <span className="flex items-center gap-2">
        Envoyer
        <PlaneTakeoff className="text-xs opacity-70 transition-all group-hover:translate-x-1 group-hover:-translate-y-1" />
      </span>
      {loading && <Loading />}
    </Button>
  );
};

export default SubmitButton;
