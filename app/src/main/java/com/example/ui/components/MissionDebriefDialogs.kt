package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.AlarmType
import com.example.model.MissionStatus
import com.example.model.MissionUiState
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.AlarmRedDim
import com.example.ui.theme.ColdCrudeCyan
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.InstrumentWell
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SafeGreenDim
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.SteelBorderBright
import com.example.ui.theme.SteelPanel
import com.example.ui.theme.SteelVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MissionDebriefDialog(
  uiState: MissionUiState,
  onResetAndRetry: () -> Unit,
  onDismiss: () -> Unit,
) {
  if (!uiState.showDebriefModal) return

  val isSuccess = uiState.status == MissionStatus.COMPLETED
  val tripCause = uiState.tripCause ?: AlarmType.THERMAL_SHOCK

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      modifier =
        Modifier
          .fillMaxWidth()
          .testTag(if (isSuccess) "success_debrief_dialog" else "failure_debrief_dialog"),
      shape = RoundedCornerShape(12.dp),
      color = SteelPanel,
      border = BorderStroke(1.5.dp, if (isSuccess) SafeGreen else AlarmRed),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header badge
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = if (isSuccess) Icons.Filled.CheckCircle else Icons.Filled.Error,
            contentDescription = null,
            tint = if (isSuccess) SafeGreen else AlarmRed,
            modifier = Modifier.size(28.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text =
              if (isSuccess) stringResource(R.string.success_title)
              else stringResource(R.string.failure_title),
            style = MaterialTheme.typography.headlineSmall,
            color = if (isSuccess) SafeGreen else AlarmRed,
          )
        }

        if (isSuccess) {
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SafeGreenDim.copy(alpha = 0.55f))
                .border(1.dp, SafeGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(12.dp),
          ) {
            Text(
              text = stringResource(R.string.success_why_heading),
              style = MaterialTheme.typography.titleMedium,
              color = SafeGreen,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.success_why_body),
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
            )
          }
        } else {
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(AlarmRedDim)
                .border(1.dp, AlarmRed.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "${tripCause.title.uppercase()} · ${tripCause.tag}",
              style = MaterialTheme.typography.labelLarge,
              color = IndustrialAmber,
            )
            Column {
              Text(
                text = stringResource(R.string.failure_mistake_heading),
                style = MaterialTheme.typography.titleMedium,
                color = AlarmRed,
              )
              Text(
                text = tripCause.mistakeLesson,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
              )
            }
            Column {
              Text(
                text = stringResource(R.string.failure_consequence_heading),
                style = MaterialTheme.typography.titleMedium,
                color = IndustrialAmber,
              )
              Text(
                text = tripCause.refineryConsequence,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
          }
        }

        // Score Summary Strip inside modal
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(InstrumentWell)
              .padding(10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          ModalScoreItem("SAFETY", "${uiState.safetyScore}%", if (isSuccess) SafeGreen else AlarmRed)
          ModalScoreItem("EFFICIENCY", "${uiState.efficiencyScore}%", ColdCrudeCyan)
          ModalScoreItem("TIME", formatElapsedTime(uiState.elapsedSeconds), TextPrimary)
        }

        // Action Buttons (glove-friendly height)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).height(48.dp).testTag("debrief_close_button"),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, SteelBorderBright),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
          ) {
            Text(text = stringResource(R.string.btn_close), style = MaterialTheme.typography.labelLarge)
          }

          Button(
            onClick = onResetAndRetry,
            modifier = Modifier.weight(1.2f).height(48.dp).testTag("debrief_retry_button"),
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = if (isSuccess) SafeGreen else IndustrialAmber,
                contentColor = SteelVoid,
              ),
          ) {
            Text(
              text = stringResource(R.string.btn_retry_mission),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ModalScoreItem(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    Spacer(modifier = Modifier.height(2.dp))
    Text(text = value, style = MaterialTheme.typography.titleMedium, color = color)
  }
}
