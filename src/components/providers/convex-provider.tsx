"use client";

import { ConvexReactClient } from "convex/react";
import { ConvexProviderWithClerk } from "convex/react-clerk";
import { useAuth } from "@clerk/nextjs";
import { ReactNode } from "react";

const convexUrl = process.env.NEXT_PUBLIC_CONVEX_URL;
const convex = convexUrl ? new ConvexReactClient(convexUrl) : null;

export function ConvexProvider({ children }: { children: ReactNode }) {
  if (!convex) {
    return (
      <div className="grid min-h-screen place-items-center bg-paper p-4">
        <div className="max-w-md rounded-2xl border border-line bg-card p-8 text-center">
          <h1 className="mb-4 text-xl font-bold text-danger">Setup required</h1>
          <p className="text-muted">
            Set <code className="font-mono">NEXT_PUBLIC_CONVEX_URL</code> (run <code className="font-mono">npx convex dev</code>) and restart the dev server.
          </p>
        </div>
      </div>
    );
  }

  // Sends the Clerk session's "convex" JWT with every Convex request.
  return (
    <ConvexProviderWithClerk client={convex} useAuth={useAuth}>
      {children}
    </ConvexProviderWithClerk>
  );
}
