package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.HeatExchangerPhysics
import com.example.model.MissionStatus
import com.example.model.MissionUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PreheatingMissionViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(MissionUiState())
  val uiState: StateFlow<MissionUiState> = _uiState.asStateFlow()

  private var tickerJob: Job? = null

  fun startMission() {
    if (_uiState.value.status == MissionStatus.RUNNING) return
    _uiState.update { current ->
      MissionUiState(
        status = MissionStatus.RUNNING,
        showSopHints = current.showSopHints,
      )
    }
    startTicker()
  }

  fun resetMission() {
    tickerJob?.cancel()
    tickerJob = null
    val keepHints = _uiState.value.showSopHints
    _uiState.value = MissionUiState(status = MissionStatus.IDLE, showSopHints = keepHints)
  }

  fun togglePump() {
    if (_uiState.value.status != MissionStatus.RUNNING) return
    _uiState.update { it.copy(pumpOn = !it.pumpOn) }
  }

  fun setValvePercent(percent: Float) {
    if (_uiState.value.status != MissionStatus.RUNNING) return
    val clamped = percent.coerceIn(0f, 100f)
    _uiState.update { current ->
      val changedSignificantly = kotlin.math.abs(clamped - current.valvePercent) >= 2f
      current.copy(
        valvePercent = clamped,
        valveAdjustmentCount =
          if (changedSignificantly) current.valveAdjustmentCount + 1
          else current.valveAdjustmentCount,
      )
    }
  }

  fun nudgeValve(delta: Float) {
    val current = _uiState.value
    if (current.status != MissionStatus.RUNNING) return
    setValvePercent(current.valvePercent + delta)
  }

  fun toggleSopHints() {
    _uiState.update { it.copy(showSopHints = !it.showSopHints) }
  }

  fun dismissDebriefModal() {
    _uiState.update { it.copy(showDebriefModal = false) }
  }

  private fun startTicker() {
    tickerJob?.cancel()
    tickerJob =
      viewModelScope.launch {
        while (true) {
          delay(TICK_INTERVAL_MS)
          val nextState = HeatExchangerPhysics.step(_uiState.value, TICK_DT_SECONDS)
          _uiState.value = nextState
          if (nextState.status == MissionStatus.COMPLETED ||
            nextState.status == MissionStatus.TRIPPED
          ) {
            break
          }
        }
      }
  }

  override fun onCleared() {
    super.onCleared()
    tickerJob?.cancel()
  }

  companion object {
    const val TICK_INTERVAL_MS = 250L
    const val TICK_DT_SECONDS = 0.25f
  }
}
