# 验证记录

## 2.2.0

- Linux、Java 25、Gradle 9.2.1、NeoForge 26.3.0.119。构建使用本地缓存的 ModDevGradle 2.0.150 和同版本 NeoForge 的预构建 Minecraft 依赖，跳过 createMinecraftArtifacts。项目仍声明 2.0.151，未验证从空缓存构建。
- 静态资源检查通过，65 张 16×16 RGBA 材质及全部 JSON 与安装包中的文件逐字节一致。已检查放大预览，尚未进行图形客户端试玩。
- JUnit Console 1.11.4 运行 MutationOddsTest，7 项通过。
- GameTest 报告 2 项必测均通过，包含 bountyharvest:full_mechanics。新增断言覆盖四件 III 级盔甲的 16 点吸收量和 240 刻持续时间。测试用超等级镐强制触发额外掉落并检查精准采集排除逻辑，未对自然掉率做统计。测试服报告结果后在退出保存区块时停滞，已手动停止，Gradle 任务未正常退出。

## 2.1.0 历史记录

验证日期：2026-12-21（Asia/Shanghai）

## 环境

| 项目 | 版本 |
|---|---|
| 操作系统 | Windows 11 x64 |
| Gradle | 9.2.1 |
| JDK（Gradle 与游戏） | Microsoft OpenJDK 25.0.5.1 LTS |
| Minecraft | 26.3 |
| NeoForge | 26.3.0.119 |
| ModDevGradle | 2.0.151 |
| JUnit Jupiter / Platform Console | 5.11.4 / 1.11.4 |
| 模组 | bountyharvest 2.1.0 |

本机 Gradle 依赖与 Gradle 用户目录放在工程的 `.gradle-user/` 中，并使用 `tools/neoforge-mirror.init.gradle` 将无法直连的 `maven.neoforged.net` Gradle 仓库重写到 NeoForge 的公开 CDN。这不是生产模组的运行时依赖。

## 构建结果

命令（实际运行使用工作区内的 `.gradle-user/dist/gradle-9.2.1/bin/gradle.bat` 与本地 Java 25）：

```text
gradle --init-script tools/neoforge-mirror.init.gradle build --console=plain --no-configuration-cache --no-watch-fs
```

结果：

```text
> Task :runJUnit
[         7 tests successful      ]
[         0 tests failed          ]
> Task :build

BUILD SUCCESSFUL in 4s
```

构建产物与发布 jar：

| 项目 | 值 |
|---|---|
| 文件 | `release/bountyharvest-2.1.0-neoforge-26.3.jar` |
| 大小 | 238,621 字节 |
| SHA-256 | `0C557925813B62F1A7EB403506F7C0C523615DB2B63E06A63773A0B0D6315BD5` |
| jar 条目总数 | 350 |
| class 文件 | 42 |
| 模组贴图 | 65 张（均为 32×32 RGBA PNG） |
| 物品定义 | 39 个（含 1 个指向方块模型的丰饶土地物品定义） |
| 方块状态 | 13 个（8 个单变体作物 + 4 个四部分果王 + 1 个丰饶土地） |
| 配方 | 35 个（原 17 个 + 4 护符 + 1 丰饶土地 + 1 丰穗手记 + 12 附魔书） |
| 配方解锁进度 | 35 个 |
| 自定义附魔 | 4 个（数据驱动 JSON） |
| 中英文语言键 | 各 95 个，键集合一致 |

从 jar 中读出的元数据为：`modId="bountyharvest"`、`version="2.1.0"`、`displayName="丰穗物语"`；依赖 `neoforge [26.3.0.119,)` 与 `minecraft [26.3]`；包含 `[[mixins]] config="bountyharvest.mixins.json"`。jar 中包含 Mixin 类与配置、`data/minecraft` 下的工具/作物土壤/耐久附魔适用标签、自定义附魔 JSON、中英文语言文件，以及全部模型、物品定义、配方、进度和贴图。

## JUnit：概率纯函数

命令：`gradle --init-script tools/neoforge-mirror.init.gradle runJUnit`（`build` 通过 `check -> runJUnit` 自动执行）。

```text
7 tests found, 7 successful, 0 failed
```

通过的测试类：`com.bountyharvest.crop.MutationOddsTest`。7 个测试覆盖奇异概率随混种种类增长、丰硕概率随同类数量增长、互斥权重、极端配置截断、果王两系配对、默认布局算例与 NaN 防护。2.0.0/2.1.0 没有修改这些纯函数的公式；丰饶土地加成是在 `MutationEngine` 中对结果直接加百分点，并由 GameTest 以“基础 96% + 加成 4% = 100%”做确定性验证。

注：标准 Gradle `test` 任务在本机（工程路径含中文）会因 Gradle 9.2.1 的测试工作进程参数文件编码问题失败（`ClassNotFoundException: GradleWorkerMain`），因此工程禁用该任务，把纯 JavaExec 的 `runJUnit` 接入 `check/build`。

