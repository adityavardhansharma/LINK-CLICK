import { mutation, query } from "./_generated/server";
import { v } from "convex/values";
import { getSessionUser, requireUser } from "./helpers";

export const createFolder = mutation({
  args: {
    token: v.string(),
    name: v.string(),
  },
  handler: async (ctx, args) => {
    const user = await requireUser(ctx, args.token);
    const name = args.name.trim();
    if (!name) throw new Error("Folder name is required");

    const existingFolder = await ctx.db
      .query("folders")
      .withIndex("by_user_and_name", (q) => q.eq("userId", user._id).eq("name", name))
      .first();
    if (existingFolder) {
      throw new Error("Folder with this name already exists");
    }

    return await ctx.db.insert("folders", {
      name,
      userId: user._id,
      createdAt: Date.now(),
      updatedAt: Date.now(),
    });
  },
});

export const getUserFolders = query({
  args: { token: v.string() },
  handler: async (ctx, args) => {
    const user = await getSessionUser(ctx, args.token);
    if (!user) return [];

    const folders = await ctx.db
      .query("folders")
      .withIndex("by_user", (q) => q.eq("userId", user._id))
      .collect();
    return folders.sort((a, b) => b.updatedAt - a.updatedAt);
  },
});

export const updateFolder = mutation({
  args: {
    token: v.string(),
    folderId: v.id("folders"),
    name: v.string(),
  },
  handler: async (ctx, args) => {
    const user = await requireUser(ctx, args.token);
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== user._id) {
      throw new Error("Folder not found or unauthorized");
    }
    const name = args.name.trim();
    if (!name) throw new Error("Folder name is required");

    const existingFolder = await ctx.db
      .query("folders")
      .withIndex("by_user_and_name", (q) => q.eq("userId", user._id).eq("name", name))
      .first();
    if (existingFolder && existingFolder._id !== args.folderId) {
      throw new Error("Folder with this name already exists");
    }

    await ctx.db.patch(args.folderId, { name, updatedAt: Date.now() });
  },
});

export const deleteFolder = mutation({
  args: {
    token: v.string(),
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const user = await requireUser(ctx, args.token);
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== user._id) {
      throw new Error("Folder not found or unauthorized");
    }

    const links = await ctx.db
      .query("links")
      .withIndex("by_folder", (q) => q.eq("folderId", args.folderId))
      .collect();
    for (const link of links) {
      await ctx.db.delete(link._id);
    }
    await ctx.db.delete(args.folderId);
  },
});

export const getFolderWithLinks = query({
  args: {
    token: v.string(),
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const user = await getSessionUser(ctx, args.token);
    const folder = await ctx.db.get(args.folderId);
    if (!user || !folder || folder.userId !== user._id) {
      return null;
    }

    const links = await ctx.db
      .query("links")
      .withIndex("by_folder", (q) => q.eq("folderId", args.folderId))
      .collect();
    return {
      ...folder,
      links: links.sort((a, b) => b.updatedAt - a.updatedAt),
    };
  },
});
