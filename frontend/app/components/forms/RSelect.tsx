"use client";
import React, { useMemo } from "react";
import {
  Controller,
  ControllerRenderProps,
  useFormContext,
  useWatch,
} from "react-hook-form";
import RSelect from "react-select";
import Label from "./Label";
import { FormField } from "../../types/forms";
import { useI18n } from "../../locales";

const emerald600 = "##059669";
const gray300 = "#d1d5db";
const gray200 = "#e5e7eb";
const red500 = "#ef4444";

type Props = {
  value: ControllerRenderProps<any>["value"];
  onChange: ControllerRenderProps<any>["onChange"];
  options: Array<{ label: string; value: string }>;
  isMulti?: boolean;
  readOnly?: boolean;
  isError?: boolean;
};

const Select = ({
  value,
  onChange,
  options,
  isMulti = false,
  readOnly = false,
  isError = false,
}: Props) => {


  const theValue = useMemo(() => {
    if (!value) return null;
    if (isMulti) {
      return options?.filter((o) => value.includes(o.value));
    }
    return options?.find((o) => o.value == value);
  }, [value, options]);

  return (
    <RSelect
      options={options}
      value={theValue}
      onChange={(newValue) => {
        onChange(isMulti ? newValue?.map((el) => el.value) : newValue?.value);
      }}
      className=''
      styles={{
        control: (provided, { isFocused }) => ({
          ...provided,
          borderRadius: 6,
          borderColor: isFocused ? emerald600 : isError ? red500 : gray300,
          borderWidth: isFocused ||  ? 2 : 1,
          backgroundColor: readOnly ? gray200 : "white",
          boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
          ":active": {
            borderColor: isError ? red500 : emerald600,
          },
          ":hover": {
            borderColor: isFocused ? emerald600 : isError ? red500 : gray300,
          },
        }),
        container: (base, { isFocused }) => ({
          ...base,
          width: "100%",
          borderRadius: 6,
          borderColor: isFocused ? emerald600 : isError ? red500 : gray300,
          boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
          ":active": {
            borderColor: isError ? red500 : emerald600,
          },
          ":hover": {
            borderColor: isFocused ? emerald600 : isError ? red500 : gray300,
          },
        }),
      }}
      isMulti={isMulti}
      placeholder={"Select an item"}
      noOptionsMessage={() => "Aucune option"}
    />
  );
};

export default Select;
