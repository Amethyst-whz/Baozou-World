# 项目交接

## 2026-11-30 · 已核对安装包来源

- 决定以《暴走英雄坛》4.0.3 的本机 APK 为唯一来源。将非地图图片作为后续图标绘制和 NPC 捏脸参考，导出目录独立于模组源码和发布包。
- 验证了上次对话中的 APK 路径，文件仍在 `D:\下载\2026102015372736_com.maple.madherogo.wdj.apk`。上次已在该 APK 验证地图资源能读取，本轮重点是武器装备图、NPC 图和其他可用原图。
- 下一步按 Cocos 资源包索引核对图片类别。子智能体负责 NPC 方向，主线程负责物品与其他图片，并合并导出、验证产物。

## 2026-11-30 · 已核对图片索引与封装

- 物品图集逻辑名为 `item/icon_item`。原图在 `assets/assets/delegateBundle/native/b7/b75598b9-e860-42ec-a8ff-b9313addb3f7.png`，图集索引则在 `assets/assets/item/import/ba/ba72e4f0-1ead-4da8-aa66-e8eaf5ca62ae.json`。物品表包含物品 ID、图标键、装备部位和武器类型。
- 子智能体核对了 1,320 个 `colorRes/npcs` 单图逻辑名、359 个 `singlebattle/npcs` 战斗贴图逻辑名，以及时装和纸娃娃部件。两边样本确认 PNG 文件的标准签名和 IEND 被置零，尺寸和中间数据仍在。
- 下一步在工作区的 `references/madherogo-4.0.3` 导出并验证可打开的原图、物品单图、来源索引和预览。模组资源目录保持独立。

## 2026-11-30 · 非地图美术参考已导出并验收

- 产物在仓库同级的 `../references/madherogo-4.0.3/`。从 `README.txt` 或 `00-previews/` 开始浏览。原 APK 的 SHA-256、分组数量和透明文件清单见 `summary.json`。
- 已验收 6,255 张 PNG。逐张复核了解码、尺寸及 SHA-256，并核对三个映射表的文件路径。导出范围内无跳过项，保留了包内 31 张全透明图。
- 物品图集拆出 448 张单图，另拆出 567 张服装、头饰和坐骑缩略图。`equipment-reference-mapping.csv` 提供 885 条装备的简中名称、图标与可关联的外观。267 条武器记录中只有 14 条指定了包内背包图标，236 条至少匹配到一张装备外观或战斗贴图，共用外观按原配置保留。
- NPC 分组有 1,320 张静态图和 359 张战斗贴图。已抽看完整 Q 版人物、怪物和交互物，战斗贴图主要供脸、头发和表情参考。`npc-image-mapping.csv` 可按简中名称、NPC ID、头像 ID 或模型 ID 查图。
- 后续像素图标可从装备索引和武器外观预览选图。捏 NPC 可先按中文名定位静态图，再查 `03-character-parts/` 的脸、发型和衣服。像素化及模组内替换属于下一阶段。

## 2026-11-30 · 已定位剧情数据与分支证据

- 在同一 APK 的 `startres` 资源包中确认了 `tasknew`、`dialog`、`StoryChapter`、`StoryEnding`、`circle_branch`、`circle_story` 等表。任务表有 4,842 条记录、4,840 个唯一任务 ID。对话表有 11,054 条记录，其中 446 条含可选项。
- 子智能体独立核对了开篇 `100060 → 100070 / 100080 → 100090` 等选择和汇合，主线程交叉核对了对话选项、NPC、地图、章节及结局索引。重复 ID、任务状态码和条件尾标记按源数据保留。
- 下一步把静态任务依赖、提示指路、清除任务、剧情章节、结局、地图事件和可定位的对话选项写入独立资料目录。对每种引用记录是否能在 APK 内解析，并单列尚无运行证据的规则。

## 2026-11-30 · 剧情静态索引已导出并验收

- 产物在 `../references/madherogo-4.0.3-story/`，从 `README.txt` 开始。`tasks.csv` 和 `task-chains.csv` 覆盖 4,842 条任务记录、4,840 个唯一任务 ID、265 条任务链。两组重复 ID 保留了不同的源记录键。
- 已输出 6,613 个条件、8,415 条关系和 654 个候选分叉点。区分状态前置、完成提示和清除关系。已核对所有输出表的行数与引用键，并验收甄建、老婆婆、慕容嫣、官兵四条示例分支和汇合。
- 已核对 11,054 段对话、2,213 条任务地图事件，以及主线、古墓、陈王府三条配置线路、七个章节和六个结局。结局的 `originid` 对应出身表，六个主要触发 ID 尚未在任务表或对话表找到。其中 `502080` 能定位到 NPC 动作表。
- 如需继续追到每条路线的实际可达性，接手时优先验证 `Pre-Require` 剩余条件码、组标记及六个结局触发 ID，再检查 `task-dialogue-links.csv` 中 142 个未定位的引用。需要客户端逻辑或可运行版本提供更多证据。

## 2026-11-30 · 已核对物品名称与装备分类

- 同一 APK 的 `configs/item` 有 6,525 条记录，物品 ID 全部唯一。名称字段以语言键关联简中词条，保留同名的不同物品 ID。
- 子智能体按装备槽和武器类型确认六系，暗器在主物品表内。主线程复核了 `Type=21` 另有 30 件武器、3 件衣服，补足上一轮只收录 `Type=1` 的图片配对表的范围。
- 下一步在 `../references/madherogo-4.0.3-items/` 导出物品、武器、其他装备、时装与武器外观名称，并核对可用的本地图片引用。

## 2026-11-30 · 物品名称索引已导出并验收

- 产物在 `../references/madherogo-4.0.3-items/`，从 `README.txt` 开始。`all-items.csv` 收录 6,525 项，其中 6,352 项有简中名。已逐条核对 ID、名称和原始类型码，并验收 1,945 个不同的图片路径。
- `weapons.csv` 收录 297 件六系武器，包含暗器 50 件。`equipment.csv` 收录 336 件其他战斗装备，`fashion.csv` 收录 285 件时装。另有武器皮肤、套装和玩法物品独立表。保留了上轮图片配对表未纳入的 33 条 `Type=21` 装备。
- 武器的三条无名记录是刀系 `10676`、`10677`、`10678`，保留语言键和原始 ID。武器外观表 54 条中，25 条有自身的简中名，29 条用关联物品名作标签并标注来源。
- 后续如需给模组选装备或画图标，可按名称和分类筛选 `weapons.csv`、`equipment.csv`，再沿图标或外观文件列查图。遇到同名记录时用物品 ID 核对。

## 2026-11-30 · 已复核普通装备外观引用

