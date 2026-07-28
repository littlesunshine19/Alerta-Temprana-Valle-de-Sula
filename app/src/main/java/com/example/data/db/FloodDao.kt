package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AlertLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.StationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FloodDao {
    // --- STATIONS ---
    @Query("SELECT * FROM stations ORDER BY name ASC")
    fun getAllStations(): Flow<List<StationEntity>>

    @Query("SELECT * FROM stations WHERE id = :id")
    suspend fun getStationById(id: String): StationEntity?

    @Query("UPDATE stations SET status = :status, level = :level WHERE id = :id")
    suspend fun updateStationStatus(id: String, status: String, level: Double)

    @Query("UPDATE stations SET last_alert_sent_at = :timestamp WHERE id = :id")
    suspend fun updateStationLastAlert(id: String, timestamp: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStations(stations: List<StationEntity>)

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun getStationCount(): Int

    // --- CONTACTS ---
    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts ORDER BY name ASC")
    suspend fun getAllContactsSync(): List<ContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteContactById(id: Int)

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun getContactCount(): Int

    // --- ALERT LOGS ---
    @Query("SELECT * FROM alert_logs ORDER BY timestamp DESC")
    fun getAllAlertLogs(): Flow<List<AlertLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlertLog(log: AlertLogEntity)

    @Query("DELETE FROM alert_logs")
    suspend fun clearAlertLogs()
}
