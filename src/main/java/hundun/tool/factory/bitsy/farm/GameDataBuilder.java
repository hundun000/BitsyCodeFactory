package hundun.tool.factory.bitsy.farm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.AbstractGameDataBuilder;
import hundun.tool.factory.bitsy.farm.model.NewDayLogic;
import hundun.tool.factory.bitsy.farm.model.WildSlotModel;
import hundun.tool.factory.bitsy.farm.model.WildSlotModel.WildSlotInstanceInfo;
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


    private Map<String, BaseRoom> roomModels = new HashMap<>();
    @Getter
    private Map<String, WildSlotModel> wildSlotModels = new HashMap<>();
    @Getter
    private Map<String, List<WildSlotInstanceInfo>> wildSlotInstancesMap = new HashMap<>();
    private NewDayLogic newDayLogic;
    
    public void registerWildSlotModel(WildSlotModel model) {
        wildSlotModels.put(model.getGameId(), model);
        wildSlotInstancesMap.put(model.getGameId(), new ArrayList<>());
    }
    
    public void registerMap() {
        
        
        ForestRoom forestRoom = new ForestRoom();
        forestRoom.setRoomId("rm_forest");
        forestRoom.setGameId("forest");
        
        roomModels.put(forestRoom.getGameId(), forestRoom);
        
        // FIXME temp hardcode
        
    }
    
    public void tryAddWildSlotInstance(String gameId, String roomGameId, int x, int y) {
        var wildSlotInstances = wildSlotInstancesMap.get(gameId);
        if (wildSlotInstances == null) {
            log.warn("towerId = {} not found wildSlotInstance", gameId);
            return;
        }
        var mapModel = roomModels.get(roomGameId);
        if (mapModel == null) {
            log.warn("roomGameId = {} not found mapModel", roomGameId);
            return;
        }
        wildSlotInstances.add(new WildSlotInstanceInfo(mapModel.getRoomId(),mapModel.getGameId(), x, y));
    }
    
    public void appendAll() {
        wildSlotModels.values().forEach(model -> model.appendAsBitsyCode(this));
        newDayLogic.appendAsBitsyCode(this);
    }

    public void registerNewDayLogic() {
        this.newDayLogic = new NewDayLogic();
    }

    
    
    

}
