#!/usr/bin/env bash
# Vercel runs this via the "vercel-build" script. On production builds with CONVEX_DEPLOY_KEY set,
# the Convex functions deploy in the same step as the website, so the two never drift apart.
# Preview builds only build the website: a production deploy key must not deploy from a PR.
set -euo pipefail

if [ -n "${CONVEX_DEPLOY_KEY:-}" ] && [ "${VERCEL_ENV:-}" = "production" ]; then
  npx convex deploy --cmd "next build"
else
  echo "Building the website only (VERCEL_ENV=${VERCEL_ENV:-unset}). Deploy Convex with 'npx convex deploy'."
  next build
fi
