import { mutation, query } from "./_generated/server";
import { v } from "convex/values";
import { getSessionUser, requireUser } from "./helpers";

function cleanKeywords(keywords: string[] | undefined) {
  return Array.from(new Set((keywords ?? []).map((k) => k.trim()).filter(Boolean)));
}

function validate(title: string, url: string) {
  if (!title.trim()) throw new Error("Title is required");
  try {
    new URL(url.trim());
  } catch {
    throw new Error("Please enter a valid URL");
  }
}

export const createLink = mutation({
  args: {
    token: v.string(),
    title: v.string(),
    url: v.string(),
    keywords: v.optional(v.array(v.string())),
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const user = await requireUser(ctx, args.token);
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== user._id) {
      throw new Error("Folder not found or unauthorized");
    }
    validate(args.title, args.url);

    const now = Date.now();
    const linkId = await ctx.db.insert("links", {
      title: args.title.trim(),
      url: args.url.trim(),
      keywords: cleanKeywords(args.keywords),
      folderId: args.folderId,
      userId: user._id,
      createdAt: now,
      updatedAt: now,
    });
    await ctx.db.patch(args.folderId, { updatedAt: now });
    return linkId;
  },
});

export const updateLink = mutation({
  args: {
    token: v.string(),
    linkId: v.id("links"),
    title: v.string(),
    url: v.string(),
    keywords: v.optional(v.array(v.string())),
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const user = await requireUser(ctx, args.token);
    const link = await ctx.db.get(args.linkId);
    if (!link || link.userId !== user._id) {
      throw new Error("Link not found or unauthorized");
    }
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== user._id) {
      throw new Error("Folder not found or unauthorized");
    }
    validate(args.title, args.url);

    const now = Date.now();
    await ctx.db.patch(args.linkId, {
      title: args.title.trim(),
      url: args.url.trim(),
      keywords: cleanKeywords(args.keywords),
      folderId: args.folderId,
      updatedAt: now,
    });
    await ctx.db.patch(args.folderId, { updatedAt: now });
  },
});

export const deleteLink = mutation({
  args: {
    token: v.string(),
    linkId: v.id("links"),
  },
  handler: async (ctx, args) => {
    const user = await requireUser(ctx, args.token);
    const link = await ctx.db.get(args.linkId);
    if (!link || link.userId !== user._id) {
      throw new Error("Link not found or unauthorized");
    }

    await ctx.db.delete(args.linkId);
    const folder = await ctx.db.get(link.folderId);
    if (folder) {
      await ctx.db.patch(link.folderId, { updatedAt: Date.now() });
    }
  },
});

export const getFolderLinks = query({
  args: {
    token: v.string(),
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const user = await getSessionUser(ctx, args.token);
    const folder = await ctx.db.get(args.folderId);
    if (!user || !folder || folder.userId !== user._id) {
      return [];
    }

    const links = await ctx.db
      .query("links")
      .withIndex("by_folder", (q) => q.eq("folderId", args.folderId))
      .collect();
    return links.sort((a, b) => b.updatedAt - a.updatedAt);
  },
});

export const searchLinks = query({
  args: {
    token: v.string(),
    searchTerm: v.string(),
  },
  handler: async (ctx, args) => {
    const user = await getSessionUser(ctx, args.token);
    if (!user || !args.searchTerm.trim()) {
      return [];
    }

    const allLinks = await ctx.db
      .query("links")
      .withIndex("by_user", (q) => q.eq("userId", user._id))
      .collect();

    const searchTerm = args.searchTerm.trim().toLowerCase();
    const matchingLinks = allLinks.filter((link) => {
      const titleMatch = link.title.toLowerCase().includes(searchTerm);
      const urlMatch = link.url.toLowerCase().includes(searchTerm);
      const keywordMatch = link.keywords?.some((keyword) =>
        keyword.toLowerCase().includes(searchTerm)
      );
      return titleMatch || urlMatch || keywordMatch;
    });

    const linksWithFolders = await Promise.all(
      matchingLinks.map(async (link) => {
        const folder = await ctx.db.get(link.folderId);
        return { ...link, folderName: folder?.name || "Unknown" };
      })
    );
    return linksWithFolders.sort((a, b) => b.updatedAt - a.updatedAt);
  },
});

export const getAllUserLinks = query({
  args: { token: v.string() },
  handler: async (ctx, args) => {
    const user = await getSessionUser(ctx, args.token);
    if (!user) return [];

    const links = await ctx.db
      .query("links")
      .withIndex("by_user", (q) => q.eq("userId", user._id))
      .collect();
    return links.sort((a, b) => b.updatedAt - a.updatedAt);
  },
});
