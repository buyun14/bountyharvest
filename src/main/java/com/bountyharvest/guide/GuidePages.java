package com.bountyharvest.guide;

import static com.bountyharvest.config.BountyConfig.BALANCE;
import static com.bountyharvest.enchantment.EnchantmentInfo.number;
import static com.bountyharvest.enchantment.EnchantmentInfo.percent;

import com.bountyharvest.config.BountyConfig;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.enchantment.EnchantmentInfo;
import com.bountyharvest.enchantment.ModEnchantments;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds the pages of the Harvest Handbook. Each unlocked crop adds five pages:
 * effects, Fruit King, food/charm recipes, its exclusive enchantment and charm
 * usage. Pages are written in the language reported by the opening player;
 * the page contents are informational only and never gate a recipe.
 */
public final class GuidePages {
    private static final String[] NAMES_ZH = {"胡萝卜", "土豆", "甜菜根", "小麦"};
    private static final String[] NAMES_EN = {"Carrot", "Potato", "Beetroot", "Wheat"};

    private static final String COMMON_LAND_ZH = page(
            "通用 · 丰饶土地",
            "把任意梦幻果王放在正中：四角放 4 个泥土，四边放 4 个骨粉，得到 4 块丰饶土地。",
            "作物种在其上生长更快；奇异 +%s，丰硕 +%s（百分点）。");

    private static final String COMMON_BOOKS_ZH = page(
            "通用 · 附魔书",
            "对应作物 + 书：奇异产物 → I 级；丰硕产物 → II 级；梦幻果王 → III 级。",
            "附魔书只给对应装备：胡萝卜=盔甲、土豆=剑、甜菜根=弓、小麦=镐。");

    private static final String COMMON_LAND_EN = page(
            "General · Fruitful Land",
            "Center: any Dream Fruit King. Corners: 4 dirt. Edges: 4 bone meal. Makes 4 blocks.",
            "On it, crops grow faster; Strange +%s, Bountiful +%s percentage points.");

    private static final String COMMON_BOOKS_EN = page(
            "General · Enchantment books",
            "Matching crop + 1 book: Strange produce -> level I, Bountiful -> II, Dream King -> III.",
            "Mappings: Carrot = armor, Potato = sword, Beetroot = bow, Wheat = pickaxe.");

