package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MissionUiState
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.ColdCrudeCyan
import com.example.ui.theme.HotFluidOrange
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.InstrumentWell
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.SteelBorderBright
import com.example.ui.theme.SteelPanelElevated
import com.example.ui.theme.SteelVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OutletTempGauge(
  tempC: Float,
  tempRisePerStepC: Float,
  isAlarmActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val minVal = 20f
  val maxVal = 160f
  val normalized = ((tempC - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
  val animatedFraction by
    animateFloatAsState(
      targetValue = normalized,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "temp_needle",
    )

  val valueColor =
    when {
      isAlarmActive -> AlarmRed
      tempC >= MissionUiState.TARGET_CRUDE_TEMP_C - 2f && tempC <= 130f -> SafeGreen
      tempC > 130f -> HotFluidOrange
      tempC >= 70f -> IndustrialAmber
      else -> ColdCrudeCyan
    }

  val rateColor =
    when {
      tempRisePerStepC > MissionUiState.MAX_TEMP_RISE_PER_STEP_C -> AlarmRed
      tempRisePerStepC > 10f -> IndustrialAmber
      else -> TextSecondary
    }

  Surface(
    modifier = modifier.testTag("temp_gauge_card"),
    shape = RoundedCornerShape(8.dp),
    color = SteelPanelElevated,
    border = BorderStroke(1.dp, if (isAlarmActive) AlarmRed else SteelBorder),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.label_crude_temp),
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
      )
      Spacer(modifier = Modifier.height(6.dp))

      Box(
        modifier = Modifier.size(124.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(116.dp)) {
          val startAngle = 140f
          val sweepTotal = 260f
          val strokeWidth = 10.dp.toPx()
          val arcDiameter = size.minDimension - strokeWidth
          val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
          val arcSize = Size(arcDiameter, arcDiameter)

          // Background track
          drawArc(
            color = InstrumentWell,
            startAngle = startAngle,
            sweepAngle = sweepTotal,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )

          // Target 118-128C safe band highlight
          val targetStartFrac = (116f - minVal) / (maxVal - minVal)
          val targetSpanFrac = 14f / (maxVal - minVal)
          drawArc(
            color = SafeGreen.copy(alpha = 0.45f),
            startAngle = startAngle + sweepTotal * targetStartFrac,
            sweepAngle = sweepTotal * targetSpanFrac,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
          )

          // Active value arc
          drawArc(
            color = valueColor,
            startAngle = startAngle,
            sweepAngle = sweepTotal * animatedFraction,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )

          // Scale ticks & dial needle
          drawDialTicksAndNeedle(
            startAngleDeg = startAngle,
            sweepDeg = sweepTotal,
            fraction = animatedFraction,
            needleColor = valueColor,
            tickCount = 7,
          )
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(top = 42.dp),
        ) {
          Text(
            text = "${"%.1f".format(tempC)}°C",
            style = MaterialTheme.typography.headlineSmall,
            color = valueColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = stringResource(R.string.label_target_temp),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(SteelVoid)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.label_temp_rate),
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
        )
        Text(
          text = "${if (tempRisePerStepC >= 0) "+" else ""}${"%.1f".format(tempRisePerStepC)}°C/s",
          style = MaterialTheme.typography.labelMedium,
          color = rateColor,
        )
      }
    }
  }
}

