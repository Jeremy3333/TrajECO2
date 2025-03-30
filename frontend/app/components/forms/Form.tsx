"use client";
import React from "react";
import { useForm, FormProvider, DefaultValues } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { IFormProps } from "@/app/types/form";
import Input from "./Input";
import Radio from "./Radio";
import Select from "./Select";

export const DynamicForm = <T extends Record<string, unknown>>({
  schema,
  onSubmit,
  children,
  defaultValues,
}: IFormProps<T>) => {
  const methods = useForm<T>({
    resolver: zodResolver(schema),
    defaultValues: defaultValues || ({} as DefaultValues<T>),
  });

  const handleSubmit = (data: T) => {
    onSubmit(data);
    methods.reset();
  };

  return (
    <FormProvider {...methods}>
      <form onSubmit={methods.handleSubmit(handleSubmit)} className='space-y-4'>
        {children}
      </form>
    </FormProvider>
  );
};

const CalculTrajetForm = () => {
  const formSchema = z.object({
    startPoint: z.string().min(1, { message: "Start point is required" }),
    endPoint: z.string().min(1, { message: "End point is required" }),
    travelType: z.enum(["Terrestre", "Maritime"]),
    transport: z.enum(["A pied", "Vélo", "Voiture électrique", "Tram"]),
  });

  const onSubmit = (data: z.infer<typeof formSchema>) => {
    console.log("Form Data:", data);
  };

  return (
    <div className='flex items-center justify-center min-h-screen bg-gray-100 dark:bg-gray-900'>
      <div className='bg-white dark:bg-gray-800 p-8 rounded shadow-md w-full max-w-md'>
        <h2 className='text-2xl font-semibold mb-4 text-gray-900 dark:text-white'>
          Calculer l&apos;émission CO2 de son trajet
        </h2>
        <p className='text-sm text-gray-600 mb-6 dark:text-gray-400'>
          Évaluez l&apos;empreinte carbone de vos trajets quotidiens
        </p>

        <DynamicForm schema={formSchema} onSubmit={onSubmit}>
          <Input
            label='Point de départ'
            id='startPoint'
            placeholder='e.g. 20 avenue gaston berger'
            className='dark:bg-gray-700 dark:text-white'
          />
          <Input
            label="Point d'arrivée"
            id='endPoint'
            placeholder='e.g. 10 avenue Jean jaurés'
            className='dark:bg-gray-700 dark:text-white'
          />

          <div>
            <label className='block text-sm font-medium text-gray-700 dark:text-gray-300'>
              Type de trajet
            </label>
            <Radio
              label='Terrestre'
              id='terrestre'
              name='travelType'
              value='Terrestre'
              className='dark:text-white'
              defaultChecked
            />
            <Radio
              label='Maritime'
              id='maritime'
              name='travelType'
              value='Maritime'
              className='dark:text-white'
            />
          </div>

          <Select
            label='Moyen de transport'
            id='transport'
            options={[
              { label: "A pied", value: "A pied" },
              { label: "Vélo", value: "Vélo" },
              { label: "Voiture électrique", value: "Voiture électrique" },
              { label: "Tram", value: "Tram" },
            ]}
            className='dark:text-white'
            />

          <button
            type='submit'
            className='w-full bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded focus:outline-none focus:shadow-outline'
          >
            Calculer
          </button>
        </DynamicForm>
      </div>
    </div>
  );
};

export default CalculTrajetForm;
