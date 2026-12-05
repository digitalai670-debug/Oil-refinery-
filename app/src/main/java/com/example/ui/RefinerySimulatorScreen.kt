package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.MissionStatus
import com.example.model.MissionUiState
import com.example.ui.components.MissionDebriefDialog
import com.example.ui.components.OperatorHmiPanel
import com.example.ui.components.PlantDiagramCard
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.ColdCrudeCyan
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.InstrumentWell
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SteelBackground
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.SteelPanel
import com.example.ui.theme.SteelVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PreheatingMissionViewModel

@Composable
fun RefinerySimulatorScreen(
  viewModel: PreheatingMissionViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    containerColor = SteelBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Mission Header & SOP Toggle
        MissionHeaderCard(
          uiState = uiState,
          onToggleSopHints = viewModel::toggleSopHints,
        )

        // SECTION 1 (TOP): 2D Plant P&ID View
        PlantDiagramCard(uiState = uiState)

        // SECTION 2 (BOTTOM): Operator HMI Console & Alarms
        OperatorHmiPanel(
          uiState = uiState,
          onStartMission = viewModel::startMission,
          onResetMission = viewModel::resetMission,
          onTogglePump = viewModel::togglePump,
          onValveChange = viewModel::setValvePercent,
          onValveNudge = viewModel::nudgeValve,
        )

        Spacer(modifier = Modifier.height(8.dp))
      }
    }

    MissionDebriefDialog(
      uiState = uiState,
      onResetAndRetry = viewModel::resetMission,
      onDismiss = viewModel::dismissDebriefModal,
    )
  }
}

@Composable
private fun MissionHeaderCard(
  uiState: MissionUiState,
  onToggleSopHints: () -> Unit,
) {
  val (statusLabel, statusColor) =
    when (uiState.status) {
      MissionStatus.IDLE -> stringResource(R.string.status_idle) to TextSecondary
      MissionStatus.RUNNING -> stringResource(R.string.status_running) to SafeGreen
      MissionStatus.COMPLETED -> stringResource(R.string.status_completed) to ColdCrudeCyan
      MissionStatus.TRIPPED -> stringResource(R.string.status_tripped) to AlarmRed
    }

  Surface(
    modifier = Modifier.fillMaxWidth(),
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
          text = stringResource(R.string.mission_badge),
          style = MaterialTheme.typography.labelMedium,
          color = IndustrialAmber,
        )
        Row(
          modifier =
            Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(InstrumentWell)
              .border(1.dp, statusColor.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(statusColor))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = stringResource(R.string.mission_title),
        style = MaterialTheme.typography.headlineSmall,
        color = TextPrimary,
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = stringResource(R.string.mission_brief),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )

      Spacer(modifier = Modifier.height(8.dp))

      // SOP Hint Toggle Row (48dp+ touch target)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .background(InstrumentWell)
            .clickable(onClick = onToggleSopHints)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("sop_toggle_row"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.MenuBook,
            contentDescription = null,
            tint = if (uiState.showSopHints) ColdCrudeCyan else TextMuted,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.sop_toggle_label),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
        }
        Switch(
          checked = uiState.showSopHints,
          onCheckedChange = { onToggleSopHints() },
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = SteelVoid,
              checkedTrackColor = ColdCrudeCyan,
              uncheckedThumbColor = TextSecondary,
              uncheckedTrackColor = SteelBackground,
            ),
        )
      }
    }
  }
}