@Composable
fun ShellPressureGauge(
  pressureBar: Float,
  isAlarmActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val minVal = 0f
  val maxVal = 15f
  val normalized = ((pressureBar - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
  val animatedFraction by
    animateFloatAsState(
      targetValue = normalized,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "pressure_needle",
    )

  val valueColor =
    when {
      isAlarmActive || pressureBar > MissionUiState.SAFE_PRESSURE_LIMIT_BAR -> AlarmRed
      pressureBar >= MissionUiState.WARNING_PRESSURE_BAR -> IndustrialAmber
      else -> SafeGreen
    }

  Surface(
    modifier = modifier.testTag("pressure_gauge_card"),
    shape = RoundedCornerShape(8.dp),
    color = SteelPanelElevated,
    border = BorderStroke(1.dp, if (isAlarmActive) AlarmRed else SteelBorder),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.label_shell_pressure),
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
      )
      Spacer(modifier = Modifier.height(6.dp))

      Box(
        modifier = Modifier.size(124.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(116.dp)) {
          val startAngle = 140f
          val sweepTotal = 260f
          val strokeWidth = 10.dp.toPx()
          val arcDiameter = size.minDimension - strokeWidth
          val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
          val arcSize = Size(arcDiameter, arcDiameter)

          // Background track
          drawArc(
            color = InstrumentWell,
            startAngle = startAngle,
            sweepAngle = sweepTotal,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )

          // Warning zone 10.5 - 12.0 bar
          val warnStart = MissionUiState.WARNING_PRESSURE_BAR / maxVal
          val warnSpan = (MissionUiState.SAFE_PRESSURE_LIMIT_BAR - MissionUiState.WARNING_PRESSURE_BAR) / maxVal
          drawArc(
            color = IndustrialAmber.copy(alpha = 0.5f),
            startAngle = startAngle + sweepTotal * warnStart,
            sweepAngle = sweepTotal * warnSpan,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
          )

          // Overpressure zone 12.0 - 15.0 bar
          val redStart = MissionUiState.SAFE_PRESSURE_LIMIT_BAR / maxVal
          val redSpan = (maxVal - MissionUiState.SAFE_PRESSURE_LIMIT_BAR) / maxVal
          drawArc(
            color = AlarmRed.copy(alpha = 0.55f),
            startAngle = startAngle + sweepTotal * redStart,
            sweepAngle = sweepTotal * redSpan,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
          )

          // Active value arc
          drawArc(
            color = valueColor,
            startAngle = startAngle,
            sweepAngle = sweepTotal * animatedFraction,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )

          drawDialTicksAndNeedle(
            startAngleDeg = startAngle,
            sweepDeg = sweepTotal,
            fraction = animatedFraction,
            needleColor = valueColor,
            tickCount = 5,
          )
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(top = 42.dp),
        ) {
          Text(
            text = "${"%.1f".format(pressureBar)} bar",
            style = MaterialTheme.typography.headlineSmall,
            color = valueColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "LIMIT 12.0 bar",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(SteelVoid)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "STATUS",
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
        )
        Text(
          text =
            when {
              pressureBar > MissionUiState.SAFE_PRESSURE_LIMIT_BAR -> "HI-HI TRIP"
              pressureBar >= MissionUiState.WARNING_PRESSURE_BAR -> "HIGH WARN"
              else -> "NORMAL"
            },
          style = MaterialTheme.typography.labelMedium,
          color = valueColor,
        )
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDialTicksAndNeedle(
  startAngleDeg: Float,
  sweepDeg: Float,
  fraction: Float,
  needleColor: Color,
  tickCount: Int,
) {
  val center = Offset(size.width / 2f, size.height / 2f)
  val outerR = size.minDimension / 2f - 13.dp.toPx()
  val innerR = outerR - 6.dp.toPx()

  for (i in 0..tickCount) {
    val angleRad = (startAngleDeg + sweepDeg * (i.toFloat() / tickCount)) * (PI / 180.0)
    val p1 = Offset(center.x + (innerR * cos(angleRad)).toFloat(), center.y + (innerR * sin(angleRad)).toFloat())
    val p2 = Offset(center.x + (outerR * cos(angleRad)).toFloat(), center.y + (outerR * sin(angleRad)).toFloat())
    drawLine(color = SteelBorderBright, start = p1, end = p2, strokeWidth = 1.5.dp.toPx())
  }

  val needleAngleRad = (startAngleDeg + sweepDeg * fraction) * (PI / 180.0)
  val needleLen = size.minDimension / 2f - 18.dp.toPx()
  val tip =
    Offset(
      center.x + (needleLen * cos(needleAngleRad)).toFloat(),
      center.y + (needleLen * sin(needleAngleRad)).toFloat(),
    )
  drawLine(
    color = needleColor,
    start = center,
    end = tip,
    strokeWidth = 2.6.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawCircle(color = TextPrimary, radius = 4.dp.toPx(), center = center)
}
