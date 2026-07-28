package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla 'alert_logs': Registro de auditoría de alertas disparadas, envíos manuales
 * y eventos bloqueados por la lógica anti-spam de 5 minutos.
 */
@Entity(tableName = "alert_logs")
data class AlertLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "station_id")
    val stationId: String,
    @ColumnInfo(name = "station_name")
    val stationName: String,
    val type: String, // "AUTOMATIC_RED", "MANUAL_MASS_ALERT", "TEST_SMS"
    val status: String, // "SUCCESS", "SKIPPED_COOLDOWN", "ERROR"
    @ColumnInfo(name = "recipient_count")
    val recipientCount: Int = 0,
    val details: String
)
