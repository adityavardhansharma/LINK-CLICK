"use client";

import { useState } from "react";
import {
  File,
  FileArchive,
  FileAudio,
  FileCode,
  FileImage,
  FileSpreadsheet,
  FileText,
  FileVideo,
  Link as LinkIcon,
  Presentation,
  type LucideIcon,
} from "lucide-react";
import { cn } from "@/lib/utils";
import { fileCategory, fileExtension, type FileCategory } from "@/lib/file-types";

export interface IconItem {
  url: string;
  kind?: "link" | "file";
  fileName?: string;
  fileType?: string;
}

const FILE_STYLES: Record<FileCategory, { icon: LucideIcon; className: string }> = {
  image: { icon: FileImage, className: "bg-violet-50 text-violet-600 border-violet-200" },
  pdf: { icon: FileText, className: "bg-red-50 text-red-600 border-red-200" },
  document: { icon: FileText, className: "bg-blue-50 text-blue-600 border-blue-200" },
  spreadsheet: { icon: FileSpreadsheet, className: "bg-emerald-50 text-emerald-600 border-emerald-200" },
  presentation: { icon: Presentation, className: "bg-orange-50 text-orange-600 border-orange-200" },
  archive: { icon: FileArchive, className: "bg-amber-50 text-amber-700 border-amber-200" },
  audio: { icon: FileAudio, className: "bg-pink-50 text-pink-600 border-pink-200" },
  video: { icon: FileVideo, className: "bg-fuchsia-50 text-fuchsia-600 border-fuchsia-200" },
  code: { icon: FileCode, className: "bg-slate-50 text-slate-600 border-slate-200" },
  text: { icon: FileText, className: "bg-stone-50 text-stone-600 border-stone-200" },
  other: { icon: File, className: "bg-secondary/60 text-muted-foreground border-border" },
};

const SIZES = {
  sm: { box: "h-8 w-8 rounded-md", icon: "h-4 w-4", favicon: "h-4 w-4", label: "text-[8px]" },
  md: { box: "h-10 w-10 rounded-lg", icon: "h-5 w-5", favicon: "h-5 w-5", label: "text-[9px]" },
};

function hostOf(url: string) {
  try {
    return new URL(url).hostname;
  } catch {
    return "";
  }
}

/** Site favicon for saved URLs; a file-type badge (PDF, image, Word, ...) for uploaded files. */
export function ItemIcon({ item, size = "sm", className }: { item: IconItem; size?: keyof typeof SIZES; className?: string }) {
  const dims = SIZES[size];

  if (item.kind === "file") {
    const category = fileCategory(item.fileName, item.fileType);
    const { icon: Icon, className: tone } = FILE_STYLES[category];
    const ext = fileExtension(item.fileName);
    return (
      <div
        className={cn("relative flex flex-shrink-0 items-center justify-center border", dims.box, tone, className)}
        title={ext ? `${ext.toUpperCase()} file` : "File"}
      >
        <Icon className={dims.icon} aria-hidden="true" />
        {ext && ext.length <= 4 && (
          <span
            className={cn(
              "absolute -bottom-1 left-1/2 -translate-x-1/2 rounded px-0.5 font-semibold uppercase leading-tight bg-card border border-current",
              dims.label
            )}
            aria-hidden="true"
          >
            {ext}
          </span>
        )}
      </div>
    );
  }

  return <Favicon url={item.url} dims={dims} className={className} />;
}

function Favicon({ url, dims, className }: { url: string; dims: (typeof SIZES)[keyof typeof SIZES]; className?: string }) {
  const host = hostOf(url);
  const [failedHost, setFailedHost] = useState<string | null>(null);
  const showFavicon = host && failedHost !== host;

  return (
    <div
      className={cn(
        "flex flex-shrink-0 items-center justify-center border border-border/60 bg-card overflow-hidden",
        dims.box,
        className
      )}
    >
      {showFavicon ? (
        // Favicons come from many hosts at tiny sizes; next/image optimization adds nothing here.
        // eslint-disable-next-line @next/next/no-img-element
        <img
          src={`https://www.google.com/s2/favicons?sz=64&domain=${encodeURIComponent(host)}`}
          alt=""
          className={dims.favicon}
          loading="lazy"
          referrerPolicy="no-referrer"
          onError={() => setFailedHost(host)}
        />
      ) : (
        <LinkIcon className={cn(dims.icon, "text-primary")} aria-hidden="true" />
      )}
    </div>
  );
}
