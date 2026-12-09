"use client";

import { useState } from "react";
import { useMutation, useQuery } from "convex/react";
import { ArrowRight, Link2, Plus, Upload, X } from "lucide-react";
import { api } from "../../../convex/_generated/api";
import type { Id } from "../../../convex/_generated/dataModel";
import { Dialog, DialogEyebrow, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { FaviconStamp, FileStamp } from "@/components/catalog/source-stamp";
import { cn, displayUrl, fileTitle, formatBytes, hostOf, normalizeUrl } from "@/lib/utils";
import { useUploadThing } from "@/lib/uploadthing";

export type Mode = "link" | "file";

interface IntakeDialogProps {
  onClose: () => void;
  defaultFolderId?: Id<"folders">;
  initialMode?: Mode;
  initialUrl?: string;
  initialFile?: File | null;
}

/**
 * File something: a link or an upload. Mounted only while open, so each opening
 * starts from the props it was opened with (the intake bar, a drop, a drawer).
 */
export function IntakeDialog({ onClose, defaultFolderId, initialMode = "link", initialUrl = "", initialFile = null }: IntakeDialogProps) {
  const folders = useQuery(api.folders.getUserFolders, {});
  const createLink = useMutation(api.links.createLink);
  const createFileLink = useMutation(api.links.createFileLink);
  const createFolder = useMutation(api.folders.createFolder);

  const [mode, setMode] = useState<Mode>(initialFile ? "file" : initialMode);
  const [url, setUrl] = useState(initialUrl);
  const [file, setFile] = useState<File | null>(initialFile);
  const [title, setTitle] = useState(initialFile ? fileTitle(initialFile.name) : "");
  const [pickedFolderId, setPickedFolderId] = useState<string>(defaultFolderId ?? "");
  const [newDrawer, setNewDrawer] = useState("");
  const [keywords, setKeywords] = useState<string[]>([]);
  const [keywordInput, setKeywordInput] = useState("");
  const [dragging, setDragging] = useState(false);
  const [progress, setProgress] = useState(0);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  const { startUpload } = useUploadThing("linkFile", {
    onUploadProgress: setProgress,
    onUploadError: (err) => setError(err.message || "The upload failed"),
  });

  // With a single drawer there's nothing to choose.
  const folderId = pickedFolderId || (folders?.length === 1 ? folders[0]._id : "");
  const folderName = folders?.find((folder) => folder._id === folderId)?.name;
  const normalizedUrl = normalizeUrl(url);
  const canSubmit = Boolean(folderId) && (mode === "link" ? Boolean(normalizedUrl) : Boolean(file)) && !busy;

  const close = () => {
    if (!busy) onClose();
  };

  const chooseFile = (picked: File | undefined) => {
    if (!picked) return;
    setFile(picked);
    setError("");
    if (!title.trim()) setTitle(fileTitle(picked.name));
  };

  const addKeywords = (raw: string) => {
    const next = raw.split(",").map((k) => k.trim()).filter(Boolean);
    setKeywords((current) => [...current, ...next.filter((k) => !current.some((c) => c.toLowerCase() === k.toLowerCase()))]);
    setKeywordInput("");
  };

  const makeDrawer = async () => {
    if (!newDrawer.trim()) return;
    try {
      const id = await createFolder({ name: newDrawer.trim() });
      setPickedFolderId(id);
      setNewDrawer("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Couldn't make the drawer");
    }
  };

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (mode === "link" && !normalizedUrl) {
      setError("Enter a web address, like example.com/article.");
      return;
    }
    if (!canSubmit) return;

    const allKeywords = keywordInput.trim() ? [...keywords, keywordInput.trim()] : keywords;
    setBusy(true);
    setError("");
    setProgress(0);
    try {
      if (mode === "link" && normalizedUrl) {
        await createLink({
          title: title.trim() || hostOf(normalizedUrl),
          url: normalizedUrl,
          keywords: allKeywords.length ? allKeywords : undefined,
          folderId: folderId as Id<"folders">,
        });
      } else if (file) {
        const uploaded = (await startUpload([file]))?.[0];
        if (!uploaded) return; // onUploadError has set the message
        await createFileLink({
          title: title.trim() || fileTitle(uploaded.name),
          keywords: allKeywords.length ? allKeywords : undefined,
          folderId: folderId as Id<"folders">,
          file: { key: uploaded.key, url: uploaded.ufsUrl, name: uploaded.name, size: uploaded.size, type: uploaded.type },
        });
      }
      onClose();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Couldn't file it");
    } finally {
      setBusy(false);
    }
  };

  const previewTitle = title.trim() || (mode === "file" ? (file ? fileTitle(file.name) : "Your file") : normalizedUrl ? hostOf(normalizedUrl) : "Your link");
  const previewDetails =
    mode === "file"
      ? file
        ? `${file.name} · ${formatBytes(file.size)}`
        : "file name · size"
      : normalizedUrl
        ? displayUrl(normalizedUrl)
        : "example.com/article";

  return (
    <Dialog open onOpenChange={(open) => !open && close()} className="max-w-[880px]">
      <DialogHeader>
        <DialogEyebrow>Intake · new card</DialogEyebrow>
        <DialogTitle>File something</DialogTitle>
      </DialogHeader>

      <form onSubmit={submit} className="flex flex-col gap-5" noValidate>
        <div role="group" aria-label="What are you filing" className="flex items-end gap-1.5 border-b-2 border-ink">
          {(
            [
              ["link", "A link", Link2],
              ["file", "A file", Upload],
            ] as const
          ).map(([key, label, Icon]) => {
            const active = mode === key;
            return (
              <button
                key={key}
                type="button"
                aria-pressed={active}
                disabled={busy}
                onClick={() => {
                  setMode(key);
                  setError("");
                }}
                className={cn(
                  "-mb-0.5 inline-flex cursor-pointer items-center gap-2.5 rounded-t-xl border-2 border-b-0 px-5 text-[15px] font-bold transition-[height]",
                  active ? "h-12 border-ink bg-ink text-paper" : "h-11 border-line bg-card text-ink hover:border-ink"
                )}
              >
                <Icon className="size-4" aria-hidden="true" />
                {label}
              </button>
            );
          })}
        </div>

        <div className="grid gap-7 md:grid-cols-[minmax(0,1fr)_280px]">
          <div className="flex min-w-0 flex-col gap-4">
            {mode === "link" ? (
              <div className="flex flex-col gap-1.5">
                <label htmlFor="intake-url" className="text-sm font-semibold">
                  Link
                </label>
                <div className="relative flex h-16 items-center gap-3 rounded-[14px] bg-slot px-[18px] text-slot-ink focus-within:ring-2 focus-within:ring-rule">
                  <span aria-hidden="true" className="absolute inset-x-[18px] top-[9px] h-[3px] rounded-sm bg-slot-lip" />
                  <input
                    id="intake-url"
                    type="text"
                    inputMode="url"
                    autoComplete="off"
                    autoFocus={!initialUrl}
                    value={url}
                    onChange={(event) => {
                      setUrl(event.target.value);
                      setError("");
                    }}
                    placeholder="example.com/article"
                    className="min-w-0 flex-1 bg-transparent text-base font-medium text-slot-ink outline-none placeholder:text-slot-ink/55"
                  />
                </div>
              </div>
            ) : (
              <div className="flex flex-col gap-2.5">
                <label
                  htmlFor="intake-file"
                  onDragOver={(event) => {
                    event.preventDefault();
                    event.stopPropagation();
                    setDragging(true);
                  }}
                  onDragLeave={() => setDragging(false)}
                  onDrop={(event) => {
                    event.preventDefault();
                    event.stopPropagation();
                    setDragging(false);
                    if (!busy) chooseFile(event.dataTransfer.files[0]);
                  }}
                  className={cn(
                    "relative flex min-h-[116px] cursor-pointer items-center gap-4 rounded-2xl bg-slot px-5 py-6 text-slot-ink focus-within:ring-2 focus-within:ring-rule",
                    dragging && "ring-2 ring-rule",
                    busy && "pointer-events-none opacity-80"
                  )}
                >
                  <span aria-hidden="true" className="absolute inset-x-5 top-3 h-[3px] rounded-sm bg-slot-lip" />
                  <input
                    id="intake-file"
                    type="file"
                    className="sr-only"
                    disabled={busy}
                    onChange={(event) => chooseFile(event.target.files?.[0])}
                  />
                  {file ? (
                    <>
                      <FileStamp fileName={file.name} fileType={file.type} size="lg" inheritColor />
                      <span className="flex min-w-0 flex-col gap-1">
                        <span className="truncate text-[17px] font-bold">{file.name}</span>
                        <span className="font-mono text-xs opacity-75">{formatBytes(file.size)} · click or drop to replace</span>
                      </span>
                    </>
                  ) : (
                    <>
                      <Upload className="size-7 shrink-0 opacity-80" aria-hidden="true" />
                      <span className="flex flex-col gap-1">
                        <span className="text-[17px] font-bold">Drop a file here, or click to choose</span>
                        <span className="font-mono text-xs opacity-75">Images, PDFs, documents and more · up to 64 MB</span>
                      </span>
                    </>
                  )}
                </label>
                {busy && (
                  <div
                    role="progressbar"
                    aria-label="Upload progress"
                    aria-valuemin={0}
                    aria-valuemax={100}
                    aria-valuenow={progress}
                    className="relative h-[22px] overflow-hidden rounded-md bg-drawer"
                  >
                    <div className="absolute inset-y-0 left-0 bg-ink transition-[width]" style={{ width: `${progress}%` }} />
                    <div
                      aria-hidden="true"
                      className="absolute inset-0 opacity-50"
                      style={{ backgroundImage: "repeating-linear-gradient(to right, var(--holder) 0 1px, transparent 1px 10%)" }}
                    />
                    <span className="label-mono absolute right-1.5 top-[2px] rounded bg-card px-1.5 py-px text-[11px] font-bold text-ink">
                      Uploading {progress}%
                    </span>
                  </div>
                )}
              </div>
            )}

            <div className="flex flex-col gap-1.5">
              <label htmlFor="intake-title" className="text-sm font-semibold">
                Title <span className="font-normal text-muted">— optional, we’ll use the {mode === "file" ? "file name" : "site name"}</span>
              </label>
              <Input id="intake-title" value={title} onChange={(event) => setTitle(event.target.value)} />
            </div>

            <fieldset className="flex flex-col gap-2">
              <legend className="mb-2 text-sm font-semibold">Drawer</legend>
              {folders === undefined ? (
                <div className="h-10 w-48 animate-pulse rounded-lg bg-drawer" />
              ) : folders.length > 0 ? (
                <div className="flex flex-wrap gap-2">
                  {folders.map((folder) => {
                    const selected = folder._id === folderId;
                    return (
                      <label
                        key={folder._id}
                        className={cn(
                          "inline-flex h-10 cursor-pointer items-center rounded-lg border-[1.5px] px-3.5 text-sm font-semibold focus-within:ring-2 focus-within:ring-rule",
                          selected ? "border-ink bg-ink text-paper" : "border-line text-ink hover:border-ink"
                        )}
                      >
                        <input
                          type="radio"
                          name="drawer"
                          value={folder._id}
                          checked={selected}
                          onChange={() => setPickedFolderId(folder._id)}
                          className="sr-only"
                        />
                        {folder.name}
                      </label>
                    );
                  })}
                </div>
              ) : (
                <div className="flex flex-col gap-2 sm:flex-row">
                  <Input
                    aria-label="New drawer label"
                    placeholder="Make your first drawer, e.g. Reading"
                    value={newDrawer}
                    onChange={(event) => setNewDrawer(event.target.value)}
                    onKeyDown={(event) => {
                      if (event.key === "Enter") {
                        event.preventDefault();
                        void makeDrawer();
                      }
                    }}
                  />
                  <Button type="button" variant="secondary" onClick={makeDrawer} disabled={!newDrawer.trim()} className="h-12">
                    <Plus className="size-4" aria-hidden="true" />
                    Make drawer
                  </Button>
                </div>
              )}
            </fieldset>

            <div className="flex flex-col gap-2">
              <label htmlFor="intake-keywords" className="text-sm font-semibold">
                Keywords <span className="font-normal text-muted">— optional</span>
              </label>
              <div className="flex min-h-12 flex-wrap items-center gap-1.5 rounded-xl border border-line bg-paper px-2.5 py-1.5 focus-within:border-ink">
                {keywords.map((keyword) => (
                  <span key={keyword} className="inline-flex items-center gap-1 rounded-l rounded-r-full bg-tag py-1 pl-2.5 pr-1 text-[13px] font-semibold">
                    {keyword}
                    <button
                      type="button"
                      onClick={() => setKeywords((current) => current.filter((k) => k !== keyword))}
                      aria-label={`Remove keyword ${keyword}`}
                      className="grid size-6 place-items-center rounded-full hover:bg-line"
                    >
                      <X className="size-3" aria-hidden="true" />
                    </button>
                  </span>
                ))}
                <input
                  id="intake-keywords"
                  value={keywordInput}
                  onChange={(event) => setKeywordInput(event.target.value)}
                  onKeyDown={(event) => {
                    if ((event.key === "Enter" || event.key === ",") && keywordInput.trim()) {
                      event.preventDefault();
                      addKeywords(keywordInput);
                    } else if (event.key === "Backspace" && !keywordInput && keywords.length) {
                      setKeywords((current) => current.slice(0, -1));
                    }
                  }}
                  placeholder={keywords.length ? "" : "add one, then Enter"}
                  className="h-9 min-w-[120px] flex-1 bg-transparent px-1 text-sm text-ink outline-none placeholder:text-muted"
                />
              </div>
            </div>
          </div>

          <aside aria-label="Preview of the card" className="hidden flex-col gap-2.5 md:flex">
            <span className="label-mono text-[11px] text-muted">Preview — how it’s filed</span>
            <div className="rotate-[1.5deg] overflow-hidden rounded-xl border border-line bg-card shadow-[0_12px_28px_rgb(0_0_0/0.12)]">
              <div className="flex flex-col gap-3 px-4 pb-4 pt-3.5">
                <div className="-mx-4 h-0.5 bg-rule" />
                <div className="flex items-start justify-between">
                  <span className="label-mono pt-1 text-[11px] text-muted">LC·NEW</span>
                  {mode === "file" ? (
                    <FileStamp fileName={file?.name} fileType={file?.type} />
                  ) : normalizedUrl ? (
                    <FaviconStamp url={normalizedUrl} />
                  ) : (
                    <span className="size-10 rounded-[10px] border-2 border-dashed border-line" />
                  )}
                </div>
                <span className="line-clamp-2 text-lg font-bold leading-tight tracking-[-0.02em]">{previewTitle}</span>
                <span className="truncate font-mono text-xs text-muted">{previewDetails}</span>
                <span className="text-xs font-semibold text-muted">Drawer · {folderName ?? "choose one"}</span>
              </div>
              <div className="label-mono flex h-[42px] items-center justify-center border-t-2 border-dashed border-line bg-ticket text-[11px] font-bold text-ink">
                Tear off {mode === "file" ? "file link" : "link"}
              </div>
            </div>
            <p className="mt-1.5 text-[13px] leading-relaxed text-muted">
              {mode === "file"
                ? "Files are stored with UploadThing. Tearing off the ticket copies a link anyone can open."
                : "It gets the site’s favicon as its stamp, so you can spot it in the drawer."}
            </p>
          </aside>
        </div>

        {error && (
          <p role="alert" className="rounded-xl border border-danger p-3 text-sm font-semibold text-danger">
            {error}
          </p>
        )}

        <div className="flex flex-col-reverse gap-2.5 sm:flex-row sm:justify-end">
          <Button type="button" variant="secondary" onClick={close} disabled={busy} className="h-12">
            Cancel
          </Button>
          <Button type="submit" disabled={!canSubmit} className="h-12 px-6 font-bold">
            {busy ? (mode === "file" ? `Uploading ${progress}%` : "Filing…") : mode === "file" ? "Upload & file it" : "File it"}
            {!busy && <ArrowRight className="size-[18px]" aria-hidden="true" />}
          </Button>
        </div>
      </form>
    </Dialog>
  );
}
