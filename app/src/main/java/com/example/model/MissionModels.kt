package com.example.model

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class MissionStatus {
  IDLE,
  RUNNING,
  COMPLETED,
  TRIPPED,
}

enum class AlarmType(
  val title: String,
  val tag: String,
  val mistakeLesson: String,
  val refineryConsequence: String,
) {
  THERMAL_SHOCK(
    title = "Thermal shock risk",
    tag = "TAH-101 · dT/dt > 15°C/step",
    mistakeLesson =
      "You opened hot fluid control valve FCV-101 too rapidly while crude oil was cold, spiking outlet heating rate above 15°C per step.",
    refineryConsequence =
      "Sudden differential thermal expansion stresses shell-and-tube joints and tubesheets, causing mechanical cracking, internal cross-contamination, and premature exchanger failure.",
  ),
  OVERPRESSURE(
    title = "Overpressure alarm",
    tag = "PAH-101 · P > 12.0 bar",
    mistakeLesson =
      "Excessive hot fluid valve opening drove shell-side pressure above the 12.0 bar safe operating envelope.",
    refineryConsequence =
      "Overpressurizing the shell lifts Pressure Safety Valves (PSV) to the flare header, wastes valuable process energy, and risks flange gasket blowout or vessel rupture.",
  ),
  DRY_RUN(
    title = "Dry running / pump damage",
    tag = "PSL-101 · VALVE OPEN / PUMP OFF",
    mistakeLesson =
      "Hot process fluid entered shell side via FCV-101 while Charge Pump P-101 was OFF with zero crude flow.",
    refineryConsequence =
      "Zero tube-side flow causes stagnant crude to overheat, vaporize, and lay down hard coke inside tubes while exposing pump seals to cavitation and dry-run burnout.",
  ),
}

enum class AlarmSeverity {
  WARNING,
  CRITICAL,
}

data class AlarmEvent(
  val id: Long,
  val type: AlarmType,
  val severity: AlarmSeverity,
  val message: String,
  val timestampSeconds: Int,
  val isActive: Boolean,
  val graceRemainingSec: Float = 0f,
)

data class MissionUiState(
  val status: MissionStatus = MissionStatus.IDLE,
  val elapsedSeconds: Int = 0,
  val elapsedMillis: Long = 0L,
  val pumpOn: Boolean = false,
  val valvePercent: Float = 0f,
  val crudeFlowM3h: Float = 0f,
  val hotFluidFlowPct: Float = 0f,
  val crudeOutletTempC: Float = INITIAL_CRUDE_TEMP_C,
  val tempRisePerStepC: Float = 0f,
  val shellPressureBar: Float = INITIAL_SHELL_PRESSURE_BAR,
  val activeAlarms: List<AlarmEvent> = emptyList(),
  val alarmHistory: List<AlarmEvent> = emptyList(),
  val safetyScore: Int = 100,
  val efficiencyScore: Int = 100,
  val showSopHints: Boolean = true,
  val tripCause: AlarmType? = null,
  val showDebriefModal: Boolean = false,
  val valveAdjustmentCount: Int = 0,
  val totalAlarmExcursions: Int = 0,
) {
  companion object {
    const val INITIAL_CRUDE_TEMP_C = 30.0f
    const val TARGET_CRUDE_TEMP_C = 120.0f
    const val INITIAL_SHELL_PRESSURE_BAR = 2.0f
    const val SAFE_PRESSURE_LIMIT_BAR = 12.0f
    const val WARNING_PRESSURE_BAR = 10.5f
    const val MAX_TEMP_RISE_PER_STEP_C = 15.0f
    const val NOMINAL_CRUDE_FLOW_M3H = 120.0f
    const val ALARM_GRACE_SECONDS = 7.0f
  }
}

/**
 * Pure simulation physics & DCS interlock step evaluator for Unit E-101 startup.
 */
object HeatExchangerPhysics {
  private const val THERMAL_TIME_CONSTANT_SEC = 6.5f
  private const val PRESSURE_TIME_CONSTANT_SEC = 3.2f
  private const val FLOW_RAMP_TIME_CONSTANT_SEC = 1.6f

