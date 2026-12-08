import { QueryCtx } from "./_generated/server";
import { Doc } from "./_generated/dataModel";

export const SESSION_TTL_MS = 30 * 24 * 60 * 60 * 1000;

/** The user behind a session token, or null if the token is unknown or expired. */
export async function getSessionUser(
  ctx: QueryCtx,
  token: string
): Promise<Doc<"users"> | null> {
  if (!token) return null;
  const session = await ctx.db
    .query("sessions")
    .withIndex("by_token", (q) => q.eq("token", token))
    .first();
  if (!session || session.expiresAt < Date.now()) return null;
  return await ctx.db.get(session.userId);
}

/** For mutations: every write must come from a signed-in user. */
export async function requireUser(ctx: QueryCtx, token: string) {
  const user = await getSessionUser(ctx, token);
  if (!user) {
    throw new Error("Your session has expired. Please sign in again.");
  }
  return user;
}
