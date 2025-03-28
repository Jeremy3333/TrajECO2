"use client";
import { z } from "zod";
import FormRenderer from "./components/forms/FormRenderer";

const validationSchema = z.object({
  name: z.string().min(1, "Name is required"),
  email: z.string().email("Invalid email address"),
});

type FormData = z.infer<typeof validationSchema>;

export default function Home() {
  async function handleFormSubmit(data: FormData) {
    console.log(data);
  }

  return (
    <div className='w-full h-screen flex justify-center items-center'>
      <h3 className='text-xl font-bold'>Welcome to Trajeeco</h3>
      <FormRenderer
        validationSchema={validationSchema}
        fields={[
          {
            name: "name",
            label: "Name",
            type: "text",
          },
          {
            name: "email",
            label: "Email",
            type: "email",
          },
        ]}
        handleFormSubmit={handleFormSubmit}
        initialValues={{
          name: "",
          email: "",
        }}
        readOnly={false}
        className='w-full max-w-md'
        hasGridLayout={false}
        secondaryAction={null}
        updating={false}
      />
    </div>
  );
}
