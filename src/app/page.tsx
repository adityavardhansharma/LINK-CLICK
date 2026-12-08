"use client";

import { Authenticated, AuthLoading, Unauthenticated } from "convex/react";
import { SignIn } from "@clerk/nextjs";
import { Link as LinkIcon } from "lucide-react";
import { Dashboard } from "@/components/dashboard/dashboard";

export default function Home() {
  return (
    <>
      <AuthLoading>
        <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-background to-secondary/20">
          <div className="glass-card p-8 text-center">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary mx-auto mb-4"></div>
            <p className="text-muted-foreground">Loading...</p>
          </div>
        </div>
      </AuthLoading>

      <Unauthenticated>
        <div className="min-h-screen flex flex-col items-center justify-center gap-6 p-4 bg-gradient-to-br from-background to-secondary/20">
          <div className="flex items-center gap-2">
            <div className="glass-effect p-2 rounded-full">
              <LinkIcon className="h-6 w-6 text-primary" />
            </div>
            <h1 className="text-2xl font-black tracking-tight">
              <span className="text-primary">LINK</span>
              <span className="text-foreground/80 ml-1">CLICK</span>
            </h1>
          </div>
          {/* Hash routing keeps sign-in and sign-up on this single page. */}
          <SignIn routing="hash" withSignUp />
        </div>
      </Unauthenticated>

      <Authenticated>
        <Dashboard />
      </Authenticated>
    </>
  );
}
