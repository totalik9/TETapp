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

    @Test
    fun bulgariaGridMiddaySurplusChargesBessAndExports() {
        val res = RealSystemSchemasEngine.simulateBulgariaGrid(
            nuclearMw = 2000.0,
            thermalMw = 700.0,
            hydroMw = 300.0,
            solarMw = 3000.0,
            windMw = 400.0,
            nationalLoadMw = 4200.0,
            storageEnabled = true,
            interconnectorsEnabled = true
        )
        assertEquals(GridStorageState.CHARGING, res.storageState)
        assertTrue(res.storageMw < 0.0)
        assertEquals(GridCrossBorderState.EXPORTING, res.crossBorderState)
        assertTrue(res.netCrossBorderMw > 0.0)
        assertEquals(50.0, res.frequencyHz, 0.06)
        assertFalse(res.isAlert)
    }

    @Test
    fun bulgariaGridWinterPeakImportsAndIslandDeficitDropsFrequency() {
        val peak = RealSystemSchemasEngine.simulateBulgariaGrid(
            nuclearMw = 2000.0,
            thermalMw = 2200.0,
            hydroMw = 800.0,
            solarMw = 0.0,
            windMw = 200.0,
            nationalLoadMw = 6600.0,
            storageEnabled = true,
            interconnectorsEnabled = true
        )
        assertEquals(GridStorageState.DISCHARGING, peak.storageState)
        assertTrue(peak.storageMw > 0.0)
        assertEquals(GridCrossBorderState.IMPORTING, peak.crossBorderState)
        assertTrue(peak.netCrossBorderMw < 0.0)

        val islandFault = RealSystemSchemasEngine.simulateBulgariaGrid(
            nuclearMw = 1000.0,
            thermalMw = 1500.0,
            hydroMw = 400.0,
            solarMw = 0.0,
            windMw = 150.0,
            nationalLoadMw = 5200.0,
            storageEnabled = false,
            interconnectorsEnabled = false
        )
        assertEquals(GridCrossBorderState.ISOLATED, islandFault.crossBorderState)
        assertTrue(islandFault.frequencyHz < 49.0)
        assertTrue(islandFault.isAlert)
    }

    @Test
    fun bulgariaMapNodesHaveUniqueIdsAndValidBulgariaCoordinates() {
        val nodes = BulgariaGridFlowEngine.famousNodes
        assertEquals(14, nodes.size)
        assertEquals(14, nodes.map { it.id }.toSet().size)
        nodes.forEach { node ->
            assertTrue("${node.id} lat=${node.lat} out of Bulgaria bounds", node.lat in 41.23..44.22)
            assertTrue("${node.id} lon=${node.lon} out of Bulgaria bounds", node.lon in 22.35..28.61)
        }
    }

    @Test
    fun powerFlowNormalStaysWithinThermalLimitsAndN1ReroutesPower() {
        val baseSim = RealSystemSchemasEngine.simulateBulgariaGrid(
            nuclearMw = 2000.0,
            thermalMw = 1100.0,
            hydroMw = 300.0,
            solarMw = 800.0,
            windMw = 250.0,
            nationalLoadMw = 4500.0,
            storageEnabled = true,
            interconnectorsEnabled = true
        )
        val normal = BulgariaGridFlowEngine.solveBulgariaPowerFlow(sim = baseSim)
        assertTrue("Normal grid should have zero overloaded lines", normal.overloadedLines.isEmpty())

        val kozTsaBefore = abs(normal.lineFlows.first { it.line.id == "l_koz_tsa" }.flowMw)
        val n1 = BulgariaGridFlowEngine.solveBulgariaPowerFlow(
            sim = baseSim,
            trippedLines = setOf("l_koz_sof")
        )
        val trippedLine = n1.lineFlows.first { it.line.id == "l_koz_sof" }
        assertEquals(LineLoadStatus.TRIPPED, trippedLine.status)
        assertEquals(0.0, trippedLine.flowMw, 1e-6)
        val kozTsaAfter = abs(n1.lineFlows.first { it.line.id == "l_koz_tsa" }.flowMw)
        assertTrue("Tripping Kozloduy-Sofia must reroute more power through Kozloduy-Tsarevets", kozTsaAfter > kozTsaBefore + 200.0)
    }

    @Test
    fun powerFlowSolarBoomCausesCongestionAndKozloduyTripTriggersStorageAndImport() {
        val sunnySim = RealSystemSchemasEngine.simulateBulgariaGrid(
            nuclearMw = 2000.0,
            thermalMw = 700.0,
            hydroMw = 300.0,
            solarMw = 2800.0,
            windMw = 350.0,
            nationalLoadMw = 4200.0,
            storageEnabled = true,
            interconnectorsEnabled = true
        )
        val solarBoom = BulgariaGridFlowEngine.solveBulgariaPowerFlow(
            sim = sunnySim,
            nodeMultipliers = mapOf("karadzhalovo" to 2.0, "verila" to 1.8)
        )
        assertTrue("200% solar boom should trigger thermal congestion on collector lines", solarBoom.overloadedLines.isNotEmpty())
        assertTrue(solarBoom.isEmergency)

        val kozTrip = BulgariaGridFlowEngine.solveBulgariaPowerFlow(
            sim = sunnySim.copy(solarMw = 0.0, nationalLoadMw = 5200.0),
            trippedNodes = setOf("kozloduy")
        )
        assertEquals(0.0, kozTrip.nodeLiveGenMw["kozloduy"] ?: -1.0, 1e-6)
        assertTrue("BESS + Chaira should discharge when Kozloduy trips", kozTrip.storageDispatchMw > 500.0)
        assertTrue("Bulgaria should switch to import when Kozloduy trips at high load", kozTrip.netExportMw < -500.0)
    }
}
