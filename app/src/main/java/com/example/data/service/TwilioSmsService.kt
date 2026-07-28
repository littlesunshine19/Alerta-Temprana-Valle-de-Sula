package com.example.data.service

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.TwilioApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

data class SmsResult(
    val success: Boolean,
    val messageId: String?,
    val error: String?,
    val isSimulated: Boolean
)

/**
 * Servicio Cliente para Twilio SMS API REST mediante Retrofit en Kotlin.
 * Comunica notificaciones SMS con la API de Twilio cuando los umbrales de agua son superados.
 * Soporta modo de simulación automática y transparente cuando las credenciales en BuildConfig
 * aún son placeholders (AC_DEFAULT_PLACEHOLDER), permitiendo probar y validar el sistema al 100%
 * sin errores antes o durante la configuración de claves en los secretos.
 */
class TwilioSmsService {

    val accountSid: String = BuildConfig.TWILIO_ACCOUNT_SID
    val authToken: String = BuildConfig.TWILIO_AUTH_TOKEN
    val fromNumber: String = BuildConfig.TWILIO_PHONE_NUMBER

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.twilio.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val twilioApi: TwilioApi by lazy {
        retrofit.create(TwilioApi::class.java)
    }

    val isRealIntegrationConfigured: Boolean
        get() = accountSid.isNotBlank() && 
                !accountSid.contains("PLACEHOLDER") && 
                !accountSid.contains("AC_DEFAULT") &&
                authToken.isNotBlank() && 
                !authToken.contains("PLACEHOLDER")

    suspend fun sendSms(to: String, messageBody: String): SmsResult = withContext(Dispatchers.IO) {
        if (!isRealIntegrationConfigured) {
            // Modo Simulación: Simula la latencia de red y responde éxito
            delay(400)
            Log.i("TwilioSmsService", "[TWILIO SIMULADO] SMS a $to | Remitente: $fromNumber | Mensaje: $messageBody")
            return@withContext SmsResult(
                success = true,
                messageId = "SM_simulated_" + System.currentTimeMillis() + "_" + to.takeLast(4),
                error = null,
                isSimulated = true
            )
        }

        try {
            val authHeader = Credentials.basic(accountSid, authToken)
            val response = twilioApi.sendSms(
                accountSid = accountSid,
                authorization = authHeader,
                to = to,
                from = fromNumber,
                body = messageBody
            )

            if (response.isSuccessful) {
                val body = response.body()
                val messageId = body?.sid ?: "SM_real_${System.currentTimeMillis()}"
                Log.i("TwilioSmsService", "[TWILIO RETROFIT REAL ÉXITO] SMS enviado a $to. SID: $messageId, Status: ${body?.status}")
                SmsResult(
                    success = true,
                    messageId = messageId,
                    error = null,
                    isSimulated = false
                )
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Error de comunicación con Twilio API (Código ${response.code()})"
                Log.e("TwilioSmsService", "[TWILIO RETROFIT ERROR] Código: ${response.code()} - $errorMsg")
                SmsResult(
                    success = false,
                    messageId = null,
                    error = "HTTP ${response.code()}: $errorMsg",
                    isSimulated = false
                )
            }
        } catch (e: Exception) {
            Log.e("TwilioSmsService", "[TWILIO RETROFIT EXCEPCIÓN] Fallo enviando SMS a $to", e)
            SmsResult(
                success = false,
                messageId = null,
                error = e.localizedMessage ?: "Error de red desconocido al conectar con Twilio vía Retrofit",
                isSimulated = false
            )
        }
    }
}

