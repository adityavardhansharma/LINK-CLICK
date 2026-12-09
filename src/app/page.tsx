"use client";

import { Authenticated, AuthLoading, Unauthenticated } from "convex/react";
import { SignIn } from "@clerk/nextjs";
import { Dashboard } from "@/components/dashboard/dashboard";
import { LogoMark, Wordmark } from "@/components/catalog/logo-mark";
import { ThemeSwitcher } from "@/components/catalog/theme-switcher";

export default function Home() {
  return (
    <>
      <AuthLoading>
        <div className="grid min-h-screen place-items-center bg-paper" role="status">
          <div className="flex flex-col items-center gap-4">
            <LogoMark className="animate-pulse" />
            <span className="label-mono text-muted">Opening the catalog…</span>
          </div>
        </div>
      </AuthLoading>

      <Unauthenticated>
        <main className="mx-auto grid min-h-screen max-w-[1240px] items-center gap-10 px-4 py-10 sm:px-8 lg:grid-cols-[minmax(0,1fr)_auto] lg:gap-16 lg:px-10">
          <div className="flex flex-col gap-6">
            <Wordmark />
            <h1 className="display text-[clamp(2.5rem,7vw,4.5rem)]">
              Drop anything in.
              <br />
              <span className="text-rule-text">It comes back a link.</span>
            </h1>
            <p className="max-w-lg text-lg leading-relaxed text-muted">
              Save links and upload files into drawers. Every card has a tear-off ticket that copies its link, so anything you
              keep is one click from being shared.
            </p>
            <div className="flex items-center gap-3">
              <span className="label-mono text-muted">Theme</span>
              <ThemeSwitcher />
            </div>
          </div>
          <div className="justify-self-center lg:justify-self-end">
            {/* Hash routing keeps sign-in and sign-up on this single page. */}
            <SignIn routing="hash" withSignUp />
          </div>
        </main>
      </Unauthenticated>

      <Authenticated>
        <Dashboard />
      </Authenticated>
    </>
  );
}
