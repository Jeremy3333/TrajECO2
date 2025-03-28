"use client";
function Label({ id, children }: { id: string; children: React.ReactNode }) {
  return (
    <label
      htmlFor={id}
      className="block text-sm font-medium leading-6 text-gray-700 capitalize"
    >
      {children}
    </label>
  );
}

export default Label;
