import { ControllerRenderProps } from "react-hook-form";
import { Input } from "../ui/input";

type MyInputProps = {
  field: ControllerRenderProps;
  placeholder: string;
  defaultValue?: string;
  readOnly?: boolean;
  label: string;
  error?: { message: string };
} & React.InputHTMLAttributes<HTMLInputElement>;

const MyInput = ({
  field,
  placeholder,
  defaultValue,
  readOnly = false,
  label,
  error,
  ...props
}: MyInputProps) => {
  return (
    <div className='flex flex-col gap-2'>
      <label className='text-sm font-medium text-gray-700'>{label}</label>
      {/* @ts-ignore */}
      <Input
        {...field}
        {...props}
        placeholder={placeholder}
        defaultValue={defaultValue}
        readOnly={readOnly}
        className="bg-white"
      />
      {error?.message && (
        <span className='mt-1 text-xs font-medium text-red-500'>
          {error?.message}
        </span>
      )}
    </div>
  );
};

export default MyInput;
