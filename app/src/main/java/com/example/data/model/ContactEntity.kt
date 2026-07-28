package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla 'contacts': Directorio de contactos de emergencia y autoridades locales
 * que reciben las alertas SMS de crecidas de ríos.
 */
@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String, // e.g., "María López"
    val phone: String // Formato internacional, e.g., "+50487778792"
)
