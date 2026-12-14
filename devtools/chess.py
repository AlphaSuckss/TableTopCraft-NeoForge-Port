#!/usr/bin/env python3
"""Clicks chess board squares in the dev client: chess.py e2 e4 [...]. The board must be at BOARD, facing north
(the setblock default), with the white side to the south. The player is teleported south of it and aims at each square."""
import math, subprocess, sys, time, os
sys.path.insert(0, os.path.dirname(__file__))
from rcon import run

# TTC_BOARD=x,y,z moves the board, e.g. to where a Create Aeronautics ship carries it.
BOARD = tuple(map(float, os.environ['TTC_BOARD'].split(','))) if os.environ.get('TTC_BOARD') else (0, -60, 0)
EYE = (BOARD[0] + 0.5, BOARD[1] + 1.62, BOARD[2] + 2.4)  # feet on the ground, south of the board
TOP = 12 / 16


def square(name):
    col = ord(name[0]) - ord('a')          # a..h -> x
    row = 8 - int(name[1])                 # rank 8 is the north row (z fraction 0)
    return BOARD[0] + (col + 0.5) / 8, BOARD[1] + TOP, BOARD[2] + (row + 0.5) / 8


def click(name, eye=EYE):
    """name is a square (e2) or a world point x,y,z[@eyeX,eyeZ]."""
    if ',' in name:
        pt, _, at = name.partition('@')
        x, y, z = map(float, pt.split(','))
        if at:
            ex, ez = map(float, at.split(','))
            eye = (ex, EYE[1], ez)
    else:
        x, y, z = square(name)
    dx, dy, dz = x - eye[0], y - eye[1], z - eye[2]
    yaw = math.degrees(math.atan2(-dx, dz))
    pitch = -math.degrees(math.atan2(dy, math.hypot(dx, dz)))
    run([f'tp Tester {eye[0]} {eye[1] - 1.62} {eye[2]} {yaw:.3f} {pitch:.3f}'])
    time.sleep(0.4)
    subprocess.run(['powershell', '-NoProfile', '-File', os.path.join(os.path.dirname(__file__), 'game.ps1'), '-Do', 'rclick'],
                   check=True, capture_output=True)
    time.sleep(0.5)


if __name__ == '__main__':
    for sq in sys.argv[1:]:
        click(sq)
