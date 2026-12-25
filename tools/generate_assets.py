#!/usr/bin/env python3
"""Generates data pack, model, item-definition, and localization JSON."""

from __future__ import annotations

import json
import balance
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/bountyharvest"
DATA = RES / "data/bountyharvest"
NS = "bountyharvest"

CROPS = ("carrot", "potato", "beetroot", "wheat")
VARIANTS = (("strange", "奇异", "Strange"), ("bountiful", "丰硕", "Bountiful"))
PARTS = ("north_west", "north_east", "south_west", "south_east")

FOOD_ITEMS = [
    "strange_carrot", "bountiful_carrot", "strange_golden_carrot", "bountiful_golden_carrot",
    "strange_potato", "bountiful_potato", "baked_strange_potato", "baked_bountiful_potato",
    "strange_beetroot", "bountiful_beetroot", "roasted_strange_beetroot", "roasted_bountiful_beetroot",
    "strange_wheat", "bountiful_wheat", "strange_bread", "bountiful_bread",
]
DREAM_KING_IDS = [f"dream_{crop}_king" for crop in CROPS]
CHARM_IDS = [f"{crop}_charm" for crop in CROPS]
FRUITFUL_LAND_ID = "fruitful_land"
ITEM_MODEL_ITEMS = ["root_shovel", *FOOD_ITEMS, *DREAM_KING_IDS, *CHARM_IDS, "guide_book"]
NON_BLOCK_ITEMS = ITEM_MODEL_ITEMS
PLANT_IDS = [f"{kind}_{crop}_plant" for crop in CROPS for kind, _, _ in VARIANTS]
KING_IDS = [f"king_{crop}_plant" for crop in CROPS]
BLOCK_ITEM_IDS = [*PLANT_IDS, *KING_IDS, FRUITFUL_LAND_ID]
ALL_ITEMS = NON_BLOCK_ITEMS + BLOCK_ITEM_IDS

# crop -> (enchantment path, localized effect theme)
ENCHANTMENTS = {
    "carrot": ("sweetroot_bulwark", "armor"),
    "potato": ("starch_strike", "sword"),
    "beetroot": ("crimson_draw", "bow"),
    "wheat": ("golden_harvest", "pickaxe"),
}


def write_json(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(obj, ensure_ascii=False, indent=2) + "\n"
    if not path.exists() or path.read_text(encoding="utf-8") != text:
        path.write_text(text, encoding="utf-8", newline="\n")


def model_ref(item_id: str):
    return {"type": "minecraft:model", "model": f"{NS}:item/{item_id}"}


# Relative to the vanilla crop cross (16x16): strange keeps the natural size,
# bountiful fills more of the block and Fruit Kings grow beyond one cell.
CROP_MODEL_SCALE = {"bountiful": 1.14, "king": 1.28}


def crop_model(block_id: str, scale: float):
    """A crop-style four-plane cross scaled around the block centre."""
    def sx(value):
        return round(8.0 + (value - 8.0) * scale, 4)

    def sy(value):
        # Keep the root anchored at y=-1 (the vanilla crop cross bottom).
        return round(-1.0 + (value + 1.0) * scale, 4)

    low, high = sx(0), sx(16)
    top = sy(15)
    return {
        "ambientocclusion": False,
        "textures": {
            "particle": "#crop",
            "crop": f"{NS}:block/{block_id}",
        },
        "elements": [
            {
                "from": [sx(4), -1, low], "to": [sx(4), top, high],
                "shade_direction_override": "up",
                "faces": {
                    "west": {"uv": [0, 0, 16, 16], "texture": "#crop"},
                    "east": {"uv": [16, 0, 0, 16], "texture": "#crop"},
                },
            },
            {
                "from": [sx(12), -1, low], "to": [sx(12), top, high],
                "shade_direction_override": "up",
                "faces": {
                    "west": {"uv": [16, 0, 0, 16], "texture": "#crop"},
                    "east": {"uv": [0, 0, 16, 16], "texture": "#crop"},
                },
            },
            {
                "from": [low, -1, sx(4)], "to": [high, top, sx(4)],
                "shade_direction_override": "up",
                "faces": {
                    "north": {"uv": [0, 0, 16, 16], "texture": "#crop"},
                    "south": {"uv": [16, 0, 0, 16], "texture": "#crop"},
                },
            },
            {
                "from": [low, -1, sx(12)], "to": [high, top, sx(12)],
                "shade_direction_override": "up",
                "faces": {
                    "north": {"uv": [16, 0, 0, 16], "texture": "#crop"},
                    "south": {"uv": [0, 0, 16, 16], "texture": "#crop"},
                },
            },
        ],
    }


def item_name_key(item_id: str, lang: str) -> str:
    # Block items use the block description id because Item.Properties#useBlockDescriptionPrefix is used.
    if item_id in BLOCK_ITEM_IDS:
        return "block"
    return "item"


def generate_models():
    # Modern item definitions live in assets/<ns>/items/<id>.json.
    for item_id in ALL_ITEMS:
        if item_id == FRUITFUL_LAND_ID:
            # A standard full-cube block item: use the 3D block model directly.
            write_json(ASSETS / "items" / f"{item_id}.json", {
                "model": {"type": "minecraft:model", "model": f"{NS}:block/{item_id}"},
            })
            continue
        write_json(ASSETS / "items" / f"{item_id}.json", {"model": model_ref(item_id)})
        parent = "minecraft:item/handheld" if item_id == "root_shovel" else "minecraft:item/generated"
        write_json(ASSETS / "models/item" / f"{item_id}.json", {
            "parent": parent,
            "textures": {"layer0": f"{NS}:item/{item_id}"},
        })

    for crop in CROPS:
        for kind, _, _ in VARIANTS:
            block_id = f"{kind}_{crop}_plant"
            write_json(ASSETS / "blockstates" / f"{block_id}.json", {
                "variants": {"": {"model": f"{NS}:block/{block_id}"}},
            })
            if kind in CROP_MODEL_SCALE:
                write_json(ASSETS / "models/block" / f"{block_id}.json",
                           crop_model(block_id, CROP_MODEL_SCALE[kind]))
            else:
                write_json(ASSETS / "models/block" / f"{block_id}.json", {
                    "parent": "minecraft:block/crop",
                    "textures": {"crop": f"{NS}:block/{block_id}"},
                })
        block_id = f"king_{crop}_plant"
        variants = {}
        for part in PARTS:
            model_id = f"{block_id}_{part}"
            variants[f"part={part}"] = {"model": f"{NS}:block/{model_id}"}
            write_json(ASSETS / "models/block" / f"{model_id}.json",
                       crop_model(model_id, CROP_MODEL_SCALE["king"]))
        write_json(ASSETS / "blockstates" / f"{block_id}.json", {"variants": variants})

    write_json(ASSETS / "blockstates" / f"{FRUITFUL_LAND_ID}.json", {
        "variants": {"": {"model": f"{NS}:block/{FRUITFUL_LAND_ID}"}},
    })
    write_json(ASSETS / "models/block" / f"{FRUITFUL_LAND_ID}.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {
            "top": f"{NS}:block/fruitful_land_top",
            "side": f"{NS}:block/fruitful_land_side",
            "bottom": f"{NS}:block/fruitful_land_bottom",
        },
    })


