package com.citrus.services

import com.citrus.models.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

class ZapierService {
    private val logger = LoggerFactory.getLogger(ZapierService::class.java)
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    // In-memory storage for webhook configs (in production, use a database)
    private val webhookConfigs = mutableMapOf<String, WebhookConfig>()

    /**
     * Configure a Zapier webhook for a user
     */
    fun configureWebhook(config: WebhookConfig): Boolean {
        return try {
            webhookConfigs[config.userId] = config
            logger.info("Configured Zapier webhook for user ${config.userId}: ${config.webhookUrl}")
            true
        } catch (e: Exception) {
            logger.error("Failed to configure webhook", e)
            false
        }
    }

    /**
     * Get webhook config for a user
     */
    fun getWebhookConfig(userId: String): WebhookConfig? {
        return webhookConfigs[userId]
    }

    /**
     * Trigger webhook for an event
     */
    suspend fun triggerWebhook(userId: String, event: String, receipt: Receipt): Boolean {
        val config = webhookConfigs[userId]
        if (config == null) {
            logger.warn("No webhook configured for user $userId")
            return false
        }

        if (event !in config.events) {
            logger.debug("Event $event not subscribed for user $userId")
            return false
        }

        return try {
            val payload = buildMap {
                put("event", event)
                put("timestamp", System.currentTimeMillis())
                put("receipt", receipt)
            }

            // In production, make actual HTTP POST to webhook URL
            logger.info("Would trigger Zapier webhook: ${config.webhookUrl}")
            logger.info("Event: $event, Receipt ID: ${receipt.id}")
            logger.debug("Payload: $payload")

            // Simulate success
            true
        } catch (e: Exception) {
            logger.error("Failed to trigger webhook for user $userId", e)
            false
        }
    }

    /**
     * Remove webhook config for a user
     */
    fun removeWebhook(userId: String): Boolean {
        return try {
            webhookConfigs.remove(userId)
            logger.info("Removed webhook for user $userId")
            true
        } catch (e: Exception) {
            logger.error("Failed to remove webhook", e)
            false
        }
    }

    fun close() {
        client.close()
    }
}
