"use client";

import { useState } from "react";
import { useMutation, useQuery } from "convex/react";
import { api } from "../../../convex/_generated/api";
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Link as LinkIcon, X, Tag, Upload } from "lucide-react";
import { cn, fileTitle, formatBytes, isValidUrl } from "@/lib/utils";
import { useUploadThing } from "@/lib/uploadthing";
import { SourceStamp } from "@/components/catalog/source-stamp";
import { Id } from "../../../convex/_generated/dataModel";

interface CreateLinkDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  defaultFolderId?: Id<"folders">;
  /** Starting state when opened from the intake bar or a file drop. */
  initialMode?: Mode;
  initialUrl?: string;
  initialFile?: File | null;
}

export type Mode = "link" | "file";

export function CreateLinkDialog({ open, onOpenChange, defaultFolderId, initialMode = "link", initialUrl = "", initialFile = null }: CreateLinkDialogProps) {
  const [mode, setMode] = useState<Mode>(initialFile ? "file" : initialMode);
  const [formData, setFormData] = useState({
    title: initialFile ? fileTitle(initialFile.name) : "",
    url: initialUrl,
    folderId: defaultFolderId || "",
    keywordInput: "",
  });
  const [keywords, setKeywords] = useState<string[]>([]);
  const [file, setFile] = useState<File | null>(initialFile);
  const [dragging, setDragging] = useState(false);
  const [progress, setProgress] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const createLink = useMutation(api.links.createLink);
  const createFileLink = useMutation(api.links.createFileLink);
  const { startUpload } = useUploadThing("linkFile", {
    onUploadProgress: setProgress,
    onUploadError: (err) => setError(err.message || "Upload failed"),
  });

  // Get user's folders for selection
  const folders = useQuery(
    api.folders.getUserFolders,
    {}
  );

  const canSubmit =
    !!formData.folderId &&
    (mode === "link" ? !!formData.title.trim() && !!formData.url.trim() : !!file);

  const resetForm = () => {
    setFormData({
      title: "",
      url: "",
      folderId: defaultFolderId || "",
      keywordInput: "",
    });
    setKeywords([]);
    setFile(null);
    setProgress(0);
    setMode("link");
  };

  const saveLink = async () => {
    if (!isValidUrl(formData.url)) {
      setError("Please enter a valid URL");
      return false;
    }
    await createLink({
      title: formData.title.trim(),
      url: formData.url.trim(),
      keywords: keywords.length > 0 ? keywords : undefined,
      folderId: formData.folderId as Id<"folders">,
    });
    return true;
  };

  const saveFile = async () => {
    if (!file) return false;
    const uploaded = (await startUpload([file]))?.[0];
    if (!uploaded) return false; // onUploadError already set the message
    await createFileLink({
      title: formData.title.trim() || fileTitle(uploaded.name),
      keywords: keywords.length > 0 ? keywords : undefined,
      folderId: formData.folderId as Id<"folders">,
      file: {
        key: uploaded.key,
        url: uploaded.ufsUrl,
        name: uploaded.name,
        size: uploaded.size,
        type: uploaded.type,
      },
    });
    return true;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!canSubmit) return;

    setError("");
    setLoading(true);
    setProgress(0);

    try {
      const saved = mode === "link" ? await saveLink() : await saveFile();
      if (saved) {
        resetForm();
        onOpenChange(false);
      }
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : `Failed to add ${mode}`);
    } finally {
      setLoading(false);
    }
  };

  const chooseFile = (picked: File | undefined) => {
    if (!picked) return;
    setFile(picked);
    setError("");
    // Suggest the file name as the title unless the user already typed one.
    setFormData((prev) => (prev.title.trim() ? prev : { ...prev, title: fileTitle(picked.name) }));
  };

  const handleAddKeyword = (e: React.KeyboardEvent) => {
    if (e.key === "Enter" || e.key === ",") {
      e.preventDefault();
      const keyword = formData.keywordInput.trim();
      if (keyword && !keywords.includes(keyword)) {
        setKeywords([...keywords, keyword]);
        setFormData(prev => ({ ...prev, keywordInput: "" }));
      }
    }
  };

  const removeKeyword = (index: number) => {
    setKeywords(keywords.filter((_, i) => i !== index));
  };

  const handleClose = () => {
    if (loading) return;
    resetForm();
    setError("");
    onOpenChange(false);
  };

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogHeader>
        <div className="flex items-center gap-2 mb-2">
          <div className="glass-effect p-2 rounded-lg">
            {mode === "link" ? (
              <LinkIcon className="h-5 w-5 text-primary" />
            ) : (
              <Upload className="h-5 w-5 text-primary" />
            )}
          </div>
          <DialogTitle>{mode === "link" ? "Add New Link" : "Upload a File"}</DialogTitle>
        </div>
      </DialogHeader>

      <DialogContent>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div
            className="grid grid-cols-2 gap-1 p-1 rounded-lg bg-secondary/50 border border-border/40"
            role="group"
            aria-label="What to add"
          >
            {(["link", "file"] as const).map((option) => (
              <button
                key={option}
                type="button"
                aria-pressed={mode === option}
                disabled={loading}
                onClick={() => {
                  setMode(option);
                  setError("");
                }}
                className={cn(
                  "flex items-center justify-center gap-2 rounded-md px-3 py-1.5 text-sm font-medium transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring",
                  mode === option
                    ? "bg-card text-foreground shadow-sm"
                    : "text-muted-foreground hover:text-foreground"
                )}
              >
                {option === "link" ? <LinkIcon className="h-4 w-4" /> : <Upload className="h-4 w-4" />}
                {option === "link" ? "Link" : "File"}
              </button>
            ))}
          </div>

          {mode === "file" && (
            <div className="space-y-2">
              <span className="text-sm font-medium">File</span>
              <label
                htmlFor="link-file"
                onDragOver={(e) => {
                  e.preventDefault();
                  setDragging(true);
                }}
                onDragLeave={() => setDragging(false)}
                onDrop={(e) => {
                  e.preventDefault();
                  setDragging(false);
                  if (!loading) chooseFile(e.dataTransfer.files[0]);
                }}
                className={cn(
                  "flex flex-col items-center justify-center gap-2 rounded-lg border-2 border-dashed p-6 text-center cursor-pointer transition-colors focus-within:ring-2 focus-within:ring-ring",
                  dragging ? "border-primary bg-primary/5" : "border-border hover:border-primary/60 hover:bg-secondary/30",
                  loading && "pointer-events-none opacity-70"
                )}
              >
                <input
                  id="link-file"
                  type="file"
                  className="sr-only"
                  disabled={loading}
                  onChange={(e) => chooseFile(e.target.files?.[0])}
                />
                {file ? (
                  <>
                    <SourceStamp item={{ url: "", kind: "file", fileName: file.name, fileType: file.type }} size="md" />
                    <span className="text-sm font-medium break-all">{file.name}</span>
                    <span className="text-xs text-muted-foreground">
                      {formatBytes(file.size)} · click or drop to replace
                    </span>
                  </>
                ) : (
                  <>
                    <Upload className="h-8 w-8 text-muted-foreground" />
                    <span className="text-sm font-medium">Drop a file here or click to browse</span>
                    <span className="text-xs text-muted-foreground">
                      Images, PDFs, documents and more, up to 64 MB
                    </span>
                  </>
                )}
              </label>
              {loading && (
                <div
                  className="h-1.5 w-full overflow-hidden rounded-full bg-secondary"
                  role="progressbar"
                  aria-label="Upload progress"
                  aria-valuemin={0}
                  aria-valuemax={100}
                  aria-valuenow={progress}
                >
                  <div className="h-full bg-primary transition-all" style={{ width: `${progress}%` }} />
                </div>
              )}
            </div>
          )}

          <div className="space-y-2">
            <label htmlFor="link-title" className="text-sm font-medium">
              Title{mode === "file" && " (optional)"}
            </label>
            <Input
              id="link-title"
              placeholder={mode === "link" ? "Enter link title" : "Defaults to the file name"}
              value={formData.title}
              onChange={(e) => {
                setFormData(prev => ({ ...prev, title: e.target.value }));
                if (error) setError("");
              }}
              autoFocus
              required={mode === "link"}
            />
          </div>

          {mode === "link" && (
            <div className="space-y-2">
              <label htmlFor="link-url" className="text-sm font-medium">
                URL
              </label>
              <Input
                id="link-url"
                type="url"
                placeholder="https://example.com"
                value={formData.url}
                onChange={(e) => {
                  setFormData(prev => ({ ...prev, url: e.target.value }));
                  if (error) setError("");
                }}
                required
              />
            </div>
          )}

          <div className="space-y-2">
            <label htmlFor="folder-select" className="text-sm font-medium">
              Folder
            </label>
            <select
              id="folder-select"
              value={formData.folderId}
              onChange={(e) => setFormData(prev => ({ ...prev, folderId: e.target.value }))}
              className="glass-input flex h-10 w-full rounded-md px-3 py-2 text-sm"
              required
            >
              <option value="">Select a folder</option>
              {folders?.map((folder) => (
                <option key={folder._id} value={folder._id}>
                  {folder.name}
                </option>
              ))}
            </select>
          </div>

          <div className="space-y-2">
            <label htmlFor="keywords" className="text-sm font-medium flex items-center gap-2">
              <Tag className="h-4 w-4" />
              Keywords (optional)
            </label>

            {keywords.length > 0 && (
              <div className="flex flex-wrap gap-2 mb-2">
                {keywords.map((keyword, index) => (
                  <span
                    key={index}
                    className="inline-flex items-center gap-1 px-2 py-1 rounded-full text-xs bg-secondary text-secondary-foreground"
                  >
                    {keyword}
                    <button
                      type="button"
                      onClick={() => removeKeyword(index)}
                      className="hover:text-destructive"
                      aria-label={`Remove keyword ${keyword}`}
                    >
                      <X className="h-3 w-3" />
                    </button>
                  </span>
                ))}
              </div>
            )}

            <Input
              id="keywords"
              placeholder="Add keywords, press Enter or comma to add"
              value={formData.keywordInput}
              onChange={(e) => setFormData(prev => ({ ...prev, keywordInput: e.target.value }))}
              onKeyDown={handleAddKeyword}
            />
            <p className="text-xs text-muted-foreground">
              Keywords help you find your links later
            </p>
          </div>

          {error && (
            <div className="glass-effect border-destructive/50 bg-destructive/10 text-destructive text-sm p-3 rounded-md">
              {error}
            </div>
          )}

          <DialogFooter>
            <Button type="button" variant="outline" onClick={handleClose} disabled={loading}>
              Cancel
            </Button>
            <Button type="submit" disabled={loading || !canSubmit}>
              {mode === "link"
                ? loading ? "Adding..." : "Add Link"
                : loading ? `Uploading ${progress}%` : "Upload File"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
