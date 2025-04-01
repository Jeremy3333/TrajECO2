"use client";
import { IFormField } from "@/app/types/form";
import React, { useMemo } from "react";
import { ControllerRenderProps } from "react-hook-form";
import { GroupBase, default as ReactSelect } from "react-select";

const primary = "#283618";
const accent = "#fefaf0";
const gray200 = "#fefae0";
const red500 = "#ef4444";
const selectedBg = "#EECE9F";
const hoverBg = "#fefaf0";
const selectedText = "#333";

type SelectProps = {
  field: ControllerRenderProps<any>;
  options: Array<IFormField["options"] | GroupBase<IFormField["options"]>>;
  defaultValue?: string;
  readOnly?: boolean;
  isMulti?: boolean;
  errorMsg?: string;
  label?: string;
  value?: string | string[] | null;
};

const RSelect = ({
  field,
  options,
  defaultValue,
  errorMsg,
  readOnly,
  label,
  isMulti = false,
}: SelectProps) => {
  // Fixed theValue to properly match with options structure
  const theValue = useMemo(() => {
    if (!field.value) return null;

    // Cast options to expected format for comparison
    const formattedOptions = options as unknown as Array<
      | { label: string; value: string; disabled?: boolean }
      | GroupBase<{ label: string; value: string; disabled?: boolean }>
    >;

    if (isMulti) {
      // Filter options where the value is included in field.value array
      return formattedOptions?.filter(
        (option) => "value" in option && field.value.includes(option.value)
      );
    }

    // Find the option where value matches field.value
    return formattedOptions?.find(
      (option) => "value" in option && option.value === field.value
    );
  }, [field.value, options, isMulti]);

  return (
    <div className='w-full'>
      {label && (
        <label
          htmlFor={field.name}
          className='block text-sm font-medium leading-6 text-gray-900'
        >
          {label}
        </label>
      )}
      <ReactSelect
        options={
          (options || []) as unknown as Array<
            | { label: string; value: string; disabled?: boolean }
            | GroupBase<{ label: string; value: string; disabled?: boolean }>
          >
        }
        isOptionDisabled={(option) => !!option?.disabled}
        value={theValue}
        // @ts-ignore
        defaultValue={defaultValue ?? ""}
        onChange={(newValue) => {
          field.onChange(
            // @ts-ignore
            isMulti ? newValue?.map((el) => el.value) : newValue?.value
          );
        }}
        className=''
        styles={{
          control: (provided, { isFocused }) => ({
            ...provided,
            borderRadius: 6,
            borderColor: isFocused ? primary : !!errorMsg ? red500 : accent,
            borderWidth: isFocused ? 2 : 1,
            backgroundColor: readOnly ? gray200 : "white",
            boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
            ":active": {
              borderColor: !!errorMsg ? red500 : primary,
            },
            ":hover": {
              borderColor: isFocused ? primary : !!errorMsg ? red500 : primary,
            },
          }),
          container: (base, { isFocused }) => ({
            ...base,
            width: "100%",
            borderRadius: 6,
            borderColor: isFocused ? primary : !!errorMsg ? red500 : accent,
            boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
            ":active": {
              borderColor: !!errorMsg ? red500 : primary,
            },
            ":hover": {
              borderColor: isFocused ? primary : !!errorMsg ? red500 : primary,
            },
          }),
          option: (provided, { isSelected, isFocused, isDisabled }) => ({
            ...provided,
            backgroundColor: isSelected
              ? selectedBg
              : isFocused
              ? hoverBg
              : "white",
            color: isSelected ? selectedText : "#333333",
            cursor: isDisabled ? "not-allowed" : "pointer",
            opacity: isDisabled ? 0.5 : 1, // Added lower opacity for disabled options
            ":active": {
              backgroundColor: isDisabled ? null : selectedBg,
            },
          }),
          menu: (provided) => ({
            ...provided,
            borderRadius: 6,
            boxShadow:
              "0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)",
          }),
          multiValue: (provided) => ({
            ...provided,
            backgroundColor: hoverBg,
            borderRadius: 4,
          }),
          multiValueLabel: (provided) => ({
            ...provided,
            color: primary,
            fontWeight: 500,
          }),
          multiValueRemove: (provided) => ({
            ...provided,
            color: primary,
            ":hover": {
              backgroundColor: primary,
              color: "white",
            },
          }),
        }}
        isMulti={isMulti}
        placeholder={"Sélectionner..."}
        isDisabled={readOnly}
        noOptionsMessage={() => "Aucune option"}
      />
      {errorMsg && <p className='mt-1 text-sm text-red-500'>{errorMsg}</p>}
    </div>
  );
};

export default RSelect;
