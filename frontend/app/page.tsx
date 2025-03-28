"use client";
import { z } from "zod";
import FormRenderer from "./components/forms/FormRenderer";

const validationSchema = z.object({
  name: z.string().min(2, "Nom est requis"),
  email: z.string().email("Invalid email address"),
  phone: z.string().optional(),
  address: z.string().optional(),
});

type FormData = z.infer<typeof validationSchema>;

export default function Home() {
  async function handleFormSubmit(data: FormData) {
    console.log(data);
  }

  return (
    <div className='w-full h-screen flex flex-col justify-center items-center'>
      <FormRenderer
        validationSchema={validationSchema}
        fields={[
          {
            name: "name",
            label: "Nom ss",
            type: "text",
          },
          {
            name: "email",
            label: "Email",
            type: "email",
          },
          {
            name: "phone",
            label: "Phone",
            type: "text",
          },
          {
            name: "address",
            label: "Addresse ",
            type: "text",
          },
        ]}
        handleFormSubmit={handleFormSubmit}
        initialValues={{
          name: "ss",
          email: "",
        }}
        readOnly={false}
        className='w-full max-w-md'
        hasGridLayout={false}
        updating={false}
      />
    </div>
  );
}
