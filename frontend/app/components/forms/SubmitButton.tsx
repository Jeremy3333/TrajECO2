"use client";

import Loading from "../common/Loading";
import { cn } from "@/app/lib/utils";
import { Button } from "../ui/button";
import { useFormContext } from "react-hook-form";

const SubmitButton = ({
  title = "Envoyer",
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

  const {formState: {
    isSubmitting
  }} = useFormContext()

  console.log("isSubmitting", isSubmitting);

  return (
    <Button
      className={cn(
        "py-5 px-3 text-sm font-semibold",
        fullWidth ? "w-full" : "",
        variant === "solid"
          ? "bg-secondary text-white hover:bg-primary cursor-pointer"
          : "border border-primary text-primry hover:bg-blue-50",
        disabled && "opacity-50 cursor-not-allowed",
        className
      )}
      disabled={disabled || isSubmitting}
      type='submit'
    >
      <span className='flex items-center gap-2'>{title}</span>
      {loading && <Loading />}
    </Button>
  );
};

export default SubmitButton;
