package com.finanzpilot.app.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ─── GoCardless / Nordigen API Models ───

@JsonClass(generateAdapter = true)
data class InstitutionResponse(
    val id: String,
    val name: String,
    val bic: String? = null,
    val logo: String? = null,
    val countries: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RequisitionRequest(
    @Json(name = "redirect") val redirectUrl: String,
    @Json(name = "institution_id") val institutionId: String,
    @Json(name = "reference") val reference: String,
    @Json(name = "user_language") val userLanguage: String = "DE"
)

@JsonClass(generateAdapter = true)
data class RequisitionResponse(
    val id: String,
    val link: String? = null,
    val status: String? = null,
    val accounts: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AccountDetailsResponse(
    val account: AccountDetails? = null
)

@JsonClass(generateAdapter = true)
data class AccountDetails(
    val iban: String? = null,
    val currency: String? = null,
    val ownerName: String? = null,
    val name: String? = null,
    val product: String? = null
)

@JsonClass(generateAdapter = true)
data class BalanceResponse(
    val balances: List<Balance> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Balance(
    @Json(name = "balanceAmount") val amount: BalanceAmount,
    @Json(name = "balanceType") val type: String? = null
)

@JsonClass(generateAdapter = true)
data class BalanceAmount(
    val amount: String,
    val currency: String
)

@JsonClass(generateAdapter = true)
data class TransactionsResponse(
    val transactions: TransactionList? = null
)

@JsonClass(generateAdapter = true)
data class TransactionList(
    val booked: List<BankTransaction> = emptyList(),
    val pending: List<BankTransaction> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BankTransaction(
    @Json(name = "transactionId") val id: String? = null,
    @Json(name = "bookingDate") val bookingDate: String? = null,
    @Json(name = "valueDate") val valueDate: String? = null,
    @Json(name = "transactionAmount") val amount: BalanceAmount,
    @Json(name = "creditorName") val creditorName: String? = null,
    @Json(name = "debtorName") val debtorName: String? = null,
    @Json(name = "remittanceInformationUnstructured") val description: String? = null,
    @Json(name = "remittanceInformationUnstructuredArray") val descriptionArray: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class TokenRequest(
    @Json(name = "secret_id") val secretId: String,
    @Json(name = "secret_key") val secretKey: String
)

@JsonClass(generateAdapter = true)
data class TokenResponse(
    val access: String,
    @Json(name = "access_expires") val accessExpires: Int,
    val refresh: String,
    @Json(name = "refresh_expires") val refreshExpires: Int
)

// ─── Demo Data Generator ───

object DemoData {
    private val demoTransactions = listOf(
        BankTransaction(
            id = "DEMO-001", bookingDate = "2026-02-13", valueDate = "2026-02-13",
            amount = BalanceAmount("-45.99", "EUR"), creditorName = "REWE Markt",
            description = "REWE SAGT DANKE 12345"
        ),
        BankTransaction(
            id = "DEMO-002", bookingDate = "2026-02-12", valueDate = "2026-02-12",
            amount = BalanceAmount("-9.99", "EUR"), creditorName = "Netflix",
            description = "NETFLIX.COM 800-123-456"
        ),
        BankTransaction(
            id = "DEMO-003", bookingDate = "2026-02-12", valueDate = "2026-02-12",
            amount = BalanceAmount("-52.30", "EUR"), creditorName = "ARAL Tankstelle",
            description = "ARAL AG STATION 4711"
        ),
        BankTransaction(
            id = "DEMO-004", bookingDate = "2026-02-11", valueDate = "2026-02-11",
            amount = BalanceAmount("2850.00", "EUR"), debtorName = "Arbeitgeber GmbH",
            description = "GEHALT FEBRUAR 2026"
        ),
        BankTransaction(
            id = "DEMO-005", bookingDate = "2026-02-10", valueDate = "2026-02-10",
            amount = BalanceAmount("-750.00", "EUR"), creditorName = "Hausverwaltung Müller",
            description = "MIETE FEBRUAR 2026"
        ),
        BankTransaction(
            id = "DEMO-006", bookingDate = "2026-02-10", valueDate = "2026-02-10",
            amount = BalanceAmount("-35.00", "EUR"), creditorName = "Stadtwerke München",
            description = "ABSCHLAG STROM/GAS FEB"
        ),
        BankTransaction(
            id = "DEMO-007", bookingDate = "2026-02-09", valueDate = "2026-02-09",
            amount = BalanceAmount("-29.99", "EUR"), creditorName = "Telekom",
            description = "MOBILFUNK RECHNUNG"
        ),
        BankTransaction(
            id = "DEMO-008", bookingDate = "2026-02-09", valueDate = "2026-02-09",
            amount = BalanceAmount("-12.50", "EUR"), creditorName = "DB Vertrieb",
            description = "DB FAHRKARTE ICE 1234"
        ),
        BankTransaction(
            id = "DEMO-009", bookingDate = "2026-02-08", valueDate = "2026-02-08",
            amount = BalanceAmount("-89.90", "EUR"), creditorName = "Amazon EU",
            description = "AMAZON.DE BESTELLUNG 302-123"
        ),
        BankTransaction(
            id = "DEMO-010", bookingDate = "2026-02-08", valueDate = "2026-02-08",
            amount = BalanceAmount("-4.50", "EUR"), creditorName = "Bäckerei Schmidt",
            description = "EC BÄCKEREI SCHMIDT"
        ),
        BankTransaction(
            id = "DEMO-011", bookingDate = "2026-02-07", valueDate = "2026-02-07",
            amount = BalanceAmount("-39.99", "EUR"), creditorName = "FitX",
            description = "FITX MITGLIEDSBEITRAG"
        ),
        BankTransaction(
            id = "DEMO-012", bookingDate = "2026-02-06", valueDate = "2026-02-06",
            amount = BalanceAmount("-67.80", "EUR"), creditorName = "EDEKA",
            description = "EDEKA CENTER EINKAUF"
        ),
        BankTransaction(
            id = "DEMO-013", bookingDate = "2026-02-05", valueDate = "2026-02-05",
            amount = BalanceAmount("-15.00", "EUR"), creditorName = "Spotify",
            description = "SPOTIFY PREMIUM"
        ),
        BankTransaction(
            id = "DEMO-014", bookingDate = "2026-02-04", valueDate = "2026-02-04",
            amount = BalanceAmount("150.00", "EUR"), debtorName = "Max Mustermann",
            description = "RÜCKZAHLUNG ABENDESSEN"
        ),
        BankTransaction(
            id = "DEMO-015", bookingDate = "2026-02-03", valueDate = "2026-02-03",
            amount = BalanceAmount("-22.00", "EUR"), creditorName = "Kino CineStar",
            description = "CINESTAR TICKETS"
        )
    )

    val demoInstitutions = listOf(
        InstitutionResponse("SPARKASSE_DE", "Sparkasse", "COBADEFFXXX", null, listOf("DE")),
        InstitutionResponse("DKB_DE", "Deutsche Kreditbank (DKB)", "BYLADEM1001", null, listOf("DE")),
        InstitutionResponse("ING_DE", "ING-DiBa", "INGDDEFFXXX", null, listOf("DE")),
        InstitutionResponse("COMMERZBANK_DE", "Commerzbank", "COBADEFFXXX", null, listOf("DE")),
        InstitutionResponse("DEUTSCHE_BANK_DE", "Deutsche Bank", "DEUTDEFFXXX", null, listOf("DE")),
        InstitutionResponse("VOLKSBANK_DE", "Volksbank", "GENODEF1XXX", null, listOf("DE")),
        InstitutionResponse("N26_DE", "N26", "NTSBDEB1XXX", null, listOf("DE")),
        InstitutionResponse("COMDIRECT_DE", "comdirect", "COBADEHD001", null, listOf("DE"))
    )

    fun getDemoTransactions() = TransactionsResponse(
        TransactionList(booked = demoTransactions, pending = emptyList())
    )

    fun getDemoBalance() = BalanceResponse(
        listOf(Balance(BalanceAmount("3847.52", "EUR"), "interimAvailable"))
    )

    fun getDemoAccountDetails() = AccountDetailsResponse(
        AccountDetails(
            iban = "DE89370400440532013000",
            currency = "EUR",
            ownerName = "Max Mustermann",
            name = "Girokonto",
            product = "Girokonto Plus"
        )
    )
}
