"use client";

import { useMemo, useState } from "react";
import { useMutation } from "convex/react";
import { ArrowLeft, PenLine, Plus, Trash2 } from "lucide-react";
import { api } from "../../../convex/_generated/api";
import type { Doc } from "../../../convex/_generated/dataModel";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Dialog, DialogContent, DialogEyebrow, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { IndexCard } from "@/components/catalog/index-card";
import { cn, filedWhen } from "@/lib/utils";

type Item = Doc<"links">;
type Filter = "all" | "link" | "file";
type Sort = "newest" | "oldest" | "title";

interface DrawerViewProps {
  folder: Doc<"folders">;
  number: string;
  items: Item[];
  numbers: Map<string, string>;
  onBack: () => void;
  onAdd: () => void;
}

/** One drawer pulled open: its label, divider tabs, and every card in it. */
export function DrawerView({ folder, number, items, numbers, onBack, onAdd }: DrawerViewProps) {
  const [filter, setFilter] = useState<Filter>("all");
  const [sort, setSort] = useState<Sort>("newest");
  const [relabeling, setRelabeling] = useState(false);

  const deleteLink = useMutation(api.links.deleteLink);
  const deleteFolder = useMutation(api.folders.deleteFolder);

  const files = items.filter((item) => item.kind === "file").length;
  const counts: Record<Filter, number> = { all: items.length, link: items.length - files, file: files };

  const shown = useMemo(() => {
    const list = items.filter((item) => filter === "all" || (item.kind ?? "link") === filter);
    if (sort === "title") return [...list].sort((a, b) => a.title.localeCompare(b.title));
    if (sort === "oldest") return [...list].sort((a, b) => a.createdAt - b.createdAt);
    return [...list].sort((a, b) => b.createdAt - a.createdAt);
  }, [items, filter, sort]);

  const handleDeleteCard = async (item: Item) => {
    const what = item.kind === "file" ? "This also deletes the uploaded file." : "";
    if (!confirm(`Delete “${item.title}”? ${what}`.trim())) return;
    try {
      await deleteLink({ linkId: item._id });
    } catch {
      alert("Couldn't delete the card. Please try again.");
    }
  };

  const handleDeleteDrawer = async () => {
    if (!confirm(`Delete the “${folder.name}” drawer and all ${items.length} cards in it? Uploaded files are deleted too.`)) return;
    try {
      await deleteFolder({ folderId: folder._id });
      onBack();
    } catch {
      alert("Couldn't delete the drawer. Please try again.");
    }
  };

  return (
    <div className="flex flex-col gap-6 sm:gap-7">
      <nav aria-label="Breadcrumb" className="label-mono flex items-center gap-2.5 text-muted">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex h-11 cursor-pointer items-center gap-2 rounded-xl border border-line bg-card px-3.5 text-ink hover:border-ink"
        >
          <ArrowLeft className="size-4" aria-hidden="true" />
          Cabinet
        </button>
        <span aria-hidden="true">/</span>
        <span aria-current="page">DRW {number}</span>
      </nav>

      <header className="flex flex-wrap items-center justify-between gap-6 rounded-[22px] border border-line bg-drawer px-5 pb-7 pt-6 shadow-[inset_0_-8px_0_var(--shade)] sm:px-7">
        <div className="flex min-w-0 flex-col gap-3.5">
          <span className="label-mono text-muted">
            Drawer {number} · opened · updated {filedWhen(folder.updatedAt).toLowerCase()}
          </span>
          <div className="relative min-w-0 self-start rounded-lg border-2 border-holder bg-card px-8 py-2.5 sm:px-9">
            <span aria-hidden="true" className="absolute left-2.5 top-1/2 size-[7px] -translate-y-1/2 rounded-full bg-holder" />
            <span aria-hidden="true" className="absolute right-2.5 top-1/2 size-[7px] -translate-y-1/2 rounded-full bg-holder" />
            <h1 className="display break-words text-[clamp(2.25rem,6vw,3.25rem)] leading-none">{folder.name}</h1>
          </div>
          <span className="font-mono text-[13px] text-muted">
            <b className="text-ink">{counts.link}</b> links · <b className="text-ink">{counts.file}</b> files
          </span>
        </div>
        <div className="flex flex-wrap gap-2.5">
          <Button variant="secondary" onClick={() => setRelabeling(true)}>
            <PenLine className="size-4" aria-hidden="true" />
            Relabel
          </Button>
          <Button variant="destructive" onClick={handleDeleteDrawer}>
            <Trash2 className="size-4" aria-hidden="true" />
            Delete
          </Button>
          <Button onClick={onAdd} className="font-bold">
            <Plus className="size-4" aria-hidden="true" />
            File into {folder.name.length > 18 ? "drawer" : folder.name}
          </Button>
        </div>
      </header>

      <div className="flex flex-wrap items-end justify-between gap-x-4 gap-y-3 border-b-2 border-ink">
        <div role="group" aria-label="Show" className="-mb-0.5 flex items-end gap-1.5 overflow-x-auto">
          {(
            [
              ["all", "Everything"],
              ["link", "Links"],
              ["file", "Files"],
            ] as const
          ).map(([key, label]) => {
            const active = filter === key;
            return (
              <button
                key={key}
                type="button"
                aria-pressed={active}
                onClick={() => setFilter(key)}
                className={cn(
                  "inline-flex cursor-pointer items-center gap-2.5 whitespace-nowrap rounded-t-xl border-2 border-b-0 px-4 text-[15px] font-bold transition-[height] sm:px-5",
                  active ? "h-12 border-ink bg-ink text-paper" : "h-11 border-line bg-card text-ink hover:border-ink"
                )}
              >
                {label}
                <span className="font-mono text-xs font-medium opacity-75">{counts[key]}</span>
              </button>
            );
          })}
        </div>
        <label className="label-mono flex items-center gap-2 pb-2.5 text-muted">
          Sort
          <select
            value={sort}
            onChange={(event) => setSort(event.target.value as Sort)}
            className="h-11 cursor-pointer rounded-xl border border-line bg-card px-3 font-mono text-xs uppercase text-ink"
          >
            <option value="newest">Newest first</option>
            <option value="oldest">Oldest first</option>
            <option value="title">A–Z</option>
          </select>
        </label>
      </div>

      {shown.length > 0 ? (
        <div className="grid grid-cols-[repeat(auto-fill,minmax(min(100%,340px),1fr))] gap-4 sm:gap-[18px]">
          {shown.map((item) => (
            <IndexCard key={item._id} item={item} number={numbers.get(item._id) ?? ""} onDelete={handleDeleteCard} />
          ))}
        </div>
      ) : (
        <div className="flex flex-col items-center gap-3 rounded-2xl border-2 border-dashed border-line px-6 py-14 text-center">
          <h2 className="text-xl font-bold">
            {items.length === 0 ? "This drawer is empty" : filter === "file" ? "No files in here yet" : "No links in here yet"}
          </h2>
          <p className="max-w-sm text-muted">File a link or drop a file, and it lands here as a card you can copy from.</p>
          <Button onClick={onAdd}>
            <Plus className="size-4" aria-hidden="true" />
            File something
          </Button>
        </div>
      )}

      <RelabelDialog folder={folder} open={relabeling} onOpenChange={setRelabeling} />
    </div>
  );
}