- 复查后采用物品表的 `equip`、`equip1` 和 `weaponFightSkin` 追踪配置指定的外观。上轮按同号提取的路径仅可作参考，`fashion` 资源包同时收录普通装备穿戴图和时装。
- 子智能体核实普通衣服和头饰有可定位的穿戴图。护腕、鞋、项链饰品和戒指的 `equip`、`equip1` 均为 0。主线程核实铁剑、匕首等基础武器会共用持握外观，部分战斗贴图则有单独编号。
- 下一步输出逐件对照及标中文名的预览，只收战斗装备，逐项注明共用模型、套装图标或尚无对应图。

## 2026-11-30 · 战斗装备外观对照已验收

- 产物在 `../references/madherogo-4.0.3-equipment-appearance/`。`equipment-appearance.csv` 按物品 ID 查图，`appearance-models.csv` 按外观 ID 反查共用装备。四张预览覆盖武器穿戴、衣服、头饰和武器战斗贴图示例。
- 验收 633 条装备记录、550 张源图引用和 4 张预览。266 件武器找到穿戴外观或战斗贴图，57 件衣服找到 40 种穿戴图，58 件头饰找到 42 种穿戴图。普通防具的背包图是套装合照或礼盒，护腕、鞋、项链饰品和戒指没有定位到单件图。
- 后续画图标时，可先挑有单图或战斗贴图的武器。对共用外观按物品 ID 检查款式。捏 NPC 可用衣服和头饰的穿戴图作为参考。

## 2026-11-30 · 已核对模组与原包的装备差集

- 将本轮“时装”按“实装”理解。子智能体核对现有注册与原包分类，模组已有 187 件目录装备和 15 件单独注册装备，原包的 633 条战斗装备为这次补录范围。
- 复用同部位、同武器系且中文名称相同的已有注册。原包同名变体仍按各自 ID 保留。外观使用模组内的同类临时模型。
- 下一步将差集接入现有装备目录，并验证创造栏、物品模型、装备标签及 Accessories 联动。

## 2026-11-30 · 装备差集已接入注册

- 633 条源记录中复用了 45 个现有注册 ID，其中 36 条同部位且同简中名，9 条由同部位及可复核的英文名称确认。补录 588 件，新物品 ID 为 `baozou_world:equipment_<原编号>`，已写入 `src/main/resources/dev/jianghu/additional_equipment.tsv`。
- 构建按装备类型生成原有模型的引用与槽位标签，继续使用当前武器、防具、饰品玩法，新增品级暂按源表装备等级 50 和 100 分档。逐项对应表见 `../references/madherogo-4.0.3-items/mod-equipment-coverage.csv`。
- 下一步核对打包资源，并用 GameTest 验证创造栏与 Accessories 实际穿戴。

## 2026-11-30 · 装备注册与临时模型已验收

- 测试包为 `build/libs/baozou_world-0.8.2.jar`，使用构建参数 `-Pmod_version=0.8.2` 生成，以便与本机 PCL 正在用的 0.8.1 区分。目录包含 588 件新增装备，合计已有 790 件装备注册。
- 逐项核对 633 条源记录到模组物品 ID 的映射。打包验证覆盖 588 个中英文名称、588 个同类临时模型引用和 8 个装备标签。启用 Accessories 的 9 项 GameTest 均通过，覆盖创造栏、暗器耐久和饰品槽。
- 可从创造栏「暴走世界」查找或按对应表使用 `/give`。后续正式贴图可针对单个新物品 ID 替换模型，品级与正式获取方式留作后续平衡。

## 2026-11-30 · 已完成装备图标试产方案

- 主线程核对了 12 件试产装备的原物品与模组注册 ID，子智能体独立核对了参考强度和批量流程。首批覆盖六类武器和六个部位，包括 4 件参考较明确、3 件原包共用外观和 5 件未定位单件图的装备。
- 方案在 `../references/madherogo-4.0.3-equipment-appearance/icon-production-plan.txt`。记录了首批清单、原创轮廓与风格参考的制作方法、提示词、像素化及验收门槛。未开始生成图像或修改物品模型。
- 下一步先做有依据的四件，选出通过 16×16 实际尺寸验证的原创样图作风格参考，再补齐同批的共用外观与无图装备。试产通过后扩展形制模板，用独立资源包验证游戏内图标。

## 2026-11-30 · 首批四件图标原稿已生成

- 已生成杀猪刀、小飞刀、锁子甲、草帽的原创透明底像素风原稿。四件统一为左上光、深色轮廓与灰铁、木色、草色为主的色板。
- 下一步保留原稿并导出 16×16 版本，检查实际尺寸轮廓和透明度，打包成 Minecraft 1.21.1 试用资源包。

## 2026-11-30 · 四件装备像素图标已导出

- 产物在 `../references/madherogo-4.0.3-equipment-appearance/icon-pilot-01/`。`originals/` 保存内置 imagegen 原稿，`prompts.txt` 保存完整提示词，`inventory-preview.png` 展示浅深底效果。
- 杀猪刀、小飞刀、锁子甲和草帽均已导出 16×16 透明 PNG。杀猪刀保留宽刃，小飞刀使用更小的有效尺寸。已核对四个模型、图标路径和资源包根目录，并与模组 0.8.2 中的注册模型交叉比对。
- `baozou-equipment-icons-pilot-01.zip` 可在 Minecraft 1.21.1 的资源包菜单中加载。下一步在客户端检查库存和手持样式，确定风格后再处理其余八件试产装备。

## 2026-11-30 · 四件图标改用按格像素化流程

- 出图输入沿用首批四张原创透明底原稿。子智能体负责紧裁正方形、按网格聚合前景、限定色板、清理半透明像素和加深色描边。
- 第二版放在 `../references/madherogo-4.0.3-equipment-appearance/icon-pilot-02/`。下一步复核 16×16、32×32 的实际色数、透明度、边距与轮廓，并做同一底图的前后对照。

## 2026-11-30 · 四件图标的算法像素化已验收

- `icon-pilot-02/` 保存同底图的对照图 `comparison.png`、两套 PNG 和两个试用资源包。`pixelize.py` 能重复执行紧裁、按格采样、限色、透明边清理和深色描边，`metrics.json` 保存验收值。
- 8 张 PNG 均核对了尺寸、色数和透明度。16×16 每件 9 色，32×32 每件 11–13 色。Alpha 只有 0 和 255，主体最长边为 14 或 30 像素，四个边界均保留透明像素。已抽看三排对照，锁子甲在 32×32 保留了更多织环信息。
- 两个 ZIP 均验证了模型及贴图路径，可选其一在 Minecraft 1.21.1 中预览四件物品。下一步是客户端试装，核对背包和手持效果。

## 2026-11-30 · 杀猪刀原贴图单件转换已验收