    private static final String[][] CROP_PAGES_ZH = {
            {
                    page("胡萝卜 · 作用", "主效果：急迫。",
                            "奇异：急迫、夜视、跳跃提升；更强但较短。",
                            "丰硕：只留急迫，但持续更久。"),
                    page("胡萝卜 · 果王", "2×2 中同时有奇异和丰硕时，有机会合并成果王。",
                            "收获：4 个奇异胡萝卜、4 个丰硕胡萝卜、1 个梦幻胡萝卜果王。",
                            "梦幻果王可直接吃，提供 4 种更强效果。"),
                    page("胡萝卜 · 料理与护符",
                            "变体胡萝卜能喂马、驴、骡和兔子。喂猪用生胡萝卜。",
                            "围上 8 个金粒做金胡萝卜，可引马、让驯服的成年马繁殖。",
                            "胡萝卜果王护符：梦幻胡萝卜果王 + 4 金粒 + 1 蜜脾。"),
                    page("胡萝卜 · 专属附魔",
                            "甜根壁垒（附在盔甲上，最高 III）：每件提供 {hearts} 颗心护盾，可叠加。",
                            "每 {refill} 秒补满，持续 {ward} 秒。",
                            "附魔书：奇异胡萝卜→I；丰硕胡萝卜→II；梦幻果王→III。每次再加 1 本书。"),
                    page("胡萝卜 · 果王护符",
                            "护符效果：急迫 I、夜视 I、跳跃提升 I。",
                            "右键手持的护符开关。激活后放在物品栏任何一格即可生效；每 {drain} 秒扣 1 点耐久。可附魔耐久、经验修补。"),
            },
            {
                    page("土豆 · 作用", "主效果：迅捷。",
                            "奇异：迅捷、急迫、伤害吸收；更强但较短。",
                            "丰硕：只留迅捷，但持续更久。"),
                    page("土豆 · 果王", "2×2 中同时有奇异和丰硕时，有机会合并成果王。",
                            "收获：4 个奇异土豆、4 个丰硕土豆、1 个梦幻土豆果王。",
                            "梦幻果王可直接吃，提供 4 种更强效果。"),
                    page("土豆 · 料理与护符",
                            "烤土豆：把土豆放进熔炉、烟熏炉或营火。",
                            "土豆果王护符：梦幻土豆果王 + 4 金粒 + 1 蜜脾。"),
                    page("土豆 · 专属附魔",
                            "淀粉重击（附在剑上，最高 III）：近战加伤 {sword}；命中回复实际伤害的 {heal} 生命。",
                            "附魔书：奇异土豆→I；丰硕土豆→II；梦幻果王→III。每次再加 1 本书。"),
                    page("土豆 · 果王护符",
                            "护符效果：迅捷 I、急迫 I、伤害吸收 I。",
                            "右键手持的护符开关。激活后放在物品栏任何一格即可生效；每 {drain} 秒扣 1 点耐久。可附魔耐久、经验修补。"),
            },
            {
                    page("甜菜根 · 作用", "主效果：生命恢复。",
                            "奇异：生命恢复、抗性提升、伤害吸收；更强但较短。",
                            "丰硕：只留生命恢复，但持续更久。"),
                    page("甜菜根 · 果王", "2×2 中同时有奇异和丰硕时，有机会合并成果王。",
                            "收获：4 个奇异甜菜根、4 个丰硕甜菜根、1 个梦幻甜菜根果王。",
                            "梦幻果王可直接吃，提供 4 种更强效果。"),
                    page("甜菜根 · 料理与护符",
                            "烤甜菜根：熔炉、烟熏炉或营火。汤里混入变体可恢复4秒，全用变体则40秒。",
                            "甜菜根果王护符：梦幻甜菜根果王 + 4 金粒 + 1 蜜脾。"),
                    page("甜菜根 · 专属附魔",
                            "甜根劲弦（附在弓上，最高 III）：箭矢加伤 {bow}。",
                            "命中叠加甜根疾势：I/II/III 上限 {stacks} 层；每层蓄力 +{charge} tick、移速 +{speed}，持续 {rush} 秒。",
                            "附魔书：奇异甜菜根→I；丰硕甜菜根→II；梦幻果王→III。每次再加 1 本书。"),
                    page("甜菜根 · 果王护符",
                            "护符效果：生命恢复 I、抗性提升 I、伤害吸收 I。",
                            "右键手持的护符开关。激活后放在物品栏任何一格即可生效；每 {drain} 秒扣 1 点耐久。可附魔耐久、经验修补。"),
            },
            {
                    page("小麦 · 作用", "主效果：伤害吸收（来自麦穗做成的面包）。",
                            "奇异麦穗：星辉面包还有生命恢复、迅捷。",
                            "丰硕麦穗：丰穗面包只留更久的伤害吸收。"),
                    page("小麦 · 果王", "2×2 中同时有奇异和丰硕时，有机会合并成果王。",
                            "收获：4 个奇异麦穗、4 个丰硕麦穗、1 个梦幻小麦果王。",
                            "梦幻果王可直接吃，提供 4 种更强效果。"),
                    page("小麦 · 料理与护符",
                            "麦穗能喂牛、羊、山羊、马、驴、骡和羊驼。引羊驼用干草捆。",
                            "横放 3 束，奇异做星辉面包，丰硕做丰穗面包，混用做普通面包。",
                            "小麦果王护符：梦幻小麦果王 + 4 金粒 + 1 蜜脾。"),
                    page("小麦 · 专属附魔",
                            "丰穗之触（附在镐上，最高 III）：开采矿石有{drop}几率额外掉落1份普通作物。精准采集无效。",
                            "附魔书：奇异麦穗→I；丰硕麦穗→II；梦幻小麦果王→III。每次再加 1 本书。"),
                    page("小麦 · 果王护符",
                            "护符效果：伤害吸收 I、生命恢复 I、迅捷 I。",
                            "右键手持的护符开关。激活后放在物品栏任何一格即可生效；每 {drain} 秒扣 1 点耐久。可附魔耐久、经验修补。"),
            },
    };

