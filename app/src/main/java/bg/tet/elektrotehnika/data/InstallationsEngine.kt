package bg.tet.elektrotehnika.data

import kotlin.math.max

enum class InstallationKind(val label: String, val shortLabel: String) {
    BOILER("Бойлер 230 V", "Бойлер"),
    AIR_CONDITIONER("Климатик (Инвертор)", "Климатик"),
    ELECTRIC_OVEN("Ел. печка и котлони", "Печка"),
    SOLAR_BATTERY("Солар + Батерии 48 V", "Солар")
}

data class CableSpecLine(
    val segment: String,
    val cableSize: String,
    val wireColors: String,
    val protection: String
)

// 1. HOT WATER BOILER
data class BoilerSimResult(
    val currentAmp: Double,
    val heaterResistanceOhm: Double,
    val voltageDropV: Double,
    val voltageDropPct: Double,
    val heatingTimeMin80L: Double,
    val heatingActive: Boolean,
    val rcdTripped: Boolean,
    val recommendedCableMm2: Double,
    val recommendedMcb: String,
    val cableTable: List<CableSpecLine>,
    val statusText: String,
    val isWarning: Boolean
)

// 2. AIR CONDITIONER
enum class AcBtuClass(
    val label: String,
    val maxElecKw: Double,
    val copHeat: Double,
    val eerCool: Double,
    val powerCable: String,
    val interUnitCable: String,
    val mcbSpec: String
) {
    BTU_9K("9 000 BTU", 0.85, 4.0, 3.6, "3 × 2,5 mm² (СВТ/ПВ-А1)", "4 × 1,5 mm² (гъвкав ШВПС)", "MCB C16 + ДТЗ 30 mA (Тип A)"),
    BTU_12K("12 000 BTU", 1.15, 3.9, 3.5, "3 × 2,5 mm² (СВТ/ПВ-А1)", "4 × 1,5 mm² (гъвкав ШВПС)", "MCB C16 + ДТЗ 30 mA (Тип A)"),
    BTU_18K("18 000 BTU", 1.75, 3.7, 3.3, "3 × 2,5 mm² (СВТ/ПВ-А1)", "4 × 1,5 mm² (гъвкав ШВПС)", "MCB C16 + ДТЗ 30 mA (Тип A)"),
    BTU_24K("24 000 BTU", 2.45, 3.5, 3.1, "3 × 4,0 mm² (СВТ/ПВ-А1)", "5 × 1,5 mm² (гъвкав ШВПС)", "MCB C20 + ДТЗ 30 mA (Тип A)")
}

data class AcSimResult(
    val elecPowerKw: Double,
    val thermalPowerKw: Double,
    val currentAmp: Double,
    val cosPhi: Double,
    val apparentKva: Double,
    val cableTable: List<CableSpecLine>,
    val statusText: String
)

// 3. ELECTRIC OVEN & HOB
data class OvenSimResult(
    val totalPowerKw: Double,
    val maxPhaseCurrentAmp: Double,
    val iL1: Double,
    val iL2: Double,
    val iL3: Double,
    val breakerLimitAmp: Double,
    val breakerTripped: Boolean,
    val cableSpec: String,
    val breakerSpec: String,
    val cableLossWatt: Double,
    val cableTable: List<CableSpecLine>,
    val statusText: String
)

// 4. HYBRID SOLAR PV + 48V BATTERY
enum class BatteryFlowState { CHARGING, DISCHARGING, IDLE }

data class SolarBatterySimResult(
    val pvPowerKw: Double,
    val pvVoltageDc: Double,
    val pvCurrentAmp: Double,
    val homeLoadKw: Double,
    val homeCurrentAc: Double,
    val batteryPowerKw: Double, // positive = charging, negative = discharging
    val batteryCurrentAmp: Double, // at 51.2 V nominal LiFePO4
    val batteryFlow: BatteryFlowState,
    val gridPowerKw: Double, // positive = import from grid, negative = export to grid
    val isBackupPowerLost: Boolean,
    val recommendedBatCableMm2: Int,
    val cableTable: List<CableSpecLine>,
    val statusText: String
)

