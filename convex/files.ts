import { internalAction } from "./_generated/server";
import { v } from "convex/values";

/** The API key inside UPLOADTHING_TOKEN (base64 JSON: { apiKey, appId, regions }). */
function uploadThingApiKey(): string | null {
  const token = process.env.UPLOADTHING_TOKEN;
  if (!token) return null;
  try {
    const parsed = JSON.parse(atob(token)) as { apiKey?: unknown };
    return typeof parsed.apiKey === "string" ? parsed.apiKey : null;
  } catch {
    return null;
  }
}

/**
 * Removes files from UploadThing after their Convex records are deleted.
 * Scheduled by link and folder deletion so the stored file never outlives its entry.
 */
export const deleteUploadedFiles = internalAction({
  args: { fileKeys: v.array(v.string()) },
  handler: async (_ctx, { fileKeys }) => {
    if (fileKeys.length === 0) return;
    const apiKey = uploadThingApiKey();
    if (!apiKey) {
      console.warn("UPLOADTHING_TOKEN is not set on this Convex deployment; uploaded files were not deleted.");
      return;
    }

    const response = await fetch("https://api.uploadthing.com/v6/deleteFiles", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-uploadthing-api-key": apiKey,
      },
      body: JSON.stringify({ fileKeys }),
    });
    if (!response.ok) {
      throw new Error(`UploadThing deleteFiles failed with status ${response.status}`);
    }
  },
});
