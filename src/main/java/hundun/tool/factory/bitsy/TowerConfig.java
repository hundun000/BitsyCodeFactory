package hundun.tool.factory.bitsy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.Data;

/**
 * @author hundun
 * Created on 2022/04/21
 */
@Data
public class TowerConfig {
    
    LinkedHashMap<String, MonsterConfig> monsterConfigMap;
    LinkedHashMap<String, ItemConfig> itemConfigMap;
    List<RoomConfig> roomConfigs;
    Map<String, String> globalInlineValues;
    
    
    @Data
    public static class ItemConfig {
        int towerId;
        String frameCode;
        Map<String, String> inlineValues;
    }
    
    @Data
    public static class MonsterConfig {
        int towerId;
        String frameCode;
    }
    
    @Data
    public static class RoomConfig {
        String roomData;
    }
}
