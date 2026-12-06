# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide render proposals for EIDO Select.
# Responsibility: Produce isolated engineering evidence without modifying production records.

"""Reproducible, code-native art-direction studies; synthetic content, not app captures."""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[3]
OUT = Path(__file__).parent / "proposals"
OUT.mkdir(exist_ok=True)
REG = ROOT / "app/src/main/res/font/manrope_regular.ttf"
BOLD = ROOT / "app/src/main/res/font/manrope_semibold.ttf"
logo = Image.open(ROOT / "app/src/main/res/drawable-nodpi/eido_logo.png").convert("RGB")
directions = {
    "Obsidian": ("#0B0D10", "#16191D", "#F4F6F8", "#A0A8B3", "#E4E8EC"),
    "Titanium": ("#101820", "#1B2732", "#F4F6F8", "#ADBCC8", "#A7CADF"),
    "EIDO Signature": ("#0B0D10", "#121B24", "#F4F6F8", "#A0A8B3", "#60C0E0"),
}
names = [
    ("Alexandra Fernández", "Automation & commissioning", "Nord Engineering · Madrid", "TIA Portal · OPC UA"),
    ("Daniel Becker", "Control systems architect", "Example Controls · Berlin", "PLC · Industrial networks"),
    ("Sarah Laurent", "Process engineering lead", "Example Energy · Lyon", "Process control · Safety"),
    ("Marco Silva", "Independent consultant", "Lisbon · Portugal", "Robotics · Integration"),
]

