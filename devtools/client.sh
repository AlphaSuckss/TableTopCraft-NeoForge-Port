#!/usr/bin/env bash
# Restarts only the dev client (the server keeps running) and waits until it has joined. Extra args go to Gradle,
# e.g. -Ptest_mods=iris (Sodium + Iris) or -Ptest_mods=none.
cd "$(dirname "$0")/.."
# Uses JAVA_HOME (Java 21) if set, otherwise whatever java Gradle finds.
[ -n "$JAVA_HOME" ] && export PATH="$JAVA_HOME/bin:$PATH"
powershell -NoProfile -File devtools/close.ps1 -Run client > /dev/null
while powershell -NoProfile -File devtools/game.ps1 -Do "" > /dev/null 2>&1; do sleep 1; done
before=$(grep -c "joined the game" run-server.log)
./gradlew :table-top-craft:runClient "$@" > run-client.log 2>&1 &
for i in $(seq 1 300); do
  [ "$(grep -c 'joined the game' run-server.log)" -gt "$before" ] && { sleep 6; echo joined; exit 0; }
  grep -q -E "BUILD FAILED|Crash report|Exception in thread \"Render" run-client.log && { grep -E "error:|BUILD FAILED|Crash|Caused by" run-client.log | head -15; exit 1; }
  sleep 2
done
echo timeout; exit 1
