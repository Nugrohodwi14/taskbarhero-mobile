"""Render Rel Neon's original 8-bar loop and cues, mono PCM for SoundPool."""
from math import exp, sin, tanh, tau
from pathlib import Path
from random import Random
import struct
import wave

OUT = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"
RATE = 22050
rng = Random(8)


def note(track, beat, pitch, duration, volume, sound="bell"):
    hz = 440 * 2 ** ((pitch - 69) / 12)
    start = round(beat * RATE / 2)
    for i in range(round(duration * RATE)):
        t = i / RATE
        angle = tau * hz * t
        env = min(1, 250*t, 40*(duration-t))
        if sound == "hat":
            value = rng.uniform(-1, 1) * exp(-65*t)
        elif sound == "kick":
            value = sin(angle + 15*(1-exp(-35*t))) * exp(-16*t)
        elif sound == "bass":
            value = (sin(angle) + .25*sin(2*angle)) * exp(-3*t)
        else:
            value = sin(angle + .6*sin(2*angle)*exp(-12*t)) * exp(-5*t)
        track[(start+i) % len(track)] += env * value * volume


def save(name, track):
    OUT.mkdir(parents=True, exist_ok=True)
    with wave.open(str(OUT / (name + ".wav")), "wb") as file:
        file.setparams((1, 2, RATE, 0, "NONE", "PCM"))
        file.writeframes(b"".join(struct.pack("<h", round(30000*tanh(x))) for x in track))


loop = [0.] * (RATE * 16)
for bar, (root, melody) in enumerate([
    (38, [69, 72, 76, 74]), (34, [65, 69, 72, 69]),
    (41, [72, 76, 79, 76]), (36, [67, 64, 62, 67]),
    (38, [69, 72, 77, 76]), (34, [74, 72, 69, 65]),
    (43, [70, 74, 77, 74]), (36, [72, 67, 64, 62])
]):
    b = 4*bar
    for j, key in enumerate(melody):
        at = b + (0, .75, 1.5, 2.75)[j]
        note(loop, at, key, .72, .28)
        note(loop, at+.75, key, .45, .065)
        note(loop, b+j+.5, 0, .09, .095, "hat")
    for offset in (0, 2):
        note(loop, b+offset, 31, .28, .37, "kick")
        note(loop, b+offset, root, .78, .36, "bass")
    note(loop, b+3.5, root+7, .23, .18, "bass")
save("rails", loop)
for name, pitches in dict(impact=[48], skill=[72, 79, 86], reward=[74, 78, 81, 86],
                          fallen=[57, 53, 50], touch=[83]).items():
    cue = [0.] * int(RATE*(.24+.07*(len(pitches)-1)))
    for i, pitch in enumerate(pitches):
        note(cue, i*.14, pitch, .11 if name == "touch" else .23, .65,
             "kick" if name == "impact" else "bell")
    save(name, cue)
