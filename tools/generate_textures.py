#!/usr/bin/env python3
"""Original pixel art generator for Bounty Harvest (no vanilla assets are reused)."""

from __future__ import annotations

import random
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ITEM_TEX = ROOT / "src/main/resources/assets/bountyharvest/textures/item"
BLOCK_TEX = ROOT / "src/main/resources/assets/bountyharvest/textures/block"
MOB_EFFECT_TEX = ROOT / "src/main/resources/assets/bountyharvest/textures/mob_effect"
PREVIEW = ROOT / "docs/preview"

SIZE = 16
CROPS = ("carrot", "potato", "beetroot", "wheat")
# Each ramp runs from a colored edge through shadow and midtone to sunlit pixels.
RAMPS = {
    "carrot": "813211 c84b0c f38012 ffb536 ffde75",
    "potato": "754122 a65d23 d98f38 f2be5c ffe298",
    "beetroot": "66142f 951c41 ca2748 f05460 ff9481",
    "wheat": "77431c ad7021 dfa32d f8d357 fff0a0",
    "gold": "894508 c67c09 ffb911 ffeb4e fffff0",
    "bread": "643315 984612 cb7221 e79938 ffd576",
    "baked": "5c321e 86421c b76128 dc8c37 f7be65",
    "roasted": "52152b 78172f a62a36 da4741 ff8755",
    "leaf": "25421d 3f681e 669629 96c733 cce864",
    "mint": "134341 136458 199c81 41d5a4 99ffca",
    "violet": "37225e 54328e 8450c6 b77ff1 e4c5ff",
    "blue": "233366 334ea1 467dda 71b8fe b5ecff",
    "cyan": "124260 146382 1c9eba 50ddd6 c2fff2",
    "wood": "402718 69391d 98562a c48844 e8b368",
    "iron": "414049 74737a a5a6ae d7dbdc ffffff",
}
ODD = dict(zip(CROPS, ("cyan", "blue", "violet", "cyan")))


def new():
    return Image.new("RGBA", (SIZE, SIZE))


def stamp(img, x, y, pattern, ramp, edge=True):
    """Stamp hand-placed pixels, with a one-pixel contour where needed."""
    colors = ['#' + c for c in RAMPS[ramp].split()]
    pixels = {(x+i, y+j): int(v) for j, row in enumerate(pattern.split())
              for i, v in enumerate(row) if v != '.'}
    draw = ImageDraw.Draw(img)
    if edge:
        for u, v in pixels:
            for point in ((u-1, v), (u+1, v), (u, v-1), (u, v+1)):
                draw.point(point, colors[0])
    for point, value in pixels.items():
        draw.point(point, colors[value])


CROWN = "3..4..3 23.3.32 1333331 .22122."
ROOTS = {
    "carrot": ("...3322 ..343221 .3321121 .3222221 3222211 21121 2211 21 1", 2, 6),
    "potato": ("....33333 ..34433332 .3433322322 34323333322 333333222221 232222221221 12222122211 .112222111 ...1111", 2, 4),
    "beetroot": ("..3322233 .343333222 34332222221 33222222221 2222222211 .12221111 ...111 .....1 ....1", 2, 6),
}
SPROUT = "....32 33..21 .22.1.33 ..21221 ...11"
EAR = "...3 .3.2 .32.3 ..22 ..132 .32 ..13 ..2"


