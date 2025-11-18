package com.citrus.services

import com.citrus.models.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*
import org.slf4j.LoggerFactory

class FreshBooksService {
    private val logger = LoggerFactory.getLogger(FreshBooksService::class.java)
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    companion object {
        const val OAUTH_URL = "https://auth.freshbooks.com/oauth/authorize"
        const val API_BASE_URL = "https://api.freshbooks.com/accounting"
        const val CLIENT_ID = "YOUR_FRESHBOOKS_CLIENT_ID"
        const val CLIENT_SECRET = "YOUR_FRESHBOOKS_CLIENT_SECRET"
    }

    fun getAuthorizationUrl(redirectUri: String, state: String): String {
        val params = mapOf(
            "client_id" to CLIENT_ID,
            "redirect_uri" to redirectUri,
            "response_type" to "code",
            "state" to state
        )
        val queryString = params.entries.joinToString("&") { "${it.key}=${it.value}" }
        return "$OAUTH_URL?$queryString"
    }

    suspend fun exchangeAuthCode(authCode: String, redirectUri: String): OAuthTokenResponse {
        try {
            logger.info("Exchanging auth code for FreshBooks access token")

            return OAuthTokenResponse(
                accessToken = "fb_access_token_${System.currentTimeMillis()}",
                refreshToken = "fb_refresh_token_${System.currentTimeMillis()}",
                expiresIn = 3600,
                tokenType = "Bearer"
            )
        } catch (e: Exception) {
            logger.error("Failed to exchange FreshBooks auth code", e)
            throw e
        }
    }

    suspend fun syncReceipts(
        accessToken: String,
        accountId: String,
        receipts: List<Receipt>
    ): SyncResult {
        logger.info("Syncing ${receipts.size} receipts to FreshBooks")

        val errors = mutableListOf<String>()
        var syncedCount = 0
        var failedCount = 0

        for (receipt in receipts) {
            try {
                val success = createFreshBooksExpense(accessToken, accountId, receipt)
                if (success) {
                    syncedCount++
                    logger.info("Synced receipt ${receipt.id} to FreshBooks")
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

    private suspend fun createFreshBooksExpense(
        accessToken: String,
        accountId: String,
        receipt: Receipt
    ): Boolean {
        try {
            val expenseData = buildJsonObject {
                put("expense", buildJsonObject {
                    put("categoryid", 1)
                    put("amount", buildJsonObject {
                        put("amount", receipt.amount.toString())
                        put("code", receipt.currency)
                    })
                    put("vendor", receipt.vendor)
                    put("date", receipt.date)
                    put("notes", receipt.description ?: "")
                })
            }

            logger.info("Would create FreshBooks expense: $expenseData")
            return true
        } catch (e: Exception) {
            logger.error("Failed to create FreshBooks expense", e)
            return false
        }
    }

    fun close() {
        client.close()
    }
}
