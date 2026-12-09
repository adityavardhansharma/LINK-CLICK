export type FileCategory =
  | "image"
  | "pdf"
  | "document"
  | "spreadsheet"
  | "presentation"
  | "archive"
  | "audio"
  | "video"
  | "code"
  | "text"
  | "other";

const EXTENSIONS: Record<Exclude<FileCategory, "other">, string[]> = {
  image: ["jpg", "jpeg", "png", "gif", "webp", "svg", "bmp", "ico", "heic", "heif", "avif", "tif", "tiff"],
  pdf: ["pdf"],
  document: ["doc", "docx", "odt", "rtf", "pages"],
  spreadsheet: ["xls", "xlsx", "ods", "csv", "tsv", "numbers"],
  presentation: ["ppt", "pptx", "odp", "key"],
  archive: ["zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz"],
  audio: ["mp3", "wav", "ogg", "m4a", "flac", "aac", "opus"],
  video: ["mp4", "mov", "webm", "mkv", "avi", "m4v"],
  code: ["js", "ts", "tsx", "jsx", "json", "html", "css", "py", "kt", "java", "c", "cpp", "go", "rs", "sh", "xml", "yml", "yaml"],
  text: ["txt", "md", "log"],
};

export function fileExtension(fileName: string | undefined) {
  const dot = fileName?.lastIndexOf(".") ?? -1;
  return dot > 0 ? fileName!.slice(dot + 1).toLowerCase() : "";
}

/** Groups a file by extension first (more specific), then by MIME type. */
export function fileCategory(fileName?: string, mimeType?: string): FileCategory {
  const ext = fileExtension(fileName);
  for (const [category, extensions] of Object.entries(EXTENSIONS)) {
    if (extensions.includes(ext)) return category as FileCategory;
  }

  const mime = (mimeType ?? "").toLowerCase();
  if (mime === "application/pdf") return "pdf";
  if (mime.startsWith("image/")) return "image";
  if (mime.startsWith("audio/")) return "audio";
  if (mime.startsWith("video/")) return "video";
  if (mime.includes("wordprocessing") || mime === "application/msword") return "document";
  if (mime.includes("spreadsheet") || mime.includes("excel")) return "spreadsheet";
  if (mime.includes("presentation") || mime.includes("powerpoint")) return "presentation";
  if (mime.includes("zip") || mime.includes("compressed") || mime.includes("tar")) return "archive";
  if (mime.startsWith("text/")) return "text";
  return "other";
}
