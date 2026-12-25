# 验证记录

## 2.7.4

- 在独立 Linux 临时目录使用 Java 25、NeoForge 26.3.0.119 和 Gradle Wrapper 执行离线 clean build runGameTestServer，9 项 JUnit、2 项必测 GameTest 通过。测试通过后保存临时世界耗时较长，发送过终止信号，最终 Gradle 报告成功。单独执行离线 build 也成功，JAR 哈希一致。
- GameTest 直接调用提示生成逻辑，检查四种附魔 I 至 III 级的数值与简述键、修改配置后的表现、装备 Shift 详情、混合附魔书、隐藏组件、原版附魔及第三方接管简述分支。
- 资源校验通过，中英文各 199 键。核对了 Enchantment Descriptions 26.3.0.1 的 enchdesc 标识与 .desc 键格式。未启动图形客户端，未实测第三方模组同装。
- 核对 JAR 元数据、客户端事件入口、通用提示类、手记类和语言文件。

## 2.7.3

- 检查 Minecraft 26.3 客户端 GameRenderer，确认夜视剩余不超过 200 刻时亮度会周期变化。
- 两项必测 GameTest 通过。默认 1 秒与最长 60 秒刷新间隔下，夜视到下一次刷新时均余 10 秒以上。配置为 90 秒时保留完整时长。急迫仍按配置持续 7 秒。
- 资源校验通过。沿用 2.7.0 离线构建方式，未在图形客户端观察亮度。

## 2.7.2

- 只添加食物标签后，马能识别奇异小麦，但生存模式玩家交互时未消耗饲料。检查 26.3 原版实现发现，马和羊驼的 `handleEating` 都按物品 ID 计算效果。修复后只在计算效果时使用对应原版食物，是否消耗仍由原版判断。
- 默认环境两项必测 GameTest 通过。对照原版逐项检查 10 种变体在 9 个食物与引诱标签中的归属。生存模式玩家分别喂马、驴、骡、羊驼、行商羊驼，检查治疗量、求偶状态、单次消耗、健康成年动物拒食小麦和幼年小麦催长。兔子分别吃两种变体金胡萝卜并进入求偶状态。
- 独立 Unbound 0.18.2 自定义配置环境也通过两项必测 GameTest，覆盖马与羊驼的实际喂食及兔子食物识别。资源校验通过。沿用 2.7.0 的离线构建环境，未在图形客户端实测跟随寻路、繁殖后代和手记排版。

## 2.7.1

- 2.7.0 的连根铲测试直接调用物品方法，跳过方块交互。改用生存模式玩家的 `ServerPlayerGameMode.useItemOn` 后，旧版未能将奇异胡萝卜植株放入物品栏，复现了普通收果抢先处理右键的问题。
- 修复后，两项必测 GameTest 均通过。主手持连根铲，无需潜行，依次测试奇异、丰硕胡萝卜单株，以及从四个位置各收起一丛胡萝卜果王。每次得到一个植株物品，扣一点耐久，地面没有额外果实。空手右键果王仍掉落四个奇异胡萝卜、四个丰硕胡萝卜和一个梦幻胡萝卜果王。
- 资源校验通过。沿用 2.7.0 的离线构建环境，未在图形客户端手动测试。

## 2.7.0

- 使用 Java 25、NeoForge 26.3.0.119 及已缓存的 Minecraft 构建产物离线打包。临时初始化脚本选用本机缓存的 ModDevGradle 2.0.150，仓库仍声明 2.0.151。
- 9 项概率单元测试通过。资源校验通过，覆盖 67 张材质、54 个基础配方、4 个可选产氧配方、双语各 183 个键及配置生成文件。
- 默认环境和独立的 Unbound 0.18.2 环境各通过 2 项必测 GameTest。运行时断言覆盖护符容量与耐久、既有食物消耗与剩余堆叠、效果属性、概率上限及手记显示。
- 联动环境使用部分自定义配置启动，验证旧键保留和缺失键补齐。奇异小麦每件 333、每刻 9，丰硕根菜每件 211。逐种查询 Unbound 的实际反应器数据，并检查附魔注册表中 III 级剑、弓的额外伤害分别为 3.5 和 2.25（倍率 2.0 和 1.5）。
- 未在图形客户端验证配置界面、书页排版及多人在线修改配置后的同步。

