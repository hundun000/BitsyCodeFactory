package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import hundun.tool.factory.bitsy.AbstractGameDataBuilder;
import hundun.tool.factory.bitsy.tower.TowerBitsyDoorModel.DoorInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerBitsyMapModel.ItemInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerBitsyMonsterModel.MonsterInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerBitsyNpcModel.NpcInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerConfig.RoomConfig;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author hundun
 * Created on 2022/04/16
 */
@Slf4j
public class GameDataBuilder extends AbstractGameDataBuilder {

    public GameDataBuilder() {
        skipConstPart = false;
    }
    
    private Map<String, TowerBitsyMapModel> mapModels = new TreeMap<>();
    
    private Map<Integer, TowerBitsyItemModel> itemModels = new TreeMap<>();
    @Getter
    private Map<Integer, List<ItemInstanceInfo>> itemInstancesMap = new TreeMap<>();
    
    private Map<Integer, TowerBitsyMonsterModel> monsterModels = new TreeMap<>();
    @Getter
    private Map<Integer, List<MonsterInstanceInfo>> monsterInstancesMap = new TreeMap<>();
    private Map<Integer, TowerBitsyDoorModel> doorModels = new TreeMap<>();
    @Getter
    private Map<Integer, List<DoorInstanceInfo>> doorInstanceInfoMap = new TreeMap<>();
    
    
    @Getter
    private Map<PlayerMemberType, TowerUiModel> uiModelMap = new TreeMap<>(Comparator.comparing(PlayerMemberType::name));
    
    private List<TowerBitsyNpcModel> npcModels = new ArrayList<>();
    private Set<String> npcInstanceBitsyBaseIds = new HashSet<>();
    /**
     * roomData 里的 towerId → NPC 实例。NPC 原型和实例都来自 YAML 的 npcConfigs。
     */
    private Map<Integer, NpcInstanceInfo> npcInstanceInfoMap = new LinkedHashMap<>();
    
    private StringBuilder playerStarterItemText;
    
    public void registerNpcModel(TowerBitsyNpcModel npcModel) {
        for (NpcInstanceInfo instanceInfo : npcModel.getInstances()) {
            if (instanceInfo.getBitsyBaseId() == null || instanceInfo.getBitsyBaseId().isBlank()) {
                throw new RuntimeException("npc instance bitsyBaseId must not be blank");
            }
            if (instanceInfo.getTowerId() == 0) {
                throw new RuntimeException("npc instance " + instanceInfo.getBitsyBaseId() + " towerId must not be 0");
            }
            if (!npcInstanceBitsyBaseIds.add(instanceInfo.getBitsyBaseId())) {
                throw new RuntimeException("duplicated npc instance bitsyBaseId = " + instanceInfo.getBitsyBaseId());
            }
            NpcInstanceInfo previous = npcInstanceInfoMap.put(instanceInfo.getTowerId(), instanceInfo);
            if (previous != null) {
                throw new RuntimeException("duplicated npc towerId = " + instanceInfo.getTowerId());
            }
        }
        npcModels.add(npcModel);
    }
    
    public void registerMonsterModel(TowerBitsyMonsterModel monsterModel) {
        monsterModels.put(monsterModel.getTowerId(), monsterModel);
        monsterInstancesMap.put(monsterModel.getTowerId(), new ArrayList<>());
    }
    
    public void registerItemModel(TowerBitsyItemModel itemModel) {
        itemModels.put(itemModel.getTowerId(), itemModel);
        itemInstancesMap.put(itemModel.getTowerId(), new ArrayList<>());
        if (itemModel.getInlineValues() != null) {
            globalReplaceMap.putAll(itemModel.getInlineValues());
        }
    }
    
    public void registerDoorModel(TowerBitsyDoorModel model, String keyBaseId) {
        
        boolean keyItemValid = false;
        for (var itemModel : itemModels.values()) {
            if (itemModel.getBitsyBaseId().equals(keyBaseId)) {
                // lazyInti KeyItemId
                model.setKeyItemId(itemModel.getItemId());
                keyItemValid = true;
                break;
            }
        }
        if (!keyItemValid) {
            String msg = "not found keyBaseId = " + keyBaseId + " for door = " + model.getBitsyBaseId();
            throw new RuntimeException(msg);
        }
        doorModels.put(model.getTowerId(), model);
        doorInstanceInfoMap.put(model.getTowerId(), new ArrayList<>());
    }
    
