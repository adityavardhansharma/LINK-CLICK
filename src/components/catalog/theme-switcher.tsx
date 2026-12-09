"use client";

import { THEMES } from "@/lib/themes";
import { useTheme } from "@/components/providers/theme-provider";
import { cn } from "@/lib/utils";

/** Four paper swatches; the pressed one is the active theme. */
export function ThemeSwitcher({ className }: { className?: string }) {
  const { theme, setTheme } = useTheme();

  return (
    <div
      role="group"
      aria-label="Theme"
      className={cn("flex items-center gap-1.5 rounded-xl border border-line bg-card p-1", className)}
    >
      {THEMES.map((option) => {
        const active = option.id === theme;
        return (
          <button
            key={option.id}
            type="button"
            onClick={() => setTheme(option.id)}
            aria-pressed={active}
            aria-label={`${option.name} theme`}
            title={option.name}
            className={cn(
              "grid size-9 place-items-center rounded-lg border-2 p-[3px] transition-colors",
              active ? "border-ink" : "border-transparent hover:border-line"
            )}
          >
            <span
              className="relative block size-full overflow-hidden rounded-[5px]"
              style={{ background: option.paper, boxShadow: "inset 0 0 0 1px rgb(127 127 127 / 0.25)" }}
            >
              <span className="absolute inset-x-[3px] top-[5px] h-[2px]" style={{ background: option.rule }} />
              <span className="absolute bottom-[3px] left-[3px] size-2 rounded-[2px]" style={{ background: option.ink }} />
            </span>
          </button>
        );
      })}
    </div>
  );
}
