import { cn } from "@/lib/utils";

/** An index card with its red rule and rod hole: the Link Click mark. */
export function LogoMark({ className }: { className?: string }) {
  return (
    <span
      aria-hidden="true"
      className={cn("relative block h-7 w-[38px] shrink-0 rounded-[5px] border-[1.5px] border-ink bg-card", className)}
    >
      <span className="absolute inset-x-1 top-1.5 h-0.5 bg-rule" />
      <span className="absolute bottom-1 left-1/2 size-[7px] -translate-x-1/2 rounded-full bg-ink" />
    </span>
  );
}

export function Wordmark({ className }: { className?: string }) {
  return (
    <span className={cn("flex items-center gap-3", className)}>
      <LogoMark />
      <span className="flex flex-col leading-none">
        <span className="text-[21px] font-extrabold tracking-[-0.03em]">Link Click</span>
        <span className="label-mono mt-1 text-[10px] tracking-[0.18em] text-muted">The catalog</span>
      </span>
    </span>
  );
}
