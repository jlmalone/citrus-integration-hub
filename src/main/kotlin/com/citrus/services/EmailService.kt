package com.citrus.services

import com.citrus.models.*
import org.slf4j.LoggerFactory

class EmailService {
    private val logger = LoggerFactory.getLogger(EmailService::class.java)

    // In-memory storage for email configs (in production, use a database)
    private val emailConfigs = mutableMapOf<String, EmailConfig>()

    /**
     * Configure email forwarding for a user
     */
    fun configureEmail(config: EmailConfig): EmailConfig {
        val emailAddress = generateEmailAddress(config.userId)
        val updatedConfig = config.copy(emailAddress = emailAddress)
        emailConfigs[config.userId] = updatedConfig

        logger.info("Configured email forwarding for user ${config.userId}: $emailAddress")
        return updatedConfig
    }

    /**
     * Get email config for a user
     */
    fun getEmailConfig(userId: String): EmailConfig? {
        return emailConfigs[userId]
    }

    /**
     * Parse an email and create a receipt
     * This would be called by an inbound email webhook (e.g., SendGrid Inbound Parse)
     */
    fun parseEmailToReceipt(
        userId: String,
        from: String,
        subject: String,
        body: String,
        attachments: List<EmailAttachment>
    ): Receipt? {
        return try {
            val config = emailConfigs[userId]
            if (config == null || !config.forwardingEnabled) {
                logger.warn("Email forwarding not enabled for user $userId")
                return null
            }

            // Extract receipt information from email
            val vendor = extractVendor(from, subject, body)
            val amount = extractAmount(subject, body)
            val date = java.time.LocalDate.now().toString()
            val category = extractCategory(subject, body)

            // Get first image attachment as receipt image
            val imageUrl = attachments.firstOrNull { it.contentType.startsWith("image/") }?.url

            val receipt = Receipt(
                id = "receipt_${System.currentTimeMillis()}",
                userId = userId,
                vendor = vendor,
                amount = amount,
                date = date,
                category = category,
                imageUrl = imageUrl,
                description = subject
            )

            logger.info("Parsed email to receipt: ${receipt.id}")
            receipt
        } catch (e: Exception) {
            logger.error("Failed to parse email to receipt", e)
            null
        }
    }

    private fun generateEmailAddress(userId: String): String {
        // Generate unique email address for the user
        val cleanUserId = userId.replace("[^a-zA-Z0-9]".toRegex(), "")
        return "receipts+${cleanUserId}@citrus-app.com"
    }

    private fun extractVendor(from: String, subject: String, body: String): String {
        // Simple extraction logic - in production, use more sophisticated NLP
        val fromDomain = from.substringAfter("@").substringBefore(".")
        return fromDomain.replaceFirstChar { it.uppercaseChar() }
    }

    private fun extractAmount(subject: String, body: String): Double {
        // Extract amount using regex - look for currency symbols and numbers
        val amountRegex = """[$£€¥]?\s?(\d+[,.]?\d{0,2})""".toRegex()
        val text = "$subject $body"

        val match = amountRegex.find(text)
        return match?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull() ?: 0.0
    }

    private fun extractCategory(subject: String, body: String): String {
        // Simple category detection - in production, use ML/classification
        val text = "$subject $body".lowercase()
        return when {
            text.contains("hotel") || text.contains("accommodation") -> "Lodging"
            text.contains("flight") || text.contains("airline") -> "Travel"
            text.contains("restaurant") || text.contains("food") -> "Meals"
            text.contains("uber") || text.contains("taxi") -> "Transportation"
            text.contains("office") || text.contains("supplies") -> "Office Supplies"
            else -> "Other"
        }
    }

    /**
     * Disable email forwarding for a user
     */
    fun disableEmailForwarding(userId: String): Boolean {
        return try {
            val config = emailConfigs[userId]
            if (config != null) {
                emailConfigs[userId] = config.copy(forwardingEnabled = false)
                logger.info("Disabled email forwarding for user $userId")
                true
            } else {
                false
            }
        } catch (e: Exception) {
            logger.error("Failed to disable email forwarding", e)
            false
        }
    }
}

data class EmailAttachment(
    val filename: String,
    val contentType: String,
    val url: String
)