for direction, (bg, surface, fg, muted, accent) in directions.items():
    board = Image.new("RGB", (1680, 900), "#07090C")
    bd = ImageDraw.Draw(board)
    bd.text((24, 18), direction.upper(), font=ImageFont.truetype(str(BOLD), 26), fill=fg)
    bd.text(
        (24, 56),
        "ART DIRECTION STUDY / Synthetic content / 320 dp compositions",
        font=ImageFont.truetype(str(REG), 13),
        fill=muted,
    )
    for column, screen in enumerate(["Network", "Profile", "Intelligence", "Overview", "Identity & navigation"]):
        im = Image.new("RGB", (320, 760), bg)
        d = ImageDraw.Draw(im)

        def text(x, y, s, size=14, color=fg, bold=False):
            """Draw a design-board text label with the supplied typography and color."""
            s = s.replace("⌕   ", "").replace("●  ", "").replace("↗", "→")
            d.text((x, y), s, font=ImageFont.truetype(str(BOLD if bold else REG), size), fill=color)

        def line(y):
            """Draw the design-board section divider at the supplied vertical position."""
            d.line((20, y, 300, y), fill="#252B33")

        def box(x, y, w, h, fill=surface, r=8):
            """Draw a rounded design-board surface using the supplied bounds."""
            d.rounded_rectangle((x, y, x + w, y + h), radius=r, fill=fill)

        def avatar(x, y, initials, size=36):
            """Draw a synthetic initials avatar without using personal image data."""
            d.ellipse((x, y, x + size, y + size), fill=surface)
            text(x + 8, y + 8, initials, 13, accent, True)

        mark = logo.resize((25, 32))
        im.paste(mark, (20, 15))
        text(53, 21, "SELECT", 13, fg, True)
        text(282, 22, "+", 17, muted)
        line(62)
        if direction == "Titanium":
            text(20, 80, "WORKSPACE / " + screen.upper(), 10, accent, True)
            line(101)
        y = 114 if direction == "Titanium" else 88
        if screen == "Network":
            text(20, y, "Network", 30 if direction == "Obsidian" else 26, fg, True)
            box(20, y + 52, 280, 48)
            text(34, y + 65, "⌕   Search professionals", 14, muted)
            text(20, y + 116, "24 professionals", 11, muted)
            text(222, y + 116, "Name  ↓", 11, accent)
            for n, (name, role, company, skills) in enumerate(names):
                top = y + 149 + n * 105
                if direction == "Titanium":
                    box(20, top - 5, 280, 99, r=2)
                if direction == "Obsidian":
                    text(20, top, name, 17, fg, True)
                    text(20, top + 27, role, 12, muted)
                    text(20, top + 48, company, 12, muted)
                else:
                    avatar(20, top, name[0] + name.split()[-1][0])
                    text(68, top, name, 15, fg, True)
                    text(68, top + 24, role, 12, fg)
                    text(68, top + 44, company, 11, muted)
                    text(68, top + 64, skills, 11, accent)
                line(top + 92)
        elif screen == "Profile":
            avatar(20, y, "AF", 56)
            text(250, y, "•••", 18, muted)
            text(20, y + 78, "Alexandra", 30, fg, True)
            text(20, y + 115, "Fernández", 30, fg, True)
            text(20, y + 164, "Automation & commissioning", 14)
            text(20, y + 189, "Nord Engineering · Madrid", 13, muted)
            text(20, y + 216, "●  Available for projects", 11, "#83B59A")
            for n, s in enumerate(["Call", "Email", "Web", "Share"]):
                box(20 + n * 72, y + 251, 64, 44)
                text(30 + n * 72, y + 265, s, 11, accent)
            text(20, y + 324, "Overview", 12, accent, True)
            text(115, y + 324, "Expertise", 12, muted)
            text(210, y + 324, "Activity", 12, muted)
            line(y + 353)
            text(20, y + 378, "PROFESSIONAL CONTEXT", 10, muted, True)
            for n, s in enumerate(
                ["Industrial automation specialist", "supporting commissioning teams", "across European manufacturing."]
            ):
                text(20, y + 405 + 24 * n, s, 14)
            text(20, y + 508, "Industrial automation", 14, fg, True)
            text(20, y + 537, "Manufacturing · Engineering", 12, muted)
        elif screen == "Intelligence":
            text(20, y, "Intelligence", 26, fg, True)
            text(20, y + 40, "Your network, in context.", 12, muted)
            box(56, y + 90, 244, 80)
            text(70, y + 106, "Find a PLC specialist", 14)
            text(70, y + 132, "for a project in Germany.", 14)
            text(20, y + 205, "EIDO / SEARCH RESULTS", 10, accent, True)
            text(20, y + 239, "One professional has matching", 14)
            text(20, y + 263, "PLC expertise. Travel availability", 14)
            text(20, y + 287, "still needs confirmation.", 14)
            box(20, y + 335, 280, 150)
            avatar(32, y + 352, "DB")
            text(80, y + 353, "Daniel Becker", 15, fg, True)
            text(80, y + 380, "Control systems architect", 12, muted)
            text(32, y + 419, "PLC · Germany", 12, accent)
            text(32, y + 451, "View supporting evidence   ↓", 11, muted)
            box(20, 620, 280, 62)
            text(34, 640, "Ask about your network…", 12, muted)
            text(274, 636, "↑", 20, accent)
        elif screen == "Overview":
            text(20, y, "Overview", 26, fg, True)
            box(20, y + 57, 280, 176, "#001020" if direction == "EIDO Signature" else surface)
            im.paste(logo.resize((25, 32)), (252, y + 76))
            text(38, y + 86, "ALEX MORGAN", 11, accent, True)
            text(38, y + 119, "Industrial automation", 19, fg, True)
            text(38, y + 149, "Example Engineering", 13, muted)
            text(38, y + 200, "My digital card   ↗", 12, accent)
            text(20, y + 262, "24", 34, fg, True)
            text(20, y + 309, "Professionals", 11, muted)
            text(180, y + 262, "3", 34, fg, True)
            text(180, y + 309, "Follow-ups due", 11, muted)
            box(20, y + 352, 280, 54)
            text(34, y + 370, "Search with Intelligence    →", 13, accent, True)
            text(20, y + 443, "RECENT CONNECTIONS", 10, muted, True)
            for n, (name, role, _, _) in enumerate(names[:2]):
                avatar(20, y + 480 + n * 72, name[0])
                text(68, y + 479 + n * 72, name, 14, fg, True)
                text(68, y + 503 + n * 72, role, 11, muted)
        else:
            text(20, y, "One product identity", 22, fg, True)
            text(20, y + 42, "Original mark · precise spacing", 12, muted)
            box(20, y + 100, 280, 72)
            im.paste(logo.resize((28, 35)), (36, y + 118))
            text(74, y + 124, "SELECT", 15, fg, True)
            text(20, y + 210, "SECONDARY HEADER", 10, muted, True)
            text(20, y + 252, "←", 24, accent)
            im.paste(logo.resize((25, 32)), (66, y + 249))
            text(99, y + 256, "SELECT", 13, fg, True)
            text(20, y + 334, "INTERACTION LANGUAGE", 10, muted, True)
            for n, (label, color) in enumerate(
                [
                    ("Primary / EIDO blue", accent),
                    ("Availability / positive", "#83B59A"),
                    ("Evidence needs attention", "#C4A46C"),
                ]
            ):
                d.ellipse((20, y + 378 + n * 48, 28, y + 386 + n * 48), fill=color)
                text(44, y + 373 + n * 48, label, 12, color)
            text(20, y + 563, "48 dp minimum touch targets", 12, muted)
        d.rectangle((0, 704, 320, 760), fill=surface)
        line(704)
        for n, label in enumerate(["Home", "Network", "Scan", "AI", "Card"]):
            x = n * 64
            selected = n == ({"Network": 1, "Profile": 1, "Intelligence": 3, "Overview": 0}.get(screen, 2))
            if selected:
                d.rectangle((x + 18, 704, x + 46, 706), fill=accent)
            ink = accent if selected else muted
            cx = x + 32
            cy = 722
            if n == 0:
                for dx in [-7, 2]:
                    for dy in [-7, 2]:
                        d.rectangle((cx + dx, cy + dy, cx + dx + 5, cy + dy + 5), outline=ink)
            elif n == 1:
                d.ellipse((cx - 4, cy - 8, cx + 4, cy), outline=ink)
                d.arc((cx - 8, cy, cx + 8, cy + 11), 180, 360, fill=ink)
            elif n == 2:
                for dx, dy in [(-8, -8), (2, -8), (-8, 2)]:
                    d.rectangle((cx + dx, cy + dy, cx + dx + 5, cy + dy + 5), outline=ink)
                d.line((cx + 3, cy + 3, cx + 8, cy + 8), fill=ink)
            elif n == 3:
                d.polygon(
                    [
                        (cx, cy - 9),
                        (cx + 3, cy - 3),
                        (cx + 9, cy),
                        (cx + 3, cy + 3),
                        (cx, cy + 9),
                        (cx - 3, cy + 3),
                        (cx - 9, cy),
                        (cx - 3, cy - 3),
                    ],
                    outline=ink,
                )
            else:
                d.rounded_rectangle((cx - 9, cy - 6, cx + 9, cy + 6), radius=2, outline=ink)
                d.line((cx - 8, cy - 2, cx + 8, cy - 2), fill=ink)
            text(x + 8, 739, label, 9, accent if selected else muted)
        board.paste(im, (24 + column * 328, 104))
        bd.text((24 + column * 328, 874), screen, font=ImageFont.truetype(str(REG), 12), fill=muted)
        im.save(OUT / (direction.lower().replace(" ", "-") + "-" + str(column + 1) + ".png"))
    board.save(OUT / (direction.lower().replace(" ", "-") + ".png"))
