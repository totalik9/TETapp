package bg.tet.elektrotehnika.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class CircuitSimulatorEngineTest {

    private val allLearned = CurriculumRepository.lessons.associate { it.id to true }

    @Test
    fun emptyChainSuggests10OhmResistor() {
        val res = CircuitSimulatorEngine.simulate(PowerSourceType.BATTERY_12V, emptyList(), allLearned)
        assertEquals(CircuitStatus.OPEN, res.status)
        assertEquals(0.0, res.currentAmp, 1e-6)
        assertEquals("ADD_RESISTOR:10", res.redHints.first().quickFixAction)
    }

    @Test
    fun diodeOnAcAppliesHalfWaveRectificationAndWarning() {
        val slots = listOf(
            ChainSlot("s1", ChainPartType.DIODE, toggleState = true),
            ChainSlot("s2", ChainPartType.RESISTOR, value = 100.0)
        )
        val res = CircuitSimulatorEngine.simulate(PowerSourceType.MAINS_230V, slots, allLearned)
        val expectedU = (230.0 - 0.7) / sqrt(2.0)
        val expectedI = expectedU / (100.0 + PowerSourceType.MAINS_230V.internalR)
        assertEquals(CircuitStatus.WARNING, res.status)
        assertEquals(expectedI, res.currentAmp, 1e-3)
        assertTrue(res.redHints.any { it.id == "diode_on_ac" })
    }

    @Test
    fun blownFuseQuickFixComputesSafeResistorFor230VAc() {
        val slots = listOf(
            ChainSlot("s1", ChainPartType.FUSE, value = 2.0),
            ChainSlot("s2", ChainPartType.RESISTOR, value = 10.0)
        )
        val blown = CircuitSimulatorEngine.simulate(PowerSourceType.MAINS_230V, slots, allLearned)
        assertTrue(blown.fuseBlown)
        assertEquals(CircuitStatus.DANGER, blown.status)

        val action = blown.redHints.first { it.id == "fuse_blown" }.quickFixAction
        assertNotNull(action)
        assertTrue(action!!.startsWith("ADD_RESISTOR:"))
        val addedR = action.substringAfter(":").toDouble()

        val fixed = CircuitSimulatorEngine.simulate(
            PowerSourceType.MAINS_230V,
            slots + ChainSlot("s3", ChainPartType.RESISTOR, value = addedR),
            allLearned
        )
        assertFalse(fixed.fuseBlown)
        assertEquals(CircuitStatus.OK, fixed.status)
        assertTrue(fixed.currentAmp < 2.0)
    }

    @Test
    fun shortCircuitQuickFixAdaptsToVoltage() {
        val slots = listOf(ChainSlot("s1", ChainPartType.SWITCH, toggleState = true))
        val dcShort = CircuitSimulatorEngine.simulate(PowerSourceType.BATTERY_12V, slots, allLearned)
        val acShort = CircuitSimulatorEngine.simulate(PowerSourceType.MAINS_230V, slots, allLearned)
        assertEquals("ADD_RESISTOR:20", dcShort.redHints.first { it.id == "short_circuit" }.quickFixAction)
        assertEquals("ADD_RESISTOR:230", acShort.redHints.first { it.id == "short_circuit" }.quickFixAction)
    }

    @Test
    fun ledWithoutResistorBurnsAndWith500OhmLightsSafely() {
        val bare = CircuitSimulatorEngine.simulate(
            PowerSourceType.BATTERY_12V,
            listOf(ChainSlot("s1", ChainPartType.LED)),
            allLearned
        )
        assertTrue(bare.ledBurned)
        assertEquals(0.0, bare.currentAmp, 1e-6)

        val safe = CircuitSimulatorEngine.simulate(
            PowerSourceType.BATTERY_12V,
            listOf(
                ChainSlot("s1", ChainPartType.LED),
                ChainSlot("s2", ChainPartType.RESISTOR, value = 500.0)
            ),
            allLearned
        )
        assertTrue(safe.ledLit)
        assertFalse(safe.ledBurned)
        assertEquals(CircuitStatus.OK, safe.status)
    }

    @Test
    fun capacitorBlocksDcAndPassesAc() {
        val slots = listOf(
            ChainSlot("s1", ChainPartType.CAPACITOR, value = 100.0),
            ChainSlot("s2", ChainPartType.RESISTOR, value = 100.0)
        )
        val dc = CircuitSimulatorEngine.simulate(PowerSourceType.BATTERY_12V, slots, allLearned)
        assertEquals(CircuitStatus.BLOCKED, dc.status)
        assertEquals(0.0, dc.currentAmp, 1e-6)

        val ac = CircuitSimulatorEngine.simulate(PowerSourceType.MAINS_230V, slots, allLearned)
        assertEquals(CircuitStatus.OK, ac.status)
        assertTrue(ac.currentAmp > 1.5)
    }

    @Test
    fun carRelayChallengePassesWith12VSetup() {
        val slots = listOf(
            ChainSlot("s1", ChainPartType.FUSE, value = 5.0),
            ChainSlot("s2", ChainPartType.RELAY_12V, toggleState = true),
            ChainSlot("s3", ChainPartType.LAMP, value = 6.0)
        )
        val res = CircuitSimulatorEngine.simulate(PowerSourceType.BATTERY_12V, slots, allLearned)
        val challenge = CircuitSimulatorEngine.challenges.first { it.id == "ch_car_relay" }
        assertTrue(challenge.check(PowerSourceType.BATTERY_12V, slots, res))
    }
}
