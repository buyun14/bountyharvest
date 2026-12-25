#!/usr/bin/env python3
"""Static consistency checks for models, textures, recipes, advancements and lang."""

from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parent
sys.path.insert(0, str(TOOLS))
import generate_assets as ga  # noqa: E402

ROOT = TOOLS.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/bountyharvest"
DATA = RES / "data/bountyharvest"

VANILLA_INGREDIENTS = {
    "minecraft:iron_ingot", "minecraft:wheat", "minecraft:stick", "minecraft:gold_nugget",
    "minecraft:dirt", "minecraft:bone_meal", "minecraft:honeycomb", "minecraft:book",
    "minecraft:feather", "minecraft:beetroot", "minecraft:mud", "minecraft:fishing_rod", "minecraft:cocoa_beans",
    "minecraft:milk_bucket", "minecraft:sugar", "minecraft:bowl", "minecraft:cooked_rabbit",
    "minecraft:brown_mushroom", "minecraft:red_mushroom", "minecraft:shelf_mushroom", "minecraft:carrot",
}
KNOWN_ITEMS = {f"bountyharvest:{item_id}" for item_id in ga.ALL_ITEMS} | VANILLA_INGREDIENTS
KNOWN_RESULTS = KNOWN_ITEMS | {"minecraft:" + name for name in (
    "enchanted_book", "hay_block", "packed_mud", "red_dye", "beetroot_soup",
    "carrot_on_a_stick", "cookie", "cake", "bread", "rabbit_stew")}
