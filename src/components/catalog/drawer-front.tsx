"use client";

import type { Doc } from "../../../convex/_generated/dataModel";
import { cn } from "@/lib/utils";
import { SourceStamp } from "./source-stamp";

interface DrawerFrontProps {
  name: string;
  /** "01", "02", … in cabinet order. */
  number: string;
  items: Doc<"links">[];
  onOpen: () => void;
  className?: string;
}

function plural(count: number, word: string) {
  return `${count} ${word}${count === 1 ? "" : "s"}`;
}

/** A folder, drawn as a card-catalog drawer: number plate, label holder, pull and a peek at what's inside. */
export function DrawerFront({ name, number, items, onOpen, className }: DrawerFrontProps) {
  const files = items.filter((item) => item.kind === "file").length;
  const links = items.length - files;
  const peek = items.slice(0, 3);

  return (
    <button
      type="button"
      onClick={onOpen}
      className={cn(
        "group relative flex w-full cursor-pointer flex-col gap-4 rounded-2xl border border-line bg-drawer px-4 pb-[18px] pt-4 text-left text-ink shadow-[inset_0_-6px_0_var(--shade)] transition-transform hover:-translate-y-0.5",
        className
      )}
    >
      <span className="label-mono flex items-center justify-between text-[11px] text-muted">
        <span>DRW {number}</span>
        <span>{plural(items.length, "card")}</span>
      </span>
      <span className="relative mx-auto block w-[82%] rounded-md border-[1.5px] border-holder bg-card px-4 py-2.5 text-center">
        <span aria-hidden="true" className="absolute left-[5px] top-1/2 size-[5px] -translate-y-1/2 rounded-full bg-holder" />
        <span aria-hidden="true" className="absolute right-[5px] top-1/2 size-[5px] -translate-y-1/2 rounded-full bg-holder" />
        <span className="block truncate text-xl font-bold tracking-[-0.02em]">{name}</span>
      </span>
      <span
        aria-hidden="true"
        className="mx-auto block h-3 w-[70px] rounded-full bg-handle shadow-[inset_0_-3px_0_var(--shade)] transition-transform group-hover:translate-y-0.5"
      />
      <span className="flex items-center justify-between gap-2">
        <span className="font-mono text-xs text-muted">
          {plural(links, "link")} · {plural(files, "file")}
        </span>
        <span className="flex pl-1.5" aria-hidden="true">
          {peek.map((item) => (
            <SourceStamp key={item._id} item={item} size="sm" className="-ml-1.5 ring-2 ring-drawer" />
          ))}
        </span>
      </span>
    </button>
  );
}