def produce(crop, kind, cooked=False):
    img = new()
    odd = kind == "strange"
    leaf = "mint" if odd else "leaf"
    ramp = ODD[crop] if odd else crop
    if cooked:
        ramp = dict(zip(CROPS, ("gold", "baked", "roasted", "bread")))[crop]
    if crop == "wheat" and cooked:
        stamp(img, 2, 4, """
        ....333333
        ...34233432
        ..3314223422
        .34321423132
        331332122221
        23213222211
        222221111
        11111
        """, ramp)
        stamp(img, 5, 7, "4...4.4 .3...3.3 ..2", "cyan" if odd else "wheat", False)
    elif crop == "beetroot" and cooked:
        for x, y in ((5, 3), (1, 8)):
            stamp(img, x, y, "..33333 .3221223 321333122 231222132 122333221 .1111111", ramp)
            stamp(img, x+2, y+1, ".333 3...3 .333", "violet" if odd else "beetroot", False)
    elif crop == "wheat":
        for x, y in ((1, 4), (5, 2), (9, 1)):
            ImageDraw.Draw(img).line((x+2, y+6, 5, 15), '#93622c', 2)
            stamp(img, x, y, EAR, ramp)
        stamp(img, 4, 11, "33221 22111", "violet" if odd else "leaf")
    else:
        if crop == "carrot":
            stamp(img, 7, 1, SPROUT, leaf)
        elif crop == "beetroot":
            stamp(img, 3, 1, "....32 33..32..33 232.21.32 .1212121 ...121", leaf)
        pattern, x, y = ROOTS[crop]
        stamp(img, x, y, pattern, ramp)
        if cooked and crop == "potato":
            stamp(img, 3, 4, "..333333 .34444333 2333344432 .22233321", "cyan" if odd else "wheat")
    if odd:
        stamp(img, 1, 2 if crop != "wheat" else 0, ".3 343 .3", "violet", False)
    return img


def dream_king_icon(crop):
    img = produce(crop, "king")
    stamp(img, 1, 1, CROWN, "gold")
    return img


def charm_icon(crop):
    img = new()
    stamp(img, 3, 1, "..333333 .32....22 32......21 2........1 12......21 .12....21 ..122221", "wood")
    stamp(img, 4, 6, ".333333 34222223 32111122 21....12 21....12 22....21 12222221 .112211", "gold")
    stamp(img, 4, 7, {
        "carrot": "....33 ...3422 ..33221 .32211 .221 21 1",
        "potato": "..3333 .343332 33233221 23222221 .122211 ..111",
        "beetroot": "...1 .33233 3422221 3222211 .1111 ...1 ....1",
        "wheat": "...3 .3.23 .232.3 ..223 .32.3 ..22 ..1",
    }[crop], crop)
    if crop in ("carrot", "beetroot"):
        stamp(img, 9 if crop == "carrot" else 5, 5, "3..3 .232 ..1", "leaf", False)
    return img


def shovel_icon():
    img = new()
    stamp(img, 1, 6, ".......3 ......32 .....32 ....32 ...32 ..32 .32 32 2", "wood")
    stamp(img, 7, 1, "....444 ...4333 .443332 4333332 332222 32221 .211", "iron")
    stamp(img, 6, 7, "32 .21", "gold")
    return img


def guide_book_icon():
    img = new()
    stamp(img, 2, 2, "33333333333 " + "21111111111 "*9 + "23444444443 12222222222", "wood")
    stamp(img, 3, 2, "2333333333 " + "1212222222 "*8 + "1111111111", "mint", False)
    stamp(img, 6, 3, "...3 .3.23 .232.3 ..223 .32.3 ..22 .2 2", "gold", False)
    stamp(img, 10, 12, "32 32 2", "beetroot", False)
    return img


KING_PARTS = ("north_west", "north_east", "south_west", "south_east")
BERRY = ".33. 3432 2321 .11."
SPARKLE = ".4. 434 .4."


def plant_base(crop, leaf, ramp):
    """The collaborator's 16x16 plant silhouette with configurable palettes."""
    img = new()
    if crop == "wheat":
        for x, y in ((0, 4), (5, 1), (10, 3)):
            stamp(img, x, y, EAR + " ..2 ..2 ..2 ..2 ..2 ..2 ..2", ramp)
        stamp(img, 0, 10, "3....3.....3 .2..32....2...3 .212.2...21..2 ..21.21.21..22 ..22..212..21 ...1...1...1", leaf, False)
    else:
        stamp(img, 0, 2, """
        .......33
        .33...332...33
        3322..321..3322
        .221..21..3221
        ..121.21.121
        ....112112...33
        333..121...33222
        .2222.12..22211
        ...11212111
        .....12121
        ......121
        """, leaf)
        fruit = {
            "carrot": ".332. .4321 33221 32211 .221 .21",
            "potato": "..332 .34332 332222 222211 .1111",
            "beetroot": ".3322 343221 322221 .1211 ...1",
        }[crop]
        for x, y in ((1, 10), (9, 10), (5, 9)):
            stamp(img, x, y, fruit, ramp)
    return img


