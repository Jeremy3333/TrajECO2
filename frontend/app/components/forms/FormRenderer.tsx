"use client";
import React from "react";
import {
  FormProvider,
  useForm,
  Controller,
  Path,
  PathValue,
  DefaultValues,
} from "react-hook-form";
import z from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import FormItemRenderer from "./FormItemRenderer";
import SubmitButton from "./SubmitButton";
import { IFormField } from "@/app/types/form";
import { cn } from "@/app/lib/utils";

export type Fields = IFormField[];

function FormRenderer<T extends z.ZodType>({
  fields,
  validationSchema,
  initialValues,
  readOnly,
  handleFormSubmit,
  updating = false,
  className = "",
  hasGridLayout = false,
}: {
  fields: Fields;
  validationSchema: T;
  initialValues?: Partial<z.infer<T>>;
  readOnly?: boolean;
  className?: string;
  handleFormSubmit: (data: z.infer<T>) => Promise<void>;
  updating?: boolean;
  hasGridLayout?: boolean;
}) {
  const methods = useForm<z.infer<T>>({
    resolver: zodResolver(validationSchema),
    defaultValues:
      (initialValues as DefaultValues<z.infer<T>>) ||
      ({} as DefaultValues<z.infer<T>>),
  });

  const onSubmit = methods.handleSubmit(handleFormSubmit);

  return (
    <FormProvider {...methods}>
      <form className={cn("space-y-6", className)} onSubmit={onSubmit}>
        <div
          className={
            hasGridLayout
              ? "grid gap-4 grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 mb-5 gap-x-4 gap-y-4"
              : "flex flex-col gap-3"
          }
        >
          {fields.map((item) => {
            // Set proper default values for different field types
            let defaultVal: PathValue<z.infer<T>, Path<z.infer<T>>>;

            if (item.type === "radio") {
              defaultVal = (item.defaultValue || "") as PathValue<
                z.infer<T>,
                Path<z.infer<T>>
              >;
            } else {
              defaultVal = "" as PathValue<z.infer<T>, Path<z.infer<T>>>;
            }

            return (
              <Controller
                key={item.name}
                name={item.name as Path<z.infer<T>>}
                control={methods.control}
                defaultValue={defaultVal}
                render={({ field }) => (
                  <FormItemRenderer
                    field={field}
                    item={{
                      ...item,
                      error: methods.formState.errors[item.name],
                    }}
                    readOnly={readOnly}
                    className={cn(
                      "col-span-full",
                      // Make radio components take full width on small screens
                      item.type === "radio" ? "sm:col-span-2" : ""
                    )}
                  />
                )}
              />
            );
          })}
        </div>

        {!readOnly && (
          <>
            <SubmitButton
              disabled={methods.formState.isSubmitting || updating}
              fullWidth
              className='mt-4'
              title={"Envoyer"}
              loading={methods.formState.isSubmitting || updating}
              variant='solid'
            />
          </>
        )}
      </form>
    </FormProvider>
  );
}

export default FormRenderer;