def shaped(recipe_id: str, pattern, key: dict[str, str], result: str, category: str | None = None,
           count: int = 1):
    recipe = {"type": "minecraft:crafting_shaped"}
    if category:
        recipe["category"] = category
    recipe["pattern"] = pattern
    recipe["key"] = key
    result_id = result if ":" in result else f"{NS}:{result}"
    recipe["result"] = {"id": result_id}
    if count != 1:
        recipe["result"]["count"] = count
    write_json(DATA / "recipe" / f"{recipe_id}.json", recipe)
    return recipe_id, result


def shapeless(recipe_id: str, ingredients: list[str], result: str,
              components: dict | None = None):
    result_id = result if ":" in result else f"{NS}:{result}"
    result_obj = {"id": result_id}
    if components:
        result_obj["components"] = components
    write_json(DATA / "recipe" / f"{recipe_id}.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": ingredients,
        "result": result_obj,
    })
    return recipe_id, ingredients[0]


def cooking(recipe_id: str, ingredient: str, result: str, kind: str, cooking_time: int):
    recipe = {
        "type": f"minecraft:{kind}",
        "category": "food",
        "cookingtime": cooking_time,
        "experience": 0.35,
        "ingredient": ingredient,
        "result": {"id": result},
    }
    write_json(DATA / "recipe" / f"{recipe_id}.json", recipe)
    return recipe_id, ingredient


def variants(crop):
    return f"#{NS}:variants/{crop}"


def family(crop):
    return f"#{NS}:family/{crop}"


def generate_crop_compat():
    # Narrow recipe tags keep third-party crops out of our conversion recipes.
    for crop in (*CROPS, "baked_potato"):
        values = [f"{NS}:baked_{kind}_potato" if crop == "baked_potato" else f"{NS}:{kind}_{crop}"
                  for kind in ("strange", "bountiful")]
        write_json(DATA / f"tags/item/variants/{crop}.json", {"values": values})
        write_json(DATA / f"tags/item/family/{crop}.json", {"values": [f"minecraft:{crop}", variants(crop)]})
        if crop in CROPS:
            write_json(RES / f"data/c/tags/item/crops/{crop}.json", {"values": [variants(crop)]})

    write_json(DATA / "tags/item/variants/golden_carrot.json",
               {"values": [f"{NS}:{kind}_golden_carrot" for kind in ("strange", "bountiful")]})

    # Feeding and temptation differ: raw carrots/wheat don't lure horses, only hay lures llamas.
    animal_tags = {
        "pig_food": CROPS[:3],
        "rabbit_food": ("carrot", "golden_carrot"),
        "cow_food": ("wheat",),
        "sheep_food": ("wheat",),
        "goat_food": ("wheat",),
        "horse_food": ("wheat", "carrot", "golden_carrot"),
        "horse_tempt_items": ("golden_carrot",),
        "llama_food": ("wheat",),
    }
    for tag, crops in animal_tags.items():
        write_json(RES / f"data/minecraft/tags/item/{tag}.json",
                   {"values": [variants(crop) for crop in crops]})

    # Unbound prefers exact IDs over the generic #c:crops feed. Rate also scales power.
    for kind, rate, roots, wheat in (("strange", 6, 120, 210), ("bountiful", 4, 180, 320)):
        for name, crops, oxygen in (("roots", CROPS[:3], roots), ("wheat", ("wheat",), wheat)):
            write_json(DATA / f"recipe/compat/unbound/{kind}_{name}.json", {
                "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "unbound"}],
                "type": "unbound:oxygen_feed",
                "items": [f"{NS}:{kind}_{crop}" for crop in crops],
                "oxygen": oxygen, "rate": rate,
            })