object RealWorldInstallationsEngine {
    private const val RHO_CU = 0.0175 // Ohm * mm^2 / m

    fun simulateBoiler(
        powerKw: Double,
        currentTempC: Double,
        targetTempC: Double,
        cableLengthM: Double,
        earthLeakageFault: Boolean,
        thermostatActive: Boolean = currentTempC < targetTempC
    ): BoilerSimResult {
        val u = 230.0
        val powerW = powerKw * 1000.0
        val rHeater = (u * u) / max(100.0, powerW)
        val rawCurrent = powerW / u

        // Pick 2.5 mm^2 up to 16 A and short lines; step up to 4.0 mm^2 if > 16 A or voltage drop > 3%
        val drop25 = rawCurrent * (RHO_CU * 2.0 * cableLengthM / 2.5)
        val need4mm = rawCurrent > 15.5 || (drop25 / u * 100.0) > 3.0
        val cableMm2 = if (need4mm) 4.0 else 2.5
        val dropV = rawCurrent * (RHO_CU * 2.0 * cableLengthM / cableMm2)
        val dropPct = (dropV / u) * 100.0

        val rcdTripped = earthLeakageFault
        val heatingActive = !rcdTripped && thermostatActive
        val activeCurrent = if (heatingActive) rawCurrent else 0.0
        val mcb = if (cableMm2 >= 4.0) "MCB B25 (25 A)" else "MCB B16 (16 A)"

        // Heating time for 80 L water from 20 C to targetTempC: Q = c * m * dT / P
        val dT = max(0.0, targetTempC - 20.0)
        val energyJ = 4186.0 * 80.0 * dT
        val timeMin = (energyJ / max(100.0, powerW)) / 60.0

        val status = when {
            rcdTripped -> "ДТЗ 30 mA ИЗКЛЮЧИ (< 40 ms)! Открита утечка към корпуса — животът е спасен!"
            !heatingActive -> "Термостатът ИЗКЛЮЧИ — водата достигна ${"%.0f".format(targetTempC)} °C (I = 0 A)"
            need4mm -> "Нагрява (${"%.1f".format(activeCurrent)} A) · Дълга линия → качен кабел на 3×4,0 mm²!"
            else -> "Нагрява нормално (${"%.1f".format(activeCurrent)} A) · Защитен с B16 + ДТЗ 30 mA"
        }

        return BoilerSimResult(
            currentAmp = activeCurrent,
            heaterResistanceOhm = rHeater,
            voltageDropV = if (heatingActive) dropV else 0.0,
            voltageDropPct = if (heatingActive) dropPct else 0.0,
            heatingTimeMin80L = timeMin,
            heatingActive = heatingActive,
            rcdTripped = rcdTripped,
            recommendedCableMm2 = cableMm2,
            recommendedMcb = mcb,
            cableTable = listOf(
                CableSpecLine(
                    "Табло → Двуполюсен ключ → Бойлер",
                    "3 × ${"%.1f".format(cableMm2)} mm² твърд мед (СВТ / ПВ-А1)",
                    "L кафяв · N син · PE жълто-зелен",
                    "$mcb + ДТЗ 30 mA (задължително!) + Ключ 20 A (2P)"
                )
            ),
            statusText = status,
            isWarning = rcdTripped
        )
    }

