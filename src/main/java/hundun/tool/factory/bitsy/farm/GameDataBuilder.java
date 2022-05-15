package hundun.tool.factory.bitsy.farm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.AbstractGameDataBuilder;
import hundun.tool.factory.bitsy.farm.WildSlotModel.WildSlotInstanceInfo;
import hundun.tool.factory.bitsy.farm.room.BaseRoom;
import hundun.tool.factory.bitsy.farm.room.ForestRoom;
import hundun.tool.factory.bitsy.tower.TowerBitsyItemModel;
import hundun.tool.factory.bitsy.tower.TowerBitsyMapModel;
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
public class GameDataBuilder extends AbstractGameDataBuilder {
    
    @Getter
    private StringBuilder mapPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder mapDialogPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder wildSlotSpritePartBuilder = new StringBuilder();
    @Getter
    private StringBuilder wildSlotDialogPartBuilder = new StringBuilder();
    @Getter
    private List<String> varDefinePartBuilder = new ArrayList<>();

    private List<BaseRoom> roomModels = new ArrayList<>();
    private Map<String, WildSlotModel> wildSlotModels = new HashMap<>();
    @Getter
    private Map<String, List<WildSlotInstanceInfo>> wildSlotInstancesMap = new HashMap<>();
    
    
    
    public void registerWildSlotModel(WildSlotModel model) {
        wildSlotModels.put(model.getGameId(), model);
        wildSlotInstancesMap.put(model.getGameId(), new ArrayList<>());
    }
    
//    public void registerMap(int floor, int[][] rawFloorData) {
//        
//        
//        ForestRoom forestRoom = new ForestRoom("rm_forest", "forest");
//        tryAddWildSlotInstance(0, forestRoom, 4, 3);
//        tryAddWildSlotInstance(0, forestRoom, 10, 3);
//        tryAddWildSlotInstance(0, forestRoom, 13, 3);
//        tryAddWildSlotInstance(0, forestRoom, 3, 6);
//        tryAddWildSlotInstance(0, forestRoom, 12, 9);
//        roomModels.add(forestRoom);
//        
//    }
    
    private void tryAddWildSlotInstance(String gameId, ForestRoom mapModel, int x, int y) {
        var monsterInstances = wildSlotInstancesMap.get(gameId);
        if (monsterInstances == null) {
            log.warn("towerId = {} not found wildSlotInstance", gameId);
            return;
        }
        monsterInstances.add(new WildSlotInstanceInfo(mapModel.getRoomId(),mapModel.getRoomDisplayName(),  x, y));
    }
    
    public String buildGameData() {
        wildSlotModels.values().forEach(model -> model.appendAsBitsyCode(this));

        String modifiedGameDataTemplate = gameDataTemplate;

        modifiedGameDataTemplate = handleInlineReplace(modifiedGameDataTemplate, globalInlineValues);
        
        
        return modifiedGameDataTemplate
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "mapPart", mapPartBuilder.toString())
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "wildSlotSpritePart", wildSlotSpritePartBuilder.toString())
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "mapDialogPart", mapDialogPartBuilder.toString())
                .replace(TEMPLATE_REPLACE_START_PLACEHOLD + "monsterDialogPart", wildSlotDialogPartBuilder.toString())
                ;
    }
    
    

}
