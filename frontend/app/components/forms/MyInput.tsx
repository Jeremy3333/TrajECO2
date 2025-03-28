import { ControllerRenderProps } from "react-hook-form";
import { Input } from "../ui/input";

type MyInputProps = {
  field: ControllerRenderProps;
  placeholder: string;
  defaultValue?: string;
  readOnly?: boolean;
};

const MyInput = ({
  field,
  placeholder,
  defaultValue,
  readOnly = false,
  ...props
}: MyInputProps) => {
  return (
    <Input
      placeholder={placeholder}
      {...field}
      defaultValue={defaultValue}
      readOnly={readOnly}
      {...props}
    />
  );
};

export default MyInput;
