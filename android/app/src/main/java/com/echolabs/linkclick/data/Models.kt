package com.echolabs.linkclick.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Mirrors convex/schema.ts. Convex `v.number()` is float64, so timestamps are Doubles.

/** The signed-in Clerk user, as the app shows them. Convex keeps no user table. */
data class User(
    val id: String,
    val name: String,
    val email: String,
)

@Serializable
data class Folder(
    @SerialName("_id") val id: String,
    @SerialName("_creationTime") val creationTime: Double = 0.0,
    val name: String,
    val userId: String,
    val createdAt: Double,
    val updatedAt: Double,
)

@Serializable
data class Link(
    @SerialName("_id") val id: String,
    @SerialName("_creationTime") val creationTime: Double = 0.0,
    val title: String,
    val url: String,
    val keywords: List<String> = emptyList(),
    /** "file" for an UploadThing upload (url is the file's link); null or "link" for a saved web page. */
    val kind: String? = null,
    val fileKey: String? = null,
    val fileName: String? = null,
    val fileType: String? = null,
    val fileSize: Double? = null,
    val folderId: String,
    val userId: String,
    val createdAt: Double,
    val updatedAt: Double,
) {
    val isFile: Boolean get() = kind == "file"
}
