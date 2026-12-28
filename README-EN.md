[Español](README.md) · **English**

<p align="center"><img src="images/icono.png" alt="D4vRAM-Updater icon" width="160"></p>

# D4vRAM-Updater

Browse, install and update [D4vRAM369’s Android apps](https://github.com/D4vRAM369) from GitHub Releases in one place. No account required. Runs on Android 10 and later.

The app currently uses Spanish. English localization is planned for later.

<img src="images/catalogo.png" alt="Android catalog" width="270"> <img src="images/notas.png" alt="Release notes with images" width="270">

## Try it out

- Search the app catalog and filter by pending updates or missing apps.
- Open an app to compare versions, expand release notes and turn individual notifications on or off.
- Schedule checks every 6, 12 or 24 hours. The first sync establishes a baseline without notifying you about older releases. Android determines the exact timing of background checks.
- Choose a light theme, include prereleases or restrict downloads to Wi-Fi. Export preferences as JSON in Backup and review a summary before restoring.
- About Dev includes contact details, support links and an optional donation guide.

## Installing apps

Under **Ajustes → Método de instalación**, automatic mode uses the native Android installer first, so you confirm without looking for a file. The first time, you need to allow D4vRAM-Updater to install apps. Files by Google and the system file manager remain as alternatives, and you can select any of the three.

If you choose Files, D4vRAM-Updater shows these steps after the download:

1. In Files, scroll down and tap **Internal storage**.
2. Open **Download**, then **D4vRAM-Updater**.
3. Tap the file named in the message.
4. Tap **Install**. If Android asks for permission for Files, turn it on and go back.

“Actualizar todo” opens the pending list. Tap the download icon for each item and confirm each installation in Android. D4vRAM-Updater checks the source, package, signing certificate, compatibility and version code. Downloaded files remain pending until Android reports an updated version. Android protections and Play Protect stay active.

## Download

Get the APK from [Releases](https://github.com/D4vRAM369/D4vRAM-Updater/releases/latest) and open it on your phone. Android asks for permission to install from your browser or file manager.

SHA-256 fingerprint of the signing certificate:

```text
f55b2d0f229fd92ebf7aa88f09781a4c1354a86ba58721f29119e30f9ca66945
```

## Status labels

Each app can carry one or more labels showing where the project stands. **I set them myself, as the author**, so you know what to expect before installing. The app shows them in Spanish.

| Label | Meaning |
| --- | --- |
| Activa (active) | I am still working on it |
| Experimental | It is being tested and may change or fail |
| Solo correcciones (fixes only) | I fix bugs but add no new features |
| En pausa (paused) | Development is on hold for now |
| Mantenimiento inactivo (unmaintained) | I am not maintaining it |
| Vieja (old) | It is an older project |
| Reemplazada (replaced) | Another app takes its place |
| Archivada (archived) | The project is closed |

When I change a label, every installation picks it up at its next check: once a day, or when you tap “Comprobar”. If you have alerts turned on, you also get a notification.

Labels are informative: they never block installs or updates. Only I can change them, and anyone can read them in their [public repository](https://github.com/D4vRAM369/D4vRAM-Updater-labels).

## Build and test

Use JDK 17, Android SDK Platform 34 and Build Tools 36.0.0. Set ANDROID_HOME to your SDK directory.

```sh
./gradlew assembleDebug lintDebug
sh tests/check.sh
```

On Windows use `gradlew.bat` for Gradle. Find the test APK at `app/build/outputs/apk/debug/app-debug.apk`. Debug builds use a local signing key and cannot update the published version.

## Data and maintenance

The app queries the catalog repositories on GitHub. New apps are discovered daily from public repositories that publish an APK. The app checks for news once a day and allows four manual checks every 24 hours. Installed packages are compared locally. Backups exclude credentials, APKs and other apps’ data.

The [HTML prototype](mockups/index.html) is available for design comparisons. Open it locally with its assets. It uses simulated data.

## License

[GPL-3.0](LICENSE).
