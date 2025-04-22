"use client";
import { IFormField } from "@/app/types/form";
import { useTheme } from "next-themes";
import React, { useMemo } from "react";
import { ControllerRenderProps } from "react-hook-form";
import dynamic from 'next/dynamic';
import type { GroupBase } from 'react-select';

// Dynamically import ReactSelect with no SSR
const ReactSelect = dynamic(() => import('react-select'), {
  ssr: false,
});

const primary = "#283618";
const accent = "#fefaf0";
const gray200 = "#fefae0";
const red500 = "#ef4444";
const selectedBg = "#EECE9F";
const hoverBg = "#fefaf0";
const selectedText = "#333";

// Dark mode colors
const darkPrimary = "#fefaf0"; // Light color for dark mode
const darkBg = "rgba(40, 54, 24, 0.1)"; // Semi-transparent primary for dark bg
const darkBorder = "#3f3f46"; // Darker border for dark mode
const darkHoverBg = "rgba(254, 250, 240, 0.1)"; // Semi-transparent accent for hover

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
  const { theme } = useTheme();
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
          className='block text-sm font-medium leading-6 text-gray-700 dark:text-accent/95'
        >
          {label}
        </label>
      )}
      <div className='bg-white dark:bg-secondary/10 mt-1.5'>
        <ReactSelect
          options={
            (options || []) as unknown as Array<
              | { label: string; value: string; disabled?: boolean }
              | GroupBase<{ label: string; value: string; disabled?: boolean }>
            >
          }
          isOptionDisabled={(option: unknown) => (option as { disabled?: boolean })?.disabled ?? false}
          value={theValue}
          defaultValue={defaultValue ?? ""}
          onChange={(newValue) => {
            field.onChange(
              isMulti ? (newValue as any[])?.map((el) => el.value) : (newValue as any)?.value
            );
          }}
          className='bg-white dark:bg-secondary/10'
          styles={{
            control: (provided, { isFocused }) => ({
              ...provided,
              borderRadius: 6,
              borderColor: isFocused
                ? theme === "dark"
                  ? darkPrimary
                  : primary
                : !!errorMsg
                ? red500
                : theme === "dark"
                ? darkBorder
                : "#333",
              borderWidth: isFocused ? 2 : 1,
              backgroundColor: readOnly
                ? theme === "dark"
                  ? darkBg
                  : gray200
                : theme === "dark"
                ? darkBg
                : "white",
              boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
              ":active": {
                borderColor: !!errorMsg
                  ? red500
                  : theme === "dark"
                  ? darkPrimary
                  : primary,
              },
              ":hover": {
                borderColor: isFocused
                  ? theme === "dark"
                    ? darkPrimary
                    : primary
                  : !!errorMsg
                  ? red500
                  : theme === "dark"
                  ? darkPrimary
                  : primary,
              },
            }),
            container: (base, { isFocused }) => ({
              ...base,
              width: "100%",
              borderRadius: 6,
              borderColor: isFocused
                ? theme === "dark"
                  ? darkPrimary
                  : primary
                : !!errorMsg
                ? red500
                : theme === "dark"
                ? darkBorder
                : accent,
              boxShadow: "0 1px 2px 0 rgb(0 0 0 / 0.05)",
              ":active": {
                borderColor: !!errorMsg
                  ? red500
                  : theme === "dark"
                  ? darkPrimary
                  : primary,
              },
              ":hover": {
                borderColor: isFocused
                  ? theme === "dark"
                    ? darkPrimary
                    : primary
                  : !!errorMsg
                  ? red500
                  : theme === "dark"
                  ? darkPrimary
                  : primary,
              },
            }),
            option: (provided, { isSelected, isFocused, isDisabled }) => ({
              ...provided,
              backgroundColor: isSelected
                ? theme === "dark"
                  ? darkPrimary
                  : selectedBg
                : isFocused
                ? theme === "dark"
                  ? darkHoverBg
                  : hoverBg
                : theme === "dark"
                ? darkBg
                : "white",
              color: isSelected
                ? theme === "dark"
                  ? "#111"
                  : selectedText
                : theme === "dark"
                ? "#fff"
                : "#333333",
              cursor: isDisabled ? "not-allowed" : "pointer",
              opacity: isDisabled ? 0.5 : 1,
              ":active": {
                backgroundColor: isDisabled
                  ? undefined
                  : theme === "dark"
                  ? darkPrimary
                  : selectedBg,
              },
            }),
            menu: (provided) => ({
              ...provided,
              borderRadius: 6,
              backgroundColor: theme === "dark" ? "#1f2937" : "white",
              boxShadow:
                "0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)",
            }),
            multiValue: (provided) => ({
              ...provided,
              backgroundColor: theme === "dark" ? darkHoverBg : hoverBg,
              borderRadius: 4,
            }),
            multiValueLabel: (provided) => ({
              ...provided,
              color: theme === "dark" ? "#fff" : primary,
              fontWeight: 500,
            }),
            multiValueRemove: (provided) => ({
              ...provided,
              color: theme === "dark" ? "#fff" : primary,
              ":hover": {
                backgroundColor: theme === "dark" ? darkPrimary : primary,
                color: theme === "dark" ? "#111" : "white",
              },
            }),
            placeholder: (provided) => ({
              ...provided,
              color:
                theme === "dark"
                  ? "rgba(156, 163, 175, 0.8)"
                  : "rgba(107, 114, 128, 0.5)",
            }),
            singleValue: (provided) => ({
              ...provided,
              color: theme === "dark" ? "#fff" : "#333",
            }),
            input: (provided) => ({
              ...provided,
              color: theme === "dark" ? "#fff" : "#333",
            }),
          }}
          isMulti={isMulti}
          placeholder='Sélectionner...'
          isDisabled={readOnly}
          noOptionsMessage={() => "Aucune option"}
          theme={(theme) => ({
            ...theme,
            colors: {
              ...theme.colors,
              primary: primary,
              primary75: selectedBg,
              primary50: hoverBg,
            },
          })}
        />
      </div>
      {errorMsg && (
        <p className='mt-2 text-sm text-red-600 dark:text-red-400'>{errorMsg}</p>
      )}
    </div>
  );
};

export default RSelect;
