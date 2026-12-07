package com.mica.island.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class IslandUiState(
    val title: String = "Dynamic Island",
    val subtitle: String = "Ready",
    val packageName: String = "",
    val isMedia: Boolean = false,
    val isActive: Boolean = false,
    val isHidden: Boolean = false,
    val hasSecondaryAlert: Boolean = false,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val pillWidth: Float = 150f,
    val pillHeight: Float = 32f,
    val cameraGapWidth: Float = 38f
)

object IslandRepository {
    private val _state = MutableStateFlow(IslandUiState())
    val state: StateFlow<IslandUiState> = _state.asStateFlow()

    fun updateNotification(pkg: String, title: String, subtitle: String, isMedia: Boolean) {
        _state.update { current ->
            val secondary = current.isActive && current.packageName != pkg
            current.copy(
                title = title.ifBlank { "Notification" },
                subtitle = subtitle,
                packageName = pkg,
                isMedia = isMedia,
                isActive = true,
                hasSecondaryAlert = secondary
            )
        }
    }

    fun clearAlert() {
        _state.update {
            it.copy(
                title = "Dynamic Island",
                subtitle = "Ready",
                isActive = false,
                isMedia = false,
                hasSecondaryAlert = false
            )
        }
    }

    fun setHidden(hidden: Boolean) {
        _state.update { it.copy(isHidden = hidden) }
    }

    fun updateCalibration(x: Float, y: Float, width: Float, height: Float, cameraGap: Float) {
        _state.update {
            it.copy(
                offsetX = x,
                offsetY = y,
                pillWidth = width,
                pillHeight = height,
                cameraGapWidth = cameraGap
            )
        }
    }
}
