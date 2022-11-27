package hundun.tool.factory.bitsy.farm.config;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.Data;

/**
 * @author hundun
 * Created on 2022/05/27
 */
@Data
public class FarmConfig {
    List<WildSlotConfig> wildSlotConfigs;
    List<WildSpawnConfig> wildSpawnConfigs;
    Map<String, String> globalInlineValues;
    
    @Data
    public static class WildSlotConfig {
        private String gameId;
        private String gainItemGameDescription;
        private Map<String, String> globalReplaceMap;
        //private String name = "forestWildSlot";
        private String gainItemId;
        private String emptyFrameCode;
        private String harvestFrameCode;
        private Map<String, List<List<Integer>>> instanceListOfRoomMap;
    }

    @Data
    public static class WildSpawnConfig {
        private String prototypeId;
        private String gainItemGameDescription;
        private Map<String, String> globalReplaceMap;
        private String frameCode;
        private String gainItemId;
        private Map<String, List<List<Integer>>> instanceListOfRoomMap;
    }
}
