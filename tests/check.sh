#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -encoding UTF-8 -d "$out" app/src/main/java/io/github/d4vram369/updateit/Versions.java tests/VersionsTest.java
java -ea -cp "$out" io.github.d4vram369.updateit.VersionsTest