    public void registerMap(RoomConfig roomConfig) {
        String roomBaseId = roomConfig.getBitsyBaseId();
        String nextRoomBaseId = roomConfig.getNextRoomBitsyBaseId();
        
        
        if (roomConfig.getInlineValues() != null) {
            globalReplaceMap.putAll(roomConfig.getInlineValues());
        }
        
        TowerBitsyMapModel mapModel = new TowerBitsyMapModel(roomBaseId, nextRoomBaseId);
        
        var rawFloorData = new int[TowerBitsyMapModel.MAP_WIDTH][TowerBitsyMapModel.MAP_HEIGHT];
        String[] lines = roomConfig.getRoomData().split("\n");
        for (int i = 0; i < lines.length; i++) {
            String[] cells = lines[i].split(", ");
            for (int j = 0; j < cells.length; j++) {
                rawFloorData[j][i] = Integer.valueOf(cells[j]);
            }
        }
        /*
         * switch (id) {
                    case 0:     // 玩家移动

                    case 25:    // [对话] 小偷
                    case 27:    // [对话] 商人
                    case 28:    // [对话] 公主
                        
                    case 30:    // [道具] 小飞羽
                        MsgUtil.displayMessage("得到 小飞羽 等级提升一级 ！");
                    case 31:    // [道具] 大飞羽
                        MsgUtil.displayMessage("得到 大飞羽 等级提升三级 ！");
                    case 32:    // [宝物] 幸运十字架
                        MsgUtil.displayMessage("【幸运十字架】 把它交给序章中的仙子，可以将自身的所有能力提升一些（攻击、防御和生命值）。");
                    case 33:    // [宝物] 圣水瓶
                        MsgUtil.displayMessage("【圣水瓶】 它可以将你的体质增加一倍（生命值加倍）。");
                    case 34:    // [宝物] 圣光徽
                        MsgUtil.displayMessage("【圣光徽】 按 L 键使用 查看怪物的基本情况。");
                    case 35:    // [宝物] 风之罗盘
                        MsgUtil.displayMessage("【风之罗盘】 按 J 键使用 在已经走过的楼层间进行跳跃。");
                    case 36:    // [道具] 钥匙盒
                        MsgUtil.displayMessage("得到 钥匙盒 各种钥匙数加 1 ！");
                    case 38:    // [宝物] 星光神榔
                        MsgUtil.displayMessage("【星光神榔】 把它交给第四层的小偷，小偷便会用它打开第十八层的隐藏地面（你就可以救出公主了）。");
                    case 39:    // [道具] 金块
                        MsgUtil.displayMessage("得到 金块 金币数加 300 ！");
                        break;
                    
                        LvMap[currentFloor][y][x] = 0;
                        playerBean_1.move(x, y);
                        MTGame.playerBean_1.setDefend(MTGame.playerBean_1.getDefend() + 10);
                        MsgUtil.displayMessage("");
                        break;
                    case 115:   // 可通过的护栏
                        LvMap[currentFloor][y][x] = 0;
                        playerBean_1.move(x, y);
                        break;
                    case 119:   // 同 case 1:
                    case 129:   // 同 case 1:
                        LvMap[currentFloor][y][x] = 0;
                        playerBean_1.move(x, y);
                        break;
                    case 188:
                        if (ForecastUtil.forecast(MonsterData.monsterMap.get(id)).equals("???")
                                || Integer.parseInt(ForecastUtil.forecast(MonsterData.monsterMap.get(id))) >= playerBean_1.getHp()) {
                            return;
                        } else {
                            new BattleUtil(id, x, y);
                        }
                        break;
                    case 202:   // [宝物] 炎之灵杖
                        MsgUtil.displayMessage("得到 炎之灵杖");
                        LvMap[currentFloor][y][x] = 0;
                        playerBean_1.move(x, y);
                        break;
                    case 203:   // [宝物] 心之灵杖
                        MsgUtil.displayMessage("得到 心之灵杖");
                        LvMap[currentFloor][y][x] = 0;
                        playerBean_1.move(x, y);
                        break;
                    case 301:   // 22层 到 24层
                        currentFloor += 2;
                        playerBean_1.move(5, 1);
                        break;
                    case 302:   // 22层 到 25层
                        currentFloor += 3;
                        playerBean_1.move(1, 5);
                        break;
                    case 303:   // 24层 到 22层
                        currentFloor -= 2;
                        playerBean_1.move(5, 9);
                        break;
                    case 304:   // 25层 到 22层
                        currentFloor -= 3;
                        playerBean_1.move(9, 5);
                        break;
                    case 305:   // 24层 到 26层
                        currentFloor += 2;
                        playerBean_1.move(5, 10);
                        break;
         * 
         */
        TowerTile[][] towerTiles = new TowerTile[TowerBitsyMapModel.MAP_WIDTH][TowerBitsyMapModel.MAP_HEIGHT];
        for (int row = 0; row < TowerBitsyMapModel.MAP_HEIGHT; row++) {
            for (int col = 0; col < TowerBitsyMapModel.MAP_WIDTH; col++) {
                int towerId = rawFloorData[col][row];
                switch (towerId) {
                    case 1:     // 砖墙
                    case 5:     // 石块
                    case 15:    // 不可通过的护栏
                    case 19:    // 火海
                    case 20:    // 星空
                        towerTiles[col][row] = TowerTile.WALL_INNER;
                        break;
                    case 13:    // 上楼
                        towerTiles[col][row] = TowerTile.UPSTAIR;
                        break;
                    case 14:    // 下楼
                        towerTiles[col][row] = TowerTile.DOWNSTAIR;
                        break;
                    case 1013:
                        towerTiles[col][row] = TowerTile.UPSTAIR_READY;
                        break;
                    case 1014:
                        towerTiles[col][row] = TowerTile.DOWNSTAIR_READY;
                        break;
                    default:
                        towerTiles[col][row] = TowerTile.EMPTY;
                        break;
                }
                if (npcInstanceInfoMap.containsKey(towerId)) {
                    tryAddNpcInstance(towerId, mapModel, col, row);
                    continue;
                }
                switch (towerId) {
                    case 1000:
                        tryAddPlayerInstance(mapModel, col, row);
                        break;
                    case 2:     // 黄门
                    case 3:     // 蓝门
                    case 4:     // 红门
                        tryAddDoorInstance(towerId, mapModel, col, row);
                        break;
                    case 6:     // [道具] 黄钥匙
                    case 7:     // [道具] 蓝钥匙
                    case 8:     // [道具] 红钥匙
                    case 9:     // [道具] 蓝宝石
                    case 10:    // [道具] 红宝石
                    case 11:    // [道具] 红药水
                    case 12:    // [道具] 蓝药水
                    case 30:    // [道具] 小飞羽
                    case 31:    // [道具] 大飞羽
                    case 33:    // [宝物] 圣水瓶
                    case 34:    // [宝物] 圣光徽
                    case 35:    // [宝物] 风之罗盘
                    case 36:    // [道具] 钥匙盒
                    case 38:    // [宝物] 星光神榔
                    case 39:    // [道具] 金块
                    case 201:   // [宝物] 冰之灵杖
                    case 202:   // [宝物] 炎之灵杖
                    case 203:   // [宝物] 心之灵杖
                    case 71:    // [宝物] 铁剑 得到 铁剑 攻击加 10 ！
                    case 73:    // [宝物] 钢剑 得到 钢剑 攻击加 30 ！
                    case 75:    // [宝物] 圣光剑 得到 圣光剑 攻击加 120 ！
                    case 76:    // [宝物] 铁盾 得到 铁盾 防御加 10 ！
                    case 78:    // [宝物] 钢盾 得到 钢盾 防御加 30 ！
                    case 80:    // [宝物] 星光盾 防御加 120 ！
                    case 32:    // [宝物] 幸运十字架
                        tryAddItemInstance(towerId, mapModel, col, row);
                        break;
                    case 188:   // 血影
                    case 198:   // 魔龙
                    case 40:    // [怪物 monster]
                    case 41:    // [怪物 monster]
                    case 42:    // [怪物 monster]
                    case 43:    // [怪物 monster]
                    case 44:    // [怪物 monster]
                    case 45:    // [怪物 monster]
                    case 46:    // [怪物 monster]
                    case 47:    // [怪物 monster]
                    case 48:    // [怪物 monster]
                    case 49:    // [怪物 monster]
                    case 50:    // [怪物 monster]
                    case 51:    // [怪物 monster]
                    case 52:    // [怪物 monster]
                    case 53:    // [怪物 monster]
                    case 54:    // [怪物 monster]
                    case 55:    // [怪物 monster]
                    case 56:    // [怪物 monster]
                    case 57:    // [怪物 monster]
                    case 58:    // [怪物 monster]
                    case 59:    // [怪物 monster]
                    case 60:    // [怪物 monster]
                    case 61:    // [怪物 monster]
                    case 62:    // [怪物 monster]
                    case 63:    // [怪物 monster]
                    case 64:    // [怪物 monster]
                    case 65:    // [怪物 monster]
                    case 66:    // [怪物 monster]
                    case 67:    // [怪物 monster]
                    case 68:    // [怪物 monster]
                    case 69:    // [怪物 monster]
                    case 70:    // [怪物 monster]
                        tryAddMonsterInstance(towerId, mapModel, col, row);
                        break;
                    default:
                        break;
                }
            }
        }
        
        mapModel.initTiles(towerTiles);

        mapModels.put(mapModel.getBitsyBaseId(), mapModel);
    }
    
