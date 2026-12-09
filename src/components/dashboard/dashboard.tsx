"use client";

import { useMemo, useState } from "react";
import { useQuery } from "convex/react";
import { api } from "../../../convex/_generated/api";
import { Doc, Id } from "../../../convex/_generated/dataModel";
import { Plus, Upload } from "lucide-react";
import { Button } from "@/components/ui/button";
import { catalogNumber } from "@/lib/utils";
import { DrawerFront } from "@/components/catalog/drawer-front";
import { IndexCard } from "@/components/catalog/index-card";
import { DrawerView } from "./drawer-view";
import { SearchResults } from "./search-results";
import { CreateFolderDialog } from "./create-folder-dialog";
import { CreateLinkDialog, type Mode } from "./create-link-dialog";
import { SiteHeader } from "./site-header";
import { IntakeBar } from "./intake-bar";

interface IntakeState {
  mode: Mode;
  url?: string;
  file?: File | null;
  folderId?: Id<"folders">;
}

export function Dashboard() {
  const [searchTerm, setSearchTerm] = useState("");
  const [showCreateFolder, setShowCreateFolder] = useState(false);
  const [intake, setIntake] = useState<IntakeState | null>(null);
  const [draggingFile, setDraggingFile] = useState(false);
  const [openFolderId, setOpenFolderId] = useState<Id<"folders"> | null>(null);

  const folders = useQuery(api.folders.getUserFolders, {});
  const allItems = useQuery(api.links.getAllUserLinks, {});
  const searchResults = useQuery(
    api.links.searchLinks,
    searchTerm.trim() ? { searchTerm: searchTerm.trim() } : "skip"
  );

  const catalog = useMemo(() => buildCatalog(folders, allItems), [folders, allItems]);

  // Dropping a file anywhere on the page opens the intake with that file.
  const hasFiles = (event: React.DragEvent) => Array.from(event.dataTransfer.types).includes("Files");
  const onDragOver = (event: React.DragEvent) => {
    if (!hasFiles(event) || intake) return;
    event.preventDefault();
    setDraggingFile(true);
  };
  const onDrop = (event: React.DragEvent) => {
    if (!hasFiles(event) || intake) return;
    event.preventDefault();
    setDraggingFile(false);
    const file = event.dataTransfer.files[0];
    if (file) setIntake({ mode: "file", file, folderId: openFolderId ?? undefined });
  };

  const stats = {
    cards: allItems?.length ?? 0,
    drawers: folders?.length ?? 0,
    files: allItems?.filter((item) => item.kind === "file").length ?? 0,
  };
  const openFolder = folders?.find((folder) => folder._id === openFolderId);
  const goHome = () => {
    setSearchTerm("");
    setOpenFolderId(null);
  };

  return (
    <div
      className="min-h-screen bg-paper text-ink"
      onDragOver={onDragOver}
      onDragLeave={(event) => {
        if (event.currentTarget === event.target || !event.relatedTarget) setDraggingFile(false);
      }}
      onDrop={onDrop}
    >
      <div className="mx-auto flex max-w-[1240px] flex-col gap-8 px-4 pb-20 pt-5 sm:gap-10 sm:px-8 sm:pt-7 lg:px-10">
        <SiteHeader searchTerm={searchTerm} onSearchChange={setSearchTerm} onHome={goHome} />

        {searchTerm.trim() ? (
          <SearchResults results={searchResults || []} searchTerm={searchTerm} />
        ) : openFolder ? (
          <DrawerView
            folder={openFolder}
            number={catalog.drawerNumbers.get(openFolder._id) ?? "··"}
            items={catalog.itemsByFolder.get(openFolder._id) ?? []}
            numbers={catalog.numbers}
            onBack={() => setOpenFolderId(null)}
            onAdd={() => setIntake({ mode: "link", folderId: openFolder._id })}
          />
        ) : (
          <>
            <IntakeBar
              stats={stats}
              onFileLink={(url) => setIntake({ mode: "link", url })}
              onUpload={() => setIntake({ mode: "file" })}
            />

            <section aria-labelledby="drawers-heading" className="flex flex-col gap-[18px]">
              <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                  <span className="label-mono text-muted">01 — Cabinet</span>
                  <h2 id="drawers-heading" className="display mt-1 text-[34px]">
                    Drawers
                  </h2>
                </div>
                <Button variant="secondary" onClick={() => setShowCreateFolder(true)}>
                  <Plus className="size-4" aria-hidden="true" />
                  New drawer
                </Button>
              </div>

              {folders === undefined ? (
                <div className="grid grid-cols-[repeat(auto-fill,minmax(240px,1fr))] gap-4" aria-busy="true">
                  {[0, 1, 2, 3].map((i) => (
                    <div key={i} className="h-[178px] animate-pulse rounded-2xl bg-drawer" />
                  ))}
                </div>
              ) : folders.length > 0 ? (
                <div className="grid grid-cols-[repeat(auto-fill,minmax(240px,1fr))] gap-4">
                  {folders.map((folder) => (
                    <DrawerFront
                      key={folder._id}
                      name={folder.name}
                      number={catalog.drawerNumbers.get(folder._id) ?? "··"}
                      items={catalog.itemsByFolder.get(folder._id) ?? []}
                      onOpen={() => setOpenFolderId(folder._id)}
                    />
                  ))}
                </div>
              ) : (
                <div className="flex flex-col items-center gap-3 rounded-2xl border-2 border-dashed border-line px-6 py-12 text-center">
                  <h3 className="text-xl font-bold">The cabinet is empty</h3>
                  <p className="max-w-sm text-muted">Make your first drawer, then file links and files into it.</p>
                  <Button onClick={() => setShowCreateFolder(true)}>
                    <Plus className="size-4" aria-hidden="true" />
                    Make a drawer
                  </Button>
                </div>
              )}
            </section>

            {catalog.recent.length > 0 && (
              <section aria-labelledby="recent-heading" className="flex flex-col gap-[18px]">
                <div>
                  <span className="label-mono text-muted">02 — Just filed</span>
                  <h2 id="recent-heading" className="display mt-1 text-[34px]">
                    Recently filed
                  </h2>
                </div>
                <div className="grid grid-cols-[repeat(auto-fill,minmax(200px,1fr))] gap-4">
                  {catalog.recent.map((item) => (
                    <IndexCard
                      key={item._id}
                      item={item}
                      variant="compact"
                      number={catalog.numbers.get(item._id) ?? ""}
                      drawerName={catalog.folderNames.get(item.folderId)}
                    />
                  ))}
                </div>
              </section>
            )}
          </>
        )}
      </div>

      {draggingFile && (
        <div className="pointer-events-none fixed inset-3 z-40 grid place-items-center rounded-3xl border-2 border-dashed border-ink bg-backdrop">
          <div className="flex items-center gap-3 rounded-2xl bg-card px-6 py-4 text-lg font-bold text-ink">
            <Upload className="size-5" aria-hidden="true" />
            Drop to file it
          </div>
        </div>
      )}

      <CreateFolderDialog open={showCreateFolder} onOpenChange={setShowCreateFolder} />

      {intake && (
        <CreateLinkDialog
          open
          onOpenChange={(open) => !open && setIntake(null)}
          initialMode={intake.mode}
          initialUrl={intake.url}
          initialFile={intake.file}
          defaultFolderId={intake.folderId}
        />
      )}
    </div>
  );
}

/**
 * Derived catalog data: each card's catalog number (its place in filing order),
 * each drawer's number (creation order), cards grouped by drawer, and the newest cards.
 */
function buildCatalog(folders: Doc<"folders">[] | undefined, items: Doc<"links">[] | undefined) {
  const byCreation = [...(items ?? [])].sort((a, b) => a.createdAt - b.createdAt);
  const numbers = new Map(byCreation.map((item, index) => [item._id, catalogNumber(index + 1)]));

  const drawerNumbers = new Map(
    [...(folders ?? [])]
      .sort((a, b) => a.createdAt - b.createdAt)
      .map((folder, index) => [folder._id, String(index + 1).padStart(2, "0")])
  );
  const folderNames = new Map((folders ?? []).map((folder) => [folder._id, folder.name]));

  const itemsByFolder = new Map<string, Doc<"links">[]>();
  for (const item of [...byCreation].reverse()) {
    const list = itemsByFolder.get(item.folderId) ?? [];
    list.push(item);
    itemsByFolder.set(item.folderId, list);
  }

  return { numbers, drawerNumbers, folderNames, itemsByFolder, recent: [...byCreation].reverse().slice(0, 5) };
}
