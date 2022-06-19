package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.management.RuntimeErrorException;

import hundun.tool.factory.bitsy.AbstractGameDataBuilder;
import hundun.tool.factory.bitsy.tower.TowerBitsyMapModel.ItemInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerBitsyMonsterModel.MonsterInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerConfig.RoomConfig;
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
    
    private Map<String, TowerBitsyMapModel> mapModels = new HashMap<>();
    
    private Map<Integer, TowerBitsyItemModel> itemModels = new HashMap<>();
    @Getter
    private Map<Integer, List<ItemInstanceInfo>> itemInstancesMap = new HashMap<>();
    
    private Map<Integer, TowerBitsyMonsterModel> monsterModels = new HashMap<>();
    @Getter
    private Map<Integer, List<MonsterInstanceInfo>> monsterInstancesMap = new HashMap<>();
    
    @Getter
    private Map<PlayerMemberType, TowerUiModel> uiModelMap = new HashMap<>();
    
    public void registerMonsterModel(TowerBitsyMonsterModel monsterModel) {
        monsterModels.put(monsterModel.getTowerId(), monsterModel);
        monsterInstancesMap.put(monsterModel.getTowerId(), new ArrayList<>());
    }
    
    public void registerItemModel(TowerBitsyItemModel itemModel) {
        itemModels.put(itemModel.getTowerId(), itemModel);
        itemInstancesMap.put(itemModel.getTowerId(), new ArrayList<>());
        if (itemModel.getInlineValues() != null) {
            globalInlineMap.putAll(itemModel.getInlineValues());
        }
    }
    
    public void registerMap(RoomConfig roomConfig) {
        String roomBaseId = roomConfig.getBitsyBaseId();
        String nextRoomBaseId = roomConfig.getNextRoomBitsyBaseId();
        
        
        if (roomConfig.getInlineValues() != null) {
            globalInlineMap.putAll(roomConfig.getInlineValues());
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
        
        TowerTile[][] towerTiles = new TowerTile[TowerBitsyMapModel.MAP_WIDTH][TowerBitsyMapModel.MAP_HEIGHT];
        for (int row = 0; row < TowerBitsyMapModel.MAP_HEIGHT; row++) {
            for (int col = 0; col < TowerBitsyMapModel.MAP_WIDTH; col++) {
                int towerId = rawFloorData[col][row];
                switch (towerId) {
                    case 1: 
                    case 5:
                        towerTiles[col][row] = TowerTile.WALL_INNER;
                        break;
                    case 13:
                        towerTiles[col][row] = TowerTile.UPSTAIR;
                        break;
                    case 14:
                        towerTiles[col][row] = TowerTile.DOWNSTAIR;
                        break;
                    case 130:
                        towerTiles[col][row] = TowerTile.UPSTAIR_READY;
                        break;
                    case 140:
                        towerTiles[col][row] = TowerTile.DOWNSTAIR_READY;
                        break;
                    default:
                        towerTiles[col][row] = TowerTile.EMPTY;
                        break;
                }
                switch (towerId) {
                    case 2:
                    case 10:
                    case 11:
                        tryAddItemInstance(towerId, mapModel, col, row);
                        break;
                    case 40:
                        tryAddMonsterInstance(towerId, mapModel, col, row);
                        break;
                    default:
                        break;
                }
            }
        }
        
        mapModel.initTiles(towerTiles);

        mapModels.put(mapModel.getRoomId(), mapModel);
    }
    
    public void lazyInitAllMap() {
        for (var mapModel : mapModels.values()) {
            if (mapModel.getNextRoomId() == null) { 
                continue;
            }
            var nextRoom = mapModels.get(mapModel.getNextRoomId());
            if (nextRoom == null) {
                String msg = "not found NextRoomId = " + mapModel.getNextRoomId() + " for " + mapModel.getRoomId();
                throw new RuntimeException(msg);
            }
            
            mapModel.lazyInitNext(nextRoom);
            nextRoom.lazyInitPre(mapModel);
            log.info("lazyInitPre between {} -> {}", mapModel.getBitsyBaseId(), nextRoom.getBitsyBaseId());
        }
    }
    
    
    
    private void tryAddMonsterInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        var monsterInstances = monsterInstancesMap.get(towerId);
        if (monsterInstances == null) {
            log.warn("towerId = {} not found monsterInstances", towerId);
            return;
        }
        monsterInstances.add(new MonsterInstanceInfo(mapModel.getRoomId(), mapModel.getBitsyBaseId(), x, y));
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
        uiModelMap.values().forEach(model -> model.appendAsBitsyCode(this));
    }

    public void registerUiModel(PlayerMemberType key, TowerUiModel model) {
        uiModelMap.put(key, model);
    }
    
    

}
