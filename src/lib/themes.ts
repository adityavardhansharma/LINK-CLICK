export const THEMES = [
  { id: "stacks", name: "Stacks", paper: "#f3f2ee", ink: "#121214", rule: "#e8431a" },
  { id: "night", name: "Night Shift", paper: "#0f0f12", ink: "#f2f0ea", rule: "#ff6b3d" },
  { id: "blueprint", name: "Blueprint", paper: "#0b2d72", ink: "#eaf1ff", rule: "#ffd23f" },
  { id: "manila", name: "Manila", paper: "#e7d7b5", ink: "#2a1e10", rule: "#b7322a" },
] as const;

export type ThemeId = (typeof THEMES)[number]["id"];

export const THEME_STORAGE_KEY = "lc-theme";
export const DEFAULT_THEME: ThemeId = "stacks";

export function isThemeId(value: unknown): value is ThemeId {
  return THEMES.some((theme) => theme.id === value);
}

/**
 * Runs before first paint (inlined in <head>) so the saved theme, or Night Shift
 * for people whose system is dark, applies without a flash of the default.
 */
export const themeInitScript = `(function(){try{var t=localStorage.getItem("${THEME_STORAGE_KEY}");var ok=${JSON.stringify(
  THEMES.map((theme) => theme.id)
)};if(ok.indexOf(t)<0){t=window.matchMedia("(prefers-color-scheme: dark)").matches?"night":"${DEFAULT_THEME}"}document.documentElement.dataset.theme=t}catch(e){}})();`;
