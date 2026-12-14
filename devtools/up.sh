#!/usr/bin/env bash
# Starts the test server (127.0.0.1:25641, RCON 25642 pw studio) and waits until it is up. Extra args go to Gradle.
cd "$(dirname "$0")/.."
# Uses JAVA_HOME (Java 21) if set, otherwise whatever java Gradle finds.
[ -n "$JAVA_HOME" ] && export PATH="$JAVA_HOME/bin:$PATH"
./gradlew :table-top-craft:runServer "$@" > run-server.log 2>&1 &
for i in $(seq 1 300); do
  grep -q "Done (" run-server.log 2>/dev/null && { echo up; exit 0; }
  grep -q -E "BUILD FAILED|Crash report" run-server.log 2>/dev/null && { grep -E "error|BUILD FAILED|Crash|Caused by|Exception" run-server.log | head -20; exit 1; }
  sleep 1
done
echo timeout; exit 1
