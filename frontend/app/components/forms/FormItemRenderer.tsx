"use client";
import React from "react";
import { useFormContext, ControllerRenderProps } from "react-hook-form";
import { IFormField } from "@/app/types/form";
import MyInput from "./MyInput";
import FileInput from "./FileInput";
import { MySelect } from "./Select";
import { TextAreaField } from "./TextField";
import { OTPInput } from "./OTPInput";


const mapper = {
  text: MyInput,
  number: MyInput,
  email: MyInput,
  password: MyInput,
  otp: OTPInput,
  textarea: TextAreaField,
  select: MySelect,
  file: FileInput,
  checkbox: MyInput,
} as const;

function FormItemRenderer({
  item,
  field,
  defaultValue,
  className = "",
  readOnly,
}: {
  field: ControllerRenderProps<any>;
  item: IFormField;
  readOnly?: boolean;
  defaultValue?: string;
  className?: string;
}) {
  const {
    formState: {},
  } = useFormContext();

  const Component = mapper[item.type];

  if (!Component) return null;

  if (item.type === "select") {
    return (
      <MySelect
        field={field}
        options={item.options || []}
        defaultValue={defaultValue}
        readOnly={readOnly}
      />
    );
  }

  return (
    <Component
      field={field}
      defaultValue={defaultValue}
      options={item.options || []}
      readOnly={readOnly}
      className={className}
      {...(["text", "number", "email", "password", "select"].includes(item.type)
        ? {
            placeholder: `Enter ${item.label}`,
            type: item.type,
            ...(item.type === "number" ? { min: 0, step: 50 } : {}),
          }
        : {})}
    />
  );
}

export default FormItemRenderer;
