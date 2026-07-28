package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.FloodDatabase
import com.example.data.model.AlertLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.StationEntity
import com.example.data.repository.AlertTriggerResult
import com.example.data.repository.FloodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FloodViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FloodRepository

    val allStations: StateFlow<List<StationEntity>>
    val allContacts: StateFlow<List<ContactEntity>>
    val allAlertLogs: StateFlow<List<AlertLogEntity>>

    val isTwilioConfigured: Boolean

    private val _activeDialogMessage = MutableStateFlow<AlertTriggerResult?>(null)
    val activeDialogMessage: StateFlow<AlertTriggerResult?> = _activeDialogMessage.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    init {
        val db = FloodDatabase.getDatabase(application)
        repository = FloodRepository(db.floodDao())
        isTwilioConfigured = repository.isTwilioConfigured

        allStations = repository.allStations.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allContacts = repository.allContacts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allAlertLogs = repository.allAlertLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    fun updateStationStatus(id: String, newStatus: String, level: Double) {
        viewModelScope.launch {
            _isProcessing.value = true
            val result = repository.updateStationStatus(id, newStatus, level)
            _isProcessing.value = false
            if (result != null) {
                _activeDialogMessage.value = result
            }
        }
    }

    fun triggerManualAlert(stationName: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            val result = repository.sendManualMassAlert(stationName)
            _isProcessing.value = false
            _activeDialogMessage.value = result
        }
    }

    fun triggerTestSms(stationName: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            val result = repository.sendTestSms(stationName)
            _isProcessing.value = false
            _activeDialogMessage.value = result
        }
    }

    fun addContact(name: String, phone: String) {
        viewModelScope.launch {
            repository.addContact(name, phone)
        }
    }

    fun deleteContact(id: Int) {
        viewModelScope.launch {
            repository.deleteContact(id)
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    fun dismissDialog() {
        _activeDialogMessage.value = null
    }
}