  fun step(current: MissionUiState, dtSeconds: Float): MissionUiState {
    if (current.status != MissionStatus.RUNNING) return current

    val nextMillis = current.elapsedMillis + (dtSeconds * 1000f).toLong()
    val nextElapsedSec = (nextMillis / 1000L).toInt()

    // 1. Crude flow ramps toward 120 m3/h when Pump P-101 is ON, or drops to 0 when OFF.
    val targetFlow = if (current.pumpOn) MissionUiState.NOMINAL_CRUDE_FLOW_M3H else 0f
    val flowAlpha = min(1f, dtSeconds / FLOW_RAMP_TIME_CONSTANT_SEC)
    val nextFlow = current.crudeFlowM3h + (targetFlow - current.crudeFlowM3h) * flowAlpha
    val cleanFlow = if (nextFlow < 0.4f && !current.pumpOn) 0f else nextFlow

    // 2. Hot fluid flow tracks control valve opening (0..100%).
    val valveFraction = (current.valvePercent / 100f).coerceIn(0f, 1f)
    val nextHotFluidFlowPct = current.valvePercent.coerceIn(0f, 100f)

    // 3. Tube-side crude outlet temperature dynamics.
    val hasCirculation = cleanFlow >= 12f
    val equilibriumTemp =
      if (hasCirculation) {
        val flowCoolingFactor = (MissionUiState.NOMINAL_CRUDE_FLOW_M3H / max(cleanFlow, 35f)).coerceIn(0.85f, 1.35f)
        MissionUiState.INITIAL_CRUDE_TEMP_C + 145f * valveFraction.pow(0.92f) * flowCoolingFactor
      } else {
        // Stagnant crude still heats slowly on shell heat leakage if valve is open, creating coking hazard.
        MissionUiState.INITIAL_CRUDE_TEMP_C + 55f * valveFraction
      }

    val tempAlpha = min(1f, dtSeconds / THERMAL_TIME_CONSTANT_SEC)
    val rawNextTemp = current.crudeOutletTempC + (equilibriumTemp - current.crudeOutletTempC) * tempAlpha
    val nextTemp = rawNextTemp.coerceIn(25f, 190f)

    // Temperature rate of rise evaluated per 1-second control step (°C/step).
    val instantRatePerStep = (nextTemp - current.crudeOutletTempC) / max(dtSeconds, 0.05f)
    val smoothedRatePerStep = current.tempRisePerStepC * 0.35f + instantRatePerStep * 0.65f

    // 4. Shell-side pressure dynamics (base 2.0 bar + valve duty + stagnant heat backpressure).
    val stagnantBackpressure = if (!hasCirculation && current.valvePercent > 5f) 2.8f * valveFraction else 0f
    val targetPressure =
      MissionUiState.INITIAL_SHELL_PRESSURE_BAR +
        11.2f * valveFraction.pow(1.15f) +
        stagnantBackpressure
    val pressureAlpha = min(1f, dtSeconds / PRESSURE_TIME_CONSTANT_SEC)
    val nextPressure =
      (current.shellPressureBar + (targetPressure - current.shellPressureBar) * pressureAlpha)
        .coerceIn(1.5f, 16.0f)

    // 5. Evaluate alarm conditions.
    val dryRunTriggered = current.valvePercent > 5f && !current.pumpOn
    val thermalShockTriggered = smoothedRatePerStep > MissionUiState.MAX_TEMP_RISE_PER_STEP_C
    val overpressureTriggered = nextPressure > MissionUiState.SAFE_PRESSURE_LIMIT_BAR

    val triggeredTypes = buildSet {
      if (dryRunTriggered) add(AlarmType.DRY_RUN)
      if (thermalShockTriggered) add(AlarmType.THERMAL_SHOCK)
      if (overpressureTriggered) add(AlarmType.OVERPRESSURE)
    }

    val previousByType = current.activeAlarms.associateBy { it.type }
    val updatedActive = mutableListOf<AlarmEvent>()
    val updatedHistory = current.alarmHistory.toMutableList()
    var nextExcursions = current.totalAlarmExcursions
    var nextSafety = current.safetyScore
    var idCounter = (updatedHistory.maxOfOrNull { it.id } ?: 0L) + 1L

    // Clear resolved alarms in history
    for (prev in current.activeAlarms) {
      if (prev.type !in triggeredTypes) {
        val idx = updatedHistory.indexOfFirst { it.id == prev.id }
        if (idx >= 0) {
          updatedHistory[idx] = updatedHistory[idx].copy(isActive = false, graceRemainingSec = 0f)
        }
      }
    }

    var tripCause: AlarmType? = null
    for (type in triggeredTypes) {
      val existing = previousByType[type]
      if (existing != null) {
        val remaining = max(0f, existing.graceRemainingSec - dtSeconds)
        val updated = existing.copy(graceRemainingSec = remaining)
        updatedActive.add(updated)
        val idx = updatedHistory.indexOfFirst { it.id == existing.id }
        if (idx >= 0) updatedHistory[idx] = updated
        if (remaining <= 0f && tripCause == null) {
          tripCause = type
        }
      } else {
        val newAlarm =
          AlarmEvent(
            id = idCounter++,
            type = type,
            severity = AlarmSeverity.CRITICAL,
            message = type.title,
            timestampSeconds = nextElapsedSec,
            isActive = true,
            graceRemainingSec = MissionUiState.ALARM_GRACE_SECONDS,
          )
        updatedActive.add(newAlarm)
        updatedHistory.add(0, newAlarm)
        nextExcursions += 1
        nextSafety = max(0, nextSafety - 12)
      }
    }

    // 6. Efficiency metric rewards steady progression & penalizes idle/erratic stalling.
    val idealDurationSec = 40f
    val timePenalty = max(0, ((nextElapsedSec - idealDurationSec) * 0.45f).toInt())
    val valveJitterPenalty = max(0, (current.valveAdjustmentCount - 16) * 2)
    val nextEfficiency = (100 - timePenalty - valveJitterPenalty).coerceIn(35, 100)

    // 7. Determine ESD Trip or Safe Completion.
    if (tripCause != null) {
      val finalSafety = max(0, nextSafety - 30)
      return current.copy(
        status = MissionStatus.TRIPPED,
        elapsedSeconds = nextElapsedSec,
        elapsedMillis = nextMillis,
        pumpOn = false,
        valvePercent = 0f,
        crudeFlowM3h = 0f,
        hotFluidFlowPct = 0f,
        crudeOutletTempC = nextTemp,
        tempRisePerStepC = smoothedRatePerStep,
        shellPressureBar = nextPressure,
        activeAlarms = updatedActive,
        alarmHistory = updatedHistory,
        safetyScore = finalSafety,
        efficiencyScore = min(nextEfficiency, 50),
        tripCause = tripCause,
        showDebriefModal = true,
        totalAlarmExcursions = nextExcursions,
      )
    }

    val reachedTargetSafely =
      nextTemp >= MissionUiState.TARGET_CRUDE_TEMP_C &&
        current.pumpOn &&
        updatedActive.isEmpty() &&
        abs(smoothedRatePerStep) <= MissionUiState.MAX_TEMP_RISE_PER_STEP_C

    if (reachedTargetSafely) {
      return current.copy(
        status = MissionStatus.COMPLETED,
        elapsedSeconds = nextElapsedSec,
        elapsedMillis = nextMillis,
        crudeFlowM3h = cleanFlow,
        hotFluidFlowPct = nextHotFluidFlowPct,
        crudeOutletTempC = MissionUiState.TARGET_CRUDE_TEMP_C,
        tempRisePerStepC = smoothedRatePerStep,
        shellPressureBar = nextPressure,
        activeAlarms = emptyList(),
        alarmHistory = updatedHistory,
        safetyScore = nextSafety,
        efficiencyScore = nextEfficiency,
        showDebriefModal = true,
        totalAlarmExcursions = nextExcursions,
      )
    }

    return current.copy(
      elapsedSeconds = nextElapsedSec,
      elapsedMillis = nextMillis,
      crudeFlowM3h = cleanFlow,
      hotFluidFlowPct = nextHotFluidFlowPct,
      crudeOutletTempC = nextTemp,
      tempRisePerStepC = smoothedRatePerStep,
      shellPressureBar = nextPressure,
      activeAlarms = updatedActive,
      alarmHistory = updatedHistory,
      safetyScore = nextSafety,
      efficiencyScore = nextEfficiency,
      totalAlarmExcursions = nextExcursions,
    )
  }
}