def block_plant(kind, crop, king=False, part=""):
    """strange = recoloured, bountiful = original colours, king = vivid + sparkles."""
    if king:
        index = KING_PARTS.index(part) if part in KING_PARTS else 0
        leaf = ("leaf", "mint", "leaf", "mint")[index]
        ramp = (crop, "gold", ODD[crop], crop)[index]
        img = plant_base(crop, leaf, ramp)

        # A coloured berry cluster makes every single king tile polychromatic;
        # the four cells then differ in their main/leaf palette and accents.
        accents = (
            (ODD[crop], "gold", "cyan"),
            (crop, "violet", "mint"),
            ("gold", crop, "cyan"),
            (ODD[crop], "gold", "violet"),
        )[index]
        accent_positions = (
            ((0, 5), (11, 4), (7, 6)),
            ((0, 4), (11, 5), (6, 7)),
            ((1, 5), (11, 5), (7, 6)),
            ((0, 5), (11, 4), (7, 6)),
        )[index]
        if crop == "wheat":
            # Extra ears in accent hues make the golden stalk busier than a bountiful one.
            for (x, y), accent in zip(((1, 6), (6, 5), (11, 6)), accents[:2]):
                stamp(img, x, y, EAR + " ..2 ..2 ..2 ..2", accent)
        else:
            for (x, y), accent in zip(accent_positions, accents):
                stamp(img, x, y, BERRY, accent, False)

        if "south" in part:
            img = img.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
        crown_x = 8 if "west" in part else 1
        stamp(img, crown_x, 1, CROWN, "gold")
        # Small coloured gems on the crown.
        stamp(img, crown_x + 3, 2, "4", "cyan" if index % 2 == 0 else "violet", False)
        stamp(img, crown_x + 1, 4, "4", "violet" if index % 2 == 0 else "cyan", False)
        # Hand-placed sparkles echo the ambient END_ROD / WITCH particles.
        sparkle_positions = (
            ((0, 0), (13, 6), (2, 12)),
            ((13, 0), (1, 6), (11, 12)),
            ((0, 13), (13, 1), (2, 6)),
            ((12, 13), (0, 1), (14, 6)),
        )[index]
        colors = ("gold", "cyan", "violet")
        for (x, y), color in zip(sparkle_positions, colors):
            stamp(img, x, y, SPARKLE, color, False)
        return img

    odd = kind == "strange"
    leaf = "mint" if odd else "leaf"
    ramp = ODD[crop] if odd else crop
    img = plant_base(crop, leaf, ramp)
    if odd:
        stamp(img, 1, 0, ".3 343 .3", "violet", False)
    if kind == "bountiful":
        # Original colours, original ramp: the larger silhouette is carried by
        # the scaled block model and the full-size plant icon.
        if crop == "wheat":
            stamp(img, 3, 6, EAR + " ..2 ..2 ..2 ..2", ramp)
        else:
            fruit = {
                "carrot": ".332. .4321 33221 32211 .221 .21",
                "potato": "..332 .34332 332222 222211 .1111",
                "beetroot": ".3322 343221 322221 .1211 ...1",
            }[crop]
            stamp(img, 5, 6, fruit, ramp)
    return img


def plant_icon(crop, kind, king):
    img = block_plant(kind, crop, king)
    if kind != "strange":
        # Bountiful and king plants keep the full 16x16 silhouette, so their
        # inventory icon is visibly larger than the strange plant's icon.
        return img
    img = img.resize((14, 13), Image.Resampling.NEAREST)
    rooted = new()
    rooted.alpha_composite(img, (1, 0))
    img = rooted
    stamp(img, 3, 13, "3342332233 .22212221", "wood")
    return img


