package com.citrus.models

import kotlinx.serialization.Serializable

@Serializable
data class IntegrationAuth(
    val provider: String, // "quickbooks", "xero", "freshbooks", "gdrive", "dropbox"
    val authCode: String,
    val redirectUri: String
)

@Serializable
data class SyncRequest(
    val userId: String,
    val startDate: String? = null,
    val endDate: String? = null,
    val receiptIds: List<String>? = null
)

@Serializable
data class SyncResult(
    val success: Boolean,
    val syncedCount: Int,
    val failedCount: Int,
    val errors: List<String> = emptyList()
)

@Serializable
data class Receipt(
    val id: String,
    val userId: String,
    val vendor: String,
    val amount: Double,
    val date: String,
    val category: String,
    val imageUrl: String? = null,
    val description: String? = null,
    val currency: String = "USD"
)

@Serializable
data class OAuthTokenResponse(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresIn: Long,
    val tokenType: String = "Bearer"
)

@Serializable
data class WebhookConfig(
    val userId: String,
    val webhookUrl: String,
    val events: List<String>, // ["receipt.created", "receipt.updated", "receipt.deleted"]
    val secret: String? = null
)

@Serializable
data class EmailConfig(
    val userId: String,
    val emailAddress: String,
    val forwardingEnabled: Boolean = true
)

@Serializable
data class ExportRequest(
    val userId: String,
    val format: String, // "csv" or "json"
    val startDate: String? = null,
    val endDate: String? = null
)

@Serializable
data class ImportResult(
    val success: Boolean,
    val importedCount: Int,
    val failedCount: Int,
    val errors: List<String> = emptyList()
)

@Serializable
data class BackupResult(
    val success: Boolean,
    val backupLocation: String,
    val fileCount: Int,
    val errors: List<String> = emptyList()
)
