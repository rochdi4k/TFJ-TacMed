# TacMed Calculator Android

TacMed Calculator is a tactical medication calculator for Android made specifically for the task force jackal Arma 3 milsim Server (https://discord.gg/9gCtyp8w2)

The main purpose of this version is to calculate **route-specific doses** from the provided medication sheet.

---

## Reference Sheet

![Medication Sheet](sheet_medication_reference.png)

## Main Features

- Search bar
- Patient weight input
- Category filters
- Separate IV / IM route calculations
- mg → mL conversion
- mcg → mL conversion
- Vial / ampule count
- Remaining volume after max dose
- Medication detail screen
- Dark tactical interface

---




## Calculation Logic

For each route, the app calculates:

```text
Dose = weight × dose per kg
Volume = dose ÷ concentration
Vials = ceil(max volume ÷ vial volume)
Remaining = total vial volume - max volume
```

For mcg medications:

```text
concentration mcg/mL = concentration mg/mL × 1000
```

---

## Important Files



```text
app/src/main/java/com/tacmed/calculator/Medication.kt
```

Contains:

- Medication list
- IV / IM route dose values
- Dose calculator logic

```text
app/src/main/java/com/tacmed/calculator/MainActivity.kt
```

Main list, search, weight input, and filters.

```text
app/src/main/java/com/tacmed/calculator/MedDetailActivity.kt
```

Medication detail screen with separate route blocks.

---




## How to Add a New Medication

All medication data is inside:

```text
app/src/main/java/com/tacmed/calculator/Medication.kt
````

Find:

```kotlin
object MedicationRepository {
    val all = listOf( ... )
    }

```

Add a new `Medication(...)` block inside the `listOf(...)`.



### Medication Template

```kotlin
Medication(
    name = "Medication Name",
    use = "What it is used for",
    category = MedCategory.OTHER,
    contentsLabel = "100mg/10mL",
    concentrationLabel = "10mg/mL",
    concentrationMgPerMl = 10.0,
    vialVolumeMl = 10.0,
    routeDoses = listOf(
        RouteDose(
            route = "IV",
            doseMode = DoseMode.WEIGHT_BASED,
            unit = DoseUnit.MG,
            doseLowPerKg = 0.25,
            doseHighPerKg = 0.5,
            note = "Sheet: IV 0.25–0.5 mg/kg."
        ),
        RouteDose(
            route = "IM",
            doseMode = DoseMode.FIXED,
            unit = DoseUnit.MG,
            fixedDose = 50.0,
            fixedDoseHigh = 100.0,
            note = "Sheet: IM 50–100 mg."
        )
    ),
    onset = "<30s",
    peak = "~5m",
    duration = "~10m",
    hrEffect = "",
    bpEffect = "",
    rrEffect = "",
    painRelief = "",
    warning = "Follow local protocol."
),
```



## Route Dose Types

### Fixed Dose

Use this when the sheet gives a direct dose:

```text
6mg
```

```kotlin
RouteDose(
    route = "IV",
    doseMode = DoseMode.FIXED,
    unit = DoseUnit.MG,
    fixedDose = 6.0,
    note = "Sheet: IV 6 mg."
)
```

For a range:

```text
50–100mg
```

```kotlin
RouteDose(
    route = "IM",
    doseMode = DoseMode.FIXED,
    unit = DoseUnit.MG,
    fixedDose = 50.0,
    fixedDoseHigh = 100.0,
    note = "Sheet: IM 50–100 mg."
)
```

### Weight-Based Dose

Use this when the sheet gives a dose per kg:

```text
0.25–0.5 mg/kg
```

```kotlin
RouteDose(
    route = "IV",
    doseMode = DoseMode.WEIGHT_BASED,
    unit = DoseUnit.MG,
    doseLowPerKg = 0.25,
    doseHighPerKg = 0.5,
    note = "Sheet: IV 0.25–0.5 mg/kg."
)
```

For mcg/kg:

```kotlin
RouteDose(
    route = "IV",
    doseMode = DoseMode.WEIGHT_BASED,
    unit = DoseUnit.MCG,
    doseLowPerKg = 0.5,
    doseHighPerKg = 1.0,
    note = "Sheet: IV 0.5–1 mcg/kg."
)
```



### Dose With Min / Max Cap

Use this when the sheet gives both a weight dose and a dose limit:

```text
0.05–0.1 mg/kg or 3.75–10mg
```

```kotlin
RouteDose(
    route = "IV",
    doseMode = DoseMode.WEIGHT_BASED,
    unit = DoseUnit.MG,
    doseLowPerKg = 0.05,
    doseHighPerKg = 0.1,
    minDose = 3.75,
    maxDose = 10.0,
    note = "Sheet: IV 0.05–0.1 mg/kg or 3.75–10 mg."
)
```


## Medication Categories

Use one of these categories:

```kotlin
MedCategory.PAIN
MedCategory.CARDIAC
MedCategory.HEMORRHAGE
MedCategory.OTHER
```

---

## Important

Each medication must end with a comma if another medication comes after it:

```kotlin
),
```

After adding or editing medication data, rebuild the app:

```text
Build → Clean Project
Build → Rebuild Project
```

---

## Safety

Always verify all medication values against official medical protocol before real use.
