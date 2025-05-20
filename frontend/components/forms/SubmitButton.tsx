"use client";

import { useState, useEffect } from "react";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import { useFormContext } from "react-hook-form";
import { Loader2, Check, ArrowRight } from "lucide-react";

const SubmitButton = ({
  title = "Envoyer",
  disabled = false,
  hidden = false,
  loading = false,
  fullWidth = false,
  className = "",
  variant = "solid",
  icon = "none",
  successMessage,
}: {
  disabled?: boolean;
  title?: string;
  hidden?: boolean;
  loading?: boolean;
  onSubmit?: () => void;
  fullWidth?: boolean;
  className?: string;
  variant?: "solid" | "outline" | "ghost" | "gradient";
  icon?: "none" | "arrow" | "check";
  successMessage?: string;
}) => {
  const {
    formState: { isSubmitting, isSubmitSuccessful },
  } = useFormContext();
  const [showSuccess, setShowSuccess] = useState(false);
  
  useEffect(() => {
    if (isSubmitSuccessful && successMessage) {
      setShowSuccess(true);
      const timer = setTimeout(() => setShowSuccess(false), 2000);
      return () => clearTimeout(timer);
    }
  }, [isSubmitSuccessful, successMessage]);
  
  if (hidden) return null;

  const isLoading = loading || isSubmitting;
  const buttonContent = showSuccess ? successMessage || "Succès!" : title;

  // Determine which icon to show
  const getIcon = () => {
    if (isLoading) return <Loader2 className="h-4 w-4 animate-spin ml-2" />;
    if (showSuccess) return <Check className="h-4 w-4 ml-2" />;
    if (icon === "arrow") return <ArrowRight className="h-4 w-4 ml-2" />;
    if (icon === "check") return <Check className="h-4 w-4 ml-2" />;
    return null;
  };

  return (
    <Button
      className={cn(
        "relative py-2.5 px-4 font-medium rounded-md transition-all duration-200 overflow-hidden cursor-pointer",
        "transform hover:scale-[1.02] active:scale-[0.98]",
        fullWidth ? "w-full" : "",
        variant === "solid" && "bg-secondary text-white hover:bg-primary/90",
        variant === "outline" && "border-2 border-primary text-primary hover:bg-primary/10",
        variant === "ghost" && "bg-transparent text-primary hover:bg-primary/10",
        variant === "gradient" && "bg-gradient-to-r from-blue-500 to-indigo-600 text-white hover:from-blue-600 hover:to-indigo-700",
        (disabled || isLoading) && "opacity-70 cursor-not-allowed pointer-events-none",
        disabled && "cursor-not-allowed",
        isLoading && "relative",
        showSuccess && "bg-green-500 text-white",
        className
      )}
      disabled={disabled || isLoading}
      type='submit'
    >
      <span className={cn(
        'flex items-center justify-center gap-2 transition-all',
        (isLoading || showSuccess) && 'opacity-100',
      )}>
        {buttonContent}
        {getIcon()}
      </span>
    </Button>
  );
};

export default SubmitButton;
