#!/usr/bin/env bash
# Opens F3, takes five screenshots a few seconds apart and stitches their FPS lines into $1 (a png path).
cd "$(dirname "$0")/.."
powershell -NoProfile -File devtools/game.ps1 -Do "72" > /dev/null
for i in 1 2 3 4 5; do sleep 3; powershell -NoProfile -File devtools/game.ps1 -Do "71" > /dev/null; sleep 1; done
powershell -NoProfile -File devtools/game.ps1 -Do "72" > /dev/null
python -c "
import glob, os, sys
from PIL import Image
fs = sorted(glob.glob('table-top-craft/run/client/screenshots/*.png'), key=os.path.getmtime)[-5:]
out = Image.new('RGB', (420, 200))
for i, f in enumerate(fs): out.paste(Image.open(f).crop((0, 40, 420, 80)), (0, i * 40))
out.save(sys.argv[1])" "$1"
