package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class TwilioSmsResponse(
    @field:Json(name = "sid") val sid: String? = null,
    @field:Json(name = "status") val status: String? = null,
    @field:Json(name = "error_code") val errorCode: Int? = null,
    @field:Json(name = "error_message") val errorMessage: String? = null,
    @field:Json(name = "body") val body: String? = null,
    @field:Json(name = "to") val to: String? = null,
    @field:Json(name = "from") val from: String? = null
)

interface TwilioApi {
    @FormUrlEncoded
    @POST("2010-04-01/Accounts/{accountSid}/Messages.json")
    suspend fun sendSms(
        @Path("accountSid") accountSid: String,
        @Header("Authorization") authorization: String,
        @Field("To") to: String,
        @Field("From") from: String,
        @Field("Body") body: String
    ): Response<TwilioSmsResponse>
}