## 2.6.1

- 合并 2.6.0 与远端 2.5.1，沿用 2.6.0 的本地缓存构建环境。已核对 JAR 中的资源、版本号和通知类，静态校验覆盖 67 张材质与 107 个双语键。
- 9 项单元测试通过。独立环境下 2 项必测 GameTest 均报告通过，包括新版甜根壁垒等级、时长、补满和卸装，以及手记查田、果王移栽与护符切换。保存区块时停滞，手动结束测试服，Gradle 游戏测试任务未正常退出。本次未复测图形客户端和 Unbound 联机环境。

## 2.6.0

- Java 25、NeoForge 26.3.0.119。使用缓存的 ModDevGradle 2.0.150 与同版预构建 Minecraft 依赖，项目继续声明 2.0.151。构建 JAR 成功，逐字节核对 326 个资源，106 个中英文键及新增消息参数校验通过。
- MutationOddsTest 9 项通过。新增断言覆盖各单株结果的果王概率加权、奇异与丰硕总权重超限时的截断。
- 独立加载及同时加载 Unbound 0.18.2、GeckoLib 5.5.7，均报告 2 项必测 GameTest 通过。新增断言涵盖查田不改变作物与预报果王、正常阅读分支、果王第四格受阻时不消耗物品、重复护符及副手切换。联动测试继续核对八种产氧量和速率。
- 测试通过后停在保存测试世界区块阶段，手动停止了测试进程，因此 Gradle 的 runGameTestServer 任务未正常退出。没有测试图形客户端显示、多人通知时序、第三方领地模组或大规模农场性能。

## 2.5.1

验证日期：2026-12-21（Asia/Shanghai）

本版以 GitHub 最新 `main`（`723707a`，含协作者 2.5.0 的变体混合合成、甜菜汤与 Unbound 生物反应器支持）为基线，只在该基线上重新应用甜根壁垒护盾规则：

- 护盾量改为**当前穿戴的四件盔甲上的附魔等级直接相加**，不再按平均等级改变持续时间；每 1 总等级提供 **1 点伤害吸收**，即 0.5 颗心。单件 I 级 = 0.5 颗心；头盔 I + 胸甲 III = 4 级 = 2 颗心；四件 III = 12 级 = 6 颗心。
- 效果固定持续 **30 秒（600 tick）**；每 30 秒移除并重新施加，按当前总等级刷新护盾上限并把吸收值补满。等级只决定护盾量，不再决定或平均持续时间。总等级为 0 时，下一次刷新会移除护盾。
- 实现为独立可见状态效果 `bountyharvest:sweetroot_ward`（甜根壁垒），其 `MAX_ABSORPTION` 每级 +1 点；刷新时把吸收值设为当前最大吸收值。更新了 18×18 图标、状态名称文案、丰穗手记的胡萝卜附魔页、README 和本记录。

验证命令与结果：

```text
gradle --init-script tools/neoforge-mirror.init.gradle build --console=plain --no-configuration-cache --no-watch-fs
> Task :runJUnit
[         7 tests successful      ]
[         0 tests failed          ]
BUILD SUCCESSFUL in 28s

gradle --init-script tools/neoforge-mirror.init.gradle runGameTestServer --console=plain --no-configuration-cache --no-watch-fs
========= 2 GAME TESTS COMPLETE IN 1.131 s ======================
All 2 required tests passed :)
BUILD SUCCESSFUL in 21s
```

