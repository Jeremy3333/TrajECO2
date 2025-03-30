"use client";
import { PhoneOutgoing } from "lucide-react"
import { DragEventHandler, useRef } from "react";
import { Controller, useFormContext, useWatch } from "react-hook-form";

type Props = {
  name: string;
  label: string;
  readOnly?: boolean;
  [key: string]: any;
};

const FileInput = ({ name, label, ...rest }: Props) => {
  const { control, setValue } = useFormContext();
  const fileValue = useWatch({
    name,
  }) as File;
  const inputRef = useRef<HTMLInputElement>(null);

  const updateFileValue = (file: File) => {
    if (!file) {
      setValue(name, "");
      return;
    }
    if (!["image/jpeg", "image/png", "application/pdf"].includes(file.type))
      return;
    if (file.size > 2 * 1024 * 1024) return;
    setValue(name, file);
  };
  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    updateFileValue(file!);
  };
  const handleDrop: DragEventHandler<HTMLInputElement> = (event) => {
    event.preventDefault();
    const droppedFile = event.dataTransfer.files[0];
    updateFileValue(droppedFile);
  };

  return (
    <Controller
      name={name}
      defaultValue={""}
      control={control}
      render={() => (
        <div>
          <label
            htmlFor='cover-photo'
            className='block text-sm font-medium leading-6 text-gray-900'
          >
            {label}
          </label>
          <div className='mt-2 flex justify-center rounded-lg border border-dashed border-gray-900/25 px-6 py-10'>
            <div className='text-center'>
              <PhoneOutgoing
                className='mx-auto h-12 w-12 text-gray-300'
                aria-hidden='true'
              />
              <div className='mt-4 flex text-sm leading-6 text-gray-600'>
                <label
                  htmlFor={name}
                  className='relative cursor-pointer rounded-md  font-semibold text-royalgreen-600 focus-within:outline-none focus-within:ring-2 focus-within:ring-royalgreen-600 focus-within:ring-offset-2 hover:text-royalgreen-500'
                >
                  {fileValue ? fileValue.name : <span>Upload a file</span>}
                  <input
                    id={name}
                    type='file'
                    className='sr-only'
                    ref={inputRef}
                    onChange={handleFileChange}
                    accept='image/*'
                    onDrop={handleDrop}
                    onDragOver={(event) => event.preventDefault()}
                    disabled={rest.readOnly}
                    readOnly={rest.readOnly}
                  />
                </label>
                <p className='pl-1'>Or drag and drop a file here.</p>
              </div>
              <p className='text-xs leading-5 text-gray-600'>
                PNG, JPG, PDF , 2MB Max
              </p>
            </div>
          </div>
        </div>
      )}
    />
  );
};

export default FileInput;
