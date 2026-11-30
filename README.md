# Element Trail

An Android chemistry practice app for students aged 13–16. Learners connect symbols with element names and use the rule “atomic number increases by one” to predict the next element. The launcher works offline on the first run.

## Explore the code

[Quiz logic](app/src/main/java/com/example/elementtrail/model/QuizEngine.kt) · [PubChem API](app/src/main/java/com/example/elementtrail/data/ElementApi.kt) · [Room database](app/src/main/java/com/example/elementtrail/data/TrailDatabase.kt) · [Automated tests](app/src/test/java/com/example/elementtrail/)

## Run on a Mac

1. Unzip the project and open the **ElementTrail** directory containing `settings.gradle.kts` in Android Studio.
2. Use Android Studio Ladybug or a later version compatible with AGP 8.7.3. Set Gradle JDK to JDK 17 or 21. Install Android SDK Platform 35 and Build Tools 34.0.0 if prompted.
3. Complete Gradle sync. Select an emulator or device with Android 7.0 (API 24) or higher, choose the **app** configuration and click **Run**. First-time dependency downloads require internet.

From the project root on macOS:

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

If the archive extractor removed execute permission, run `chmod +x gradlew` once. The test report is at `app/build/reports/tests/testDebugUnitTest/index.html`. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Screens

| Screen | What the learner can do | Implementation |
| --- | --- | --- |
| Home | Begin or resume practice, see deck size, download or refresh the full deck | User-initiated HTTPS request, numeric field validation, Room cache, retry and offline feedback |
| Practice | Identify symbols or predict an element's successor, answer once, read an explanation and continue | Four distinct options, nearby distractors, no immediate target repetition when alternatives exist |
| Settings | Change the question type or confirm deletion of learning history | Saved preferences apply to the next new question. Clearing history keeps the deck and preference. |
| Progress | See correct answers, total answered, rounded accuracy and up to three frequently missed elements | Room aggregates only completed answers and orders review items by mistake frequency |

## Data and architecture

Compose Material 3 screens send events to one activity-scoped `TrailViewModel`. `TrailApplication` builds the production dependencies and the activity's factory injects the repository into the ViewModel. `StudyRepository` receives its database and network source by constructor. Tests can supply a temporary database and a controlled source. Navigation Compose manages four destinations, single-top behaviour, saved back-stack state and Android Back. Phone windows use a bottom bar. Windows at least 700 dp wide use a navigation rail.

`QuizEngine` builds questions from the available deck. Symbol recall asks for the name matching a symbol. Atomic neighbours shows an element and its atomic number. It asks for the name of the element with one additional proton. A previously displayed question keeps its original mode and choice order across navigation and app restarts.

Room stores downloaded elements, preferences and question attempts. Each saved turn includes the exact options, correct answer, explanation and first selected answer. A transaction checks the current question before writing; a second tap cannot overwrite a result or advance twice. Statistics and review lists update through Room flows.

The 10 bundled starter elements cover atomic numbers 1–10. A successful request to the [PubChem PUG REST periodic table](https://pubchem.ncbi.nlm.nih.gov/rest/pug/periodictable/JSON) expands the local deck to elements 1–36. The parser locates columns by name and checks the complete expected range before saving. A failed connection or invalid response leaves the previous deck usable. PubChem supplies element facts. The app generates questions, distractors and feedback locally.

## Ethics and accessibility

Practice is untimed and self-paced. Each answer has textual feedback. Controls have text or accessible labels, screens scroll with large fonts, and the theme follows the system light/dark setting. There is no account, analytics or public leaderboard. PubChem receives an ordinary HTTPS request when the learner chooses to download. Answers, settings and scores stay in the local Room database. Android backup is disabled, and clearing history requires confirmation.

## Tests

| File | Behaviours checked |
| --- | --- |
| QuizEngineTest | Four distinct answer choices, no immediate repeat, predecessor relationship |
| ElementApiTest | Named-column parsing, cap of 36 elements, rejection of incomplete data |
| StudyRepositoryTest | Invalid selections, duplicate taps, scoring, next-mode selection, reopening on-disk Room storage, failed refresh and clearing |
| TrailUiTest | Wrong-answer feedback, next action, mode selection, cancellation of deletion, phone practice with real Room and a controlled download, and tablet navigation with Android Back |

Tests run locally with JUnit. Room and Compose tests use Robolectric API 34. Run the app on a device or emulator to check touch interaction and the real network download.
