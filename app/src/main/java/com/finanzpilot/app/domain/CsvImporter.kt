package com.finanzpilot.app.domain

import com.finanzpilot.app.data.local.entity.Transaction
import com.finanzpilot.app.data.repository.AccountRepository
import com.finanzpilot.app.data.repository.TransactionRepository
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Imports bank transaction CSV exports into the app.
 * Supports common German bank formats: Sparkasse, DKB, ING, Commerzbank.
 * Auto-detects the format based on header columns.
 */
@Singleton
class CsvImporter @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val autoCategorizer: AutoCategorizer
) {
    data class ImportResult(
        val imported: Int,
        val skipped: Int,
        val errors: Int,
        val format: String
    )

    // Known CSV formats with their header patterns
    private enum class BankFormat(val headerKeywords: List<String>, val separator: Char) {
        SPARKASSE(listOf("Auftragskonto", "Buchungstag", "Betrag"), ';'),
        DKB(listOf("Buchungsdatum", "Wertstellung", "Betrag (EUR)"), ';'),
        ING(listOf("Buchung", "Valuta", "Betrag"), ';'),
        COMMERZBANK(listOf("Buchungstag", "Umsatzart", "Betrag"), ';'),
        GENERIC(listOf("Datum", "Betrag"), ';')
    }

    suspend fun importCsv(inputStream: InputStream, accountId: Long): ImportResult {
        val reader = BufferedReader(InputStreamReader(inputStream, Charsets.ISO_8859_1))
        val lines = reader.readLines()
        reader.close()

        if (lines.isEmpty()) return ImportResult(0, 0, 0, "unknown")

        // Detect format
        val format = detectFormat(lines)
        val headerLine = findHeaderLine(lines, format)
        if (headerLine < 0) return ImportResult(0, 0, 1, format.name)

        val headers = lines[headerLine].split(format.separator).map { it.trim().removeSurrounding("\"") }
        var imported = 0
        var skipped = 0
        var errors = 0

        for (i in (headerLine + 1) until lines.size) {
            val line = lines[i].trim()
            if (line.isBlank()) continue

            try {
                val columns = parseCsvLine(line, format.separator)
                if (columns.size < 3) { skipped++; continue }

                val (date, amount, description, merchant) = extractFields(columns, headers, format)
                if (amount == null) { skipped++; continue }

                val isIncome = amount > 0
                val absAmount = kotlin.math.abs(amount)

                // Auto-categorize
                val categoryId = if (isIncome) {
                    autoCategorizer.getIncomeCategory(description) ?: 1L
                } else {
                    autoCategorizer.categorize(description, merchant) ?: 14L
                }

                val transaction = Transaction(
                    amount = absAmount,
                    type = if (isIncome) "income" else "expense",
                    categoryId = categoryId,
                    accountId = accountId,
                    date = date ?: System.currentTimeMillis(),
                    note = "CSV: ${merchant ?: ""} $description".trim().take(200),
                    isRecurring = false,
                    recurringInterval = null
                )

                transactionRepository.insertTransaction(transaction)

                // Update balance
                if (isIncome) {
                    accountRepository.updateBalance(accountId, absAmount)
                } else {
                    accountRepository.updateBalance(accountId, -absAmount)
                }

                imported++
            } catch (e: Exception) {
                errors++
            }
        }

        return ImportResult(imported, skipped, errors, format.name)
    }

    private fun detectFormat(lines: List<String>): BankFormat {
        val firstLines = lines.take(10).joinToString(" ").lowercase()
        return when {
            firstLines.contains("auftragskonto") -> BankFormat.SPARKASSE
            firstLines.contains("betrag (eur)") -> BankFormat.DKB
            firstLines.contains("valuta") && firstLines.contains("ing") -> BankFormat.ING
            firstLines.contains("umsatzart") -> BankFormat.COMMERZBANK
            else -> BankFormat.GENERIC
        }
    }

    private fun findHeaderLine(lines: List<String>, format: BankFormat): Int {
        for (i in lines.indices.take(15)) {
            val lower = lines[i].lowercase()
            if (format.headerKeywords.all { lower.contains(it.lowercase()) }) {
                return i
            }
        }
        // Fallback: look for any line with "betrag"
        for (i in lines.indices.take(15)) {
            if (lines[i].lowercase().contains("betrag")) return i
        }
        return -1
    }

    private data class ParsedFields(
        val date: Long?,
        val amount: Double?,
        val description: String,
        val merchant: String?
    )

    private fun extractFields(
        columns: List<String>,
        headers: List<String>,
        format: BankFormat
    ): ParsedFields {
        val headerMap = headers.mapIndexed { i, h -> h.lowercase() to i }.toMap()

        // Find amount column
        val amountIdx = headerMap["betrag"]
            ?: headerMap["betrag (eur)"]
            ?: headerMap["betrag in eur"]
            ?: columns.size - 1

        val amount = columns.getOrNull(amountIdx)?.let { parseGermanAmount(it) }

        // Find date column
        val dateIdx = headerMap["buchungstag"]
            ?: headerMap["buchungsdatum"]
            ?: headerMap["buchung"]
            ?: headerMap["datum"]
            ?: 0

        val date = columns.getOrNull(dateIdx)?.let { parseGermanDate(it) }

        // Find description
        val descIdx = headerMap["verwendungszweck"]
            ?: headerMap["buchungstext"]
            ?: headerMap["text"]
            ?: headerMap["beschreibung"]

        val description = descIdx?.let { columns.getOrNull(it) } ?: columns.getOrElse(2) { "" }

        // Find merchant
        val merchantIdx = headerMap["empfänger"]
            ?: headerMap["auftraggeber/empfänger"]
            ?: headerMap["name"]
            ?: headerMap["beguenstigter/auftraggeber"]

        val merchant = merchantIdx?.let { columns.getOrNull(it) }

        return ParsedFields(date, amount, description.removeSurrounding("\""), merchant?.removeSurrounding("\""))
    }

    private fun parseGermanAmount(text: String): Double? {
        val cleaned = text.removeSurrounding("\"").trim()
            .replace(".", "")
            .replace(",", ".")
            .replace(" ", "")
            .replace("€", "")
            .replace("EUR", "")
        return cleaned.toDoubleOrNull()
    }

    private fun parseGermanDate(text: String): Long? {
        val cleaned = text.removeSurrounding("\"").trim()
        return try {
            val parts = cleaned.split(".")
            if (parts.size == 3) {
                val cal = java.util.Calendar.getInstance()
                cal.set(
                    parts[2].toInt().let { if (it < 100) it + 2000 else it },
                    parts[1].toInt() - 1,
                    parts[0].toInt(),
                    12, 0, 0
                )
                cal.timeInMillis
            } else null
        } catch (e: Exception) { null }
    }

    private fun parseCsvLine(line: String, separator: Char): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == separator && !inQuotes -> {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString().trim())
        return result
    }
}
