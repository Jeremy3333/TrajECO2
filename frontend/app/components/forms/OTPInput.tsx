"use client";
import { ControllerRenderProps } from "react-hook-form";
import {
  InputOTP,
  InputOTPGroup,
  InputOTPSlot,
} from "@/app/components/ui/input-otp";

type Props = {
  field: ControllerRenderProps<any>;
  defaultValue?: string;
  readOnly?: boolean;
};

export function OTPInput({ field, defaultValue, readOnly = false }: Props) {
  return (
    <InputOTP
      maxLength={6}
      {...field}
      defaultValue={defaultValue}
      readOnly={readOnly}
    >
      <InputOTPGroup>
        <InputOTPSlot index={0} />
        <InputOTPSlot index={1} />
        <InputOTPSlot index={2} />
        <InputOTPSlot index={3} />
      </InputOTPGroup>
    </InputOTP>
  );
}