def kitchen_recipes():
    # Require at least one variant so vanilla-only grids never match our recipes.
    w, v = family("wheat"), variants("wheat")
    plain = "minecraft:wheat"
    yield shapeless("mixed_hay", [v] + [w] * 8, "minecraft:hay_block")
    yield shapeless("variant_packed_mud", [v, "minecraft:mud"], "minecraft:packed_mud")
    yield shapeless("variant_red_dye", [variants("beetroot")], "minecraft:red_dye")
    beet = variants("beetroot")
    for name, seconds, roots in (
            ("mixed", 4, [beet, "minecraft:beetroot"] + [family("beetroot")] * 4),
            ("rich", 40, [beet] * 6)):
        yield shapeless(f"{name}_beetroot_soup", [*roots, "minecraft:bowl"], "minecraft:beetroot_soup", {
            "minecraft:lore": [{"translate": "effect.minecraft.regeneration", "extra": [f" (0:{seconds:02d})"]}],
            "minecraft:consumable": {"on_consume_effects": [{
                "type": "minecraft:apply_effects",
                "effects": [{"id": "minecraft:regeneration", "duration": seconds * 20}],
            }]},
        })
    yield shaped("variant_carrot_on_a_stick", ["R ", " C"],
                 {"R": "minecraft:fishing_rod", "C": variants("carrot")}, "minecraft:carrot_on_a_stick")
    # The game mirrors shaped recipes. A variant can be in the middle or on either end.
    yield shaped("mixed_cookie", ["VCW"], {"V": v, "C": "minecraft:cocoa_beans", "W": w},
                 "minecraft:cookie", count=8)
    for slot, row in (("center", "WVW"), ("edge", "VPW")):
        keys = {"M": "minecraft:milk_bucket", "S": "minecraft:sugar", "E": "#minecraft:eggs",
                "W": w, "V": v}
        if slot == "edge":
            keys["P"] = plain
        yield shaped(f"mixed_cake_{slot}", ["MMM", "SES", row], keys, "minecraft:cake")

    # Choose a side different from the centre. Homogeneous rows retain their special loaves.
    strange, bounty = f"{NS}:strange_wheat", f"{NS}:bountiful_wheat"
    for name, side, center, other in (("plain_center", v, plain, w), ("plain_edge", plain, v, w),
                                       ("strange_center", bounty, strange, v), ("bountiful_center", strange, bounty, v)):
        yield shaped(f"mixed_bread_{name}", ["SCW"], {"S": side, "C": center, "W": other}, "minecraft:bread")

    for mushroom in ("brown", "red", "shelf"):
        for name, carrot, potato in (("carrot", variants("carrot"), family("baked_potato")),
                                     ("potato", "minecraft:carrot", variants("baked_potato"))):
            yield shapeless(f"mixed_stew_{mushroom}_{name}",
                            [potato, carrot, "minecraft:cooked_rabbit", "minecraft:bowl", f"minecraft:{mushroom}_mushroom"],
                            "minecraft:rabbit_stew")


def generate_recipes():
    recipes = []
    recipes.append(shaped(
        "root_shovel", ["I", "W", "S"],
        {"I": "minecraft:iron_ingot", "W": family("wheat"), "S": "minecraft:stick"},
        "bountyharvest:root_shovel", "equipment",
    ))
    recipes.append(shaped(
        "strange_golden_carrot", ["GGG", "GCG", "GGG"],
        {"G": "minecraft:gold_nugget", "C": "bountyharvest:strange_carrot"},
        "bountyharvest:strange_golden_carrot",
    ))
    recipes.append(shaped(
        "bountiful_golden_carrot", ["GGG", "GCG", "GGG"],
        {"G": "minecraft:gold_nugget", "C": "bountyharvest:bountiful_carrot"},
        "bountyharvest:bountiful_golden_carrot",
    ))
    recipes.append(shaped(
        "strange_bread", ["SSS"],
        {"S": "bountyharvest:strange_wheat"},
        "bountyharvest:strange_bread",
    ))
    recipes.append(shaped(
        "bountiful_bread", ["BBB"],
        {"B": "bountyharvest:bountiful_wheat"},
        "bountyharvest:bountiful_bread",
    ))

    for kind in ("strange", "bountiful"):
        # Potato -> baked potato
        raw = f"bountyharvest:{kind}_potato"
        out = f"bountyharvest:baked_{kind}_potato"
        recipes.append(cooking(f"baked_{kind}_potato", raw, out, "smelting", 200))
        recipes.append(cooking(f"baked_{kind}_potato_from_smoking", raw, out, "smoking", 100))
        recipes.append(cooking(f"baked_{kind}_potato_from_campfire_cooking", raw, out, "campfire_cooking", 600))
        # Beetroot -> roasted beetroot
        raw = f"bountyharvest:{kind}_beetroot"
        out = f"bountyharvest:roasted_{kind}_beetroot"
        recipes.append(cooking(f"roasted_{kind}_beetroot", raw, out, "smelting", 200))
        recipes.append(cooking(f"roasted_{kind}_beetroot_from_smoking", raw, out, "smoking", 100))
        recipes.append(cooking(f"roasted_{kind}_beetroot_from_campfire_cooking", raw, out, "campfire_cooking", 600))

    # 2.0.0: charms and Fruitful Land consume Dream Fruit Kings.
    for crop in CROPS:
        charm_id = f"{crop}_charm"
        recipes.append(shapeless(
            charm_id,
            [f"bountyharvest:dream_{crop}_king",
             "minecraft:gold_nugget", "minecraft:gold_nugget",
             "minecraft:gold_nugget", "minecraft:gold_nugget",
             "minecraft:honeycomb"],
            f"bountyharvest:{charm_id}",
        ))
    recipes.append(shapeless(
        "guide_book",
        ["minecraft:book", "minecraft:feather"],
        "bountyharvest:guide_book",
    ))
    recipes.append(shaped(
        "fruitful_land", ["DBD", "BKB", "DBD"],
        {"D": "minecraft:dirt", "B": "minecraft:bone_meal", "K": "#bountyharvest:dream_fruit_kings"},
        "bountyharvest:fruitful_land", count=4,
    ))

    # 2.0.0: custom enchantment books. Strange = tier I, Bountiful = tier II,
    # Dream Fruit King = tier III. The result stores a data-driven enchantment.
    for crop in CROPS:
        enchantment, _ = ENCHANTMENTS[crop]
        tiers = (
            (1, f"bountyharvest:strange_{crop}"),
            (2, f"bountyharvest:bountiful_{crop}"),
            (3, f"bountyharvest:dream_{crop}_king"),
        )
        for level, ingredient in tiers:
            recipe_id = f"{enchantment}_book_{level}"
            recipes.append(shapeless(
                recipe_id,
                [ingredient, "minecraft:book"],
                "minecraft:enchanted_book",
                components={"minecraft:stored_enchantments": {f"bountyharvest:{enchantment}": level}},
            ))

    # Recipe book unlock advancements. 26.3 uses the reloadable recipe registry;
    # the criteria format below matches the vanilla 26.3 recipe advancements.
    ingredient_for = {
        "root_shovel": "minecraft:iron_ingot",
        "strange_golden_carrot": "bountyharvest:strange_carrot",
        "bountiful_golden_carrot": "bountyharvest:bountiful_carrot",
        "strange_bread": "bountyharvest:strange_wheat",
        "bountiful_bread": "bountyharvest:bountiful_wheat",
        "fruitful_land": "minecraft:dirt",
        "guide_book": "minecraft:feather",
    }
    for recipe_id, first in kitchen_recipes():
        # Shapeless recipes start with their unlock ingredient unless the potato is flexible.
        unlock = first if first.startswith("#bountyharvest:variants/") else variants("wheat")
        if first == family("baked_potato") or recipe_id == "variant_carrot_on_a_stick":
            unlock = variants("carrot")
        recipes.append((recipe_id, unlock))
    for recipe_id, ingredient in recipes:
        ingredient_id = ingredient_for.get(recipe_id)
        if ingredient_id is None:
            ingredient_id = ingredient
        group = "tools" if recipe_id == "root_shovel" else "food"
        write_json(DATA / "advancement/recipes" / group / f"{recipe_id}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_ingredient": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": ingredient_id}]},
                },
                "has_the_recipe": {
                    "trigger": "minecraft:recipe_unlocked",
                    "conditions": {"recipes": f"{NS}:{recipe_id}"},
                },
            },
            "requirements": [["has_the_recipe", "has_ingredient"]],
            "rewards": {"recipes": [f"{NS}:{recipe_id}"]},
        })

    return [recipe_id for recipe_id, _ in recipes]


