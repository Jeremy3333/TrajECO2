import { cn } from "@/lib/utils";
import React from "react";

export function Heading({
  children,
  className,
  ...props
}: React.PropsWithChildren<
  React.HTMLAttributes<HTMLHeadingElement> & { className?: string }
>) {
  return (
    <h2
      className={cn(
        "text-xl md:text-2xl font-bold text-secondary dark:text-highlight text-center",
        className
      )}
      {...props}
    >
      {children}
    </h2>
  );
}

export function SubHeading({
  children,
  className,
  ...props
}: React.PropsWithChildren<
  React.HTMLAttributes<HTMLHeadingElement> & { className?: string }
>) {
  return (
    <h2
      className={cn(
        "text-sm md:text-base text-primary dark:text-accent text-center",
        className
      )}
      {...props}
    >
      {children}
    </h2>
  );
}
