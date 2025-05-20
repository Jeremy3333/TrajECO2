"use client";
import React from "react";
import { useFormContext, ControllerRenderProps } from "react-hook-form";
import MyInput from "./MyInput";
import FileInput from "./FileInput";
import { TextAreaField, TextField } from "./TextField";
import { OTPInput } from "./OTPInput";
import { IFormField } from "@/types/form";
import MyRadio from "./MyRadio";
import RSelect from "./Select";
import AddressInput from "./AddressInput";

const mapper = {
  text: MyInput,
  number: MyInput,
  email: MyInput,
  password: MyInput,
  otp: OTPInput,
  textarea: TextAreaField,
  select: RSelect,
  file: FileInput,
  checkbox: TextField,
  radio: MyRadio,
  address: AddressInput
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
    formState: { errors,},
  } = useFormContext();

  const Component = mapper[item.type];

  if (!Component) return null;


  // Get field error
  const error = errors[field.name];

  if (item.type === "select") {
    return (
      <RSelect
        field={field}
        // @ts-ignore
        options={item.options || []}
        defaultValue={defaultValue}
        readOnly={readOnly}
        label={item.label}
        errorMsg={error?.message as string}
        required={true}
      />
    );
  }

  if (item.type === "radio") {
    return (
      <MyRadio
        field={field}
        options={item.options || []}
        label={item.label}
        error={error}
        required={item.required}
        orientation={item.orientation || "vertical"}
        className={className}
        defaultValue={defaultValue}
      />
    );
  }

  if (item.type === "address") {
    return (
      <AddressInput
        field={field}
        defaultValue={defaultValue}
        readOnly={readOnly}
        label={item.label}
        // @ts-ignore
        error={error}
        required={true}
        className={className}
        placeholder={item.placeholder || `Entrez ${item.label}`}
      />
    );
  }

  return (
    <Component
    required={ true}
    // @ts-ignore
    optional={item.optional} 
    field={field}
    defaultValue={defaultValue}
    readOnly={readOnly}
    label={item.label}
    error={error}
    className={className}
    placeholder={item.placeholder || `Enter ${item.label}`}
    type={item.type}
    // @ts-ignore
    options={item.options || []}
    />
  );
}

export default FormItemRenderer;