def generate_tags():
    generate_crop_compat()
    write_json(RES / "data/minecraft/tags/item/shovels.json", {
        "values": [f"{NS}:root_shovel"],
    })
    # Four Dream Fruit Kings are interchangeable for the Fruitful Land recipe.
    write_json(DATA / "tags/item/dream_fruit_kings.json", {
        "values": [f"{NS}:{item_id}" for item_id in DREAM_KING_IDS],
    })
    # Unbreaking and Mending both target #minecraft:enchantable/durability.
    write_json(RES / "data/minecraft/tags/item/enchantable/durability.json", {
        "values": [f"{NS}:{item_id}" for item_id in CHARM_IDS],
    })
    # Fruitful Land acts as farmland-like soil for vanilla CropBlock.
    for tag in ("supports_crops", "grows_crops", "mineable/shovel"):
        write_json(RES / f"data/minecraft/tags/block/{tag}.json", {
            "values": [f"{NS}:{FRUITFUL_LAND_ID}"],
        })


def generate_enchantments():
    arrow_requirement = {
        "type": "minecraft:entity_properties",
        "entity": "direct_attacker",
        "predicate": {"minecraft:entity_type": "#minecraft:arrows"},
    }
    enchantments = {
        "sweetroot_bulwark": {
            "anvil_cost": 3,
            "description": {"translate": "enchantment.bountyharvest.sweetroot_bulwark"},
            "effects": {},  # Triggered by HarvestEvents.
            "max_cost": {"base": 40, "per_level_above_first": 8},
            "max_level": 3,
            "min_cost": {"base": 10, "per_level_above_first": 8},
            "slots": ["armor"],
            "supported_items": "#minecraft:enchantable/armor",
            "weight": 5,
        },
        "starch_strike": {
            "anvil_cost": 3,
            "description": {"translate": "enchantment.bountyharvest.starch_strike"},
            "effects": {
                "minecraft:damage": [{
                    "effect": {"type": "minecraft:add", "value": {
                        "type": "minecraft:linear", "base": 0.75, "per_level_above_first": 0.5}},
                }],
            },
            "max_cost": {"base": 35, "per_level_above_first": 8},
            "max_level": 3,
            "min_cost": {"base": 8, "per_level_above_first": 8},
            "slots": ["mainhand"],
            "supported_items": "#minecraft:swords",
            "weight": 5,
        },
        "crimson_draw": {
            "anvil_cost": 4,
            "description": {"translate": "enchantment.bountyharvest.crimson_draw"},
            "effects": {
                "minecraft:damage": [{
                    "effect": {"type": "minecraft:add", "value": {
                        "type": "minecraft:linear", "base": 0.5, "per_level_above_first": 0.5}},
                    "requirements": arrow_requirement,
                }],
            },
            "max_cost": {"base": 45, "per_level_above_first": 8},
            "max_level": 3,
            "min_cost": {"base": 12, "per_level_above_first": 8},
            "slots": ["mainhand"],
            "supported_items": "#minecraft:enchantable/bow",
            "weight": 2,
        },
        "golden_harvest": {
            "anvil_cost": 3,
            "description": {"translate": "enchantment.bountyharvest.golden_harvest"},
            "effects": {},  # Triggered by HarvestEvents.
            "max_cost": {"base": 45, "per_level_above_first": 8},
            "max_level": 3,
            "min_cost": {"base": 10, "per_level_above_first": 8},
            "slots": ["mainhand"],
            "supported_items": "#minecraft:pickaxes",
            "weight": 4,
        },
    }
    for enchantment_id, definition in enchantments.items():
        write_json(DATA / "enchantment" / f"{enchantment_id}.json", definition)


