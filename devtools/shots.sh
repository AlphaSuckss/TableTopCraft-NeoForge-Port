#!/usr/bin/env bash
# Takes the same three screenshots (close, mid, board field) and prints their file names. Arg: a label.
cd "$(dirname "$0")/.."
for v in "0.5 -59 1.9 180 38" "0.5 -58.6 6.5 180 14" "24.5 -45 2.5 0 38"; do
  python devtools/rcon.py "tp Tester $v" > /dev/null; sleep 5
  powershell -NoProfile -File devtools/game.ps1 -Do "71" > /dev/null; sleep 1.5
  echo "$1 $v -> $(ls -t table-top-craft/run/client/screenshots | head -1)"
done
