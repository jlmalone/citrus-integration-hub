package com.citrus.services

import com.citrus.models.*
import com.github.doyaaaaaken.kotlincsv.dsl.csvWriter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory
import java.io.ByteArrayOutputStream
import java.time.LocalDate

class ExportService {
    private val logger = LoggerFactory.getLogger(ExportService::class.java)
    private val json = Json { prettyPrint = true }

    /**
     * Export receipts to CSV format
     */
    fun exportToCSV(receipts: List<Receipt>): String {
        return try {
            logger.info("Exporting ${receipts.size} receipts to CSV")

            val outputStream = ByteArrayOutputStream()
            csvWriter().open(outputStream) {
                // Write header
                writeRow(listOf("ID", "User ID", "Vendor", "Amount", "Currency", "Date", "Category", "Description", "Image URL"))

                // Write data
                receipts.forEach { receipt ->
                    writeRow(
                        listOf(
                            receipt.id,
                            receipt.userId,
                            receipt.vendor,
                            receipt.amount.toString(),
                            receipt.currency,
                            receipt.date,
                            receipt.category,
                            receipt.description ?: "",
                            receipt.imageUrl ?: ""
                        )
                    )
                }
            }

            outputStream.toString()
        } catch (e: Exception) {
            logger.error("Failed to export receipts to CSV", e)
            throw e
        }
    }

    /**
     * Export receipts to JSON format
     */
    fun exportToJSON(receipts: List<Receipt>): String {
        return try {
            logger.info("Exporting ${receipts.size} receipts to JSON")
            json.encodeToString(receipts)
        } catch (e: Exception) {
            logger.error("Failed to export receipts to JSON", e)
            throw e
        }
    }

    /**
     * Import receipts from CSV format
     */
    fun importFromCSV(csvContent: String, userId: String): ImportResult {
        return try {
            logger.info("Importing receipts from CSV for user $userId")

            val receipts = mutableListOf<Receipt>()
            val errors = mutableListOf<String>()

            val lines = csvContent.lines()
            if (lines.isEmpty()) {
                return ImportResult(
                    success = false,
                    importedCount = 0,
                    failedCount = 0,
                    errors = listOf("CSV is empty")
                )
            }

            // Skip header and parse data rows
            val dataLines = lines.drop(1).filter { it.isNotBlank() }

            dataLines.forEachIndexed { index, line ->
                try {
                    val values = parseCsvLine(line)
                    if (values.size >= 7) {
                        val receipt = Receipt(
                            id = if (values[0].isNotBlank()) values[0] else "receipt_${System.currentTimeMillis()}_$index",
                            userId = userId,
                            vendor = values[2],
                            amount = values[3].toDoubleOrNull() ?: 0.0,
                            currency = if (values.size > 4 && values[4].isNotBlank()) values[4] else "USD",
                            date = values[5],
                            category = values[6],
                            description = if (values.size > 7) values[7] else null,
                            imageUrl = if (values.size > 8) values[8].ifBlank { null } else null
                        )
                        receipts.add(receipt)
                    } else {
                        errors.add("Line ${index + 2}: Invalid number of columns")
                    }
                } catch (e: Exception) {
                    errors.add("Line ${index + 2}: ${e.message}")
                    logger.error("Error parsing CSV line ${index + 2}", e)
                }
            }

            logger.info("Imported ${receipts.size} receipts, ${errors.size} errors")

            ImportResult(
                success = errors.isEmpty(),
                importedCount = receipts.size,
                failedCount = errors.size,
                errors = errors
            )
        } catch (e: Exception) {
            logger.error("Failed to import receipts from CSV", e)
            ImportResult(
                success = false,
                importedCount = 0,
                failedCount = 0,
                errors = listOf("Import failed: ${e.message}")
            )
        }
    }

    /**
     * Import receipts from JSON format
     */
    fun importFromJSON(jsonContent: String, userId: String): ImportResult {
        return try {
            logger.info("Importing receipts from JSON for user $userId")

            val receipts = json.decodeFromString<List<Receipt>>(jsonContent)

            // Update user IDs to match the importing user
            val updatedReceipts = receipts.map { it.copy(userId = userId) }

            logger.info("Imported ${updatedReceipts.size} receipts from JSON")

            ImportResult(
                success = true,
                importedCount = updatedReceipts.size,
                failedCount = 0,
                errors = emptyList()
            )
        } catch (e: Exception) {
            logger.error("Failed to import receipts from JSON", e)
            ImportResult(
                success = false,
                importedCount = 0,
                failedCount = 0,
                errors = listOf("Import failed: ${e.message}")
            )
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        // Simple CSV parsing - in production, use the CSV library's parser
        return line.split(",").map { it.trim().removeSurrounding("\"") }
    }

    /**
     * Filter receipts by date range
     */
    fun filterByDateRange(receipts: List<Receipt>, startDate: String?, endDate: String?): List<Receipt> {
        return receipts.filter { receipt ->
            val receiptDate = try {
                LocalDate.parse(receipt.date)
            } catch (e: Exception) {
                logger.warn("Invalid date format for receipt ${receipt.id}: ${receipt.date}")
                return@filter true
            }

            val afterStart = startDate?.let {
                try {
                    receiptDate.isAfter(LocalDate.parse(it).minusDays(1))
                } catch (e: Exception) {
                    true
                }
            } ?: true

            val beforeEnd = endDate?.let {
                try {
                    receiptDate.isBefore(LocalDate.parse(it).plusDays(1))
                } catch (e: Exception) {
                    true
                }
            } ?: true

            afterStart && beforeEnd
        }
    }
}