    public void registerPlayerExtraInfo(Map<String, Integer> playerStarterItemBitsyBaseIdToAmountMap) {
        playerStarterItemText = new StringBuilder();
        for (var entry : playerStarterItemBitsyBaseIdToAmountMap.entrySet()) {
            var itemModel = findItemModelByBitsyBaseId(entry.getKey());
            if (itemModel == null) {
                log.warn("BitsyBaseId = {} not found itemModel", entry.getKey());
                continue;
            }
            playerStarterItemText.append("ITM ")
                    .append(itemModel.getItemId())
                    .append(" ")
                    .append(entry.getValue())
                    .append("\n")
                    ;
        }
    }
    
    public void lazyInitAll() {
        for (var mapModel : mapModels.values()) {
            if (mapModel.getNextRoomBaseId() == null) { 
                continue;
            }
            var nextRoom = mapModels.get(mapModel.getNextRoomBaseId());
            if (nextRoom == null) {
                String msg = "not found NextRoomId = " + mapModel.getNextRoomBaseId() + " for " + mapModel.getRoomId();
                throw new RuntimeException(msg);
            }
            
            mapModel.lazyInitNext(nextRoom);
            nextRoom.lazyInitPre(mapModel);
            log.info("lazyInitPre between {} -> {}", mapModel.getBitsyBaseId(), nextRoom.getBitsyBaseId());
        }
        
        
        
    }
    
