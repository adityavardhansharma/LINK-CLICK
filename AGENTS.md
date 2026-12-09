# Agent guide

This repository contains Link Click, a link manager with a Next.js web app, a
Convex backend, and a native Android app. Keep changes focused on the requested
work and follow the existing patterns in the relevant app.

## Project map

- `src/app/`: Next.js App Router pages, layout, and global styles.
- `src/components/`: Web UI, including dashboard components, providers, and
  shared UI primitives.
- `src/proxy.ts`: Clerk request proxy and route protection.
- `src/lib/`: Shared web utilities.
- `convex/`: Schema, authentication configuration, and queries/mutations used
  by both web and Android clients.
- `android/app/src/main/`: Kotlin, Jetpack Compose, and Android resources.
- `android/app/src/test/`: Android unit and screenshot tests.
- `scripts/vercel-build.sh`: Vercel build behavior, including production-only
  Convex deployment.

## Important conventions

- **Read the installed Next.js guidance before changing web code.** This project
  uses Next.js 16, whose APIs and conventions may differ from other versions.
  Read the relevant guide under `node_modules/next/dist/docs/` first and follow
  any applicable migration or deprecation notes.
- Keep the web app, Convex API, and Android app compatible. The Android app
  calls the same Convex functions as the website.
- Treat Convex function arguments as untrusted input. Define validators for
  every public function and derive the caller's identity from Convex auth
  (`getUserId` / `requireUserId` in `convex/helpers.ts`), not from a client
  supplied user ID. Scope reads and writes to that authenticated owner.
- When changing the Convex schema or function signatures, check and update all
  affected web and Android callers. Preserve compatibility where possible.
- Use the existing TypeScript, Kotlin, and Compose patterns in the affected
  area. Keep UI changes accessible and consistent with the app's current
  responsive and dark-mode behavior.
- Do not edit `convex/_generated/`; regenerate it through the Convex workflow
  when needed. Do not commit credentials, local configuration, build outputs,
  or generated test artifacts.
- Keep documentation accurate when a change affects setup, commands, or
  behavior. Prefer the app-specific README for detailed setup instructions.

## Local development and checks

Run commands from the repository root unless noted.

### Web app and Convex

- Install dependencies: `pnpm install`
- Start the web app: `pnpm dev`
- Lint: `pnpm lint`
- Build the web app: `pnpm build`
- Run the Vercel build flow: `pnpm vercel-build`
- Start local Convex development when backend work requires it:
  `npx convex dev`

Web development and Convex operations may need values from `.env.local` or a
configured Convex deployment. Never print or commit secret values.

### Android app

See `android/README.md` for prerequisites and auth setup. Use JDK 17–21 and
run Gradle commands from `android/`:

- Assemble debug APK: `./gradlew :app:assembleDebug`
- Run debug unit tests: `./gradlew :app:testDebugUnitTest`
- Re-record screenshot baselines only when intentionally changing the UI:
  `./gradlew :app:recordRoborazziDebug`

Run checks that cover the code you changed. Report any required check you could
not run, including missing credentials, SDKs, or external services.

## Changes and pull requests

- Inspect `git status` before editing. Treat existing and untracked changes as
  user work; do not overwrite, remove, or include them in a commit unless
  explicitly requested.
- Keep diffs scoped, and do not mix unrelated cleanup or dependency upgrades
  into a feature or fix.
- Before finishing, review the final diff and summarize the change and the
  checks run. Do not claim a check passed unless it actually completed.

<!-- BEGIN:nextjs-agent-rules -->

## This is NOT the Next.js you know

This version has breaking changes — APIs, conventions, and file structure may all differ from your training data. Read the relevant guide in `node_modules/next/dist/docs/` (resolved from this file's directory; in monorepos the `next` package may not be visible from the repo root) before writing any code. Heed deprecation notices.

This block is written and re-added by `next dev` — verify at `node_modules/next/dist/server/lib/generate-agent-files.js`. Removing it from a diff only re-creates the uncommitted change; committing it with your work keeps the tree clean.

<!-- END:nextjs-agent-rules -->

<!-- BEGIN:nextjs-agent-upgrade -->

## Next.js upgrade reminders

Upgrade reminders emitted by this project's installed Next.js CLI during `next dev` or `next build` are part of the `experimental.agentUpgrade` workflow. Follow these reminders' instructions while respecting user instructions declining upgrades.

<!-- END:nextjs-agent-upgrade -->
