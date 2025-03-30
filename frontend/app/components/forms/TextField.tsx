import { cn } from "@/lib/utils";
import { useId } from "react";
import { Controller, useFormContext } from "react-hook-form";

const formClasses =
  "block w-full rounded-md border-0 py-2 text-gray-900 shadow-sm ring-1 ring-inset ring-gray-300 placeholder:text-gray-400 focus:ring-2 focus:ring-inset focus:ring-royalgreen-600 sm:text-sm sm:leading-6";

function Label({ id, children }: { id: string; children: React.ReactNode }) {
  return (
    <label
      htmlFor={id}
      className='mb-3 block text-sm font-medium text-gray-700'
    >
      {children}
    </label>
  );
}

export function TextField({
  name,
  label,
  type = "text",
  className,
  ...props
}: Omit<React.ComponentPropsWithoutRef<"input">, "id"> & {
  label: string;
  name: string;
}) {
  const id = useId();
  const { control, register } = useFormContext();

  return (
    <Controller
      name={name}
      control={control}
      defaultValue={""}
      render={({ field, fieldState: { error } }) => (
        <div className={className}>
          {label && <Label id={id}>{label}</Label>}
          <input
            {...register(name)}
            {...field}
            id={id}
            type={type}
            {...props}
            className={cn(
              formClasses,
              error
                ? "border-red-500 focus:border-red-600 focus:ring-red-600"
                : ""
            )}
          />
          {error?.message && (
            <span className="mt-1 text-sm font-medium text-red-500">
              {error?.message}
            </span>
          )}
        </div>
      )}
    />
  );
}

export function TextAreaField({
  name,
  label,
  className,
  ...props
}: Omit<React.ComponentPropsWithoutRef<"textarea">, "id"> & {
  label: string;
  name: string;
}) {
  // eslint-disable-next-line
  const id = useId();
  const { control, register } = useFormContext();

  return (
    <Controller
      name={name}
      control={control}
      defaultValue={""}
      render={({ field, fieldState: { error } }) => (
        <div className={className}>
          {label && <Label id={id}>{label}</Label>}
          <textarea
            {...register(name)}
            {...field}
            {...props}
            id={id}
            className={cn(
              formClasses,
              error
                ? "border-red-500 focus:border-red-600 focus:ring-red-600"
                : ""
            )}
          />
          {error?.message && (
            <span className='mt-1 text-sm font-medium text-red-500'>
              {error?.message}
            </span>
          )}
        </div>
      )}
    />
  );
}

export function SelectField({
  name,
  label,
  className,
  options,
  ...props
}: Omit<React.ComponentPropsWithoutRef<"select">, "id"> & {
  label: string;
  name: string;
  options: { label: string; value: string }[];
}) {
  // eslint-disable-next-line
  const id = useId();
  const { control, register } = useFormContext();

  return (
    <Controller
      name={name}
      control={control}
      defaultValue={""}
      render={({ field, fieldState: { error } }) => (
        <div className={className}>
          {label && <Label id={id}>{label}</Label>}
          <select
            {...register(name)}
            {...field}
            id={id}
            {...props}
            className={cn(
              formClasses,
              "pr-8",
              error
                ? "border-red-500 focus:border-red-600 focus:ring-red-600"
                : ""
            )}
          >
            {options.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
          {error?.message && (
            <span className='mt-1 text-sm font-medium text-red-500'>
              {error?.message}
            </span>
          )}
        </div>
      )}
    />
  );
}