| 项目 | 值 |
|---|---|
| 文件 | `bountyharvest-2.5.1-neoforge-26.3.jar` |
| 大小 | 259,206 字节 |
| SHA-256 | `5D00B8A2BA86B444E14FD99A38416E568BF3171A4902B96A936F3FC97219AE85` |
| jar 条目总数 / class 文件 | 426 / 46 |
| 模组贴图 | 67 张：65 张 16×16 + 2 张 18×18 MobEffect 图标 |
| 物品定义 / 方块状态 | 39 / 13 |
| 配方 / 解锁进度 / 自定义附魔 | 54（另有 4 条可选 Unbound 条件配方） / 54 / 4 |
| 中英文语言键 | 各 97 个，键集合一致 |

`tools/validate_resources.py` 通过。`testBulwarkShield` 断言单件 I 级 → amplifier 0、600 tick、吸收值 1.0（0.5 颗心）；消耗到 0.25 后刷新补回 1.0；头盔 I + 胸甲 III → amplifier 3、600 tick、吸收值 4.0（2 颗心）；四件 III → amplifier 11、600 tick、吸收值 12.0（6 颗心）；解除全部装备并刷新 → 效果消失、吸收值归零。2.4.0 的吸血/甜根疾势测试、2.5.0 的配方/食物/混合合成测试、护符与手记测试也随本次 GameTest 一并通过。

限制：本次在没有安装 Unbound 的环境运行 GameTest，2.5.0 的 Unbound 可选兼容测试未在本次运行（其 4 条可选配方由静态校验确认存在）；没有在图形客户端手动验证新状态图标/护盾条的 HUD 显示；每 30 秒刷新通过直接调用 `grantShield` 验证，未实际等待 600 tick。2.4.0 历史记录中的旧护盾数值是旧版本行为。与 GitHub 远程保持一致后，2.5.0 的协作者记录仍保留在下方。

## 2.5.0

- Java 25，NeoForge 26.3.0.119。使用本机缓存的 ModDevGradle 2.0.150 和同版 Minecraft 预构建依赖，未改变项目声明。JAR 构建成功，JUnit 7 项通过。
- 资源验证覆盖 54 条常规配方及解锁进度、4 条条件产氧配方、66 张纹理与双语键。
- 纯模组和加装 Unbound 0.18.2、GeckoLib 5.5.7 两种环境均报告 2 项 GameTest 通过。检查包含小麦横排 27 种组合、曲奇数量、蛋糕、干草捆、兔肉煲、两档甜菜汤实际食用效果与返碗组件、果王排除，以及可选配方的加载条件。联动测试逐一查询 Unbound 的 AirBooks.feed，断言 8 种原料的氧量和速率。
- 测试世界在报告通过后停在保存区块阶段，已手动终止测试进程，Gradle 游戏测试任务未正常退出。未在客户端试玩、搭建管线或运行 Mekanism，Mekanism 兼容依据为本地粉碎配方使用的通用作物标签。

## 2.4.0

验证日期：2026-12-21（Asia/Shanghai）

本版保留协作者 2.2.0 和 2.3.0 的外观改动，重做剑、弓两件附魔的实际效果：

- **淀粉重击（剑）**：保留数据驱动的额外近战伤害 +0.75 / +1.25 / +1.75；`HarvestEvents` 在服务端 `LivingDamageEvent.Post` 中处理玩家直接近战命中，按目标实际损失的生命值回复 **8% / 12% / 16%**。满血或未造成实际生命伤害时不治疗。
- **甜根劲弦（弓）**：保留命中额外伤害 +0.5 / +1.0 / +1.5；旧的 `minecraft:knockback` JSON 效果已删除。箭矢命中时施加玩家状态效果 **甜根疾势**（`bountyharvest:crimson_rush`），I/II/III 级附魔分别最多叠 **2 / 3 / 4 层**，持续 **8 秒**并逐次刷新。每层通过属性修饰器提高基础移速的 3%；每层还在 `ArrowLooseEvent` 中给蓄力条加 4 个等效 tick（20 tick 满弓在 4 层时只需实际拉弓 4 tick）。每次有效命中增加一层，达到等级上限后只刷新时间。
- 甜根疾势是独立注册的可见 MobEffect，带有 18×18 的原创箭头/速度线图标和中英文名称“甜根疾势 / Crimson Rush”。它不与原版迅捷相互覆盖，移速按原版属性修饰规则合并。

