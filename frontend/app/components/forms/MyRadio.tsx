import { ControllerRenderProps } from "react-hook-form";
import { cn } from "@/app/lib/utils";
import React from "react";

export type RadioOption = {
  value: string;
  label: string;
};

type MyRadioProps = {
  field: ControllerRenderProps;
  label: string;
  options: RadioOption[];
  error?: { message: string } | any;
  className?: string;
  orientation?: "horizontal" | "vertical";
  required?: boolean;
} & Omit<React.InputHTMLAttributes<HTMLInputElement>, "type">;

const MyRadio = ({
  field,
  label,
  options,
  error,
  className,
  orientation = "vertical",
  required = false,
  ...props
}: MyRadioProps) => {
  return (
    <div className={cn("flex flex-col gap-2", className)}>
      <label className="text-sm font-medium text-gray-700">
        {label}
        {required && <span className="text-red-500 ml-1">*</span>}
      </label>
      
      <div 
        className={cn(
          "flex gap-4 border border-dashed border-primary rounded-md p-5", 
          orientation === "vertical" ? "flex-col" : "flex-row flex-wrap"
        )}
      >
        {options.map((option) => (
          <div key={option.value} className="flex items-center gap-2">
            <input
              type="radio"
              id={`${field.name}-${option.value}`}
              className="h-4 w-4 text-primary border-gray-300 focus:ring-primary"
              {...field}
              {...props}

              checked={field.value === option.value}
              value={option.value}
              onChange={(e) => {
                field.onChange(e.target.value);
              }}
            />
            <label 
              htmlFor={`${field.name}-${option.value}`}
              className="text-sm font-medium text-gray-700 cursor-pointer"
            >
              {option.label}
            </label>
          </div>
        ))}
      </div>

      {error && error.message && (
        <span className="mt-1 text-xs font-medium text-red-500">
          {error.message}
        </span>
      )}
    </div>
  );
};

export default MyRadio;