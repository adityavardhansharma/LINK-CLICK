"use client";

import { useEffect, useRef, useState } from "react";
import { useClerk, useUser } from "@clerk/nextjs";
import { LogOut, Search, X } from "lucide-react";
import { Wordmark } from "@/components/catalog/logo-mark";
import { ThemeSwitcher } from "@/components/catalog/theme-switcher";

interface SiteHeaderProps {
  searchTerm: string;
  onSearchChange: (value: string) => void;
  onHome: () => void;
}

export function SiteHeader({ searchTerm, onSearchChange, onHome }: SiteHeaderProps) {
  const searchRef = useRef<HTMLInputElement>(null);

  // "/" jumps to search, like most catalogs on the web.
  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      const target = event.target as HTMLElement | null;
      const typing = target?.closest("input, textarea, select, [contenteditable='true']");
      if (event.key === "/" && !typing && !event.metaKey && !event.ctrlKey) {
        event.preventDefault();
        searchRef.current?.focus();
      }
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, []);

  return (
    <header className="flex flex-wrap items-center gap-3 sm:gap-5">
      <button type="button" onClick={onHome} className="cursor-pointer rounded-lg" aria-label="Link Click home">
        <Wordmark />
      </button>

      <label className="order-last flex h-12 min-w-0 basis-full items-center gap-2.5 rounded-xl border border-line bg-card px-3.5 focus-within:border-ink md:order-none md:flex-1 md:basis-80">
        <Search className="size-[18px] shrink-0 text-muted" aria-hidden="true" />
        <span className="sr-only">Search the catalog</span>
        <input
          ref={searchRef}
          type="search"
          value={searchTerm}
          onChange={(event) => onSearchChange(event.target.value)}
          placeholder="Look anything up — titles, sites, file names, keywords"
          className="min-w-0 flex-1 bg-transparent text-[15px] font-medium text-ink outline-none placeholder:text-muted [&::-webkit-search-cancel-button]:hidden"
        />
        {searchTerm ? (
          <button
            type="button"
            onClick={() => onSearchChange("")}
            aria-label="Clear search"
            className="grid size-8 place-items-center rounded-md text-muted hover:bg-tag hover:text-ink"
          >
            <X className="size-4" aria-hidden="true" />
          </button>
        ) : (
          <kbd className="hidden rounded-md border border-line px-1.5 py-0.5 font-mono text-xs text-muted sm:block">/</kbd>
        )}
      </label>

      <div className="ml-auto flex items-center gap-2 sm:gap-3 md:ml-0">
        <ThemeSwitcher className="hidden sm:flex" />
        <AccountMenu />
      </div>
      {/* On phones the theme switcher sits under the header so the top row stays uncluttered. */}
      <ThemeSwitcher className="order-last sm:hidden" />
    </header>
  );
}

function AccountMenu() {
  const { user } = useUser();
  const { signOut } = useClerk();
  const [open, setOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  const name = user?.fullName || user?.username || user?.primaryEmailAddress?.emailAddress || "Your account";
  const initials =
    (user?.firstName?.[0] ?? "") + (user?.lastName?.[0] ?? "") || name.slice(0, 2).toUpperCase();

  useEffect(() => {
    if (!open) return;
    const close = (event: MouseEvent | KeyboardEvent) => {
      if (event instanceof KeyboardEvent ? event.key === "Escape" : !menuRef.current?.contains(event.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener("mousedown", close);
    document.addEventListener("keydown", close);
    return () => {
      document.removeEventListener("mousedown", close);
      document.removeEventListener("keydown", close);
    };
  }, [open]);

  return (
    <div ref={menuRef} className="relative">
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-expanded={open}
        aria-haspopup="menu"
        aria-label="Account"
        className="grid size-12 cursor-pointer place-items-center rounded-full border border-line bg-drawer text-[15px] font-bold uppercase text-ink hover:border-ink"
      >
        {initials}
      </button>
      {open && (
        <div role="menu" className="absolute right-0 top-full z-40 mt-2 w-64 rounded-2xl border border-line bg-card p-2 shadow-[0_16px_40px_rgb(0_0_0/0.18)]">
          <div className="px-3 py-2">
            <div className="truncate font-bold">{name}</div>
            {user?.primaryEmailAddress && name !== user.primaryEmailAddress.emailAddress && (
              <div className="truncate font-mono text-xs text-muted">{user.primaryEmailAddress.emailAddress}</div>
            )}
          </div>
          <button
            type="button"
            role="menuitem"
            onClick={() => signOut()}
            className="flex h-11 w-full cursor-pointer items-center gap-2.5 rounded-xl px-3 text-left font-semibold hover:bg-tag"
          >
            <LogOut className="size-4" aria-hidden="true" />
            Sign out
          </button>
        </div>
      )}
    </div>
  );
}
