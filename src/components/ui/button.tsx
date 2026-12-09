import * as React from "react";
import { cn } from "@/lib/utils";

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: "default" | "secondary" | "dashed" | "destructive" | "outline" | "ghost";
  size?: "default" | "sm" | "lg" | "icon";
}

const variants = {
  // Ink on paper: the one primary action on a screen.
  default: "bg-ink text-paper hover:opacity-90",
  secondary: "border border-line bg-card text-ink hover:border-ink",
  outline: "border border-line bg-card text-ink hover:border-ink",
  // Dashed outline marks a drop target or an upload.
  dashed: "border-[1.5px] border-dashed border-muted bg-transparent text-ink hover:border-ink",
  destructive: "border border-danger bg-transparent text-danger hover:bg-danger hover:text-paper",
  ghost: "text-ink hover:bg-tag",
};

const sizes = {
  default: "h-11 px-4 text-[15px]",
  sm: "h-9 px-3 text-sm",
  lg: "h-12 px-6 text-base",
  icon: "size-11",
};

const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ className, variant = "default", size = "default", ...props }, ref) => (
    <button
      ref={ref}
      className={cn(
        "inline-flex shrink-0 cursor-pointer items-center justify-center gap-2 whitespace-nowrap rounded-xl font-semibold transition-[opacity,border-color,background-color,color] disabled:pointer-events-none disabled:opacity-50",
        variants[variant],
        sizes[size],
        className
      )}
      {...props}
    />
  )
);
Button.displayName = "Button";

export { Button };
