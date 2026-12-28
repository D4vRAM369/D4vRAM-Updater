[Español](README.md) · **English**

# UpdateIt-D4vRAM

Browse, install and update [D4vRAM369’s Android apps](https://github.com/D4vRAM369) from GitHub Releases in one place. No account required. Runs on Android 10 and later.

**Development build · 0.1.0-dev**. The app currently uses Spanish. English localization is scheduled for the final development phase.

<img src="docs/android/catalogo.png" alt="Android catalog" width="270"> <img src="docs/android/verificacion.png" alt="Verified PillMate APK" width="270">

## Try it out

- Search the [12-app catalog](docs/CATALOGO.md) and filter by pending updates or missing apps.
- Open an app to compare versions, expand release notes and turn individual notifications on or off.
- Schedule checks every 6, 12 or 24 hours. The first sync establishes a baseline without notifying you about older releases. Android determines the exact timing of background checks.
- Choose a light theme, include prereleases or restrict downloads to Wi-Fi. Export preferences as JSON in Backup and review a summary before restoring.
- About Dev includes contact details, support links and an optional donation guide.

## Installing apps

Under **Ajustes → Método de instalación**, automatic mode uses the native Android installer first, so you confirm without looking for a file. The first time, you need to allow UpdateIt to install apps. Files by Google and the system file manager remain as alternatives, and you can select any of the three.

If you choose Files, UpdateIt shows these steps after the download:

1. In Files, scroll down and tap **Internal storage**.
2. Open **Download**, then **UpdateIt**.
3. Tap the file named in the message.
4. Tap **Install**. If Android asks for permission for Files, turn it on and go back.

“Actualizar todo” opens the pending list. Tap the download icon for each item and confirm each installation in Android. UpdateIt checks the source, package, signing certificate, compatibility and version code. Downloaded files remain pending until Android reports an updated version. Android protections and Play Protect stay active.

## Build and test

Use JDK 17, Android SDK Platform 34 and Build Tools 36.0.0. Set ANDROID_HOME to your SDK directory.

```sh
./gradlew assembleDebug lintDebug
sh tests/check.sh
```

On Windows use `gradlew.bat` for Gradle. Find the test APK at `app/build/outputs/apk/debug/app-debug.apk`. Debug builds use a local signing key. No production release is available yet.

## Data and maintenance

The app queries the catalog repositories on GitHub. You can label each app from its detail page. Labels stay on your device and are included in backups. Installed packages are compared locally. Backups exclude credentials, APKs and other apps’ data.

[Learning guide](docs/README.md) · [Specification](SPEC.md) · [Roadmap](ROADMAP.md) · [Handoff](HANDOFF.md) · [Public sources](mockups/SOURCES.md)

The [HTML prototype](mockups/index.html) is available for design comparisons. Open it locally with its assets. It uses simulated data.
