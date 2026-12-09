"use client";

import { useState } from "react";
import { useQuery, useMutation } from "convex/react";
import { api } from "../../../convex/_generated/api";
import { Id } from "../../../convex/_generated/dataModel";
import { Folder, Plus, Upload } from "lucide-react";
import { Button } from "@/components/ui/button";
import { FolderCard } from "./folder-card";
import { SearchResults } from "./search-results";
import { CreateFolderDialog } from "./create-folder-dialog";
import { CreateLinkDialog, type Mode } from "./create-link-dialog";
import { SiteHeader } from "./site-header";
import { IntakeBar } from "./intake-bar";

interface IntakeState {
  mode: Mode;
  url?: string;
  file?: File | null;
}

export function Dashboard() {
  const [searchTerm, setSearchTerm] = useState("");
  const [showCreateFolder, setShowCreateFolder] = useState(false);
  const [intake, setIntake] = useState<IntakeState | null>(null);
  const [draggingFile, setDraggingFile] = useState(false);

  const folders = useQuery(api.folders.getUserFolders, {});
  const allItems = useQuery(api.links.getAllUserLinks, {});
  const searchResults = useQuery(
    api.links.searchLinks,
    searchTerm.trim() ? { searchTerm: searchTerm.trim() } : "skip"
  );

  const deleteFolder = useMutation(api.folders.deleteFolder);

  const handleDeleteFolder = async (folderId: string) => {
    if (confirm("Delete this drawer? Every card in it is deleted too, including uploaded files.")) {
      try {
        await deleteFolder({ folderId: folderId as Id<"folders"> });
      } catch (error) {
        console.error("Failed to delete folder:", error);
        alert("Couldn't delete the drawer. Please try again.");
      }
    }
  };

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
    if (file) setIntake({ mode: "file", file });
  };

  const stats = {
    cards: allItems?.length ?? 0,
    drawers: folders?.length ?? 0,
    files: allItems?.filter((item) => item.kind === "file").length ?? 0,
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
        <SiteHeader searchTerm={searchTerm} onSearchChange={setSearchTerm} onHome={() => setSearchTerm("")} />

        {searchTerm.trim() ? (
          <SearchResults results={searchResults || []} searchTerm={searchTerm} />
        ) : (
          <>
            <IntakeBar
              stats={stats}
              onFileLink={(url) => setIntake({ mode: "link", url })}
              onUpload={() => setIntake({ mode: "file" })}
            />

            <section className="space-y-6">
              <div className="flex items-end justify-between gap-4">
                <h2 className="display text-[34px]">Drawers</h2>
                <Button variant="secondary" onClick={() => setShowCreateFolder(true)}>
                  <Plus className="size-4" aria-hidden="true" />
                  New drawer
                </Button>
              </div>

              {folders && folders.length > 0 ? (
                <div className="space-y-3">
                  {folders.map((folder) => (
                    <FolderCard key={folder._id} folder={folder} onDelete={handleDeleteFolder} />
                  ))}
                </div>
              ) : (
                <div className="rounded-2xl border border-line bg-card p-8 text-center">
                  <Folder className="mx-auto mb-4 size-12 text-muted" aria-hidden="true" />
                  <h3 className="mb-2 text-lg font-bold">No drawers yet</h3>
                  <p className="mb-4 text-muted">Make a drawer to start filing links and files.</p>
                  <Button onClick={() => setShowCreateFolder(true)}>New drawer</Button>
                </div>
              )}
            </section>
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
        />
      )}
    </div>
  );
}
