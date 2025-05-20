import { ReactNode } from "react";
import { ZodSchema } from "zod";
import { DefaultValues } from "react-hook-form";

export interface InputProps {
  label?: string;
  id: string;
  placeholder?: string;
  className?: string;
  [key: string]: unknown;
}

export interface SelectProps {
  label?: string;
  id: string;
  options: { label: string; value: string }[];
  className?: string;
  [key: string]: unknown;
}

export interface RadioProps {
  label: string;
  id: string;
  name: string;
  value: string;
  className?: string;
  checked?: boolean;
  defaultChecked?: boolean;
  [key: string]: unknown;
}

export interface ButtonProps {
  children: React.ReactNode;
  onClick: (event: React.MouseEvent<HTMLButtonElement>) => void;
  className?: string;
  [key: string]: unknown;
}

export interface IFormProps<T> {
  schema: ZodSchema<T>;
  onSubmit: (data: T) => void;
  children: ReactNode;
  defaultValues?: DefaultValues<T>;
}

export type IFormField = {
  type: "text" | "email" | "password" | "select" | "textarea" | "file" | "checkbox" | "radio" | "otp" | "number" | "address";
  label: string;
  name: string;
  placeholder?: string;
  options?: { label: string; value: string, disabled?: boolean }[];
  required?: boolean;
  defaultValue?: string;
  className?: string;
  orientation?: "horizontal" | "vertical"; // for radio button layout
  error?: { message: string } | any; 
  [key: string]: unknown;
}