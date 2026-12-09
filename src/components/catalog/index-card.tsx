"use client";

import { ExternalLink, Folder, Trash2 } from "lucide-react";
import type { Doc } from "../../../convex/_generated/dataModel";
import { cn, displayUrl, filedWhen, formatBytes } from "@/lib/utils";
import { SourceStamp } from "./source-stamp";
import { TearTicket } from "./tear-ticket";

type Item = Doc<"links">;

/** File name and size for a file, the readable URL for a link. */
export function itemDetails(item: Item) {
  if (item.kind === "file") {
    return [item.fileName, item.fileSize !== undefined ? formatBytes(item.fileSize) : null].filter(Boolean).join(" · ");
  }
  return displayUrl(item.url);
}

interface IndexCardProps {
  item: Item;
  number: string;
  /** Shown on compact cards and search results, where cards come from many drawers. */
  drawerName?: string;
  /** "compact" for the recently-filed shelf; "full" inside a drawer. */
  variant?: "compact" | "full";
  onDelete?: (item: Item) => void;
  className?: string;
}

/** One saved link or file, drawn as a catalog index card with a tear-off copy ticket. */
export function IndexCard({ item, number, drawerName, variant = "full", onDelete, className }: IndexCardProps) {
  const isFile = item.kind === "file";
  const ticketLabel = isFile ? "Tear off file link" : "Tear off link";

  if (variant === "compact") {
    return (
      <article className={cn("flex flex-col overflow-hidden rounded-xl border border-line bg-card", className)}>
        <div className="flex flex-1 flex-col gap-3 px-4 pb-4 pt-3.5">
          <div className="-mx-4 h-0.5 bg-rule" />
          <div className="flex items-start justify-between gap-2.5">
            <span className="label-mono pt-1 text-[11px] text-muted">{number}</span>
            <SourceStamp item={item} size="md" />
          </div>
          <h3 className="line-clamp-2 text-lg font-bold leading-tight tracking-[-0.02em]">
            <a href={item.url} target="_blank" rel="noopener noreferrer" className="hover:underline">
              {item.title}
            </a>
          </h3>
          <span className="truncate font-mono text-xs text-muted">{itemDetails(item)}</span>
          {drawerName && (
            <span className="mt-auto inline-flex items-center gap-1.5 text-xs font-semibold text-muted">
              <Folder className="size-3.5" aria-hidden="true" />
              {drawerName}
            </span>
          )}
        </div>
        <TearTicket value={item.url} name={item.title} label={ticketLabel} />
      </article>
    );
  }

  return (
    <article className={cn("relative flex min-h-48 overflow-hidden rounded-[14px] border border-line bg-card", className)}>
      <div className="ruled flex min-w-0 flex-1 flex-col gap-2.5 px-4 pb-4 pt-4 [background-position:0_44px] sm:px-[18px]">
        <div className="-mx-4 -mt-4 mb-1 h-0.5 bg-rule sm:-mx-[18px]" />
        <div className="flex items-center gap-3">
          <SourceStamp item={item} size="md" />
          <div className="flex min-w-0 flex-col gap-0.5">
            <h3 className="line-clamp-2 text-[19px] font-bold leading-tight tracking-[-0.02em]">
              <a href={item.url} target="_blank" rel="noopener noreferrer" className="hover:underline">
                {item.title}
              </a>
            </h3>
            <span className="truncate font-mono text-xs text-muted">{itemDetails(item)}</span>
            {drawerName && <span className="text-xs font-semibold text-muted">in {drawerName}</span>}
          </div>
        </div>
        {item.keywords && item.keywords.length > 0 && (
          <ul className="mt-auto flex flex-wrap gap-1.5" aria-label="Keywords">
            {item.keywords.map((keyword) => (
              <li key={keyword} className="rounded-l rounded-r-full bg-tag py-1 pl-2 pr-2.5 text-xs font-semibold">
                {keyword}
              </li>
            ))}
          </ul>
        )}
        <div className={cn("flex items-center justify-between gap-2", !item.keywords?.length && "mt-auto")}>
          <span className="label-mono text-[11px] text-muted">
            {number} · Filed {filedWhen(item.createdAt)}
          </span>
          {onDelete && (
            <button
              type="button"
              onClick={() => onDelete(item)}
              aria-label={`Delete ${item.title}`}
              className="-mr-2 grid size-9 place-items-center rounded-lg text-muted hover:bg-tag hover:text-danger"
            >
              <Trash2 className="size-4" aria-hidden="true" />
            </button>
          )}
        </div>
      </div>
      <div className="flex flex-col">
        <TearTicket value={item.url} name={item.title} label="Tear · copy" orientation="vertical" className="flex-1" />
        <a
          href={item.url}
          target="_blank"
          rel="noopener noreferrer"
          aria-label={`Open ${item.title}`}
          className="grid h-12 w-16 place-items-center border-l-2 border-t border-dashed border-l-line border-t-line text-ink hover:bg-tag"
        >
          <ExternalLink className="size-[18px]" aria-hidden="true" />
        </a>
      </div>
    </article>
  );
}
