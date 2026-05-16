package com.tacmed.calculator

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

enum class MedCategory {
    PAIN, CARDIAC, HEMORRHAGE, OTHER
}

enum class DoseUnit {
    MG, MCG
}

enum class DoseMode {
    FIXED, WEIGHT_BASED
}

data class RouteDose(
    val route: String,
    val doseMode: DoseMode,
    val unit: DoseUnit,
    val fixedDose: Double? = null,
    val fixedDoseHigh: Double? = null,
    val doseLowPerKg: Double? = null,
    val doseHighPerKg: Double? = null,
    val minDose: Double? = null,
    val maxDose: Double? = null,
    val note: String? = null
)

data class Medication(
    val name: String,
    val use: String,
    val category: MedCategory,
    val contentsLabel: String,
    val concentrationLabel: String,
    val concentrationMgPerMl: Double?,
    val vialVolumeMl: Double?,
    val routeDoses: List<RouteDose>,
    val onset: String,
    val peak: String,
    val duration: String,
    val hrEffect: String = "",
    val bpEffect: String = "",
    val rrEffect: String = "",
    val painRelief: String = "",
    val warning: String
) {
    val routeLabel: String
        get() = routeDoses.joinToString("/") { it.route }
}

data class CalculatedDose(
    val route: String,
    val doseText: String,
    val volumeText: String,
    val vialsText: String,
    val remainingText: String,
    val note: String?
)

object DoseCalculator {

    fun calculate(med: Medication, routeDose: RouteDose, weightKg: Double): CalculatedDose {
        val safeWeight = if (weightKg > 0.0) weightKg else 80.0

        var doseLow = when (routeDose.doseMode) {
            DoseMode.FIXED -> routeDose.fixedDose ?: 0.0
            DoseMode.WEIGHT_BASED -> (routeDose.doseLowPerKg ?: 0.0) * safeWeight
        }

        var doseHigh = when (routeDose.doseMode) {
            DoseMode.FIXED -> routeDose.fixedDoseHigh ?: routeDose.fixedDose ?: doseLow
            DoseMode.WEIGHT_BASED -> (routeDose.doseHighPerKg ?: routeDose.doseLowPerKg ?: 0.0) * safeWeight
        }

        routeDose.minDose?.let {
            doseLow = max(doseLow, it)
            doseHigh = max(doseHigh, it)
        }

        routeDose.maxDose?.let {
            doseLow = min(doseLow, it)
            doseHigh = min(doseHigh, it)
        }

        if (doseLow > doseHigh) {
            val temp = doseLow
            doseLow = doseHigh
            doseHigh = temp
        }

        val unitLabel = if (routeDose.unit == DoseUnit.MCG) "mcg" else "mg"

        val doseText = if (doseLow == doseHigh) {
            "${fmt(doseLow)} $unitLabel"
        } else {
            "${fmt(doseLow)}–${fmt(doseHigh)} $unitLabel"
        }

        val concentrationMgPerMl = med.concentrationMgPerMl
        val vialVolumeMl = med.vialVolumeMl

        if (concentrationMgPerMl == null || concentrationMgPerMl <= 0.0) {
            return CalculatedDose(routeDose.route, doseText, "Volume: N/A", "Vials: N/A", "Remaining: N/A", routeDose.note)
        }

        val mlLow = doseToMl(doseLow, routeDose.unit, concentrationMgPerMl)
        val mlHigh = doseToMl(doseHigh, routeDose.unit, concentrationMgPerMl)

        val volumeText = if (mlLow == mlHigh) {
            "Volume needed: ${fmt(mlLow)} mL"
        } else {
            "Volume needed: ${fmt(mlLow)}–${fmt(mlHigh)} mL"
        }

        if (vialVolumeMl == null || vialVolumeMl <= 0.0) {
            return CalculatedDose(routeDose.route, doseText, volumeText, "Vials: N/A", "Remaining: N/A", routeDose.note)
        }

        val vialsNeeded = ceil(mlHigh / vialVolumeMl).toInt().coerceAtLeast(1)
        val remainingMl = (vialsNeeded * vialVolumeMl) - mlHigh

        return CalculatedDose(
            route = routeDose.route,
            doseText = doseText,
            volumeText = volumeText,
            vialsText = "Vials/ampules needed: $vialsNeeded",
            remainingText = "Remaining after max dose: ${fmt(remainingMl)} mL",
            note = routeDose.note
        )
    }

