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

D4vRAM-Updater does not install apps itself: it downloads, verifies and takes you to the APK so you can open it with Files by Google or the system file manager. Under **Ajustes → Método de instalación**, automatic mode uses Files when available. It does not ask for the permission to install apps because, with it, Play Protect blocked the app.

With Files, D4vRAM-Updater shows these steps after the download:

1. In Files, scroll down and tap **Internal storage**.
2. Open **Download**, then **D4vRAM-Updater**.
3. Tap the file named in the message.
4. Tap **Install**. If Android asks for permission for Files, turn it on and go back.

Without Files, the app opens Downloads in your file manager: open the **D4vRAM-Updater** folder, tap the APK and tap **Install**.

“Actualizar todo” opens the pending list. Tap the download icon for each item and install each APK from your file manager. D4vRAM-Updater checks the source, package, signing certificate, compatibility and version code. Downloaded files remain pending until Android reports an updated version. Android protections and Play Protect stay active.

## Download

Get the APK from [Releases](https://github.com/D4vRAM369/D4vRAM-Updater/releases/latest) and open it on your phone. Android asks for permission to install from your browser or file manager.

SHA-256 fingerprint of the signing certificate:

```text
f55b2d0f229fd92ebf7aa88f09781a4c1354a86ba58721f29119e30f9ca66945
```

## Status labels

Under each app's name you will see one or more labels. They tell you where the project stands, so you know what to expect before installing it or while using it. The app shows them in Spanish.

| Label | Meaning | What it means for you |
| --- | --- | --- |
| Activa (active) | I am still working on it | Expect improvements and fixes |
| Experimental | It is being tested | It may fail or change a lot between versions |
| Solo correcciones (fixes only) | I fix bugs but add no features | What you see is what you will keep getting |
| En pausa (paused) | Development is on hold for now | You can use it, but updates will take a while |
| Mantenimiento inactivo (unmaintained) | I am not maintaining it | If something breaks, it may not get fixed |
| Vieja (old) | It is an older project | It may work less well on recent Android versions |
| Reemplazada (replaced) | Another app takes its place | You are better off moving to the new one |
| Archivada (archived) | The project is closed | There will be no more versions |

Labels can be combined. For example, “Vieja · Experimental” is an older project that never left testing.

### Who sets them and why they change

I set them, as the author of the apps. Projects change over time: a paused app may become active again, an experimental one may mature, and another may be replaced. When that happens, I change its label.

**The change reaches everyone who has D4vRAM-Updater**, with nothing to install. You will see it at the next check, which runs once a day or when you tap “Comprobar”. If you have alerts turned on, you also get a notification.

Labels only inform: they never remove, block or update any app. You decide what to install and what to keep.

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