- 本次直接使用物品 `1106` 对应的 `wuqi_21.png`，子智能体按透明裁切、按格采样、限色、二值透明和深色描边导出两张 PNG。母图 SHA-256 已复核。
- 产物在 `../references/madherogo-4.0.3-equipment-appearance/cleaver-source-pixel/`。`cleaver-16.png` 使用 9 色，`cleaver-32.png` 使用 11 色。`comparison.png` 并排展示原贴图与两种尺寸。32×32 保留木柄内侧和银色弧刃细节。
- 下一步等用户查看这个单件效果后，再决定对其他装备采用哪种尺寸。

## 2026-11-30 · 杀猪刀专用贴图已构建

- 使用用户确认的 32×32 杀猪刀贴图，登记在模组 `assets/baozou_world/textures/item/equipment_1106.png`。构建会优先引用各物品自己的贴图，沿用现有的手持模型。
- `build/libs/baozou_world-0.8.2.jar` 构建通过，包内 `equipment_1106` 的贴图 SHA-256 与确认稿一致。已同时抽查 `equipment_1102` 的同类模型引用。
- 下一步将通过核对的 JAR 装入 PCL 的 `test` 实例，备份 0.8.1 并复核已安装文件。

## 2026-11-30 · 杀猪刀贴图已安装到 PCL

- PCL 的 `test` 实例已安装 `D:\PCL\.minecraft\versions\test\mods\baozou_world-0.8.2.jar`。已核对构建包和安装包 SHA-256 一致，0.8.1 备份为同目录的 `baozou_world-0.8.1.jar.disabled`。
- 打开该实例可用 `/give @s baozou_world:equipment_1106` 查看背包图和手持效果。安装和资源引用已验证，客户端视觉检查留待开游戏时确认。

## 2026-11-30 · 杀猪刀手持方向已修正

- 用户截图确认通用手持模型把杀猪刀显示成柄在上、刃在下。为 `equipment_1106` 增加了独立物品模型，单独调整第一、第三人称左右手的旋转和握点位置。
- 构建通过。按 Minecraft 的模型变换校验了四种姿势，刀刃均高于握点，握点对齐原版手持参照。包内背包贴图与旧版一致，所有其他物品模型一致。
- 下一步替换 PCL `test` 实例的 0.8.2，并保留手持修正前的 JAR 备份。

## 2026-11-30 · 杀猪刀手持修正版已安装

- 已替换 PCL `test` 的 `baozou_world-0.8.2.jar`，安装包与构建包的 SHA-256 相同。修正前的安装包备份为 `baozou_world-0.8.2.jar.before-cleaver-pose.disabled`。
- 下一步重新进入客户端，检查第一人称、第三人称和副手的实际握持画面。此前的验收覆盖包内模型、四种变换和贴图哈希。

## 2026-11-30 · 武器挖掘和像素化规则已接入

- Minecraft 1.21.1 的 `SwordItem.canAttackBlock` 在创造模式返回 `false`。现有剑、刀、拳、棍、鞭改用共用 `MeleeWeaponItem`，覆盖方块攻击检查，沿用原剑类的战斗和工具属性。暗器继续沿用独立 `ConcealedWeaponItem`，保持投射逻辑与默认方块交互。
- 杀猪刀换为已验收的 16×16，按新图的柄芯重算四个手持握点。新增 GameTest 覆盖六类武器的方块交互。
- 已安装个人 skill `minecraft-equipment-pixel-art`，保留游戏原贴图、透明正方形、按格限色、二值 Alpha 和深色描边流程。Blockbench 配 GeckoLib 或原生 HumanoidModel 的穿戴方案已记入 skill，盔甲资源留在后续任务。
- 子智能体并行迁移 Curios。下一步统一编译，验证无 Curios 和有 Curios 的运行入口、装备槽及挖掘回归。

## 2026-11-30 · Curios 迁移及 0.8.3 已通过回归

- 子智能体完成了 `ring`、`bracelet`、`charm` 槽配置与饰品属性迁移。Curios 为可选依赖，Integrated UI 1.2.0 可连接其后端。两个同款戒指可分别叠加和卸下。
- 0.8.3 构建通过。有 Curios 9.5.1 和 Integrated UI、无 Curios 两轮各 10 项 GameTest 全部通过。首次投射用例未命中，改为基于实际测试位置和目标包围盒瞄准后，两轮均通过。
- 已核对 JAR 内 16×16 杀猪刀贴图与用户指定稿一致。旧测试世界只读核对未发现存放在 Accessories 槽内的物品。下一步先备份整个 PCL 测试世界，再安装 0.8.3 与 Curios 9.5.1。

## 2026-11-30 · 0.8.3 已安装到 PCL 测试实例

- `D:\PCL\.minecraft\versions\test\mods` 已启用暴走世界 0.8.3、Curios 9.5.1 和 Integrated UI 1.2.0。两个新安装 JAR 的 SHA-256 与已验证文件一致。
- 原世界完整备份为 `D:\PCL\.minecraft\versions\test\.baozou-backups\0.8.3-curios\world-before-curios.zip`。同目录保留旧模组、Accessories 和 oωo。世界文件未由安装脚本改写。
- 下次打开 `test`，用 `/give @s baozou_world:equipment_1106` 查看 16×16 背包图、双手握持和创造挖掘。饰品在 Curios 的戒指、手镯与护符槽检查。上述服务端回归已过，客户端视觉仍待确认。

## 2026-11-30 · GitHub 和 Gitee 晚间检查已设置

- Codex 自动化 `github-gitee` 每天北京时间 23:00 检查本地 `jianghu/main` 的已完成项目改动，目标为 `Amethyst-whz/Baozou-World` 和 `amethyst_whz/baozou-world` 两个项目的 `main`。
- 当天已确认两边收到更新时，保留后续改动到下次检查。当天只成功一边时，向另一边补推同一 SHA。通过远端分支复核结果，凭据使用本机已配置的 Git 认证。

## 2026-12-01 · 武侠建筑工具与首栋参考已确认

- 工程目标为 Minecraft Java 1.21.1。源码 NeoForge 21.1.267，PCL `test` 为 21.1.268。由本机原版客户端 `version.json` 验证 DataVersion 3955、数据包格式 48。已复用 Java 21.0.10、Python 3.12.16、NumPy 2.3.5、Pillow 13.0.0 和 Mojang 1.21.1 服务端。PyPI `nbtlib` 2.0.4 已下载到 `worldbuilding/.tools/` 并验证导入，wheel SHA-256 为 `38d571fbf2f7ebd640639461b47fc79919a8ea8e74633ffcc8aa6b2acfc9c889`。
- 试作按 L0 维度、L1 地貌区域及其聚落总图、L2 单栋或单项人工构筑物、L3 室内与构件细化推进。L2 每栋单验，齐备后按道路、标高、坡向和地块拼接。首栋选平安镇中心西北侧、门向街道的杂货铺。已核对 `../references/original-maps-2026-12-01/maps/1008.png`、`maps/1009.png` 和双向入口 (520,440) / (360,920)，坐标为两张源图的像素。历史参考取南宋市井至元代民居，原版方块原创建模。
- 下一步以 `worldbuilding/` 的 Python 生成器输出独立的原版 1.21.1 数据包和建筑审看图，先完成结构与实机装载验证，再交用户验收。待签收后沉淀为可复用小技能。第三方蓝图和建筑方块进入后续备选时再核对许可与用户决定。

