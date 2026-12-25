"""Render Rel Neon's sound effects as mono PCM for SoundPool."""
from math import exp, sin, tanh, tau
from pathlib import Path
import struct
import wave

OUT = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"
RATE = 22050


def note(track, beat, pitch, duration, volume, sound="bell"):
    hz = 440 * 2 ** ((pitch - 69) / 12)
    start = round(beat * RATE / 2)
    for i in range(round(duration * RATE)):
        t = i / RATE
        angle = tau * hz * t
        env = min(1, 250*t, 40*(duration-t))
        if sound == "kick":
            value = sin(angle + 15*(1-exp(-35*t))) * exp(-16*t)
        else:
            value = sin(angle + .6*sin(2*angle)*exp(-12*t)) * exp(-5*t)
        track[start+i] += env * value * volume


def save(name, track):
    OUT.mkdir(parents=True, exist_ok=True)
    with wave.open(str(OUT / (name + ".wav")), "wb") as file:
        file.setparams((1, 2, RATE, 0, "NONE", "PCM"))
        file.writeframes(b"".join(struct.pack("<h", round(30000*tanh(x))) for x in track))


for name, pitches in dict(impact=[48], skill=[72, 79, 86], reward=[74, 78, 81, 86],
                          fallen=[57, 53, 50], touch=[83]).items():
    cue = [0.] * int(RATE*(.24+.07*(len(pitches)-1)))
    for i, pitch in enumerate(pitches):
        note(cue, i*.14, pitch, .11 if name == "touch" else .23, .65,
             "kick" if name == "impact" else "bell")
    save(name, cue)