    fun simulateAirConditioner(
        btu: AcBtuClass,
        loadPercent: Double,
        isHeatingMode: Boolean
    ): AcSimResult {
        val frac = (loadPercent / 100.0).coerceIn(0.15, 1.0)
        val elecKw = btu.maxElecKw * frac
        val coeff = if (isHeatingMode) btu.copHeat else btu.eerCool
        val thermalKw = elecKw * coeff
        val cosPhi = (0.86 + 0.09 * frac).coerceIn(0.85, 0.96)
        val sKva = elecKw / cosPhi
        val currentA = (sKva * 1000.0) / 230.0

        val modeTxt = if (isHeatingMode) "Отопление (COP ${"%.1f".format(coeff)})" else "Охлаждане (EER ${"%.1f".format(coeff)})"
        return AcSimResult(
            elecPowerKw = elecKw,
            thermalPowerKw = thermalKw,
            currentAmp = currentA,
            cosPhi = cosPhi,
            apparentKva = sKva,
            cableTable = listOf(
                CableSpecLine(
                    "Ел. табло → Външно тяло (Захранване)",
                    btu.powerCable,
                    "L кафяв · N син · PE жълто-зелен",
                    btu.mcbSpec
                ),
                CableSpecLine(
                    "Външно ↔ Вътрешно тяло (Комуникация)",
                    btu.interUnitCable,
                    "L кафяв · N син · S черен/сив (сигнал) · PE жълто-зелен",
                    "С кримпнати кабелни гилзи (многожилен!)"
                )
            ),
            statusText = "${btu.label} · $modeTxt: ${"%.2f".format(elecKw)} kW ел. → ${"%.2f".format(thermalKw)} kW топлина/студ!"
        )
    }

    fun simulateElectricOven(
        isThreePhase: Boolean,
        ovenOn: Boolean,      // 2.5 kW
        hob1On: Boolean,      // 1.2 kW
        hob2On: Boolean,      // 1.8 kW
        hob3On: Boolean,      // 2.2 kW
        selectedCableMm2: Double // 2.5, 4.0, or 6.0 (in 1-phase)
    ): OvenSimResult {
        val pOven = if (ovenOn) 2.5 else 0.0
        val pH1 = if (hob1On) 1.2 else 0.0
        val pH2 = if (hob2On) 1.8 else 0.0
        val pH3 = if (hob3On) 2.2 else 0.0
        val totalKw = pOven + pH1 + pH2 + pH3

        if (isThreePhase) {
            // Balanced 3-phase distribution: L1 = Oven (2.5 kW), L2 = Hob1+Hob2 (3.0 kW), L3 = Hob3 (2.2 kW)
            val i1 = (pOven * 1000.0) / 230.0
            val i2 = ((pH1 + pH2) * 1000.0) / 230.0
            val i3 = (pH3 * 1000.0) / 230.0
            val maxI = maxOf(i1, i2, i3)
            val limit = 16.0
            val tripped = maxI > limit
            // Loss over 15m of 2.5 mm^2 per loaded phase (0 W once breaker trips)
            val rPhase = RHO_CU * 15.0 / 2.5
            val lossW = if (tripped) 0.0 else (i1 * i1 + i2 * i2 + i3 * i3) * rPhase

            return OvenSimResult(
                totalPowerKw = totalKw,
                maxPhaseCurrentAmp = maxI,
                iL1 = i1,
                iL2 = i2,
                iL3 = i3,
                breakerLimitAmp = limit,
                breakerTripped = tripped,
                cableSpec = "5 × 2,5 mm² твърд мед (СВТ)",
                breakerSpec = "3P MCB C16 (3 × 16 A) + ДТЗ 4P 30 mA",
                cableLossWatt = lossW,
                cableTable = listOf(
                    CableSpecLine(
                        "Трифазно табло → Твърда връзка (Клеморед)",
                        "5 × 2,5 mm² твърд мед (СВТ)",
                        "L1 кафяв · L2 черен · L3 сив · N син · PE жълто-зелен",
                        "3P MCB C16 (16 A на фаза) + ДТЗ 4P 30 mA"
                    )
                ),
                statusText = if (totalKw == 0.0) "Печката е изключена (0,0 kW)"
                else "Трифазно (400 V): товарът е разделен на 3 фази → макс. ${"%.1f".format(maxI)} A/фаза!"
            )
        } else {
            val iTotal = (totalKw * 1000.0) / 230.0
            val breakerLimit = when {
                selectedCableMm2 <= 2.5 -> 16.0
                selectedCableMm2 <= 4.0 -> 25.0
                else -> 32.0
            }
            val tripped = iTotal > breakerLimit
            val rLine = RHO_CU * 30.0 / selectedCableMm2 // 15m two-wire = 30m
            val lossW = if (tripped) 0.0 else iTotal * iTotal * rLine
            val cableLbl = "3 × ${"%.1f".format(selectedCableMm2)} mm² твърд мед (СВТ)"
            val mcbLbl = "1P MCB C${breakerLimit.toInt()} (${breakerLimit.toInt()} A) + Твърда връзка (клеморед)"

            val status = when {
                totalKw == 0.0 -> "Печката е изключена — включи фурна или котлони!"
                tripped -> "ПРЕТОВАРВАНЕ! Ток ${"%.1f".format(iTotal)} A > ${breakerLimit.toInt()} A за $cableLbl — предпазителят ИЗКЛЮЧИ! Качи на 3 × 6,0 mm² (C32) или 3-фазно!"
                else -> "Монофазно (230 V): ${"%.1f".format(totalKw)} kW · I = ${"%.1f".format(iTotal)} A (в нормата за ${breakerLimit.toInt()} A)"
            }

            return OvenSimResult(
                totalPowerKw = totalKw,
                maxPhaseCurrentAmp = iTotal,
                iL1 = iTotal,
                iL2 = 0.0,
                iL3 = 0.0,
                breakerLimitAmp = breakerLimit,
                breakerTripped = tripped,
                cableSpec = cableLbl,
                breakerSpec = mcbLbl,
                cableLossWatt = lossW,
                cableTable = listOf(
                    CableSpecLine(
                        "Табло → Твърда връзка (НИКОГА в Шуко контакт!)",
                        "Препоръчано за пълна печка: 3 × 6,0 mm² (или 3 × 4,0 mm² до 5,5 kW)",
                        "L кафяв · N син · PE жълто-зелен",
                        "MCB C32 (за 6 mm²) / B25 (за 4 mm²) + ДТЗ 30 mA"
                    )
                ),
                statusText = status
            )
        }
    }

