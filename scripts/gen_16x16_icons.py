#!/usr/bin/env python3
"""
Generates all 116 crisp 16x16 Minecraft-style RGBA pixel-art inventory icons
for Naruto-Mod under src/main/resources/assets/narutomod/textures/item/
(excluding *_3d.png which remain untouched), plus a 4x nearest-neighbor
labeled contact sheet for visual verification.
"""

import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX_ITEM = os.path.join(ROOT, "src", "main", "resources", "assets", "narutomod", "textures", "item")
CONTACT_SHEET_PATH = (
    "/home/antigravity/.gemini/jetski/brain/v1/default/"
    "jetski_remote_agents_3p_devbox/03395055-9e04-48c3-ab70-c35d106cc174/"
    "scratch/icon_contact_sheet.png"
)


def rgba(hex_str, alpha=255):
    h = hex_str.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), alpha)


TRANSPARENT = (0, 0, 0, 0)


def new_canvas():
    return Image.new("RGBA", (16, 16), TRANSPARENT)


def draw_grid(grid_rows, palette):
    """Build a 16x16 RGBA image from 16 strings of 16 chars."""
    assert len(grid_rows) == 16, f"Expected 16 rows, got {len(grid_rows)}"
    img = new_canvas()
    px = img.load()
    for y, row in enumerate(grid_rows):
        assert len(row) == 16, f"Row {y} length {len(row)} != 16: {row!r}"
        for x, ch in enumerate(row):
            if ch in (".", " "):
                continue
            px[x, y] = palette[ch]
    return img


def put_pixels(img, coords, color):
    px = img.load()
    for x, y in coords:
        if 0 <= x < 16 and 0 <= y < 16:
            px[x, y] = color


