# 2.7.0 数值配置

编辑服务端 config/bountyharvest-synced.toml。旧版 mutation、fruitful_land 键继续生效。概率与比例用小数，20 刻为 1 秒。数据包项修改后重启服务端，其余项在配置重新加载后用于后续操作。

| 配置键 | 默认值 | 范围 | 用途 |
|---|---|---|---|
| `charm.maxDurability` | 256 | 1–65535 | 护符最大耐久（保留已损耗值） |
| `charm.durabilityDrainSeconds` | 20 | 1–3600 | 消耗一点耐久的间隔（秒） |
| `charm.maxActiveCharms` | 4 | 1–37 | 同时激活的护符上限（包括副手） |
| `charm.allowStackSameCharm` | false | true / false | 允许同时激活同类护符，均扣耐久，效果按原版合并 |
| `charm.lowDurabilityPercent` | 10 | 0–99 | 低耐久提醒百分比，0 关闭 |
| `charm.refreshSeconds` | 1 | 1–60 | 护符效果刷新间隔（秒） |
| `charm.effectSeconds` | 5 | 1–300 | 护符效果持续秒数，夜视至少持续刷新间隔加 11 秒 |
| `enchantment.shieldIntervalSeconds` | 30 | 1–3600 | 护盾补满间隔（秒） |
| `enchantment.shieldDurationSeconds` | 30 | 1–3600 | 护盾持续时间（秒） |
| `enchantment.shieldHeartsPerLevel` | 0.5 | 0–10 | 每级甜根壁垒提供的心数，0 关闭 |
| `enchantment.harvestChancePerLevel` | 0.05 | 0–1 | 每级采矿额外掉落概率 |
| `enchantment.lifestealBase` | 0.04 | 0–1 | 剑吸血基础比例（另加等级加成） |
| `enchantment.lifestealPerLevel` | 0.04 | 0–1 | 每级额外吸血比例 |
| `enchantment.maxLifesteal` | 0.16 | 0–1 | 吸血比例上限，0 关闭 |
| `enchantment.rushDurationSeconds` | 8 | 1–300 | 甜根疾势持续时间（秒） |
| `enchantment.rushBaseStacks` | 1 | 0–29 | 疾势层数上限的基础值，另加弓等级 |
| `enchantment.rushMaxStacks` | 4 | 0–32 | 疾势层数硬上限，0 关闭 |
| `enchantment.rushSpeedPerStack` | 0.03 | 0–1 | 每层增加的基础移速比例 |
| `enchantment.rushChargeTicks` | 4 | 0–20 | 每层额外蓄力刻数 |
| `enchantment.swordDamageMultiplier` | 1.0 | 0–10 | 剑的额外伤害倍率（数据包项，重启服务端生效） |
| `enchantment.bowDamageMultiplier` | 1.0 | 0–10 | 弓的额外伤害倍率（数据包项，重启服务端生效） |
| `food.nutritionMultiplier` | 1.0 | 0–10 | 饥饿值倍率（最高 20 点） |
| `food.saturationMultiplier` | 1.0 | 0–10 | 饱和度系数倍率 |
| `food.durationMultiplier` | 1.0 | 0–10 | 食物效果时长倍率，0 关闭效果 |
| `food.effectLevelOffset` | 0 | -5–5 | 食物效果等级偏移，最低 I 级 |
| `notification.radius` | 24 | 0–128 | 附近变异播报半径（格），0 关闭 |
| `notification.summaryTicks` | 40 | 1–1200 | 变异汇总窗口（刻） |
| `notification.messageTicks` | 40 | 1–1200 | 动作栏消息间隔与去重时间（刻） |
| `notification.inspectionTicks` | 40 | 0–1200 | 同一格查田冷却（刻） |
| `compat.strangeRootsOxygen` | 120 | 1–1000000 | 奇异根菜单件产氧（数据包项，重启服务端生效） |
| `compat.bountifulRootsOxygen` | 180 | 1–1000000 | 丰硕根菜单件产氧（数据包项，重启服务端生效） |
| `compat.strangeWheatOxygen` | 210 | 1–1000000 | 奇异小麦单件产氧（数据包项，重启服务端生效） |
| `compat.bountifulWheatOxygen` | 320 | 1–1000000 | 丰硕小麦单件产氧（数据包项，重启服务端生效） |
| `compat.strangeRate` | 6 | 1–1000 | 奇异作物每刻产氧（数据包项，重启服务端生效） |
| `compat.bountifulRate` | 4 | 1–1000 | 丰硕作物每刻产氧（数据包项，重启服务端生效） |
