import { cn } from "@/lib/utils";

type Props ={
  value: string;
  label: string;
  onChange: (event: React.ChangeEvent<HTMLInputElement>) => void;
  name: string;
  options?: { value: string; label: string }[];
}

const NaiveRadio: React.FC<Props> = ({
  name, 
  value,
  label,
  onChange,
  ...props
}) => {
  return (
    <div>
      <label className='block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2'>
        {label}
        </label>
      {props.options?.map((option) => (
      <div key={option.value} className={cn("flex items-center mb-2")}>
        <input
        type='radio'
        className={cn(
          "h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded",
          "dark:bg-gray-800 dark:border-gray-600 dark:focus:ring-blue-500", // Dark mode
          "mr-2" // Add some margin
        )}
        checked={value === option.value}
        value={option.value}
        id={`${name}-${option.value}`}
        name={name}
        onChange={onChange}
        />
        <label
        htmlFor={`${name}-${option.value}`}
        className='block text-sm font-medium text-gray-700 dark:text-gray-300'
        >
        {option.label}
        </label>
      </div>
      ))}
    </div>
  );
};

export default NaiveRadio;