## GameTest：真实游戏逻辑

命令：`gradle --init-script tools/neoforge-mirror.init.gradle runGameTestServer`。

运行环境为完整的 Minecraft 26.3 专用服务端（NeoForge 26.3.0.119）测试服务器，加载真实注册表、数据包、Mixin、事件总线和物品/方块行为。此次运行前的构建使用重新生成的 2.1.0 资源和测试结构。

实际测试结果：

```text
========= 2 GAME TESTS COMPLETE IN 854.6 ms ======================
All 2 required tests passed :)
BUILD SUCCESSFUL in 15s
```

本模组注册的必需测试为 `bountyharvest:full_mechanics`；另一个为测试环境的常驻基线测试。`bountyharvest:full_mechanics` 在一个同步套件中执行并通过了下列断言：

1. **骨粉/Mixin 路径**：配置为 `strangeBaseChance=0`、`strangeDiversityBonus=1.0`，一株 age=6 的小麦旁边种有不同作物的土豆；调用 `CropBlock.growCrops` 后，小麦变为 `strange_wheat_plant`，邻居土豆不受影响。
2. **自然成熟事件总线路径**：把小麦设为成熟前一级并向 `NeoForge.EVENT_BUS` 发布 `CropGrowEvent.Post`，同样得到奇异小麦。
3. **同类加成**：两株同类邻居使待成熟的小麦成熟为丰硕小麦。
4. **四格果王**：2×2 中的丰硕、奇异、丰硕胡萝卜与一株 age=6 的普通胡萝卜，在果王概率设为 100% 后四格全部变为果王，逐一检查四个 `part`。
5. **果王空手收获**：调用真实 `BlockState.useWithoutItem`，四格全部变为空气；地面恰好有 4 个奇异胡萝卜、4 个丰硕胡萝卜和 1 个梦幻胡萝卜果王。
6. **果王破坏收获**：重建果王并调用方块真实 `playerWillDestroy`，四格消失，掉落仍为 4+4 个两系果实和 1 个梦幻胡萝卜果王。
7. **连根铲与果王物品放置**：对单株使用连根铲只得到整株物品；对果王任意一格使用会四格全收且不多掉果实；在四块耕地上放置果王物品后恢复四格、只扣 1 个物品。
8. **食物与配方（2.0.0 扩充）**：逐一检查全部 **18 种**强化食物的 `DataComponents.FOOD`（`nutrition`、`saturation`、`canAlwaysEat=true`）和 `DataComponents.CONSUMABLE` 中的 `ApplyStatusEffectsConsumeEffect`（种类、数量、等级、持续时间、100% 触发率）。断言 7 种奇异食物各有 3 种不同效果、7 种丰硕食物只保留 1 种主效果、4 种梦幻果王各有 4 种不同效果；确认两种麦穗没有 `FOOD` 组件。实际调用 `Consumable`：烤奇异土豆同时施加迅捷 III、急迫 II、伤害吸收 I（各约 30 秒），丰硕金胡萝卜施加约 4 分钟的急迫 II。通过服务器真实 `RecipeManager` 检查全部 **35 个**配方（1 个铲子、2 个金胡萝卜、2 个面包、12 个炉火配方、4 个护符、1 个丰饶土地、1 个丰穗手记、12 个附魔书配方）均已加载。
9. **丰饶土地**：先确认真实注册的方块状态带有 `supports_crops` / `grows_crops` 标签、`isRandomlyTicking()` 为 true 且 `isFertile` 返回 true；对正上方未成熟小麦调用丰饶土地的随机刻，`CropBlock` 年龄恰好从 0 变 1；通过真实方块掉落路径确认会掉落 1 个自身。随后把小麦放在丰饶土地上，用基础 96% + 丰饶加成 4% 的配置分别使成熟结果为奇异或丰硕，验证两个概率加成实际参与结算。
10. **果王护符与自定义附魔**：新护符初始未激活；第一次右键切换为激活且不会移动/换到副手；把激活的护符放进普通物品栏槽位、手上不持有后，`CharmRuntime.refresh` 仍施加胡萝卜护符的急迫 I、夜视 I、跳跃提升 I；`CharmRuntime.drain` 使未附魔护符恰好增加 1 点损伤；第二次右键切换为关闭后，`refresh`/`drain` 返回 0，既不施加效果也不扣耐久。检查 Unbreaking、Mending 的 `canEnchant(charm)` 均为 true，并把 Unbreaking III、Mending I 写入护符 `ItemEnchantments` 后读回。再用 `player.giveExperiencePoints(10)` 触发真实 `XpChange` 事件：一个已激活、带 Mending I、损伤 30 的土豆护符被修复 20 点耐久（剩余损伤 10）。最后从真实附魔注册表取出 `sweetroot_bulwark`、`starch_strike`、`crimson_draw`、`golden_harvest`，断言最高等级均为 III，并分别验证能作用于钻石胸甲/钻石剑/弓/钻石镐、不能作用于错误装备。
11. **丰穗手记**：全新手记记录 0/4，并由 `GuidePages.create` 生成 3 页通用内容（无作物页）。向背包放入胡萝卜和甜菜根后，`GuideKnowledge.discover` 记录两科，生成 13 页，文本含“胡萝卜 · 作用”和“甜菜根 · 专属附魔”，不含土豆/小麦页；再加入土豆后为 18 页。使用 `en_us` 生成时含“Potato · Effects”“Carrot · Charm”且不混入中文页。加入梦幻小麦果王后小麦被记录，全部四种记录时生成 23 页并含“小麦 · 专属附魔”。这个测试还表明手记页由记录动态生成，并不存在按书页锁定配方的步骤（配方列表在此前已经完整加载）。

