import { auth } from "@clerk/nextjs/server";
import { createUploadthing, type FileRouter } from "uploadthing/next";
import { UploadThingError } from "uploadthing/server";

const f = createUploadthing();

const MAX_UPLOAD_SIZE = "64MB";

export const uploadRouter = {
  /** Any single file (image, PDF, document, archive, ...) saved as a Link Click item. */
  linkFile: f({ blob: { maxFileSize: MAX_UPLOAD_SIZE, maxFileCount: 1 } })
    .middleware(async () => {
      const { userId } = await auth();
      if (!userId) throw new UploadThingError("You need to sign in to upload files.");
      return { userId };
    })
    .onUploadComplete(({ metadata }) => ({ uploadedBy: metadata.userId })),
} satisfies FileRouter;

export type UploadRouter = typeof uploadRouter;
