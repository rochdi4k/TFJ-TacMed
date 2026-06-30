# Contributing Guide

Thank you for your interest in contributing to TFJ TacMed Android.

This project is a native Android tactical medication calculator built with Kotlin and Android Studio. It is inspired by Arma 3 Advanced Combat Medicine mod gameplay and focuses on route-specific medication calculations, especially where IV and IM doses differ.

Because this app deals with medication-reference data, contributions must be careful, documented, and reviewed.

---

## Project Setup

Clone the repository:

```bash
git clone https://github.com/rochdi4k/TFJ-TacMed-Android.git
```

Enter the project folder:

```bash
cd TFJ-TacMed-Android
```

Open the project in Android Studio:

```text
File → Open
```

Select the folder containing:

```text
settings.gradle
build.gradle
gradle.properties
app/
```

Then run:

```text
Build → Clean Project
Build → Rebuild Project
Run
```

---

## Project Structure

```text
settings.gradle
build.gradle
gradle.properties
app/build.gradle
app/src/main/AndroidManifest.xml
app/src/main/java/com/tacmed/calculator/MainActivity.kt
app/src/main/java/com/tacmed/calculator/MedAdapter.kt
app/src/main/java/com/tacmed/calculator/MedDetailActivity.kt
app/src/main/java/com/tacmed/calculator/Medication.kt
app/src/main/res/
```

---

## Main Files

### `Medication.kt`

Contains medication data and dose calculation logic.

Edit this file when adding or correcting:

- Medication name
- Use case
- Category
- Contents
- Concentration
- Route dose
- Onset
- Peak
- Duration
- HR / BP / RR effects
- Pain relief label

### `MainActivity.kt`

Main app screen.

Handles:

- Weight input
- Search
- Category filtering
- Medication list

### `MedDetailActivity.kt`

Medication detail screen.

Shows route-specific dose calculations.

### `MedAdapter.kt`

Medication card adapter for the RecyclerView list.

---

## Adding a New Medication

Add new medications inside:

```text
app/src/main/java/com/tacmed/calculator/Medication.kt
```

Example:

```kotlin
Medication(
    name = "Example Medication",
    use = "Example use case",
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
        )
    ),
    onset = "<30s",
    peak = "~5m",
    duration = "~10m"
),
```

---

## Dose Types

### Fixed Dose

Use when the sheet gives a direct dose.

```kotlin
RouteDose(
    route = "IV",
    doseMode = DoseMode.FIXED,
    unit = DoseUnit.MG,
    fixedDose = 6.0,
    note = "Sheet: IV 6 mg."
)
```

### Fixed Dose Range

Use when the sheet gives a dose range.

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

Use when the sheet gives a dose per kilogram.

```kotlin
RouteDose(
    route = "IV",
    doseMode = DoseMode.WEIGHT_BASED,
    unit = DoseUnit.MG,
    doseLowPerKg = 0.05,
    doseHighPerKg = 0.1,
    note = "Sheet: IV 0.05–0.1 mg/kg."
)
```

### Dose With Minimum and Maximum Limits

Use when the sheet gives both a weight-based value and a dose limit.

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

---

## Medication Data Rules

Medication changes must include:

- The source of the value
- The route
- The unit
- The concentration
- The vial or ampule volume
- Any min or max dose cap
- A clear note explaining the source value

Do not add medication values from memory.

Do not guess unclear sheet values.

If a value is unclear, mark it for review instead of silently adding it.

---

## Code Style

Use:

- Kotlin
- Clear variable names
- Small functions
- Existing project structure
- Existing dark UI style

Avoid:

- Unused dependencies
- Large unrelated rewrites
- Hardcoded UI hacks
- Removing safety warnings
- Mixing unrelated features in one pull request

---

## Before Submitting a Pull Request

Check that:

- The app builds successfully.
- The app starts without crashing.
- Search works.
- Category filters work.
- Medication detail screen opens.
- Dose calculations still display.
- Route-specific IV / IM values display correctly.
- No safety notice was removed.

---

## Pull Request Format

Use this format:

```md
## Summary

Describe what changed.

## Type of Change

- [ ] Bug fix
- [ ] Medication data update
- [ ] UI improvement
- [ ] Calculation logic update
- [ ] Documentation update
- [ ] Security or safety fix

## Medical Data Source

List the source used for medication values.

## Testing

Explain how you tested the change.

## Safety Notes

Mention any possible medical-reference concerns.
```

---

## Issues

When opening an issue, include:

- What happened
- What you expected
- Screenshots if possible
- Android device or emulator used
- Android Studio / Gradle logs
- Medication name, if related
- Weight value used, if related to dose calculation

---

## Security and Safety

Do not submit:

- Real patient data
- Private medical records
- Secrets or API keys
- Keystore files
- Unsafe medication claims

See `SECURITY.md` for security reporting.
