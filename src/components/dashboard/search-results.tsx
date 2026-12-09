"use client";

import type { Doc } from "../../../convex/_generated/dataModel";
import { IndexCard } from "@/components/catalog/index-card";

type Result = Doc<"links"> & { folderName: string };

interface SearchResultsProps {
  results: Result[] | undefined;
  searchTerm: string;
  numbers: Map<string, string>;
}

/** Cards from every drawer whose title, address, file name or keywords match. */
export function SearchResults({ results, searchTerm, numbers }: SearchResultsProps) {
  return (
    <section aria-labelledby="results-heading" className="flex flex-col gap-[18px]">
      <div>
        <span className="label-mono text-muted" aria-live="polite">
          {results === undefined ? "Looking…" : `${results.length} ${results.length === 1 ? "card" : "cards"} found`}
        </span>
        <h1 id="results-heading" className="display mt-1 break-words text-[clamp(1.75rem,5vw,2.5rem)]">
          “{searchTerm.trim()}”
        </h1>
      </div>

      {results === undefined ? (
        <div className="grid grid-cols-[repeat(auto-fill,minmax(min(100%,340px),1fr))] gap-4" aria-busy="true">
          {[0, 1, 2].map((i) => (
            <div key={i} className="h-48 animate-pulse rounded-[14px] bg-drawer" />
          ))}
        </div>
      ) : results.length > 0 ? (
        <div className="grid grid-cols-[repeat(auto-fill,minmax(min(100%,340px),1fr))] gap-4 sm:gap-[18px]">
          {results.map((result) => (
            <IndexCard key={result._id} item={result} number={numbers.get(result._id) ?? ""} drawerName={result.folderName} />
          ))}
        </div>
      ) : (
        <div className="flex flex-col items-center gap-2 rounded-2xl border-2 border-dashed border-line px-6 py-14 text-center">
          <h2 className="text-xl font-bold">Nothing in the catalog matches</h2>
          <p className="max-w-sm text-muted">Search looks at titles, web addresses, file names and keywords. Try a shorter word.</p>
        </div>
      )}
    </section>
  );
}
