# 需要特殊处理的地图逻辑

范围：bitsy tower 主 YAML 当前是 21 层版。这里列的是“不是单纯换房间/换贴图，而是会改地图、改 NPC、改可达性”的逻辑。

## 1. 已经实现的地图变更

| 逻辑 | 位置 | 触发条件 | 实际改动 |
| --- | --- | --- | --- |
| 小偷打开 2F 墙 | 4F 小偷 | `member_playerThiefStage == 0`，第一次对话 | `(drawNow "TIL, source_char_empty, 5, 10, room_floor2")`，把 2F 的 (5,10) 变成空地 |
| 小偷打开 18F 隐藏通路 | 4F 小偷 | `member_playerThiefStage == 1` 且 `member_playerHasHammer == 1` | 把 18F 的 (9,12)、(9,13) 变成空地 |
| 门/钥匙 | 门 sprite 对话 | 持有对应 key item | 扣 1 把钥匙，`eraseAllByPointerNow "SPR"` 移除门 sprite |
| 仙子替换 | 序章/初始仙子 | 第一次和仙子对话 | `eraseAllNow` 初始仙子，`drawNow` 交易仙子 |
| 十字架兑换 | 交易仙子 | `member_playerHasFaeryCross > 0` 并选择 Yes | 清十字架，ATK/DEF 乘 4/3 后向上取整；当前**没有加 HP** |
| 18F 公主 | 18F 公主 | `member_playerGotPrincessGift == 0` | 给 1 把红钥匙，移除公主 sprite |
| 2F 老人/商人 | 2F NPC | 对应 `Got2FSword` / `Got2FShield` 为 0 | 加 ATK/DEF 30，移除 NPC |
| 16F 老人（26 增量） | 16F 老人 | `member_playerHasIceWand == 0` | 给冰之灵杖，移除老人；**26 增量无 25 分钟条件** |
| 22F 仙子（26 增量） | 22F 仙子 | `member_playerGot22FBlessing == 0` | 加 30 ATK，移除仙子；**不是三灵杖兑换逻辑** |
| UI 十字架 | `fun_updateUI_all` | `member_playerHasFaeryCross` | `imageNow` 切换 `tile_playerFaeryCross` 的图 |
| 战斗菜单 | 怪物对话 | 撞怪 | 21 层版只保留 `Fight / View / Leave`；主 YAML 不包含 22 层以后地图 |

这些逻辑的公共点：大多靠 `drawNow` / `eraseAllNow` 在运行时改 `room` 的 tilemap 或 sprite，不是改静态 gamedata。

## 2. 21 层版必须额外条件化/补的内容

### 2.1 16F 老人的时间条件与版本归属

- 原作 24 层版：16F 神秘老人只在 **25 分钟内到达 16F** 时出现，给冰之灵杖；
- 主 YAML（21 层版）已移除 `floor16` 的 `1626` 格、`the16FElder` 实例和 `iceWand` 道具，因此不会再泄漏到 21 层；
- 26 层增量仍保留 16F 老人和冰之灵杖，但**没有 25 分钟条件**；恢复 26 层版时需要补计时/条件判断。

### 2.2 20F 上楼与十字架/仙子门槛

- 原作 21 层版：19F 击败冥灵魔王后，20F 没有上 21F 的楼梯；把十字架交给仙子提升能力后，21F 才可进入；
- 当前 bitsy：`floor20` 静态有 `13` 上楼和 `1013` 落脚点，房间链直接 `floor20 → floor21`；
- 需要把 20F 的上楼做成条件开放（例如预置墙/隐藏格，十字架兑换后 `drawNow` 打开；或预置 EXT 但用事件解锁）。

### 2.3 18F/19F 楼梯与公主对话

- 原作：18F 救出公主、与公主对话后，通往 19F 的楼梯才开启；
- 当前 bitsy：`floor18` 的 `13` 上楼和 `1013` 落脚点一直在，公主只给红钥匙；
- 需要给 18F→19F 的楼梯加前置条件，或在公主对话里 `drawNow` 楼梯/空地。

### 2.4 21F 最终 BOSS 与结局

