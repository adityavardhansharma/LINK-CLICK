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
      <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-background to-secondary/20">
        <div className="glass-card p-8 text-center max-w-md">
          <h1 className="text-xl font-bold text-destructive mb-4">Setup Required</h1>
          <p className="text-muted-foreground mb-4">
            Set <code>NEXT_PUBLIC_CONVEX_URL</code> (run <code>npx convex dev</code>) and restart the dev server.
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
