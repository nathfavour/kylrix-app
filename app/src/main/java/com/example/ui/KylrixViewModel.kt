package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KylrixDatabase
import com.example.data.KylrixRepository
import com.example.data.LogEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KylrixViewModel(application: Application) : AndroidViewModel(application) {

    private val database = KylrixDatabase.getDatabase(application)
    private val repository = KylrixRepository(database.logDao())

    val allLogs: StateFlow<List<LogEntity>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _terminalOutput = MutableStateFlow<List<String>>(
        listOf(
            "==================================================",
            "  KYLRIX DEV-WORKSPACE ACTIVE | PORTABLE VIRTUAL  ",
            "==================================================",
            "System Booting Core Service...",
            "Registering virtual database engines: Live",
            "Checking environment variable encryption keys...",
            "Diagnostics telemetry: Ready for interactive payload.",
            "Ready to test system stability parameters."
        )
    )
    val terminalOutput: StateFlow<List<String>> = _terminalOutput.asStateFlow()

    private val _memoryUtilized = MutableStateFlow(0L)
    val memoryUtilized: StateFlow<Long> = _memoryUtilized.asStateFlow()

    private val _totalMemory = MutableStateFlow(0L)
    val totalMemory: StateFlow<Long> = _totalMemory.asStateFlow()

    private val _activeFilter = MutableStateFlow("ALL")
    val activeFilter: StateFlow<String> = _activeFilter.asStateFlow()

    init {
        updateMemoryStates()
    }

    private fun updateMemoryStates() {
        val runtime = Runtime.getRuntime()
        val total = runtime.totalMemory() / (1024 * 1024)
        val free = runtime.freeMemory() / (1024 * 1024)
        _totalMemory.value = maxOf(total, 1L)
        _memoryUtilized.value = maxOf(total - free, 0L)
    }

    fun setFilter(filter: String) {
        _activeFilter.value = filter
    }

    fun addTerminalLog(message: String) {
        _terminalOutput.update { current ->
            (current + message).takeLast(40) // Limit memory of terminal screen to last 40 lines
        }
    }

    fun triggerMemoryDiagnostic() {
        viewModelScope.launch {
            _isLoading.value = true
            addTerminalLog("[CMD] > kylrix sys --evaluate-heap")
            try {
                val log = repository.runMemoryDiagnostics()
                updateMemoryStates()
                addTerminalLog("[RES] [${log.durationMs}ms] : ${log.details}")
            } catch (e: Exception) {
                addTerminalLog("[ERR] Failed to compute heap constraints: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun triggerDatabaseDiagnostic() {
        viewModelScope.launch {
            _isLoading.value = true
            addTerminalLog("[CMD] > kylrix db --benchmark-io")
            try {
                val log = repository.runDatabaseDiagnostics()
                addTerminalLog("[RES] [${log.durationMs}ms] : ${log.details}")
            } catch (e: Exception) {
                addTerminalLog("[ERR] Fail DB query operations: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun triggerVaultDiagnostic() {
        viewModelScope.launch {
            _isLoading.value = true
            addTerminalLog("[CMD] > kylrix vault --integrity-check")
            try {
                val log = repository.checkSecurityAndVaultDiagnostics()
                addTerminalLog("[RES] [${log.durationMs}ms] : ${log.details}")
            } catch (e: Exception) {
                addTerminalLog("[ERR] Security Key validation exception: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun triggerClearLogs() {
        viewModelScope.launch {
            addTerminalLog("[CMD] > kylrix logs --action=clear")
            try {
                repository.clearLogs()
                addTerminalLog("[RES] SQLite database records purged successfully.")
            } catch (e: Exception) {
                addTerminalLog("[ERR] Database truncation error: ${e.localizedMessage}")
            }
        }
    }
}