def add_outline(img, outline_color):
    """Adds a 1px dark outline (4-connected) around non-transparent pixels."""
    src = img.copy()
    spx = src.load()
    dpx = img.load()
    for y in range(16):
        for x in range(16):
            if spx[x, y][3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and spx[nx, ny][3] > 0:
                        dpx[x, y] = outline_color
                        break
    return img


# ---------------------------------------------------------------------------
# 1. HEADBANDS (25 icons)
# ---------------------------------------------------------------------------
HEADBAND_BASE_GRID = [
    "................",
    "....oooooooo....",
    "..ooDDDDDDDDoo..",
    ".oCCMMMMMMMMCCo.",
    ".oCOOOOOOOOOOCo.",
    "oDCOMHHHHHHHMCDo",
    "oDCOMMMMMMMMMODo",
    "oDCOMMMMMMMMMODo",
    "oDCOMMMMMMMMMODo",
    "oDCOMSSSSSSSMODo",
    ".oCOOOOOOOOOOCo.",
    ".oCCDDDDDDDDCCo.",
    "..ooDDDDDDDDCCoo",
    "..........ooCCo.",
    "............oo..",
    "................",
]

#Wait: let's make sure the headband base has crisp distinct outlines on both cloth and plate!
# Plate inner area: x=4..11 (8px wide) or x=3..12 (10px wide)!
# Let's use a 10x6 inner silver plate (x=3..12, y=5..10) with plate borders at y=4,11 and x=2,13?
# Wait: cloth needs at least 2px on each side to be super legible, OR visible top arch + ties.
# With x=3..12 silver plate (x=2 and x=13 are plate border, x=1 and x=14 are cloth sides,
# plus top cloth arch y=2..3 and bottom cloth ties y=12..14):
HEADBAND_GRID = [
    "................",
    "....oooooooo....",
    "..ooHHHHHHHHoo..",
    ".oHHCCCCCCCCCHo.",
    ".oCOOOOOOOOOOCo.",
    "oCCOHHHHHHHHHOCC",  # wait: x=0 and x=15 need outline! Let's adjust to fit 1px margin cleanly:
]

HEADBAND_TEMPLATE = [
    "................",
    "...oooooooooo...",
    "..oHHHHHHHHHHo..",
    ".oHCMMMMMMMMCHo.",
    ".oCoPPPPPPPPoCo.",
    ".oCoSHHHHHHSoCo.",
    ".oCoSMMMMMMSoCo.",
    ".oCoSMMMMMMSoCo.",
    ".oCoSMMMMMMSoCo.",
    ".oCoSSSSSSSSoCo.",
    ".oCoPPPPPPPPoCo.",
    ".oDDooooooooDDo.",
    "..oo......ooCCo.",
    "...........ooCo.",
    "............oo..",
    "................",
]
# Let's check inner plate coordinates in HEADBAND_TEMPLATE:
# x=3 is 'o' (plate left border), x=12 is 'o' (plate right border)
# y=4 is 'P' (plate top bevel), y=10 is 'P' (plate bottom bevel) -> Wait: let's make y=4 'o' (plate top outline) and y=10 'o' (plate bottom outline) so the metal plate is clearly separated from the cloth!
HEADBAND_TEMPLATE = [
    "................",
    "...oooooooooo...",
    "..oHHHHHHHHHHo..",
    ".oHCMMMMMMMMCHo.",
    ".oCooooooooooCo.",
    ".oCoHHHHHHHHoCo.",
    ".oCoRMMMMMMRSoCo"[:16],  # 16 chars check below
]

# Let's write a clean programmatic headband builder so coordinates are exact and crystal clear!
def make_headband(cloth_pal, symbol=None, scratched=False):
    # cloth_pal: (outline, highlight, mid, shadow)
    o, ch, cm, cd = cloth_pal
    po = rgba("#1b2029")   # plate outline
    ph = rgba("#eef4fc")   # silver highlight
    pm = rgba("#c4cedc")   # silver midtone
    ps = rgba("#8894a8")   # silver shadow
    rv = rgba("#4d5666")   # rivet dark
    eng = rgba("#232a36")  # engraved village symbol
    eng_hi = rgba("#636e82")
    sc_dark = rgba("#111318")
    sc_hi = rgba("#f6f9ff")

    grid = [
        "................",
        "...oooooooooo...",
        "..oHHHHHHHHHHo..",
        ".oHCMMMMMMMMCHo.",
        ".oCooooooooooCo.",
        ".oCoPPPPPPPpoCo.",
        ".oCoMMMMMMMmoCo.",
        ".oCoMMMMMMMmoCo.",
        ".oCoMMMMMMMmoCo.",
        ".oCoSSSSSSSsoCo.",
        ".oCooooooooooCo.",
        ".oDDoo....ooCCo.",
        "..oo.......ooDo.",
        "............oo..",
        "................",
        "................",
    ]
    # Note: let's shift the inner plate to x=4..11 (8px wide), y=5..9 (5px tall) or make plate x=3..12 (border at x=2 and x=13 -> inner x=3..12 = 10px wide!)
    # Let's test inner plate 10px wide (x=3..12) and 6px tall (y=5..10):
    # Row y=4: .oCooooooooooCo. -> wait: x=3..12 is 10 chars!
    # In ".oCooooooooooCo.":
    # 0='.', 1='o', 2='C', 3..12='o' (10 chars), 13='C', 14='o', 15='.'
    # If x=3..12 has the inner plate (with x=2 and x=13 as plate outline), then cloth on sides is at x=1 and x=14:
    # 0='.', 1='C', 2='o' ... -> let's see: 1px cloth on left/right + 3 rows of cloth on top (y=1..3) + tail on bottom-right!
    # Wait: if inner plate is x=3..12 (10px wide) and y=5..10 (6px tall), we get FULL 10x6 silver area!
    grid = [
        "................",
        "...oooooooooo...",
        "..oHHHHHHHHHHo..",
        ".oHCMMMMMMMMCHo.",
        ".oCooooooooooCo.",
        ".oCoPHHHHHHSoCo.",  # wait: x=3 is 'o', x=4..11 is 8px. That's 8x5!
    ]
    # Let's build via pixel coordinates directly so there's zero ambiguity:
    img = new_canvas()
    px = img.load()

    # Cloth loop (top arch + sides + trailing ties)
    for x in range(3, 13):
        px[x, 1] = o
        px[x, 2] = ch
        px[x, 3] = cm
    px[2, 2] = o; px[13, 2] = o
    px[2, 3] = ch; px[13, 3] = ch
    px[1, 3] = o; px[14, 3] = o

    # Side cloth straps (x=1..2 on left, x=13..14 on right, y=4..10)
    for y in range(4, 11):
        px[0, y] = o
        px[1, y] = cm if y < 8 else cd
        px[14, y] = cm if y < 8 else cd
        px[15, y] = o
    # Bottom cloth curve / ties
    px[1, 11] = o; px[2, 11] = cd; px[3, 11] = o
    px[12, 11] = o; px[13, 11] = cm; px[14, 11] = o
    # Trailing cloth tails (bottom-right)
    px[11, 12] = o; px[12, 12] = cm; px[13, 12] = cd; px[14, 12] = o
    px[12, 13] = o; px[13, 13] = cd; px[14, 13] = o
    px[13, 14] = o; px[14, 14] = o

    # Metal plate: outer border at x=2,13 and y=4,11; inner silver at x=3..12 (10px), y=5..10 (6px)
    for x in range(2, 14):
        px[x, 4] = po
        px[x, 11] = po
    for y in range(4, 12):
        px[2, y] = po
        px[13, y] = po

    for y in range(5, 11):
        for x in range(3, 13):
            if y == 5:
                px[x, y] = ph
            elif y == 10:
                px[x, y] = ps
            else:
                px[x, y] = pm
    # Right-edge silver shadow
    for y in range(5, 11):
        px[12, y] = ps

    # Rivets at corners of inner plate: (3,5), (3,10), (12,5), (12,10)
    for rx, ry in ((3, 5), (3, 10), (12, 5), (12, 10)):
        px[rx, ry] = rv

    # Village symbol inside x=4..11 (8px wide), y=5..10 (6px tall)
    sym_pts = []
    hi_pts = []
    if symbol == "blank":
        # Subtle diagonal silver gleam
        for d in range(4):
            px[5 + d, 9 - d] = ph
            px[6 + d, 9 - d] = ph
    elif symbol == "leaf":
        # Konoha swirl + right leaf tip + bottom-left stem
        sym_pts = [
            (6, 5), (7, 5), (8, 5),
            (5, 6), (9, 6), (10, 6), (11, 6),
            (5, 7), (7, 7), (8, 7), (10, 7),
            (5, 8), (9, 8),
            (6, 9), (7, 9), (8, 9),
            (4, 10), (5, 10),
        ]
    elif symbol == "rock":
        # Two stacked stones (Iwa)
        sym_pts = [
            (7, 5), (8, 5),
            (6, 6), (7, 6), (8, 6), (9, 6),
            (5, 7), (10, 7),
            (4, 8), (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (11, 8),
            (4, 9), (11, 9),
            (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10),
        ]
    elif symbol == "sand":
        # Suna hourglass / gourd
        sym_pts = [
            (5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (10, 5),
            (6, 6), (9, 6),
            (7, 7), (8, 7),
            (6, 8), (9, 8),
            (5, 9), (10, 9),
            (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10),
        ]
    elif symbol == "sound":
        # Oto eighth musical note
        sym_pts = [
            (8, 5), (9, 5), (10, 5),
            (8, 6), (10, 6), (11, 6),
            (8, 7),
            (6, 8), (7, 8), (8, 8),
            (5, 9), (6, 9), (7, 9), (8, 9),
            (6, 10), (7, 10),
        ]
    elif symbol == "cloud":
        # Kumo twin stylized cloud swirls (distinct left & right puffs)
        sym_pts = [
            (5, 5), (6, 5), (9, 5), (10, 5),
            (4, 6), (7, 6), (8, 6), (11, 6),
            (4, 7), (5, 7), (10, 7), (11, 7),
            (5, 8), (6, 8), (9, 8), (10, 8),
            (6, 9), (9, 9),
            (5, 10), (6, 10), (9, 10), (10, 10),
        ]
    elif symbol == "grass":
        # Kusa 3 grass blades rising from base
        sym_pts = [
            (7, 5), (8, 5),
            (5, 6), (7, 6), (10, 6),
            (5, 7), (7, 7), (10, 7),
            (6, 8), (8, 8), (9, 8),
            (6, 9), (8, 9), (9, 9),
            (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10),
        ]
    elif symbol == "mist":
        # Kiri 4 crisp diagonal wavy slashes with clear spacing
        sym_pts = [
            (5, 5), (9, 5),
            (4, 6), (8, 6),
            (5, 7), (6, 7), (9, 7), (10, 7),
            (6, 8), (10, 8),
            (5, 9), (7, 9), (9, 9), (11, 9),
            (6, 10), (10, 10),
        ]
    elif symbol == "rain":
        # Ame 4 vertical rain lines
        for rx in (4, 6, 8, 10):
            for ry in range(5, 11):
                sym_pts.append((rx, ry))
    elif symbol == "waterfall":
        # Taki wavy waterfall cascade
        sym_pts = [
            (6, 5), (7, 5), (8, 5), (9, 5),
            (5, 6), (7, 6), (9, 6),
            (5, 7), (8, 7), (10, 7),
            (6, 8), (8, 8), (10, 8),
            (6, 9), (7, 9), (9, 9),
            (7, 10), (8, 10),
        ]
    elif symbol == "lava":
        # Lava volcanic triangle/drop emblem
        sym_pts = [
            (7, 5), (8, 5),
            (6, 6), (9, 6),
            (6, 7), (7, 7), (8, 7), (9, 7),
            (5, 8), (7, 8), (8, 8), (10, 8),
            (5, 9), (10, 9),
            (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10),
        ]
        # Fiery orange-red center accent
        hi_pts = [(7, 7), (8, 7), (7, 8), (8, 8)]
    elif symbol == "youtube":
        # Red play button badge with crisp white play triangle
        for y in range(5, 11):
            for x in range(4, 12):
                px[x, y] = rgba("#c81e24")
        for x in (4, 11):
            px[x, 5] = pm; px[x, 10] = pm
        for p in ((6, 6), (6, 7), (7, 7), (8, 7), (6, 8), (7, 8), (8, 8), (6, 9)):
            px[p[0], p[1]] = rgba("#ffffff")

    for sx, sy in sym_pts:
        px[sx, sy] = eng
    if symbol == "lava":
        for hx, hy in hi_pts:
            px[hx, hy] = rgba("#e85a1c")

    if scratched:
        # Crisp 1px diagonal rogue-ninja slash across plate from (3,10) to (12,5)
        slash = [
            (3, 10), (4, 10), (4, 9), (5, 9), (6, 8), (7, 8),
            (8, 7), (9, 7), (10, 6), (11, 6), (11, 5), (12, 5),
        ]
        for sx, sy in slash:
            px[sx, sy] = sc_dark
            if sy - 1 >= 5 and px[sx, sy - 1] in (pm, ph):
                px[sx, sy - 1] = sc_hi

    return img


CLOTH_BLUE = (rgba("#0b1838"), rgba("#3a6bc8"), rgba("#244998"), rgba("#162e66"))
CLOTH_BLACK = (rgba("#0a0b0e"), rgba("#404656"), rgba("#272b36"), rgba("#171a22"))
CLOTH_RED = (rgba("#36070a"), rgba("#dc3038"), rgba("#aa1e24"), rgba("#721216"))


# ---------------------------------------------------------------------------
# 2. WEAPONS & CONSUMABLES (21 icons)
# ---------------------------------------------------------------------------
def make_kunai(variant="normal"):
    # Classic diagonal bottom-left -> top-right kunai
    # Ring at (1..3, 12..14), grip (4,11)-(5,10), collar (6,9), leaf blade (7..14, 1..8)
    grid = [
        "................",
        ".............ooo",
        "...........ooHHo",
        ".........ooHHMMo",
        "........oHHMMSSo",
        ".......oHMMSSSo.",
        "......oHMSSSSo..",
        ".....oHMSSSoo...",
        ".....oMSSoo.....",
        ".....oGoo.......",
        "....oRo.........",
        "...oRo..........",
        ".ooGo...........",
        "oG.Go...........",
        "oGGo............",
        ".oo.............",
    ]
    pal = {
        "o": rgba("#151922"),
        "H": rgba("#e4ecf5"),
        "M": rgba("#a4b2c4"),
        "S": rgba("#677488"),
        "G": rgba("#788496"),
        "R": rgba("#8c4a2e"),
    }
    if variant == "explosive":
        pal["R"] = rgba("#b82428")
        # Crisp hanging paperbomb talisman wrapped around kunai hilt
        grid = [
            "................",
            ".............ooo",
            "...........ooHHo",
            ".........ooHHMMo",
            "........oHHMMSSo",
            ".......oHMMSSSo.",
            "......oHMSSSSo..",
            ".....oHMSSSoo...",
            ".....oMSSoo.....",
            "....oRTooo......",
            "...oRoTTKTo.....",
            "..oRo.oTTTo.....",
            ".oGo..oRTTo.....",
            "oG.Go..ooo......",
            "oGGo............",
            ".oo.............",
        ]
        pal["T"] = rgba("#efe2be")
        pal["K"] = rgba("#c81e24")
    elif variant == "hiraishin":
        # 3-pronged Minato kunai, yellow-gold handle + red seal tag
        grid = [
            "................",
            "..........oo.ooo",
            ".........oHMoHHo",
            "........oHMSSMMo",
            ".......ooMMSSSoo",
            "......oHHMSSSoHo",
            ".....oHMMSSooMMo",
            ".....oMSSSooSSo.",
            "....ooSSSoooo...",
            "...oYYoo........",
            "..oRRo..........",
            ".oYYo...........",
            "oY.Yo...........",
            "oYYo............",
            ".oo.............",
            "................",
        ]
        pal["Y"] = rgba("#ebc034")
        pal["R"] = rgba("#cc282c")
    return draw_grid(grid, pal)


def make_shuriken():
    grid = [
        "................",
        "......oooo......",
        ".....oHHMMo.....",
        ".....oHMSo......",
        "...oooMSooo.....",
        ".ooHHMMSSMMoo...",
        "oHHM..oo..MSSo..",
        "oMS..o..o..SSo..",
        "oMS..o..o..SSo..",
        "oSSM..oo..SMMo..",
        "..ooMMSSMMHHoo..",
        ".....oooSMooo...",
        "......oSMHo.....",
        ".....oMMSSo.....",
        "......oooo......",
        "................",
    ]
    pal = {
        "o": rgba("#141820"),
        "H": rgba("#e4ecf6"),
        "M": rgba("#9eadc0"),
        "S": rgba("#5e6b7e"),
    }
    return draw_grid(grid, pal)


def make_fuma_shuriken():
    grid = [
        "......oooo......",
        ".....oHHMMoo....",
        "....oHHMMSSo....",
        "....oHMSSooo....",
        ".ooo.oMSo...ooo.",
        "oHHMooMGGooMHHMo",
        "oHMMSSGYYGSSSSMo",
        ".ooMSSYooYSSSoo.",
        "..ooSSYooYSMoo..",
        ".oMMSSGYYGSSHMMo",
        "oHHMoooGGoMMSSMo",
        ".ooo...oSMo.ooo.",
        "....oooSSMo.....",
        "....oSSMMHHo....",
        ".....ooMMHHo....",
        "......oooo......",
    ]
    pal = {
        "o": rgba("#12151c"),
        "H": rgba("#eef4fc"),
        "M": rgba("#a4b4c8"),
        "S": rgba("#5b687c"),
        "G": rgba("#788496"),
        "Y": rgba("#d8a828"),
    }
    return draw_grid(grid, pal)


def make_senbon():
    # Three crisp diagonal steel needles
    grid = [
        "................",
        "..........oo....",
        ".........oHo.oo.",
        "........oHo.oHo.",
        ".......oMo.oHo..",
        "......oMo.oMo...",
        ".....oSo.oMo.oo.",
        "....oSo.oSo.oHo.",
        "...oGo.oSo.oMo..",
        "..oGo.oGo.oMo...",
        ".oGo.oGo.oSo....",
        ".oo.oGo.oSo.....",
        "....oo.oGo......",
        "......oGo.......",
        "......oo........",
        "................",
    ]
    pal = {
        "o": rgba("#151a22"),
        "H": rgba("#eef6ff"),
        "M": rgba("#a4b4c8"),
        "S": rgba("#6a788c"),
        "G": rgba("#8c98aa"),
    }
    return draw_grid(grid, pal)


def make_anbu_tanto():
    grid = [
        "................",
        "............oooo",
        "...........oHHHo",
        "..........oHHMMo",
        ".........oHMMSSo",
        "........oHMMSSo.",
        ".......oHMMSSo..",
        "......oHMMSSo...",
        ".....oHMMSSo....",
        "...oo.oMSSo.....",
        "..oGGoSSoo......",
        "...oGRRo........",
        "..oRRoGo........",
        ".oRRo...........",
        ".ooo............",
        "................",
    ]
    pal = {
        "o": rgba("#12141a"),
        "H": rgba("#edf3fa"),
        "M": rgba("#a6b4c6"),
        "S": rgba("#637082"),
        "G": rgba("#434a58"),
        "R": rgba("#8f1e24"),
    }
    return draw_grid(grid, pal)


def make_bone_sword():
    grid = [
        "................",
        ".............ooo",
        "...........ooBBo",
        "..........oBHHBo",
        ".........oBBMBo.",
        ".......ooBMMBBo.",
        "......oBHHMMBo..",
        ".....oBBMMBBo...",
        "....oBHHMMBo....",
        "...oBBMMBBo.....",
        "..oBHHMBo.......",
        ".oBBMBBo........",
        ".oBMMBo.........",
        ".oBSoo..........",
        "..oo............",
        "................",
    ]
    pal = {
        "o": rgba("#2a221c"),
        "H": rgba("#faf6ec"),
        "B": rgba("#e5dcc8"),
        "M": rgba("#c4b79e"),
        "S": rgba("#968870"),
    }
    return draw_grid(grid, pal)


def make_chakra_blades():
    # Asuma's trench-knuckle blade with glowing cyan chakra edge
    grid = [
        "................",
        ".............ooo",
        "...........ooCCo",
        ".........ooCHHCo",
        ".......ooCHHMMCo",
        "......oCHHMMSSo.",
        ".....oCHMMSSoo..",
        "....oCHMSSoo....",
        "...oGGSSSo......",
        "..oGoMMMo.......",
        ".oGoGoMo........",
        "oGoGoGo.........",
        "oGGGGoo.........",
        ".oooo...........",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#121720"),
        "C": rgba("#66e8ff"),
        "H": rgba("#e6f2fc"),
        "M": rgba("#98a8be"),
        "S": rgba("#596678"),
        "G": rgba("#c89b32"),
    }
    return draw_grid(grid, pal)


def make_kubikiribocho():
    # Zabuza's giant cleaver with circular cutout near tip
    grid = [
        "................",
        "..........oooooo",
        ".........oHHHHMo",
        "........oHHooMMo",
        ".......oHHo..MMo",
        "......oHHMMooMMo",
        ".....oHHHMMMMSSo",
        "....oHHHMMMMSSo.",
        "...oHHHMMMMSSo..",
        "..oHHMMMMSSSo...",
        "..oHMMooSSSo....",
        "...ooRRoSSo.....",
        "...oRRo.oo......",
        "..oRRo..........",
        ".oRRo...........",
        ".ooo............",
    ]
    pal = {
        "o": rgba("#12141a"),
        "H": rgba("#dce4ef"),
        "M": rgba("#8f9cb0"),
        "S": rgba("#535e70"),
        "R": rgba("#8a2024"),
    }
    return draw_grid(grid, pal)


def make_kusanagi_sword():
    grid = [
        "................",
        ".............ooo",
        "............oHHo",
        "...........oHHMo",
        "..........oHMMSo",
        ".........oHMMSo.",
        "........oHMMSo..",
        ".......oHMMSo...",
        "......oHMMSo....",
        ".....oHMMSo.....",
        "....oHMMSo......",
        "...oWWGoo.......",
        "..oWWo..........",
        ".oWWo...........",
        ".ooo............",
        "................",
    ]
    pal = {
        "o": rgba("#12151e"),
        "H": rgba("#f2f7ff"),
        "M": rgba("#aebcd0"),
        "S": rgba("#6d7b90"),
        "G": rgba("#d4a438"),
        "W": rgba("#e4e8f0"),
    }
    return draw_grid(grid, pal)


def make_samehada():
    # Kisame's giant serrated sharkskin greatsword wrapped in white bandages on lower half
    grid = [
        "................",
        "...........ooooo",
        ".........ooBBSSo",
        "........oBBBBSSo",
        ".......oBBSSBBSo",
        "......oBBSSBBSSo",
        ".....oBBSSBBSSo.",
        "....oWWWWWWSSo..",
        "...oWWWWWWWWo...",
        "..oBWWBBBBWo....",
        "..oBWWWWBBo.....",
        "...oPWWSSo......",
        "..oPPoo.........",
        ".oPPo...........",
        ".ooo............",
        "................",
    ]
    pal = {
        "o": rgba("#121622"),
        "B": rgba("#5274a4"),
        "S": rgba("#2d4468"),
        "W": rgba("#e4dfd2"),
        "P": rgba("#783c98"),
    }
    return draw_grid(grid, pal)


def make_gunbai_uchiwa():
    # Madara's gourd-shaped war fan: red rim, white face, wooden handle
    grid = [
        ".......oooooo...",
        "......oRRRRRRo..",
        ".....oRWWWWWWPo.",
        "....oRWWTTWWWWo.",
        "....oRWWWWWWWWo.",
        "...oRWWWWWWWWPo.",
        "..oRWWTTWWWWWRo.",
        "..oRWWWWWWWWRo..",
        "..oRWWWWWWWRo...",
        "...oRRRRRRRo....",
        "....ooMMooo.....",
        "...ooMo.........",
        "..oMMo..........",
        ".oMMo...........",
        ".ooo............",
        "................",
    ]
    pal = {
        "o": rgba("#1c1414"),
        "R": rgba("#c42228"),
        "W": rgba("#f0eadc"),
        "P": rgba("#d0c6b4"),
        "T": rgba("#c42228"),
        "M": rgba("#6b4428"),
    }
    return draw_grid(grid, pal)


def make_paperbomb():
    grid = [
        "................",
        "...oooooooooo...",
        "..oPPPPPPPPPPo..",
        "..oPRRRRRRRRPo..",
        "..oPRPPPPPPPRo..",
        "..oPRPPRRRPPRo..",
        "..oPRPRPPPRPRo..",
        "..oPRPPRRRPPRo..",
        "..oPRPPPRPPPRo..",
        "..oPRPRRRRRPRo..",
        "..oPRPPPRPPPRo..",
        "..oPRPPPPPPPRo..",
        "..oPRRRRRRRRPo..",
        "..oSSSSSSSSSSo..",
        "...oooooooooo...",
        "................",
    ]
    pal = {
        "o": rgba("#261a14"),
        "P": rgba("#f2e4c4"),
        "S": rgba("#cab892"),
        "R": rgba("#bd1d24"),
    }
    return draw_grid(grid, pal)


def make_smoke_bomb():
    grid = [
        ".......oo.......",
        "......oWWo......",
        ".......oWo......",
        "......oooo......",
        ".....oGGGGoo....",
        "...ooPPPPPPPo...",
        "..oPPPHHPPPPPo..",
        ".oPPPHHHPPPPSSo.",
        ".oPPPPPPPPPPSSo.",
        ".oPPPPPPPPPPSSo.",
        ".oPPPPPPPPSSSo..",
        "..oPPPPPSSSSo...",
        "...oSSSSSSSo....",
        "....ooooooo.....",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#161520"),
        "W": rgba("#d8dce6"),
        "G": rgba("#787e8e"),
        "P": rgba("#504468"),
        "H": rgba("#8678a6"),
        "S": rgba("#312842"),
    }
    return draw_grid(grid, pal)


def make_flash_bomb():
    grid = [
        ".......oo.......",
        "......oYYo......",
        "......oooo......",
        ".....oGGGGoo....",
        "....oGGGGGGGo...",
        "...oGGYYYYGGGo..",
        "...oGYHHHHYYGo..",
        "...oGYHHHHYYGo..",
        "...oGGYYYYGGGo..",
        "...oGGGGGGGGGo..",
        "....oGGSSSSGo...",
        "....oSSSSSSSo...",
        ".....ooooooo....",
        "................",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#1c1812"),
        "G": rgba("#8a94a4"),
        "S": rgba("#525c6c"),
        "Y": rgba("#f5c838"),
        "H": rgba("#fff8cc"),
    }
    return draw_grid(grid, pal)


def make_ichiraku_ramen():
    grid = [
        ".....o....o.....",
        "....o......o....",
        "......o..o......",
        "...oooooooooo...",
        "..oYYNWWWNBYYo..",
        ".oYYYWPWWNBYYYo.",
        ".oYYYYWWWBYYYYo.",
        "oRRRRRRRRRRRRRRo",
        "oRDDDDDDDDDDDDRo",
        ".oRRRRRRRRRRRRo.",
        ".oDDDDDDDDDDDDo.",
        "..ooDDDDDDDDoo..",
        "....oDDDDDDo....",
        "....oooooooo....",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#201412"),
        "Y": rgba("#f2c846"),  # noodles
        "W": rgba("#faf6ee"),  # narutomaki
        "P": rgba("#ee6a84"),  # naruto swirl
        "N": rgba("#283c26"),  # nori
        "B": rgba("#9a5230"),  # chashu pork
        "R": rgba("#cc2628"),  # red bowl
        "D": rgba("#2b262a"),  # dark lacquer
    }
    return draw_grid(grid, pal)


def make_medical_pouch():
    grid = [
        "................",
        ".....oooooo.....",
        "....oGGGGGGoo...",
        "...oGHHHHGGGGo..",
        "..oGGGGGGGGGGGo.",
        "..oGGWWWWWGGGGo.",
        "..oGGWWRWWGGGGo.",
        "..oGGWRRRWGGGGo.",
        "..oGGWWRWWGGGGo.",
        "..oGGWWWWWGGGGo.",
        "..oGGSSSSSSGGGo.",
        "..oSSSSSSSSSSSo.",
        "...ooooooooooo..",
        "................",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#141e16"),
        "H": rgba("#587e4c"),
        "G": rgba("#3c5c34"),
        "S": rgba("#273e22"),
        "W": rgba("#f4f2ec"),
        "R": rgba("#d42428"),
    }
    return draw_grid(grid, pal)


def make_military_rations_pill():
    # Two clearly separated round dark-green herbal shinobi soldier pills
    grid = [
        "................",
        "................",
        ".......oooo.....",
        ".....ooHHHHoo...",
        "....oHHGGGGSSo..",
        "....oGGGGSSSSo..",
        ".....oSSSSSSo...",
        "......oooooo....",
        "..oooo..........",
        ".oHHHHoo........",
        "oHHGGGGSo.......",
        "oGGGGSSSo.......",
        ".oSSSSSo........",
        "..ooooo.........",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#161d12"),
        "H": rgba("#90b858"),
        "G": rgba("#547832"),
        "S": rgba("#324a1c"),
    }
    return draw_grid(grid, pal)


def make_ingot(c_hi, c_mid, c_sh, c_out):
    grid = [
        "................",
        "................",
        ".......ooooo....",
        ".....ooHHHHHo...",
        "....oHHHHHHMMo..",
        "...oHHHHMMMMMo..",
        "..oHHMMMMMMSSo..",
        "..oHMMMMSSSSSo..",
        "..oMMSSSSSSSo...",
        "..oSSSSSSSSo....",
        "...oooooooo.....",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    # Classic Minecraft ingot proportions (slightly wider/chunkier)
    grid = [
        "................",
        "................",
        "........ooooo...",
        "......ooHHHHHo..",
        "....ooHHHHHHMMo.",
        "..ooHHHHMMMMMMo.",
        ".oHHHHMMMMMSSSo.",
        ".oHHMMMMSSSSSSo.",
        ".oMMSSSSSSSSSo..",
        ".oSSSSSSSSSSo...",
        "..oooooooooo....",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    pal = {"o": c_out, "H": c_hi, "M": c_mid, "S": c_sh}
    return draw_grid(grid, pal)


def make_raw_chakra_metal():
    grid = [
        "................",
        "................",
        "......oooo......",
        "....ooHHHHoo....",
        "...oHHCCCCMMo...",
        "..oHCCMMMMSSMo..",
        "..oCMMMDDDDSSo..",
        ".oCCMMDDCCDDSSo.",
        ".oCMMDDCCCCDSo..",
        ".oSSSDDDCCDDSo..",
        "..oSSDDDDDDSo...",
        "...oSSSSSSSSo...",
        "....oooooooo....",
        "................",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#121e28"),
        "H": rgba("#a4f4ff"),
        "C": rgba("#4cd4ec"),
        "M": rgba("#3492ae"),
        "S": rgba("#21586e"),
        "D": rgba("#5e646e"),
    }
    return draw_grid(grid, pal)


# ---------------------------------------------------------------------------
# 3. ARMOR, MASKS, HATS, VESTS (26 icons)
# ---------------------------------------------------------------------------
def make_cloak(c_out, c_hi, c_mid, c_sh, pattern=None):
    # Shinobi cloak / haori silhouette with collar & sleeves
    grid = [
        "....oo....oo....",
        "...oHHo..oHHo...",
        "..oHMMooooMMHo..",
        ".oHHMMMMMMMMMHo.",
        "oHHMMMMMMMMMMMSo",
        "oHMMoMMMMMMoMMSo",
        "oSSo.oMMMMo.oSSo",
        ".oo..oMMMMo..oo.",
        ".....oMMMMo.....",
        "....oMMMMMSo....",
        "....oMMMMSSo....",
        "....oMMMMSSo....",
        "...oMMMMMSSSo...",
        "...oMMMMSSSSo...",
        "...oooooooooo...",
        "................",
    ]
    pal = {"o": c_out, "H": c_hi, "M": c_mid, "S": c_sh}
    img = draw_grid(grid, pal)
    px = img.load()
    if pattern == "akatsuki":
        # Red collar inner + red cloud spots
        for p in ((6, 2), (9, 2), (7, 3), (8, 3)):
            px[p[0], p[1]] = rgba("#cc1e24")
        for p in ((6, 6), (7, 6), (8, 9), (9, 9), (5, 11), (6, 11)):
            px[p[0], p[1]] = rgba("#d41c24")
    elif pattern == "sage":
        # White/gold collar ties + black flame pattern along bottom hem
        for p in ((6, 3), (9, 3), (7, 4), (8, 4)):
            px[p[0], p[1]] = rgba("#f2ead8")
        for p in ((5, 12), (7, 12), (9, 12), (4, 13), (5, 13), (6, 13), (7, 13), (8, 13), (9, 13), (10, 13)):
            px[p[0], p[1]] = rgba("#15141a")
    return img


def make_vest(c_out, c_hi, c_mid, c_sh, c_under, accent_pts=None, accent_col=None):
    # Classic Minecraft chestplate/vest silhouette
    grid = [
        "...ooo....ooo...",
        "..oHHHo..oHHHo..",
        ".oHHMMooooMMHSo.",
        ".oHMMUUUUUUMMSo.",
        ".oHMMUUUUUUMMSo.",
        ".oMMoMMMMMMoSSo.",
        "..oo.oMMMMo.oo..",
        ".....oMMMMo.....",
        ".....oMMMMo.....",
        ".....oMMMMo.....",
        ".....oMMSSo.....",
        ".....oMMSSo.....",
        ".....oSSSSo.....",
        ".....oooooo.....",
        "................",
        "................",
    ]
    # Wait: rows 7..13 look too narrow (only 4px wide!). Real Minecraft chestplate torso is 8px wide (x=4..11)!
    grid = [
        "..oooo....oooo..",
        ".oHHHHo..oHHHSo.",
        ".oHMMMo..oMMSSo.",
        "oHHMMMoUUoMMSSSo",
        "oHMMMoUUUUoMSSSo",
        "oMMMoMMMMMMoSSSo",
        ".ooo.oMMMMo.ooo.",
        "....oMMMMMMo....",
        "....oMMMMMSo....",
        "....oMMMMSSo....",
        "....oMMMMSSo....",
        "....oMMMMSSo....",
        "....oSSSSSSo....",
        ".....oooooo.....",
        "................",
        "................",
    ]
    # Better! Torso at y=7..12 is 6px inner (x=5..10) or let's make it 8px inner (x=4..11):
    grid = [
        "..oooo....oooo..",
        ".oHHHHo..oHHHSo.",
        "oHHMMMoUUoMMSSSo",
        "oHMMMoUUUUoMSSSo",
        "oMMMoMMMMMMoSSSo",
        "oSSo.oMMMMo.oSSo",
        ".oo..oMMMMo..oo.",  # still 4? Let's make chestplate width 8 inner (x=4..11):
    ]
    grid = [
        "..oooo....oooo..",
        ".oHHHHo..oHHHSo.",
        "oHHMMMoUUoMMSSSo",
        "oHMMMoUUUUoMSSSo",
        "oMMMoMMMMMMoSSSo",
        "oSSoMMMMMMMMoSSo",
        ".oo.oMMMMMMo.oo.",
        "....oMMMMMMo....",
        "....oMMMMMSo....",
        "....oMMMMSSo....",
        "....oMMMMSSo....",
        "....oSSSSSSo....",
        "....oooooooo....",
        "................",
        "................",
        "................",
    ]
    pal = {"o": c_out, "H": c_hi, "M": c_mid, "S": c_sh, "U": c_under}
    img = draw_grid(grid, pal)
    if accent_pts and accent_col:
        put_pixels(img, accent_pts, accent_col)
    return img


def make_leggings(c_out, c_hi, c_mid, c_sh, trim_pts=None, trim_col=None):
    grid = [
        "................",
        "...oooooooooo...",
        "..oHHHHHHHHHHo..",
        "..oMMMMMMMMSSo..",
        "..oMMMMMMMMSSo..",
        "..oMMMMooMSSSo..",
        "..oMMMo..oSSSo..",
        "..oMMMo..oSSSo..",
        "..oMMMo..oSSSo..",
        "..oMMMo..oSSSo..",
        "..oMSSo..oSSSo..",
        "..oSSSo..oSSSo..",
        "..oSSSo..oSSSo..",
        "...ooo....ooo...",
        "................",
        "................",
    ]
    pal = {"o": c_out, "H": c_hi, "M": c_mid, "S": c_sh}
    img = draw_grid(grid, pal)
    if trim_pts and trim_col:
        put_pixels(img, trim_pts, trim_col)
    return img


def make_boots(c_out, c_hi, c_mid, c_sh, trim_pts=None, trim_col=None):
    grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "..oooo....oooo..",
        ".oHHHHo..oHHSSo.",
        ".oHMMMo..oMSSSo.",
        ".oHMMMo..oMSSSo.",
        "oHHMMMo..oMSSSo.",
        "oMMMMMo..oMSSSo.",
        "oSSSSSo..oSSSSSo",
        ".ooooo....ooooo.",
        "................",
        "................",
        "................",
    ]
    # Classic Minecraft boots silhouette (facing outward left & right):
    grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "..oooo....oooo..",
        "..oHHo....oHSo..",
        "..oMMo....oMSo..",
        "..oMMo....oMSo..",
        ".oHMMo....oMSSo.",
        "oHHMMo....oMSSSo",
        "oSSSSo....oSSSSo",
        ".oooo......oooo.",
        "................",
        "................",
        "................",
    ]
    pal = {"o": c_out, "H": c_hi, "M": c_mid, "S": c_sh}
    img = draw_grid(grid, pal)
    if trim_pts and trim_col:
        put_pixels(img, trim_pts, trim_col)
    return img


def make_kage_hat(crown_hi, crown_mid, crown_sh, brim_hi, brim_mid, front_col):
    # Iconic conical Kage Kasa hat with white veil cloth
    grid = [
        "................",
        "......oooo......",
        ".....oKKKKo.....",
        "....oKHKKKSo....",
        "...oKHKKKKSSo...",
        "..oBBBBBBBBBBoo.",
        ".oBBBFFFFFFBBBo.",
        "oBBBBFFFFFFBBBSo",
        ".ooWWWWWWWWWWoo.",
        "..oWWWWWWWWWSo..",
        "..oWWWWWWWWWSo..",
        "..oWWSSooSSWWo..",
        "..oSSo....oSSo..",
        "...oo......oo...",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#1c181a"),
        "K": crown_mid,
        "H": crown_hi,
        "S": crown_sh,
        "B": brim_mid,
        "F": front_col,
        "W": rgba("#f2f2f6"),
    }
    # Add brim highlight & shadow tweaks
    img = draw_grid(grid, pal)
    px = img.load()
    for x in range(3, 12):
        px[x, 5] = brim_hi
    px[7, 6] = rgba("#f6efe2"); px[8, 6] = rgba("#f6efe2")
    px[7, 7] = rgba("#f6efe2"); px[8, 7] = rgba("#f6efe2")
    return img


def make_anbu_mask(mark_col, mist_style=False):
    # Porcelain cat/fox ANBU mask with pointed ears, dark eye slits, and painted markings
    grid = [
        "................",
        "..ooo......ooo..",
        ".oWWWo....oWWWo.",
        ".oWWWWooooWWWWo.",
        ".oWWWWWWWWWWWPo.",
        "..oWWMWWWWMWWPo.",
        "..oWoooWWoooWPo.",
        "..oWMoWWWWoMWPo.",
        "..oWWMWWWWMWWPo.",
        "...oWWWWWWWWPo..",
        "...oWWWMMWWWPo..",
        "....oWWPPWWPo...",
        ".....oPPPPPo....",
        "......ooooo.....",
        "................",
        "................",
    ]
    if mist_style:
        grid = [
            "................",
            "....oooooooo....",
            "...oWWWWWWWWo...",
            "..oWWWWMMWWWWPo.",
            "..oWWWMKKMWWWPo.",
            "..oWoooWWoooWPo.",
            "..oWMoWWWWoMWPo.",
            "..oWWMWWWWMWWPo.",
            "...oWMWWWWMWPo..",
            "...oWWMWWMWWPo..",
            "....oWWPPWWPo...",
            ".....oPPPPPo....",
            "......ooooo.....",
            "................",
            "................",
            "................",
        ]
    pal = {
        "o": rgba("#1c1c24"),
        "W": rgba("#f2f2f4"),
        "P": rgba("#c8cbd4"),
        "M": mark_col,
        "K": rgba("#232834"),
    }
    return draw_grid(grid, pal)


# ---------------------------------------------------------------------------
# 4. BLOCKS (13 icons in blocks/)
# ---------------------------------------------------------------------------
def make_iso_block(top_hi, top_mid, left_mid, left_sh, right_mid, right_sh, out_col, vein_pts=None, vein_col=None):
    # Crisp 16x16 Minecraft isometric cube (14px wide x 16px tall)
    img = new_canvas()
    px = img.load()
    # Outline hex
    outline = [
        (7, 0), (8, 0),
        (5, 1), (6, 1), (9, 1), (10, 1),
        (3, 2), (4, 2), (11, 2), (12, 2),
        (1, 3), (2, 3), (13, 3), (14, 3),
        (1, 4), (14, 4),
        (1, 5), (14, 5),
        (1, 6), (14, 6),
        (1, 7), (14, 7),
        (1, 8), (14, 8),
        (1, 9), (14, 9),
        (1, 10), (14, 10),
        (1, 11), (14, 11),
        (2, 12), (3, 12), (12, 12), (13, 12),
        (4, 13), (5, 13), (10, 13), (11, 13),
        (6, 14), (7, 14), (8, 14), (9, 14),
        (7, 15), (8, 15),
    ]
    for x, y in outline:
        px[x, y] = out_col

    # Fill top, left, right faces cleanly inside diamond/hex
    for y in range(1, 15):
        for x in range(2, 14):
            if px[x, y][3] != 0:
                continue
            # Top face bounds: above ridge y=4 + |x-7.5|/2? Let's compute exact iso borders:
            # Top ridge: y_min(x) ~ 1 + abs(x-7.5)*0.45, y_mid(x) ~ 7 - abs(x-7.5)*0.45
            dx = abs(x - 7.5)
            y_top_min = 1 + int(dx * 0.45)
            y_mid = 7 - int(dx * 0.42)
            y_bot_max = 14 - int(dx * 0.45)
            if y_top_min <= y <= y_mid:
                px[x, y] = top_hi if (y <= y_top_min + 1 or x < 7) else top_mid
            elif y_mid < y <= y_bot_max:
                if x < 8:
                    px[x, y] = left_mid if y < y_bot_max - 1 else left_sh
                else:
                    px[x, y] = right_mid if y < y_bot_max - 1 else right_sh
    if vein_pts and vein_col:
        put_pixels(img, vein_pts, vein_col)
    return img


def make_bonsai_tree():
    grid = [
        "................",
        "....oooooooo....",
        "..ooHHHHHHHHoo..",
        ".oHHHGGGGGGGGHo.",
        ".oGGGGGooGGGGGo.",
        "..ooooBBo.oooo..",
        ".....oBBo.......",
        "....oBBBo..ooo..",
        "....oBBo..oHHHo.",
        ".....oBBo.oGGGo.",
        "......oBBooSo...",
        "....oooBBooo....",
        "...oPPPPPPPPo...",
        "...oPDDDDDDPo...",
        "....oooooooo....",
        "................",
    ]
    pal = {
        "o": rgba("#182214"),
        "H": rgba("#5ac04a"),
        "G": rgba("#348a2c"),
        "S": rgba("#205c1c"),
        "B": rgba("#6e4426"),
        "P": rgba("#3c5e7c"),
        "D": rgba("#243a4e"),
    }
    return draw_grid(grid, pal)


def make_makibishi():
    # Sharp iron caltrop pyramid
    grid = [
        "................",
        ".......oo.......",
        "......oCCo......",
        "......oHHo......",
        ".....oHMMMo.....",
        ".....oHMMSo.....",
        "....ooMSSSoo....",
        "...oCHMSSSHCo...",
        "..oCHMMSSMMHCo..",
        ".oCMMSSSSSSMMCo.",
        "oCMSSSSooSSSSMCo",
        "ooSSSSo..oSSSSoo",
        ".ooooo....ooooo.",
        "................",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#141820"),
        "C": rgba("#9ce8fa"),
        "H": rgba("#cad6e4"),
        "M": rgba("#6e7b8e"),
        "S": rgba("#3b4452"),
    }
    return draw_grid(grid, pal)


def make_mission_board():
    grid = [
        "................",
        ".oooooooooooooo.",
        ".oWWWWWWWWWWWWo.",
        ".oWPPPPWPPPPPWo.",
        ".oWPRPPWPPBPPWo.",
        ".oWPPPPWPPPPPWo.",
        ".oWPPPWPPPPPPWo.",
        ".oWWWWWPPRPPPWo.",
        ".oWPPPWPPPPPPWo.",
        ".oWDDDDDDDDDDWo.",
        ".oooooooooooooo.",
        "...oWo....oWo...",
        "...oDo....oDo...",
        "...oDo....oDo...",
        "...ooo....ooo...",
        "................",
    ]
    pal = {
        "o": rgba("#24180e"),
        "W": rgba("#8a5c34"),
        "D": rgba("#5a3a1e"),
        "P": rgba("#eee2c4"),
        "R": rgba("#c82428"),
        "B": rgba("#3060a8"),
    }
    return draw_grid(grid, pal)


def make_shoji_panel():
    grid = [
        "................",
        "..oooooooooooo..",
        "..oWWWWWWWWWWo..",
        "..oWPPPWPPPPWo..",
        "..oWPPPWPPPPWo..",
        "..oWWWWWWWWWWo..",
        "..oWPPPWPPPPWo..",
        "..oWPPPWPPPPWo..",
        "..oWWWWWWWWWWo..",
        "..oWPPPWPPPPWo..",
        "..oWPPPWPPPPWo..",
        "..oWDDDDDDDDWo..",
        "..oWDDDDDDDDWo..",
        "..oWWWWWWWWWWo..",
        "..oooooooooooo..",
        "................",
    ]
    pal = {
        "o": rgba("#22160c"),
        "W": rgba("#6e4626"),
        "D": rgba("#4e3018"),
        "P": rgba("#efe6d2"),
    }
    return draw_grid(grid, pal)


def make_stone_lantern():
    grid = [
        ".......oo.......",
        "......oSSo......",
        "...oooHHHHooo...",
        "..oMMMMMMMMMMo..",
        ".oSSSSSSSSSSSSo.",
        "..ooooGGGGoooo..",
        ".....oGYYGo.....",
        ".....oGHHGo.....",
        "....ooGGGGoo....",
        "....oMMMMMMo....",
        ".....ooSSoo.....",
        "......oMMo......",
        "......oSSo......",
        "....ooMMMMoo....",
        "...oSSSSSSSSo...",
        "...oooooooooo...",
    ]
    pal = {
        "o": rgba("#1a1c20"),
        "H": rgba("#a4a8b0"),
        "M": rgba("#767a82"),
        "S": rgba("#4c5058"),
        "G": rgba("#343840"),
        "Y": rgba("#ffba38"),
    }
    return draw_grid(grid, pal)


def make_tatami(is_slab=False):
    if not is_slab:
        img = make_iso_block(
            rgba("#c6be78"), rgba("#a69e5e"),
            rgba("#8a824a"), rgba("#665f34"),
            rgba("#9e9656"), rgba("#766f3e"),
            rgba("#222618"),
        )
        px = img.load()
        # Clean woven rush ribs + dark green cloth trim along top-left & top-right edge
        for x, y in ((3, 3), (4, 3), (5, 2), (6, 2), (9, 2), (10, 2), (11, 3), (12, 3)):
            px[x, y] = rgba("#264c28")
        for x, y in ((4, 5), (5, 5), (6, 6), (9, 6), (10, 5), (11, 5)):
            px[x, y] = rgba("#8e8648")
        return img
    # Half-height slab
    grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "......oooo......",
        "....ooTTTToo....",
        "..ooGGTTTTGGoo..",
        ".oGTTTTTTTTTTGo.",
        ".oLLTTTTTTTTSSo.",
        ".oLLLLGGGGSSSSo.",
        ".oLLLLLLLLSSSSo.",
        "..ooLLLLLLSSoo..",
        "....ooLLSSoo....",
        "......oooo......",
        "................",
    ]
    pal = {
        "o": rgba("#1c2414"),
        "T": rgba("#c4bc76"),
        "G": rgba("#2a4a2c"),
        "L": rgba("#968652"),
        "S": rgba("#6e5e36"),
    }
    return draw_grid(grid, pal)


def make_training_dummy():
    grid = [
        "................",
        "......oooo......",
        ".....oHHHPo.....",
        ".....oHRRPo.....",
        ".....oPPPPo.....",
        "..oooWWWWWWooo..",
        ".oWWWWTTTTWWWWo.",
        "..oooWTTTTWooo..",
        ".....oTTSTo.....",
        ".....oTSSSo.....",
        "......oWWo......",
        "......oWWo......",
        "......oDDo......",
        "....ooDDDDoo....",
        "...oooooooooo...",
        "................",
    ]
    pal = {
        "o": rgba("#22160e"),
        "H": rgba("#e2cb98"),
        "P": rgba("#bfa470"),
        "T": rgba("#a48856"),
        "S": rgba("#78603a"),
        "R": rgba("#b82428"),
        "W": rgba("#784c28"),
        "D": rgba("#523218"),
    }
    return draw_grid(grid, pal)


def make_weapon_rack():
    grid = [
        "................",
        "................",
        "...oo......oo...",
        "..oWWo....oWWo..",
        ".ooWWooooooWWoo.",
        "oHHMMMMMMMMMMSSo",
        ".ooWWooooooWWoo.",
        "..oWWo....oWWo..",
        ".ooWWooooooWWoo.",
        "oCCMMMMMMMMMMSSo",
        ".ooWWooooooWWoo.",
        "..oWWo....oWWo..",
        "..oDDo....oDDo..",
        ".oDDDooooooDDDo.",
        ".oooooooooooooo.",
        "................",
    ]
    pal = {
        "o": rgba("#20140c"),
        "W": rgba("#8a5c32"),
        "D": rgba("#5e3c1e"),
        "H": rgba("#e4edf8"),
        "M": rgba("#9aa8bc"),
        "S": rgba("#5a6678"),
        "C": rgba("#58dcf4"),
    }
    return draw_grid(grid, pal)


def make_wire_trap():
    grid = [
        "................",
        "................",
        "................",
        "................",
        "..oo........oo..",
        ".oWWo......oWWo.",
        ".oWWooooooooWWo.",
        ".oWWMMMMMMMMWWo.",
        ".oWDo..oo..oDWo.",
        ".oWDo.oSSo.oDWo.",
        ".oDDo.oSSo.oDDo.",
        ".oDDo..oo..oDDo.",
        "..oo........oo..",
        "................",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#18161a"),
        "W": rgba("#8a5c34"),
        "D": rgba("#5c3a1e"),
        "M": rgba("#b4c0d0"),
        "S": rgba("#6a7688"),
    }
    return draw_grid(grid, pal)


# ---------------------------------------------------------------------------
# 5. SCROLLS (14 icons)
# ---------------------------------------------------------------------------
def make_scroll(band_hi, band_mid, band_sh, emblem_fn=None, dark_parchment=False):
    # Classic rolled shinobi scroll: angled horizontal/slight-diagonal or upright rolled parchment with wooden caps
    # Upright rolled scroll with wooden rollers top & bottom + color-coded middle ribbon + emblem:
    grid = [
        "................",
        ".oo.oooooooo.oo.",
        "oGGoWWWWWWWWoGGo",
        "oDDoPPPPPPPPoDDo",
        ".oo.oPPPPPPo.oo.",
        "....oPPPPPPo....",
        "....oBHMMBSo....",
        "....oBMMMMSo....",
        "....oBMMMMSo....",
        "....oBSSSSSo....",
        "....oPPPPPPo....",
        ".oo.oSSSSSSo.oo.",
        "oGGoSSSSSSSSoGGo",
        "oDDoDDDDDDDDoDDo",
        ".oo.oooooooo.oo.",
        "................",
    ]
    # Even better: wider parchment (x=3..12) so jutsu emblem in center has 6x6 pixels!
    grid = [
        "................",
        ".oo.oooooooo.oo.",
        "oGGoWWWWWWWWoGGo",
        "oDDoPPPPPPPPoDDo",
        ".oo.oPPPPPPo.oo.",
        "...oPPPPPPPPo...",
        "...oBMMMMMMSo...",
        "...oBMMMMMMSo...",
        "...oBMMMMMMSo...",
        "...oBMMMMMMSo...",
        "...oPPPPPPPPo...",
        ".oo.oPPPPPPo.oo.",
        "oGGoSSSSSSSSoGGo",
        "oDDoSSSSSSSSoDDo",
        ".oo.oooooooo.oo.",
        "................",
    ]
    if dark_parchment:
        pal = {
            "o": rgba("#201410"),
            "G": rgba("#8a5228"),
            "D": rgba("#543014"),
            "W": rgba("#e8d4aa"),
            "P": rgba("#d8bf8c"),
            "S": rgba("#b09464"),
            "B": band_hi,
            "M": band_mid,
        }
    else:
        pal = {
            "o": rgba("#2a1d14"),
            "G": rgba("#9a6234"),
            "D": rgba("#623a1a"),
            "W": rgba("#f6ecd0"),
            "P": rgba("#ead9b4"),
            "S": rgba("#c4af86"),
            "B": band_hi,
            "M": band_mid,
        }
    img = draw_grid(grid, pal)
    px = img.load()
    # Bottom band shadow
    for x in range(4, 12):
        px[x, 9] = band_sh
    # Dark seal backing inside center x=5..10, y=6..9 for crisp emblem contrast
    seal_bg = rgba("#1e202c") if not dark_parchment else rgba("#161218")
    for sy in range(6, 10):
        for sx in range(5, 11):
            px[sx, sy] = seal_bg
    if emblem_fn:
        emblem_fn(px)
    return img


def emblem_blank(px):
    for p in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[p[0], p[1]] = rgba("#d8cfb8")


def emblem_lightning(px):
    c = rgba("#fff688")
    for p in ((8, 5), (7, 6), (8, 6), (6, 7), (7, 7), (8, 7), (9, 7), (7, 8), (8, 8), (7, 9), (6, 10)):
        px[p[0], p[1]] = c


def emblem_chidori_stream(px):
    c = rgba("#b8f8ff")
    for p in ((5, 6), (10, 6), (6, 7), (7, 7), (8, 7), (9, 7), (6, 8), (7, 8), (8, 8), (9, 8), (5, 9), (10, 9)):
        px[p[0], p[1]] = c


def emblem_eight_gates(px):
    c1 = rgba("#ff5040")
    c2 = rgba("#64f47c")
    for p in ((7, 6), (8, 6), (6, 7), (9, 7), (6, 8), (9, 8), (7, 9), (8, 9)):
        px[p[0], p[1]] = c1
    px[7, 7] = c2; px[8, 7] = c2; px[7, 8] = c2; px[8, 8] = c2


def emblem_kirin(px):
    c = rgba("#6cf0ff")
    hi = rgba("#ffe858")
    for p in ((9, 5), (8, 6), (7, 6), (6, 7), (7, 7), (8, 7), (9, 8), (8, 9), (7, 9), (6, 10)):
        px[p[0], p[1]] = c
    px[7, 7] = hi; px[8, 7] = hi


def emblem_rasengan(px):
    c = rgba("#aef6ff")
    hi = rgba("#ffffff")
    for p in ((7, 6), (8, 6), (6, 7), (9, 7), (6, 8), (9, 8), (7, 9), (8, 9)):
        px[p[0], p[1]] = c
    px[7, 7] = hi; px[8, 7] = c; px[7, 8] = c; px[8, 8] = hi


def emblem_rasenshuriken(px):
    c = rgba("#ffffff")
    core = rgba("#5ceeff")
    for p in ((7, 5), (8, 5), (5, 7), (10, 7), (5, 8), (10, 8), (7, 10), (8, 10), (6, 6), (9, 6), (6, 9), (9, 9)):
        px[p[0], p[1]] = c
    for p in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[p[0], p[1]] = core


def emblem_shadow_clone(px):
    c1 = rgba("#fff4d0")
    c2 = rgba("#302820")
    for p in ((6, 6), (6, 7), (6, 8), (6, 9), (9, 6), (9, 7), (9, 8), (9, 9)):
        px[p[0], p[1]] = c1
    px[7, 7] = c2; px[8, 8] = c2


def emblem_stone_spikes(px):
    c = rgba("#e4c898")
    sh = rgba("#5e462c")
    for p in ((7, 5), (7, 6), (8, 6), (6, 7), (7, 7), (8, 7), (9, 7), (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8)):
        px[p[0], p[1]] = c
    for p in ((6, 9), (7, 9), (8, 9), (9, 9)):
        px[p[0], p[1]] = sh


def emblem_water_dragon(px):
    c = rgba("#9ef0ff")
    hi = rgba("#ffffff")
    for p in ((6, 6), (7, 6), (8, 6), (9, 7), (7, 7), (6, 8), (8, 8), (9, 8), (7, 9), (8, 9)):
        px[p[0], p[1]] = c
    px[7, 6] = hi; px[8, 9] = hi


def emblem_sealed_ammo(px):
    c = rgba("#1e1818")
    hi = rgba("#f2e4c4")
    for p in ((6, 6), (7, 6), (8, 6), (9, 6), (6, 9), (7, 9), (8, 9), (9, 9), (6, 7), (9, 7), (6, 8), (9, 8)):
        px[p[0], p[1]] = c
    px[7, 7] = hi; px[8, 8] = hi


def emblem_clan_rebirth(px):
    c = rgba("#ffe058")
    for p in ((7, 6), (8, 6), (6, 7), (9, 7), (6, 8), (9, 8), (7, 9), (8, 9)):
        px[p[0], p[1]] = c
    px[7, 7] = rgba("#d42438"); px[8, 8] = rgba("#d42438")


def emblem_tracker(px):
    c = rgba("#b8ffe4")
    for p in ((7, 6), (8, 6), (6, 7), (9, 7), (6, 8), (9, 8), (7, 9), (8, 9), (7, 5), (8, 10), (5, 7), (10, 8)):
        px[p[0], p[1]] = c
    px[7, 7] = rgba("#ff4848"); px[8, 8] = rgba("#ff4848")


def emblem_summoning(px):
    c = rgba("#1a1010")
    hi = rgba("#f2d04c")
    for p in ((6, 6), (9, 6), (7, 7), (8, 7), (6, 8), (7, 8), (8, 8), (9, 8), (7, 9), (8, 9)):
        px[p[0], p[1]] = c
    px[7, 6] = hi; px[8, 6] = hi


# ---------------------------------------------------------------------------
# 6. SPAWN EGGS & MUSIC DISC (17 icons)
# ---------------------------------------------------------------------------
def make_spawn_egg(base_hi, base_mid, base_sh, accent_col, stripe_col=None, out_col=None):
    # Classic Minecraft 16x16 spawn egg silhouette
    if out_col is None:
        out_col = rgba("#161820")
    grid = [
        "................",
        "......oooo......",
        "....ooHHHHoo....",
        "...oHHHHHHHHo...",
        "...oHHHMMMMMo...",
        "..oHHMMMMMMMMSo.",
        "..oHHMMMMMMMMSo.",
        ".oHHMMMMMMMMMSSo",
        ".oHMMMMMMMMMMSSo",
        ".oHMMMMMMMMMMSSo",
        ".oMMMMMMMMMMMSSo",
        "..oMMMMMMMMMSSo.",
        "..oMMSSSSSSSSSo.",
        "...oSSSSSSSSSo..",
        "....ooooooooo...",
        "................",
    ]
    pal = {"o": out_col, "H": base_hi, "M": base_mid, "S": base_sh}
    img = draw_grid(grid, pal)
    px = img.load()
    # Classic spawn egg spots
    spots = [(5, 5), (6, 5), (5, 6), (10, 7), (11, 7), (10, 8), (4, 9), (5, 10), (8, 11), (9, 11), (9, 12)]
    for sx, sy in spots:
        px[sx, sy] = accent_col
    # Optional ninja headband stripe across upper egg
    if stripe_col:
        for x in range(3, 13):
            if px[x, 4][3] > 0 and px[x, 4] != out_col:
                px[x, 4] = stripe_col
        # Little metal plate gleam on stripe
        px[6, 4] = rgba("#dce4f0")
        px[7, 4] = rgba("#eef4fc")
        px[8, 4] = rgba("#dce4f0")
        px[9, 4] = rgba("#98a4b8")
    return img


def make_lonely_march_disc():
    # Classic slanted Minecraft 16x16 music disc
    grid = [
        "................",
        "................",
        ".....oooooo.....",
        "...ooDDMMMDoo...",
        "..oDDMMMMMMMDo..",
        ".oDMMMGGGGMMSSo.",
        ".oDMMGGGGGGMSSo.",
        ".oDMGGYooYGGSSo.",
        ".oDMGGYooYGGSSo.",
        ".oDMMGGGGGGSSSo.",
        ".oDDMMGGGGSSSDDo",
        "..oDDSSSSSSSDDo.",
        "...ooDDDDDDDoo..",
        ".....ooooooo....",
        "................",
        "................",
    ]
    pal = {
        "o": rgba("#0b0c10"),
        "D": rgba("#1a1c24"),
        "M": rgba("#343948"),
        "S": rgba("#232630"),
        "G": rgba("#389852"),
        "Y": rgba("#ebc038"),
    }
    return draw_grid(grid, pal)


# ---------------------------------------------------------------------------
# BUILD ALL 116 TEXTURES
# ---------------------------------------------------------------------------
def build_all_icons():
    icons = {}  # rel_path -> (category, Image)

    # --- Headbands (25) ---
    hb_specs = [
        ("headband_black_blank", CLOTH_BLACK, "blank", False),
        ("headband_blue_blank", CLOTH_BLUE, "blank", False),
        ("headband_red_blank", CLOTH_RED, "blank", False),
        ("headband_lava", CLOTH_RED, "lava", False),
        ("headband_youtube", CLOTH_RED, "youtube", False),
        ("headband_leaf", CLOTH_BLUE, "leaf", False),
        ("headband_leaf_scratched", CLOTH_BLUE, "leaf", True),
        ("headband_leaf_black", CLOTH_BLACK, "leaf", False),
        ("headband_leaf_black_scratched", CLOTH_BLACK, "leaf", True),
        ("headband_rock", CLOTH_BLACK, "rock", False),
        ("headband_rock_scratched", CLOTH_BLACK, "rock", True),
        ("headband_sand", CLOTH_BLACK, "sand", False),
        ("headband_sand_scratched", CLOTH_BLACK, "sand", True),
        ("headband_sound", CLOTH_BLACK, "sound", False),
        ("headband_sound_scratched", CLOTH_BLACK, "sound", True),
        ("headband_cloud", CLOTH_BLACK, "cloud", False),
        ("headband_cloud_scratched", CLOTH_BLACK, "cloud", True),
        ("headband_grass", CLOTH_BLACK, "grass", False),
        ("headband_grass_scratched", CLOTH_BLACK, "grass", True),
        ("headband_mist", CLOTH_BLACK, "mist", False),
        ("headband_mist_scratched", CLOTH_BLACK, "mist", True),
        ("headband_rain", CLOTH_BLACK, "rain", False),
        ("headband_rain_scratched", CLOTH_BLACK, "rain", True),
        ("headband_waterfall", CLOTH_BLACK, "waterfall", False),
        ("headband_waterfall_scratched", CLOTH_BLACK, "waterfall", True),
    ]
    for name, cpal, sym, scr in hb_specs:
        icons[f"armor/headbands/{name}.png"] = ("Headbands", make_headband(cpal, sym, scr))

    # --- Weapons & Consumables (21) ---
    weapons = {
        "kunai": make_kunai("normal"),
        "explosive_kunai": make_kunai("explosive"),
        "hiraishin_kunai": make_kunai("hiraishin"),
        "shuriken": make_shuriken(),
        "fuma_shuriken": make_fuma_shuriken(),
        "senbon": make_senbon(),
        "anbu_tanto": make_anbu_tanto(),
        "bone_sword": make_bone_sword(),
        "chakra_blades": make_chakra_blades(),
        "kubikiribocho": make_kubikiribocho(),
        "kusanagi_sword": make_kusanagi_sword(),
        "samehada": make_samehada(),
        "gunbai_uchiwa": make_gunbai_uchiwa(),
        "paperbomb": make_paperbomb(),
        "smoke_bomb": make_smoke_bomb(),
        "flash_bomb": make_flash_bomb(),
        "ichiraku_ramen": make_ichiraku_ramen(),
        "medical_pouch": make_medical_pouch(),
        "military_rations_pill": make_military_rations_pill(),
        "chakra_metal": make_ingot(rgba("#96f2ff"), rgba("#3ca8c8"), rgba("#215d74"), rgba("#122634")),
        "raw_chakra_metal": make_raw_chakra_metal(),
    }
    for name, img in weapons.items():
        icons[f"weapons/{name}.png"] = ("Weapons", img)

    # --- Armor, Masks, Hats, Vests (26) ---
    armor = {
        "akatsuki_cloak": make_cloak(rgba("#0b0c10"), rgba("#2a2d38"), rgba("#181a22"), rgba("#0e1016"), "akatsuki"),
        "sage_cloak": make_cloak(rgba("#32080a"), rgba("#d62830"), rgba("#a61920"), rgba("#6e1014"), "sage"),
        "anbu_armor": make_vest(rgba("#101218"), rgba("#7c8696"), rgba("#5e6672"), rgba("#3d444e"), rgba("#1c1f26"),
                                [(4, 5), (11, 5), (5, 7), (10, 7)], rgba("#949eae")),
        "warring_states_armor": make_vest(rgba("#1c1012"), rgba("#b8242a"), rgba("#8e181c"), rgba("#580e12"), rgba("#242226"),
                                          [(5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10)], rgba("#242226")),
        "chunin_vest": make_vest(rgba("#141c12"), rgba("#587648"), rgba("#3c5430"), rgba("#273820"), rgba("#182034"),
                                 [(5, 7), (6, 7), (9, 7), (10, 7), (5, 9), (6, 9), (9, 9), (10, 9), (10, 4)], rgba("#c32424")),
        "jonin_vest": make_vest(rgba("#141a12"), rgba("#4a6440"), rgba("#32442c"), rgba("#1f2c1a"), rgba("#1a2236"),
                                [(5, 7), (6, 7), (9, 7), (10, 7), (5, 8), (6, 8), (9, 8), (10, 8), (10, 4)], rgba("#c32424")),
        "cloud_jonin_vest": make_vest(rgba("#161a24"), rgba("#e4eaf2"), rgba("#c4ccd8"), rgba("#8e98a8"), rgba("#1c223e"),
                                      [(5, 6), (6, 7), (7, 8), (8, 9), (9, 10)], rgba("#3a4464")),
        "mist_jonin_vest": make_vest(rgba("#12161c"), rgba("#5a6676"), rgba("#3d4652"), rgba("#272e38"), rgba("#181e26"),
                                     [(5, 7), (6, 7), (9, 7), (10, 7)], rgba("#6e7c8e")),
        "rock_jonin_vest": make_vest(rgba("#241210"), rgba("#b44c3c"), rgba("#8c382c"), rgba("#5c241c"), rgba("#4e382a"),
                                     [(5, 7), (6, 7), (9, 7), (10, 7)], rgba("#3a281e")),
        "sand_jonin_vest": make_vest(rgba("#241d16"), rgba("#ccb07c"), rgba("#a68c5e"), rgba("#766240"), rgba("#3a2e28"),
                                     [(5, 7), (6, 7), (9, 7), (10, 7)], rgba("#665236")),
        "shinobi_leggings": make_leggings(rgba("#121622"), rgba("#3a4866"), rgba("#26324a"), rgba("#182032"),
                                          [(4, 7), (5, 7), (4, 8), (5, 8)], rgba("#e6e4dc")),
        "anbu_leggings": make_leggings(rgba("#0e1014"), rgba("#4a525e"), rgba("#2c303a"), rgba("#1a1d24"),
                                       [(4, 6), (5, 6), (10, 6), (11, 6)], rgba("#6e7684")),
        "warring_states_leggings": make_leggings(rgba("#161216"), rgba("#444048"), rgba("#2a262c"), rgba("#1a181c"),
                                                 [(3, 4), (4, 4), (5, 4), (10, 4), (11, 4), (12, 4), (3, 5), (4, 5), (11, 5), (12, 5)], rgba("#941a1e")),
        "shinobi_sandals": make_boots(rgba("#101622"), rgba("#3c4c6e"), rgba("#273450"), rgba("#182034"),
                                      [(2, 11), (13, 11), (3, 10), (12, 10)], rgba("#d8c2a4")),
        "anbu_boots": make_boots(rgba("#0e1014"), rgba("#5a6270"), rgba("#383e48"), rgba("#20242c"),
                                 [(3, 7), (4, 7), (11, 7), (12, 7)], rgba("#788292")),
        "warring_states_boots": make_boots(rgba("#181214"), rgba("#a41e22"), rgba("#741418"), rgba("#2a262c"),
                                           [(2, 10), (3, 10), (12, 10), (13, 10)], rgba("#242226")),
        "kage_hat": make_kage_hat(rgba("#d82830"), rgba("#b01c22"), rgba("#7a1016"), rgba("#e4c884"), rgba("#c4a460"), rgba("#b01c22")),
        "kazekage_hat": make_kage_hat(rgba("#30b8a8"), rgba("#20988a"), rgba("#146c62"), rgba("#ead290"), rgba("#caa868"), rgba("#20988a")),
        "mizukage_hat": make_kage_hat(rgba("#3878d0"), rgba("#2462b8"), rgba("#184488"), rgba("#d8e6f6"), rgba("#a6bcd6"), rgba("#2462b8")),
        "raikage_hat": make_kage_hat(rgba("#5c58c0"), rgba("#4440a4"), rgba("#2c2874"), rgba("#f4d87c"), rgba("#d0b052"), rgba("#4440a4")),
        "tsuchikage_hat": make_kage_hat(rgba("#c47832"), rgba("#a86224"), rgba("#784418"), rgba("#e8c87e"), rgba("#bc9a54"), rgba("#a86224")),
        "red_anbu_mask": make_anbu_mask(rgba("#dc242a")),
        "blue_anbu_mask": make_anbu_mask(rgba("#2464d8")),
        "green_anbu_mask": make_anbu_mask(rgba("#249644")),
        "yellow_anbu_mask": make_anbu_mask(rgba("#e8c424")),
        "mist_anbu_mask": make_anbu_mask(rgba("#d82830"), mist_style=True),
    }
    for name, img in armor.items():
        icons[f"armor/{name}.png"] = ("Armor", img)

    # --- Blocks (13) ---
    ore_veins = [(4, 8), (5, 9), (4, 11), (6, 11), (9, 9), (11, 8), (10, 11), (6, 4), (9, 3)]
    blocks = {
        "bonsai_tree": make_bonsai_tree(),
        "chakra_metal_block": make_iso_block(
            rgba("#7cf0ff"), rgba("#42b8d4"),
            rgba("#328ea8"), rgba("#226074"),
            rgba("#28748c"), rgba("#1b4c5e"),
            rgba("#122c38"),
            [(5, 3), (6, 4), (8, 4), (4, 8), (5, 9), (10, 9), (11, 8)],
            rgba("#aaf8ff"),
        ),
        "chakra_metal_ore": make_iso_block(
            rgba("#9a9a9e"), rgba("#7e7e82"),
            rgba("#6e6e72"), rgba("#56565a"),
            rgba("#5e5e62"), rgba("#48484c"),
            rgba("#28282c"),
            ore_veins, rgba("#48dcf2"),
        ),
        "deepslate_chakra_metal_ore": make_iso_block(
            rgba("#66666e"), rgba("#4e4e56"),
            rgba("#42424a"), rgba("#2e2e36"),
            rgba("#36363e"), rgba("#24242a"),
            rgba("#16161c"),
            ore_veins, rgba("#48dcf2"),
        ),
        "makibishi": make_makibishi(),
        "mission_board": make_mission_board(),
        "shoji_panel": make_shoji_panel(),
        "stone_lantern": make_stone_lantern(),
        "tatami": make_tatami(is_slab=False),
        "tatami_slab": make_tatami(is_slab=True),
        "training_dummy": make_training_dummy(),
        "weapon_rack": make_weapon_rack(),
        "wire_trap": make_wire_trap(),
    }
    for name, img in blocks.items():
        icons[f"blocks/{name}.png"] = ("Blocks", img)

    # --- Scrolls (14) ---
    scrolls_sub = {
        "blank_jutsu_scroll": make_scroll(rgba("#969aa4"), rgba("#747882"), rgba("#50545e"), emblem_blank),
        "scroll_chidori": make_scroll(rgba("#5ce0ff"), rgba("#2898d8"), rgba("#185e96"), emblem_lightning),
        "scroll_chidori_stream": make_scroll(rgba("#78ecff"), rgba("#1e6cc4"), rgba("#124284"), emblem_chidori_stream),
        "scroll_eight_gates": make_scroll(rgba("#f25c48"), rgba("#b82428"), rgba("#781216"), emblem_eight_gates),
        "scroll_kirin": make_scroll(rgba("#7898ff"), rgba("#3c50c4"), rgba("#222e84"), emblem_kirin),
        "scroll_rasengan": make_scroll(rgba("#88e8ff"), rgba("#30a4e8"), rgba("#1a669e"), emblem_rasengan),
        "scroll_rasenshuriken": make_scroll(rgba("#96f6e8"), rgba("#2eb8a8"), rgba("#18766c"), emblem_rasenshuriken),
        "scroll_shadow_clone": make_scroll(rgba("#ffc854"), rgba("#dc8220"), rgba("#965010"), emblem_shadow_clone),
        "scroll_stone_spikes": make_scroll(rgba("#c28e54"), rgba("#8c5c2c"), rgba("#5c3a18"), emblem_stone_spikes),
        "scroll_water_dragon": make_scroll(rgba("#64c8f8"), rgba("#2274c4"), rgba("#144884"), emblem_water_dragon),
        "sealed_ammo_scroll": make_scroll(rgba("#c83838"), rgba("#8a1c20"), rgba("#540e12"), emblem_sealed_ammo),
    }
    for name, img in scrolls_sub.items():
        icons[f"scrolls/{name}.png"] = ("Scrolls", img)

    scrolls_root = {
        "clan_rebirth_scroll": make_scroll(rgba("#b858e8"), rgba("#7828b0"), rgba("#4a1474"), emblem_clan_rebirth, dark_parchment=True),
        "shinobi_tracker_scroll": make_scroll(rgba("#4ae2a4"), rgba("#1c9868"), rgba("#105e40"), emblem_tracker),
        "summoning_contract_scroll": make_scroll(rgba("#dc3238"), rgba("#9a181e"), rgba("#5c0c10"), emblem_summoning, dark_parchment=True),
    }
    for name, img in scrolls_root.items():
        icons[f"{name}.png"] = ("Scrolls", img)

    # --- Spawn Eggs & Music Disc (17) ---
    eggs = {
        "konoha_ninja_spawn_egg": make_spawn_egg(
            rgba("#547c48"), rgba("#3a5a32"), rgba("#243a1e"), rgba("#c82828"), stripe_col=rgba("#253449")),
        "konoha_villager_spawn_egg": make_spawn_egg(
            rgba("#6a9866"), rgba("#4a7648"), rgba("#2e4e2c"), rgba("#e2c694")),
        "suna_ninja_spawn_egg": make_spawn_egg(
            rgba("#d4b47e"), rgba("#b29462"), rgba("#7a623e"), rgba("#483628"), stripe_col=rgba("#282a30")),
        "suna_villager_spawn_egg": make_spawn_egg(
            rgba("#ecd29a"), rgba("#d4b87e"), rgba("#967a4c"), rgba("#6e5234")),
        "kiri_ninja_spawn_egg": make_spawn_egg(
            rgba("#3e6e84"), rgba("#264e60"), rgba("#163240"), rgba("#a6c4d0"), stripe_col=rgba("#202834")),
        "kiri_villager_spawn_egg": make_spawn_egg(
            rgba("#649ea8"), rgba("#487c8a"), rgba("#2c525e"), rgba("#c4d8e0")),
        "kumo_ninja_spawn_egg": make_spawn_egg(
            rgba("#446296"), rgba("#294068"), rgba("#1a2844"), rgba("#dce4f0"), stripe_col=rgba("#242834")),
        "kumo_villager_spawn_egg": make_spawn_egg(
            rgba("#7490c4"), rgba("#5872a2"), rgba("#384a6e"), rgba("#e8d49c")),
        "iwa_ninja_spawn_egg": make_spawn_egg(
            rgba("#9c483c"), rgba("#6f3027"), rgba("#461e18"), rgba("#c49e7c"), stripe_col=rgba("#282428")),
        "iwa_villager_spawn_egg": make_spawn_egg(
            rgba("#bc725e"), rgba("#9c5644"), rgba("#663428"), rgba("#e2be9c")),
        "akatsuki_ninja_spawn_egg": make_spawn_egg(
            rgba("#282c3a"), rgba("#181c26"), rgba("#0e1016"), rgba("#dc2028")),
        "rogue_ninja_spawn_egg": make_spawn_egg(
            rgba("#3e485c"), rgba("#27303f"), rgba("#161a24"), rgba("#c8262c"), stripe_col=rgba("#181c24")),
        "village_ninja_spawn_egg": make_spawn_egg(
            rgba("#344476"), rgba("#212c50"), rgba("#141a34"), rgba("#9cb0cc"), stripe_col=rgba("#263044")),
        "chunin_champion_spawn_egg": make_spawn_egg(
            rgba("#6ca04c"), rgba("#447430"), rgba("#284a1c"), rgba("#ffd838"), stripe_col=rgba("#e8b020")),
        "sage_trial_boss_spawn_egg": make_spawn_egg(
            rgba("#c65038"), rgba("#8e2a1e"), rgba("#581610"), rgba("#f4c838"), stripe_col=rgba("#e08a24")),
        "chakra_wolf_spawn_egg": make_spawn_egg(
            rgba("#3e485a"), rgba("#262b36"), rgba("#141820"), rgba("#48d8f8")),
    }
    for name, img in eggs.items():
        icons[f"{name}.png"] = ("Spawn Eggs & Disc", img)

    icons["lonely_march.png"] = ("Spawn Eggs & Disc", make_lonely_march_disc())

    return icons


def write_contact_sheet(icons, out_path):
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    scale = 4
    icon_px = 16 * scale  # 64px
    cols = 8
    cell_w = 176
    cell_h = 96

    # Group by category in fixed order
    cat_order = ["Headbands", "Weapons", "Armor", "Blocks", "Scrolls", "Spawn Eggs & Disc"]
    grouped = {c: [] for c in cat_order}
    for rel, (cat, img) in sorted(icons.items()):
        grouped[cat].append((rel, img))

    font = ImageFont.load_default()
    header_h = 28
    total_h = 16
    for cat in cat_order:
        items = grouped[cat]
        rows = (len(items) + cols - 1) // cols
        total_h += header_h + rows * cell_h + 12

    sheet_w = cols * cell_w + 32
    sheet = Image.new("RGBA", (sheet_w, total_h), (28, 30, 38, 255))
    draw = ImageDraw.Draw(sheet)

    y_cursor = 16
    for cat in cat_order:
        items = grouped[cat]
        draw.rectangle([16, y_cursor, sheet_w - 16, y_cursor + 22], fill=(44, 48, 60, 255))
        draw.text((24, y_cursor + 5), f"{cat} ({len(items)})", fill=(235, 240, 250, 255), font=font)
        y_cursor += header_h

        for idx, (rel, img) in enumerate(items):
            r = idx // cols
            c = idx % cols
            cx = 16 + c * cell_w
            cy = y_cursor + r * cell_h

            # Subtle dark slot box
            box_x = cx + (cell_w - icon_px) // 2
            box_y = cy + 4
            draw.rectangle([box_x - 2, box_y - 2, box_x + icon_px + 1, box_y + icon_px + 1],
                           fill=(46, 50, 62, 255), outline=(72, 78, 94, 255))
            up = img.resize((icon_px, icon_px), Image.Resampling.NEAREST)
            sheet.paste(up, (box_x, box_y), up)

            label = os.path.splitext(os.path.basename(rel))[0]
            if len(label) > 24:
                label = label[:22] + ".."
            draw.text((cx + 6, box_y + icon_px + 6), label, fill=(210, 216, 228, 255), font=font)

        rows = (len(items) + cols - 1) // cols
        y_cursor += rows * cell_h + 12

    sheet.save(out_path, "PNG")


def main():
    # Remove obsolete unreferenced headband textures cleanly
    obsolete = [
        os.path.join(TEX_ITEM, "armor", "headbands", "headband_black_block.png"),
        os.path.join(TEX_ITEM, "armor", "headbands", "headband_blue.png"),
        os.path.join(TEX_ITEM, "armor", "headbands", "headband_black.png"),
        os.path.join(TEX_ITEM, "armor", "headbands", "headband_black_rev.png"),
    ]
    for path in obsolete:
        if os.path.exists(path):
            os.remove(path)
            print(f"Removed obsolete texture: {os.path.relpath(path, ROOT)}")

    icons = build_all_icons()
    for rel, (_, img) in sorted(icons.items()):
        assert img.size == (16, 16) and img.mode == "RGBA", f"Bad icon {rel}: {img.size} {img.mode}"
        out_file = os.path.join(TEX_ITEM, rel)
        os.makedirs(os.path.dirname(out_file), exist_ok=True)
        img.save(out_file, "PNG")

    write_contact_sheet(icons, CONTACT_SHEET_PATH)
    print(f"Generated {len(icons)} crisp 16x16 RGBA icons.")
    print(f"Saved 4x labeled contact sheet to {CONTACT_SHEET_PATH}")


if __name__ == "__main__":
    main()
