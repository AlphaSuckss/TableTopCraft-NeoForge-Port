#!/usr/bin/env python3
"""Sends commands to the dev server's console (RCON on 127.0.0.1:25642): rcon.py "time set noon" "say hi"."""
import socket
import struct
import sys


def packet(i, t, body):
    data = struct.pack('<ii', i, t) + body.encode('utf8') + b'\x00\x00'
    return struct.pack('<i', len(data)) + data


def read(s):
    n = struct.unpack('<i', s.recv(4))[0]
    data = b''
    while len(data) < n:
        data += s.recv(n - len(data))
    return struct.unpack('<ii', data[:8]) + (data[8:-2].decode('utf8', 'replace'),)


def run(cmds, host='127.0.0.1', port=25642, password='studio'):
    out = []
    with socket.create_connection((host, port), timeout=60) as s:
        s.sendall(packet(1, 3, password))
        if read(s)[0] == -1:
            raise SystemExit('rcon: wrong password')
        for k, c in enumerate(cmds):
            s.sendall(packet(10 + k, 2, c))
            out.append(read(s)[2])
    return out


if __name__ == '__main__':
    for c, a in zip(sys.argv[1:], run(sys.argv[1:])):
        print(f'> {c}\n{a}' if a else f'> {c}')
