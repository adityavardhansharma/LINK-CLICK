import { internalMutation, internalQuery, mutation, query } from "./_generated/server";
import { v } from "convex/values";
import { getSessionUser, SESSION_TTL_MS } from "./helpers";

export const findUserForLogin = internalQuery({
  args: { emailOrUsername: v.string() },
  handler: async (ctx, args) => {
    const byEmail = await ctx.db
      .query("users")
      .withIndex("by_email", (q) => q.eq("email", args.emailOrUsername))
      .first();
    if (byEmail) return byEmail;
    return await ctx.db
      .query("users")
      .withIndex("by_username", (q) => q.eq("username", args.emailOrUsername))
      .first();
  },
});

export const createUserWithSession = internalMutation({
  args: {
    username: v.string(),
    email: v.string(),
    passwordHash: v.string(),
    token: v.string(),
  },
  handler: async (ctx, args) => {
    const existingEmail = await ctx.db
      .query("users")
      .withIndex("by_email", (q) => q.eq("email", args.email))
      .first();
    if (existingEmail) throw new Error("Email already exists");

    const existingUsername = await ctx.db
      .query("users")
      .withIndex("by_username", (q) => q.eq("username", args.username))
      .first();
    if (existingUsername) throw new Error("Username already exists");

    const now = Date.now();
    const userId = await ctx.db.insert("users", {
      username: args.username,
      email: args.email,
      password: args.passwordHash,
      createdAt: now,
    });
    await ctx.db.insert("sessions", {
      userId,
      token: args.token,
      expiresAt: now + SESSION_TTL_MS,
      createdAt: now,
    });
    return userId;
  },
});

export const createSession = internalMutation({
  args: {
    userId: v.id("users"),
    token: v.string(),
    upgradedPasswordHash: v.optional(v.string()),
  },
  handler: async (ctx, args) => {
    const now = Date.now();
    if (args.upgradedPasswordHash) {
      await ctx.db.patch(args.userId, { password: args.upgradedPasswordHash });
    }
    await ctx.db.insert("sessions", {
      userId: args.userId,
      token: args.token,
      expiresAt: now + SESSION_TTL_MS,
      createdAt: now,
    });
  },
});

export const logout = mutation({
  args: { token: v.string() },
  handler: async (ctx, args) => {
    const session = await ctx.db
      .query("sessions")
      .withIndex("by_token", (q) => q.eq("token", args.token))
      .first();
    if (session) {
      await ctx.db.delete(session._id);
    }
  },
});

export const getCurrentUser = query({
  args: { token: v.string() },
  handler: async (ctx, args) => {
    const user = await getSessionUser(ctx, args.token);
    if (!user) return null;
    return { _id: user._id, username: user.username, email: user.email };
  },
});
