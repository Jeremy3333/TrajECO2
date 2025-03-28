import { cn } from "@/app/lib/utils";
import { RadioProps } from "@/app/types/form";
import { useFormContext } from "react-hook-form";

const Radio: React.FC<RadioProps> = ({
  label,
  id,
  name,
  className,
  ...props
}) => {
  const { register } = useFormContext();
  return (
    <div className={cn("flex items-center mb-2", className || "")}>
      <input
        type='radio'
        id={id}
        className={cn(
          "h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded",
          "dark:bg-gray-800 dark:border-gray-600 dark:focus:ring-blue-500", // Dark mode
          "mr-2" // Add some margin
        )}
        {...register(name)}
        {...props}
      />
      <label
        htmlFor={id}
        className='block text-sm font-medium text-gray-700 dark:text-gray-300'
      >
        {label}
      </label>
    </div>
  );
};

export default Radio;
