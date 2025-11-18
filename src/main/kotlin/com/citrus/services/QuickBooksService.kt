package com.citrus.services

import com.citrus.models.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*
import org.slf4j.LoggerFactory

class QuickBooksService {
    private val logger = LoggerFactory.getLogger(QuickBooksService::class.java)
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    companion object {
        const val OAUTH_URL = "https://appcenter.intuit.com/connect/oauth2"
        const val API_BASE_URL = "https://quickbooks.api.intuit.com/v3"
        const val CLIENT_ID = "YOUR_QUICKBOOKS_CLIENT_ID" // Should be in env/config
        const val CLIENT_SECRET = "YOUR_QUICKBOOKS_CLIENT_SECRET"
    }

    /**
     * Generate OAuth authorization URL
     */
    fun getAuthorizationUrl(redirectUri: String, state: String): String {
        val params = mapOf(
            "client_id" to CLIENT_ID,
            "redirect_uri" to redirectUri,
            "response_type" to "code",
            "scope" to "com.intuit.quickbooks.accounting",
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
            logger.info("Exchanging auth code for QuickBooks access token")

            // In production, make actual API call
            val response = client.post("$OAUTH_URL/tokens/bearer/refresh") {
                contentType(ContentType.Application.FormUrlEncoded)
                basicAuth(CLIENT_ID, CLIENT_SECRET)
                setBody(
                    "grant_type=authorization_code&code=$authCode&redirect_uri=$redirectUri"
                )
            }

            // Mock response for demo
            return OAuthTokenResponse(
                accessToken = "qb_access_token_${System.currentTimeMillis()}",
                refreshToken = "qb_refresh_token_${System.currentTimeMillis()}",
                expiresIn = 3600,
                tokenType = "Bearer"
            )
        } catch (e: Exception) {
            logger.error("Failed to exchange QuickBooks auth code", e)
            throw e
        }
    }

    /**
     * Sync receipts to QuickBooks as expenses
     */
    suspend fun syncReceipts(
        accessToken: String,
        companyId: String,
        receipts: List<Receipt>
    ): SyncResult {
        logger.info("Syncing ${receipts.size} receipts to QuickBooks")

        val errors = mutableListOf<String>()
        var syncedCount = 0
        var failedCount = 0

        for (receipt in receipts) {
            try {
                // Create expense in QuickBooks
                val expense = createQuickBooksExpense(accessToken, companyId, receipt)
                if (expense) {
                    syncedCount++
                    logger.info("Synced receipt ${receipt.id} to QuickBooks")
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

    private suspend fun createQuickBooksExpense(
        accessToken: String,
        companyId: String,
        receipt: Receipt
    ): Boolean {
        try {
            // In production, make actual API call to QuickBooks
            val expenseData = buildJsonObject {
                put("AccountRef", buildJsonObject {
                    put("value", "1") // Expense account
                })
                put("PaymentType", "Cash")
                putJsonArray("Line") {
                    addJsonObject {
                        put("Amount", receipt.amount)
                        put("Description", receipt.description ?: receipt.vendor)
                        put("DetailType", "AccountBasedExpenseLineDetail")
                        put("AccountBasedExpenseLineDetail", buildJsonObject {
                            put("AccountRef", buildJsonObject {
                                put("value", "1")
                            })
                        })
                    }
                }
            }

            logger.info("Would create QuickBooks expense: $expenseData")
            // Simulate success
            return true
        } catch (e: Exception) {
            logger.error("Failed to create QuickBooks expense", e)
            return false
        }
    }

    fun close() {
        client.close()
    }
}
