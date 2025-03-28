import { cn } from "@/app/lib/utils";
import { InputProps } from "@/app/types/form";
import { useMemo } from "react";
import { useFormContext } from "react-hook-form";

const Input: React.FC<InputProps> = ({
  label,
  id,
  placeholder,
  className,
  ...props
}) => {
  const {
    register,
    formState: { errors },
  } = useFormContext();

  const errorMsg = useMemo(() => {
    return errors[id]?.message;
  }, [errors, id]);

  return (
    <div className='mb-4'>
      {label && (
        <label
          htmlFor={id}
          className='block text-sm font-medium text-gray-700 dark:text-gray-300'
        >
          {label}
        </label>
      )}
      <input
        type='text'
        id={id}
        placeholder={placeholder}
        className={cn(
          "mt-1 p-2 border rounded-md w-full",
          "focus:outline-none focus:ring-2 focus:ring-blue-500",
          "dark:bg-gray-800 dark:border-gray-600 dark:text-white",
          errorMsg ? "border-red-500 focus:ring-red-500" : "",
          className || ""
        )}
        {...register(id)}
        {...props}
      />
      {errorMsg && <p className='text-red-500 text-xs mt-1'>{errorMsg as string}</p>}
    </div>
  );
};

export default Input;
