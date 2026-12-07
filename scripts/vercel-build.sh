#!/usr/bin/env bash
# Vercel runs this via the "vercel-build" script. With CONVEX_DEPLOY_KEY set in Vercel,
# the Convex functions deploy in the same step as the website, so the two never drift apart.
set -euo pipefail

if [ -n "${CONVEX_DEPLOY_KEY:-}" ]; then
  npx convex deploy --cmd "next build"
else
  echo "CONVEX_DEPLOY_KEY not set: building the website only. Deploy Convex with 'npx convex deploy'."
  next build
fi
