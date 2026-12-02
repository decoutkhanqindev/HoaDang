"""Sinh tiếng tạm (tổng hợp, không vướng bản quyền) cho SoundManager tới khi có tiếng pháp khí thật.

Chạy: python tools/sounds/make_placeholder_sounds.py
Ra: core/platform/src/androidMain/res/raw/<mã tiếng>.wav (PCM 16-bit, mono, 22 050 Hz).
Danh sách mã tiếng: docs/spec/shared-platform.md, quyết định 14.
"""

import math
import random
import struct
import wave
from pathlib import Path

RATE = 22050
OUT = Path(__file__).resolve().parents[2] / "core/platform/src/androidMain/res/raw"


def strike(freqs, tau, seconds, noise=0.0, seed=0):
    rng = random.Random(seed)
    samples = []
    for n in range(int(RATE * seconds)):
        t = n / RATE
        attack = min(1.0, t / 0.002)
        tone = sum(amp * math.sin(2 * math.pi * f * t) * math.exp(-t / (tau * decay)) for f, amp, decay in freqs)
        click = noise * rng.uniform(-1, 1) * math.exp(-t / 0.004)
        samples.append(attack * tone + click)
    return samples


def mix(parts, seconds):
    out = [0.0] * int(RATE * seconds)
    for start, samples in parts:
        offset = int(RATE * start)
        for i, s in enumerate(samples):
            if offset + i < len(out):
                out[offset + i] += s
    return out


def write(name, samples):
    peak = max(abs(s) for s in samples) or 1.0
    frames = b"".join(struct.pack("<h", int(s / peak * 0.85 * 32767)) for s in samples)
    with wave.open(str(OUT / f"{name}.wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(frames)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    mo_large = strike([(440, 1.0, 1.0), (1090, 0.45, 0.6)], 0.14, 0.7, noise=0.5, seed=2)
    sounds = {
        "mo_small": strike([(880, 1.0, 1.0), (1960, 0.4, 0.6)], 0.06, 0.4, noise=0.6, seed=1),
        "mo_large": mo_large,
        "mo_bamboo": strike([(1420, 1.0, 1.0), (3150, 0.5, 0.5)], 0.035, 0.3, noise=0.9, seed=3),
        "mo_three": mix([(0.0, mo_large), (0.75, mo_large), (1.5, mo_large)], 2.3),
        "bell_small": strike([(1050, 1.0, 1.0), (2520, 0.5, 0.7), (4100, 0.25, 0.4)], 0.8, 2.5, seed=4),
        "bell_family": strike([(523, 1.0, 1.0), (1255, 0.5, 0.7), (2040, 0.3, 0.5)], 1.4, 4.0, seed=5),
        "bell_temple": strike([(220, 1.0, 1.0), (440, 0.6, 0.8), (607, 0.4, 0.6), (1188, 0.25, 0.4)], 2.8, 8.0, seed=6),
        "khanh": strike([(1480, 1.0, 1.0), (3700, 0.45, 0.6), (5230, 0.2, 0.4)], 1.1, 3.0, seed=7),
        "bead": strike([(2200, 1.0, 1.0), (4800, 0.3, 0.5)], 0.015, 0.12, noise=0.7, seed=8),
    }
    for name, samples in sounds.items():
        write(name, samples)
        print(name, f"{len(samples) / RATE:.2f}s")


if __name__ == "__main__":
    main()
