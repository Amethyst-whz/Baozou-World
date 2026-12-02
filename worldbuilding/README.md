# 暴走世界建筑工程

当前交付是 **L2 平安镇杂货铺**。建筑在 Minecraft Java 1.21.1 中使用原版方块，由 Python 生成。平安镇中心图 1008 确定铺面在街道北侧，室内图 1009 确定南面入口、左右两条纵向柜台和北墙双窗。地图像素只用于定位和提取空间关系，Minecraft 的建筑尺度与内部配色为原创设计。

## 缩小版

运行 `python generate.py --compact` 生成 `dist-compact/`。新版实地验收点为 `test/map` 的 `(64,-60,-32)`，尺寸 `18 13 19`，与第一版并排。中道三格，两侧各两格，门洞仍为三格。保留用户在存档里加的三只陶罐、宝箱、堆肥桶、吊灯和三面红旗，门外左边另有两格木桌、陶罐和碗。

新版在空场使用 `/place template jianghu_builds:pingan_general_store_compact 64 -60 -32`。签收后在 `(63,-60,-32)` 放保存结构方块，偏移 `1 0 0`，大小 `18 13 19`，名称 `jianghu_builds:accepted/pingan_general_store`。**开启包括实体**，碗由固定的隐形物品展示框呈现。保存前清出选区内的生物和无关实体。重铺时留意旧展示框，避免重复生成碗。

## 签收版

用户签收的是 `test/map` 中亲自修改过的缩小版。已从保存后的世界离线生成结构方块可加载的 NBT，结构名为 `jianghu_builds:accepted/pingan_general_store`。项目归档在 `accepted/`，存档内在 `generated/jianghu_builds/structures/accepted/pingan_general_store.nbt`。建筑含 17 块竹悬挂告示牌、四只陶罐和一个装着模组物品的展示框。读取的最后版本由该展示框替代了生成稿里的碗展示框。复用时启用包括实体，并在有暴走世界模组的环境中加载。用户自行打开客户端和存档。

## 下载与复用清单

| 工具 | 当前版本与用途 | 状态 |
| --- | --- | --- |
| Python | 3.12.16，运行生成与校验 | 复用 Codex 工作区运行时 |
| nbtlib | 2.0.4，按 Minecraft NBT 格式写出并读回方块模板 | 已从 PyPI 下载并验证导入，私有副本在 `.tools/` |
| NumPy | 2.3.5，nbtlib 的依赖 | 复用 Python 运行时自带版本 |
| Pillow | 13.0.0，从同一方块数据绘制预览 | 复用 Python 运行时自带版本 |
| Minecraft Java | 1.21.1，原版方块注册表与数据包 | 复用项目 Gradle 缓存中的官方游戏文件，目标 PCL 实例也已有 1.21.1 |
| Java | JetBrains Runtime 21.0.10，运行 1.21.1 原版引擎 | 复用 `D:/IntelliJ IDEA 2025.3.3/jbr/bin/java.exe` |
| WorldEdit | 7.3.8，可用于以后在测试实例测量或移动已批准建筑 | 复用已安装副本，首栋数据包可以直接在原版加载 |

