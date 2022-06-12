package hundun.tool.factory.bitsy.farm.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.tower.TowerConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.ItemConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.MonsterConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.NpcConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.RoomConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.TradeConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.TradeEntry;
import lombok.Data;

/**
 * @author hundun
 * Created on 2022/05/27
 */
@Data
public class FarmConfig {
    List<WildSlotConfig> wildSlotConfigs;
    Map<String, String> globalInlineValues;
    
    @Data
    public static class WildSlotConfig {
        private String gameId;
        //private String name = "forestWildSlot";
        private String gainItemId;
        private String emptyFrameCode;
        private String harvestFrameCode;
        private Map<String, List<List<Integer>>> instanceListOfRoomMap;
    }

}