def fruitful_land_textures():
    rng = random.Random(413)
    textures = {}
    for face in ("bottom", "side", "top"):
        img = new()
        draw = ImageDraw.Draw(img)
        for y in range(16):
            for x in range(16):
                row = y % 4
                if face == "top":
                    color = ("#502e20", "#956039", "#805031", "#6a3923")[row]
                else:
                    color = "#75462e" if face == "bottom" or y > 3 else "#52321f"
                draw.point((x, y), color)
        for _ in range(54):
            x, y = rng.randrange(16), rng.randrange(16)
            draw.line((x, y, x+rng.randrange(2), y), rng.choice(("#563428", "#915e40", "#633923")))
        if face != "bottom":
            for x, y in ((2, 1), (10, 2), (6, 6), (13, 9), (3, 13), (9, 14)):
                if face == "top" or y < 4:
                    stamp(img, x, y, "32", "wheat", False)
        textures["fruitful_land_" + face] = img
    return textures


def crimson_rush_icon():
    """18x18 HUD icon for the stacking bow-hit effect."""
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # Warm speed streaks trailing behind the arrow.
    for y, color, end in ((4, "#ffcf62", 8), (9, "#ff7d3d", 10), (14, "#a63350", 7)):
        d.line((1, y, end, y), fill=color, width=2)
    # A rose-coloured arrowhead with a gold inset and dark contour.
    d.polygon([(5, 2), (16, 9), (5, 16), (8, 9)], fill="#3a1523")
    d.polygon([(6, 4), (14, 9), (6, 14), (8, 9)], fill="#c23858")
    d.polygon([(8, 6), (12, 9), (8, 12), (9, 9)], fill="#ffd66b")
    d.point((14, 9), fill="#fff5c8")
    d.point((3, 2), fill="#b7fff0")
    d.point((3, 16), fill="#e4c5ff")
    return img


def sweetroot_ward_icon():
    """18x18 HUD icon for the armor's periodic absorption shield."""
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # Dark-rimmed golden shield with a rounded, root-like silhouette.
    d.polygon([(9, 1), (16, 4), (16, 9), (14, 13), (9, 17), (4, 13), (2, 9), (2, 4)], fill="#3b2118")
    d.polygon([(9, 3), (14, 5), (14, 8), (12, 12), (9, 15), (6, 12), (4, 8), (4, 5)], fill="#c45a3c")
    d.polygon([(9, 3), (14, 5), (14, 8), (9, 10), (4, 8), (4, 5)], fill="#f0a24b")
    # A pale root with green sprout at the top, drawn inside the shield.
    d.line((9, 6, 9, 12), fill="#7c3b24", width=2)
    d.line((9, 7, 9, 11), fill="#ffe6a6", width=1)
    d.polygon([(9, 7), (5, 4), (8, 6)], fill="#a7db65")
    d.polygon([(9, 7), (13, 4), (10, 6)], fill="#64a94b")
    d.point((9, 13), fill="#fff4c9")
    d.point((11, 10), fill="#ffe6a6")
    return img


def save(img: Image.Image, directory: Path, name: str):
    directory.mkdir(parents=True, exist_ok=True)
    img.save(directory / f"{name}.png")


