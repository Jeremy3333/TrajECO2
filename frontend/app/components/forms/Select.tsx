"use client";

import { ControllerRenderProps } from "react-hook-form";
import { FormControl } from "@/app/components/ui/form";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/app/components/ui/select";

type SelectProps = {
  field: ControllerRenderProps<any>;
  options: Array<{ label: string; value: string }>;
  defaultValue?: string;
  readOnly?: boolean;
};

export function MySelect({
  field,
  options,
  defaultValue,
  readOnly,
}: SelectProps) {
  console.log("field: ", field);
  return (
    <Select
      {...field}
      onValueChange={field.onChange}
      defaultValue={defaultValue}
      disabled={field.disabled || readOnly}
    >
      <FormControl>
        <SelectTrigger>
          <SelectValue placeholder={"Select an item"} />
        </SelectTrigger>
      </FormControl>
      <SelectContent>
        {options.map((option, idx) => (
          <SelectItem key={idx} value={option.value.toString()}>
            {option.label}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  );
}
