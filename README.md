# BitsyCodeFactory

本项目是用于生成 `Bitsy` 游戏的 `gamedata.bitsy`。

当制作一些 rpg 游戏时，需要游戏数值配置文件（道具属性，作物属性，怪物属性）写为 Bitsy 脚本。
Bitsy 的局限性，没有“类-实例化”的概念，只有对象。
所以需要定义很多类似的对象——“monster_i”，本意是表示 monster 类的 i 号实例，且他需要自己的脚本“dlg_monster_i”。

这些类似的代码，将基于游戏数值配置文件，和代码模板，产生。最终全部合并为 `gamedata.bitsy`。

- farm 是用于[模拟农场游戏](https://github.com/hundun000/bitsy-WinterFarmFestival)
- tower 是用于[魔塔复刻游戏](https://github.com/hundun000/bitsy-TowerOfTheSorcerer)

两个游戏不互相干，`data/farm` 与 `data/tower` 各自独立，Java 侧也各有自己的 `CodeFactory`。

`gamedata.bitsy` 还需配合 `bitsy-boilerplate` 等工具，才能导出游戏可执行程序。

> **版本策略（重要）**：当前迁移目标为 **Bitsy 8.15**（最新 8.x）。gamedata 头、boilerplate 的 fetch/paths/package 都按 8.15 走。
> `bitsy-boilerplate` 的 `fetch-bitsy-source.mjs` / `bitsy-paths.json` / `package.json` 已恢复为 `main` 的 8.x 版本，引擎从 `le-doux/bitsy@main` 获取。
> 迁移仍在进行中；详见 [3.9](#39-8x-迁移记录)。


## dlg复杂逻辑脚本的小巧思

“var_”用于向开发者表示全局变量。又分为玩家数据和一些跨多个函数的变量（战斗预测结果得出后，等待玩家选择结算前，需要保持着）。

“let_”用于向开发者表示本地变量。

“arg_”用于向开发者表示这是为某个函数准备的参数，因为jump时不能直接带形参。也就是说这类变量仅用于函数调用者调用前的准本，和函数内部。

Bitsy语言的变量没有数组概念，故配合hack来迭代var_i。

Bitsy语言的变量没有指针/引用概念，故配合hack来实现指针/引用。

## 目录与流水线

```
bitsy-tower-all/
├─ BitsyCodeFactory/                 # 本仓库：Java 生成器（生成 gamedata）
│  └─ data/tower/
│     ├─ BitsyCodeFactoryData.yml    # 输入：数值 + 地图 + 图形
│     ├─ GameDataTemplate.txt        # 骨架：带占位符的 bitsy gamedata
│     ├─ constInlineParts/*.txt      # 固定片段：tile / sprite / dialog / var
│     └─ output/gamedata.bitsy       # 输出（gitignore）
│
└─ bitsy-boilerplate/                # fork: hundun000/bitsy-boilerplate
   │                                 # 自己的额外脚本在这里被 git 跟踪
   ├─ (checkout: tower2)             # ← 当前工作区（tower input + 8.x 迁移）
   │  ├─ input/                      # gamedata / hacks.js / title / style / template
   │  ├─ modifiedHacks/v8/           # tower 当前使用的自定义 hack（git 跟踪）
   │  ├─ modifiedHacks/v7/           # 旧 7.12 版，保留只作参考
   │  ├─ .working/                   # fetch-bitsy 产物（gitignore）
   │  └─ output/index.html           # 最终单文件游戏（gitignore）
   ├─ (branch: hundun-base-v7)       # v7.12 基础（旧）
   ├─ (branch: hundun-base)          # v7 + v8 预备（旧）
   └─ (branch: main)                 # 上游 seleb 8.x 基础（fetch/paths/package 来源）
```

分支说明：

| 分支 | 内容 | 现在能否用于 tower |
| --- | --- | --- |
| `tower2` | tower 的 input/hacks/docs + 8.x 迁移工作区 | ✅ **当前使用**（8.15） |
| `hundun-base-v7` | 共享的 v7.12 基础，含 `modifiedHacks/v7` | 仅作参考 |
| `hundun-base` | v7 + `modifiedHacks/v8` 目录 | 仅作参考 |
| `main` | 上游 seleb 分支，8.x 的 fetch/paths/package | ✅ 作为 8.x 基础来源 |
| `winter-farm` / `fermentation` | 其他游戏 | — |

tower 的一次完整流程（8.15）：

1. 改 `data/tower/BitsyCodeFactoryData.yml`（数值、房间、图形）；
2. 需要新语法时改 `GameDataTemplate.txt` / `constInlineParts/` / Java 里的代码模板；
3. 运行 `hundun.tool.factory.bitsy.tower.CodeFactory#main`，生成 `data/tower/output/gamedata.bitsy`；
4. `cd bitsy-boilerplate`，首次先 `npm run fetch-bitsy`，再把 gamedata 复制到 `input/gamedata.bitsy`；
5. 配好 `input/hacks.js`，`npm run build`；
6. 得到 `output/index.html`（单文件游戏）。

---

## 1. 模板的具体写法规则

### 1.1 一次 build 发生了什么

`AbstractGameDataBuilder#build()` 的步骤（顺序很重要）：

1. `appendAll()`：各 Model 往 5 个动态区追加代码，并把逐位变量写进 `varDefines`；
2. 把 `▷文件名.txt◁` 替换成 `constInlineParts/` 里对应文件的全文（文件名带扩展名作为 key）；
3. 用 `globalInlineValues`（以及合并进来的 item/room `inlineValues`）做全局替换；
4. 最后替换 `▷dynamic_tilePart◁`、`▷dynamic_roomPart◁`、`▷dynamic_itemPart◁`、`▷dynamic_spritePart◁`、`▷dynamic_dialogPart◁`、`▷dynamic_varPart◁`。

由此得到两条关键规则：

- **静态片段里的占位符可以被全局值填充**（第 2 步先插进来，第 3 步再替换）；
- **动态片段里的占位符不会被全局值填充**（第 4 步才插入）。动态片段里的占位符由对应 Model 自己的替换表处理（见 1.6）。

### 1.2 占位符 `▷…◁`

分隔符定义在 `AbstractGameDataBuilder`：

```java
TEMPLATE_REPLACE_START_PLACEHOLD = "▷";  // U+25B7
TEMPLATE_REPLACE_END_PLACEHOLD   = "◁";  // U+25C1
```

| 占位符 | 来源 | 说明 |
| --- | --- | --- |
| `▷constXxx.txt◁` | `data/tower/constInlineParts/constXxx.txt` | key 就是文件名（含 `.txt`）；每次 build 从磁盘读取，改完不用重编译 |
| `▷dynamic_roomPart◁` 等 6 个 | Java 生成 | `dynamic_roomPart` / `dynamic_tilePart` / `dynamic_itemPart` / `dynamic_spritePart` / `dynamic_dialogPart` / `dynamic_varPart`，由 `build()` 固定处理，不要改名 |
| `▷PLAYER_START_HP◁` 之类 | YAML `globalInlineValues` | 全局替换，出现在模板和 const 片段里都有效 |
| `▷HEAL_BOTTLE_AMOUNT◁` 之类 | YAML item/room 的 `inlineValues` | 注册 item/room 时被合并进 global 替换表，因此同样只对“模板 + const 片段”生效 |
| `▷EXTRA_PALETTE_COLORS◁` | Java 颜色配置 | `PAL 0` 的额外颜色行，由 `TowerVariantColorPalette` 生成 |

规则与坑：

- 占位符名**区分大小写**，建议只用 `大写字母 + 下划线`；
- 同一个 key 在多个来源重复时，后写入的覆盖先写入的（item 按 YAML 顺序注册；`globalInlineValues` 最后合并）；
- 输出里不应残留未替换的 `▷…◁`。模板第 5 行的自检注释就是提醒：

  ```powershell
  Select-String -Path data\tower\output\gamedata.bitsy -Pattern '▷|◁'
  ```

  只应命中模板第 5 行的自检注释本身。NPC 的 `SPR/POS/DLG` 现在由 YAML `npcConfigs` 生成，不再在 const 片段里留 `POS` 占位；如果出现未替换的占位符，说明某个 NPC 实例没有被放置（`towerId` 没出现在 roomData），或 const 对话引用了一个不存在的实例 id。其余命中都说明漏了值；
- 普通文本里不要直接写 `▷`、`◁`，它们没有转义机制。

### 1.3 `GameDataTemplate.txt` 的写法

它本质上就是一份 bitsy gamedata 骨架，展开后必须是一份合法 gamedata（当前对应 BITSY VERSION 8.15）。

- **第一行**是游戏名，可附带启动脚本。tower 用：

  ```
  Bitsy Tower(jump "fun_onStart")
  ```

  游戏一启动就执行 `fun_onStart`（存档状态判断 / 读档 / 新游戏）。
- `# BITSY VERSION 8.15` 会写进输出，bitsy 靠它做版本兼容；**不要随便改小或删掉**。
- `! ROOM_FORMAT 1`、`PAL 0` 是固定开头；`PAL 0` 的 blueprint 调色板必须先于 Room。
- 各 section 的先后：当前顺序是 `ROOM → TIL → ITM → SPR → DLG → VAR`。bitsy 8.x 会先收集名字再解析引用，所以 tile/sprite 定义写在 room 之后也能工作；但**不要随意重排**，现有顺序已验证。
- 动态区必须留占位符，不要手写会被 Model 生成的内容（否则重复定义）。
- 固定内容（tile/sprite/dialog/var）不要写在这里，放 `constInlineParts/`，便于分文件维护。

### 1.4 `constInlineParts/` 的写法

`loadInlinePartsFolder()` 会把目录下**每个文件**读进来，key = 文件名，并在开头自动加一行 `# ------ file 文件名 ------`，方便在输出里定位来源。

tower 当前文件与职责：

| 文件 | 内容 |
| --- | --- |
| `constTilePart.txt` | 固定 tile：边框墙、上下楼、UI 图标（三个钥匙图标共用 key 图案、按 `COL` 分色）、数字 0~9 的源图 `source_char_0..9`、空格图、十字架相关图 |
| `constSpritePart.txt` | 固定 sprite：玩家 `A`。NPC 的 `SPR` 由 YAML `npcConfigs` 生成到 `dynamic_spritePart` |
| `constDialogPart-item.txt` | 固定道具对话：`dlg_<itemBitsyBaseId>`（钥匙、药水、剑、宝石…），数值用 `▷XXX_AMOUNT◁` |
| `constDialogPart-npc.txt` | NPC 对话：商店、老人、仙子、交易流程；含 `{choice}` 分支 |
| `constDialogPart.txt` | 核心函数：上下楼、存读档、开局面板、UI 刷新 `fun_updateUI_all`、战斗计算与结算 |

战斗流程：

- 撞怪 → `fun_calculateBattle` 只计算伤害/回合/HP 消耗和 `var_battle_canWin`，不打印预览；
- 能赢 → 直接出 `Fight / View / Leave` 选项（无前置提示文字）：`Fight` → `fun_afterBattle` 直接结算；`View` → `fun_battleView` 显示敌人数值与 HP 消耗预测，然后回到菜单；`Leave` → 不战斗；
- 打不过 → 直接进 `fun_battleViewLose` 显示敌人数值、`You will not win.` 和预计需要的 HP（`Need X HP.`；完全破不了防则显示 `You cannot damage it.`），读完自动结束（不出现菜单），不会扣 HP 或移除怪物。

写法约定：

- 这里的对话 id、sprite id、item id 必须与 Java 端的命名约定一致：
  - item：`ITM item_<bitsyBaseId>` + `DLG dlg_<bitsyBaseId>`；
  - monster：`spr_<bitsyBaseId>_<room>_<x>_<y>` + `dlg_..._instance`；
  - door：同上；
  - NPC：实例的 `bitsyBaseId` 决定 `spr_<实例id>`（多格 NPC 再加 part 的 `suffix`），`dialogId` 指向 `constDialogPart-npc.txt` 里的 `dlg_*`。
- 自定义 hack 的调用写成**圆括号** `(...)`，不要写 `{...}`：bitsy 编辑器会把不认识的花括号函数清掉；而括号形式是 hack 的 kitsy 工具约定。
- 注释行以 `#` 开头；注意注释里的占位符不会被替换也没关系（参与自检时会命中）。
- `constDialogPart-item.txt` 里的数值 key 必须与 YAML 中 item 的 `inlineValues` 对应；漏了就会留下 `▷…◁`。

farm 侧结构相同，文件更多（多一个 `constRoomPart.txt`），可以对照 `data/farm/constInlineParts/` 看另一种组织方式。

### 1.5 `BitsyCodeFactoryData.yml` 的写法（tower）

YAML 第一行 `!!hundun.tool.factory.bitsy.tower.TowerConfig` 指定反序列化类型，字段必须与 `TowerConfig` 匹配。

| 字段 | 作用 |
| --- | --- |
| `endingText` | `dlg_end` 的结局文案；21 层版和 26 层版各自在 YAML 里配置 |
| `globalInlineValues` | 全局占位符表，典型是玩家初始数值 `PLAYER_START_*` |
| `playerMemberConfigMap` | UI 数字图块的生成参数，key 为 `PlayerMemberType` 枚举：`PLAYER_HP` / `PLAYER_ATK` / `PLAYER_DEF` / `PLAYER_MONEY` / `PLAYER_LEVEL` / `PLAYER_EXP` / `PLAYER_FLOOR` / `PLAYER_YELLOW_KEY` / `PLAYER_BLUE_KEY` / `PLAYER_RED_KEY` |
| `playerStarterItemBitsyBaseIdToAmountMap` | 玩家初始道具，生成 `ITM <itemId> <数量>`（钥匙类） |
| `spriteVariantColorConfig` | 全局怪物基础色 + 变种 RGB 偏移：所有怪物大类共用 `baseColor`；`variantOffsets[i]` 逐通道加到基础色上，可改色相 |
| `monsterCategoryConfigs` | 怪物大类 + 变种：大类共用一份 `frameCode`，`variants` 里每个变种有自己的 `bitsyBaseId`、`towerId`、数值和 `towerName` |
| `monsterConfigs` | 单独怪物原型：数值 + 8×8 图形 |
| `itemCategoryConfigs` | 道具大类 + 变种：大类共用一份 `frameCode`；当前 `key` 大类下 `yellowKey` / `blueKey` / `redKey` 用不同 `color` |
| `itemConfigs` | 单独道具原型：图形 + 可选 `inlineValues`（药水/剑的加成值）+ 可选 `color`（药水/宝石的变种色） |
| `doorCategoryConfigs` | 门大类 + 变种：大类共用一份 `frameCode`；变种只写 `keyBitsyBaseId`，颜色取对应 key item |
| `npcConfigs` | NPC 原型 + 实例：单格 NPC 用 `frameCode`，多格 NPC（商店）用 `multiPartData`；每个实例有自己的位置、对话和可选颜色 |
| `roomConfigs` | 房间：11×11 地图数据 + 下一层 |

`PlayerMemberConfig`：

```yaml
PLAYER_HP:
    bit: 5            # 生成 5 个数字 TIL（uiTileIdStart + 0..4）
    varIdStart: member_playerHp_   # 逐位变量；可写 null（如钥匙类）
    uiTileIdStart: UI_playerHp_
```

说明：

- `bit` 决定能显示几位数（HP/金币/经验 5，攻/防/层 3，等级 2，钥匙 2）；
- `PLAYER_EXP` 的 5 位显示在顶部第 2 行（`UI_exp` + `UI_playerExp_0..4`）；`PLAYER_LEVEL` 的 2 位显示在左侧第 1 行；
- 逐位变量（`member_playerHp_0..4`）目前只被定义、未被实际使用；真正显示数字靠 `(updateNumberImagesNow …)` 直接替换 TIL 的图像（见第 2 节）。保留它们是为了兼容旧存档/旧脚本。

`frameCode`（monster/item/door 以及单格 NPC 通用）：按 bitsy 图像格式原样写 8 行 `0/1`，可再用 `>` 分隔写第二帧；**不要**带 `SPR`/`ITM` 行和 `NAME`。

`monsterCategoryConfigs`（怪物大类 + 变种）：

- 每个元素是一个大类：`categoryId` 用于 YAML/日志标识，`frameCode` 是该大类所有变种共用的图形（当前取该类第一个变种的图，可直接改）；
- `variants` 下每个变种有自己的 `bitsyBaseId`、`towerId`、`hp/attack/defend/money/exp`、`towerName`；
- 所有怪物大类共用全局 `spriteVariantColorConfig.baseColor`，第 i 个变种按 `variantOffsets[i]` 得到 `COL`；
- 生成时每个变种仍生成独立的 `SPR` 和对话（id 仍用变种的 `bitsyBaseId`），只是图形统一取大类的 `frameCode`；
- 当前大类：`slime`（绿/红/青头怪）、`bat`（小/大/红蝙蝠）、`skeleton`（骷髅人/士兵/队长）、`wizard`（红衣/灵/麻衣/初级/高级法师）、`guard`（初级/金甲/冥/高级卫兵）、`warrior`（冥/兽面战士）、`swordsman`（白衣武士/灵武士/双手剑士）、`lord`（怪王/红衣魔王/冥灵魔王）、`leader`（金甲/冥队长）、`monster`（兽面人/石头怪人）、`shadow`（影子战士/血影）；
- `demonDragon` 没有足够相似的同类，仍留在 `monsterConfigs` 作单独怪物；

`itemCategoryConfigs`（道具大类 + 变种）：

- 每个大类共用一份 `frameCode`；当前只有 `key` 大类，`yellowKey` / `blueKey` / `redKey` 三个变种共用同一份钥匙图形；
- 变种写自己的 `bitsyBaseId`、`towerId`、`color` 和可选 `inlineValues`；
- 药水、宝石等仍有独立图形的道具继续留在 `itemConfigs`，不强行归大类；

`doorCategoryConfigs`（门大类 + 变种）：

- 所有门共用一个 `door` 大类和一份 `frameCode`；黄/蓝/红门只靠颜色区分；
- 每个变种只写 `bitsyBaseId`、`towerId`、`keyBitsyBaseId`；门的颜色从对应 key item 取，不再重复写 `frameCode` / `color`；

`npcConfigs`（NPC 原型 + 实例）：

- 每个元素是一个 NPC **原型**：`prototypeId` 用于 YAML/日志标识；
- 单格 NPC 用 `frameCode`（8 行图形），与 `multiPartData` **二选一**；
- 多格 NPC 用 `multiPartData.parts`，每个 part 有自己的 `suffix`、`offsetX`、`offsetY`、`frameCode`。商店就是 3 个 part：`L(-1,0)`、`M(0,0)`、`R(+1,0)`，按 `L、M、R` 顺序写；
- `instances` 是该原型的全部实例：`bitsyBaseId` 决定 `spr_<实例id>`（多格再加 part 的 `suffix`），`dialogId` 指向 const 对话，`towerId` 是 roomData 里的定位 id；
- 普通 NPC 的 `towerId` 放在实例实际所在的格子；商店放在**中间格（M）**，各 part 的位置由 `offsetX/offsetY` 相对锚点计算；
- `color` 可选，显式指定 `COL`；原型设置了 `baseColor` 时不能再写它；
- `lazyDraw: true` 表示只生成 `SPR`、不写 `POS`，由对话里的 `drawNow` 在运行时放置（`tradeFaery` 用这个）。

`npcConfigs` 和每个原型的 `instances` 都是必需的；`frameCode` 与 `multiPartData` 必须二选一。缺失或同时出现会直接抛错，不会静默跳过。

`spriteVariantColorConfig` / `baseColor`（Bitsy 8.x 的 `COL`）：

- `PAL 0` 默认仍是 3 色；`spriteVariantColorConfig.baseColor` 是所有怪物大类共用的基础色，生成器按 `variantOffsets[i]` 逐通道加偏移（可为负、可改色相），通过模板里的 `▷EXTRA_PALETTE_COLORS◁` 追加到 index=3 之后；
- 怪物大类不再单独写 `baseColor`，第 i 个变种统一用全局基础色 + `variantOffsets[i]`；当前全局基础色是绿色，所以所有怪物大类的第 0 个变种都是绿色，`slime` 的三个变种分别是绿、红、黑；
- NPC 的 `elder` / `merchant` / `shop` 仍在原型上写自己的 `baseColor`，第 i 个实例用该基础色 + `variantOffsets[i]`；`COL` 索引从 3 开始按注册顺序分配；
- 商店的 L/M/R 三个 part 共用同一个实例颜色；
- `baseColor` 必须是 3 个 0~255 的整数，`variantOffsets[i]` 也必须是 3 个整数；某组变种/实例数超过 offsets 长度会直接报错；
- `faery` / `thief` / `princess` 和 `demonDragon` 使用默认 sprite 色；相同 RGB 只占一个 `PAL 0` 条目，所以怪物大类共用基础色时同一 `variantIndex` 会复用同一个 `COL` 索引。当前怪物只占 5 个颜色（`variant 0..4`），钥匙/药水/宝石再增加 2 个颜色（黄、蓝；红复用），NPC 的各自 `baseColor` 再产生 5 个唯一颜色（16F 老人已移除，elder 只剩 4 个实例），合计 **12 个额外颜色**，`PAL 0` 共 **15 色**；
- 实例自己的 `color` 字段仍可用于显式指定 `COL`，但与原型 `baseColor` 互斥；
- `itemCategoryConfigs` 的钥匙变种和 `itemConfigs` 的道具都用显式 RGB `color`：`yellowKey` 用黄、`blueKey` / `bigHealBottle` / `defGem` 用蓝色、`redKey` / `healBottle` / `atkGem` 用红色；所有钥匙共用一份 `frameCode`，药水/宝石保留各自原图；相同 RGB 自动复用同一个 `COL` 索引；
- `doorCategoryConfigs` 的所有门共用一份 `frameCode`，颜色分别取对应 key item 的 `color`，所以黄门/蓝门/红门与钥匙颜色一致、门与门之间图形共用；
- UI 面板的三个钥匙图标 `UI_yellowKey` / `UI_blueKey` / `UI_redKey` 也共用 `key` 大类的 `frameCode`，TIL 的 `COL` 分别用 `▷UI_YELLOW_KEY_COLOR◁` / `▷UI_BLUE_KEY_COLOR◁` / `▷UI_RED_KEY_COLOR◁` 注入对应钥匙颜色；
- 关键字是 `COL`（`CLO` 不是 Bitsy 的关键字）。

bitsy 7.x/8.x 一个 `SPR` 只能有一个 `POS` 和一个 `DLG`，所以“共用 sprite”是指同一原型的多个实例复用同一份原型图形；生成时仍然是每个实例一个 `SPR`，这样每个实例可以有不同位置和对话。

`roomData`：11 行 × 11 列，逗号分隔，按**魔塔原版 tile id**填写；坐标是 11×11 游玩区的局部坐标（0~10），Java 会加上 `playArea_X/Y_offset`（4,4）放到 16×16 room 的中心。

`GameDataBuilder` 的 id 映射（未列出的 id 一律当空地 `EMPTY`）：

| 类别 | towerId |
| --- | --- |
| 墙 | 1、5、15、19、20 |
| 上楼 / 下楼 | 13 / 14 |
| 已通行的上/下楼梯 | 1013 / 1014 |
| 门（黄/蓝/红） | 2 / 3 / 4 |
| 道具 | 6、7、8、9、10、11、12、71、73、75、76、78、80、32 |
| 怪物 | 40 ~ 70 |
| NPC（`npcConfigs` 定位 id） | 仙子 `1024`/`1124`（`2224` 仅 26 增量）；老人 `1026`/`226`/`1126`/`1526`（`1626` 仅 26 增量）；商人 `1027`/`227`/`1127`/`1527`；商店 `1022`/`1122`（只放中间格）；小偷 `1025`；公主 `1128` |
| 玩家 | 1000 |

NPC 的 `towerId` 必须与 YAML `npcConfigs` 里某个实例的 `towerId` 对上，生成器才会在房间扫描时登记这个实例；实例的 `dialogId` 还要在 `constDialogPart-npc.txt` 里有对应 `DLG`。商店的 3 个格子只登记中间格，左右格由生成器按锚点推导，所以 roomData 里原有的 L/R id（如 `1021`/`1023`）现在只是普通空地，不再参与定位。

### 1.6 Java 侧的代码模板

有些代码模板不在 txt 里，而在 Java 的 `static String` 字段中（带 `▷…◁` 或 `#…​#` 占位）：

| 类 | 生成内容 | 关键点 |
| --- | --- | --- |
| `TowerBitsyMonsterModel` | 每只怪：`SPR` + 实例对话 + 原型对话（写数值、跳 `fun_calculateBattle`） | 实例 id 由 `bitsyBaseId + room + x + y` 组合，自动唯一；变种怪物的 `frameCode` 由 `monsterCategoryConfigs` 的大类提供；有颜色时 `SPR` 末尾写 `COL` |
| `TowerBitsyItemModel` | 每个道具：`ITM` + `DLG dlg_<baseId>`（可带 `COL`） | 对话必须已在 const 片段定义；`color` 为显式 RGB |
| `TowerBitsyDoorModel` | 每扇门：`SPR` + 实例对话 + 原型对话（检查钥匙、扣钥匙、擦除门） | `keyItemId` 在注册时按 `keyBitsyBaseId` 查找；`frameCode` 取门大类，`color` 取对应 key item |
| `TowerBitsyNpcModel` | 每个 NPC 实例：`SPR`（可带 `POS/DLG/COL`） | 单格用 `frameCode`；多格用 `multiPartData.parts`（`suffix`/`offset`/`frameCode`）生成多个 `SPR`，商店以中间格为锚点；`lazyDraw` 不写 `POS`；有 `baseColor` 时按实例顺序写 `COL` |
| `TowerVariantColorPalette` | 由 `baseColor` + `variantOffsets` 计算 PAL 0 额外颜色和 `COL` 索引 | PAL 0 从 index=3 开始；每变种/实例顺序分配，超出 offsets 长度直接报错 |
| `TowerBitsyMapModel` | 每个房间：16×16 地图、UI 边框、道具实例、上下楼 `EXT`、终点 `END` | 游玩区偏移、`EXT` 目标房间的“落脚点”由邻接房间的 ready 楼梯坐标决定 |
| `TowerUiModel` | 每个数字位的 `TIL` 与逐位 `VAR` | 图形是固定 8 行“占位字体”，运行时被 `updateNumberImagesNow` 换成 `source_char_x` |

补充：

- 生成代码带 `# generated from <SimpleClassName>` 注释，可在输出里反查来源；
- tower 模型多用 `▷x◁`，map/item 模板多用 `#x#`，两种写法互不干扰；
- `TowerBitsyMapModel.lazyInitAll()` 会把“本层上楼的出口”连到“下一层下楼的入口”，房间顺序以 `nextRoomBitsyBaseId` 链为准，最后一间（`nextRoomBitsyBaseId: null`）生成 `END dlg_end`。

### 1.7 新增内容 checklist

- **新怪物**：单独怪物在 `monsterConfigs` 加一条；属于已有大类的变种在 `monsterCategoryConfigs` 对应 `variants` 里加一条，新大类则新增 `categoryId` / `frameCode` / `variants`。`towerId` 必须是 `com.mymt.data.MonsterData.monsterMap` 里已有的 id（否则 NPE）→ 在 roomData 里放该 id。
- **新道具**：普通道具在 `itemConfigs` 加一条；钥匙类变种在 `itemCategoryConfigs` 对应大类的 `variants` 里加一条（共用大类 `frameCode`）→ 在 `constDialogPart-item.txt` 加 `DLG dlg_<bitsyBaseId>`（否则拾取时报错）→ 需要加成值时加 `inlineValues` 并在对话里引用 `▷…◁` → 在 roomData 里放 id。
- **新门**：在 `doorCategoryConfigs` 的 `door` 大类 `variants` 加一条，`keyBitsyBaseId` 必须是已注册 item 的 `bitsyBaseId`；颜色自动取该 key 的 `color` → 在 roomData 里放 id。
- **新 NPC**：在 `npcConfigs` 里挑一个同类原型，往 `instances` 加一条（`bitsyBaseId`、`dialogId`、`towerId`）→ 把该 `towerId` 放进 roomData → 在 `constDialogPart-npc.txt` 定义 `dialogId`。如果要新增一类 NPC，则新增一个 `npcConfigs` 原型：单格写 `frameCode`；多格（商店）写 `multiPartData.parts`，每个 part 配 `suffix`、`offsetX`、`offsetY`、`frameCode`，并把实例的 `towerId` 放在锚点格。
- **新楼层**：`roomConfigs` 加一条（`bitsyBaseId`、`nextRoomBitsyBaseId`、11×11 `roomData`），并保证上一层的 `nextRoomBitsyBaseId` 指向它。
- **改 UI 位数/初始值**：改 `playerMemberConfigMap` 与 `globalInlineValues`；同时检查 `constDialogPart.txt` 里 `fun_updateUI_all` 的 `size` 参数是否匹配。

### 1.8 输出顺序与可复现性

之前 `GameDataBuilder` 里几个 Map 是 `HashMap`，其中 `uiModelMap` 的 key 是枚举 `PlayerMemberType`，枚举的 `hashCode` 是 identity hash，**跨 JVM 会变**，于是 `# generated from TowerUiModel` 这一段的顺序每次构建都可能不同（房间/怪物/道具的 Integer/String key 相对稳定，但也不应依赖）。

现在统一改成有序 Map：

- 房间：`TreeMap`，按 `bitsyBaseId`（字符串序，所以 `floor10` 会排在 `floor2` 前面；房间名本身不受影响）；
- 怪物 / 道具 / 门：`TreeMap`，按 `towerId` 数值；
- NPC：`npcModels` 用 `ArrayList` 保留 YAML `npcConfigs` 的原型顺序，实例也按配置顺序生成；`towerId → 实例` 用 `LinkedHashMap`；
- UI 数字图块：`TreeMap` + `Comparator.comparing(PlayerMemberType::name)`，按**字典序**：

  ```
  PLAYER_ATK → PLAYER_BLUE_KEY → PLAYER_DEF → PLAYER_FLOOR → PLAYER_HP
  → PLAYER_LEVEL → PLAYER_MONEY → PLAYER_RED_KEY → PLAYER_YELLOW_KEY
  ```

效果：同样的 YAML + 模板，连续生成两次的文件 **逐字节相同**（实测 SHA256 一致），`git diff` 不会再出现纯顺序噪声。新增模型时也请沿用有序 Map，不要退回 `HashMap`。

### 1.9 楼层来源与 21 层数据

- 当前主数据 `data/tower/BitsyCodeFactoryData.yml` 是 **21 层版**：`roomConfigs` 只有 `floor0` … `floor21`，`floor21.nextRoomBitsyBaseId` 为 `null`，上楼格直接 `END dlg_end`；
- 21 层以上内容（`floor22` ~ `floor26`、16F 老人/冰之灵杖、22F 仙子、22~26 层怪物/NPC）已经从主 YAML 移除；
- 26 层版相对 21 层的增量数据保存在 `data/tower/BitsyCodeFactoryData.26-additions.yml`：只含 22~26 层、16F 老人/22F 仙子实例、三灵杖和补丁，不复制 `floor0`~`floor21`；需要恢复 26 层时把增量合并进主 YAML；
- `endingText` 在主 YAML 和增量文件里各自配置：当前 21 层主数据用冥灵魔王结局，26 增量用魔龙结局；
- id 翻译、缺 13/14 时补上下楼、1013/1014 落脚点都已经体现在 YAML 的 `roomData` 里；`CodeFactory` 里不再有楼层转换逻辑；
- 合并 26 层增量后房间链仍按 `floor0 → floor1 → … → floor26` 线性串起；原作 22~25 层是分支，这里是线性简化；
- 原作 26 层的 3×3 拼图 boss 只保留中心 198 的魔龙，其余格子清空；
- `test1` / `test2` 也写在主 YAML 里（见 1.11）。

21 层版与 24/26 层版的差异见 [docs/21-vs-24-26.md](docs/21-vs-24-26.md)；小偷开路、隐藏楼梯、仙子兑换等特殊地图逻辑见 [docs/special-map-logic.md](docs/special-map-logic.md)。

新增或修改楼层时直接改 YAML 即可，不需要再动 Java 数据源。

### 1.10 缺失 sprite 的占位规则

新补的 NPC/道具/boss 很多没有像素图，统一用 **8×8 全 1 的纯色块**：

```
11111111
11111111
...（8 行）
```

NPC 的占位图写在 YAML `npcConfigs` 原型的 `frameCode`（多格 NPC 写在 `multiPartData.parts[].frameCode`）里（8 行 `11111111`）；道具则写在 item 的 `frameCode` 里。

注意：bitsy 一个 palette 只有 3 个颜色，sprite 用第三个颜色。当前 `PAL 0` 的 sprite 色是白色（255,255,255），所以这些块实际显示为**白色实心块**，不是字面意义的黑色。要显示成黑色，只能把 `PAL 0` 的第三个颜色改成黑色（会同时影响玩家/怪物），或者以后补真正的像素图。

### 1.10.1 NPC 统一图案

同类 NPC 在 YAML 里只维护一份原型图形：

- **Faery**：`faery` 原型的 `frameCode` 供 `starterFaery`、`tradeFaery`、`the22FFairy` 三个实例共用；
- **Elder**：`elder` 原型供 2F/5F/13F/15F/16F 共用；
- **Merchant**：`merchant` 原型供 2F/5F/12F/15F 共用；
- **Shop**：`shop` 原型的 `multiPartData.parts` 固定 3 个 part（`suffix` 为 `L/M/R`，`offsetX` 为 `-1/0/+1`），3F 和 11F 两个实例共用；两个实例都只放中间格，各格位置由 part 的偏移决定。

改图案时只改对应原型的 `frameCode`（多格 NPC 改 `multiPartData.parts[].frameCode`），所有实例自动跟随，不用再逐层同步。

### 1.11 测试模式（test1 / test2）

测试房间也写在 YAML 的 `roomConfigs` 末尾，`bitsyBaseId` 以 `test` 开头：

- `test1`：玩家 `1000` + 各种装备/宝物（71/73/75 剑、76/78/80 盾、30/31 飞羽、33/34/35/36/38/39、201/202/203 灵杖、6~12 钥匙/宝石/药水、32 十字架）；
- `test2`：所有 NPC 实例（3F/11F 商店、2F/5F/13F/15F/16F 老人/商人、仙子、小偷、公主等）；
- `test1` 的 13/1013 → `test2`，`test2` 的 14/1014 回 `test1`，`test2` 的 13 作为 END；
- 玩家起始格由 `test1` 的 `1000` 提供，所以测试模式初始房间就是 `test1`。

`CodeFactory.main` 默认**一次生成两个文件**；也可以用 `-Dtower.test` 只生成其中一个：

- 无参数：`gamedata.bitsy`（floor*，当前 21 层版共 22 个房间 `floor0`~`floor21`）+ `gamedata.test.bitsy`（test1/test2）；
- `-Dtower.test=true`：只生成 `gamedata.test.bitsy`；
- `-Dtower.test=false`：只生成 `gamedata.bitsy`。

测试模式会删掉输出里的 `(save)`，并把标题启动脚本从 `fun_onStart` 改成 `fun_updateUI_all`，因此**不会存/读档**。

运行方式（JVM 参数，IDE 里放到 VM options）：

```powershell
java -cp <classpath> hundun.tool.factory.bitsy.tower.CodeFactory
java -Dtower.test=true -cp <classpath> hundun.tool.factory.bitsy.tower.CodeFactory
```

构建测试包：

```powershell
Copy-Item .\BitsyCodeFactory\data\tower\output\gamedata.test.bitsy .\bitsy-boilerplate\input\gamedata.bitsy -Force
cd .\bitsy-boilerplate
npm run build
```

（当前生成器产物：test 模式 gamedata 约 58.6 KB；普通模式约 354.8 KB。测试模式下所有 NPC 实例的 `POS` 都会落在 `test2`（`tradeFaery` 仍是 lazy draw）；普通模式则仍落在各自楼层。）

---

## 2. 用到的 hack 统计（tower，8.15）

以下清单由 `data/tower/output/gamedata.bitsy` 里实际出现的对话标签反推；当前迁移到 8.15，标签数量待重新生成后统计。

### 2.1 标签 → 来源

| 功能 | 标签（括号形式） | 提供方 |
| --- | --- | --- |
| 对话选择 | `{choice …}` | `@bitsy/hecks/src/dialog choices`（内部会自动引入 long dialog）+ `modifiedHacks/v8/dialog choices ok`（确认键改为 BTN_OK / Z / Enter） |
| 对话框跳转 | `(jump "dlg")`、`(jumpNow "dlg")` | `@bitsy/hecks/src/dialog jump` |
| 立即改房间图形 | `(drawNow …)`、`(eraseAllNow …)` | `../modifiedHacks/v8/edit room from dialog` |
| 按变量擦除整类对象 | `(eraseAllByPointerNow "SPR, 目标变量, 房间变量")` | 同上（本项目在 hack 里追加的扩展） |
| 按对话改图像 | `(imageNow …)` | `../modifiedHacks/v8/edit image from dialog` |
| 数字图块刷新 | `(updateNumberImagesNow "TIL, UI_playerHp_, source_char_, source_char_empty, 6, member_playerHp")` | 同上（本项目在 hack 里追加的扩展） |
| 立即执行 JS | `(jsNow "…")` | `@bitsy/hecks/src/javascript dialog` |
| 存档 | `(save)` | `../modifiedHacks/v8/base-save`（基于 hecks 21.4 save 改造） |
| 读档并跳转 | `(loadAndJump "fun_postLoad")` | 同上（新增） |
| 判断是否有存档 | `{globalVar_saveState = (hasSaveNow)}` | 同上（新增） |
| 对话内嵌图 | `{printTile "UI_Hp"}`、`{printItem "item_yellowKey"}`、`{printSprite …}` | **bitsy 8.15 引擎自带**（`drawTileFunc` / `drawItemFunc` / `drawSpriteFunc`，数据侧标签名不变） |
| 扩展逻辑运算 | `!==`、`&&`、`\|\|`、`%` | `@bitsy/hecks/src/logic-operators-extended`（当前 gamedata 未使用，可去掉） |

7.12 时的标签出现次数（仅作对照）：`jump`×513、`printTile`×40、`printItem`×12、`print`×51、`updateNumberImagesNow`×10、`choice`×7、`jsNow`×4、`eraseAllByPointerNow`×4、`imageNow`×2、`eraseAllNow`×9、`save`×1、`jumpNow`×1、`loadAndJump`×1、`hasSaveNow`×1、`drawNow`×4。

### 2.2 `input/hacks.js`（可直接使用）

```js
import '@bitsy/hecks/src/dialog choices';
import '../modifiedHacks/v8/dialog choices ok';
import '@bitsy/hecks/src/long dialog';
import '@bitsy/hecks/src/dialog jump';
import '../modifiedHacks/v8/edit image from dialog';
import '../modifiedHacks/v8/edit room from dialog';
import '@bitsy/hecks/src/javascript dialog';
import '@bitsy/hecks/src/logic-operators-extended';
import { hackOptions as saveHackOptions } from '../modifiedHacks/v8/base-save';

// 游戏自己用 fun_onStart/hasSaveNow/loadAndJump 控制读档时机，
// 关掉 save hack 的“启动即自动读档”，否则开局面板逻辑会被跳过。
saveHackOptions.loadOnStart = false;
```

注意：

- 这是 tower 工作区的实际配置，不要照抄上游 boilerplate 默认的 `exit-from-dialog` / `gamepad input`；
- 所有自定义脚本都放在 **`modifiedHacks/v8/`**（8.15 专用）；`modifiedHacks/v7/` 只保留作旧版参考，不要再 import；
- `dialog choices` 已经包含 `long dialog`，再显式 import 一次只是无害的重复；
- `dialog choices ok` 覆盖了 `bitsy.dialogChoices.handleInput`：确认键从右方向改成 **BTN_OK（Z/Enter）**，避免右方向确认后残留输入让玩家多走一格；
- `logic-operators-extended` 当前没用上，留着是为了以后写条件；不需要可以删；
- 顺序按 fork 保留：`base-save` 放最后，且 `loadOnStart = false` 必须在 import 之后执行。

### 2.3 `modifiedHacks/v8` 从哪来

`updateNumberImagesNow`、`imageByPointerNow`、`eraseAllByPointer*`、`loadAndJump`、`hasSaveNow` 都不在 `@bitsy/hecks` 里，是本项目在 fork 里改的 hack（**已提交到 git，随 fork 一起版本管理**）：

| 文件 | 在官方版基础上追加/修改 |
| --- | --- |
| `modifiedHacks/v8/edit image from dialog.js` | 以 hecks 21.4 的官方版为底，追加 `updateNumberImagesNow`（把数字按位替换成 `source_char_*` 或空图）、`imageByVarArray*`、`imageV2` |
| `modifiedHacks/v8/edit room from dialog.js` | 以 hecks 21.4 的官方版为底，追加 `eraseAllByPointer`（`addDualDialogTag` 同时生成 `eraseAllByPointerNow`）、`readTileIdAt`、`drawBoxByCondition`、`drawArrayByCondition`、`replaceArray` |
| `modifiedHacks/v8/base-save.js` | 以 hecks 21.4 的 `save` 为底，增加 `sprites_position` 存档项、`loadAndJump`、`hasSaveNow`，并适配 8.x 的 `state.room`；load 后调用 `initRoom` 重建 `state.exits`，修复读档后楼梯无反应 |
| `modifiedHacks/v8/dialog choices ok.js` | 覆盖 `dialogChoices.handleInput`：选项确认键从右方向改为 `BTN_OK`（Z/Enter），并设置 `isIgnoringInput` |
| `modifiedHacks/helpers/hundun-toolkit.js` | 通用的变量/数组/指针工具，供 v8 自定义 hack 使用 |

这些基于上游 hack 改写的文件，头部注释都有一节 `本项目改动（hundun）`，列出相对官方版的差异。

tower 现在使用 `@bitsy/hecks` **21.4.0**（`package-lock.json` 已锁）和 Bitsy **8.15** 引擎。`modifiedHacks/v7` 是按 20.2.5 / 7.12 写的，只作迁移参考。

> 这些文件都在 `bitsy-boilerplate/modifiedHacks/` 里、被 git 跟踪，换机器/重新 clone 不会丢。

---

## 3. 用 bitsy-boilerplate 导出可执行程序（8.15 路线）

### 3.0 当前配置

| | tower 工作区 | 说明 |
| --- | --- | --- |
| `bitsy-paths.json` | 12 个 8.x 文件（拆出 input/soundchip/graphics/world/sound） | 已从 `main` 恢复 |
| `input/template.html` | 8.15 导出模板 | 由 `npm run fetch-bitsy` 获取，gitignore |
| `modifiedHacks` | `v8/` | tower 当前使用；`v7/` 只保留参考 |
| `@bitsy/hecks` | 21.4.0（`package-lock.json` 已锁） | 已从 `main` 恢复并安装 |
| bitsy 引擎 | 8.15 | 从 `le-doux/bitsy@main` 下载 |
| 状态 | ⏳ 迁移中 | 需重新生成 gamedata 后再完整构建 |

`bitsy-boilerplate` 的 `fetch-bitsy-source.mjs` / `bitsy-paths.json` / `package.json` / `package-lock.json` 已恢复为 `main` 的 8.x 版本；`fetch-bitsy-source.mjs` 的 `latest` 从旧的 `master` 改为当前默认分支 `main`。

### 3.1 首次准备

（仓库还没 clone 的话：`git clone https://github.com/hundun000/bitsy-boilerplate.git`，然后切到 tower 工作分支。）

```powershell
cd .\bitsy-boilerplate

# Node 18/20；安装 8.x 依赖（hecks 21.4.0）
# npm ci 的 postinstall 会自动执行 fetch-bitsy
npm ci

# 如果 postinstall 被跳过或需要重新拉取引擎/模板：
npm run fetch-bitsy
```

几点：

- **Node 18 / 20**（`.nvmrc` 为 `v18.20.4`；实测 18.20.4）。脚本用的是 `import ... assert { type: "json" }`，Node 23+ 已移除该语法，会在 `npm i` / `npm run build` 时报 `SyntaxError: Unexpected identifier 'assert'`；目前不要用 Node 24 构建（除非把脚本里的 assert 改掉）；
- Windows 上装的是 **nvm-windows**，它**不读取 `.nvmrc`**：`nvm use` 必须带版本号（如 `nvm use 18.20.4`）；切换通常需要管理员权限；
- `npm ci` 会按 `package-lock.json` 装 `hecks 21.4.0` / `rollup 3.26.3`；
- `npm run fetch-bitsy` 如果发现已有 `input/template.html` 会询问是否覆盖；要从 7.12 迁到 8.15 就答 Yes；
- 完成后自检：`.working/bitsy/scripts/world.js` 里应有 `major: 8` / `minor: 15`；`input/template.html` 应包含 `@@I/@@P/@@G/@@W/@@O` 这些 8.x 占位符。

### 3.2 放入 gamedata 和标题

```powershell
Copy-Item .\BitsyCodeFactory\data\tower\output\gamedata.bitsy .\bitsy-boilerplate\input\gamedata.bitsy -Force
Set-Content .\bitsy-boilerplate\input\title.txt "Bitsy Tower" -NoNewline
```

（`title.txt` 是浏览器标签页标题；生成器不写它。）

### 3.3 写 `input/hacks.js`

用 2.2 的内容整体替换。当前 tower 工作区已经是这份配置，通常不用改（改了就提交，别只留在工作区）。

### 3.4 构建

```powershell
cd .\bitsy-boilerplate
npm run build
```

- 先 rollup 把 hack 打包成 `.working/hacks.js`；
- 再把 bitsy 8.15 脚本、gamedata、字体、CSS、hack 全部内联进 `output/index.html`；
- 当前 gamedata 仍是 7.12 生成物（迁移后尚未重新生成），构建前请先按 3.8 重新生成并复制；最终大小以 8.15 产物为准。

开发时可以用 `npm start` 进入 watch：改 `input/` 会自动重建。

### 3.5 验证

1. 用本地 HTTP 服务打开（避免 `file://` 下 localStorage/字体行为不一致）：

   ```powershell
   cd .\bitsy-boilerplate\output
   npx serve .        # 或 python -m http.server 8000
   ```

2. 产物自检（8.15 特征）：

   ```powershell
   Select-String -Path output\index.html -Pattern 'minor: 15,', 'function drawTileFunc'
   Select-String -Path output\index.html -Pattern 'function printTileFunc'   # 应无结果（7.x 的旧名）
   ```

3. 开局面板：HP 1000、ATK 10、DEF 10、金币 0、层数 0、等级 0、三色钥匙各 1；
   无存档时应显示 `Start as new game.`。
4. 走一步、撞怪：能赢时先出现 `Fight / View / Leave` 选择（`View` 显示 HP/攻/防/金币与战斗预测后返回选择，`Fight` 直接结算，`Leave` 不战斗）；打不过时直接显示敌人数值、`You will not win.` 和预计需要的 HP，读完自动结束。
5. 上一层/下一层时触发 `(save)`；刷新页面后 `fun_onStart` 应出现 `Has save.` 的 `load / new` 选择。
6. 打开 DevTools Console，确认没有 `Invalid function` / 未定义变量 / 找不到 dialog 之类报错。

### 3.6 发布

- 只需要 `output/index.html` 一个文件（单文件游戏）。
- 若在 `input/template.html` 里引用了外部音频/图片，需要把那些资源一起复制到 `output/`（模板里的相对路径原样保留）。
- 每次改完 YAML 后要重跑 Java 生成器，再**重新复制** gamedata 到 boilerplate（watch 只监听 `input/`，不会回到 `BitsyCodeFactory` 取文件）。

### 3.7 常见问题（8.15）

| 现象 | 原因 / 处理 |
| --- | --- |
| `npm i` / `npm run build` 报 `Unexpected identifier 'assert'` | 用了 Node 23+：脚本里的 JSON import 断言已被移除。切到 Node 18/20，例如 `nvm use 18.20.4` |
| 想按旧 `.nvmrc` 用 Node 12 | 不行：`build-hacks` 的 rollup 3 要求 Node >= 14.18，12 上会报 `Cannot find module 'node:process'`（只有 `node index.mjs` 能单独跑）；`.nvmrc` 已改为 18.20.4 |
| `nvm use` 报 `Invalid version.` | 这是 nvm-windows，不支持 `.nvmrc`；必须写版本，如 `nvm use 18.20.4` |
| `nvm use` 报“没有足够的权限”，随后 `node` / `npm` 找不到了 | nvm-windows 切换要重建 `nodejs` 链接，需要管理员权限；用管理员 PowerShell 再执行 `nvm use 18.20.4`。不想提权的话，只在当前会话指定版本：`$env:Path = "$env:NVM_HOME\v18.20.4;" + $env:Path`，然后 `node -v` / `npm run build` |
| 不想动 nvm，只想构建 | 同上，会话级 PATH 指向任意已安装版本（8.15 构建用 18/20）；关掉终端即恢复 |
| `npm i` 卡在 “template.html already exists” | 已有模板；想保留就答 No，想用 8.15 模板就答 Yes |
| `fetch-bitsy` 后产物里仍是 7.12 / 没有 `drawTileFunc` | `.working`、`input/template.html` 被 gitignore，旧文件不会自动清；删掉后重跑 `npm run fetch-bitsy` |
| `npm run build` 报 `ENOENT ... input/template.html` | 先跑 `npm run fetch-bitsy`（8.x 直接抓 GitHub，不再依赖本地 `editor/`、`dev/`） |
| 页面白屏、Console 报找不到 `bitsy` | `.working/hacks.js` 没生成；先 `npm run build-hacks` 看 rollup 报错 |
| 对话里显示 `▷…◁` | 生成器漏了值：回 `BitsyCodeFactory` 查 YAML / 模板 / 自检命令 |
| 点拾取就报错、或对话不弹出 | 该 item/NPC 引用的 `dlg_*` 不存在（见第 4 节） |
| 改了房间但游戏没变 | gamedata 没重新生成 / 没重新复制 / 浏览器缓存 / 旧 localStorage 存档 |
| 想清掉测试存档 | DevTools → Application → Local Storage 删 `snapshot`，或临时把 `saveHackOptions.clearOnStart` 设成 `true` |
| 打开游戏逻辑错乱 | 先确认没有把 `output/gamedata.bitsy` 再塞回 bitsy 编辑器改过：编辑器会清掉自定义标签，生成物只应来自 YAML + 模板 |

### 3.8 生成器本身怎么跑

`build.gradle` 没有 application 插件，所以没有 `gradle run`。目前的做法是：

- 用 IntelliJ IDEA 打开 `BitsyCodeFactory`，运行 `hundun.tool.factory.bitsy.tower.CodeFactory#main`，Working directory 设为模块根目录（代码里用的是相对路径 `data/tower/...`）；
- 默认一次输出两个：`data/tower/output/gamedata.bitsy`（floor*，当前 21 层版 `floor0`~`floor21`）和 `data/tower/output/gamedata.test.bitsy`（test1/test2，见 1.11）；
- 只想生成一个时加 `-Dtower.test=true/false`。

如果要在命令行跑，可以给 `build.gradle` 加一个 `JavaExec` 任务（可选）：

```gradle
tasks.register('runTower', JavaExec) {
    classpath = sourceSets.main.runtimeClasspath
    mainClass = 'hundun.tool.factory.bitsy.tower.CodeFactory'
}
```

另外注意：`build.gradle` 已改用 `mavenCentral()`，lombok 为 1.18.34；source/target 是 Java 11，实测用 JDK 17 构建也可以。

### 3.9 8.x 迁移记录

已完成：

- `bitsy-boilerplate` 的 `fetch-bitsy-source.mjs` / `bitsy-paths.json` / `package.json` / `package-lock.json` 恢复为 `main` 的 8.x 版本；`fetch-bitsy-source.mjs` 的 `latest` 指向 `main`；
- 引擎更新到 **8.15**（`.working/bitsy/scripts/world.js` 为 `major: 8 / minor: 15`），`@bitsy/hecks` 更新到 **21.4.0**；
- `input/template.html` 换成 8.15 导出模板；
- `input/hacks.js` 改用 `modifiedHacks/v8`；
- `modifiedHacks/v8/edit image from dialog.js`、`edit room from dialog.js` 以 hecks 21.4 官方版为底重新合并，修复 `bitsy.curRoom` → `bitsy.state.room`、补 `getImageData/setImageData` 导入和 `drawRoom` 刷新；
- 新增 `modifiedHacks/v8/base-save.js`：以 hecks 21.4 `save` 为底，保留 `sprites_position`、`loadAndJump`、`hasSaveNow`；load 后调用 `initRoom` 重建 exits，修复读档后楼梯无反应；
- `BitsyCodeFactory` 的 `GameDataTemplate.txt` 头改为 `# BITSY VERSION 8.15`；
- 本地 `bitsy-boilerplate/editor/`、`dev/` 仍是旧 7.12 缓存，8.15 构建不再依赖它们（`fetch-bitsy` 直接从 GitHub 取），可以删除。

待完成（需要重新生成并运行验证）：

- 用 `CodeFactory` 重新生成 `gamedata.bitsy` / `gamedata.test.bitsy`，确认 8.15 解析通过；
- 复制到 boilerplate 后 `npm run build`，更新第 2 节的标签统计和第 3 节的实际产物大小；
- 运行游戏检查开局面板、战斗、商店、存读档、NPC/怪物位置；
- 视需要把这次迁移提交到独立分支（不要和 7.12 的可构建状态混在一起）。

---

## 4. 已知缺口 / 下一步

以下是按当前 `gamedata.bitsy` 实际检查出的问题，接续开发时优先处理：

> 同步检查时发现：`tower2` 旧提交里的 `input/gamedata.bitsy` 把 EXT 的上下楼方向写反了（走进上一层却触发 `fun_downstair`），存档对话也是旧版。当前文件仍是 7.12 生成物（354,806 字节），8.15 重新生成后会再覆盖。以后一律以 `CodeFactory` 的输出为准；`input/gamedata.bitsy` 虽然被 git 跟踪，但它只是生成物，不要手改。

**本轮已补**（逻辑对照 `MagicTower` 原版）：

- 盾牌三件套对话 `dlg_ironShield` / `dlg_steelShield` / `dlg_holyShield`（DEF +10 / +30 / +120）；
- 商店/老人/商人数值按原版 `ShopUtil` 对齐：3F 25 金币（800 HP / 4 ATK / 4 DEF）、11F 100 金币（4000 HP / 20 ATK / 20 DEF）、5F 老人 100/30/30 exp、5F 商人钥匙 10/50/100、13F 老人 270/95/95 exp；
- **12F 商人改为“收购钥匙”**：玩家卖黄/蓝/红钥匙，分别得 7/35/70 金币（之前误做成卖钥匙）；
- 2F 老人/商人：分别给钢剑 +30 ATK、钢盾 +30 DEF（一次性 flag）；
- 4F 小偷：第一次对话设置 `member_playerThiefStage` 并 `drawNow` 打开 2F 的门；拿到星光神榔后再对话，打开 18F 的通路；
- 16F 老人（26 增量）：给冰之灵杖（`item_iceWand`，201）；18F 公主：给 1 把红钥匙；22F 仙子（26 增量）：+30 ATK；
- **一次性提升/给道具的 NPC 给完会消失**（和仙子一样 `eraseAllNow` 自己）：21 层主数据保留 2F 老人/商人、15F 老人/商人、18F 公主；16F 老人/22F 仙子属于 22 层以后内容，已移到 26 层增量文件。5F/13F 老人、5F/11F/12F 商店是可重复商店，不消失。
- 宝物 flag：圣光徽（`member_playerHasForecast`）、风之罗盘（`member_playerHasJump`）、星光神榔（`member_playerHasHammer`）；炎/心/冰之灵杖只保留在 26 层增量；
- 主 YAML 是 **21 层版**：`floor0`~`floor21`，`floor21.nextRoomBitsyBaseId: null`；26 层增量在 `BitsyCodeFactoryData.26-additions.yml`；
- **21 层版裁剪**：主 YAML 已移除 22~26 层、16F 老人/冰之灵杖、22F 仙子；无实例的怪物/门不再输出原型；详见 [docs/21-vs-24-26.md](docs/21-vs-24-26.md)；
- 新增道具：小/大飞羽、圣水瓶、圣光徽、风之罗盘、钥匙盒、星光神榔、金块；炎/心/冰之灵杖保留在 26 层增量；
- 新增 boss：188 血影、198 魔龙（属于 22 层以后内容，主 YAML 不包含；26 层增量保留）；战斗现在会同时结算 **exp**，老人商店的 exp 消费可用；
- **战斗加速**：能赢时撞怪先出 `Fight / View / Leave` 菜单；`View` 才显示敌人数值和 HP 消耗预测并返回菜单；`Fight` 直接结算，`Leave` 不战斗；打不过时直接显示敌人数值、`You will not win.` 和预计需要的 HP，读完自动离开；
- **怪物变种**：`monsterCategoryConfigs` 现在有 `slime` / `bat` / `skeleton` / `wizard` / `guard` / `warrior` / `swordsman` / `lord` / `leader` / `monster` / `shadow` 十一个大类；每类共用一份 `frameCode`，变种保留自己的 `bitsyBaseId`、数值和战斗名；单独怪物只剩 `demonDragon`。
- **变种颜色**：`spriteVariantColorConfig` 提供全局怪物基础色和逐通道 RGB 偏移（可改色相）；所有怪物大类共用基础色，`slime` 的三个变种为绿/红/黑；钥匙在 `itemCategoryConfigs` 里共用一份 `frameCode`、用 `color` 区分黄/蓝/红；药水/宝石在 `itemConfigs` 里用 `color` 指定颜色；所有门在 `doorCategoryConfigs` 里共用一份 `frameCode`，颜色复用对应钥匙；相同 RGB 复用同一个 `COL`，当前共 12 个额外颜色（`PAL 0` 共 15 色）；`elder` / `merchant` / `shop` 仍用各自 `baseColor`。
- NPC 原型的图案都集中在 YAML `npcConfigs`（单格 `frameCode`，多格 `multiPartData.parts[].frameCode`）里（见 1.10.1）；仍用 8×8 纯色块的主要是道具、公主/小偷、boss（见 1.10）。
- **NPC 改为 YAML 管理**：`constSpritePart.txt` 只保留玩家 `A`；仙子/老人/商人/商店/小偷/公主的 `SPR` 全部由 `npcConfigs` 生成。同类 NPC 共用原型图形；商店的 L/M/R 是 `multiPartData` 的三个 part，两个商店实例共用这三格图形；11F 商店也统一为 L 在左、R 在右。

剩余问题 / 已知简化：

1. **占位图不是字面黑色**：bitsy sprite 用 palette 第三色，当前 `PAL 0` 是白色，所以占位块显示为白色实心块。要纯黑只能改 palette（会影响所有 sprite），或补真正像素图。
2. **22~25 层分支被线性化**：原作 22 层有 301/302 两个出口、24/25 层各自回 22；现在按 `floor22 → floor23 → floor24 → floor25 → floor26` 单链串起，`301/302/305` 当上楼、`303/304` 当下楼。要还原分支需要扩展房间模型支持多出口。
3. **L / J 功能还没接 UI**：圣光徽/风之罗盘现在只是设置 flag，没有按 L 查看怪物、按 J 跳层的键处理；要做得加 custom keyhandler + 面板/对话。
4. **部分宝物只有提示/flag**：炎/心/冰之灵杖目前只提示并置 flag，封印/最终结局没有分支；星光神榔只用于 4F 小偷开 18F 路。
5. **特殊怪物伤害未实现**：原版的白衣武士（扣当前 1/4 HP）、灵法师（1/3 HP）目前仍按普通攻防公式结算。
6. **未映射 id 当空地**：119/129、181~197/199 等按空地处理；198 保留为魔龙。原作这些是装饰/拼图，若要还原需要单独映射。
7. **逐位变量未使用**：`member_playerHp_0..5` 等由 `TowerUiModel` 生成但没人读写，UI 数字实际由 `updateNumberImagesNow` 直接换图。清理或启用都行，注意别和旧存档混淆。
8. **版本**：gamedata 头已改为 `8.15`；boilerplate 的引擎/hecks 也按 8.15 / 21.4.0 迁移，但还需要重新生成 gamedata 并运行验证（见 3.9）。

补充：`data/tower/output/gamedata.bitsy` 被 `.gitignore` 忽略，克隆后需要先跑生成器，或从已有输出复制。