数据包格式为 48，NBT DataVersion 为 3955。Three.js 留待需要交互查看多栋建筑时再评估，这栋的三视图由 Pillow 直接绘制。 [Mojang 1.21.1](https://www.minecraft.net/en-us/article/minecraft-java-edition-1-21-1) · [PyPI nbtlib 2.0.4](https://pypi.org/project/nbtlib/2.0.4/)

## 参考与设计

- 铺面以故宫藏南宋《山店风帘》的沿路店铺和悬挂店幌为视觉参考。屋顶采用低等级民居与商业建筑可见的单檐悬山思路。三开间、柱距和标高为本栋按游戏尺度做的决定。 [故宫《山店风帘》](https://minghuaji.dpm.org.cn/paint/detail?id=eb37c2ebf6584724a4e673ee9847bde5) · [李若水《绘画资料中所见的宋代建筑避风与遮阳装修》](https://m.thepaper.cn/newsDetail_forward_14992385)
- 《射雕英雄传》第一回牛家村店铺借道路接待来客，适合作为小店临街体验的参考。货物陈列参考李嵩《货郎图》的日用品题材。 [《射雕英雄传》第一回](https://www.wenlinshe.com/tw/chapter/jinyong/she-diao-ying-xiong-zhuan/di-yi-hui-feng-xue-jing-bian.html) · [故宫《货郎图》](https://www.dpm.org.cn/collection/paint/228205.html) · [中国大运河博物馆《咸淳临安志》展览](https://www.grandcanalmuseum.cn/yunboxinwen/1091.html)
- 日后做寺观时，可考虑 Boulevardier 的 *Chinese Temple*。作者提供地图和 Litematic 下载，许可为 CC BY-NC 4.0，仅限非商业使用，使用时需署名、保留许可链接及标注更改。候选尚未下载，并且首栋的几何全部由项目源码生成。 [作者页面](https://www.planetminecraft.com/project/chinese-temple-download/) · [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/)

## 生成和审看

在本目录下运行。普通 Python 可以使用独立虚拟环境。本机复用 Codex Python 时，可将现成的 `.tools` 目录加入 `PYTHONPATH` 后直接运行第二行。

```powershell
python -m pip install -r requirements.txt
python generate.py
```

- `dist/review.png` 展示街侧、后侧及北向平面。预览采用与 NBT 相同的坐标和材料色板，部分细小构件用近似方块表达。
- `dist/pingan_general_store-datapack.zip` 用于 1.21.1 游戏验收。将 ZIP 原样放进 PCL `test` 中用户专门新建的**超平坦创造存档**的 `datapacks` 目录。启用命令，进入存档后用 `/datapack list enabled` 确认加载。已经打开存档时可以执行 `/reload`。
- 站在平坦开阔地，把 `X Y Z` 替换成结构西北角原点的整数坐标，Y 取平地顶上方一格。门朝正南，路接点位于 `(X+12, Y+1, Z+20)`。模板只写已列方块，场地已有杂物会保留，建议预留空地。

```mcfunction
/place template jianghu_builds:pingan_general_store X Y Z
```

- `dist/pingan_general_store.nbt` 为可单独转入其他数据包的同版本结构。
- `dist/manifest.json` 记录包体哈希、结构包络和入口、道路、柜台的局部坐标，供后续地块拼接。

## 拼接与签收

L0 是中原维度。L1 同时记录区域地貌和区域内建筑群总图，冻结道路中线、坡向、水岸、地块标高及邻接。L2 交单栋或单项人工构筑物，L3 可细化室内和构件。平安镇杂货铺当前只确定南面明间接街，其余世界坐标留给街区总图。

首栋在 `test` 超平坦验收三处。由南侧台阶进门，检查进出和双柜台之间的通行。转到街对面判断檐口、店幌和开间是否符合铺面尺度。沿侧墙到北面检查石台基、两扇窗及屋脊。

用户签收后，在结构西北角原点的正西一格放结构方块，切换为保存模式。杂货铺相对位置填 `1 0 0`，大小填 `24 14 21`，结构名填 `jianghu_builds:accepted/pingan_general_store`，关闭包括实体。显示边界并核对檐、台基、台阶均在范围内，再点保存。导出文件位于该存档的 `generated/jianghu_builds/structures/accepted/pingan_general_store.nbt`。

读回结构方块导出的 NBT，记录签收版本、哈希、选区和路口锚点。结构方块保存盒内的空气也在导出范围内，拼接前核对预定地块及相邻结构是否与该选区冲突。将签收版按 1.21.1 数据包布局放在 `data/jianghu_builds/structure/accepted/`，等同一建筑群所有单栋签收后，再按地坪标高和接路点拼入中原维度 `jianghu:central_plains`。

杂货铺签收后，把柱网、瓦面做法与入口留空整理为小技能，再开始同组下一个单体。若验收要求超出原版表现能力，再提出具体构件、当前效果与自定义方块方案供用户决定。