    fun calculateAll(med: Medication, weightKg: Double): List<CalculatedDose> {
        return med.routeDoses.map { calculate(med, it, weightKg) }
    }

    private fun doseToMl(dose: Double, unit: DoseUnit, concentrationMgPerMl: Double): Double {
        return when (unit) {
            DoseUnit.MG -> dose / concentrationMgPerMl
            DoseUnit.MCG -> dose / (concentrationMgPerMl * 1000.0)
        }
    }

    fun fmt(value: Double): String {
        return if (value >= 10.0) "%.0f".format(value) else "%.2f".format(value).trimEnd('0').trimEnd('.')
    }
}

object MedicationRepository {

    val all = listOf(
        Medication(
            name = "Epinephrine",
            use = "Cardiac Arrest",
            category = MedCategory.CARDIAC,
            contentsLabel = "1mg/1mL",
            concentrationLabel = "1mg/mL",
            concentrationMgPerMl = 1.0,
            vialVolumeMl = 1.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 1.0),
                RouteDose("IM", DoseMode.FIXED, DoseUnit.MG, fixedDose = 1.0)
            ),
            onset = "<5s / <30s",
            peak = "~4m",
            duration = "~6m–7m",
            hrEffect = "++",
            bpEffect = "++",
            rrEffect = "++",
            warning = "Cardiac arrest medication. Follow protocol and monitor HR/BP."
        ),

        Medication(
            name = "Morphine",
            use = "Managing severe pain",
            category = MedCategory.PAIN,
            contentsLabel = "10mg/2mL",
            concentrationLabel = "5mg/mL",
            concentrationMgPerMl = 5.0,
            vialVolumeMl = 2.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.WEIGHT_BASED, DoseUnit.MG, doseLowPerKg = 0.05, doseHighPerKg = 0.1, minDose = 3.75, maxDose = 10.0, note = "Sheet: IV 0.05–0.1 mg/kg or 3.75–10 mg."),
                RouteDose("IM", DoseMode.WEIGHT_BASED, DoseUnit.MG, doseLowPerKg = 0.07, doseHighPerKg = 0.1, minDose = 2.5, maxDose = 10.0, note = "Sheet: IM 0.07–0.1 mg/kg or 2.5–10 mg.")
            ),
            onset = "<25s / <2m",
            peak = "~15m–20m",
            duration = "~21m–30m",
            hrEffect = "−",
            bpEffect = "−",
            rrEffect = "−",
            painRelief = "STRONG",
            warning = "Opioid. Monitor breathing, BP, and sedation."
        ),

        Medication(
            name = "Fentanyl",
            use = "Managing severe pain",
            category = MedCategory.PAIN,
            contentsLabel = "100mcg/2mL",
            concentrationLabel = "50mcg/mL",
            concentrationMgPerMl = 0.05,
            vialVolumeMl = 2.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.WEIGHT_BASED, DoseUnit.MCG, doseLowPerKg = 0.5, doseHighPerKg = 1.0, minDose = 38.0, maxDose = 100.0, note = "Sheet: IV 0.5–1 mcg/kg or 38–100 mcg."),
                RouteDose("IM", DoseMode.WEIGHT_BASED, DoseUnit.MCG, doseLowPerKg = 0.7, doseHighPerKg = 1.0, minDose = 52.0, maxDose = 100.0, note = "Sheet: IM 0.7–1 mcg/kg or 52–100 mcg.")
            ),
            onset = "<10s / <30s",
            peak = "~14m–15m",
            duration = "~16m–20m",
            hrEffect = "−",
            bpEffect = "−",
            rrEffect = "−",
            painRelief = "VERY STRONG",
            warning = "Very potent opioid. Monitor airway and respiratory rate."
        ),

        Medication(
            name = "Ketamine",
            use = "Managing severe pain with compromised breathing ability",
            category = MedCategory.PAIN,
            contentsLabel = "500mg/10mL",
            concentrationLabel = "50mg/mL",
            concentrationMgPerMl = 50.0,
            vialVolumeMl = 10.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.WEIGHT_BASED, DoseUnit.MG, doseLowPerKg = 0.1, doseHighPerKg = 0.2, minDose = 7.5, maxDose = 21.0, note = "Sheet: IV 0.1–0.2 mg/kg or 7.5–21 mg."),
                RouteDose("IM", DoseMode.WEIGHT_BASED, DoseUnit.MG, doseLowPerKg = 0.4, doseHighPerKg = 0.8, minDose = 30.0, maxDose = 84.0, note = "Sheet: IM 0.4–0.8 mg/kg or 30–84 mg.")
            ),
            onset = "<5s / <20s",
            peak = "~9m–10m",
            duration = "~11m–15m",
            painRelief = "STRONG",
            warning = "May cause dissociation. Monitor mental status."
        ),

        Medication(
            name = "Amiodarone",
            use = "Treatment of shockable cardiac arrest (VT/VF)",
            category = MedCategory.CARDIAC,
            contentsLabel = "150mg/3mL",
            concentrationLabel = "50mg/mL",
            concentrationMgPerMl = 50.0,
            vialVolumeMl = 3.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 300.0, fixedDoseHigh = 2200.0, note = "Sheet: IV 300 mg, up to 2200 mg.")
            ),
            onset = "<10s",
            peak = "~8m",
            duration = "~12m",
            hrEffect = "−",
            bpEffect = "−",
            warning = "Cardiac monitoring required."
        ),

        Medication(
            name = "Lidocaine",
            use = "(IV) Treatment of shockable cardiac arrest (VT/VF); (IM) in advance of painful procedures",
            category = MedCategory.CARDIAC,
            contentsLabel = "100mg/5mL",
            concentrationLabel = "20mg/mL",
            concentrationMgPerMl = 20.0,
            vialVolumeMl = 5.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.WEIGHT_BASED, DoseUnit.MG, doseLowPerKg = 1.0, doseHighPerKg = 3.0, note = "Sheet: IV 1 mg/kg, up to 3 mg/kg."),
                RouteDose("IM", DoseMode.FIXED, DoseUnit.MG, fixedDose = 50.0, fixedDoseHigh = 100.0, note = "Sheet: IM 50–100 mg.")
            ),
            onset = "<5s / <10s",
            peak = "~6m / ~4m",
            duration = "~10m / ~10m",
            hrEffect = "(IV) −",
            bpEffect = "(IV) −",
            warning = "Monitor rhythm and BP."
        ),

        Medication(
            name = "TXA",
            use = "Managing severe internal or external bleeding",
            category = MedCategory.HEMORRHAGE,
            contentsLabel = "1g/10mL",
            concentrationLabel = "100mg/mL",
            concentrationMgPerMl = 100.0,
            vialVolumeMl = 10.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 1000.0, fixedDoseHigh = 2000.0, note = "Sheet: IV 1–2 g.")
            ),
            onset = "<15s",
            peak = "~10m",
            duration = "~15m",
            bpEffect = "-",
            warning = "Best early in hemorrhage protocol. Follow local guidance."
        ),

        Medication(
            name = "Ondansetron",
            use = "Managing nausea from medications, vomiting",
            category = MedCategory.OTHER,
            contentsLabel = "4mg/2mL",
            concentrationLabel = "2mg/mL",
            concentrationMgPerMl = 2.0,
            vialVolumeMl = 2.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 4.0, fixedDoseHigh = 8.0, note = "Sheet: IV 4 mg, up to 8 mg."),
                RouteDose("IM", DoseMode.FIXED, DoseUnit.MG, fixedDose = 4.0, fixedDoseHigh = 8.0, note = "Sheet: IM 4 mg, up to 8 mg.")
            ),
            onset = "<15s / <45s",
            peak = "~10m–12m",
            duration = "~12m–15m",
            hrEffect = "-",
            warning = "Check QT risk and local protocol."
        ),

        Medication(
            name = "Calcium Chloride",
            use = "Managing low calcium after blood transfusion",
            category = MedCategory.HEMORRHAGE,
            contentsLabel = "1g/10mL",
            concentrationLabel = "100mg/mL",
            concentrationMgPerMl = 100.0,
            vialVolumeMl = 10.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 1000.0, note = "Sheet: 1 g after first unit, then 1 g after every 4 units of blood.")
            ),
            onset = "<15s",
            peak = "~5m",
            duration = "~10m",
            warning = "Monitor cardiac rhythm."
        ),

        Medication(
            name = "Esmolol",
            use = "Lowering heart rate for a short time",
            category = MedCategory.CARDIAC,
            contentsLabel = "100mg/10mL",
            concentrationLabel = "10mg/mL",
            concentrationMgPerMl = 10.0,
            vialVolumeMl = 10.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.WEIGHT_BASED, DoseUnit.MG, doseLowPerKg = 0.25, doseHighPerKg = 0.5, note = "Sheet: IV 0.25–0.5 mg/kg.")
            ),
            onset = "<20s",
            peak = "~4m",
            duration = "~5m",
            hrEffect = "−",
            warning = "Short-acting beta blocker. Monitor HR/BP."
        ),

        Medication(
            name = "Ertapenem",
            use = "Managing wound infection, requirement for evacuation",
            category = MedCategory.OTHER,
            contentsLabel = "1g/3.2mL",
            concentrationLabel = "312.5mg/mL",
            concentrationMgPerMl = 312.5,
            vialVolumeMl = 3.2,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 1000.0, note = "Sheet: 1 g."),
                RouteDose("IM", DoseMode.FIXED, DoseUnit.MG, fixedDose = 1000.0, note = "Sheet: 1 g.")
            ),
            onset = "<5s / <30s",
            peak = "~10m / ~15m",
            duration = "~15m / ~20m",
            warning = "Antibiotic. Confirm allergy status and protocol."
        ),

        Medication(
            name = "Adenosine",
            use = "Supraventricular tachycardia / cardiac rhythm intervention",
            category = MedCategory.CARDIAC,
            contentsLabel = "12mg/4mL",
            concentrationLabel = "3mg/mL",
            concentrationMgPerMl = 3.0,
            vialVolumeMl = 4.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 6.0, note = "Sheet: IV 6 mg.")
            ),
            onset = "<1m",
            peak = "~25s",
            duration = "<2m",
            hrEffect = "−",
            warning = "Rapid IV push per protocol. Monitor rhythm."
        ),

        Medication(
            name = "Atropine",
            use = "Treating nerve agent exposure, increasing heart rate",
            category = MedCategory.OTHER,
            contentsLabel = "1mg/1mL",
            concentrationLabel = "1mg/mL",
            concentrationMgPerMl = 1.0,
            vialVolumeMl = 1.0,
            routeDoses = listOf(
                RouteDose("IV", DoseMode.FIXED, DoseUnit.MG, fixedDose = 1.0, note = "Sheet: Bradycardia >1 mg."),
                RouteDose("IM", DoseMode.FIXED, DoseUnit.MG, fixedDose = 2.0, fixedDoseHigh = 4.0, note = "Sheet: Nerve agent exposure 2–4 mg initial, more if required.")
            ),
            onset = "<5s / <15s",
            peak = "~10m",
            duration = "~15m",
            hrEffect = "++",
            bpEffect = "+",
            warning = "Use protocol. Increases HR."
        )
    )
}