GameTest 服务器日志中未发现与 `bountyharvest` 相关的 ERROR 或 WARN，也没有配方加载失败、附魔定义解析失败或 Mixin 注入失败的信息。

## 静态资源一致性检查

`tools/validate_resources.py` 的最终输出：

```text
RESOURCE VALIDATION PASSED
  item definitions: 39
  blockstates: 13 (8 single-variant + 4 four-part kings + 1 Fruitful Land)
  textures: 65 (32x32 RGBA)
  recipes: 35
  recipe advancements: 35
  enchantments: 4
  lang keys: zh_cn=95, en_us=95 (identical sets)
```

检查内容包括：

- 39 个物品定义均存在；其中丰饶土地直接指向 `bountyharvest:block/fruitful_land`，其余 38 个物品定义均指向存在且 `layer0` 贴图正确的物品模型；
- 13 个方块状态、对应的方块模型与贴图引用全部存在，丰饶土地使用 `cube_bottom_top` 并使用独立的顶/侧/底贴图；
- 所有 PNG 贴图均可解码为 32×32 RGBA；
- 35 个配方均能被解析、原料和产物 ID 合法；12 个附魔书配方各存储恰好一个自定义附魔，并覆盖每个附魔的 I/II/III 级；4 种作物的附魔书配方齐全；丰穗手记配方使用书 + 羽毛；
- 35 个配方各有一个配方书解锁进度，指向的原料物品合法；
- 4 个附魔 JSON 的说明键、最高等级 III、`supported_items`、`slots` 与 `effects` 均存在；
- 标签：`dream_fruit_kings` 含 4 种梦幻果王，`enchantable/durability` 含 4 种护符，`supports_crops` / `grows_crops` / `mineable/shovel` 含丰饶土地，`shovels` 含连根铲；
- 中英文语言键集合一致，包含所有物品/方块名称、工具提示、配置项与 4 个附魔名称。

## 未覆盖 / 已知限制

- 没有进行图形客户端的手动实机截图或试玩，也没有在真实客户端中实际翻页检查排版。服务端 GameTest 覆盖了注册、数据包、方块/物品/配方/食物消耗逻辑、护符右键开关、物品栏效果/耐久/经验修补流程、手记的记录位掩码与动态书页文本、附魔适用性与 Mixin/事件路径；客户端模型渲染、手记打开后的原版书本界面/换行显示、配方书界面和多人联机下的视觉/同步表现只做了静态资源检查、书页长度估算与注册表级验证。
- 丰穗手记采用原版成书数据组件与原版书本界面；记录位掩码保存在手记物品上，因此不会跨丢书保存，也不会为没有带在身上的已消耗作物补记。
- 没有通过 AnvilMenu 的实际点击操作测试铁砧界面；已通过服务器附魔注册表、`supported_items` 的 `canEnchant` 检查、物品 `ItemEnchantments` 组件读写和配方结果 JSON 的静态校验间接覆盖其数据前提。
- 果王被活塞破坏时按设计安静清除、不掉落产物；这是有意限制，不是玩家正常收获路径。
- 变体只对胡萝卜、土豆、甜菜根、小麦四类作物生成；其余原版作物可计入奇异混种多样性但不产生对应变体。
- 丰饶土地会额外推进正上方作物的随机刻成长；实际游戏中的生长速度还会受作物种类、周围土壤、随机刻和光照影响。测试验证的是单次额外推进与概率加成的确定性部分，没有做长时间田块产量统计。
- 配置项更改后新概率在服务器端生效；GameTest 中通过修改同步配置值验证了不同概率分支，但未测试专用服务器/远程客户端的配置同步 UI。
- 果王护符不再占用装备槽：激活后只要在物品栏（含副手）即可生效；没有 Curios/Trinkets 兼容层。经验修补对物品栏护符的处理走本模组的 `XpChange` 事件，原版装备仍先获得经验修补机会。
