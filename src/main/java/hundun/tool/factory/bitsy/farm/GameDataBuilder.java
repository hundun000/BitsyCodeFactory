package hundun.tool.factory.bitsy.farm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.AbstractGameDataBuilder;
import hundun.tool.factory.bitsy.farm.model.WildSlotModel;
import hundun.tool.factory.bitsy.farm.model.WildSlotModel.WildSlotInstanceInfo;
import hundun.tool.factory.bitsy.farm.model.WildSpawnModel;
import hundun.tool.factory.bitsy.farm.model.WildSpawnModel.WildSpawnInstanceInfo;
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
    private Map<String, WildSpawnModel> wildSpawnModels = new HashMap<>();
    @Getter
    private Map<String, List<WildSlotInstanceInfo>> wildSlotInstancesMap = new HashMap<>();
    @Getter
    private Map<String, List<WildSpawnInstanceInfo>> wildSpawnInstancesMap = new HashMap<>();
    
    public void registerWildSlotModel(WildSlotModel model) {
        wildSlotModels.put(model.getPrototypeId(), model);
        wildSlotInstancesMap.put(model.getPrototypeId(), new ArrayList<>());
    }
    
    public void registerMap() {
        
        
        BaseRoom room;
        
        room = new BaseRoom();
        room.setRoomId("rm_forest");
        room.setGameId("forest");
        roomModels.put(room.getGameId(), room);
        
        room = new BaseRoom();
        room.setRoomId("rm_lake");
        room.setGameId("lake");
        roomModels.put(room.getGameId(), room);
        
    }
    
    public void tryAddWildSlotInstance(WildSlotModel model, int index, String gameId, String roomGameId, int x, int y) {
        var instances = wildSlotInstancesMap.get(gameId);
        if (instances == null) {
            log.warn("gameId = {} not found Instances", gameId);
            return;
        }
        var mapModel = roomModels.get(roomGameId);
        if (mapModel == null) {
            log.warn("gameId = {} not found mapModel", roomGameId);
            return;
        }
        instances.add(new WildSlotInstanceInfo(model, index, mapModel.getRoomId(),mapModel.getGameId(), x, y));
    }
    
    public void appendAll() {
        wildSlotModels.values().forEach(model -> {
            model.appendAsBitsyCode(this);
            model.appendGlobalReplaceMap(this, globalReplaceMap);
        });
        wildSpawnModels.values().forEach(model -> {
            model.appendAsBitsyCode(this);
            model.appendGlobalReplaceMap(this, globalReplaceMap);
        });
    }

    public void registerWildSpawnModel(WildSpawnModel model) {
        wildSpawnModels.put(model.getPrototypeId(), model);
        wildSpawnInstancesMap.put(model.getPrototypeId(), new ArrayList<>());
    }

    public void tryAddWildSpawnInstance(WildSpawnModel model, int index, String gameId, String roomGameId, int x, int y) {
        var instances = wildSpawnInstancesMap.get(gameId);
        if (instances == null) {
            log.warn("gameId = {} not found Instances", gameId);
            return;
        }
        var mapModel = roomModels.get(roomGameId);
        if (mapModel == null) {
            log.warn("gameId = {} not found mapModel", roomGameId);
            return;
        }
        instances.add(new WildSpawnInstanceInfo(model, index, mapModel.getRoomId(),mapModel.getGameId(), x, y));
    }

    


    
    
    

}
