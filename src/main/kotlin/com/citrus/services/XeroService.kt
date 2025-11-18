package com.citrus.services

import com.citrus.models.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*
import org.slf4j.LoggerFactory

class XeroService {
    private val logger = LoggerFactory.getLogger(XeroService::class.java)
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    companion object {
        const val OAUTH_URL = "https://login.xero.com/identity/connect/authorize"
        const val API_BASE_URL = "https://api.xero.com/api.xro/2.0"
        const val CLIENT_ID = "YOUR_XERO_CLIENT_ID"
        const val CLIENT_SECRET = "YOUR_XERO_CLIENT_SECRET"
    }

    /**
     * Generate OAuth authorization URL
     */
    fun getAuthorizationUrl(redirectUri: String, state: String): String {
        val params = mapOf(
            "client_id" to CLIENT_ID,
            "redirect_uri" to redirectUri,
            "response_type" to "code",
            "scope" to "accounting.transactions accounting.settings",
            "state" to state
        )
        val queryString = params.entries.joinToString("&") { "${it.key}=${it.value}" }
        return "$OAUTH_URL?$queryString"
    }

    /**
     * Exchange authorization code for access token
     */
    suspend fun exchangeAuthCode(authCode: String, redirectUri: String): OAuthTokenResponse {
        try {
            logger.info("Exchanging auth code for Xero access token")

            // Mock response for demo
            return OAuthTokenResponse(
                accessToken = "xero_access_token_${System.currentTimeMillis()}",
                refreshToken = "xero_refresh_token_${System.currentTimeMillis()}",
                expiresIn = 1800,
                tokenType = "Bearer"
            )
        } catch (e: Exception) {
            logger.error("Failed to exchange Xero auth code", e)
            throw e
        }
    }

    /**
     * Sync receipts to Xero as bills/expenses
     */
    suspend fun syncReceipts(
        accessToken: String,
        tenantId: String,
        receipts: List<Receipt>
    ): SyncResult {
        logger.info("Syncing ${receipts.size} receipts to Xero")

        val errors = mutableListOf<String>()
        var syncedCount = 0
        var failedCount = 0

        for (receipt in receipts) {
            try {
                val success = createXeroExpense(accessToken, tenantId, receipt)
                if (success) {
                    syncedCount++
                    logger.info("Synced receipt ${receipt.id} to Xero")
                } else {
                    failedCount++
                    errors.add("Failed to create expense for receipt ${receipt.id}")
                }
            } catch (e: Exception) {
                failedCount++
                errors.add("Error syncing receipt ${receipt.id}: ${e.message}")
                logger.error("Error syncing receipt ${receipt.id}", e)
            }
        }

        return SyncResult(
            success = failedCount == 0,
            syncedCount = syncedCount,
            failedCount = failedCount,
            errors = errors
        )
    }

    private suspend fun createXeroExpense(
        accessToken: String,
        tenantId: String,
        receipt: Receipt
    ): Boolean {
        try {
            // In production, make actual API call to Xero
            val expenseData = buildJsonObject {
                put("Type", "ACCREC")
                put("Contact", buildJsonObject {
                    put("Name", receipt.vendor)
                })
                putJsonArray("LineItems") {
                    addJsonObject {
                        put("Description", receipt.description ?: receipt.category)
                        put("Quantity", 1)
                        put("UnitAmount", receipt.amount)
                        put("AccountCode", "400") // Default expense account
                    }
                }
                put("Date", receipt.date)
                put("Status", "DRAFT")
            }

            logger.info("Would create Xero expense: $expenseData")
            return true
        } catch (e: Exception) {
            logger.error("Failed to create Xero expense", e)
            return false
        }
    }

    fun close() {
        client.close()
    }
}
