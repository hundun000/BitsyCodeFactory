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
    public static final String TEMPLATE_REPLACE_START_PLACEHOLD = "$";
    
    @Getter
    private StringBuilder mapPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder mapDialogPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder monsterSpritePartBuilder = new StringBuilder();
    @Getter
    private StringBuilder monsterDialogPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder itemPartBuilder = new StringBuilder();
    @Getter
    private List<String> varDefinePartBuilder = new ArrayList<>();
    @Setter
    private String gameDataTemplate;

    
    private List<TowerBitsyMapModel> mapModels = new ArrayList<>();
    
    private Map<Integer, TowerBitsyItemModel> itemModels = new HashMap<>();
    @Getter
    private Map<Integer, List<ItemInstanceInfo>> itemInstancesMap = new HashMap<>();
    
    private Map<Integer, TowerBitsyMonsterModel> monsterModels = new HashMap<>();
    @Getter
    private Map<Integer, List<MonsterInstanceInfo>> monsterInstancesMap = new HashMap<>();
    @Setter
    private Map<String, String> globalInlineValues;
    
    public void registerMonsterModel(TowerBitsyMonsterModel monsterModel) {
        monsterModels.put(monsterModel.getTowerId(), monsterModel);
        monsterInstancesMap.put(monsterModel.getTowerId(), new ArrayList<>());
    }
    
    public void registerItemModel(TowerBitsyItemModel itemModel) {
        itemModels.put(itemModel.getTowerId(), itemModel);
        itemInstancesMap.put(itemModel.getTowerId(), new ArrayList<>());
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
        mapModel.lazyInit(towerTiles);
        mapModels.add(mapModel);
        
    }
    
    private void tryAddMonsterInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        var monsterInstances = monsterInstancesMap.get(towerId);
        if (monsterInstances == null) {
            log.warn("towerId = {} not found monsterInstances", towerId);
            return;
        }
        monsterInstances.add(new MonsterInstanceInfo(mapModel.getRoomId(), mapModel.getFloor(), x, y));
    }
    
    private void tryAddItemInstance(int towerId, TowerBitsyMapModel mapModel, int x, int y) {
        
        var itemInstances = itemInstancesMap.get(towerId);
        var itemModel = itemModels.get(towerId);
        if (itemInstances == null || itemModel == null) {
            log.warn("towerId = {} not found itemInstances/itemModel", towerId);
            return;
        }
        itemInstances.add(new ItemInstanceInfo(itemModel.getItemId(), mapModel.getRoomId(), x, y));
    }
    
    public String buildGameData() {
        mapModels.forEach(model -> model.appendAsBitsyCode(this));
        monsterModels.values().forEach(model -> model.appendAsBitsyCode(this));
        itemModels.values().forEach(model -> model.appendAsBitsyCode(this));
        
        String modifiedGameDataTemplate = gameDataTemplate;
        for (var itemModel : itemModels.values()) {
            modifiedGameDataTemplate = handleInlineReplace(modifiedGameDataTemplate, itemModel.getInlineValues());
        }
        modifiedGameDataTemplate = handleInlineReplace(modifiedGameDataTemplate, globalInlineValues);
        
        
        return modifiedGameDataTemplate
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "mapPart", mapPartBuilder.toString())
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "itemPart", itemPartBuilder.toString())
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "monsterPart", monsterSpritePartBuilder.toString())
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "mapDialogPart", mapDialogPartBuilder.toString())
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "monsterDialogPart", monsterDialogPartBuilder.toString())
                ;
    }
    
    public static String handleInlineReplace(String gameDataTemplate, Map<String, String> inlineValues) {
        if (inlineValues != null) {
            for (var entry : inlineValues.entrySet()) {
                String realKey = GameDataBuilder.TEMPLATE_REPLACE_START_PLACEHOLD + entry.getKey();
                gameDataTemplate = gameDataTemplate.replace(realKey, entry.getValue());
            }
        }
        return gameDataTemplate;
    }

}
