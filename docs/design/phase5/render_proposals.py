# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide render proposals for EIDO Select.
# Responsibility: Produce isolated engineering evidence without modifying production records.

"""Reproducible synthetic design studies, not application screenshots."""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[3]
OUT = Path(__file__).parent / "proposals"
OUT.mkdir(parents=True, exist_ok=True)
FONT = ROOT / "app/src/main/res/font/manrope_regular.ttf"


def board(name, compact):
    """Render the named illustrative board; this is a design proposal, not runtime evidence."""
    image = Image.new("RGB", (1320, 1000), "#070b10")
    draw = ImageDraw.Draw(image)

    def text(x, y, value, size=17, color="#e8edf2"):
        """Draw a design-board text label with the supplied typography and color."""
        draw.text((x, y), value, font=ImageFont.truetype(str(FONT), size), fill=color)

    def panel(x, y, w, h):
        """Draw a design-board panel at the supplied coordinates."""
        draw.rounded_rectangle((x, y, x + w, y + h), radius=8, fill="#121820", outline="#303943")

    text(32, 24, "EIDO SELECT / PHASE V", 19, "#80c8e8")
    text(32, 62, name, 32)
    text(32, 110, "Synthetic design proposal • 393 dp proportions • not implemented UI", 16, "#9aa8b5")
    for x, title in [(32, "Intelligence"), (460, "Professional dossier"), (888, "Compare")]:
        panel(x, 160, 394, 784)
        text(x + 20, 183, "EIDO  /  SELECT", 15, "#80c8e8")
        text(x + 20, 229, title, 26)
    panel(48, 280, 362, 100)
    text(64, 297, "PLC specialists in Germany", 19)
    text(64, 341, "Local interpretation → search engine", 13, "#9aa8b5")
    text(52, 402, "MANDATORY", 12, "#9aa8b5")
    text(52, 430, "PLC ×     Germany ×", 18, "#80c8e8")
    text(52, 466, "PREFERRED   English ×", 15)
    text(52, 515, "2 professionals • recorded evidence", 15, "#9aa8b5")
    height = 128 if compact else 178
    for index, person in enumerate(["Ada Fischer", "Jonas Weber"]):
        y = 557 + index * (height + 16)
        panel(48, y, 362, height)
        text(64, y + 14, person, 21)
        text(64, y + 48, "Automation engineer · Synthetic Labs", 13)
        text(64, y + 77, "Germany  /  PLC", 15, "#9aa8b5")
        text(64, y + 101, "2/3 requested criteria supported", 13, "#80c8e8")
    text(480, 292, "Ada Fischer", 28)
    text(480, 339, "Automation engineer", 18)
    text(480, 377, "Overview     Expertise     Activity", 15, "#80c8e8")
    text(480, 432, "Competency matrix", 23)
    for i, (label, value, source) in enumerate(
        [
            ("Skill", "PLC", "Verified"),
            ("Language", "English", "Self-reported"),
            ("Availability", "Not recorded", "Unknown"),
            ("Certification", "Not recorded", "Unknown"),
        ]
    ):
        y = 484 + i * 92
        draw.line((480, y + 80, 834, y + 80), fill="#303943")
        text(480, y, label, 14, "#9aa8b5")
        text(480, y + 28, value, 18)
        text(660, y + 28, source, 13, "#80c8e8" if source == "Verified" else "#9aa8b5")
    text(908, 292, "Same criteria, visible gaps", 18)
    text(908, 334, "Swipe columns →", 14, "#9aa8b5")
    text(908, 391, "Criterion", 14)
    text(1044, 391, "Ada", 17)
    text(1168, 391, "Jonas", 17)
    for i, (label, a, b) in enumerate(
        [
            ("PLC", "Verified", "Reported"),
            ("Germany", "Reported", "Reported"),
            ("English", "Unknown", "Reported"),
            ("Coverage", "2/3", "3/3"),
        ]
    ):
        y = 453 + i * 96
        draw.line((908, y - 18, 1264, y - 18), fill="#303943")
        text(908, y, label, 15)
        text(1044, y, a, 14)
        text(1168, y, b, 14)
    text(908, 873, "Unknown ≠ inability", 16, "#9aa8b5")
    image.save(OUT / ("signature-command.png" if compact else "signature-cards.png"))


board("A / Signature command — selected", True)
board("B / Signature cards — lower information density", False)
