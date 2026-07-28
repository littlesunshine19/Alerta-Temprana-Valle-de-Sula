package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla 'stations': Representa las estaciones de monitoreo hidrometeorológico de ríos en Honduras
 * (CENAOS / SAMHN).
 */
@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey
    val id: String, // e.g., "SFOH3"
    val name: String, // e.g., "RIO ULUA AT SAN FRANCISCO DE OJUERAS"
    val location: String, // e.g., "San Francisco de Ojueras"
    val lat: Double, // e.g., 14.7683
    val lng: Double, // e.g., -88.1758
    val owner: String = "CENAOS/SAMHN",
    val channel: String = "CE",
    val status: String = "green", // 'green' | 'yellow' | 'red'
    val level: Double = 2.0, // Nivel del río en metros (<3.0 verde, 3.0-4.0 amarillo, >4.0 rojo)
    @ColumnInfo(name = "last_alert_sent_at")
    val lastAlertSentAt: Long? = null // Timestamp con timezone en milisegundos (inicialmente null)
) {
    val statusLabel: String
        get() = when (status.lowercase()) {
            "red" -> "ALERTA ROJA (Crecida Peligrosa)"
            "yellow" -> "ALERTA AMARILLA (Vigilancia)"
            else -> "NORMAL (Nivel Seguro)"
        }
}