    private static final String[][] CROP_PAGES_EN = {
            {
                    page("Carrot · Effects", "Primary effect: Haste.",
                            "Strange: Haste, Night Vision, Jump Boost; stronger but shorter.",
                            "Bountiful: Haste only; lasts much longer."),
                    page("Carrot · Fruit King", "A 2×2 with both Strange and Bountiful plants may merge into a Fruit King.",
                            "Harvest: 4 Strange Carrots, 4 Bountiful Carrots, 1 Dream Carrot King.",
                            "The Dream King is edible and grants 4 stronger effects."),
                    page("Carrot · Food and Charm",
                            "Feed horses, donkeys, mules and rabbits. Pigs eat raw carrots.",
                            "Ring a carrot with 8 gold nuggets to lure and breed horses.",
                            "Carrot Charm: 1 Dream Carrot King + 4 Gold Nuggets + 1 Honeycomb."),
                    page("Carrot · Enchantment",
                            "Sweetroot Bulwark (armor, max III): {hearts} hearts per piece, stacking.",
                            "Refreshes and refills every {refill}s; lasts {ward}s.",
                            "Book: Strange Carrot -> I; Bountiful Carrot -> II; Dream King -> III. Add 1 book each time."),
                    page("Carrot · Charm", "Charm: Haste I, Night Vision I, Jump Boost I.",
                            "Right-click the charm in hand to toggle. An active charm works from any inventory slot; it loses 1 durability every {drain}s. Accepts Unbreaking and Mending."),
            },
            {
                    page("Potato · Effects", "Primary effect: Speed.",
                            "Strange: Speed, Haste, Absorption; stronger but shorter.",
                            "Bountiful: Speed only; lasts much longer."),
                    page("Potato · Fruit King", "A 2×2 with both Strange and Bountiful plants may merge into a Fruit King.",
                            "Harvest: 4 Strange Potatoes, 4 Bountiful Potatoes, 1 Dream Potato King.",
                            "The Dream King is edible and grants 4 stronger effects."),
                    page("Potato · Food and Charm",
                            "Baked Potato: cook a potato in a furnace, smoker or campfire.",
                            "Potato Charm: 1 Dream Potato King + 4 Gold Nuggets + 1 Honeycomb."),
                    page("Potato · Enchantment",
                            "Starch Strike (sword, max III): melee bonus {sword}; heals {heal} of health damage.",
                            "Book: Strange Potato -> I; Bountiful Potato -> II; Dream King -> III. Add 1 book each time."),
                    page("Potato · Charm", "Charm: Speed I, Haste I, Absorption I.",
                            "Right-click the charm in hand to toggle. An active charm works from any inventory slot; it loses 1 durability every {drain}s. Accepts Unbreaking and Mending."),
            },
            {
                    page("Beetroot · Effects", "Primary effect: Regeneration.",
                            "Strange: Regeneration, Resistance, Absorption; stronger but shorter.",
                            "Bountiful: Regeneration only; lasts much longer."),
                    page("Beetroot · Fruit King", "A 2×2 with both Strange and Bountiful plants may merge into a Fruit King.",
                            "Harvest: 4 Strange Beetroots, 4 Bountiful Beetroots, 1 Dream Beetroot King.",
                            "The Dream King is edible and grants 4 stronger effects."),
                    page("Beetroot · Food and Charm",
                            "Roast on a fire or in a smoker or furnace. Soup grants Regen for 4s with 1–5 variants, 40s with 6.",
                            "Beetroot Charm: 1 Dream Beetroot King + 4 Gold Nuggets + 1 Honeycomb."),
                    page("Beetroot · Enchantment",
                            "Crimson Draw (bow, max III): arrow bonus {bow}. Hits build Crimson Rush ({stacks} stacks): +{charge} charge ticks and +{speed} speed each, {rush}s.",
                            "Book: Strange I; Bountiful II; Dream King III (1 book each)."),
                    page("Beetroot · Charm", "Charm: Regeneration I, Resistance I, Absorption I.",
                            "Right-click the charm in hand to toggle. An active charm works from any inventory slot; it loses 1 durability every {drain}s. Accepts Unbreaking and Mending."),
            },
            {
                    page("Wheat · Effects", "Primary effect: Absorption (from bread).",
                            "Strange Wheat: Starlight Bread adds Regeneration and Speed.",
                            "Bountiful Wheat: Bountiful Loaf has longer Absorption only."),
                    page("Wheat · Fruit King", "A 2×2 with both Strange and Bountiful plants may merge into a Fruit King.",
                            "Harvest: 4 Strange Wheat, 4 Bountiful Wheat, 1 Dream Wheat King.",
                            "The Dream King is edible and grants 4 stronger effects."),
                    page("Wheat · Food and Charm",
                            "Feed horses, donkeys, mules and llamas. Lure llamas with hay.",
                            "Row of 3: Strange makes Starlight Bread, Bountiful makes Bountiful Loaf. Mix for plain bread.",
                            "Wheat Charm: 1 Dream Wheat King + 4 Gold Nuggets + 1 Honeycomb."),
                    page("Wheat · Enchantment",
                            "Golden Harvest (pickaxe, max III): Mining ore has a {drop} chance to drop one normal crop. Excludes Silk Touch.",
                            "Book: Strange Wheat -> I; Bountiful Wheat -> II; Dream King -> III. Add 1 book each time."),
                    page("Wheat · Charm", "Charm: Absorption I, Regeneration I, Speed I.",
                            "Right-click the charm in hand to toggle. An active charm works from any inventory slot; it loses 1 durability every {drain}s. Accepts Unbreaking and Mending."),
            },
    };

    private GuidePages() {
    }