def item_names(lang: str):
    if lang == "zh_cn":
        return {
            "root_shovel": "连根铲",
            "strange_carrot": "奇异胡萝卜", "bountiful_carrot": "丰硕胡萝卜",
            "strange_golden_carrot": "奇异金胡萝卜", "bountiful_golden_carrot": "丰硕金胡萝卜",
            "strange_potato": "奇异土豆", "bountiful_potato": "丰硕土豆",
            "baked_strange_potato": "烤奇异土豆", "baked_bountiful_potato": "烤丰硕土豆",
            "strange_beetroot": "奇异甜菜根", "bountiful_beetroot": "丰硕甜菜根",
            "roasted_strange_beetroot": "烤奇异甜菜根", "roasted_bountiful_beetroot": "烤丰硕甜菜根",
            "strange_wheat": "奇异麦穗", "bountiful_wheat": "丰硕麦穗",
            "strange_bread": "星辉面包", "bountiful_bread": "丰穗面包",
            "dream_carrot_king": "梦幻胡萝卜果王", "dream_potato_king": "梦幻土豆果王",
            "dream_beetroot_king": "梦幻甜菜根果王", "dream_wheat_king": "梦幻小麦果王",
            "carrot_charm": "胡萝卜果王护符", "potato_charm": "土豆果王护符",
            "beetroot_charm": "甜菜根果王护符", "wheat_charm": "小麦果王护符",
            "fruitful_land": "丰饶土地",
            "guide_book": "丰穗手记",
            **{f"{kind}_{crop}_plant": f"{zh}{cn}植株" for crop, cn in
               (("carrot", "胡萝卜"), ("potato", "土豆"), ("beetroot", "甜菜根"), ("wheat", "小麦"))
               for kind, zh, _ in VARIANTS},
            **{f"king_{crop}_plant": f"果王{cn}植株" for crop, cn in
               (("carrot", "胡萝卜"), ("potato", "土豆"), ("beetroot", "甜菜根"), ("wheat", "小麦"))},
        }
    return {
        "root_shovel": "Root Shovel",
        "strange_carrot": "Strange Carrot", "bountiful_carrot": "Bountiful Carrot",
        "strange_golden_carrot": "Strange Golden Carrot", "bountiful_golden_carrot": "Bountiful Golden Carrot",
        "strange_potato": "Strange Potato", "bountiful_potato": "Bountiful Potato",
        "baked_strange_potato": "Baked Strange Potato", "baked_bountiful_potato": "Baked Bountiful Potato",
        "strange_beetroot": "Strange Beetroot", "bountiful_beetroot": "Bountiful Beetroot",
        "roasted_strange_beetroot": "Roasted Strange Beetroot", "roasted_bountiful_beetroot": "Roasted Bountiful Beetroot",
        "strange_wheat": "Strange Wheat Sheaf", "bountiful_wheat": "Bountiful Wheat Sheaf",
        "strange_bread": "Starlight Bread", "bountiful_bread": "Bountiful Loaf",
        "dream_carrot_king": "Dream Carrot King", "dream_potato_king": "Dream Potato King",
        "dream_beetroot_king": "Dream Beetroot King", "dream_wheat_king": "Dream Wheat King",
        "carrot_charm": "Carrot Fruit King Charm", "potato_charm": "Potato Fruit King Charm",
        "beetroot_charm": "Beetroot Fruit King Charm", "wheat_charm": "Wheat Fruit King Charm",
        "fruitful_land": "Fruitful Land",
        "guide_book": "Harvest Handbook",
        **{f"{kind}_{crop}_plant": f"{en} {crop.title()} Plant" for crop in CROPS for kind, _, en in VARIANTS},
        **{f"king_{crop}_plant": f"Fruit King {crop.title()} Plant" for crop in CROPS},
    }