## 2026-12-01 · 全量地图交付与维度规划启动

- 以上轮已验证的 1222 份布局和原 APK 为输入。地图绘制、地域归属和 Axiom 加载器核对分别进行。
- 交付目录 `../references/world-atlas-2026-12-01/`。导航从迷失的世界展开，工程流程从单栋验收开始，再拼建筑群；原作出入口与规划关系分别标注。

## 2026-12-02 · 全量地图首轮渲染与地形总图

- 用户已明确暂缓 Axiom，只交付地图。原 PCL 实例及存档无需改动。
- 已生成 1222 张按布局独立渲染的 PNG。原始 maps 包和解码布局各自通过 ZIP 校验；首轮 24 张复核与上次交付逐像素一致。
- `../references/world-atlas-2026-12-01/terrain.html` 按世界地图的实际可见格标出地貌图标、湖潭、道路及 28 个出口。`tiles.zip` 收录 3388 份按逻辑路径匹配的图像。`GUIDE.md` 说明 L0–L3 与平安镇杂货铺单栋交付。
- 下一步核查缺图、整合地区与建筑归属，逐条检查导览及最终压缩包。

## 2026-12-02 · 地图册与全量包最终验收

- 已交付 `../references/迷失的世界-全地图与布局.zip`，763967142 字节，SHA-256 `D7A31DEC72EAFF4A299363035F010FE346EAB82ABE836EF0AC0802EADCB06EF9`。全包 1235 项通过 CRC 检验，含 1222 张图、原始 maps 资源、解码布局、瓦片索引与素材、分层地图册、地貌图和单栋交付指南。
- 1222 对原始 MBIN / JSON 逐一解码比较相等。752 个地点、62 个浏览分组；62 条父关系有原表 belong，76 条以同区出口推断并标明，186 处地域待考。图像中 750 张彩色/新版完整，2303 缺甲板、40055 缺五处木桶；470 份灰版使用原布局转灰，467 张有缺块。逐图标明状态。
- 离线 Edge 验证真数据：世界→平安镇中心→杂货铺、室内图宽 720、返回出口中心 (360,920) 及门派别名“少林”检索。项目入口 `../references/world-atlas-2026-12-01/index.html`；`terrain.html` 和 `guide.html` 用于区域规划和单栋验收。
- 用户已暂缓 Axiom，本轮仅交付地图。后续从已选 L2 杂货铺进行单栋检查，再按街区验收结果拼建筑群。

## 2026-12-02 · 武侠建筑工作流技能已安装

- 先完成项目通用技能 `$wuxia-worldbuilding`。源码为 `worldbuilding/skills/wuxia-worldbuilding/SKILL.md`，已安装到 `C:/Users/yibo/.codex/skills/wuxia-worldbuilding/SKILL.md`。两份 SHA-256 一致，已核对头信息、目录名和四个项目引用。
- 技能记录分级、原地图和历史资料用法、Python/NBT 建造接口、验收与拼接。杂货铺作为原型案例，建筑技法条目等用户签收后归档。
- 下一步从平安镇续作，先验收杂货铺构建，再核查客栈与本街面的关系。

## 2026-12-02 · 平安镇北街起步，杂货铺过引擎验收

- 首栋杂货铺独立交付在 `worldbuilding/dist/`。包络 X×Y×Z 为 24×14×21，1541 个方块位置，28 种原版状态。生成两次，NBT、数据包、预览与清单均逐字节一致。数据包 SHA-256 `3bf80d870f2d4280446947bded2bfdcde35c4f6461d32952c3faf64a8aea4a63`，NBT SHA-256 `87d3b0b411ab8745f2bfa10cb959017092075fb920b212569e7d03084a6be58f`。
- 用 Mojang 1.21.1 JAR 在内存测试关卡实际读取与放置模板，1541 格全部落位，16 格栅栏按邻接更新连接。已检查台阶、南门到双柜台的通行与图纸三视图。客户端肉眼检查及用户签收待完成。
- `worldbuilding/PINGAN.md` 记录北街原图坐标、北郊岔路和下一栋客栈的室内约束。确定首组按杂货铺、客栈、仓库推进。Minecraft 地块坐标和街面标高等到组合阶段确定，下一栋保留原图四桌、北柜台与南入口通道。

## 2026-12-02 · 平安镇杂货铺待用户签收

- 为有整片瓦顶的大厅补四盏原版悬灯，均挂在横贯前后的承重梁下并保持通道净空。最终版 1545 格、29 个状态，包络仍为 24×14×21。两次生成四份交付文件逐字节一致。
- 原版 1.21.1 引擎重验最终文件，直接从 ZIP 识别格式 48 和 `jianghu_builds:pingan_general_store`，内存关卡放置 1545 格，无方块丢失或变空气。邻接重算调整 16 格栅栏。日志为 `worldbuilding/.verify/server/pingan-engine-verification.log`。最终 ZIP SHA-256 `6b4409befc3795f45344a2c5542aad8478c595307858de33618480af99daad68`，NBT SHA-256 `ac5cbfe89a46242b5bb7e2bfd1cb2e269e0b6a7765f8ee7ff5140b76881d4bc9`。
- 当前验收件为 `worldbuilding/dist/review.png` 与 `worldbuilding/dist/pingan_general_store-datapack.zip`，导入与放置命令见 `worldbuilding/README.md`。等待用户客户端走查和签收，再归档这栋的复用技法。`worldbuilding/PINGAN.md` 已备好悦来客栈的入口、临街特征、四桌和北柜台约束，接着建这栋，最后做仓库并拼北街。

## 2026-12-02 · 已确定 test 超平坦验收与结构方块出口

