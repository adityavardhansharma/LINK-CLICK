import { mutation, query } from "./_generated/server";
import { internal } from "./_generated/api";
import { v } from "convex/values";
import { getUserId, requireUserId } from "./helpers";

export const createFolder = mutation({
  args: {
    name: v.string(),
  },
  handler: async (ctx, args) => {
    const userId = await requireUserId(ctx);
    const name = args.name.trim();
    if (!name) throw new Error("Folder name is required");

    const existingFolder = await ctx.db
      .query("folders")
      .withIndex("by_user_and_name", (q) => q.eq("userId", userId).eq("name", name))
      .first();
    if (existingFolder) {
      throw new Error("Folder with this name already exists");
    }

    return await ctx.db.insert("folders", {
      name,
      userId: userId,
      createdAt: Date.now(),
      updatedAt: Date.now(),
    });
  },
});

export const getUserFolders = query({
  args: {},
  handler: async (ctx) => {
    const userId = await getUserId(ctx);
    if (!userId) return [];

    const folders = await ctx.db
      .query("folders")
      .withIndex("by_user", (q) => q.eq("userId", userId))
      .collect();
    return folders.sort((a, b) => b.updatedAt - a.updatedAt);
  },
});

export const updateFolder = mutation({
  args: {
    folderId: v.id("folders"),
    name: v.string(),
  },
  handler: async (ctx, args) => {
    const userId = await requireUserId(ctx);
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== userId) {
      throw new Error("Folder not found or unauthorized");
    }
    const name = args.name.trim();
    if (!name) throw new Error("Folder name is required");

    const existingFolder = await ctx.db
      .query("folders")
      .withIndex("by_user_and_name", (q) => q.eq("userId", userId).eq("name", name))
      .first();
    if (existingFolder && existingFolder._id !== args.folderId) {
      throw new Error("Folder with this name already exists");
    }

    await ctx.db.patch(args.folderId, { name, updatedAt: Date.now() });
  },
});

export const deleteFolder = mutation({
  args: {
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const userId = await requireUserId(ctx);
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== userId) {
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

    const fileKeys = links.flatMap((link) => (link.fileKey ? [link.fileKey] : []));
    if (fileKeys.length > 0) {
      await ctx.scheduler.runAfter(0, internal.files.deleteUploadedFiles, { fileKeys });
    }
  },
});

export const getFolderWithLinks = query({
  args: {
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const userId = await getUserId(ctx);
    const folder = await ctx.db.get(args.folderId);
    if (!userId || !folder || folder.userId !== userId) {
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
