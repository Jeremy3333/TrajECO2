import { ChangeEvent, ReactNode } from "react";
import { ZodSchema } from "zod";

export interface InputProps {
  label?: string;
  id: string;
  // value: string;
  // onChange: (event: ChangeEvent<HTMLInputElement>) => void;
  placeholder?: string;
  className?: string;
  [key: string]: any;
}

export interface SelectProps {
  label?: string;
  id: string;
  // value: string;
  // onChange: (event: ChangeEvent<HTMLSelectElement>) => void;
  options: { label: string; value: string }[];
  className?: string;
  [key: string]: any;
}

export interface RadioProps {
  label: string;
  id: string;
  name: string;
  value: string;
  checked: boolean;
  // onChange: (event: ChangeEvent<HTMLInputElement>) => void;
  className?: string;
  [key: string]: any;
}

export interface ButtonProps {
  children: React.ReactNode;
  onClick: (event: React.MouseEvent<HTMLButtonElement>) => void;
  className?: string;
  [key: string]: any;
}

export interface IFormProps {
  schema: ZodSchema<any>;
  onSubmit: (data: any) => void;
  children: ReactNode;
  defaultValues?: any;
}