    fun simulateSolarBattery(
        sunshinePercent: Double, // 0..100 % -> 8 x 450W = 3.6 kWp (or 10 x 450W = 4.5 kWp)
        homeLoadKw: Double,      // 0.3..5.0 kW
        batterySocPct: Double,   // 10..100 %
        gridAvailable: Boolean
    ): SolarBatterySimResult {
        val maxPvKw = 4.5 // 10 panels × 450 Wp in series
        val sun = (sunshinePercent / 100.0).coerceIn(0.0, 1.0)
        val pvKw = maxPvKw * sun
        val pvVoltageDc = if (sun > 0.03) 340.0 + 40.0 * sun else 0.0
        val pvCurrentA = if (pvVoltageDc > 10.0) (pvKw * 1000.0) / pvVoltageDc else 0.0

        val netKw = pvKw - homeLoadKw // >0 surplus, <0 deficit
        val vBat = 51.2 // 16S LiFePO4 nominal voltage
        var batKw = 0.0
        var gridKw = 0.0
        var backupLost = false

        if (netKw >= 0.0) {
            // Surplus solar power
            if (batterySocPct < 99.0) {
                batKw = netKw.coerceAtMost(4.0) // max ~80 A charge
                val leftover = netKw - batKw
                if (gridAvailable && leftover > 0.01) {
                    gridKw = -leftover // export to grid
                }
            } else if (gridAvailable) {
                gridKw = -netKw // battery full -> export
            }
        } else {
            // Deficit: need battery and/or grid
            val deficit = -netKw
            if (batterySocPct > 15.0) {
                val suppliedFromBat = deficit.coerceAtMost(4.8) // max ~94 A discharge
                batKw = -suppliedFromBat
                val remaining = deficit - suppliedFromBat
                if (remaining > 0.01) {
                    if (gridAvailable) gridKw = remaining else backupLost = true
                }
            } else {
                if (gridAvailable) {
                    gridKw = deficit
                } else {
                    backupLost = true
                }
            }
        }

        // Include ~94% inverter efficiency on battery discharge current
        val batCurrentA = if (batKw < 0.0) {
            ((-batKw) * 1000.0 / 0.94) / vBat
        } else {
            (batKw * 1000.0 * 0.95) / vBat
        }
        val flow = when {
            batKw > 0.05 -> BatteryFlowState.CHARGING
            batKw < -0.05 -> BatteryFlowState.DISCHARGING
            else -> BatteryFlowState.IDLE
        }

        val homeAcAmp = if (backupLost) 0.0 else (homeLoadKw * 1000.0) / 230.0
        val batCableMm2 = if (batCurrentA > 75.0) 35 else 25

        val status = when {
            backupLost -> "НЯМА ТОК! Мрежата е паднала, а батерията е на ${"%.0f".format(batterySocPct)} % (минимум 15 % BMS защита)!"
            !gridAvailable -> "OFF-GRID РЕЗЕРВ: Мрежата липсва — батерията 48 V захранва дома (${"%.1f".format(batCurrentA)} A DC)!"
            flow == BatteryFlowState.CHARGING -> "Слънчев излишък: PV захранва дома и ЗАРЕЖДА батерията с +${"%.1f".format(batCurrentA)} A (51,2 V)!"
            flow == BatteryFlowState.DISCHARGING -> "Батерията РАЗРЕЖДА ${"%.1f".format(batCurrentA)} A DC (51,2 V) → инвертор 230 V за дома!"
            gridKw > 0.05 -> "Нощен / облачен режим: батерията е на минимум → захранване от мрежата (${"%.2f".format(gridKw)} kW)"
            gridKw < -0.05 -> "Батерията е 100 % пълна → изнася ${"%.2f".format(-gridKw)} kW към мрежата!"
            else -> "Пълен баланс: PV покрива точно домашния товар (${"%.2f".format(homeLoadKw)} kW)"
        }

        return SolarBatterySimResult(
            pvPowerKw = pvKw,
            pvVoltageDc = pvVoltageDc,
            pvCurrentAmp = pvCurrentA,
            homeLoadKw = homeLoadKw,
            homeCurrentAc = homeAcAmp,
            batteryPowerKw = batKw,
            batteryCurrentAmp = batCurrentA,
            batteryFlow = flow,
            gridPowerKw = gridKw,
            isBackupPowerLost = backupLost,
            recommendedBatCableMm2 = batCableMm2,
            cableTable = listOf(
                CableSpecLine(
                    "PV Панели (10×450 W) → DC Табло → MPPT",
                    "2 × 6,0 mm² соларен H1Z2Z2-K + PE 16 mm²",
                    "Червен (+) · Черен (−) · Жълто-зелен (рамки)",
                    "DC gPV 15 A (10×38 mm) + DC SPD Тип 2 (1000 V) + DC ключ"
                ),
                CableSpecLine(
                    "Инвертор 5 kW ⇄ Батерия 51,2 V LiFePO₄ (200 Ah)",
                    "2 × $batCableMm2 mm² гъвкав меден (кримпнати обувки!)",
                    "Червен (+) · Черен (−) · дължина ≤ 1,5–2 m",
                    "DC NH00 / MEGA 125 A предпазител + BMS защита"
                ),
                CableSpecLine(
                    "Инвертор AC Out → Домашно табло (230 V)",
                    "3 × 4,0 mm² или 3 × 6,0 mm² мед (СВТ)",
                    "L кафяв · N син · PE жълто-зелен",
                    "AC MCB C25 + ДТЗ 30 mA (Тип A) + AC SPD Тип 2"
                )
            ),
            statusText = status
        )
    }
}
