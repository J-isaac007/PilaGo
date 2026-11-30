#!/usr/bin/env python3
"""Drop a pixel character into a team card.

    python embed-character.py isaac path/to/sprite.png
    python embed-character.py carryl path/to/sprite.gif      (animated GIFs keep moving)

Run it from this folder. It rewrites <name>.svg (the card the README shows) and embeds
your image inside it, so nothing else in the README has to change. Run it again with a
new image any time; the card keeps its frame, name and role.

Tip: export your sprite BIG (e.g. 16x16 art scaled up to 256x256, nearest-neighbour).
The card keeps hard pixel edges, but GitHub shows the file at normal image quality.
"""
import base64, mimetypes, pathlib, re, sys

if len(sys.argv) != 3:
    sys.exit(__doc__)

name, img = sys.argv[1].lower(), pathlib.Path(sys.argv[2])
card = pathlib.Path(__file__).resolve().parent / f"{name}.svg"
if not card.exists():
    sys.exit(f"No card called {name}.svg here. Cards: " + ", ".join(p.stem for p in card.parent.glob("*.svg")))
if not img.exists():
    sys.exit(f"Can't find the image: {img}")

mime = mimetypes.guess_type(img.name)[0] or "image/png"
data = base64.b64encode(img.read_bytes()).decode()
# the arch window is x=60..240, y=62..252; the picture sits inside it and is clipped to the arch
tag = (
    '<path d="M72 252 V152 A78 78 0 0 1 228 152 V252" fill="none" stroke="#ff5c7a" '
    'stroke-width="2" stroke-dasharray="7 6"><animate attributeName="stroke-dashoffset" '
    'values="0;-26" dur="1.4s" repeatCount="indefinite"/></path>'
    '<g><animateTransform attributeName="transform" type="translate" '
    'values="0 0;0 -5;0 0" dur="1.8s" begin="0s" repeatCount="indefinite"/>'
    f'<image x="74" y="88" width="152" height="160" preserveAspectRatio="xMidYMid meet" '
    f'style="image-rendering:pixelated" href="data:{mime};base64,{data}"/>'
    '</g>'
)

svg = card.read_text(encoding="utf-8")
new, n = re.subn(r"<!--SLOT:START-->.*?<!--SLOT:END-->", lambda _: f"<!--SLOT:START-->{tag}<!--SLOT:END-->", svg, flags=re.S)
if n != 1:
    sys.exit("Couldn't find the SLOT markers in the card. Was the file edited by hand?")
card.write_text(new, encoding="utf-8")
print(f"Done: {card.name} now shows {img.name}")
