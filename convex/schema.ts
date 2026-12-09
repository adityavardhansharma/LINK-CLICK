import { defineSchema, defineTable } from "convex/server";
import { v } from "convex/values";

export default defineSchema({
  folders: defineTable({
    name: v.string(),
    userId: v.string(), // Clerk tokenIdentifier
    createdAt: v.number(),
    updatedAt: v.number(),
  })
    .index("by_user", ["userId"])
    .index("by_user_and_name", ["userId", "name"]),

  links: defineTable({
    title: v.string(),
    url: v.string(),
    keywords: v.optional(v.array(v.string())),
    // "file" items point at an UploadThing file; missing means a plain web link.
    kind: v.optional(v.union(v.literal("link"), v.literal("file"))),
    fileKey: v.optional(v.string()), // UploadThing file key, used to delete the file
    fileName: v.optional(v.string()),
    fileType: v.optional(v.string()), // MIME type reported at upload
    fileSize: v.optional(v.number()), // bytes
    folderId: v.id("folders"),
    userId: v.string(), // Clerk tokenIdentifier
    createdAt: v.number(),
    updatedAt: v.number(),
  })
    .index("by_folder", ["folderId"])
    .index("by_user", ["userId"])
    .index("by_folder_and_title", ["folderId", "title"]),
}); 