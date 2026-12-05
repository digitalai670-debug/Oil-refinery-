package com.example

import com.example.model.AlarmType
import com.example.model.HeatExchangerPhysics
import com.example.model.MissionStatus
import com.example.model.MissionUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeatExchangerPhysicsTest {

  @Test
  fun `opening valve with pump off triggers dry run alarm and eventually ESD trips`() {
    var state =
      MissionUiState(
        status = MissionStatus.RUNNING,
        pumpOn = false,
        valvePercent = 30f,
      )

    state = HeatExchangerPhysics.step(state, 0.25f)
    assertTrue(state.activeAlarms.any { it.type == AlarmType.DRY_RUN })
    assertEquals(MissionStatus.RUNNING, state.status)

    // Advance past 7.0s grace period without mitigation
    repeat(30) {
      if (state.status == MissionStatus.RUNNING) {
        state = HeatExchangerPhysics.step(state, 0.25f)
      }
    }
    assertEquals(MissionStatus.TRIPPED, state.status)
    assertEquals(AlarmType.DRY_RUN, state.tripCause)
    assertTrue(state.showDebriefModal)
  }

  @Test
  fun `slamming valve to 100 percent at cold start triggers thermal shock risk`() {
    var state =
      MissionUiState(
        status = MissionStatus.RUNNING,
        pumpOn = true,
        crudeFlowM3h = 120f,
        valvePercent = 100f,
      )

    // Step 1 second
    repeat(4) {
      state = HeatExchangerPhysics.step(state, 0.25f)
    }

    assertTrue(state.tempRisePerStepC > MissionUiState.MAX_TEMP_RISE_PER_STEP_C)
    assertTrue(state.activeAlarms.any { it.type == AlarmType.THERMAL_SHOCK })
  }

  @Test
  fun `gradual valve stepping reaches 120C safely without alarms`() {
    var state =
      MissionUiState(
        status = MissionStatus.RUNNING,
        pumpOn = true,
        valvePercent = 25f,
      )

    // Warm up at 25% for 8s
    repeat(32) {
      state = HeatExchangerPhysics.step(state, 0.25f)
    }
    assertTrue(state.activeAlarms.isEmpty())

    // Step to 45% for 8s
    state = state.copy(valvePercent = 45f)
    repeat(32) {
      state = HeatExchangerPhysics.step(state, 0.25f)
    }
    assertTrue(state.activeAlarms.isEmpty())

    // Step to 65% until 120C target reached
    state = state.copy(valvePercent = 65f)
    repeat(120) {
      if (state.status == MissionStatus.RUNNING) {
        state = HeatExchangerPhysics.step(state, 0.25f)
      }
    }

    assertEquals(MissionStatus.COMPLETED, state.status)
    assertEquals(100, state.safetyScore)
    assertTrue(state.showDebriefModal)
  }

  @Test
  fun `mitigating dry run alarm before grace timer expires clears alarm`() {
    var state =
      MissionUiState(
        status = MissionStatus.RUNNING,
        pumpOn = false,
        valvePercent = 25f,
      )

    state = HeatExchangerPhysics.step(state, 0.25f)
    assertTrue(state.activeAlarms.any { it.type == AlarmType.DRY_RUN })

    // Mitigate by starting pump
    state = state.copy(pumpOn = true)
    state = HeatExchangerPhysics.step(state, 0.25f)

    assertEquals(MissionStatus.RUNNING, state.status)
    assertTrue(state.activeAlarms.isEmpty())
    assertTrue(state.safetyScore < 100)
  }

  @Test
  fun `excessive hot fluid valve opening drives shell pressure over 12 bar alarm`() {
    var state =
      MissionUiState(
        status = MissionStatus.RUNNING,
        pumpOn = true,
        crudeFlowM3h = 120f,
        valvePercent = 98f,
        crudeOutletTempC = 80f,
        shellPressureBar = 10.0f,
      )

    repeat(20) {
      if (state.status == MissionStatus.RUNNING) {
        state = HeatExchangerPhysics.step(state, 0.25f)
      }
    }

    assertTrue(state.shellPressureBar > MissionUiState.SAFE_PRESSURE_LIMIT_BAR)
    assertTrue(state.activeAlarms.any { it.type == AlarmType.OVERPRESSURE })
  }
}
