package org.musu.next.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.musu.next.Natives
import org.musu.next.ui.util.getSELinuxStatusRaw

enum class SelinuxMode { ENFORCING, PERMISSIVE, DISABLED, UNKNOWN }

fun parseSelinuxMode(raw: String?): SelinuxMode = when (raw?.trim()?.lowercase()) {
    "1", "enforcing" -> SelinuxMode.ENFORCING
    "0", "permissive" -> SelinuxMode.PERMISSIVE
    "disabled" -> SelinuxMode.DISABLED
    else -> SelinuxMode.UNKNOWN
}

data class SafetyOverviewState(
    val selinuxMode: SelinuxMode = SelinuxMode.UNKNOWN,
    val superuserCount: Int? = null,
    val isLoading: Boolean = false,
)

interface SafetyOverviewProvider {
    suspend fun readSelinuxMode(): SelinuxMode
    fun readSuperuserCount(): Int?
}

class DefaultSafetyOverviewProvider : SafetyOverviewProvider {
    override suspend fun readSelinuxMode(): SelinuxMode = runCatching {
        parseSelinuxMode(getSELinuxStatusRaw())
    }.getOrDefault(SelinuxMode.UNKNOWN)

    override fun readSuperuserCount(): Int? = runCatching {
        Natives.getSuperuserCount()
    }.getOrNull()
}

class SafetyOverviewViewModel(
    private val provider: SafetyOverviewProvider = DefaultSafetyOverviewProvider(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(SafetyOverviewState())
    val uiState: StateFlow<SafetyOverviewState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val mode = runCatching { provider.readSelinuxMode() }.getOrDefault(SelinuxMode.UNKNOWN)
                val count = runCatching { provider.readSuperuserCount() }.getOrNull()
                _uiState.value = SafetyOverviewState(
                    selinuxMode = mode,
                    superuserCount = count,
                    isLoading = false,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
