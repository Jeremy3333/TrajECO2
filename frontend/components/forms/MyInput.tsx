import { ControllerRenderProps } from "react-hook-form";
import { Input } from "@/components/ui/input";

type MyInputProps = {
  field: ControllerRenderProps;
  placeholder: string;
  defaultValue?: string;
  readOnly?: boolean;
  label: string;
  error?: { message: string };
  required?: boolean;  
  optional?: boolean;
} & React.InputHTMLAttributes<HTMLInputElement>;

const MyInput = ({
  field,
  placeholder,
  defaultValue,
  readOnly = false,
  label,
  error,
  required,
  optional = false,
  ...props
}: MyInputProps) => {
  return (
    <div className='flex flex-col gap-2'>
      <label className='text-sm font-medium text-gray-700 dark:text-accent/95 flex items-center gap-1.5'>
        {label}
      {(required && !optional) &&  (
        <span className='font-medium text-red-500'>*</span>
      )}
      </label>
      {/* @ts-ignore */}
      <Input
        {...field}
        {...props}
        placeholder={placeholder}
        defaultValue={defaultValue}
        readOnly={readOnly}
        className='bg-white dark:placeholder-gray-400 dark:bg-secondary/10 dark:text-white '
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
