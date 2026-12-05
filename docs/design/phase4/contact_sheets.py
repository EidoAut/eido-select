# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide contact sheets for EIDO Select.
# Responsibility: Produce isolated engineering evidence without modifying production records.

"""Contact sheets preserve source screenshots unchanged; requires Pillow."""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import sys

root = Path(__file__).parent
group = sys.argv[1] if len(sys.argv) > 1 else "after"
files = sorted((root / group).rglob("*.png"))
out = root / "review"
out.mkdir(exist_ok=True)
font = ImageFont.truetype("C:/Windows/Fonts/arial.ttf", 13)
for start in range(0, len(files), 12):
    sheet = Image.new("RGB", (1280, 1710), "#15181D")
    d = ImageDraw.Draw(sheet)
    for i, p in enumerate(files[start : start + 12]):
        im = Image.open(p).convert("RGB")
        im.thumbnail((308, 520))
        x = (i % 4) * 320
        y = (i // 4) * 570
        sheet.paste(im, (x + (320 - im.width) // 2, y))
        name = str(p.relative_to(root / group))
        d.text((x + 4, y + 524), name[:43], font=font, fill="white")
        if len(name) > 43:
            d.text((x + 4, y + 542), name[43:], font=font, fill="white")
    sheet.save(out / f"{group}-{start // 12 + 1:02}.jpg", quality=88)
print(f"{len(files)} captures; {(len(files) + 11) // 12} sheets")