- 用户将在 PCL `test` 中新建专用超平坦创造存档。所有单栋先在此进游戏验收，签收后用结构方块保存，建筑群齐备后再拼入 `jianghu:central_plains`。`worldbuilding/README.md` 与已安装的 `$wuxia-worldbuilding` 已同步，技能源码和安装件 SHA-256 一致。
- 检查 `D:/PCL/.minecraft/versions/test/saves/`，现有 `新的世界` 的 `level.dat` 显示主世界生成器为 `minecraft:noise`，验收用超平坦尚未出现。等待用户新建后，将杂货铺候选数据包放进该存档的 `datapacks/`，标记原点并做客户端验收。
- 杂货铺结构方块保存名拟为 `jianghu_builds:accepted/pingan_general_store`。结构方块在原点西一格，偏移 `1 0 0`，尺寸 `24 14 21`。签收后核读 `generated/jianghu_builds/structures/accepted/pingan_general_store.nbt`，记录实际选区和哈希，再用于 L1 建筑群装配。

## 2026-12-02 · 已修复 test 的 JEI 启动冲突

- 原启动日志确认 Integrated UI 1.2.0 要求 JEI `[19.51.0,)`，已装 19.39.0.369。子智能体将 `D:/PCL/.minecraft/versions/test/mods/` 的 JEI 更新为对应 Minecraft 1.21.1 / NeoForge 的官方 19.51.0.418。官方 Modrinth SHA-512 已核对，实装 SHA-256 为 `8BC3936D869E4040A5649C58B7E8BE1C78C82A245C0DC07BDD68AB49121A222C`。
- 旧包备份在 `D:/PCL/.minecraft/versions/test/.baozou-backups/jei-19.51.0.418-integrated-ui/`，其余模组及存档未改。下载副本为 `../references/map-dev-mods/staging/jei-1.21.1-neoforge-19.51.0.418.jar`。
- 同一组实装模组在隔离客户端用 NeoForge 21.1.268 启动，JEI 与 Integrated UI 均进入资源加载，画面已到可见「Singleplayer」的主菜单，随后退出。日志为 `worldbuilding/.verify/jei-client-smoke/logs/latest.log`。下一步由用户从 PCL `test` 创建超平坦创造验收存档。

## 2026-12-02 · 杂货铺已放入 map 超平坦验收存档

- 用户已创建 PCL `test` 的 `map`。读回 `level.dat` 确认主世界为 `minecraft:flat`、创造模式及允许命令。已将最终版数据包复制到 `D:/PCL/.minecraft/versions/test/saves/map/datapacks/`，复制前后哈希一致，世界载入后已启用。
- 在原有 24×14×21 范围为空气、下方为草方块的场地成功放置。结构原点 `(32,-60,-32)`，朝南，入口 `(44,-58,-16)`，玩家验收视点 `(44.5,-60,-3.5)` 朝北。实际客户端查看街侧正面后保存退出，读回区块，1545 格方块 ID 全部匹配，2 格云杉栅栏的连接属性发生邻接更新。
- 等用户在 `map` 走查并签收。结构方块预留坐标 `(31,-60,-32)`，相对偏移 `1 0 0`、尺寸 `24 14 21`。签收后按 `worldbuilding/README.md` 导出并验证，再推进悦来客栈。

## 2026-12-02 · 平安镇杂货铺签收版已保存

- 用户签收的是 `test/map` 内缩小后继续手改的杂货铺，原点 `(64,-60,-32)`，尺寸 `18×13×19`。最终从已保存存档捕获 896 个方块、3550 个空气位置、30 个方块实体，以及一件装 `baozou_world:equipment_1024` 的物品展示框。保留入口左侧陶器桌、屋檐的 17 块竹悬挂告示牌和其它手改。
- 离线生成结构方块可用的 `jianghu_builds:accepted/pingan_general_store`，Minecraft 1.21.1 引擎读取并回写校验通过。存档副本为 `D:/PCL/.minecraft/versions/test/saves/map/generated/jianghu_builds/structures/accepted/pingan_general_store.nbt`，归档在 `worldbuilding/accepted/pingan_general_store.nbt`，SHA-256 `A5343B608BAADECD1F5F1542730E7E7B85B8E7E8D45D1F469A2177FAD1CAFB27`，拼接锚点见同名 JSON。未启动客户端。加载签收版时勾选包括实体，并使用安装了暴走世界的环境。
- 已把小铺技法和「交付时由用户自行打开客户端、存档和文件」写进工作流技能并同步已安装副本。下一栋是悦来客栈。三栋签收后再拼北街。

## 2026-12-02 · 平安镇西开工，锁定主角家参考

- 用户改为先建设平安镇西，当前从主角家开始，平安镇中心客栈排在后续。已确认红框建筑对应 1003→1004，外图入口 (520,1080)，内图返回 (360,920)，室内出生点 (360,600)。西南老婆婆家、宅北折向东面的溪沟、南路木桥 (760,1400) 已记录于 `worldbuilding/PINGAN.md`，本轮只交主角家单体。

## 2026-12-02 · 主角家数据包已部署，待进游戏验收

- `worldbuilding/pingan_home.py` 生成南向一间茅屋，低石脚、双坡茅顶、木柱浅墙、北面双窗、床箱桶及花盆。`python generate.py --home` 产物位于 `worldbuilding/dist-home/`。结构 15×8×13，共 389 格、26 状态，四份产物复跑逐字节一致。
- Mojang 1.21.1 引擎直接从格式 48 的 ZIP 加载 `jianghu_builds:pingan_player_home` 并在内存关卡试放 389 格，无格丢失或变空气，6 格窗栅栏邻接状态更新。核查半格踏步、开启南门、室中两格净空及储物布置。引擎日志 `worldbuilding/.verify/server/pingan-home-verification.log`。
- 已安装到 `D:/PCL/.minecraft/versions/test/saves/map/datapacks/pingan_player_home-datapack.zip`，SHA-256 `11B476AC350FA742B2B449DB8B94364F6DBE6100FDE9CB0F06950F6EC99B7EB6`。实际区块预检 4250 格空气和对应 425 格草方块，原点 `(32,-60,32)`。由用户自行打开 `test/map` 放置并验收，观景坐标 `(40.5,-60,55.5)`，命令见 `worldbuilding/PINGAN.md`。签收后再保存结构和记录茅屋技法。

## 2026-12-02 · 主角家中部收窄两格，保留用户手改

- 对 `test/map` 原点 `(32,-60,32)` 的最新存档核对，保留移动后的棕床、云杉隔挡、两块打蜡墙牌、两盏灯、原有收纳与 `baozou_world:arrival_terminal[facing=south]`。从中轴两边各去一列（原局部 X=7、9），保留南门轴与两侧木柱。尺寸 15×8×13 改为 13×8×13。
- 生成入口 `python generate.py --home-narrow`，手改输入在 `worldbuilding/home_player_edits.json`，产物 `worldbuilding/dist-home-narrow/`。逐格对照存档验证 353 个方块、37 种状态及 9 个方块实体内容；确认投胎机状态由已安装的暴走世界 0.8.11 提供。已核对旧屋以东新场地 4160 格空气及 416 格草地。
- 新数据包已复制到 `test/map/datapacks/`，SHA-256 `B417F04B933B5E3F9066CBE50BB3382A46D9F25FD40D4EBB474FB4342BF28BC4`。用户自行打开，放置 `jianghu_builds:pingan_player_home_narrow` 于 `(56,-60,32)`，朝南。原版手改房屋留在原处。下一步待客户端验收后保存签收结构。

