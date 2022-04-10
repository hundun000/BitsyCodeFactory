package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.tower.TowerBitsyMapModel.ItemInstanceInfo;
import hundun.tool.factory.bitsy.tower.TowerBitsyMonsterModel.MonsterInstanceInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author hundun
 * Created on 2022/04/16
 */
@Slf4j
public class GameDataBuilder {
    @Getter
    private StringBuilder mapPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder mapDialogPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder monsterPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder monsterDialogPartBuilder = new StringBuilder();
    @Setter
    private String headConstPart;
    @Setter
    private String tailConstPart;
    
    private List<TowerBitsyMapModel> mapModels = new ArrayList<>();
    private Map<Integer, String> itemTowerIdToBistyId = new HashMap<>();
    @Getter
    private Map<Integer, List<ItemInstanceInfo>> itemInstancesMap = new HashMap<>();
    private Map<Integer, TowerBitsyMonsterModel> monsterModels = new HashMap<>();
    @Getter
    private Map<Integer, List<MonsterInstanceInfo>> monsterInstancesMap = new HashMap<>();

    public void registerMonsterModel(TowerBitsyMonsterModel monsterModel) {
        monsterModels.put(monsterModel.getTowerId(), monsterModel);
        monsterInstancesMap.put(monsterModel.getTowerId(), new ArrayList<>());
    }
    
    public void registerItemModel(Integer towerId, String bistyId) {
        itemTowerIdToBistyId.put(towerId, bistyId);
        itemInstancesMap.put(towerId, new ArrayList<>());
    }
    
    public void registerMap(int floor, int[][] rawFloorData) {
        
        TowerTile[][] towerTiles = new TowerTile[TowerBitsyMapModel.MAP_WIDTH][TowerBitsyMapModel.MAP_HEIGHT];
        TowerBitsyMapModel mapModel = new TowerBitsyMapModel(floor);
        for (int row = 0; row < TowerBitsyMapModel.MAP_HEIGHT; row++) {
            for (int col = 0; col < TowerBitsyMapModel.MAP_WIDTH; col++) {
                int towerId = rawFloorData[col][row];
                switch (towerId) {
                    case 1: 
                    case 5:
                        towerTiles[col][row] = TowerTile.WALL;
                        break;
                    default:
                        towerTiles[col][row] = TowerTile.EMPTY;
                        break;
                }
                switch (towerId) {
                    case 2:
                        tryAddItemInstance(towerId, mapModel, col, row);
                        break;
                    case 40:
                        tryAddMonsterInstance(towerId, mapModel, col, row);
                        break;
                    default:
                        towerTiles[col][row] = TowerTile.EMPTY;
                        break;
                }
            }
        }
        mapModel.lazyInit(towerTiles);
        mapModels.add(mapModel);
        
    }
    
    private void tryAddMonsterInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        var monsterInstances = monsterInstancesMap.get(towerId);
        if (monsterInstances == null) {
            log.warn("id = {} not found monsterInstances", towerId);
            return;
        }
        monsterInstances.add(new MonsterInstanceInfo(mapModel.getBitsyId(), mapModel.getFloor(), x, y));
    }
    
    private void tryAddItemInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        
        var itemInstances = itemInstancesMap.get(towerId);
        var itemBitsyId = itemTowerIdToBistyId.get(towerId);
        if (itemInstances == null || itemBitsyId == null) {
            log.warn("id = {} not found itemInstances/itemBitsyId", towerId);
            return;
        }
        itemInstances.add(new ItemInstanceInfo(itemBitsyId, mapModel.getBitsyId(), x, y));
    }
    
    public String buildGameData() {
        mapModels.forEach(model -> model.appendAsBitsyCode(this));
        monsterModels.values().forEach(model -> model.appendAsBitsyCode(this));
        
        return headConstPart + "\n\n# ----- map object -----\n\n"
                + mapPartBuilder.toString() + "\n\n# ----- monster object -----\n\n"
                + monsterPartBuilder.toString() + "\n\n# ----- map dlg -----\n\n"
                + mapDialogPartBuilder.toString() + "\n\n# ----- monster dlg -----\n\n"
                + monsterDialogPartBuilder.toString() + "\n\n# ----- tail const -----\n\n"
                + tailConstPart
                ;
    }
    

}