### 构建与测试

```text
gradle --init-script tools/neoforge-mirror.init.gradle build --console=plain --no-configuration-cache --no-watch-fs
> Task :runJUnit
[         7 tests successful      ]
[         0 tests failed          ]
BUILD SUCCESSFUL in 7s

gradle --init-script tools/neoforge-mirror.init.gradle runGameTestServer --console=plain --no-configuration-cache --no-watch-fs
========= 2 GAME TESTS COMPLETE IN 1.139 s ======================
All 2 required tests passed :)
BUILD SUCCESSFUL in 17s
```

| 项目 | 值 |
|---|---|
| 文件 | `bountyharvest-2.4.0-neoforge-26.3.jar` |
| 大小 | 231,996 字节 |
| SHA-256 | `66872550B350377A81197DFA40D4EEA9B69D2E9E7E9FF9B95D2CEF220C2730B7` |
| jar 条目总数 / class 文件 | 355 / 45 |
| 模组贴图 | 66 张：65 张 16×16 + 1 张 18×18 的 MobEffect 图标 |
| 物品定义 / 方块状态 | 39 / 13 |
| 配方 / 解锁进度 / 自定义附魔 | 35 / 35 / 4 |
| 中英文语言键 | 各 96 个，键集合一致 |

`tools/validate_resources.py` 通过；最终输出：

```text
RESOURCE VALIDATION PASSED
  item definitions: 39
  blockstates: 13 (8 single-variant + 4 four-part kings + 1 Fruitful Land)
  textures: 66 (65 x 16x16 + 1 x 18x18 RGBA)
  recipes: 35
  recipe advancements: 35
  enchantments: 4
  lang keys: zh_cn=96, en_us=96 (identical sets)
```

新增的 `testSwordAndBowEffects` 断言：淀粉重击 III 对 10 点实际生命伤害回复 1.6 生命、无附魔剑不回血；甜根疾势在弓 III 时连续叠加 5 次后停在 4 层、时长为 160 tick、移动速度属性为基础值的 1.12 倍；通过 `NeoForge.EVENT_BUS` 发布 4 tick 的 `ArrowLooseEvent` 后 charge 变为 20（满弓）；弓 I 时最多 2 层。另验证自定义附魔注册、适用装备、35 个配方、甜根壁垒护盾和丰穗之触矿石掉落等旧断言仍全部通过。静态校验同时确认：`starch_strike`/`crimson_draw` 仍有 `minecraft:damage`，`crimson_draw` 已不再含 `minecraft:knockback`，中英文均有甜根疾势名称与图标。

本版未在图形客户端手动试玩；效果图标 HUD 显示、真实箭矢命中的客户端视觉与粒子只做了注册/静态校验。GameTest 直接调用吸血和叠层辅助方法，并发布 `ArrowLooseEvent` 验证已注册的监听器；没有构造真实近战/箭矢 `LivingDamageEvent.Post` 去覆盖来源判定分支。2.3.0 的变体外观、2.2.0 的丰穗之触/甜根壁垒与 2.1.0 的护符/手记逻辑均保持不变。

## 2.3.0

验证日期：2026-12-21（Asia/Shanghai）

| 项目 | 版本 |
|---|---|
| 操作系统 | Windows 11 x64 |
| Gradle | 9.2.1 |
| JDK（Gradle 与游戏） | Microsoft OpenJDK 25.0.5.1 LTS |
| Minecraft | 26.3 |
| NeoForge | 26.3.0.119 |
| 模组 | bountyharvest 2.3.0 |

本版以协作者上传的 **2.2.0** 为基线（保留其 16×16 材质、丰穗之触矿石掉作物、甜根壁垒周期护盾、丰穗手记与主模组旧测试），只改动三类变体植株的贴图/模型几何与果王粒子。

### 构建与测试

