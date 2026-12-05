package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AlarmEvent
import com.example.model.AlarmType
import com.example.model.MissionStatus
import com.example.model.MissionUiState
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.AlarmRedDim
import com.example.ui.theme.ColdCrudeCyan
import com.example.ui.theme.HotFluidOrange
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.InstrumentWell
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SafeGreenDim
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.SteelBorderBright
import com.example.ui.theme.SteelPanel
import com.example.ui.theme.SteelPanelElevated
import com.example.ui.theme.SteelVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OperatorHmiPanel(
  uiState: MissionUiState,
  onStartMission: () -> Unit,
  onResetMission: () -> Unit,
  onTogglePump: () -> Unit,
  onValveChange: (Float) -> Unit,
  onValveNudge: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val controlsEnabled = uiState.status == MissionStatus.RUNNING

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Mission Start / Reset Bar (large glove-friendly touch targets)
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = SteelPanel,
      border = BorderStroke(1.dp, SteelBorder),
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.section_hmi_panel),
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary,
          )
          Text(
            text = formatElapsedTime(uiState.elapsedSeconds),
            style = MaterialTheme.typography.titleSmall,
            color = IndustrialAmber,
            modifier = Modifier.testTag("mission_timer_text"),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              onStartMission()
            },
            enabled = uiState.status == MissionStatus.IDLE,
            modifier = Modifier.weight(1.3f).height(54.dp).testTag("start_mission_button"),
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = SafeGreen,
                contentColor = SteelVoid,
                disabledContainerColor = InstrumentWell,
                disabledContentColor = TextMuted,
              ),
          ) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.btn_start_mission),
              style = MaterialTheme.typography.labelLarge,
            )
          }

          OutlinedButton(
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              onResetMission()
            },
            modifier = Modifier.weight(1f).height(54.dp).testTag("reset_mission_button"),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.5.dp, SteelBorderBright),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.btn_reset),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }

    // 2. Live Gauges Row (Crude Outlet Temp & Shell Pressure)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutletTempGauge(
        tempC = uiState.crudeOutletTempC,
        tempRisePerStepC = uiState.tempRisePerStepC,
        isAlarmActive = uiState.activeAlarms.any { it.type == AlarmType.THERMAL_SHOCK },
        modifier = Modifier.weight(1f),
      )
      ShellPressureGauge(
        pressureBar = uiState.shellPressureBar,
        isAlarmActive = uiState.activeAlarms.any { it.type == AlarmType.OVERPRESSURE },
        modifier = Modifier.weight(1f),
      )
    }

    // 3. Live Flow Telemetry Strip
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = SteelPanel,
      border = BorderStroke(1.dp, SteelBorder),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        FlowMetricCell(
          label = stringResource(R.string.label_crude_flow),
          value = "${"%.1f".format(uiState.crudeFlowM3h)} m³/h",
          accentColor = if (uiState.crudeFlowM3h > 10f) ColdCrudeCyan else TextMuted,
          modifier = Modifier.weight(1f),
        )
        FlowMetricCell(
          label = "HOT FLUID FLOW",
          value = "${uiState.hotFluidFlowPct.toInt()} %",
          accentColor = if (uiState.hotFluidFlowPct > 2f) HotFluidOrange else TextMuted,
          modifier = Modifier.weight(1f),
        )
        FlowMetricCell(
          label = "HEATING PROGRESS",
          value = "${computeHeatingProgressPct(uiState.crudeOutletTempC)}%",
          accentColor =
            if (uiState.crudeOutletTempC >= MissionUiState.TARGET_CRUDE_TEMP_C) SafeGreen
            else IndustrialAmber,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // 4. Glove-Friendly Operator Controls (Pump ON/OFF + Valve 0-100%)
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = SteelPanel,
      border = BorderStroke(1.dp, SteelBorder),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Charge Pump P-101 Toggle
        val pumpBg by
          animateColorAsState(
            targetValue =
              when {
                !controlsEnabled -> InstrumentWell
                uiState.pumpOn -> SafeGreenDim
                else -> SteelPanelElevated
              },
            label = "pump_bg",
          )
        val pumpBorder =
          when {
            uiState.activeAlarms.any { it.type == AlarmType.DRY_RUN } -> AlarmRed
            uiState.pumpOn -> SafeGreen
            else -> SteelBorderBright
          }

        Button(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onTogglePump()
          },
          enabled = controlsEnabled,
          modifier = Modifier.fillMaxWidth().height(58.dp).testTag("pump_toggle_button"),
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.5.dp, pumpBorder),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = pumpBg,
              contentColor = TextPrimary,
              disabledContainerColor = InstrumentWell,
              disabledContentColor = TextMuted,
            ),
        ) {
          Box(
            modifier =
              Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(if (uiState.pumpOn) SafeGreen else TextMuted),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Icon(
            imageVector = Icons.Filled.PowerSettingsNew,
            contentDescription = null,
            tint = if (uiState.pumpOn) SafeGreen else TextSecondary,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text =
              if (uiState.pumpOn) stringResource(R.string.btn_pump_on)
              else stringResource(R.string.btn_pump_off),
            style = MaterialTheme.typography.titleMedium,
            color = if (controlsEnabled) TextPrimary else TextMuted,
          )
        }

        // Hot Fluid Control Valve FCV-101 Slider + ±5% Glove Buttons
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.label_hot_fluid_valve),
              style = MaterialTheme.typography.titleMedium,
              color = TextSecondary,
            )
            Text(
              text = "${uiState.valvePercent.toInt()}%",
              style = MaterialTheme.typography.headlineSmall,
              color = if (uiState.valvePercent > 0f) HotFluidOrange else TextMuted,
              modifier = Modifier.testTag("valve_percent_text"),
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Slider(
            value = uiState.valvePercent,
            onValueChange = onValveChange,
            enabled = controlsEnabled,
            valueRange = 0f..100f,
            modifier = Modifier.fillMaxWidth().testTag("valve_slider"),
            colors =
              SliderDefaults.colors(
                thumbColor = if (controlsEnabled) HotFluidOrange else TextMuted,
                activeTrackColor = HotFluidOrange,
                inactiveTrackColor = InstrumentWell,
                disabledThumbColor = TextMuted,
                disabledActiveTrackColor = SteelBorderBright,
              ),
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onValveNudge(-5f)
              },
              enabled = controlsEnabled && uiState.valvePercent > 0f,
              modifier = Modifier.weight(1f).height(50.dp).testTag("valve_minus_5_button"),
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, SteelBorderBright),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            ) {
              Text(text = "-5% CLOSE", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onValveNudge(5f)
              },
              enabled = controlsEnabled && uiState.valvePercent < 100f,
              modifier = Modifier.weight(1f).height(50.dp).testTag("valve_plus_5_button"),
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, HotFluidOrange.copy(alpha = 0.65f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = HotFluidOrange),
            ) {
              Text(text = "+5% OPEN", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }

    // 5. DCS Alarm Annunciator Panel
    AlarmAnnunciatorPanel(
      activeAlarms = uiState.activeAlarms,
      alarmHistory = uiState.alarmHistory,
    )

    // 6. Performance Score Panel (Safety, Efficiency, Time Taken)
    ScoreSummaryPanel(uiState = uiState)
  }
}

