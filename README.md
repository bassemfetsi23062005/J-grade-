# J-Grade

Offline academic grade calculator for Master's students at Université de Jijel
(SI, IA, Science des Données, RSD — 2025–2026 curricula). Developed by **Bassem Fetsi**.

## Status

The domain code (curriculum, calculation engine, backup format) passed 26 unit tests with the
Kotlin 2.0.21 compiler. **The Android app itself has not yet been compiled or run on a device.**
The first Gradle build (locally or in GitHub Actions) is its first compile check.

## Build

Requirements: JDK 17, Android SDK 35 (Android Studio Ladybug or newer).

    ./gradlew testDebugUnitTest          # unit tests
    ./gradlew assembleDebug              # app/build/outputs/apk/debug/
    ./gradlew connectedDebugAndroidTest  # database tests, needs a device or emulator
    ./gradlew assembleRelease            # signed when a key is configured

Min SDK 26, target SDK 35. AGP 8.7.3, Gradle 8.11.1, Kotlin 2.0.21.

## Signing

Create the key once:

    keytool -genkeypair -v -keystore jgrade-release.jks -alias jgrade \
      -keyalg RSA -keysize 4096 -validity 10000

**Back up the keystore and its passwords.** An update signed with another key cannot be
installed over the old app; users would have to uninstall it and would lose their grades.

Local builds: copy `keystore.properties.example` to `keystore.properties` and fill it in.

GitHub Actions: in *Settings → Secrets and variables → Actions* add

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | output of `base64 -w0 jgrade-release.jks` |
| `KEYSTORE_PASSWORD` | store password |
| `KEY_ALIAS` | `jgrade` |
| `KEY_PASSWORD` | key password |

## Publish a release

    git tag v1.0.0
    git push origin v1.0.0

The workflow tests, builds, signs and attaches `J-Grade-v1.0.0.apk` to a GitHub Release.
Distribute only that signed APK. The debug APK is for testing: it is a separate app
(`.debug` suffix) and its signature changes between CI runs.

For each later version raise `versionCode` and `versionName` in `app/build.gradle.kts`.

## Data safety

- Every valid keystroke is written to Room. Rows are keyed by stable subject ids
  (`si.s1.algo`); never change or reuse an id.
- Schema changes need a Room `Migration`. Never enable destructive migration.
  Commit the generated `app/schemas/` folder.
- Cloud backup is disabled; users back up with the JSON export.
- Uninstalling the app or clearing its storage deletes the data.

## Calculation rules

- Missing marks are never counted as zero. Averages use completed subjects only and are
  labelled *provisional* until every subject, including the elective, is complete.
- Annual and overall averages weight available semesters by their coefficients (18 each).
- Pass/fail uses full precision; display is rounded to two decimals.
- Required marks are rounded up.

## Evaluation settings to verify

The curriculum supplied did not say which subjects have TD, TP or both, nor each subject's
teaching unit. Defaults are therefore:

- **CC 40 % + Exam 60 %** for regular subjects (CC = generic continuous assessment).
- **Exam 100 %** for electives, research methodology and PFE/Mémoire.
- **No teaching unit** shown.

Check coefficient-1 subjects (DevOps, project management, Réseaux avancés, IoT introduction)
against the official programme. Fix defaults in `domain/Curriculum.kt`
(for example `Subject("si.s1.algo", "…", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF)`).
Users can also change a subject in the app with *Configurer*. Marks are stored per component,
so a mark entered as CC is not moved to TD or TP when the configuration changes.

## Structure

    app/src/main/java/com/bassemfetsi/jgrade/
      domain/  models, curriculum, calculation engine, backup format (pure Kotlin)
      data/    Room, DataStore, repository
      di/      Hilt module
      ui/      Compose screens and ViewModel (MVVM)
      export/  PDF summary

To add a specialization or subject, edit `Curriculum.kt` (and add its description in `ui/HomeScreens.kt`).
The curriculum tests assume 18 coefficients and 30 credits per semester.

## Device checklist before releasing

- [ ] Install the signed APK; enter grades; force-stop; reboot; confirm they remain.
- [ ] Install a higher `versionCode` over it; confirm grades remain.
- [ ] Export, reset, restore.
- [ ] Airplane mode; French and Arabic (RTL); light and dark.
- [ ] Small screen with the keyboard open; save and share the PDF.
