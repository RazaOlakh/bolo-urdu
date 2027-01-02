"""Contrast regression for native UI role pairs, independent of a device."""
from pathlib import Path
import re

source = (Path(__file__).resolve().parents[1] / "src/Ui.java").read_text(encoding="utf-8")
pairs = dict((name, (light, dark)) for name, light, dark in re.findall(
    r"([a-zA-Z]+)=light\?0xff([0-9a-f]{6}):0xff([0-9a-f]{6})", source
))

def luminance(rgb):
    components = [value / 255 for value in bytes.fromhex(rgb)]
    linear = [v / 12.92 if v <= .04045 else ((v + .055) / 1.055) ** 2.4 for v in components]
    return sum(k * v for k, v in zip((.2126, .7152, .0722), linear))

for theme, index in [("Light", 0), ("Dark", 1)]:
    for fg, bg, minimum in [
        ("title", "base", 4.5), ("title", "card", 4.5), ("title", "tonal", 4.5),
        ("title", "nav", 4.5), ("muted", "card", 4.5), ("accent", "card", 4.5),
        ("ink", "accent", 4.5), ("error", "card", 4.5), ("ready", "base", 4.5),
        ("accent", "tonal", 3),
    ]:
        a, b = sorted(luminance(pairs[c][index]) for c in [fg, bg])
        ratio = (b + .05) / (a + .05)
        print(f"{theme} {fg} on {bg} {ratio:.2f} to 1")
        assert ratio >= minimum
