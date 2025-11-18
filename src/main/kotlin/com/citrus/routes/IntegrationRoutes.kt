package com.citrus.routes

import com.citrus.models.*
import com.citrus.services.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("IntegrationRoutes")

// Service instances
private val quickBooksService = QuickBooksService()
private val xeroService = XeroService()
private val freshBooksService = FreshBooksService()
private val googleDriveService = GoogleDriveService()
private val dropboxService = DropboxService()
private val zapierService = ZapierService()
private val emailService = EmailService()
private val exportService = ExportService()

fun Route.integrationRoutes() {
    route("/api/integrations") {

        // ==================== QuickBooks ====================
        route("/quickbooks") {
            post("/auth") {
                try {
                    val authRequest = call.receive<IntegrationAuth>()
                    val tokenResponse = quickBooksService.exchangeAuthCode(
                        authRequest.authCode,
                        authRequest.redirectUri
                    )
                    call.respond(HttpStatusCode.OK, tokenResponse)
                } catch (e: Exception) {
                    logger.error("QuickBooks auth failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Authentication failed")))
                }
            }

            post("/sync") {
                try {
                    val syncRequest = call.receive<SyncRequest>()
                    val accessToken = call.request.headers["Authorization"]?.removePrefix("Bearer ")
                        ?: return@post call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Missing access token"))

                    // In production, fetch actual receipts from database
                    val receipts = getMockReceipts(syncRequest)

                    val result = quickBooksService.syncReceipts(
                        accessToken,
                        "companyId123", // In production, get from auth
                        receipts
                    )
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("QuickBooks sync failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Sync failed")))
                }
            }
        }

        // ==================== Xero ====================
        route("/xero") {
            post("/auth") {
                try {
                    val authRequest = call.receive<IntegrationAuth>()
                    val tokenResponse = xeroService.exchangeAuthCode(
                        authRequest.authCode,
                        authRequest.redirectUri
                    )
                    call.respond(HttpStatusCode.OK, tokenResponse)
                } catch (e: Exception) {
                    logger.error("Xero auth failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Authentication failed")))
                }
            }

            post("/sync") {
                try {
                    val syncRequest = call.receive<SyncRequest>()
                    val accessToken = call.request.headers["Authorization"]?.removePrefix("Bearer ")
                        ?: return@post call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Missing access token"))

                    val receipts = getMockReceipts(syncRequest)

                    val result = xeroService.syncReceipts(
                        accessToken,
                        "tenantId123",
                        receipts
                    )
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("Xero sync failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Sync failed")))
                }
            }
        }

        // ==================== FreshBooks ====================
        route("/freshbooks") {
            post("/auth") {
                try {
                    val authRequest = call.receive<IntegrationAuth>()
                    val tokenResponse = freshBooksService.exchangeAuthCode(
                        authRequest.authCode,
                        authRequest.redirectUri
                    )
                    call.respond(HttpStatusCode.OK, tokenResponse)
                } catch (e: Exception) {
                    logger.error("FreshBooks auth failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Authentication failed")))
                }
            }

            post("/sync") {
                try {
                    val syncRequest = call.receive<SyncRequest>()
                    val accessToken = call.request.headers["Authorization"]?.removePrefix("Bearer ")
                        ?: return@post call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Missing access token"))

                    val receipts = getMockReceipts(syncRequest)

                    val result = freshBooksService.syncReceipts(
                        accessToken,
                        "accountId123",
                        receipts
                    )
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("FreshBooks sync failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Sync failed")))
                }
            }
        }

        // ==================== Google Drive ====================
        route("/gdrive") {
            post("/auth") {
                try {
                    val authRequest = call.receive<IntegrationAuth>()
                    val tokenResponse = googleDriveService.exchangeAuthCode(
                        authRequest.authCode,
                        authRequest.redirectUri
                    )
                    call.respond(HttpStatusCode.OK, tokenResponse)
                } catch (e: Exception) {
                    logger.error("Google Drive auth failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Authentication failed")))
                }
            }

            post("/backup") {
                try {
                    val syncRequest = call.receive<SyncRequest>()
                    val accessToken = call.request.headers["Authorization"]?.removePrefix("Bearer ")
                        ?: return@post call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Missing access token"))

                    val receipts = getMockReceipts(syncRequest)

                    val result = googleDriveService.backupReceipts(accessToken, receipts)
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("Google Drive backup failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Backup failed")))
                }
            }
        }

        // ==================== Dropbox ====================
        route("/dropbox") {
            post("/auth") {
                try {
                    val authRequest = call.receive<IntegrationAuth>()
                    val tokenResponse = dropboxService.exchangeAuthCode(
                        authRequest.authCode,
                        authRequest.redirectUri
                    )
                    call.respond(HttpStatusCode.OK, tokenResponse)
                } catch (e: Exception) {
                    logger.error("Dropbox auth failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Authentication failed")))
                }
            }

            post("/sync") {
                try {
                    val syncRequest = call.receive<SyncRequest>()
                    val accessToken = call.request.headers["Authorization"]?.removePrefix("Bearer ")
                        ?: return@post call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Missing access token"))

                    val receipts = getMockReceipts(syncRequest)

                    val result = dropboxService.syncReceipts(accessToken, receipts)
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("Dropbox sync failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Sync failed")))
                }
            }
        }

        // ==================== Zapier ====================
        route("/zapier") {
            post("/webhook") {
                try {
                    val config = call.receive<WebhookConfig>()
                    val success = zapierService.configureWebhook(config)
                    if (success) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Webhook configured successfully"))
                    } else {
                        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to configure webhook"))
                    }
                } catch (e: Exception) {
                    logger.error("Zapier webhook config failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Configuration failed")))
                }
            }

            get("/webhook/{userId}") {
                try {
                    val userId = call.parameters["userId"]
                        ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId"))

                    val config = zapierService.getWebhookConfig(userId)
                    if (config != null) {
                        call.respond(HttpStatusCode.OK, config)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "No webhook configured"))
                    }
                } catch (e: Exception) {
                    logger.error("Failed to get webhook config", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Failed to get config")))
                }
            }

            delete("/webhook/{userId}") {
                try {
                    val userId = call.parameters["userId"]
                        ?: return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId"))

                    val success = zapierService.removeWebhook(userId)
                    if (success) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Webhook removed successfully"))
                    } else {
                        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to remove webhook"))
                    }
                } catch (e: Exception) {
                    logger.error("Failed to remove webhook", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Failed to remove webhook")))
                }
            }
        }

        // ==================== Email ====================
        route("/email") {
            post("/configure") {
                try {
                    val config = call.receive<EmailConfig>()
                    val result = emailService.configureEmail(config)
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("Email config failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Configuration failed")))
                }
            }

            get("/config/{userId}") {
                try {
                    val userId = call.parameters["userId"]
                        ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId"))

                    val config = emailService.getEmailConfig(userId)
                    if (config != null) {
                        call.respond(HttpStatusCode.OK, config)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "No email config found"))
                    }
                } catch (e: Exception) {
                    logger.error("Failed to get email config", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Failed to get config")))
                }
            }

            post("/disable/{userId}") {
                try {
                    val userId = call.parameters["userId"]
                        ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId"))

                    val success = emailService.disableEmailForwarding(userId)
                    if (success) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Email forwarding disabled"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "No config found"))
                    }
                } catch (e: Exception) {
                    logger.error("Failed to disable email forwarding", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Failed to disable")))
                }
            }
        }

        // ==================== Import/Export ====================
        route("/import") {
            post("/csv") {
                try {
                    val csvContent = call.receiveText()
                    val userId = call.request.queryParameters["userId"]
                        ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId parameter"))

                    val result = exportService.importFromCSV(csvContent, userId)
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("CSV import failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Import failed")))
                }
            }

            post("/json") {
                try {
                    val jsonContent = call.receiveText()
                    val userId = call.request.queryParameters["userId"]
                        ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId parameter"))

                    val result = exportService.importFromJSON(jsonContent, userId)
                    call.respond(HttpStatusCode.OK, result)
                } catch (e: Exception) {
                    logger.error("JSON import failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Import failed")))
                }
            }
        }

        route("/export") {
            get("/csv") {
                try {
                    val userId = call.request.queryParameters["userId"]
                        ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId parameter"))

                    val startDate = call.request.queryParameters["startDate"]
                    val endDate = call.request.queryParameters["endDate"]

                    // In production, fetch receipts from database
                    val allReceipts = getMockReceipts(SyncRequest(userId, startDate, endDate))
                    val filteredReceipts = exportService.filterByDateRange(allReceipts, startDate, endDate)

                    val csv = exportService.exportToCSV(filteredReceipts)
                    call.respondText(csv, ContentType.Text.CSV, HttpStatusCode.OK)
                } catch (e: Exception) {
                    logger.error("CSV export failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Export failed")))
                }
            }

            get("/json") {
                try {
                    val userId = call.request.queryParameters["userId"]
                        ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing userId parameter"))

                    val startDate = call.request.queryParameters["startDate"]
                    val endDate = call.request.queryParameters["endDate"]

                    // In production, fetch receipts from database
                    val allReceipts = getMockReceipts(SyncRequest(userId, startDate, endDate))
                    val filteredReceipts = exportService.filterByDateRange(allReceipts, startDate, endDate)

                    val json = exportService.exportToJSON(filteredReceipts)
                    call.respondText(json, ContentType.Application.Json, HttpStatusCode.OK)
                } catch (e: Exception) {
                    logger.error("JSON export failed", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "Export failed")))
                }
            }
        }
    }
}

// Mock function to generate sample receipts for testing
// In production, this would fetch from a database
private fun getMockReceipts(request: SyncRequest): List<Receipt> {
    return listOf(
        Receipt(
            id = "receipt_001",
            userId = request.userId,
            vendor = "Starbucks",
            amount = 12.50,
            date = "2024-01-15",
            category = "Meals",
            description = "Coffee meeting with client",
            imageUrl = "https://example.com/receipt1.jpg"
        ),
        Receipt(
            id = "receipt_002",
            userId = request.userId,
            vendor = "Uber",
            amount = 25.00,
            date = "2024-01-16",
            category = "Transportation",
            description = "Trip to airport"
        ),
        Receipt(
            id = "receipt_003",
            userId = request.userId,
            vendor = "Office Depot",
            amount = 89.99,
            date = "2024-01-17",
            category = "Office Supplies",
            description = "Printer paper and pens",
            imageUrl = "https://example.com/receipt3.jpg"
        )
    )
}
