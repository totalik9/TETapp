package bg.tet.elektrotehnika.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstallationsEngineTest {

    @Test
    fun boilerRespectsThermostatHysteresisAndRcdTrip() {
        val offByHysteresis = RealWorldInstallationsEngine.simulateBoiler(
            powerKw = 2.0,
            currentTempC = 58.5,
            targetTempC = 60.0,
            cableLengthM = 12.0,
            earthLeakageFault = false,
            thermostatActive = false
        )
        assertFalse(offByHysteresis.heatingActive)
        assertEquals(0.0, offByHysteresis.currentAmp, 1e-6)

        val rcdTrip = RealWorldInstallationsEngine.simulateBoiler(
            powerKw = 2.0,
            currentTempC = 30.0,
            targetTempC = 60.0,
            cableLengthM = 12.0,
            earthLeakageFault = true,
            thermostatActive = true
        )
        assertTrue(rcdTrip.rcdTripped)
        assertFalse(rcdTrip.heatingActive)
        assertEquals(0.0, rcdTrip.currentAmp, 1e-6)
    }

    @Test
    fun boilerUpgradesCableTo4mmOnLongRun() {
        val res = RealWorldInstallationsEngine.simulateBoiler(
            powerKw = 3.0,
            currentTempC = 30.0,
            targetTempC = 60.0,
            cableLengthM = 40.0,
            earthLeakageFault = false
        )
        assertEquals(4.0, res.recommendedCableMm2, 1e-6)
        assertTrue(res.recommendedMcb.contains("25"))
    }

    @Test
    fun ovenTrippedBreakerReportsZeroCableLoss() {
        val tripped = RealWorldInstallationsEngine.simulateElectricOven(
            isThreePhase = false,
            ovenOn = true,
            hob1On = true,
            hob2On = true,
            hob3On = true,
            selectedCableMm2 = 2.5
        )
        assertTrue(tripped.breakerTripped)
        assertEquals(0.0, tripped.cableLossWatt, 1e-6)

        val threePhase = RealWorldInstallationsEngine.simulateElectricOven(
            isThreePhase = true,
            ovenOn = true,
            hob1On = true,
            hob2On = true,
            hob3On = true,
            selectedCableMm2 = 2.5
        )
        assertFalse(threePhase.breakerTripped)
        assertTrue(threePhase.cableLossWatt > 0.0)
        assertTrue(threePhase.maxPhaseCurrentAmp < 16.0)
    }

    @Test
    fun solarBatteryOffGridBmsCutoffWorks() {
        val cutoff = RealWorldInstallationsEngine.simulateSolarBattery(
            sunshinePercent = 0.0,
            homeLoadKw = 1.5,
            batterySocPct = 15.0,
            gridAvailable = false
        )
        assertTrue(cutoff.isBackupPowerLost)
        assertEquals(0.0, cutoff.homeCurrentAc, 1e-6)

        val charging = RealWorldInstallationsEngine.simulateSolarBattery(
            sunshinePercent = 100.0,
            homeLoadKw = 1.5,
            batterySocPct = 50.0,
            gridAvailable = true
        )
        assertEquals(BatteryFlowState.CHARGING, charging.batteryFlow)
        assertTrue(charging.batteryPowerKw > 0.0)
    }
}
