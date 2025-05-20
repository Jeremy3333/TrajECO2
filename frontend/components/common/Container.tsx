import { cn } from "@/lib/utils";
import React, { useMemo } from "react";

interface ContainerProps extends React.HTMLAttributes<HTMLDivElement> {
  direction?: "horizontal" | "vertical";
  className?: string;
}

const Container: React.FC<ContainerProps> = ({
  direction = "vertical",
  className = "",
  children,
  ...props
}) => {
  const flexDirection = useMemo(
    () => (direction === "horizontal" ? "flex-row" : "flex-col"),
    [direction]
  );

  return (
    <section className={cn("flex gap-1.5", flexDirection, className)} {...props}>
      {children}
    </section>
  );
};

export default Container;
