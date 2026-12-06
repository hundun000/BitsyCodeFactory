package hundun.tool.factory.bitsy.tower;

import static com.mymt.data.MapData.LvMap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import javax.management.RuntimeErrorException;

import hundun.tool.factory.bitsy.AbstractGameDataBuilder;
import hundun.tool.factory.bitsy.tower.TowerBitsyDoorModel.DoorInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerBitsyMapModel.ItemInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerBitsyMonsterModel.MonsterInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerConfig.RoomConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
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
    
    static Map<Integer, List<String>> npcGameIdToBitsyBaseIdMap = new HashMap<>();
//    @Getter
//    List<NpcSimpleInfo> npcInstances = new ArrayList<>();
    
    private StringBuilder playerStarterItemText;
    
    static {
        npcGameIdToBitsyBaseIdMap.put(1000, Arrays.asList("A"));
        npcGameIdToBitsyBaseIdMap.put(1021, Arrays.asList("the3FShopR"));
        npcGameIdToBitsyBaseIdMap.put(1022, Arrays.asList("the3FShopM"));
        npcGameIdToBitsyBaseIdMap.put(1023, Arrays.asList("the3FShopL")); 
        npcGameIdToBitsyBaseIdMap.put(1027, Arrays.asList("the5FMerchant"));
        npcGameIdToBitsyBaseIdMap.put(1026, Arrays.asList("the5FElder"));
        npcGameIdToBitsyBaseIdMap.put(1024, Arrays.asList("starterFaery"));
        npcGameIdToBitsyBaseIdMap.put(2224, Arrays.asList("the22FFairy"));
        npcGameIdToBitsyBaseIdMap.put(1025, Arrays.asList("the4FThief"));
        npcGameIdToBitsyBaseIdMap.put(226, Arrays.asList("the2FElder"));
        npcGameIdToBitsyBaseIdMap.put(227, Arrays.asList("the2FMerchant"));
        npcGameIdToBitsyBaseIdMap.put(1128, Arrays.asList("the18FPrincess"));
        npcGameIdToBitsyBaseIdMap.put(1526, Arrays.asList("the15FElder"));
        npcGameIdToBitsyBaseIdMap.put(1527, Arrays.asList("the15FMerchant"));
        npcGameIdToBitsyBaseIdMap.put(1626, Arrays.asList("the16FElder"));
        npcGameIdToBitsyBaseIdMap.put(1121, Arrays.asList("the11FShopR"));
        npcGameIdToBitsyBaseIdMap.put(1122, Arrays.asList("the11FShopM"));
        npcGameIdToBitsyBaseIdMap.put(1123, Arrays.asList("the11FShopL"));
        npcGameIdToBitsyBaseIdMap.put(1127, Arrays.asList("the12FMerchant"));
        npcGameIdToBitsyBaseIdMap.put(1126, Arrays.asList("the13FElder"));
        npcGameIdToBitsyBaseIdMap.put(1124, Arrays.asList("tradeFaery"));
    }
    
    @Data
    @AllArgsConstructor
    static class NpcSimpleInfo {
        String bitsyBaseId;
        String roomId;
        int x;
        int y;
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
                switch (towerId) {
                    case 2224:    // [对话] 仙子(22F)
                    case 226:     // [对话] 老人(2F)
                    case 227:     // [对话] 商人(2F)
                    case 1021:    // 商店-R(3F)
                    case 1022:    // 商店-M(3F)
                    case 1023:    // 商店-L(3F)
                    case 1024:    // [对话] 仙子(初始)
                    case 1025:    // [对话] 小偷(4F)
                    case 1026:    // [对话] 老人(5F)
                    case 1027:    // [对话] 商人(5F)
                    case 1121:    // 商店-R(11F)
                    case 1122:    // 商店-M(11F)
                    case 1123:    // 商店-L(11F)
                    case 1124:    // [对话] 仙子(任务)
                    case 1126:    // [对话] 老人(13F)
                    case 1127:    // [对话] 商人(12F)
                    case 1128:    // [对话] 公主(18F)
                    case 1526:    // [对话] 老人(15F)
                    case 1527:    // [对话] 商人(15F)
                    case 1626:    // [对话] 老人(16F)
                        tryAddNpcOrPlayerInstance(towerId, mapModel, col, row, false);
                        break;
                    case 1000:
                        tryAddNpcOrPlayerInstance(towerId, mapModel, col, row, true);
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
    
    private void tryAddNpcOrPlayerInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y, boolean isPlayer) {
        List<String> bitsyBaseIds = npcGameIdToBitsyBaseIdMap.get(towerId);
        if (bitsyBaseIds == null) {
            log.warn("towerId = {} not found npc", towerId);
            return;
        }
        bitsyBaseIds.forEach(bitsyBaseId -> {
            globalReplaceMap.put(bitsyBaseId + "_roomId", mapModel.getRoomId());
            globalReplaceMap.put(bitsyBaseId + "_x", TowerBitsyMapModel.playArea_X_offset + x + "");
            globalReplaceMap.put(bitsyBaseId + "_y", TowerBitsyMapModel.playArea_Y_offset + y + "");
            if (isPlayer) {
                globalReplaceMap.put(bitsyBaseId + "_starterItemText", playerStarterItemText.toString());
            }
        });
        
        //npcInstances.add(new NpcSimpleInfo(bitsyBaseId, mapModel.getRoomId(), x, y));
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
        uiModelMap.values().forEach(model -> model.appendAsBitsyCode(this));
    }

    public void registerUiModel(PlayerMemberType key, TowerUiModel model) {
        uiModelMap.put(key, model);
    }

    
    
    

}
