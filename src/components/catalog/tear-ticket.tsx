"use client";

import { useEffect, useRef, useState } from "react";
import { Copy, Check } from "lucide-react";
import { cn, copyToClipboard } from "@/lib/utils";

interface TearTicketProps {
  /** The link to copy. */
  value: string;
  /** What is being copied, for screen readers: "Copy link to <name>". */
  name: string;
  label?: string;
  orientation?: "horizontal" | "vertical";
  className?: string;
}

/**
 * The perforated stub on every card. Tearing it off (clicking) copies the link,
 * and it flips to ink until the copy is acknowledged.
 */
export function TearTicket({ value, name, label = "Tear off link", orientation = "horizontal", className }: TearTicketProps) {
  const [state, setState] = useState<"idle" | "copied" | "failed">("idle");
  const timer = useRef<ReturnType<typeof setTimeout>>(undefined);

  useEffect(() => () => clearTimeout(timer.current), []);

  const tear = async () => {
    clearTimeout(timer.current);
    try {
      await copyToClipboard(value);
      setState("copied");
    } catch {
      setState("failed");
    }
    timer.current = setTimeout(() => setState("idle"), 1800);
  };

  const vertical = orientation === "vertical";
  const text = state === "copied" ? "Copied" : state === "failed" ? "Copy failed" : label;
  const Icon = state === "copied" ? Check : Copy;

  return (
    <div
      className={cn(
        "relative flex border-dashed border-line",
        vertical ? "w-16 shrink-0 flex-col border-l-2" : "border-t-2",
        className
      )}
    >
      {/* the punched notches at each end of the perforation */}
      <span
        aria-hidden="true"
        className={cn(
          "absolute size-4 rounded-full border border-line bg-paper",
          vertical ? "-left-[9px] -top-[9px]" : "-left-[9px] -top-[9px]"
        )}
      />
      <span
        aria-hidden="true"
        className={cn(
          "absolute size-4 rounded-full border border-line bg-paper",
          vertical ? "-bottom-[9px] -left-[9px]" : "-right-[9px] -top-[9px]"
        )}
      />
      <button
        type="button"
        onClick={tear}
        aria-label={`Copy link to ${name}`}
        className={cn(
          "flex flex-1 cursor-pointer items-center justify-center gap-2 font-mono text-[11px] font-bold uppercase tracking-[0.12em] transition-colors",
          vertical ? "min-h-24 flex-col gap-2.5" : "h-11",
          state === "copied" ? "bg-copied text-copied-ink" : "bg-ticket text-ink hover:bg-tag"
        )}
      >
        <Icon className="size-3.5" aria-hidden="true" />
        <span className={cn(vertical && "rotate-180 [writing-mode:vertical-rl]")}>{text}</span>
      </button>
      <span aria-live="polite" className="sr-only">
        {state === "copied" ? `Copied link to ${name}` : state === "failed" ? "Couldn't copy the link" : ""}
      </span>
    </div>
  );
}