@Composable
private fun FlowMetricCell(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = TextMuted,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      color = accentColor,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun AlarmAnnunciatorPanel(
  activeAlarms: List<AlarmEvent>,
  alarmHistory: List<AlarmEvent>,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("alarm_panel"),
    shape = RoundedCornerShape(10.dp),
    color = SteelPanel,
    border = BorderStroke(1.dp, if (activeAlarms.isNotEmpty()) AlarmRed else SteelBorder),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.section_alarms),
          style = MaterialTheme.typography.titleMedium,
          color = if (activeAlarms.isNotEmpty()) AlarmRed else TextSecondary,
        )
        Text(
          text = if (activeAlarms.isEmpty()) "0 ACTIVE" else "${activeAlarms.size} ACTIVE",
          style = MaterialTheme.typography.labelMedium,
          color = if (activeAlarms.isEmpty()) SafeGreen else AlarmRed,
        )
      }

      if (activeAlarms.isEmpty() && alarmHistory.isEmpty()) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(6.dp))
              .background(InstrumentWell)
              .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = "Alarms Clear",
            tint = SafeGreen,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = stringResource(R.string.alarm_clear_title),
              style = MaterialTheme.typography.labelLarge,
              color = SafeGreen,
            )
            Text(
              text = stringResource(R.string.alarm_clear_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
            )
          }
        }
      } else {
        for (alarm in activeAlarms) {
          ActiveAlarmCard(alarm = alarm)
        }
        val cleared = alarmHistory.filter { !it.isActive }.take(3)
        for (past in cleared) {
          ClearedAlarmRow(alarm = past)
        }
      }
    }
  }
}