KNOWN_TAG_INGREDIENTS = {"#bountyharvest:dream_fruit_kings", "#minecraft:eggs"}
for crop in (*ga.CROPS, "baked_potato"):
    KNOWN_TAG_INGREDIENTS.update((ga.variants(crop), ga.family(crop)))


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def main():
    errors: list[str] = []

    def check(condition: bool, message: str):
        if not condition:
            errors.append(message)

    for path, expected in ga.balance.outputs().items():
        check(path.exists() and path.read_text(encoding="utf-8") == expected, f"stale generated {path.name}")

    # Item definitions -> item models -> item textures.
    for item_id in ga.ALL_ITEMS:
        definition_path = ASSETS / "items" / f"{item_id}.json"
        if item_id == ga.FRUITFUL_LAND_ID:
            check(definition_path.exists(), f"missing item definition {item_id}")
            if definition_path.exists():
                definition = load(definition_path)
                check(definition["model"]["type"] == "minecraft:model", f"bad item model type {item_id}")
                check(definition["model"]["model"] == f"bountyharvest:block/{item_id}",
                      f"bad block item model ref {item_id}")
            continue
        model_path = ASSETS / "models/item" / f"{item_id}.json"
        texture_path = ASSETS / "textures/item" / f"{item_id}.png"
        check(definition_path.exists(), f"missing item definition {item_id}")
        check(model_path.exists(), f"missing item model {item_id}")
        check(texture_path.exists(), f"missing item texture {item_id}")
        if definition_path.exists():
            definition = load(definition_path)
            check(definition["model"]["type"] == "minecraft:model", f"bad item model type {item_id}")
            check(definition["model"]["model"] == f"bountyharvest:item/{item_id}", f"bad item model ref {item_id}")
        if model_path.exists():
            model = load(model_path)
            check(model.get("textures", {}).get("layer0") == f"bountyharvest:item/{item_id}",
                  f"bad layer0 for {item_id}")

    # Blockstates -> block models -> block textures.
    for crop in ga.CROPS:
        for kind, _, _ in ga.VARIANTS:
            block_id = f"{kind}_{crop}_plant"
            blockstate_path = ASSETS / "blockstates" / f"{block_id}.json"
            model_path = ASSETS / "models/block" / f"{block_id}.json"
            texture_path = ASSETS / "textures/block" / f"{block_id}.png"
            check(blockstate_path.exists(), f"missing blockstate {block_id}")
            check(model_path.exists(), f"missing block model {block_id}")
            check(texture_path.exists(), f"missing block texture {block_id}")
            if blockstate_path.exists():
                variants = load(blockstate_path)["variants"]
                check(set(variants) == {""}, f"unexpected single->block variants for {block_id}")
                check(variants[""]["model"] == f"bountyharvest:block/{block_id}", f"bad block model ref {block_id}")
            if model_path.exists():
                model = load(model_path)
                if kind in ga.CROP_MODEL_SCALE:
                    check(model == ga.crop_model(block_id, ga.CROP_MODEL_SCALE[kind]),
                          f"bad enlarged crop model for {block_id}")
                else:
                    check(model["parent"] == "minecraft:block/crop", f"unexpected parent for {block_id}")
                    check(model["textures"]["crop"] == f"bountyharvest:block/{block_id}",
                          f"bad crop texture ref {block_id}")

        block_id = f"king_{crop}_plant"
        blockstate_path = ASSETS / "blockstates" / f"{block_id}.json"
        check(blockstate_path.exists(), f"missing king blockstate {block_id}")
        if blockstate_path.exists():
            variants = load(blockstate_path)["variants"]
            expected_keys = {f"part={part}" for part in ga.PARTS}
            check(set(variants) == expected_keys, f"king {block_id} must have exactly four part variants")
            for part in ga.PARTS:
                model_id = f"{block_id}_{part}"
                model_ref = variants.get(f"part={part}", {}).get("model")
                check(model_ref == f"bountyharvest:block/{model_id}", f"bad king model ref {model_id}")
                model_path = ASSETS / "models/block" / f"{model_id}.json"
                texture_path = ASSETS / "textures/block" / f"{model_id}.png"
                check(model_path.exists(), f"missing king block model {model_id}")
                check(texture_path.exists(), f"missing king block texture {model_id}")
                if model_path.exists():
                    model = load(model_path)
                    check(model == ga.crop_model(model_id, ga.CROP_MODEL_SCALE["king"]),
                          f"bad enlarged king model {model_id}")

    # The Fruitful Land block uses a normal full-cube block model and its item
    # definition points straight at that model.
    land_id = ga.FRUITFUL_LAND_ID
    land_state = load(ASSETS / "blockstates" / f"{land_id}.json")
    check(land_state.get("variants", {}).get("", {}).get("model") == f"bountyharvest:block/{land_id}",
          "bad Fruitful Land blockstate")
    land_model = load(ASSETS / "models/block" / f"{land_id}.json")
    check(land_model.get("parent") == "minecraft:block/cube_bottom_top",
          "Fruitful Land should use the cube_bottom_top block model")
    for face, texture in (("top", "fruitful_land_top"), ("side", "fruitful_land_side"), ("bottom", "fruitful_land_bottom")):
        check(land_model.get("textures", {}).get(face) == f"bountyharvest:block/{texture}",
              f"bad Fruitful Land {face} texture ref")
        check((ASSETS / "textures/block" / f"{texture}.png").exists(), f"missing Fruitful Land {face} texture")

    # Textures.
    png_files = sorted((ASSETS / "textures").rglob("*.png"))
    check(len(png_files) == 67, f"expected 67 textures, found {len(png_files)}")
    for path in png_files:
        with Image.open(path) as image:
            expected_size = (18, 18) if "mob_effect" in path.parts else (16, 16)
            check(image.size == expected_size,
                  f"texture has wrong size: {path.name} {image.size}, expected {expected_size}")
            check(image.mode == "RGBA", f"texture is not RGBA: {path.name} {image.mode}")
            check(image.getbbox() is not None, f"texture is fully transparent: {path.name}")

    # Recipes.
    recipe_files = sorted((DATA / "recipe").glob("*.json"))
    check(len(recipe_files) == 54, f"expected 54 recipes, found {len(recipe_files)}")
    recipe_ids = set()
    book_tiers = set()
    for path in recipe_files:
        recipe = load(path)
        recipe_ids.add(path.stem)
        kind = recipe.get("type")
        if kind == "minecraft:crafting_shaped":
            pattern = recipe.get("pattern", [])
            check(1 <= len(pattern) <= 3 and all(len(row) == len(pattern[0]) for row in pattern),
                  f"bad shaped pattern in {path.name}")
            used_keys = {symbol for row in pattern for symbol in row if symbol != " "}
            check(used_keys == set(recipe.get("key", {})), f"unused/missing key in {path.name}")
            for ingredient in recipe.get("key", {}).values():
                check(ingredient in KNOWN_ITEMS or ingredient in KNOWN_TAG_INGREDIENTS,
                      f"unknown shaped ingredient {ingredient} in {path.name}")
            check(recipe.get("result", {}).get("id") in KNOWN_RESULTS, f"unknown shaped result in {path.name}")
            if path.stem == "fruitful_land":
                check(recipe["result"].get("count") == 4, "Fruitful Land recipe should yield 4 blocks")
        elif kind == "minecraft:crafting_shapeless":
            for ingredient in recipe.get("ingredients", []):
                check(ingredient in KNOWN_ITEMS or ingredient in KNOWN_TAG_INGREDIENTS,
                      f"unknown shapeless ingredient {ingredient} in {path.name}")
            result = recipe.get("result", {})
            check(result.get("id") in KNOWN_RESULTS, f"unknown shapeless result in {path.name}")
            if result.get("id") == "minecraft:enchanted_book":
                stored = result.get("components", {}).get("minecraft:stored_enchantments", {})
                check(len(stored) == 1, f"book recipe {path.name} must store exactly one enchantment")
                for enchantment_id, level in stored.items():
                    check(enchantment_id.startswith("bountyharvest:"), f"book recipe must use a custom enchantment: {path.name}")
                    check(1 <= level <= 3, f"invalid stored enchantment level in {path.name}")
                    book_tiers.add((enchantment_id.split(":", 1)[1], level))
        elif kind in {"minecraft:smelting", "minecraft:smoking", "minecraft:campfire_cooking"}:
            check(recipe.get("ingredient") in KNOWN_ITEMS, f"unknown cooking ingredient in {path.name}")
            check(recipe.get("result", {}).get("id") in KNOWN_ITEMS, f"unknown cooking result in {path.name}")
            check(recipe.get("category") == "food", f"unexpected cooking category in {path.name}")
            check(recipe.get("experience") == 0.35, f"unexpected cooking experience in {path.name}")
        else:
            check(False, f"unexpected recipe type {kind} in {path.name}")

    for crop, (enchantment_id, _) in ga.ENCHANTMENTS.items():
        for level in (1, 2, 3):
            check((enchantment_id, level) in book_tiers,
                  f"missing enchanted book recipe for {enchantment_id} level {level}")

    # Optional recipes must not require Unbound at load time or include valuables.
    feed_files = sorted((DATA / "recipe/compat/unbound").glob("*.json"))
    feeds = []
    for path in feed_files:
        data = load(path)
        check(data.get("neoforge:conditions") == [{"type": "neoforge:mod_loaded", "modid": "unbound"}],
              f"missing Unbound guard in {path.name}")
        check(data.get("type") == "unbound:oxygen_feed", f"wrong feed type in {path.name}")
        feeds.extend(data["items"])
        check(data["oxygen"] % data["rate"] == 0, f"partial final tick in {path.name}")
    raw = [f"bountyharvest:{kind}_{crop}" for crop in ga.CROPS for kind in ("strange", "bountiful")]
    check(len(feed_files) == 4 and sorted(feeds) == sorted(raw), "expected one feed per raw variant")
    for crop in ga.CROPS:
        tag = load(RES / f"data/c/tags/item/crops/{crop}.json")
        check(tag == {"values": [ga.variants(crop)]}, f"bad common tag for {crop}")
        values = load(DATA / f"tags/item/variants/{crop}.json")["values"]
        check(set(values) == {x for x in raw if x.endswith("_" + crop)}, f"bad variant tag for {crop}")

    # Recipe-book advancements.
    advancement_files = sorted((DATA / "advancement/recipes").rglob("*.json"))
    check(len(advancement_files) == 54, f"expected 54 recipe advancements, found {len(advancement_files)}")
    check({p.stem for p in advancement_files} == recipe_ids, "recipe advancement IDs differ")
    for path in advancement_files:
        advancement = load(path)
        recipe_id = path.stem
        full_id = f"bountyharvest:{recipe_id}"
        check(advancement.get("rewards", {}).get("recipes") == [full_id], f"bad reward in advancement {path.name}")
        criteria = advancement.get("criteria", {})
        unlockers = [c for c in criteria.values() if c.get("trigger") == "minecraft:recipe_unlocked"]
        check(len(unlockers) == 1 and unlockers[0].get("conditions", {}).get("recipes") == full_id,
              f"bad recipe_unlocked criteria in {path.name}")
        ingredients = [c for c in criteria.values() if c.get("trigger") == "minecraft:inventory_changed"]
        check(len(ingredients) == 1, f"expected one inventory_changed criterion in {path.name}")
        if ingredients:
            items = ingredients[0].get("conditions", {}).get("items", [])
            check(len(items) == 1 and items[0].get("items") in KNOWN_ITEMS | KNOWN_TAG_INGREDIENTS,
                  f"unknown advancement ingredient in {path.name}")

    # Enchantments: definitions exist and use the expected localized description.
    enchantment_files = sorted((DATA / "enchantment").glob("*.json"))
    check(len(enchantment_files) == 4, f"expected 4 enchantment definitions, found {len(enchantment_files)}")
    for path in enchantment_files:
        definition = load(path)
        check(definition.get("description", {}).get("translate") == f"enchantment.bountyharvest.{path.stem}",
              f"bad description key for enchantment {path.name}")
        check(definition.get("max_level") == 3, f"expected max_level 3 for enchantment {path.name}")
        check(bool(definition.get("supported_items")), f"missing supported_items for enchantment {path.name}")
        check(bool(definition.get("slots")), f"missing slots for enchantment {path.name}")
        if path.stem in ("sweetroot_bulwark", "golden_harvest"):
            check(definition.get("effects") == {}, f"unexpected passive effect in {path.name}")
            continue
        check(bool(definition.get("effects")), f"missing effects for enchantment {path.name}")
        if path.stem == "crimson_draw":
            check("minecraft:damage" in definition.get("effects", {}),
                  "Crimson Draw must keep its arrow damage bonus")
            check("minecraft:knockback" not in definition.get("effects", {}),
                  "Crimson Draw's old knockback effect must be removed")
        if path.stem == "starch_strike":
            check("minecraft:damage" in definition.get("effects", {}),
                  "Starch Strike must keep its melee damage bonus")

    # Tags.
    tag = load(RES / "data/minecraft/tags/item/shovels.json")
    check(tag.get("values") == ["bountyharvest:root_shovel"], "root_shovel must be appended to minecraft:shovels")
    kings_tag = load(DATA / "tags/item/dream_fruit_kings.json")
    check(set(kings_tag.get("values", [])) == {f"bountyharvest:{item_id}" for item_id in ga.DREAM_KING_IDS},
          "dream_fruit_kings item tag must contain all four Dream Fruit Kings")
    durability_tag = load(RES / "data/minecraft/tags/item/enchantable/durability.json")
    check(set(durability_tag.get("values", [])) == {f"bountyharvest:{item_id}" for item_id in ga.CHARM_IDS},
          "enchantable/durability tag must contain all four charms")
    for block_tag in ("supports_crops", "grows_crops", "mineable/shovel"):
        block_values = load(RES / f"data/minecraft/tags/block/{block_tag}.json").get("values", [])
        check(block_values == ["bountyharvest:fruitful_land"], f"{block_tag} tag must contain fruitful_land")

    # Languages: identical key sets, item/block names and gameplay text present in both.
    zh = load(ASSETS / "lang/zh_cn.json")
    en = load(ASSETS / "lang/en_us.json")
    for locale, texts in (("zh_cn", zh), ("en_us", en)):
        for key, expected in ga.balance.labels(locale).items():
            check(texts.get(key) == expected, f"stale config label {locale}: {key}")
    check(set(zh) == set(en), "zh_cn and en_us key sets differ")
    for item_id in ga.ALL_ITEMS:
        prefix = "block" if item_id in ga.BLOCK_ITEM_IDS else "item"
        key = f"{prefix}.bountyharvest.{item_id}"
        check(bool(zh.get(key)) and bool(en.get(key)), f"missing localized name for {item_id}")
    for enchantment_id, _ in ga.ENCHANTMENTS.values():
        key = f"enchantment.bountyharvest.{enchantment_id}"
        check(bool(zh.get(key)) and bool(en.get(key)), f"missing localized name for enchantment {enchantment_id}")

        check(all(texts.get(key + ".desc") for texts in (zh, en)), f"missing description for {key}")

    for suffix, count in {"shift": 0, "armor": 1, "refill": 2, "sword": 1, "bow": 1,
                          "sword.custom": 0, "bow.custom": 0, "heal": 1, "rush": 2,
                          "stack": 2, "pickaxe": 1, "silk": 0}.items():
        key = f"tooltip.bountyharvest.enchant.{suffix}"
        for texts in (zh, en):
            check(bool(texts.get(key)) and texts[key].count("%s") == count, f"invalid tooltip {key}")

    required_common = [
        "itemGroup.bountyharvest",
        "crop.bountyharvest.carrot", "crop.bountyharvest.potato",
        "crop.bountyharvest.beetroot", "crop.bountyharvest.wheat",
        "message.bountyharvest.strange", "message.bountyharvest.bountiful", "message.bountyharvest.king",
        "tooltip.bountyharvest.root_shovel.1", "tooltip.bountyharvest.root_shovel.2",
        "tooltip.bountyharvest.whole_plant",
        "tooltip.bountyharvest.king_plant.1", "tooltip.bountyharvest.king_plant.2",
        "tooltip.bountyharvest.nutrition", "tooltip.bountyharvest.effect",
        "tooltip.bountyharvest.flavor.strange", "tooltip.bountyharvest.flavor.bountiful",
        "tooltip.bountyharvest.flavor.king", "tooltip.bountyharvest.dream_king.hint",
        "tooltip.bountyharvest.charm.equip", "tooltip.bountyharvest.charm.effect",
        "tooltip.bountyharvest.charm.enchant",
        "tooltip.bountyharvest.charm.active", "tooltip.bountyharvest.charm.inactive",
        "tooltip.bountyharvest.guide.hint", "tooltip.bountyharvest.guide.progress",
        "message.bountyharvest.charm.activated", "message.bountyharvest.charm.deactivated",
        "message.bountyharvest.guide.unlocked",
        "effect.bountyharvest.crimson_rush",
        "effect.bountyharvest.sweetroot_ward",
        "bountyharvest.configuration.fruitful_land",
        "bountyharvest.configuration.fruitful_land.strangeBonus",
        "bountyharvest.configuration.fruitful_land.strangeBonus.tooltip",
        "bountyharvest.configuration.fruitful_land.bountifulBonus",
        "bountyharvest.configuration.fruitful_land.bountifulBonus.tooltip",
        "tooltip.bountyharvest.processed",
        "tooltip.bountyharvest.wheat.strange", "tooltip.bountyharvest.wheat.bountiful",
    ]
    # Dynamic feedback needs exactly the arguments supplied by its Java call site.
    messages = {"field": 6, "forecast": 4, "settled": 1, "summary": 2, "charm.low": 2, "charm.limit": 1,
                "place.soil": 3, "place.blocked": 3, "place.bounds": 3, "place.denied": 3}
    formats = {f"message.bountyharvest.{name}": count for name, count in messages.items()}
    formats["tooltip.bountyharvest.charm.equip"] = 2
    formats["tooltip.bountyharvest.charm.time"] = 4
    for key, count in formats.items():
        for locale, translations in (("zh_cn", zh), ("en_us", en)):
            text = translations.get(key, "").replace("%%", "")
            check(text.count("%s") == count and "%" not in text.replace("%s", ""),
                  f"invalid or missing {locale} format for {key}")

    for key in required_common:
        check(bool(zh.get(key)) and bool(en.get(key)), f"missing required localization key {key}")

    if errors:
        print(f"RESOURCE VALIDATION FAILED ({len(errors)} problems):")
        for error in errors:
            print(" -", error)
        raise SystemExit(1)

    print("RESOURCE VALIDATION PASSED")
    print(f"  item definitions: {len(ga.ALL_ITEMS)}")
    print("  blockstates: 13 (8 single-variant + 4 four-part kings + 1 Fruitful Land)")
    small_textures = sum(1 for path in png_files if "mob_effect" not in path.parts)
    print(f"  textures: {len(png_files)} ({small_textures} x 16x16 + {len(png_files) - small_textures} x 18x18 RGBA)")
    print(f"  recipes: {len(recipe_files)} + {len(feed_files)} optional Unbound feeds")
    print(f"  recipe advancements: {len(advancement_files)}")
    print(f"  enchantments: {len(enchantment_files)}")
    print(f"  lang keys: zh_cn={len(zh)}, en_us={len(en)} (identical sets)")


if __name__ == "__main__":
    main()