## 2026-12-02 · 主角家最终手改版已签收

- 从 `test/map` 的 `(56,-60,32)` 保存 13×8×13 选区。已读回相思木门两半、左移红旗、右窗两块云杉活板门、室内棕床、挂牌和模组投胎机。归档含 355 个非空气方块、997 格空气和 9 个方块实体。
- 结构名 `jianghu_builds:accepted/pingan_player_home`，归档 `worldbuilding/accepted/pingan_player_home.nbt`，坐标和 SHA 在同名 JSON。`test/map/generated/jianghu_builds/structures/accepted/` 副本与归档 SHA-256 一致（`695BF6F585388C2A4CBF997FE33DF88BBF6BA94BA7D86330D71EF280FE543EAC`）。离线读写，没有打开客户端。复用需要暴走世界方块注册。
- 接着做平安镇西、主角家西南侧的老婆婆家，用户确认正屋后方是鸡舍。

## 2026-12-02 · 老婆婆家与后院鸡舍待验收

- 原图 1003 的老婆婆家门点 `(200,1240)`，1005 室内返镇出口 `(360,920)`。按用户确认将正屋后偏东的低屋做成鸡舍。正屋南面茅草山墙、低石脚、北双窗，布置床、箱与木桶。鸡舍含草窝、低栖架、接水槽的独立围栏和栅门。井、道路与溪岸留给街区拼装。
- 生成 `python generate.py --granny`，产物 `worldbuilding/dist-granny/`，18×8×20、541 格、37 状态。四份产物复跑完全相同，Minecraft 1.21.1 原版引擎从 ZIP 加载并在内存关卡试放 541 格无损，26 格邻接状态更新。验证住屋入口、鸡舍门、围栏接地及围栏内两格净空，日志 `worldbuilding/.verify/server/pingan-granny-verification.log`。
- 数据包已部署到 `test/map/datapacks/`，SHA-256 `2C0F16007C377F66460BCDA34AAF9D438EC413025CE6962B00BD530E1B2BD4C5`。已核对原点 `(8,-60,56)` 附近 6720 格空气和 672 格草地。用户自行打开 `test/map` 并执行 `/place template jianghu_builds:pingan_granny_home 8 -60 56` 后验收，正面观察点 `(15.5,-60,85.5)`，入口坐标与来源见 `worldbuilding/PINGAN.md`。
- 主角家落成技法已补入 `$wuxia-worldbuilding`，同步安装副本。下一步等用户签收老婆婆家和鸡舍，再保存手改结构与锚点。

## 2026-12-02 · 老婆婆家移除大梁，鸡舍降至草地

- 正屋移除室内横跨一间的整格大梁，复核保留用户已摆的两套红床、织布机、烟熏炉、三盏靠墙吊灯与开启的正门。鸡舍连同鸡栏、草窝、栖架、水槽整体降低一格，取消 67 格砂土垫层，保留原地面和手改的朝北鸡舍门。
- `python generate.py --granny` 现输出 `worldbuilding/dist-granny-low/`，ID `jianghu_builds:pingan_granny_home_low_coop`。复跑四份产物一致，逐格确认鸡舍附件低一层、床灯与已存档手改一致。Minecraft 1.21.1 引擎从 ZIP 加载并试放 473 格、39 种状态，无格丢失。日志 `worldbuilding/.verify/server/pingan-granny-low-verification.log`。
- 数据包已写入 `test/map/datapacks/`，SHA-256 `B7204449711B1267356528CD4F04BB533B02BC90F94BA26500718620D1BDCA71`。候选原点 `(32,-60,56)` 预检 6720 格空气、下方 672 格草方块。用户自行打开并放置，原屋继续可对比。小屋避用室内整格横梁、附屋直接落地的规则已同步到安装版 `$wuxia-worldbuilding`。等待新版验收签收。

## 2026-12-02 · 老婆婆家与鸡舍最终手改版已归档

- 签收源为 `test/map` 的 `(32,-60,56)`。用户在低鸡舍版上增加砖烟囱、营火、护板与东侧围栏，烟熏炉移到正屋北部；保存盒因围栏向东扩至 20×8×20。复核营火、烟熏炉、两处栏门和低鸡舍地坪。保存 504 个非空气方块、2696 格空气及 12 个方块实体。
- `worldbuilding/accepted/pingan_granny_home.nbt` 与 `test/map/generated/jianghu_builds/structures/accepted/pingan_granny_home.nbt` SHA-256 均为 `4D8B77A07D19CA6EFD98A5A6DE7D8B828DF079E8CF5330EBEB04660E8274DF92`。原版 1.21.1 引擎读回、重新序列化 3200 格与 12 个方块实体成功。下一栋为平安镇西主街北面的豆腐店。

## 2026-12-02 · 平安镇西豆腐店首版待验收

- 已核对 1003 主街北侧豆腐店与 1007 室内，外门中心 `(680,360)`，返屋出口 `(360,920)`。主屋南向，左前是独立低磨棚与石磨，棚后立石旁设「豆腐店」木牌，东侧预留拴驴柱。室内两后窗、左横柜台、右长案与桶，柜台右端留进出通道。双层磨盘和木柄参考王祯《农书》。
- `python generate.py --tofu` 输出 `worldbuilding/dist-tofu/`；19×8×14，382 格和 1 个招牌方块实体，四份产物可逐字节复跑。原版 1.21.1 引擎直接识别 ZIP 并试放 382 格，无格变空气，10 格窗栅栏更新连接；另读回并重写招牌 NBT。已核对门到柜台通行和磨棚。日志 `worldbuilding/.verify/server/pingan-tofu-verification.log`。
- 数据包在 `test/map/datapacks/`，SHA-256 `90088C7288D854D87F6E53D53C713729BFA89B46804DEAEFEC2BAC26F23DFDAE`。原点 `(56,-60,0)` 周围 6440 格空气、下方 644 格草方块。用户自行打开 `test/map`，用 `/place template jianghu_builds:pingan_tofu_shop 56 -60 0` 放置，正面观察点 `(68.5,-60,24.5)`。下一步用户验收。老婆婆家手法已补入安装版技能。

### 豆腐店二改 · 手改底稿已提取