@Composable
private fun ActiveAlarmCard(alarm: AlarmEvent) {
  val graceRatio = (alarm.graceRemainingSec / MissionUiState.ALARM_GRACE_SECONDS).coerceIn(0f, 1f)
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(AlarmRedDim)
        .border(1.dp, AlarmRed, RoundedCornerShape(6.dp))
        .padding(10.dp)
        .testTag("active_alarm_${alarm.type.name}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Icon(
          imageVector = Icons.Filled.Warning,
          contentDescription = alarm.message,
          tint = AlarmRed,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = alarm.message.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
          Text(
            text = alarm.type.tag,
            style = MaterialTheme.typography.labelSmall,
            color = IndustrialAmber,
          )
        }
      }
      Text(
        text = "ESD ${"%.1f".format(alarm.graceRemainingSec)}s",
        style = MaterialTheme.typography.labelMedium,
        color = AlarmRed,
        fontWeight = FontWeight.Bold,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    LinearProgressIndicator(
      progress = { graceRatio },
      modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
      color = AlarmRed,
      trackColor = SteelVoid,
    )
  }
}

@Composable
private fun ClearedAlarmRow(alarm: AlarmEvent) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(InstrumentWell)
        .padding(horizontal = 10.dp, vertical = 7.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "${formatElapsedTime(alarm.timestampSeconds)} · ${alarm.message}",
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
    )
    Text(
      text = "CLEARED",
      style = MaterialTheme.typography.labelSmall,
      color = SafeGreen,
    )
  }
}

@Composable
fun ScoreSummaryPanel(uiState: MissionUiState, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("score_panel"),
    shape = RoundedCornerShape(10.dp),
    color = SteelPanel,
    border = BorderStroke(1.dp, SteelBorder),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = stringResource(R.string.section_score),
        style = MaterialTheme.typography.titleMedium,
        color = TextSecondary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ScoreTile(
          label = stringResource(R.string.label_safety),
          value = "${uiState.safetyScore}%",
          color =
            when {
              uiState.safetyScore >= 85 -> SafeGreen
              uiState.safetyScore >= 60 -> IndustrialAmber
              else -> AlarmRed
            },
          modifier = Modifier.weight(1f),
        )
        ScoreTile(
          label = stringResource(R.string.label_efficiency),
          value = "${uiState.efficiencyScore}%",
          color =
            when {
              uiState.efficiencyScore >= 85 -> ColdCrudeCyan
              uiState.efficiencyScore >= 60 -> IndustrialAmber
              else -> AlarmRed
            },
          modifier = Modifier.weight(1f),
        )
        ScoreTile(
          label = stringResource(R.string.label_time_taken),
          value = formatElapsedTime(uiState.elapsedSeconds),
          color = TextPrimary,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ScoreTile(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(6.dp))
        .background(InstrumentWell)
        .border(1.dp, SteelBorder, RoundedCornerShape(6.dp))
        .padding(vertical = 10.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = TextMuted,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      color = color,
    )
  }
}

fun formatElapsedTime(seconds: Int): String {
  val mins = seconds / 60
  val secs = seconds % 60
  return "%02d:%02d".format(mins, secs)
}

private fun computeHeatingProgressPct(tempC: Float): Int {
  val pct =
    ((tempC - MissionUiState.INITIAL_CRUDE_TEMP_C) /
        (MissionUiState.TARGET_CRUDE_TEMP_C - MissionUiState.INITIAL_CRUDE_TEMP_C)) * 100f
  return pct.toInt().coerceIn(0, 100)
}
