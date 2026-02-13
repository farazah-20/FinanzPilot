package com.finanzpilot.app.data.remote

import retrofit2.http.*

/**
 * Retrofit interface for GoCardless / Nordigen Open Banking API.
 * Base URL: https://bankaccountdata.gocardless.com/api/v2/
 *
 * In demo mode, this service is not used — instead DemoData provides responses.
 * When connecting to a real backend, swap the base URL to your own server
 * that proxies calls to GoCardless with your secret keys.
 */
interface BankingApiService {

    // ─── Authentication ───

    @POST("token/new/")
    suspend fun getToken(@Body request: TokenRequest): TokenResponse

    @POST("token/refresh/")
    suspend fun refreshToken(@Body body: Map<String, String>): TokenResponse

    // ─── Institutions ───

    @GET("institutions/")
    suspend fun getInstitutions(
        @Query("country") country: String = "DE"
    ): List<InstitutionResponse>

    // ─── Requisitions (Bank Connection) ───

    @POST("requisitions/")
    suspend fun createRequisition(@Body request: RequisitionRequest): RequisitionResponse

    @GET("requisitions/{id}/")
    suspend fun getRequisition(@Path("id") id: String): RequisitionResponse

    // ─── Account Data ───

    @GET("accounts/{id}/details/")
    suspend fun getAccountDetails(@Path("id") accountId: String): AccountDetailsResponse

    @GET("accounts/{id}/balances/")
    suspend fun getAccountBalances(@Path("id") accountId: String): BalanceResponse

    @GET("accounts/{id}/transactions/")
    suspend fun getAccountTransactions(
        @Path("id") accountId: String,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): TransactionsResponse
}