    private TowerBitsyItemModel findItemModelByBitsyBaseId(String target) {
        return itemModels.values().stream()
                .filter(it -> it.getBitsyBaseId().equals(target))
                .findFirst()
                .orElseGet(() -> null)
                ;
    }
    
    private void tryAddNpcInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        NpcInstanceInfo instanceInfo = npcInstanceInfoMap.get(towerId);
        if (instanceInfo == null) {
            log.warn("towerId = {} not found npc instance", towerId);
            return;
        }
        if (instanceInfo.getRoomId() != null) {
            log.warn("npc instance {} placed more than once, towerId = {}",
                    instanceInfo.getBitsyBaseId(), towerId);
        }
        instanceInfo.setRoomId(mapModel.getRoomId());
        instanceInfo.setRoomBaseId(mapModel.getBitsyBaseId());
        instanceInfo.setX(x);
        instanceInfo.setY(y);
        globalReplaceMap.put(instanceInfo.getBitsyBaseId() + "_roomId", mapModel.getRoomId());
        globalReplaceMap.put(instanceInfo.getBitsyBaseId() + "_x", TowerBitsyMapModel.playArea_X_offset + x + "");
        globalReplaceMap.put(instanceInfo.getBitsyBaseId() + "_y", TowerBitsyMapModel.playArea_Y_offset + y + "");
    }

    private void tryAddPlayerInstance(TowerBitsyMapModel mapModel, int x, int y) {
        globalReplaceMap.put("A_roomId", mapModel.getRoomId());
        globalReplaceMap.put("A_x", TowerBitsyMapModel.playArea_X_offset + x + "");
        globalReplaceMap.put("A_y", TowerBitsyMapModel.playArea_Y_offset + y + "");
        globalReplaceMap.put("A_starterItemText", playerStarterItemText.toString());
    }
    
    private void tryAddMonsterInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        var monsterInstances = monsterInstancesMap.get(towerId);
        if (monsterInstances == null) {
            log.warn("towerId = {} not found monsterInstances", towerId);
            return;
        }
        monsterInstances.add(new MonsterInstanceInfo(mapModel.getRoomId(), mapModel.getBitsyBaseId(), x, y));
    }
    
    private void tryAddDoorInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        var instances = doorInstanceInfoMap.get(towerId);
        if (instances == null) {
            log.warn("towerId = {} not found instances", towerId);
            return;
        }
        instances.add(new DoorInstanceInfo(mapModel.getRoomId(), mapModel.getBitsyBaseId(), x, y));
    }
    
    private void tryAddItemInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        
        var itemInstances = itemInstancesMap.get(towerId);
        var itemModel = itemModels.get(towerId);
        if (itemInstances == null || itemModel == null) {
            log.warn("towerId = {} not found itemInstances/itemModel", towerId);
            return;
        }
        itemInstances.add(new ItemInstanceInfo(itemModel.getItemId(), mapModel.getBitsyBaseId(), x, y));
    }
    
    @Override
    public void appendAll() {
        mapModels.values().forEach(model -> model.appendAsBitsyCode(this));
        monsterModels.values().forEach(model -> model.appendAsBitsyCode(this));
        itemModels.values().forEach(model -> model.appendAsBitsyCode(this));
        doorModels.values().forEach(model -> model.appendAsBitsyCode(this));
        npcModels.forEach(model -> model.appendAsBitsyCode(this));
        uiModelMap.values().forEach(model -> model.appendAsBitsyCode(this));
    }

    public void registerUiModel(PlayerMemberType key, TowerUiModel model) {
        uiModelMap.put(key, model);
    }

    
    
    

}
