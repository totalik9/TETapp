package bg.tet.elektrotehnika.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class RealSystemSchemasEngineTest {

    @Test
    fun apartmentRcd2SelectivityKeepsLightingAndKitchenOn() {
        val enabled = setOf(
            ApartmentBranch.LIGHTING,
            ApartmentBranch.KITCHEN_SOCKETS,
            ApartmentBranch.BOILER,
            ApartmentBranch.WASHER_BATH
        )
        val res = RealSystemSchemasEngine.simulateApartment(
            enabledBranches = enabled,
            mainBreakerAmp = 40,
            bathroomLeakageFault = true
        )
        assertTrue(res.wetRcdTripped)
        assertFalse(res.mainBreakerTripped)
        assertTrue(ApartmentBranch.LIGHTING in res.activeBranches)
        assertTrue(ApartmentBranch.KITCHEN_SOCKETS in res.activeBranches)
        assertFalse(ApartmentBranch.BOILER in res.activeBranches)
        assertFalse(ApartmentBranch.WASHER_BATH in res.activeBranches)
        assertEquals(0.0, res.branchCurrentsA[ApartmentBranch.BOILER] ?: -1.0, 1e-6)
    }

    @Test
    fun apartmentOverloadTripsMainBreakerAndZeroesLiveCurrent() {
        val allOn = ApartmentBranch.entries.toSet()
        val res = RealSystemSchemasEngine.simulateApartment(
            enabledBranches = allOn,
            mainBreakerAmp = 32,
            bathroomLeakageFault = false
        )
        assertTrue(res.mainBreakerTripped)
        assertEquals(0.0, res.totalCurrentAmp, 1e-6)
        assertTrue(res.activeBranches.isEmpty())
    }

    @Test
    fun gasolineCarStarterCrankAndAlternatorFaultBehavePhysically() {
        val crank = RealSystemSchemasEngine.simulateGasolineCar(
            keyPos = IceKeyPosition.CRANKING,
            headlightsOn = true,
            radiatorFanOn = true,
            rearDefrostOn = true,
            audioOn = true,
            alternatorFault = false
        )
        assertTrue(crank.starterCurrentAmp >= 180.0)
        assertTrue(crank.systemVoltageV < 11.0)
        assertEquals(60.0, crank.canBusResistanceOhm, 1e-6)

        val runningOk = RealSystemSchemasEngine.simulateGasolineCar(
            keyPos = IceKeyPosition.ENGINE_RUNNING,
            headlightsOn = true,
            radiatorFanOn = false,
            rearDefrostOn = false,
            audioOn = true,
            alternatorFault = false
        )
        assertEquals(14.2, runningOk.systemVoltageV, 0.05)
        assertTrue(runningOk.batteryCurrentAmp > 0.0)
        assertEquals(30.0, runningOk.ignitionSparkKv, 1e-6)

        val altBroken = RealSystemSchemasEngine.simulateGasolineCar(
            keyPos = IceKeyPosition.ENGINE_RUNNING,
            headlightsOn = true,
            radiatorFanOn = true,
            rearDefrostOn = false,
            audioOn = true,
            alternatorFault = true
        )
        assertTrue(altBroken.isAlert)
        assertTrue(altBroken.alternatorFaultWarning)
        assertEquals(0.0, altBroken.alternatorCurrentAmp, 1e-6)
        assertTrue(altBroken.batteryCurrentAmp < 0.0)
        assertNotNull(altBroken.batteryRuntimeMin)
    }

    @Test
    fun electricCar800VHalvesCurrentAndCutsCableLoss() {
        val ev400 = RealSystemSchemasEngine.simulateElectricCar(
            is800V = false,
            mode = EvDriveMode.DC_FAST_CHARGE,
            driveOrChargePowerKw = 150.0,
            hvacKw = 0.0,
            hvilOrImdFault = false
        )
        val ev800 = RealSystemSchemasEngine.simulateElectricCar(
            is800V = true,
            mode = EvDriveMode.DC_FAST_CHARGE,
            driveOrChargePowerKw = 150.0,
            hvacKw = 0.0,
            hvilOrImdFault = false
        )
        assertEquals(abs(ev400.hvBatteryCurrentAmp) / 2.0, abs(ev800.hvBatteryCurrentAmp), 0.5)
        assertTrue(ev800.hvCableLossWatt < ev400.hvCableLossWatt * 0.4)
        assertNotNull(ev800.chargeTime10to80Min)
    }

    @Test
    fun electricCarRegenChargesAndHvilFaultOpensContactors() {
        val regen = RealSystemSchemasEngine.simulateElectricCar(
            is800V = false,
            mode = EvDriveMode.REGEN_BRAKE,
            driveOrChargePowerKw = 50.0,
            hvacKw = 1.0,
            hvilOrImdFault = false
        )
        assertTrue(regen.hvBatteryPowerKw < 0.0)
        assertTrue(regen.hvBatteryCurrentAmp < 0.0)

        val fault = RealSystemSchemasEngine.simulateElectricCar(
            is800V = true,
            mode = EvDriveMode.DRIVE_ACCEL,
            driveOrChargePowerKw = 150.0,
            hvacKw = 2.0,
            hvilOrImdFault = true
        )
        assertFalse(fault.contactorsClosed)
        assertEquals(0.0, fault.hvBusLiveVoltageV, 1e-6)
        assertEquals(0.0, fault.hvBatteryCurrentAmp, 1e-6)
        assertTrue(fault.lv12vCurrentAmp > 0.0)
    }
}
