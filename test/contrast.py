"""Contrast regression for native UI role pairs, independent of a device."""
from pathlib import Path
import re

source = (Path(__file__).resolve().parents[1] / "src/Ui.java").read_text(encoding="utf-8")
colors = dict(re.findall(r"([A-Z]+)=0xff([0-9a-f]{6})", source))

def luminance(rgb):
    components = [value / 255 for value in bytes.fromhex(rgb)]
    linear = [v / 12.92 if v <= .04045 else ((v + .055) / 1.055) ** 2.4 for v in components]
    return sum(k * v for k, v in zip((.2126, .7152, .0722), linear))

for fg, bg, minimum in [
    ("TITLE", "BASE", 4.5), ("TITLE", "CARD", 4.5), ("TITLE", "TONAL", 4.5),
    ("MUTED", "CARD", 4.5), ("ACCENT", "CARD", 4.5), ("INK", "ACCENT", 4.5),
    ("ERROR", "CARD", 4.5), ("RING", "TONAL", 3),
]:
    a, b = sorted(luminance(colors[c]) for c in [fg, bg])
    ratio = (b + .05) / (a + .05)
    print(f"{fg} on {bg} {ratio:.2f} to 1")
    assert ratio >= minimum
