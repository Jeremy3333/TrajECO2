import { cn } from "@/app/lib/utils";
import { SelectProps } from "@/app/types/form";
import { useFormContext } from "react-hook-form";

const Select: React.FC<SelectProps> = ({
  label,
  id,
  options,
  className,
  errorMessage,
  ...props
}) => {
  const { register } = useFormContext();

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
      <select
        id={id}
        className={cn(
          "mt-1 p-2 border rounded-md w-full appearance-none",
          "bg-white dark:bg-gray-800 border-gray-300 dark:border-gray-600 text-gray-900",
          "focus:outline-none focus:ring-2 focus:ring-blue-500", 
          "dark:text-white",
          errorMessage && "border-red-500 focus:ring-red-500",
          className || ""
        )}
        {...register(id)}
        {...props}
      >
        {options.map((option) => (
          <option
            key={option.value}
            value={option.value}
            className='dark:bg-gray-700'
          >
            {option.label}
          </option>
        ))}
      </select>
      {errorMessage && (
        <p className='text-red-500 text-xs mt-1'>{errorMessage}</p>
      )}
    </div>
  );
};

export default Select;
