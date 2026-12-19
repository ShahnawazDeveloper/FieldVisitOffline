# Field Visit Offline

Native Android app for field agents to record shop visits when the network is unreliable.

## Architecture

The app follows a small Clean Architecture layout with MVVM at the presentation boundary:

```text
presentation/visits  Compose screens, UI state, and ViewModel
domain               Visit model, repository contract, and use cases
data                 Room persistence, remote sync source, repository implementation
worker               WorkManager sync worker
di                   Hilt bindings and database providers
```

The UI depends on use cases and domain models, while data implementations provide the repository contract. Hilt wires the database, repository, ViewModel, and WorkManager worker. The Compose previews use sample domain data and do not need Android services.

## Included

- Today's visits screen and a form for shop name, outcome, and note.
- Room persistence. Visits are stored locally before upload and remain after app restarts.
- WorkManager schedules uploads when connectivity is available and retries `IOException` failures using its retry policy.
- A local fake upload source that can be replaced with an HTTP implementation.
- Optional shop-front photo capture. Photos are stored in app-private files and their content URI is saved with the visit.
- Unit tests for ViewModel state/actions, input normalization, local persistence mapping, today's visit filtering, sync success/failure, retry classification, and optional photo persistence.

## Run

1. Open this directory in Android Studio (Gradle wrapper included; JDK 25 is configured for the wrapper).
2. Let Gradle sync and install any requested Android SDK platform/build tools.
3. Select an emulator or device and run the `app` configuration.

To preview the UI without an emulator, open `presentation/visits/VisitsScreen.kt` and use **Split** or **Design**. The file contains previews for both screens.

Terminal commands:

```bash
./gradlew :app:installDebug
./gradlew :app:testDebugUnitTest
```

## Sync stub and next steps

`FakeVisitRemoteDataSource` currently accepts uploads locally. Replace its Hilt binding with an HTTP-backed implementation when an API is available. Mark visits synced only after server confirmation and surface retryable transport failures as `IOException`.

Next: add API authentication and idempotency; test worker execution and persistence across process recreation; record a short emulator demo and link it here.

**Demo recording:** pending.
