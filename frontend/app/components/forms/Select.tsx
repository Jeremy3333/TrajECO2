// "use client";

// import { ControllerRenderProps } from "react-hook-form";
// import { FormControl } from "@/app/components/ui/form";
// import {
//   Select,
//   SelectContent,
//   SelectItem,
//   SelectTrigger,
//   SelectValue,
// } from "@/app/components/ui/select";

// type SelectProps = {
//   field: ControllerRenderProps<any>;
//   options: Array<{ label: string; value: string }>;
//   defaultValue?: string;
//   readOnly?: boolean;
// };

// export function MySelect({
//   field,
//   options,
//   defaultValue,
//   readOnly,
// }: SelectProps) {
//   console.log("field: ", field);
//   return (
//     <Select
//       {...field}
//       onValueChange={field.onChange}
//       defaultValue={defaultValue}
//       disabled={field.disabled || readOnly}
//     >
//       <FormControl>
//         <SelectTrigger>
//           <SelectValue placeholder={"Select an item"} />
//         </SelectTrigger>
//       </FormControl>
//       <SelectContent>
//         {options.map((option, idx) => (
//           <SelectItem key={idx} value={option.value.toString()}>
//             {option.label}
//           </SelectItem>
//         ))}
//       </SelectContent>
//     </Select>
//   );
// }
"use client";
import React, { useMemo } from "react";
import {
  ControllerRenderProps,
} from "react-hook-form";
import RSelect from "react-select";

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
  }, [field.value, options]);

  return (
    <RSelect
      options={options}
      value={theValue}
      onChange={(newValue) => {
        field.onChange(isMulti ? newValue?.map((el) => el.value) : newValue?.value);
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
