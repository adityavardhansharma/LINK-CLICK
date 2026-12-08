"use node";

import { action } from "./_generated/server";
import { internal } from "./_generated/api";
import { v } from "convex/values";
import { randomBytes, scryptSync, timingSafeEqual } from "node:crypto";

// Signup and login run as Node actions so passwords can be hashed with scrypt;
// the database work happens in internal mutations in sessions.ts.

const SCRYPT_PREFIX = "scrypt";

function hashPassword(password: string): string {
  const salt = randomBytes(16);
  const hash = scryptSync(password, salt, 64);
  return `${SCRYPT_PREFIX}$${salt.toString("base64")}$${hash.toString("base64")}`;
}

// The original demo hash. Only used to verify accounts created before scrypt,
// which are re-hashed on their next successful login.
function legacyHash(password: string): string {
  let hash = 0;
  for (let i = 0; i < password.length; i++) {
    hash = (hash << 5) - hash + password.charCodeAt(i);
    hash = hash & hash;
  }
  return hash.toString(36) + password.length.toString(36);
}

function verifyPassword(password: string, stored: string) {
  const parts = stored.split("$");
  if (parts.length === 3 && parts[0] === SCRYPT_PREFIX) {
    const salt = Buffer.from(parts[1], "base64");
    const expected = Buffer.from(parts[2], "base64");
    const actual = scryptSync(password, salt, expected.length);
    return { ok: timingSafeEqual(actual, expected), legacy: false };
  }
  return { ok: legacyHash(password) === stored, legacy: true };
}

function newToken() {
  return randomBytes(32).toString("hex");
}

export const signup = action({
  args: {
    username: v.string(),
    email: v.string(),
    password: v.string(),
  },
  handler: async (ctx, args): Promise<{ token: string; userId: string }> => {
    const username = args.username.trim();
    const email = args.email.trim();
    if (username.length < 2) throw new Error("Username must be at least 2 characters");
    if (!/^\S+@\S+\.\S+$/.test(email)) throw new Error("Please enter a valid email");
    if (args.password.length < 6) throw new Error("Password must be at least 6 characters");

    const token = newToken();
    const userId = await ctx.runMutation(internal.sessions.createUserWithSession, {
      username,
      email,
      passwordHash: hashPassword(args.password),
      token,
    });
    return { token, userId };
  },
});

export const login = action({
  args: {
    emailOrUsername: v.string(),
    password: v.string(),
  },
  handler: async (ctx, args): Promise<{ token: string; userId: string }> => {
    const user = await ctx.runQuery(internal.sessions.findUserForLogin, {
      emailOrUsername: args.emailOrUsername.trim(),
    });
    const check = user ? verifyPassword(args.password, user.password) : null;
    if (!user || !check?.ok) {
      throw new Error("Invalid credentials");
    }

    const token = newToken();
    await ctx.runMutation(internal.sessions.createSession, {
      userId: user._id,
      token,
      upgradedPasswordHash: check.legacy ? hashPassword(args.password) : undefined,
    });
    return { token, userId: user._id };
  },
});