- 原作 21 层版最终 BOSS 是 **冥灵魔王**（59），在 21F 击败后结束；
- 当前 bitsy 的 `floor21` roomData 没有 `59`；`59` 只出现在 19、23、24、25、26 层；
- 主 YAML 的 `floor21.nextRoomBitsyBaseId` 为 `null`，上楼格变成 `END dlg_end`，因此会在没有 21F 最终 BOSS 的情况下直接结束；
- 需要补 21F 的冥灵魔王放置/战斗和 21 层版结局文本（`dlg_end` 已由 `endingText` 配置，但 BOSS 本身还缺）。

### 2.5 三灵杖与 22F/23F 仙子兑换

- 原作 24 层版：
  - 16F 老人给冰之灵杖；
  - 22F 仙子要求找齐冰/心/炎三灵杖；
  - 23F 花门进入地下层；
  - 带齐三灵杖并和仙子对话 → 血影；未带齐 → 魔龙；
- 当前 bitsy：
  - `iceWand` / `fireWand` / `heartWand` 的 item 对话只设置 `member_playerHas*Wand`；
  - 22F 仙子只加 30 ATK，不检查三灵杖，也不切换 BOSS；
  - `bloodShadow`（188）在当前 roomData 中没有实际放置，`demonDragon`（198）在 26F；
- 这些属于 22 层以后内容，主 YAML 不包含；恢复 26 层版时需要重写 22F 仙子/23F 花门/BOSS 选择逻辑。

### 2.6 22~25 层分支楼梯

- 原作 22F 有 301（→24F）、302（→25F）；24F 有 303（→22F）；25F 有 304（→22F）；24F 有 305（→26F）；
- 当前 bitsy 把这些拉直成 `floor22 → floor23 → floor24 → floor25 → floor26`，`301~305` 没有实际映射；
- 21 层主 YAML 不涉及；恢复 26 层版时要扩展房间模型支持多出口，或继续用线性简化。

### 2.7 指南针/圣光徽面板

- `compass` 只设置 `member_playerHasJump`，没有楼层跳跃面板；
- `holyLight` 只设置 `member_playerHasForecast`，但战斗 `View` 一直可用，没有“先拿圣光徽才能看预测”的门槛；
- 这两个是 UI/输入层逻辑，不是单纯地图格；需要额外的面板和按键处理。

### 2.8 地图改动的存档持久化

- `drawNow` 改的是运行时 tilemap；save hack 只保存 room/position、inventory、variables、item 放置和 sprite 位置，**不保存 tilemap**；
- 因此小偷打开的 2F/18F 墙，在 `load_game()` 重新解析 gamedata 后会恢复成墙；
- 变量 `member_playerThiefStage == 2` 会保存，读档后小偷说“路已经打开”，但地图实际没开；
- 需要二选一：
  1. 扩展 save hack，保存被改过的 tilemap；或
  2. 读档后按 `member_playerThiefStage` / 其他 flag 重放 `drawNow`。
- 同理，任何运行时 `drawNow` 生成/移除的楼梯、墙、NPC 都要考虑读档重放。

## 3. 动态生成楼梯的技术限制

bitsy 的房间出口 `EXT` 是 gamedata 里的静态行；运行时 `drawNow` 只能改 tile 图像，不能凭空创建新的 `EXT`。所以“生成楼梯”通常要这样做：

1. 在 roomData 里预置好 `EXT` 和目标楼层；
2. 用墙/装饰/不可达布局把入口挡住；
3. 事件发生后用 `drawNow` 把挡路格改成空地，或把落脚格改成 `1013/1014`；
4. 不要试图只画一个 `13/14` tile 就得到出口——那只是图像，不会新增 `EXT`。

当前 `TowerBitsyMapModel` 是根据 `13/14` 与 `1013/1014` 的坐标生成 `EXT`，所以 21 层版的“隐藏楼梯”应优先采用“预置 EXT + 事件开路”，而不是运行时生成 EXT。

## 4. 建议处理优先级

1. 16F 老人/冰之灵杖已从主 YAML 移除；恢复 26 层增量时再补 25 分钟条件；
2. 补 21F 冥灵魔王与 21 层结局；
3. 20F 上楼 + 十字架/仙子门槛；
4. 18F 公主对话后开放 19F 楼梯；
5. 地图改动的读档重放（小偷 2F/18F 墙）；
6. 指南针/圣光徽面板；
7. 恢复 26 层版时再做三灵杖/22F 仙子/23F 花门/22~25 分支/26F 3×3 BOSS。
