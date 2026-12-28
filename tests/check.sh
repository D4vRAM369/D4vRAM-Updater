#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -encoding UTF-8 -d "$out" app/src/main/java/io/github/d4vram369/updateit/Versions.java app/src/main/java/io/github/d4vram369/updateit/Notes.java app/src/main/java/io/github/d4vram369/updateit/Labels.java app/src/main/java/io/github/d4vram369/updateit/Quota.java tests/QuotaTest.java tests/VersionsTest.java tests/LabelsTest.java
java -ea -cp "$out" io.github.d4vram369.updateit.VersionsTest
java -ea -cp "$out" io.github.d4vram369.updateit.LabelsTest
java -ea -cp "$out" io.github.d4vram369.updateit.QuotaTest
sdk="${ANDROID_HOME:?Define ANDROID_HOME}/platforms/android-34/android.jar"
javac -encoding UTF-8 -cp "$sdk" -d "$out" app/src/main/java/io/github/d4vram369/updateit/Installer.java tests/InstallerTest.java
java -ea -cp "$out:$sdk" io.github.d4vram369.updateit.InstallerTest