def generate_lang():
    zh = {
        "message.bountyharvest.summary": "附近变异 · 奇异 %s 株 · 丰硕 %s 株",
        "message.bountyharvest.field": "%s · 生长 %s/%s · 同类 %s 株 · 异种 %s 类 %s",
        "message.bountyharvest.forecast": "按当前布局成熟 · 普通 %s · 奇异 %s · 丰硕 %s · 果王 %s",
        "message.bountyharvest.settled": "%s 已成熟，变异已结算。",
        "message.bountyharvest.place.blocked": "果王无法种下：%s, %s, %s 处有障碍或无法放置",
        "message.bountyharvest.place.denied": "无权在 %s, %s, %s 种植果王",
        "message.bountyharvest.place.soil": "果王需要 2×2 耕地：%s, %s, %s 下方土壤不合适",
        "message.bountyharvest.place.bounds": "果王范围超出边界或区块未加载：%s, %s, %s",
        "message.bountyharvest.charm.low": "%s 耐久已降至 %s%% 或以下",
        "message.bountyharvest.charm.limit": "最多同时激活 %s 枚护符，请先关闭一枚。",
        "tooltip.bountyharvest.charm.time": "耐久 %s/%s · 基础续航约 %s 分 %s 秒",
        "itemGroup.bountyharvest": "丰穗物语",
        "crop.bountyharvest.carrot": "胡萝卜", "crop.bountyharvest.potato": "土豆",
        "crop.bountyharvest.beetroot": "甜菜根", "crop.bountyharvest.wheat": "小麦",
        "message.bountyharvest.strange": "一株%s觉醒了奇异之力！",
        "message.bountyharvest.bountiful": "一株%s结出了丰硕的果实！",
        "message.bountyharvest.king": "四株%s合而为一——果王诞生了！",
        "message.bountyharvest.charm.activated": "已激活：%s（放在物品栏即可生效）",
        "message.bountyharvest.charm.deactivated": "已关闭：%s",
        "message.bountyharvest.guide.unlocked": "丰穗手记：新的书页已解锁！",
        "tooltip.bountyharvest.root_shovel.1": "对着成熟的变体植株右键：连根掘起，保留整株。",
        "tooltip.bountyharvest.root_shovel.2": "果王的四格会一并收起；挖起的植株可以重新栽种。",
        "tooltip.bountyharvest.whole_plant": "成熟的整株变体 · 可用连根铲移栽",
        "tooltip.bountyharvest.king_plant.1": "占 2×2 四格的成熟果王植株。",
        "tooltip.bountyharvest.king_plant.2": "点击 2×2 耕地的西北角种植；连根铲可整丛收起。",
        "tooltip.bountyharvest.nutrition": "饥饿值 +%s · 饱和度 +%s",
        "tooltip.bountyharvest.effect": "食用后：%s（%s）",
        "tooltip.bountyharvest.flavor.strange": "奇异风味：药效更强烈，但持续较短。",
        "tooltip.bountyharvest.flavor.bountiful": "丰硕风味：药效更持久。",
        "tooltip.bountyharvest.flavor.king": "果王风味：集两系之长，效果丰富而持久。",
        "tooltip.bountyharvest.dream_king.hint": "可直接食用，也可制成护符、丰饶土地或附魔书。",
        "tooltip.bountyharvest.charm.active": "状态：已激活（物品栏中生效）",
        "tooltip.bountyharvest.charm.inactive": "状态：已关闭（手持右键开关）",
        "tooltip.bountyharvest.charm.equip": "右键切换，最多同时激活 %s 枚。每 %s 秒扣 1 耐久。",
        "tooltip.bountyharvest.charm.effect": "· %s",
        "tooltip.bountyharvest.charm.enchant": "可附魔耐久与经验修补。",
        "tooltip.bountyharvest.guide.hint": "右键阅读，潜行右键作物查看成熟概率。",
        "tooltip.bountyharvest.guide.progress": "已记录：%s / 4 种作物",
        "tooltip.bountyharvest.processed": "烹调加成：药效更强，饱食更足。",
        "tooltip.bountyharvest.wheat.strange": "奇异麦穗 · 三束可制成星辉面包。",
        "tooltip.bountyharvest.wheat.bountiful": "丰硕麦穗 · 三束可制成丰穗面包。",
        "bountyharvest.configuration.mutation": "成熟变体概率",
        "bountyharvest.configuration.strangeBaseChance": "奇异植株基础概率",
        "bountyharvest.configuration.strangeBaseChance.tooltip": "周围没有其他作物时的初始概率，默认 4%。",
        "bountyharvest.configuration.strangeDiversityBonus": "混种加成（每种）",
        "bountyharvest.configuration.strangeDiversityBonus.tooltip": "周围八格每多一种其他作物，奇异概率增加，默认 3%。",
        "bountyharvest.configuration.bountifulBaseChance": "丰硕植株基础概率",
        "bountyharvest.configuration.bountifulBaseChance.tooltip": "周围没有同类植株时的初始概率，默认 4%。",
        "bountyharvest.configuration.bountifulNeighborBonus": "同类加成（每株）",
        "bountyharvest.configuration.bountifulNeighborBonus.tooltip": "周围八格每多一株同类作物，丰硕概率增加，默认 3%。",
        "bountyharvest.configuration.kingBaseChance": "果王基础概率",
        "bountyharvest.configuration.kingBaseChance.tooltip": "2×2 中同时存在奇异和丰硕时，默认 10%。",
        "bountyharvest.configuration.kingBalanceBonus": "果王额外配对加成",
        "bountyharvest.configuration.kingBalanceBonus.tooltip": "每一对额外的奇异/丰硕配对使果王概率增加，默认 5%。",
        "bountyharvest.configuration.announceMutations": "播报变体出现",
        "bountyharvest.configuration.announceMutations.tooltip": "出现变体时在附近玩家的动作栏显示提示。",
        "bountyharvest.configuration.fruitful_land": "丰饶土地加成",
        "bountyharvest.configuration.fruitful_land.strangeBonus": "奇异概率加成",
        "bountyharvest.configuration.fruitful_land.strangeBonus.tooltip": "种在丰饶土地上的作物成熟时，奇异概率额外增加，默认 +4%。",
        "bountyharvest.configuration.fruitful_land.bountifulBonus": "丰硕概率加成",
        "bountyharvest.configuration.fruitful_land.bountifulBonus.tooltip": "种在丰饶土地上的作物成熟时，丰硕概率额外增加，默认 +4%。",
        "enchantment.bountyharvest.sweetroot_bulwark": "甜根壁垒",
        "enchantment.bountyharvest.starch_strike": "淀粉重击",
        "enchantment.bountyharvest.crimson_draw": "甜根劲弦",
        "enchantment.bountyharvest.golden_harvest": "丰穗之触",
        "enchantment.bountyharvest.sweetroot_bulwark.desc": "穿戴时定期补满护盾，多件盔甲可叠加。",
        "enchantment.bountyharvest.starch_strike.desc": "提高近战伤害，击伤目标时回复生命。",
        "enchantment.bountyharvest.crimson_draw.desc": "提高箭伤，射伤目标后加快拉弓和移动。",
        "enchantment.bountyharvest.golden_harvest.desc": "采矿时有几率额外获得一种基础作物。",
        "tooltip.bountyharvest.enchant.shift": "按住 Shift 查看附魔详情",
        "tooltip.bountyharvest.enchant.armor": "盔甲 · 每件提供 %s 颗心的护盾，可叠加",
        "tooltip.bountyharvest.enchant.refill": "每 %s 秒补满，持续 %s 秒",
        "tooltip.bountyharvest.enchant.sword": "剑 · 近战伤害 +%s",
        "tooltip.bountyharvest.enchant.bow": "弓 · 箭矢伤害 +%s",
        "tooltip.bountyharvest.enchant.sword.custom": "剑 · 伤害由数据包决定",
        "tooltip.bountyharvest.enchant.bow.custom": "弓 · 伤害由数据包决定",
        "tooltip.bountyharvest.enchant.heal": "直接近战回复目标实际损失生命的 %s",
        "tooltip.bountyharvest.enchant.rush": "箭矢造成生命伤害时叠加疾势，最多 %s 层，持续 %s 秒",
        "tooltip.bountyharvest.enchant.stack": "每层蓄力 +%s 刻，移速 +%s",
        "tooltip.bountyharvest.enchant.pickaxe": "镐 · 采掘有掉落的矿石时，额外收获几率为 %s",
        "tooltip.bountyharvest.enchant.silk": "精准采集时无效",
        "effect.bountyharvest.crimson_rush": "甜根疾势",
        "effect.bountyharvest.sweetroot_ward": "甜根壁垒",
    }
    en = {
        "message.bountyharvest.summary": "Nearby mutations · %s Strange · %s Bountiful",
        "message.bountyharvest.field": "%s · Growth %s/%s · %s alike · %s other species %s",
        "message.bountyharvest.forecast": "If mature now · Normal %s · Strange %s · Bountiful %s · King %s",
        "message.bountyharvest.settled": "%s is mature. Its mutation roll is complete.",
        "message.bountyharvest.place.blocked": "King placement blocked at %s, %s, %s",
        "message.bountyharvest.place.denied": "No permission to plant at %s, %s, %s",
        "message.bountyharvest.place.soil": "King needs 2×2 farmland. Check soil below %s, %s, %s",
        "message.bountyharvest.place.bounds": "Outside border or unloaded at %s, %s, %s",
        "message.bountyharvest.charm.low": "%s is at or below %s%% durability",
        "message.bountyharvest.charm.limit": "Limit of %s active charms. Disable one first.",
        "tooltip.bountyharvest.charm.time": "%s/%s durability · Base runtime ~%s min %s s",
        "itemGroup.bountyharvest": "Bounty Harvest",
        "crop.bountyharvest.carrot": "Carrot", "crop.bountyharvest.potato": "Potato",
        "crop.bountyharvest.beetroot": "Beetroot", "crop.bountyharvest.wheat": "Wheat",
        "message.bountyharvest.strange": "A %s plant awakens with strange power!",
        "message.bountyharvest.bountiful": "A %s plant grows bountiful!",
        "message.bountyharvest.king": "Four %s plants have become one — a Fruit King is born!",
        "message.bountyharvest.charm.activated": "Activated: %s (works from your inventory)",
        "message.bountyharvest.charm.deactivated": "Deactivated: %s",
        "message.bountyharvest.guide.unlocked": "Harvest Handbook: a new page is unlocked!",
        "tooltip.bountyharvest.root_shovel.1": "Right-click a mature variant plant to dig it up whole.",
        "tooltip.bountyharvest.root_shovel.2": "A Fruit King is lifted as all four cells. Replant the whole plant anywhere it fits.",
        "tooltip.bountyharvest.whole_plant": "Mature whole plant · recovered and replanted with the Root Shovel",
        "tooltip.bountyharvest.king_plant.1": "A mature Fruit King that occupies a 2×2 area.",
        "tooltip.bountyharvest.king_plant.2": "Plant at the NW corner of a clear 2×2 plot. Lift with a Root Shovel.",
        "tooltip.bountyharvest.nutrition": "Hunger +%s · Saturation +%s",
        "tooltip.bountyharvest.effect": "When eaten: %s (%s)",
        "tooltip.bountyharvest.flavor.strange": "Strange flavour: a stronger effect for a shorter time.",
        "tooltip.bountyharvest.flavor.bountiful": "Bountiful flavour: the effect lasts much longer.",
        "tooltip.bountyharvest.flavor.king": "Fruit King flavour: a rich blend of both lineages, with many lasting effects.",
        "tooltip.bountyharvest.dream_king.hint": "Eat it directly, or craft it into a charm, Fruitful Land, or an enchanted book.",
        "tooltip.bountyharvest.charm.active": "Status: ACTIVE (works from inventory)",
        "tooltip.bountyharvest.charm.inactive": "Status: OFF (right-click in hand to toggle)",
        "tooltip.bountyharvest.charm.equip": "Right-click to toggle. Limit: %s active. Costs 1 durability per %ss.",
        "tooltip.bountyharvest.charm.effect": "· %s",
        "tooltip.bountyharvest.charm.enchant": "Accepts Unbreaking and Mending.",
        "tooltip.bountyharvest.guide.hint": "Right-click to read. Sneak-use on a crop to inspect its odds.",
        "tooltip.bountyharvest.guide.progress": "Recorded: %s / 4 crops",
        "tooltip.bountyharvest.processed": "Cooked bonus: stronger effect and more nourishment.",
        "tooltip.bountyharvest.wheat.strange": "Strange Wheat Sheaf · Three make Starlight Bread.",
        "tooltip.bountyharvest.wheat.bountiful": "Bountiful Wheat Sheaf · Three make a Bountiful Loaf.",
        "bountyharvest.configuration.mutation": "Mature variant chances",
        "bountyharvest.configuration.strangeBaseChance": "Strange base chance",
        "bountyharvest.configuration.strangeBaseChance.tooltip": "Base chance with no other crops nearby (default 4%).",
        "bountyharvest.configuration.strangeDiversityBonus": "Mixed-crop bonus (per species)",
        "bountyharvest.configuration.strangeDiversityBonus.tooltip": "Added to Strange chance for each distinct other crop among the eight neighbours (default 3%).",
        "bountyharvest.configuration.bountifulBaseChance": "Bountiful base chance",
        "bountyharvest.configuration.bountifulBaseChance.tooltip": "Base chance with no same-species neighbours (default 4%).",
        "bountyharvest.configuration.bountifulNeighborBonus": "Same-species bonus (per plant)",
        "bountyharvest.configuration.bountifulNeighborBonus.tooltip": "Added to Bountiful chance for each same-species plant among the eight neighbours (default 3%).",
        "bountyharvest.configuration.kingBaseChance": "Fruit King base chance",
        "bountyharvest.configuration.kingBaseChance.tooltip": "Chance for a 2×2 with at least one Strange and one Bountiful plant (default 10%).",
        "bountyharvest.configuration.kingBalanceBonus": "Fruit King extra-pair bonus",
        "bountyharvest.configuration.kingBalanceBonus.tooltip": "Added for each additional matched Strange/Bountiful pair (default 5%).",
        "bountyharvest.configuration.announceMutations": "Announce mutations",
        "bountyharvest.configuration.announceMutations.tooltip": "Show an action-bar message to nearby players when a variant appears.",
        "bountyharvest.configuration.fruitful_land": "Fruitful Land bonuses",
        "bountyharvest.configuration.fruitful_land.strangeBonus": "Strange bonus on Fruitful Land",
        "bountyharvest.configuration.fruitful_land.strangeBonus.tooltip": "Added to Strange chance for a crop planted directly on Fruitful Land (default +4 percentage points).",
        "bountyharvest.configuration.fruitful_land.bountifulBonus": "Bountiful bonus on Fruitful Land",
        "bountyharvest.configuration.fruitful_land.bountifulBonus.tooltip": "Added to Bountiful chance for a crop planted directly on Fruitful Land (default +4 percentage points).",
        "enchantment.bountyharvest.sweetroot_bulwark": "Sweetroot Bulwark",
        "enchantment.bountyharvest.starch_strike": "Starch Strike",
        "enchantment.bountyharvest.crimson_draw": "Crimson Draw",
        "enchantment.bountyharvest.golden_harvest": "Golden Harvest",
        "enchantment.bountyharvest.sweetroot_bulwark.desc": "Periodically refills a shield that stacks across armor pieces.",
        "enchantment.bountyharvest.starch_strike.desc": "Boosts melee damage and heals you when you wound a target.",
        "enchantment.bountyharvest.crimson_draw.desc": "Boosts arrow damage. Wounding a target speeds up drawing and movement.",
        "enchantment.bountyharvest.golden_harvest.desc": "Mining ore can yield an extra crop.",
        "tooltip.bountyharvest.enchant.shift": "Hold Shift for enchantment details",
        "tooltip.bountyharvest.enchant.armor": "Armor · %s shield hearts per piece, stacks",
        "tooltip.bountyharvest.enchant.refill": "Refills every %s s and lasts %s s",
        "tooltip.bountyharvest.enchant.sword": "Sword · +%s melee damage",
        "tooltip.bountyharvest.enchant.bow": "Bow · +%s arrow damage",
        "tooltip.bountyharvest.enchant.sword.custom": "Sword · Damage set by data pack",
        "tooltip.bountyharvest.enchant.bow.custom": "Bow · Damage set by data pack",
        "tooltip.bountyharvest.enchant.heal": "Direct melee heals %s of health damage dealt",
        "tooltip.bountyharvest.enchant.rush": "Arrow wounds grant Rush: up to %s stacks for %s s",
        "tooltip.bountyharvest.enchant.stack": "Per stack: +%s draw ticks, +%s speed",
        "tooltip.bountyharvest.enchant.pickaxe": "Pickaxe · %s crop chance when ore drops loot",
        "tooltip.bountyharvest.enchant.silk": "Does not work with Silk Touch",
        "effect.bountyharvest.crimson_rush": "Crimson Rush",
        "effect.bountyharvest.sweetroot_ward": "Sweetroot Bulwark",
    }
    for lang, mapping, names in (("zh_cn", zh, item_names("zh_cn")), ("en_us", en, item_names("en_us"))):
        for item_id, name in names.items():
            prefix = item_name_key(item_id, lang)
            mapping[f"{prefix}.{NS}.{item_id}"] = name
        mapping.update(balance.labels(lang))
        write_json(ASSETS / "lang" / f"{lang}.json", mapping)


def main():
    for path, text in balance.outputs().items():
        path.write_text(text, encoding="utf-8", newline="\n")
    generate_models()
    recipe_ids = generate_recipes()
    generate_tags()
    generate_enchantments()
    generate_lang()
    print(f"generated {len(ALL_ITEMS)} item definitions, 13 blockstate files, {len(recipe_ids)} recipes, "
          f"4 enchantments, and 2 lang files")


if __name__ == "__main__":
    main()
