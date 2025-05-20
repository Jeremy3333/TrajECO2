"use client";
import { ControllerRenderProps } from "react-hook-form";
import {
  InputOTP,
  InputOTPGroup,
  InputOTPSlot,
} from "@/components/ui/input-otp";

type Props = {
  field: ControllerRenderProps<any>;
  defaultValue?: string;
  readOnly?: boolean;
  label: string;
  error?: { message: string };
  required?: boolean;
};

export function OTPInput({ field, defaultValue, readOnly = false, label, error, required }: Props) {
  return (
    <div className="flex flex-col gap-2">
      <label className="text-sm font-medium text-gray-700 dark:text-accent/95 flex items-center gap-1.5">
        {label}
        {required && (
          <span className="font-medium text-red-500">*</span>
        )}
      </label>
      <div className="flex items-center justify-center">
        <InputOTP
          maxLength={6}
          {...field}
          defaultValue={defaultValue}
          readOnly={readOnly}
          className="space-x-2"
        >
          <InputOTPGroup className="flex items-center">
            {[...Array(6).keys()].map((i) => (
              <InputOTPSlot key={i} index={i} className="bg-white dark:bg-secondary/10 dark:text-white" />
            ))}
          </InputOTPGroup>
        </InputOTP>
      </div>
      {error?.message && (
        <span className="mt-1 text-xs font-medium text-red-500">
          {error?.message}
        </span>
      )}
    </div>
  );
}
