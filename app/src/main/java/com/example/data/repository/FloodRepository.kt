package com.example.data.repository

import android.util.Log
import com.example.data.db.FloodDao
import com.example.data.model.AlertLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.StationEntity
import com.example.data.service.TwilioSmsService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

data class AlertTriggerResult(
    val success: Boolean,
    val wasSkipped: Boolean,
    val message: String,
    val recipientCount: Int = 0,
    val isSimulated: Boolean = true
)

class FloodRepository(
    private val dao: FloodDao,
    private val smsService: TwilioSmsService = TwilioSmsService()
) {
    val allStations: Flow<List<StationEntity>> = dao.getAllStations()
    val allContacts: Flow<List<ContactEntity>> = dao.getAllContacts()
    val allAlertLogs: Flow<List<AlertLogEntity>> = dao.getAllAlertLogs()

    val isTwilioConfigured: Boolean
        get() = smsService.isRealIntegrationConfigured

    suspend fun seedInitialDataIfNeeded() {
        val stationCount = dao.getStationCount()
        if (stationCount == 0) {
            Log.i("FloodRepository", "Sembrando las 10 estaciones oficiales CENAOS/SAMHN en base de datos local...")
            val initialStations = listOf(
                StationEntity("SFOH3", "RIO ULUA AT SAN FRANCISCO DE OJUERAS", "San Francisco de Ojueras", 14.7683, -88.1758, "CENAOS/SAMHN", "CE", "green", 2.40),
                StationEntity("CHIH3", "RIO ULUA NEAR CHINDA", "Chinda, Santa Bárbara", 15.1178, -88.1989, "CENAOS/SAMHN", "CE", "green", 2.15),
                StationEntity("SANH3", "RIO ULUA AT SANTIAGO", "Santiago, Yoro", 15.2969, -87.9281, "CENAOS/SAMHN", "CE", "yellow", 3.45),
                StationEntity("RCHH3", "RIO CHAMELECON EN EL TABLON", "El Tablón, Santa Bárbara", 15.3197, -88.2072, "CENAOS/SAMHN", "CE", "green", 1.85),
                StationEntity("LAVH3", "LA VEGONA", "La Vegona, Santa Bárbara", 15.2117, -88.5378, "CENAOS/SAMHN", "CE", "green", 2.70),
                StationEntity("POSH3", "RIO JICATUYO AT SANTIAGO DE POSTA", "Santiago de Posta, La Paz", 14.9292, -88.6114, "CENAOS/SAMHN", "CE", "green", 2.00),
                StationEntity("EMPH3", "RIO LEAN EN EL EMPALME", "El Empalme, Atlántida", 15.6361, -87.3286, "CENAOS/SAMHN", "CE", "red", 4.35, System.currentTimeMillis() - 400_000L),
                StationEntity("MANH3", "RIO CANGREJAL AT LAS MANGAS", "Las Mangas, Atlántida", 15.7247, -86.7256, "CENAOS/SAMHN", "CE", "yellow", 3.60),
                StationEntity("PUDH3", "PUENTE LA DEMOCRACIA", "La Democracia, Yoro", 15.4039, -87.8200, "CENAOS/SAMHN", "CE", "green", 2.50),
                StationEntity("SPSH3", "SAN PEDRO SULA", "San Pedro Sula, Cortés", 15.5078, -88.0661, "CENAOS/SAMHN", "CE", "green", 1.90)
            )
            dao.insertStations(initialStations)
        }

        val contactCount = dao.getContactCount()
        if (contactCount == 0) {
            Log.i("FloodRepository", "Sembrando los 10 contactos oficiales de emergencia en base de datos local...")
            val initialContacts = listOf(
                ContactEntity(name = "María López", phone = "+50487778792"),
                ContactEntity(name = "Carlos Martínez", phone = "+50499445566"),
                ContactEntity(name = "Ana Reyes", phone = "+50499778899"),
                ContactEntity(name = "José Hernández", phone = "+50498112233"),
                ContactEntity(name = "Laura Flores", phone = "+50498445566"),
                ContactEntity(name = "Pedro Ruiz", phone = "+50498778899"),
                ContactEntity(name = "Sofía Torres", phone = "+50497112233"),
                ContactEntity(name = "Miguel Castro", phone = "+50497445566"),
                ContactEntity(name = "Carmen Díaz", phone = "+50497778899"),
                ContactEntity(name = "Roberto Morales", phone = "+50496112233")
            )
            dao.insertContacts(initialContacts)
        }
    }

    suspend fun getStationById(id: String): StationEntity? = dao.getStationById(id)

    suspend fun updateStationStatus(id: String, newStatus: String, level: Double): AlertTriggerResult? {
        dao.updateStationStatus(id, newStatus, level)
        val updatedStation = dao.getStationById(id) ?: return null
        
        // Si cambia a 'red', disparar lógica automática anti-spam
        if (newStatus.lowercase() == "red") {
            return checkAndTriggerAutomaticAlert(updatedStation)
        }
        return null
    }

    /**
     * LÓGICA CRÍTICA DEL ENVÍO DE SMS (Anti-Spam de 5 Minutos):
     * Cuando una estación cambia a estado "Rojo", se consulta la columna last_alert_sent_at.
     * Si es NULL o han pasado MÁS DE 5 MINUTOS desde el último envío, se envía el SMS a TODOS los contactos.
     * Si han pasado menos de 5 minutos, NO enviar nada y loguear el salto.
     */
    suspend fun checkAndTriggerAutomaticAlert(station: StationEntity): AlertTriggerResult {
        val now = System.currentTimeMillis()
        val lastSent = station.lastAlertSentAt
        val fiveMinutesMs = 5 * 60 * 1000L

        if (lastSent == null || (now - lastSent) > fiveMinutesMs) {
            Log.i("FloodRepository", "Alerta Roja aprobada para ${station.name}. Han pasado >5 minutos o es primer envío.")
            val result = sendMassAlertInternal(station, type = "AUTOMATIC_RED")
            return result
        } else {
            val elapsedSec = (now - lastSent) / 1000L
            val remainingSec = (fiveMinutesMs / 1000L) - elapsedSec
            val remMin = remainingSec / 60
            val remSec = remainingSec % 60
            val skipMsg = "Alerta roja activa, pero ya se envió un SMS recientemente. Saltando... (Faltan ${remMin}m ${remSec}s para el próximo envío permitido)"
            
            Log.w("FloodRepository", skipMsg)
            dao.insertAlertLog(
                AlertLogEntity(
                    stationId = station.id,
                    stationName = station.name,
                    type = "AUTOMATIC_RED",
                    status = "SKIPPED_COOLDOWN",
                    recipientCount = 0,
                    details = skipMsg
                )
            )
            return AlertTriggerResult(
                success = false,
                wasSkipped = true,
                message = skipMsg,
                recipientCount = 0,
                isSimulated = !isTwilioConfigured
            )
        }
    }

    /**
     * Botón "ENVIAR ALERTA ROJA": Endpoint de BOTÓN MANUAL (/send-mass-alert).
     * Ignora el tiempo de espera de 5 minutos y envía el SMS a los 10 contactos de inmediato.
     */
    suspend fun sendManualMassAlert(stationName: String): AlertTriggerResult {
        val station = allStations.first().find { it.name.equals(stationName, ignoreCase = true) || it.id.equals(stationName, ignoreCase = true) }
            ?: StationEntity("MANUAL", stationName, "Honduras", 15.0, -88.0, status = "red", level = 4.5)
        return sendMassAlertInternal(station, type = "MANUAL_MASS_ALERT")
    }

    private suspend fun sendMassAlertInternal(station: StationEntity, type: String): AlertTriggerResult {
        val contacts = dao.getAllContactsSync()
        if (contacts.isEmpty()) {
            return AlertTriggerResult(false, false, "No hay contactos en la base de datos para enviar SMS.")
        }

        val messageBody = "🚨 ALERTA ROJA CENAOS/SAMHN: Crecida peligrosa en ${station.name} (${station.location}). Nivel actual: ${station.level}m. ¡Evacuar zona inundable de inmediato!"
        
        var successCount = 0
        var isSim = true
        for (contact in contacts) {
            val res = smsService.sendSms(to = contact.phone, messageBody = messageBody)
            if (res.success) successCount++
            isSim = res.isSimulated
        }

        val now = System.currentTimeMillis()
        dao.updateStationLastAlert(station.id, now)

        val modeLabel = if (isSim) "[SIMULACIÓN TWILIO]" else "[TWILIO REST REAL]"
        val logDetails = "$modeLabel Alerta masiva enviada exitosamente a $successCount/${contacts.size} contactos oficiales."
        
        dao.insertAlertLog(
            AlertLogEntity(
                timestamp = now,
                stationId = station.id,
                stationName = station.name,
                type = type,
                status = "SUCCESS",
                recipientCount = successCount,
                details = logDetails
            )
        )

        return AlertTriggerResult(
            success = true,
            wasSkipped = false,
            message = logDetails,
            recipientCount = successCount,
            isSimulated = isSim
        )
    }

    /**
     * Endpoint de prueba /send-sms: Envía un solo SMS al número +50487778792 para verificar Twilio.
     */
    suspend fun sendTestSms(stationName: String): AlertTriggerResult {
        val targetPhone = "+50487778792" // María López
        val messageBody = "🧪 PRUEBA TWILIO CENAOS: Test de sistema de alerta temprana desde estación $stationName. Sistema operativo OK."
        val res = smsService.sendSms(to = targetPhone, messageBody = messageBody)
        
        val modeLabel = if (res.isSimulated) "[SIMULADO]" else "[REAL]"
        val details = if (res.success) {
            "$modeLabel SMS de prueba enviado exitosamente al número de verificación $targetPhone (ID: ${res.messageId})."
        } else {
            "Error en envío de prueba: ${res.error}"
        }

        dao.insertAlertLog(
            AlertLogEntity(
                stationId = "TEST",
                stationName = stationName,
                type = "TEST_SMS",
                status = if (res.success) "SUCCESS" else "ERROR",
                recipientCount = if (res.success) 1 else 0,
                details = details
            )
        )

        return AlertTriggerResult(
            success = res.success,
            wasSkipped = false,
            message = details,
            recipientCount = if (res.success) 1 else 0,
            isSimulated = res.isSimulated
        )
    }

    suspend fun addContact(name: String, phone: String) {
        dao.insertContact(ContactEntity(name = name, phone = phone))
    }

    suspend fun deleteContact(id: Int) {
        dao.deleteContactById(id)
    }

    suspend fun clearLogs() {
        dao.clearAlertLogs()
    }
}
