# AIDO (native Android, Kotlin + Jetpack Compose)

Open this folder in Android Studio (Ladybug or newer, JDK 17). Let Gradle sync, then Run `app`.
If Android Studio asks about the Gradle wrapper, accept the suggested Gradle 8.9.

Status: written without access to an Android SDK, so it has NOT been compiled or run yet.
Expect a few small compile fixes on first sync.

- Data: `data/AidoRepository` is the only data entry point. `DemoAidoRepository` is sample data (labelled Demo in the UI).
  Replace it with a Firebase-backed repository in `ServiceLocator`.
- 3D assets: `res/drawable-nodpi/ic3d_*.png`. Clock faces (`clock_*_face.png`) have the hands removed; hands are drawn live.
- Logo: `LogoMark` is a placeholder vector. Swap in your real logo.