    public static WrittenBookContent create(int unlockedMask, String language, RegistryAccess registries) {
        boolean zh = language != null && language.toLowerCase(Locale.ROOT).startsWith("zh");
        List<String> texts = new ArrayList<>();
        texts.add(intro(unlockedMask, zh));
        texts.add((zh ? COMMON_LAND_ZH : COMMON_LAND_EN).formatted(
                points(BountyConfig.FRUITFUL_LAND_STRANGE_BONUS.get()),
                points(BountyConfig.FRUITFUL_LAND_BOUNTIFUL_BONUS.get())));
        texts.add(zh ? COMMON_BOOKS_ZH : COMMON_BOOKS_EN);
        for (CropFamily family : CropFamily.values()) {
            if ((unlockedMask & GuideKnowledge.bit(family)) != 0) {
                for (String page : (zh ? CROP_PAGES_ZH : CROP_PAGES_EN)[GuideKnowledge.index(family)]) {
                    texts.add(resolve(page, registries, zh));
                }
            }
        }

        List<Filterable<Component>> pages = texts.stream()
                .map(text -> Filterable.<Component>passThrough(Component.literal(text)))
                .toList();
        return new WrittenBookContent(
                Filterable.passThrough(zh ? "丰穗手记" : "Harvest Handbook"),
                zh ? "丰穗物语" : "Bounty Harvest",
                0,
                pages,
                true
        );
    }

    private static String resolve(String page, RegistryAccess registries, boolean zh) {
        if (page.contains("{sword}")) {
            page = page.replace("{sword}", damageTiers(registries, ModEnchantments.STARCH_STRIKE, zh));
        }
        if (page.contains("{bow}")) {
            page = page.replace("{bow}", damageTiers(registries, ModEnchantments.CRIMSON_DRAW, zh));
        }
        if (!page.contains("{")) return page;
        return page.replace("{drain}", BALANCE.DURABILITY_DRAIN_SECONDS.get().toString())
                .replace("{hearts}", tiers(level -> number(level * BALANCE.SHIELD_HEARTS_PER_LEVEL.get())))
                .replace("{refill}", BALANCE.SHIELD_INTERVAL_SECONDS.get().toString())
                .replace("{ward}", BALANCE.SHIELD_DURATION_SECONDS.get().toString())
                .replace("{heal}", tiers(level -> percent(BountyConfig.lifesteal(level))))
                .replace("{drop}", tiers(level -> percent(BountyConfig.harvestChance(level))))
                .replace("{stacks}", tiers(level -> Integer.toString(BountyConfig.rushCap(level))))
                .replace("{speed}", percent(BALANCE.RUSH_SPEED_PER_STACK.get()))
                .replace("{charge}", BALANCE.RUSH_CHARGE_TICKS.get().toString())
                .replace("{rush}", BALANCE.RUSH_DURATION_SECONDS.get().toString());
    }

    private static String damageTiers(RegistryAccess registries, ResourceKey<Enchantment> key, boolean zh) {
        var enchantment = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key).value();
        String custom = zh ? "由数据包决定" : "custom";
        if (EnchantmentInfo.damage(enchantment, 1).isEmpty()) return custom;
        return tiers(level -> EnchantmentInfo.damage(enchantment, level).orElse(custom));
    }

    private static String tiers(java.util.function.IntFunction<String> value) {
        return String.join("/", value.apply(1), value.apply(2), value.apply(3));
    }

    private static String points(double chance) {
        return java.math.BigDecimal.valueOf(chance).movePointRight(2).stripTrailingZeros().toPlainString();
    }

    private static String intro(int mask, boolean zh) {
        String[] names = zh ? NAMES_ZH : NAMES_EN;
        int count = Integer.bitCount(mask & GuideKnowledge.ALL_MASK);
        StringBuilder recorded = new StringBuilder();
        for (int i = 0; i < names.length; i++) {
            if ((mask & (1 << i)) != 0) {
                if (!recorded.isEmpty()) {
                    recorded.append(zh ? "、" : ", ");
                }
                recorded.append(names[i]);
            }
        }
        if (zh) {
            return page("丰穗手记",
                    "收获一种新作物后，书页会记录它的作用与合成。",
                    "右键打开，下面按钮翻页。配方一开始就能用，书页不会锁住任何配方。",
                    "已记录：" + count + " / 4 种",
                    recorded.isEmpty() ? "暂无记录" : recorded.toString());
        }
        return page("Harvest Handbook",
                "Harvest a new crop to add its effects and recipes.",
                "Right-click to open. Use the arrows to turn pages.",
                "Recipes are always available; pages never lock crafting.",
                "Recorded: " + count + " / 4",
                recorded.isEmpty() ? "None yet" : recorded.toString());
    }

    private static String page(String... lines) {
        return String.join("\n", lines);
    }
}
