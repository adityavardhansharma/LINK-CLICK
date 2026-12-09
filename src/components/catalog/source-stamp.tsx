"use client";

import { useState } from "react";
import { cn } from "@/lib/utils";
import { fileCategory, fileExtension } from "@/lib/file-types";

export interface StampItem {
  url: string;
  kind?: "link" | "file";
  fileName?: string;
  fileType?: string;
}

const SIZES = {
  sm: { tile: "size-8 rounded-lg text-sm", img: "size-4", stamp: "px-1.5 py-0.5 text-[10px]" },
  md: { tile: "size-10 rounded-[10px] text-lg", img: "size-5", stamp: "px-2 py-1 text-xs" },
  lg: { tile: "size-12 rounded-xl text-xl", img: "size-6", stamp: "px-2.5 py-1 text-sm" },
};

// Deep tones that keep white letters readable.
const MONOGRAM_COLORS = ["#7b3fe4", "#b7410e", "#1f6feb", "#c2185b", "#2e7d32", "#5e6ad2", "#8a5a00", "#00796b", "#37474f", "#a1288f"];

function hostOf(url: string) {
  try {
    return new URL(url).hostname.replace(/^www\./, "");
  } catch {
    return "";
  }
}

function monogramColor(host: string) {
  let hash = 0;
  for (const char of host) hash = (hash * 31 + char.charCodeAt(0)) | 0;
  return MONOGRAM_COLORS[Math.abs(hash) % MONOGRAM_COLORS.length];
}

/** Where a card came from: the site's favicon for a link, a rubber stamp of the type for a file. */
export function SourceStamp({ item, size = "md", className }: { item: StampItem; size?: keyof typeof SIZES; className?: string }) {
  if (item.kind === "file") return <FileStamp fileName={item.fileName} fileType={item.fileType} size={size} className={className} />;
  return <FaviconStamp url={item.url} size={size} className={className} />;
}

export function FileStamp({
  fileName,
  fileType,
  size = "md",
  className,
  inheritColor = false,
}: {
  fileName?: string;
  fileType?: string;
  size?: keyof typeof SIZES;
  className?: string;
  /** Use the surrounding text color, e.g. on the dark intake slot. */
  inheritColor?: boolean;
}) {
  const category = fileCategory(fileName, fileType);
  const ext = fileExtension(fileName);
  const label = (ext && ext.length <= 4 ? ext : category === "other" ? "file" : category.slice(0, 4)).toUpperCase();

  return (
    <span
      title={ext ? `${ext.toUpperCase()} file` : "File"}
      className={cn(
        "inline-block shrink-0 -rotate-6 rounded border-2 font-mono font-bold tracking-[0.08em] outline outline-1 outline-offset-2",
        SIZES[size].stamp,
        className
      )}
      style={{ color: inheritColor ? undefined : `var(--stamp-${category})`, borderColor: "currentColor", outlineColor: "currentColor" }}
    >
      {label}
    </span>
  );
}

export function FaviconStamp({ url, size = "md", className }: { url: string; size?: keyof typeof SIZES; className?: string }) {
  const host = hostOf(url);
  const [failedHost, setFailedHost] = useState<string | null>(null);
  const showFavicon = Boolean(host) && failedHost !== host;

  if (!showFavicon) {
    return (
      <span
        aria-hidden="true"
        className={cn("grid shrink-0 place-items-center font-mono font-extrabold text-white", SIZES[size].tile, className)}
        style={{ background: monogramColor(host || url) }}
      >
        {(host.match(/[a-z0-9]/i)?.[0] ?? "•").toUpperCase()}
      </span>
    );
  }

  return (
    <span className={cn("grid shrink-0 place-items-center border border-line bg-card", SIZES[size].tile, className)}>
      {/* Favicons come from many hosts at tiny sizes; next/image optimization adds nothing here. */}
      {/* eslint-disable-next-line @next/next/no-img-element */}
      <img
        src={`https://www.google.com/s2/favicons?sz=64&domain=${encodeURIComponent(host)}`}
        alt=""
        className={SIZES[size].img}
        loading="lazy"
        referrerPolicy="no-referrer"
        onError={() => setFailedHost(host)}
      />
    </span>
  );
}
