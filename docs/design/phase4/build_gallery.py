# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide build gallery for EIDO Select.
# Responsibility: Produce isolated engineering evidence without modifying production records.

"""Build the GitHub gallery and a consolidated board from unmodified app screenshots."""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

root = Path(__file__).parent
chosen = [
    ("Network", "refinement-en-network"),
    ("Professional dossier", "phase4-en-dossier"),
    ("Conversation — synthetic prose", "phase4-generated-presentation"),
    ("Overview", "refinement-en-overview"),
    ("My Card", "refinement-en-card"),
    ("Settings", "refinement-en-settings"),
]
board = Image.new("RGB", (1140, 1760), "#0B0D10")
d = ImageDraw.Draw(board)
font = ImageFont.truetype("C:/Windows/Fonts/arial.ttf", 18)
title = ImageFont.truetype("C:/Windows/Fonts/arialbd.ttf", 28)
d.text((20, 16), "EIDO SELECT / PHASE IV", font=title, fill="#F4F6F8")
d.text((20, 53), "Actual emulator captures · 360 dp · synthetic test data", font=font, fill="#A0A8B3")
for i, (label, name) in enumerate(chosen):
    im = Image.open(root / "after" / "360" / (name + ".png")).convert("RGB")
    im.thumbnail((360, 800))
    x = 20 + (i % 3) * 380
    y = 90 + (i // 3) * 835
    board.paste(im, (x, y))
    d.text((x, y + 805), label, font=font, fill="#60C0E0")
board.save(root / "overview.png")
lines = [
    "# Complete visual gallery",
    "",
    "All application captures use synthetic fixtures. "
    "Generated prose is a presentation fixture, not a native inference result."
    " Click an image to inspect its original resolution.",
    "",
]
for group in ["before", "after", "large-font"]:
    lines += ["## " + group.replace("-", " ").title(), ""]
    for folder in sorted((root / group).iterdir()):
        if not folder.is_dir():
            continue
        lines += ["### " + folder.name + " dp", ""]
        for p in sorted(folder.glob("*.png")):
            path = p.relative_to(root).as_posix()
            lines += [f"<details><summary>{p.stem}</summary>", "", f"![{p.stem}]({path})", "", "</details>", ""]
    for p in sorted((root / "review").glob(group + "-*.jpg")):
        lines += [f"![{p.stem}]({p.relative_to(root).as_posix()})", ""]
(root / "GALLERY.md").write_text("\n".join(lines), encoding="utf-8")
