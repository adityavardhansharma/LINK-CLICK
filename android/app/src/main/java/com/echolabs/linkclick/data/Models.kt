package com.echolabs.linkclick.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Mirrors convex/schema.ts. Convex `v.number()` is float64, so timestamps are Doubles.

@Serializable
data class User(
    @SerialName("_id") val id: String,
    val username: String,
    val email: String,
)

@Serializable
data class AuthResult(
    val token: String,
    val userId: String,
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
    val folderId: String,
    val userId: String,
    val createdAt: Double,
    val updatedAt: Double,
)