从 test/map 的 (56,-60,0) 读回 19×8×14 选区，检查外围两格。底稿 `worldbuilding/sources/pingan_tofu_shop_player_edits.nbt` 保留 397 个非空气方块、3 个方块实体与门前桌上的 4 个空物品展示框。核对屋内双门衣柜、临街窗板、四块桌面及磨棚顶角。修订从此底稿出发。另测 (80,-60,0) 周边净空，下一步单独验收石景题字和装饰石磨。

### 豆腐店二改 · 衣柜与石磨组件通过验证

- 衣柜 NBT 位于 `worldbuilding/furniture/pingan_wardrobe.nbt`，与豆腐店 (65,-59,4) 和主角家 (60,-59,37) 的柜体14格逐格相同。换材、旋转工具见 `worldbuilding/pingan_wardrobe.py`，11 种木材与四个朝向均已核验。复用规则已同步到项目与已安装技能。
- 装饰石磨注册 ID 为 `baozou_world:stone_mill`，独立模型带上下磨盘、磨眼、出浆口及木柄。模组离线构建及资源引用检查通过。已将 `build/libs/baozou_world-0.8.12.jar` 安装到 PCL test，SHA256 为 6108B284CFBFA6847E40EB0DBBF10AF1499DCDF7D7A0D5DE757074442099BC05。0.8.11 在同目录留有 disabled 备份。下一步合成题字、衣柜和石磨，检查完整结构在空地的朝向和位置。

### 平安镇西豆腐店二改 · 等用户进游戏验收

用 `worldbuilding/generate.py --tofu-revised` 合成玩家底稿与新件。结构及数据包见 `worldbuilding/dist-tofu-revised/`。假山以凝灰岩半砖收峰，实高5.5格。因四字竖写共需8格，8.5格独立题碑放磨棚东前角，固定朝南，四个白色粗体 text_display 各占2×2格、背景透明。经三个街口视点射线检查可见，额外装备资源包的实际显示以用户客户端为准。
 
- 模板 `jianghu_builds:pingan_tofu_shop_revised`，结构盒 19×9×15。核验原衣柜、窗板、桌面、棚顶、4个展示框及两个桶方块实体，包内另有独立模板 `jianghu_builds:furniture/pingan_wardrobe`。石磨位于局部 (3,0,11)。
- 完整 NBT SHA256 A6BFB1D4BEDC9AC557E71BADFD87370D838EBE7C3AD7BE880974E098528B5D4F；test/map 数据包已安装且与项目 SHA256 EA3F6D307234B5A81B646D0E9EF56A8125FC1E6C7AB2EFBC90782ABC51D16F25 一致。保留原测试点 (56,-60,0)。
- 下一步用户自行重启 PCL test，打开 map，在空地执行一次 `/place template jianghu_builds:pingan_tofu_shop_revised 80 -60 0`，从 `/tp @s 92.5 -60 21.5 154 -8` 查看。验收后从实存导出并保留实体。

### 裁缝铺选址核验
1003 西镇入口 (360,440) 通往裁缝铺 1006，返回点 (360,920)。主入口向南，拼街时在豆腐店西偏南。test/map 首版试摆原点 (24,-60,0)，24×15×24 范围 8640 格均为空气，南面另有六格接路净空，底面均为草地。下一步核验生成结构。

### 平安镇西豆腐店已签收归档

从 test/map (80,-60,0) 离线保存 19×9×15 全选区，检查四周和上方边界。实存磨位 (83,-60,11) 是磨制安山岩，依用户要求按实存归档。四个物品展示框和从上至下“百年豆腐”四个 text_display 均保留，展示框挂点和实体位置转换为模板局部坐标。回读确认 463 非空气方块、2 个方块实体和 8 个实体。文件在 worldbuilding/accepted/pingan_tofu_shop.nbt，同名 JSON 记录锚点。已安装到 map/generated/jianghu_builds/structures/accepted/，两份 SHA256 均为 B49812EE2D98FDE7E690C21C11516F2A755CEF3AFF706FD7376C87B7A5A9B392。下一个单体为街北、豆腐店西面的裁缝铺。

### 平安镇西裁缝铺首版待验收
生成入口 worldbuilding/generate.py --tailor，产物 worldbuilding/dist-tailor/。20×9×15，626 方块、6 实体；含立面衣字、三套衣架、剪刀与线、复用衣柜。NBT 和数据包均回读通过，已安装 test/map，ZIP SHA256 24A54853D46CABCFB2DF25F4E00A8FE3149D4983A5B89F6934C0CC5F86AFF571。用户自行登录，执行 /place template jianghu_builds:pingan_tailor 24 -60 0，街口视点 (34.5,-60,24.5)。下一步等待实际观感与手改，再做结构归档。

### 平安镇西拼装用地与单体版本
另选 test/map 西镇展示区 X128..287、Z0..191，已验证30720列草面与净空。总图原点 (128,-63,0)，草面块位于局部Y2。拼装使用四栋 accepted NBT，裁缝铺版本 38e5c58a18aaa7b28ef2a02b8becd0f5820ec62be617fd98fef160740a4b9c86，含用户补过的瓦面、柱头与三面白旗。屋瓦和柱头验缝规则已同步项目与安装技能。下一步检查地形与建筑交界、生成整图与试摆数据包。

### 裁缝铺手改归档与半砖接缝复查
test/map (24,-60,0) 选区扩大为 20×9×16，收入门前场外延伸的三面白旗。实存共687个非空气方块、3个旗帜方块实体、6个展示实体。已保存 worldbuilding/accepted/pingan_tailor.nbt 及同名 JSON，实例结构方块目录同版，SHA256 38e5c58a18aaa7b28ef2a02b8becd0f5820ec62be617fd98fef160740a4b9c86。用户已在前后屋坡的转折段补下半砖，两处棚柱上方改双层半砖。生成器据此更正。南向入口 (10,1,12)，街口 (10,0,16)，下一步使用归档拼装西镇。

### 平安镇西 · L1 拼装首版交付
采用 96×112 缩尺平面，四栋签收版按 manifest.json 中的 SHA 和局部坐标拼装。主街以北是裁缝和豆腐两铺，溪南两宅，东侧木桥接南巷。街道、溪、桥、树井、边墙由 worldbuilding/pingan_west_terrain.py 生成。完整结构 worldbuilding/dist-west/pingan_west.nbt；试摆包 pingan_west.zip 含12块地形和4个完整建筑，保留实体与方块实体。整图和分片已回读，已核对非空气方块相交；test/map 安装包 SHA256 2CE580517AACDC40FD463457FCB96DF341083A6F6D46A3DCC9DB657FEF9C4321。重建入口 worldbuilding/assemble_pingan_west.py。用户自行进入 map，/reload，/tp @s 176 -60 39，再执行一次 /function jianghu_builds:place_pingan_west。下一步实机检查整体比例、裁缝棚檐、路口与过桥动线，签收后再移入维度。