function RelabelDialog({ folder, open, onOpenChange }: { folder: Doc<"folders">; open: boolean; onOpenChange: (open: boolean) => void }) {
  const [name, setName] = useState(folder.name);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const updateFolder = useMutation(api.folders.updateFolder);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setSaving(true);
    setError("");
    try {
      await updateFolder({ folderId: folder._id, name: name.trim() });
      onOpenChange(false);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Couldn't relabel the drawer");
    } finally {
      setSaving(false);
    }
  };

  return (
    <Dialog
      open={open}
      onOpenChange={(next) => {
        if (next) setName(folder.name);
        setError("");
        onOpenChange(next);
      }}
      className="max-w-md"
    >
      <DialogHeader>
        <DialogEyebrow>Drawer · relabel</DialogEyebrow>
        <DialogTitle>Relabel drawer</DialogTitle>
      </DialogHeader>
      <DialogContent>
        <form onSubmit={submit} className="space-y-4">
          <div className="space-y-2">
            <label htmlFor="relabel" className="text-sm font-semibold">
              Label
            </label>
            <Input id="relabel" value={name} onChange={(event) => setName(event.target.value)} autoFocus required />
          </div>
          {error && (
            <p role="alert" className="rounded-xl border border-danger p-3 text-sm font-semibold text-danger">
              {error}
            </p>
          )}
          <DialogFooter>
            <Button type="button" variant="secondary" onClick={() => onOpenChange(false)}>
              Cancel
            </Button>
            <Button type="submit" disabled={saving || !name.trim() || name.trim() === folder.name}>
              {saving ? "Saving…" : "Save label"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