def checker(size: int, cell: int = 8) -> Image.Image:
    bg = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(bg)
    for y in range(0, size, cell):
        for x in range(0, size, cell):
            if (x // cell + y // cell) % 2 == 0:
                d.rectangle((x, y, x + cell - 1, y + cell - 1), fill=(62, 68, 87, 255))
            else:
                d.rectangle((x, y, x + cell - 1, y + cell - 1), fill=(52, 58, 76, 255))
    return bg


def make_sheet(entries, columns: int, cell: int, scale: int, out_file: Path):
    rows = (len(entries) + columns - 1) // columns
    sheet = Image.new("RGBA", (columns * cell, rows * cell), (34, 39, 54, 255))
    for i, (label, img) in enumerate(entries):
        x = (i % columns) * cell
        y = (i // columns) * cell
        tile = checker(cell, 8)
        big = img.resize((SIZE * scale, SIZE * scale), Image.Resampling.NEAREST)
        tile.alpha_composite(big, (8, 8))
        sheet.paste(tile, (x, y))
    out_file.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out_file)


def main():
    # --- item icons ---
    items = {}
    for kind in ("strange", "bountiful"):
        for crop in CROPS:
            items[f"{kind}_{crop}"] = produce(crop, kind)
        meals = (f"{kind}_golden_carrot", f"baked_{kind}_potato", f"roasted_{kind}_beetroot", f"{kind}_bread")
        for crop, meal in zip(CROPS, meals):
            items[meal] = produce(crop, kind, True)
    for crop in CROPS:
        items[f"dream_{crop}_king"] = dream_king_icon(crop)
    for crop in CROPS:
        items[f"{crop}_charm"] = charm_icon(crop)
    items["root_shovel"] = shovel_icon()
    items["guide_book"] = guide_book_icon()

    plant_items = {}
    for kind in ("strange", "bountiful", "king"):
        for crop in CROPS:
            plant_items[f"{kind}_{crop}_plant"] = plant_icon(crop, kind, kind == "king")

    for name, img in {**items, **plant_items}.items():
        save(img, ITEM_TEX, name)
    effect_icons = {
        "crimson_rush": crimson_rush_icon(),
        "sweetroot_ward": sweetroot_ward_icon(),
    }
    for name, img in effect_icons.items():
        save(img, MOB_EFFECT_TEX, name)

    # --- block textures ---
    block_textures = {}
    for crop in CROPS:
        for kind in ("strange", "bountiful"):
            name = f"{kind}_{crop}_plant"
            img = block_plant(kind, crop)
            block_textures[name] = img
            save(img, BLOCK_TEX, name)
        for part in ("north_west", "north_east", "south_west", "south_east"):
            name = f"king_{crop}_plant_{part}"
            img = block_plant("king", crop, True, part)
            block_textures[name] = img
            save(img, BLOCK_TEX, name)
    for name, img in fruitful_land_textures().items():
        block_textures[name] = img
        save(img, BLOCK_TEX, name)

    # --- human-readable preview sheets ---
    PREVIEW.mkdir(parents=True, exist_ok=True)
    make_sheet([(k, v) for k, v in items.items()], 4, 144, 8, PREVIEW / "items.png")
    make_sheet([(k, v) for k, v in plant_items.items()], 4, 144, 8, PREVIEW / "plants.png")
    make_sheet([(k, v) for k, v in block_textures.items() if k.startswith("strange_") or k.startswith("bountiful_")], 4, 144, 8, PREVIEW / "block_plants.png")
    make_sheet([(k, v) for k, v in block_textures.items() if k.startswith("king_")], 4, 144, 8, PREVIEW / "block_kings.png")
    new_item_names = ("dream_carrot_king", "dream_potato_king", "dream_beetroot_king", "dream_wheat_king",
                      "carrot_charm", "potato_charm", "beetroot_charm", "wheat_charm")
    make_sheet([(k, items[k]) for k in new_item_names], 4, 144, 8, PREVIEW / "new_items.png")
    make_sheet([(k, block_textures[k]) for k in ("fruitful_land_top", "fruitful_land_side", "fruitful_land_bottom")],
               3, 144, 8, PREVIEW / "fruitful_land.png")
    make_sheet([("guide_book", items["guide_book"])], 1, 144, 8, PREVIEW / "guide_book.png")
    make_sheet([("crimson_rush", effect_icons["crimson_rush"])], 1, 160, 8, PREVIEW / "crimson_rush.png")
    # a reference render of a 2x2 king top view for the README
    king_crops = []
    for crop in CROPS:
        tile = Image.new("RGBA", (2 * SIZE, 2 * SIZE))
        for i, part in enumerate(("north_west", "north_east", "south_west", "south_east")):
            ox, oz = i % 2, i // 2
            tile.alpha_composite(block_textures[f"king_{crop}_plant_{part}"], (ox * SIZE, oz * SIZE))
        king_crops.append(tile.resize((192, 192), Image.Resampling.NEAREST))
    sheet = Image.new("RGBA", (4 * 212, 220), (34, 39, 54, 255))
    for i, tile in enumerate(king_crops):
        sheet.alpha_composite(tile, (8 + i * 212, 14))
    sheet.save(PREVIEW / "king_clusters.png")
    print("generated", len(items), "item icons,", len(plant_items), "plant icons,", len(block_textures),
          "block textures,", len(effect_icons), "mob effect icons")


if __name__ == "__main__":
    main()