### 平安镇西景观增量
本次以 test/map 玩家实存为底稿，独立生成局部更新数据包，旧整镇放置函数不得用于此次更新。分别核查右溪、桥、自然树点和动物落点，并从实存提取玩家井。交付前仅安装包，由玩家进入 map 执行。

### 平安镇西东溪、桥、自然树及动物增量待验收
玩家井已从 (171,-61,45) 收录为 worldbuilding/furniture/pingan_west_well.nbt，4×4×3，22格，保留原水、釜、链与半砖。包内结构名 jianghu_builds:furniture/pingan_west_well。新增东溪只在 X224..238，Z5..56，218格连通水源与50格接路。保留左溪。旧南桥改拱桥，新东桥接主路，分别核实102与157处目标旧状态；原创缩尺参考 https://mineblueprints.com/builds/stone-bridge/ 。树种采用樱花、橡木、白桦树苗和原版随机树形，保留已有人造树。牛、羊各1，鸡舍2鸡，散养1鸡1村犬。落点与净空已从存档核对。增量包已安装，SHA256 DD796F72B166FCEF60E36BF6EE1738F8F6F24F21EA04B7C26A0D7EC8EDC8FD87。玩家传到 (181,-60,50) 待加载后 /function jianghu_builds:west_update/start，已设置存储标记防重复。实际树形、动物、桥面手感待客户端验收；整镇基础NBT仍是首版，最终合并从玩家更新后的存档归档。

### 平安镇西 · 木桥与东西镇门增量待游戏验收
从 test/map 核验两座已放置石桥，木桥命令只检查原桥259个位置，使用云杉板、木半砖、横向去皮云杉与木栏。沿 X128..242、Z0..111 周界实测450列，保留旧墙295列，续筑141列，东、西主街各留七格开口，中心 (242,-60,38) 与 (128,-60,38)，围入东溪。生成脚本 worldbuilding/package_west_gates.py，产物 worldbuilding/dist-west-update/pingan_west_gates.zip，已安装到 map/datapacks，SHA256 33CE061DD3D4053D2C58DC3A3495CB44D9C08BBF5CA2046C43EA25A04787F819。玩家自行 /reload 并传送 (181,-60,50)，运行 /function jianghu_builds:west_gates/start，后续从更新实存核验与归档。原整镇模板沿用初版。

### 平安镇西最终签收 · 实存归档
用户确认本区完成。最终装配源为 worldbuilding/accepted/pingan_west.nbt 与同名 JSON，原点 (125,-63,0)，121×14×112，50094 个方块、26 个方块实体、19 个实体。木桥、东溪、手改井、整圈墙与东西口均按 test/map 实存归档；犬只主人绑定与实体 UUID 已去除。项目与测试存档归档 SHA256 085ec0c9d2758c9223437efaf4532729c1eea40d7c64c9919848da91653540d1。下游维度拼装使用 accepted 目录的最终结构，dist-west 是初次验收稿。

## 2026-12-11 平安镇东立项

地图册确认镇东编号 1017，包含衙门、镇长家、学馆和武馆，镇东郊为单独区域。先以学馆作第一栋单体验收，建筑用独立 Python 生成器，街区沿用已保存中心的地坪和石墙体系。分别核对参考地图与中心东口，试建选用额外验收地块，待签收后按镇东总图接路。

### 东区布置与学馆交付

`worldbuilding/PINGAN_EAST.md` 记录 109×144 的街区预留、四栋用途和街巷关系。中心东口以实存为准，接路从 X5493 开始，开口 Z=-166..-162，路面 Y=-61，沿用石砖墙与深板岩瓦半砖。中心接缝与周边存档已读取核对。

学馆生成器为 `worldbuilding/pingan_east_academy.py`。`worldbuilding/dist-east-academy/` 含 23×11×21 的 NBT、数据包、预览和坐标清单。已检查瓦面半格接触、讲堂天花覆盖、三格中道净空和 22 处灯位支点，无天光保守估算可走位置脚底最低 8、眼位最低 9。Java 1.21.1 隔离存档实际放置后，5313 个结构盒坐标回读零差异，匾额文字已读回。日志 `build/pingan-east-academy-engine/console.log`。`test/map/datapacks` 已新增同哈希数据包 `pingan_east_academy-datapack.zip`，SHA256 前缀 A4E419299C28。试放原点 `(6144,-60,-160)`，四个目标区块此前无存档记录。下一步玩家自行进入 `test/map`，传送至 `(6155.5,-60,-134.5)` 并执行 `jianghu_builds:place_pingan_east_academy`，验收通过后保存手改版。其余三栋待建，东区街巷待装配。

### 学馆签收与镇长家起建

玩家验收学馆通过。从实存核对学馆版本的同时，开始镇东第二栋镇长家。为街区西段预留一座带浅前院的住宅，南门接路，前厅会客，后部设卧房与书房。独立试放摆在学馆以东，待检查屋面和每间室内后交付。

学馆已从 `test/map` 原址离线保存到 `worldbuilding/accepted/pingan_east_academy.nbt` 和同名 JSON。SHA256 `a5191a67ece6b8ee2b6fab9eb57f2cf62e216b4b79d1faadedcbb2f218641772`。方块与方块实体逐项回读吻合，含 1676 方块和讲台、匾额两个方块实体，保留玩家将讲台下移一格并转向北的调整。后续街区装配使用此签收归档。

### 镇长家单体交付

29×10×23（宽、高、深），1833 个方块，南侧浅院入檐廊和会客厅，屏风两侧进卧房和书房。源 `worldbuilding/pingan_east_mayor_home.py`，产物 `worldbuilding/dist-east-mayor-home/`。已核对屋面接缝、三间封顶、檐柱顶面与瓦底接触、衣柜前净空。离线可走路线从南阶连到两间内室；无天光时，卧房和书房脚底／眼位最低 8／9，前厅 9／10。试放地块全框及周边已读取，草皮上方是空气，目标区块无已存实体或兴趣点。

Java 1.21.1／NeoForge 21.1.267／暴走世界 0.8.22 的隔离 GameTest 通过，实际验证了两片衣柜、四片门扇、三格台阶、灯位和重复调用保护，日志 `build/mayor-engine/console.log`。`test/map/datapacks` 已安装 `pingan_east_mayor_home-datapack.zip`，SHA256 前缀 `1D7E9071B3D9`，沿用已安装的 0.8.22。试放原点 `(6400,-61,-160)`；玩家自行进入 `test/map`，到 `(6414.5,-60,-131.5)` 调用 `jianghu_builds:place_pingan_east_mayor_home` 验收。后续保存玩家手改，再从武馆和衙门接着推进。

隔离实存逐格回读 1833 个方块，方块 ID 与状态属性均吻合。