```text
gradle --init-script tools/neoforge-mirror.init.gradle build --console=plain --no-configuration-cache --no-watch-fs

> Task :runJUnit
[         7 tests successful      ]
[         0 tests failed          ]
BUILD SUCCESSFUL in 36s

gradle --init-script tools/neoforge-mirror.init.gradle runGameTestServer --console=plain --no-configuration-cache --no-watch-fs
========= 2 GAME TESTS COMPLETE IN 1.087 s ======================
All 2 required tests passed :)
BUILD SUCCESSFUL in 21s
```

| 项目 | 值 |
|---|---|
| 文件 | `bountyharvest-2.3.0-neoforge-26.3.jar` |
| 大小 | 226,478 字节 |
| SHA-256 | `242592D6F97EAA7982023680BD244C7EE53ECAAF2C0A92BE50C3BD7656CA40DC` |
| jar 条目总数 | 351 |
| class 文件 | 43 |
| 模组贴图 | 65 张，均为 16×16 RGBA PNG |
| 物品定义 / 方块状态 | 39 / 13 |
| 配方 / 解锁进度 / 自定义附魔 | 35 / 35 / 4 |
| 中英文语言键 | 各 95 个，键集合一致 |

从 jar 的 `META-INF/neoforge.mods.toml` 读出：`modId="bountyharvest"`、`version="2.3.0"`、`displayName="丰穗物语"`。GameTest 包含 2.2.0 新增的甜根壁垒护盾/丰穗之触矿石掉落断言，以及原 2.1.0 的护符、经验修补、丰穗手记和全部 35 个配方加载断言；2 项必需测试全部通过。

### 2.3.0 外观改动与校验

- `tools/generate_textures.py` 重新生成 26 个物品图标、12 个植株图标与 27 个方块纹理，保持协作者 2.2.0 的 16×16 像素风与调色板：
  - 奇异植株沿用异色主调（胡萝卜/小麦青色、土豆蓝色、甜菜根紫色）与薄荷绿叶片，保留紫色芽标；
  - 丰硕植株保持原色，额外叠一簇同色果实/麦穗，并使用满 16×16 的物品图标；
  - 果王的四格分别使用原色 / 金色 / 异色调、绿叶 / 薄荷叶、彩色浆果或麦穗、金冠嵌色宝石与手绘星芒；`king_clusters.png` 等预览已重新生成并人工查看。
- `tools/generate_assets.py` 的放大交叉模型：奇异仍继承原版 `minecraft:block/crop`；丰硕交叉模型放大 **1.14×**；果王四部分模型放大 **1.28×**。`tools/validate_resources.py` 对这两个型号的完整 `elements` 几何、坐标和贴图引用逐字段校验通过。模型放大是纯视觉，不改变碰撞、占格与收获机制。
- `KingPlantBlock.animateTick` 已加入原版客户端粒子调用：每格每 tick 有 16% 概率生成 `END_ROD`、`HAPPY_VILLAGER` 或 `WITCH` 粒子，补充贴图上的手绘闪光点。此项属于客户端渲染路径，**没有在图形客户端中实际截图或手动试玩**；服务端 GameTest 与静态资源校验不能验证粒子的屏幕显示效果。
- 运行 `tools/validate_resources.py`：通过；39 个物品定义、13 个方块状态、65 个 16×16 RGBA 纹理、35 个配方/进度、4 个自定义附魔、中英各 95 个语言键。
- 额外保留了 2.2.0 的正向改动：丰穗之触在 `BlockDropsEvent` 中以 5%/10%/15% 额外掉落普通作物且精准采集无效；甜根壁垒在每 600 tick 的玩家 tick 检查中按装备件数提供吸收护盾。相应断言随 GameTest 通过。

本版未修复/未验证：没有图形客户端手动试玩；没有对 16×16 贴图/放大模型/粒子在真实客户端的最终观感做屏幕级验证。精确的历史 2.2.0 和 2.1.0 记录见下。

## 2.2.0 历史记录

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
