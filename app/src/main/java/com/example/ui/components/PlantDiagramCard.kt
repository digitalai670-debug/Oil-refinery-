package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AlarmType
import com.example.model.MissionStatus
import com.example.model.MissionUiState
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ColdCrudeCyan
import com.example.ui.theme.HotFluidDeep
import com.example.ui.theme.HotFluidOrange
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.InstrumentWell
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PipeSteel
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.SteelBorderBright
import com.example.ui.theme.SteelPanel
import com.example.ui.theme.SteelVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VesselSteel

@Composable
fun PlantDiagramCard(
  uiState: MissionUiState,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pid_flow")
  val flowPhase by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 32f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 700, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "flow_phase",
    )
  val impellerAngle by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "impeller_angle",
    )
  val alarmPulse by
    infiniteTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 1.0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 450, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "alarm_pulse",
    )

  val textMeasurer = rememberTextMeasurer()

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(10.dp),
    color = SteelPanel,
    border = BorderStroke(1.dp, SteelBorder),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      // Section header row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.section_plant_pid),
          style = MaterialTheme.typography.titleMedium,
          color = TextSecondary,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LegendDot(color = ColdCrudeCyan, label = "CRUDE")
          LegendDot(color = HotFluidOrange, label = "HOT FLUID")
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Optional SOP Hint Banner
      AnimatedVisibility(
        visible = uiState.showSopHints,
        enter = expandVertically(),
        exit = shrinkVertically(),
      ) {
        SopGuidanceStrip(uiState = uiState, modifier = Modifier.padding(bottom = 10.dp))
      }

      // Main 2D P&ID Schematic Canvas
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(235.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SteelVoid)
            .border(1.dp, SteelBorderBright, RoundedCornerShape(8.dp))
            .testTag("plant_pid_canvas"),
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          drawBlueprintGrid()
          drawPlantPid(
            uiState = uiState,
            flowPhase = flowPhase,
            impellerAngle = impellerAngle,
            alarmPulse = alarmPulse,
            textMeasurer = textMeasurer,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Bottom schematic telemetry bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        EquipmentStatusChip(
          tag = "P-101",
          statusText = if (uiState.pumpOn) "RUN" else "STOP",
          isActive = uiState.pumpOn,
          isFault = uiState.activeAlarms.any { it.type == AlarmType.DRY_RUN },
        )
        EquipmentStatusChip(
          tag = "FCV-101",
          statusText = "${uiState.valvePercent.toInt()}% OPEN",
          isActive = uiState.valvePercent > 2f,
          isFault = false,
        )
        EquipmentStatusChip(
          tag = "E-101 OUT",
          statusText = "${"%.1f".format(uiState.crudeOutletTempC)}°C",
          isActive = uiState.crudeOutletTempC >= MissionUiState.TARGET_CRUDE_TEMP_C,
          isFault =
            uiState.activeAlarms.any {
              it.type == AlarmType.THERMAL_SHOCK || it.type == AlarmType.OVERPRESSURE
            },
        )
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = TextMuted,
    )
  }
}

@Composable
private fun EquipmentStatusChip(
  tag: String,
  statusText: String,
  isActive: Boolean,
  isFault: Boolean,
) {
  val accentColor =
    when {
      isFault -> AlarmRed
      isActive -> SafeGreen
      else -> TextMuted
    }
  Row(
    modifier =
      Modifier
        .clip(RoundedCornerShape(4.dp))
        .background(InstrumentWell)
        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
        .padding(horizontal = 8.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accentColor))
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = "$tag: $statusText",
      style = MaterialTheme.typography.labelSmall,
      color = TextPrimary,
    )
  }
}

@Composable
private fun SopGuidanceStrip(uiState: MissionUiState, modifier: Modifier = Modifier) {
  val activeStepText =
    when {
      uiState.status == MissionStatus.IDLE -> stringResource(R.string.sop_step_1)
      uiState.status == MissionStatus.TRIPPED ->
        "ESD tripped. Tap Reset, start Pump P-101 first, and step FCV-101 slowly."
      uiState.status == MissionStatus.COMPLETED ->
        "Target 120°C stabilized safely. Review your performance score below."
      !uiState.pumpOn -> stringResource(R.string.sop_step_1)
      uiState.valvePercent < 45f -> stringResource(R.string.sop_step_2)
      else -> stringResource(R.string.sop_step_3)
    }

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(Color(0xFF132235))
        .border(1.dp, ColdCrudeCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag("sop_hint_banner"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Outlined.Info,
      contentDescription = "SOP Guide",
      tint = ColdCrudeCyan,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = activeStepText,
      style = MaterialTheme.typography.bodyMedium,
      color = TextPrimary,
    )
  }
}

