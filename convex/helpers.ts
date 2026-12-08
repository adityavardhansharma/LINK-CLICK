import { QueryCtx } from "./_generated/server";

/**
 * The signed-in user's stable id (Clerk issuer + user id), or null when the
 * request carries no valid Clerk token.
 */
export async function getUserId(ctx: QueryCtx): Promise<string | null> {
  const identity = await ctx.auth.getUserIdentity();
  return identity?.tokenIdentifier ?? null;
}

/** For mutations: every write must come from a signed-in user. */
export async function requireUserId(ctx: QueryCtx): Promise<string> {
  const userId = await getUserId(ctx);
  if (!userId) {
    throw new Error("You need to sign in to do that.");
  }
  return userId;
}
