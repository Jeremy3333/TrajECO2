"use client";
import React, { useMemo } from "react";
import { ControllerRenderProps } from "react-hook-form";
import RSelect from "react-select";

const emerald600 = "##059669";
const gray300 = "#d1d5db";
const gray200 = "#e5e7eb";
const red500 = "#ef4444";


type SelectProps = {
  field: ControllerRenderProps<any>;
  options: Array<{ label: string; value: string }>;
  defaultValue?: string;
  readOnly?: boolean;
  isMulti?: boolean;
  hasError?: boolean;
  value?: string | string[] | null;
};
const Select = ({
  field,
  options,
  defaultValue,
  hasError,
  readOnly,
  isMulti = false,
}: SelectProps) => {
  const theValue = useMemo(() => {
    if (!field.value) return null;
    if (isMulti) {
      return options?.filter((o) => field.value.includes(o.value));
    }
    return options?.find((o) => o.value == field.value);
  }, [field.value, options, isMulti]);

  return (
    <RSelect
      options={options}
      value={theValue}
      // @ts-ignore
      defaultValue={defaultValue ?? ""}
      onChange={(newValue) => {
        field.onChange(
          isMulti ? newValue?.map((el) => el.value) : newValue?.value
        );
      }}
      className=''
      styles={{
        control: (provided, { isFocused }) => ({
          ...provided,
          borderRadius: 6,
          borderColor: isFocused ? emerald600 : hasError ? red500 : gray300,
          borderWidth: isFocused ? 2 : 1,
          backgroundColor: readOnly ? gray200 : "white",
          boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
          ":active": {
            borderColor: hasError ? red500 : emerald600,
          },
          ":hover": {
            borderColor: isFocused ? emerald600 : hasError ? red500 : gray300,
          },
        }),
        container: (base, { isFocused }) => ({
          ...base,
          width: "100%",
          borderRadius: 6,
          borderColor: isFocused ? emerald600 : hasError ? red500 : gray300,
          boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
          ":active": {
            borderColor: hasError ? red500 : emerald600,
          },
          ":hover": {
            borderColor: isFocused ? emerald600 : hasError ? red500 : gray300,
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