private fun DrawScope.drawBlueprintGrid() {
  val step = 20.dp.toPx()
  val gridColor = SteelBorder.copy(alpha = 0.25f)
  var x = step
  while (x < size.width) {
    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    x += step
  }
  var y = step
  while (y < size.height) {
    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    y += step
  }
}

private fun DrawScope.drawPlantPid(
  uiState: MissionUiState,
  flowPhase: Float,
  impellerAngle: Float,
  alarmPulse: Float,
  textMeasurer: TextMeasurer,
) {
  val w = size.width
  val h = size.height

  // Key schematic coordinates
  val crudeLineY = h * 0.62f
  val pumpCenter = Offset(w * 0.19f, crudeLineY)
  val pumpRadius = 18.dp.toPx()

  val exLeft = w * 0.36f
  val exRight = w * 0.67f
  val exTop = h * 0.46f
  val exBottom = h * 0.78f
  val exWidth = exRight - exLeft
  val exHeight = exBottom - exTop
  val exCenterX = (exLeft + exRight) / 2f

  val valveCenter = Offset(exCenterX, h * 0.20f)
  val colLeft = w * 0.80f
  val colRight = w * 0.93f
  val colTop = h * 0.20f
  val colBottom = h * 0.85f

  val heatFraction =
    ((uiState.crudeOutletTempC - MissionUiState.INITIAL_CRUDE_TEMP_C) /
        (MissionUiState.TARGET_CRUDE_TEMP_C - MissionUiState.INITIAL_CRUDE_TEMP_C))
      .coerceIn(0f, 1f)
  val outletCrudeColor = lerp(ColdCrudeCyan, HotFluidOrange, heatFraction)
  val isCrudeFlowing = uiState.crudeFlowM3h > 5f && uiState.status != MissionStatus.TRIPPED
  val isHotFlowing = uiState.valvePercent > 2f && uiState.status != MissionStatus.TRIPPED

  val dryRunFault = uiState.activeAlarms.any { it.type == AlarmType.DRY_RUN }
  val exchangerFault =
    uiState.activeAlarms.any {
      it.type == AlarmType.THERMAL_SHOCK || it.type == AlarmType.OVERPRESSURE
    }

  // 1. Cold Crude Inlet Pipe -> Pump P-101
  drawProcessPipe(
    start = Offset(w * 0.03f, crudeLineY),
    end = Offset(pumpCenter.x - pumpRadius, crudeLineY),
    fluidColor = ColdCrudeCyan,
    isFlowing = isCrudeFlowing,
    phase = flowPhase,
  )

  // 2. Pump P-101 -> Exchanger E-101 Tube Inlet
  drawProcessPipe(
    start = Offset(pumpCenter.x + pumpRadius, crudeLineY),
    end = Offset(exLeft, crudeLineY),
    fluidColor = ColdCrudeCyan,
    isFlowing = isCrudeFlowing,
    phase = flowPhase,
  )

  // 3. Hot Fluid Supply Pipe -> Control Valve FCV-101 -> Exchanger E-101 Shell Top
  val hotSupplyColor = if (isHotFlowing) HotFluidOrange else PipeSteel
  drawProcessPipe(
    start = Offset(w * 0.34f, valveCenter.y),
    end = Offset(valveCenter.x - 16.dp.toPx(), valveCenter.y),
    fluidColor = HotFluidOrange,
    isFlowing = isHotFlowing,
    phase = flowPhase,
  )
  drawProcessPipe(
    start = Offset(valveCenter.x + 16.dp.toPx(), valveCenter.y),
    end = Offset(exCenterX, valveCenter.y),
    fluidColor = hotSupplyColor,
    isFlowing = isHotFlowing,
    phase = flowPhase,
  )
  drawProcessPipe(
    start = Offset(exCenterX, valveCenter.y),
    end = Offset(exCenterX, exTop),
    fluidColor = hotSupplyColor,
    isFlowing = isHotFlowing,
    phase = flowPhase,
  )

  // 4. Hot Fluid Return Drain from Shell Bottom
  drawProcessPipe(
    start = Offset(exCenterX, exBottom),
    end = Offset(exCenterX, h * 0.90f),
    fluidColor = if (isHotFlowing) HotFluidDeep.copy(alpha = 0.85f) else PipeSteel,
    isFlowing = isHotFlowing,
    phase = flowPhase,
  )

  // 5. Heated Crude Outlet Pipe -> Distillation Column C-101
  drawProcessPipe(
    start = Offset(exRight, crudeLineY),
    end = Offset(colLeft, crudeLineY),
    fluidColor = outletCrudeColor,
    isFlowing = isCrudeFlowing,
    phase = flowPhase,
  )

  // 6. Draw Charge Pump P-101
  val pumpRingColor =
    when {
      dryRunFault -> AlarmRed.copy(alpha = alarmPulse)
      uiState.pumpOn -> SafeGreen
      else -> SteelBorderBright
    }
  drawCircle(color = InstrumentWell, radius = pumpRadius, center = pumpCenter)
  // Pump base pedestal
  drawLine(
    color = VesselSteel,
    start = Offset(pumpCenter.x - 14.dp.toPx(), pumpCenter.y + pumpRadius),
    end = Offset(pumpCenter.x + 14.dp.toPx(), pumpCenter.y + pumpRadius),
    strokeWidth = 3.dp.toPx(),
  )
  // Rotating impeller blades inside P-101
  val bladeRotation = if (uiState.pumpOn) impellerAngle else 0f
  rotate(degrees = bladeRotation, pivot = pumpCenter) {
    val bladeLen = pumpRadius * 0.65f
    val bladeColor = if (uiState.pumpOn) ColdCrudeCyan else TextMuted
    for (angle in listOf(0f, 60f, 120f)) {
      rotate(degrees = angle, pivot = pumpCenter) {
        drawLine(
          color = bladeColor,
          start = Offset(pumpCenter.x - bladeLen, pumpCenter.y),
          end = Offset(pumpCenter.x + bladeLen, pumpCenter.y),
          strokeWidth = 2.2.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
    }
  }
  drawCircle(
    color = pumpRingColor,
    radius = pumpRadius,
    center = pumpCenter,
    style = Stroke(width = 2.5.dp.toPx()),
  )

  // 7. Draw Control Valve FCV-101 (ISA Bowtie + Actuator)
  val vw = 13.dp.toPx()
  val vh = 9.dp.toPx()
  val valvePath =
    Path().apply {
      moveTo(valveCenter.x - vw, valveCenter.y - vh)
      lineTo(valveCenter.x + vw, valveCenter.y + vh)
      lineTo(valveCenter.x + vw, valveCenter.y - vh)
      lineTo(valveCenter.x - vw, valveCenter.y + vh)
      close()
    }
  drawPath(
    path = valvePath,
    color = if (isHotFlowing) HotFluidOrange.copy(alpha = 0.25f) else InstrumentWell,
  )
  drawPath(
    path = valvePath,
    color = if (isHotFlowing) HotFluidOrange else SteelBorderBright,
    style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round),
  )
  // Actuator stem and diaphragm dome
  drawLine(
    color = SteelBorderBright,
    start = valveCenter,
    end = Offset(valveCenter.x, valveCenter.y - 14.dp.toPx()),
    strokeWidth = 2.dp.toPx(),
  )
  drawArc(
    color = if (isHotFlowing) IndustrialAmber else VesselSteel,
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = true,
    topLeft = Offset(valveCenter.x - 10.dp.toPx(), valveCenter.y - 22.dp.toPx()),
    size = Size(20.dp.toPx(), 14.dp.toPx()),
  )

  // 8. Draw Shell-and-Tube Heat Exchanger E-101
  val shellBrush =
    Brush.verticalGradient(
      colors =
        listOf(
          if (isHotFlowing) HotFluidOrange.copy(alpha = 0.16f + 0.15f * (uiState.valvePercent / 100f))
          else InstrumentWell,
          InstrumentWell,
          lerp(ColdCrudeCyan, HotFluidOrange, heatFraction).copy(alpha = 0.16f),
        ),
      startY = exTop,
      endY = exBottom,
    )
  drawRoundRect(
    brush = shellBrush,
    topLeft = Offset(exLeft, exTop),
    size = Size(exWidth, exHeight),
    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
  )
  // Internal baffles
  for (frac in listOf(0.28f, 0.50f, 0.72f)) {
    val bx = exLeft + exWidth * frac
    val topGap = if (frac == 0.50f) exTop + 10.dp.toPx() else exTop + 3.dp.toPx()
    val botGap = if (frac == 0.50f) exBottom - 3.dp.toPx() else exBottom - 10.dp.toPx()
    drawLine(
      color = SteelBorderBright.copy(alpha = 0.7f),
      start = Offset(bx, topGap),
      end = Offset(bx, botGap),
      strokeWidth = 1.8.dp.toPx(),
    )
  }
  // Internal tube passes (color gradient from inlet cold cyan to outlet temp color)
  val tubeBrush = Brush.horizontalGradient(listOf(ColdCrudeCyan, outletCrudeColor), startX = exLeft, endX = exRight)
  for (rowOffset in listOf(-0.18f, 0f, 0.18f)) {
    val ty = crudeLineY + exHeight * rowOffset
    drawLine(
      brush = tubeBrush,
      start = Offset(exLeft + 4.dp.toPx(), ty),
      end = Offset(exRight - 4.dp.toPx(), ty),
      strokeWidth = 2.4.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
  // Exchanger shell outline
  val exchangerBorder =
    if (exchangerFault) AlarmRed.copy(alpha = alarmPulse) else SteelBorderBright
  drawRoundRect(
    color = exchangerBorder,
    topLeft = Offset(exLeft, exTop),
    size = Size(exWidth, exHeight),
    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
    style = Stroke(width = if (exchangerFault) 2.8.dp.toPx() else 2.dp.toPx()),
  )

  // 9. Draw Atmospheric Distillation Column C-101
  val colWidth = colRight - colLeft
  val colHeight = colBottom - colTop
  drawRoundRect(
    color = InstrumentWell,
    topLeft = Offset(colLeft, colTop),
    size = Size(colWidth, colHeight),
    cornerRadius = CornerRadius(colWidth / 2f, colWidth / 2f),
  )
  // Internal distillation trays
  for (i in 1..6) {
    val trayY = colTop + colHeight * (i / 7f)
    val leftInset = if (i % 2 == 0) 3.dp.toPx() else 8.dp.toPx()
    val rightInset = if (i % 2 == 0) 8.dp.toPx() else 3.dp.toPx()
    drawLine(
      color = SteelBorderBright,
      start = Offset(colLeft + leftInset, trayY),
      end = Offset(colRight - rightInset, trayY),
      strokeWidth = 1.5.dp.toPx(),
    )
  }
  drawRoundRect(
    color = if (uiState.crudeOutletTempC >= 120f) SafeGreen else SteelBorderBright,
    topLeft = Offset(colLeft, colTop),
    size = Size(colWidth, colHeight),
    cornerRadius = CornerRadius(colWidth / 2f, colWidth / 2f),
    style = Stroke(width = 2.dp.toPx()),
  )

  // 10. Crisp Engineering Tag Callouts
  val tagStyle =
    TextStyle(
      fontFamily = BarlowCondensedFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = TextPrimary,
    )
  val monoStyle =
    TextStyle(
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 10.sp,
      color = TextSecondary,
    )

  drawTagText(textMeasurer, "CRUDE 30°C", Offset(w * 0.02f, crudeLineY - 22.dp.toPx()), monoStyle.copy(color = ColdCrudeCyan))
  drawTagText(textMeasurer, "P-101", Offset(pumpCenter.x - 16.dp.toPx(), pumpCenter.y + pumpRadius + 6.dp.toPx()), tagStyle)
  drawTagText(textMeasurer, "HOT FLUID", Offset(w * 0.25f, valveCenter.y - 18.dp.toPx()), monoStyle.copy(color = HotFluidOrange))
  drawTagText(
    textMeasurer,
    "FCV-101 (${uiState.valvePercent.toInt()}%)",
    Offset(valveCenter.x + 18.dp.toPx(), valveCenter.y - 20.dp.toPx()),
    tagStyle,
  )
  drawTagText(
    textMeasurer,
    "E-101 SHELL & TUBE",
    Offset(exLeft + 8.dp.toPx(), exTop - 18.dp.toPx()),
    tagStyle,
  )
  drawTagText(
    textMeasurer,
    "${"%.1f".format(uiState.crudeOutletTempC)}°C",
    Offset(exRight + 4.dp.toPx(), crudeLineY - 20.dp.toPx()),
    monoStyle.copy(color = outletCrudeColor, fontWeight = FontWeight.Bold),
  )
  drawTagText(
    textMeasurer,
    "C-101",
    Offset(colLeft + colWidth * 0.18f, colTop - 18.dp.toPx()),
    tagStyle,
  )
}

private fun DrawScope.drawProcessPipe(
  start: Offset,
  end: Offset,
  fluidColor: Color,
  isFlowing: Boolean,
  phase: Float,
) {
  // Outer steel pipe casing
  drawLine(
    color = SteelBorder,
    start = start,
    end = end,
    strokeWidth = 7.dp.toPx(),
    cap = StrokeCap.Round,
  )
  // Inner fluid stream
  drawLine(
    color = if (isFlowing) fluidColor.copy(alpha = 0.8f) else PipeSteel.copy(alpha = 0.45f),
    start = start,
    end = end,
    strokeWidth = 3.2.dp.toPx(),
    cap = StrokeCap.Round,
  )
  // Animated flow dashes when active
  if (isFlowing) {
    drawLine(
      color = Color.White.copy(alpha = 0.72f),
      start = start,
      end = end,
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 22f), phase = -phase),
    )
  }
}

private fun DrawScope.drawTagText(
  textMeasurer: TextMeasurer,
  text: String,
  topLeft: Offset,
  style: TextStyle,
) {
  val result = textMeasurer.measure(text = text, style = style)
  val clampedX = topLeft.x.coerceIn(4f, (size.width - result.size.width - 4f).coerceAtLeast(4f))
  val clampedY = topLeft.y.coerceIn(4f, (size.height - result.size.height - 4f).coerceAtLeast(4f))
  drawText(textLayoutResult = result, topLeft = Offset(clampedX, clampedY))
}
