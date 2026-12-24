"""2.7 balance settings. Generates the Java spec, language entries and reference together."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
GROUPS = {
    "charm": ("果王护符", "Fruit King charms"),
    "enchantment": ("专属附魔", "Enchantments"),
    "food": ("强化食物", "Enhanced foods"),
    "notification": ("消息通知", "Notifications"),
    "compat": ("模组联动", "Integration"),
}

# key, default, minimum, maximum, Chinese and English descriptions
OPTIONS = {
    "charm": [
        ("maxDurability", 256, 1, 65535, "护符最大耐久（保留已损耗值）", "Maximum durability (damage already spent is retained)"),
        ("durabilityDrainSeconds", 20, 1, 3600, "消耗一点耐久的间隔（秒）", "Seconds per durability point"),
        ("maxActiveCharms", 4, 1, 37, "同时激活的护符上限（包括副手）", "Active charm limit including offhand"),
        ("allowStackSameCharm", False, None, None, "允许同时激活同类护符，均扣耐久，效果按原版合并", "Allow duplicates; each drains, effects merge normally"),
        ("lowDurabilityPercent", 10, 0, 99, "低耐久提醒百分比，0 关闭", "Low durability warning percent; 0 disables"),
        ("refreshSeconds", 1, 1, 60, "护符效果刷新间隔（秒）", "Seconds between charm pulses"),
        ("effectSeconds", 5, 1, 300, "护符效果持续秒数，夜视至少持续刷新间隔加 11 秒", "Effect seconds per pulse. Night vision lasts at least the refresh interval plus 11 seconds"),
    ],
    "enchantment": [
        ("shieldIntervalSeconds", 30, 1, 3600, "护盾补满间隔（秒）", "Shield refill interval in seconds"),
        ("shieldDurationSeconds", 30, 1, 3600, "护盾持续时间（秒）", "Shield duration in seconds"),
        ("shieldHeartsPerLevel", 0.5, 0, 10, "每级甜根壁垒提供的心数，0 关闭", "Shield hearts per total armor level; 0 disables"),
        ("harvestChancePerLevel", 0.05, 0, 1, "每级采矿额外掉落概率", "Crop drop probability per pickaxe level"),
        ("lifestealBase", 0.04, 0, 1, "剑吸血基础比例（另加等级加成）", "Base lifesteal fraction before level bonus"),
        ("lifestealPerLevel", 0.04, 0, 1, "每级额外吸血比例", "Additional lifesteal fraction per level"),
        ("maxLifesteal", 0.16, 0, 1, "吸血比例上限，0 关闭", "Lifesteal cap; 0 disables"),
        ("rushDurationSeconds", 8, 1, 300, "甜根疾势持续时间（秒）", "Crimson Rush duration in seconds"),
        ("rushBaseStacks", 1, 0, 29, "疾势层数上限的基础值，另加弓等级", "Base stack cap before bow level"),
        ("rushMaxStacks", 4, 0, 32, "疾势层数硬上限，0 关闭", "Absolute stack cap; 0 disables"),
        ("rushSpeedPerStack", 0.03, 0, 1, "每层增加的基础移速比例", "Movement speed fraction per stack"),
        ("rushChargeTicks", 4, 0, 20, "每层额外蓄力刻数", "Additional charge ticks per stack"),
        ("swordDamageMultiplier", 1.0, 0, 10, "剑的额外伤害倍率", "Bonus melee damage multiplier"),
        ("bowDamageMultiplier", 1.0, 0, 10, "弓的额外伤害倍率", "Bonus arrow damage multiplier"),
    ],
    "food": [
        ("nutritionMultiplier", 1.0, 0, 10, "饥饿值倍率（最高 20 点）", "Nutrition multiplier (maximum 20 points)"),
        ("saturationMultiplier", 1.0, 0, 10, "饱和度系数倍率", "Saturation modifier multiplier"),
        ("durationMultiplier", 1.0, 0, 10, "食物效果时长倍率，0 关闭效果", "Food effect duration multiplier; 0 disables effects"),
        ("effectLevelOffset", 0, -5, 5, "食物效果等级偏移，最低 I 级", "Food effect level offset, minimum level I"),
    ],
    "notification": [
        ("radius", 24, 0, 128, "附近变异播报半径（格），0 关闭", "Mutation radius in blocks; 0 disables"),
        ("summaryTicks", 40, 1, 1200, "变异汇总窗口（刻）", "Mutation summary window in ticks"),
        ("messageTicks", 40, 1, 1200, "动作栏消息间隔与去重时间（刻）", "Overlay spacing and repeat cooldown in ticks"),
        ("inspectionTicks", 40, 0, 1200, "同一格查田冷却（刻）", "Repeat inspection cooldown in ticks"),
    ],
    "compat": [
        ("strangeRootsOxygen", 120, 1, 1000000, "奇异根菜单件产氧", "Oxygen per Strange root"),
        ("bountifulRootsOxygen", 180, 1, 1000000, "丰硕根菜单件产氧", "Oxygen per Bountiful root"),
        ("strangeWheatOxygen", 210, 1, 1000000, "奇异小麦单件产氧", "Oxygen per Strange wheat"),
        ("bountifulWheatOxygen", 320, 1, 1000000, "丰硕小麦单件产氧", "Oxygen per Bountiful wheat"),
        ("strangeRate", 6, 1, 1000, "奇异作物每刻产氧", "Strange oxygen per tick"),
        ("bountifulRate", 4, 1, 1000, "丰硕作物每刻产氧", "Bountiful oxygen per tick"),
    ],
}


def requires_restart(group, key):
    return group == "compat" or key.endswith("DamageMultiplier")


def labels(locale):
    i = 0 if locale == "zh_cn" else 1
    prefix = "bountyharvest.configuration."
    result = {prefix + key: label[i] for key, label in GROUPS.items()}
    for group, entries in OPTIONS.items():
        for key, _, _, _, *label in entries:
            result[prefix + key] = label[i]
            suffix = ("（重启服务端生效）", " (restart server)")[i] if requires_restart(group, key) else ""
            result[prefix + key + ".tooltip"] = label[i] + suffix
    return result


def outputs():
    fields, body = [], []
    docs = ["# 2.7.0 数值配置", "", "编辑服务端 config/bountyharvest-synced.toml。旧版 mutation、fruitful_land 键继续生效。概率与比例用小数，20 刻为 1 秒。数据包项修改后重启服务端，其余项在配置重新加载后用于后续操作。", "",
            "| 配置键 | 默认值 | 范围 | 用途 |", "|---|---|---|---|"]
    for group, entries in OPTIONS.items():
        body.append(f'        builder.push("{group}");')
        for key, default, lo, hi, zh, en in entries:
            field = re.sub(r"([A-Z])", r"_\1", key).upper()
            kind = {int: "Int", float: "Double", bool: "Boolean"}[type(default)]
            fields.append(f"    public final ModConfigSpec.{kind}Value {field};")
            value = str(default).lower()
            if kind == "Boolean":
                define = f'define("{key}", {value})'
            else:
                define = f'defineInRange("{key}", {value}, {type(default)(lo)}, {type(default)(hi)})'
            if requires_restart(group, key):
                define = "worldRestart()." + define
                zh += "（数据包项，重启服务端生效）"
                en += " (data pack; restart)"
            body.append(f'        {field} = builder.comment("{zh}", "{en}")\n                .{define};')
            bounds = "true / false" if lo is None else f"{lo}–{hi}"
            docs.append(f"| `{group}.{key}` | {value} | {bounds} | {zh} |")
        body.append("        builder.pop();")
    java = """package com.bountyharvest.config;

import net.neoforged.neoforge.common.ModConfigSpec;

// Generated by tools/balance.py via generate_assets.py. Edit the settings table there.
public final class Balance {
""" + "\n".join(fields) + """

    Balance(ModConfigSpec.Builder builder) {
""" + "\n".join(body) + """
    }
}
"""
    return {ROOT / "src/main/java/com/bountyharvest/config/Balance.java": java,
            ROOT / "docs/balance.md": "\n".join(docs) + "\n"}
