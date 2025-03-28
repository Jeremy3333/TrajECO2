"use client";

import { PlaneTakeoff } from "lucide-react"
import Loading from "../common/Loading";
import { useMemo } from "react";
import { cn } from "@/app/lib/utils";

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

  const buttonClasses = useMemo(() => {
    const classes = {
      solid:
        "group flex items-center justify-center gap-2 h-[2.5rem] rounded-lg bg-royalgreen-600 px-3 py-2.5 text-sm font-semibold text-white shadow-sm hover:bg-royalgreen-700 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-royalgreen-600",
      outline:
        "group flex items-center justify-center gap-2 h-[2.5rem] rounded-lg border border-royalgreen-700 px-3 py-2.5 text-sm font-semibold text-royalgreen-700 shadow-sm bg-gray-100 hover:bg-gray-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-royalgreen-600",
    };

    return classes[variant];
  }, []);

  return (
    <button
      aria-disabled={disabled}
      disabled={disabled}
      type='submit'
      className={cn(
        buttonClasses,
        fullWidth ? " w-full" : "",
        disabled || loading ? "opacity-50" : "",
        className
      )}
    >
      <span className='flex items-center gap-2'>
        {title}
        <PlaneTakeoff className='text-xs opacity-70 transition-all group-hover:translate-x-1 group-hover:-translate-y-1' />
      </span>
      {loading && <Loading />}
    </button>
  );
};

export default SubmitButton;
