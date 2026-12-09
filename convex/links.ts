import { mutation, query } from "./_generated/server";
import { internal } from "./_generated/api";
import { v } from "convex/values";
import { getUserId, requireUserId } from "./helpers";

const MAX_FILE_NAME_LENGTH = 255;

/**
 * Accepts only the canonical UploadThing URL for the given key
 * (https://<app-id>.ufs.sh/f/<key>), so a "file" entry always points at a real upload.
 */
function validateUploadedFile(file: { key: string; url: string; name: string; size: number }) {
  if (!/^[A-Za-z0-9_.-]+$/.test(file.key)) throw new Error("Invalid file key");
  let url: URL;
  try {
    url = new URL(file.url);
  } catch {
    throw new Error("Invalid file URL");
  }
  if (url.protocol !== "https:" || !url.hostname.endsWith(".ufs.sh") || url.pathname !== `/f/${file.key}`) {
    throw new Error("File URL must be an UploadThing file URL");
  }
  if (!file.name.trim() || file.name.length > MAX_FILE_NAME_LENGTH) throw new Error("Invalid file name");
  if (!Number.isFinite(file.size) || file.size < 0) throw new Error("Invalid file size");
}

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
    title: v.string(),
    url: v.string(),
    keywords: v.optional(v.array(v.string())),
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const userId = await requireUserId(ctx);
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== userId) {
      throw new Error("Folder not found or unauthorized");
    }
    validate(args.title, args.url);

    const now = Date.now();
    const linkId = await ctx.db.insert("links", {
      title: args.title.trim(),
      url: args.url.trim(),
      keywords: cleanKeywords(args.keywords),
      folderId: args.folderId,
      userId: userId,
      createdAt: now,
      updatedAt: now,
    });
    await ctx.db.patch(args.folderId, { updatedAt: now });
    return linkId;
  },
});

/** Saves an uploaded UploadThing file as an item whose link is the file's URL. */
export const createFileLink = mutation({
  args: {
    title: v.string(),
    keywords: v.optional(v.array(v.string())),
    folderId: v.id("folders"),
    file: v.object({
      key: v.string(),
      url: v.string(),
      name: v.string(),
      size: v.number(),
      type: v.string(),
    }),
  },
  handler: async (ctx, args) => {
    const userId = await requireUserId(ctx);
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== userId) {
      throw new Error("Folder not found or unauthorized");
    }
    validateUploadedFile(args.file);
    const title = args.title.trim() || args.file.name.trim();

    const now = Date.now();
    const linkId = await ctx.db.insert("links", {
      title,
      url: args.file.url,
      keywords: cleanKeywords(args.keywords),
      kind: "file",
      fileKey: args.file.key,
      fileName: args.file.name.trim(),
      fileType: args.file.type,
      fileSize: args.file.size,
      folderId: args.folderId,
      userId: userId,
      createdAt: now,
      updatedAt: now,
    });
    await ctx.db.patch(args.folderId, { updatedAt: now });
    return linkId;
  },
});

export const updateLink = mutation({
  args: {
    linkId: v.id("links"),
    title: v.string(),
    url: v.string(),
    keywords: v.optional(v.array(v.string())),
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const userId = await requireUserId(ctx);
    const link = await ctx.db.get(args.linkId);
    if (!link || link.userId !== userId) {
      throw new Error("Link not found or unauthorized");
    }
    const folder = await ctx.db.get(args.folderId);
    if (!folder || folder.userId !== userId) {
      throw new Error("Folder not found or unauthorized");
    }
    validate(args.title, args.url);

    const now = Date.now();
    await ctx.db.patch(args.linkId, {
      title: args.title.trim(),
      // A file's URL is its UploadThing location, so it cannot be edited.
      url: link.kind === "file" ? link.url : args.url.trim(),
      keywords: cleanKeywords(args.keywords),
      folderId: args.folderId,
      updatedAt: now,
    });
    await ctx.db.patch(args.folderId, { updatedAt: now });
  },
});

export const deleteLink = mutation({
  args: {
    linkId: v.id("links"),
  },
  handler: async (ctx, args) => {
    const userId = await requireUserId(ctx);
    const link = await ctx.db.get(args.linkId);
    if (!link || link.userId !== userId) {
      throw new Error("Link not found or unauthorized");
    }

    await ctx.db.delete(args.linkId);
    if (link.fileKey) {
      await ctx.scheduler.runAfter(0, internal.files.deleteUploadedFiles, { fileKeys: [link.fileKey] });
    }
    const folder = await ctx.db.get(link.folderId);
    if (folder) {
      await ctx.db.patch(link.folderId, { updatedAt: Date.now() });
    }
  },
});

export const getFolderLinks = query({
  args: {
    folderId: v.id("folders"),
  },
  handler: async (ctx, args) => {
    const userId = await getUserId(ctx);
    const folder = await ctx.db.get(args.folderId);
    if (!userId || !folder || folder.userId !== userId) {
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
    searchTerm: v.string(),
  },
  handler: async (ctx, args) => {
    const userId = await getUserId(ctx);
    if (!userId || !args.searchTerm.trim()) {
      return [];
    }

    const allLinks = await ctx.db
      .query("links")
      .withIndex("by_user", (q) => q.eq("userId", userId))
      .collect();

    const searchTerm = args.searchTerm.trim().toLowerCase();
    const matchingLinks = allLinks.filter((link) => {
      const titleMatch = link.title.toLowerCase().includes(searchTerm);
      const urlMatch = link.url.toLowerCase().includes(searchTerm);
      const fileNameMatch = link.fileName?.toLowerCase().includes(searchTerm) ?? false;
      const keywordMatch = link.keywords?.some((keyword) =>
        keyword.toLowerCase().includes(searchTerm)
      );
      return titleMatch || urlMatch || fileNameMatch || keywordMatch;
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
  args: {},
  handler: async (ctx) => {
    const userId = await getUserId(ctx);
    if (!userId) return [];

    const links = await ctx.db
      .query("links")
      .withIndex("by_user", (q) => q.eq("userId", userId))
      .collect();
    return links.sort((a, b) => b.updatedAt - a.updatedAt);
  },
});
