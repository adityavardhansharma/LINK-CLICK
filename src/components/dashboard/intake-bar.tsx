"use client";

import { useState } from "react";
import { ArrowRight, Link2, Upload } from "lucide-react";
import { normalizeUrl } from "@/lib/utils";
import { Button } from "@/components/ui/button";

interface IntakeBarProps {
  /** Open the intake dialog for a link (prefilled when the slot holds one). */
  onFileLink: (url: string) => void;
  onUpload: () => void;
  stats: { cards: number; drawers: number; files: number };
}

/** The returns slot: paste a link or drop a file, and it comes back as a link. */
export function IntakeBar({ onFileLink, onUpload, stats }: IntakeBarProps) {
  const [value, setValue] = useState("");
  const [error, setError] = useState("");

  const submit = (event: React.FormEvent) => {
    event.preventDefault();
    const url = value.trim() ? normalizeUrl(value) : "";
    if (url === null) {
      setError("That doesn't look like a web address. Try something like example.com/article.");
      return;
    }
    setError("");
    setValue("");
    onFileLink(url);
  };

  return (
    <section aria-labelledby="intake-heading" className="flex flex-col gap-4 rounded-[22px] border border-line bg-card p-5 sm:gap-5 sm:p-7">
      <div className="flex flex-wrap items-baseline justify-between gap-3">
        <h1 id="intake-heading" className="display max-w-3xl text-[clamp(2rem,5vw,3.6rem)]">
          Drop anything in.
          <br />
          <span className="text-rule-text">It comes back a link.</span>
        </h1>
        <span className="label-mono hidden text-muted md:block">Intake · returns slot</span>
      </div>

      <form onSubmit={submit} className="flex flex-col gap-3 lg:flex-row" noValidate>
        <label className="relative flex h-16 min-w-0 items-center lg:flex-1 gap-3.5 rounded-[14px] bg-slot px-5 text-slot-ink focus-within:ring-2 focus-within:ring-rule sm:h-[68px]">
          <span aria-hidden="true" className="absolute inset-x-[18px] top-[9px] h-[3px] rounded-sm bg-slot-lip" />
          <Link2 className="size-5 shrink-0 opacity-80" aria-hidden="true" />
          <span className="sr-only">Paste a link</span>
          <input
            type="text"
            inputMode="url"
            autoComplete="off"
            value={value}
            onChange={(event) => {
              setValue(event.target.value);
              if (error) setError("");
            }}
            aria-invalid={Boolean(error)}
            aria-describedby={error ? "intake-error" : undefined}
            placeholder="Paste a link, or drop a file anywhere"
            className="min-w-0 flex-1 bg-transparent text-[17px] font-medium text-slot-ink outline-none placeholder:text-slot-ink/55"
          />
        </label>
        <div className="grid grid-cols-2 gap-3 lg:flex">
          <Button type="button" variant="dashed" onClick={onUpload} className="h-14 rounded-[14px] px-5 text-base sm:h-[68px]">
            <Upload className="size-5" aria-hidden="true" />
            Upload a file
          </Button>
          <Button type="submit" className="h-14 rounded-[14px] px-6 text-base font-bold sm:h-[68px]">
            File it
            <ArrowRight className="size-[18px]" aria-hidden="true" />
          </Button>
        </div>
      </form>
      {error && (
        <p id="intake-error" role="alert" className="-mt-1 text-sm font-semibold text-danger">
          {error}
        </p>
      )}

      <p className="label-mono flex flex-wrap gap-x-5 gap-y-1.5 text-muted">
        <span>
          <b className="text-ink">{stats.cards}</b> cards
        </span>
        <span>
          <b className="text-ink">{stats.drawers}</b> drawers
        </span>
        <span>
          <b className="text-ink">{stats.files}</b> files
        </span>
      </p>
    </section>
  );
}
