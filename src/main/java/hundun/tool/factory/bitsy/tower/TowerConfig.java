package hundun.tool.factory.bitsy.tower;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.tower.TowerBitsyNpcModel.NpcType;
import lombok.Data;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/04/21
 */
@Data
public class TowerConfig {
    
    LinkedHashMap<String, MonsterConfig> monsterConfigMap;
    LinkedHashMap<String, ItemConfig> itemConfigMap;
    List<NpcConfig> npcConfigs;
    List<RoomConfig> roomConfigs;
    Map<String, String> globalInlineValues;
    
    
    @Data
    public static class ItemConfig {
        int towerId;
        String frameCode;
        Map<String, String> inlineValues;
    }
    
    @Data
    public static class NpcConfig {
        int towerId;
        String bitsyIdBase;
        String towerName;
        String frameCode;
        List<String> talks;
        TradeConfig tradeConfig;
        NpcType type;
    }
    
    @Data
    public static class TradeConfig {
        List<TradeEntry> costs;
        List<TradeEntry> gains;
    }
    
    @Data
    public static class TradeEntry {
        String bitsyVarId;
        String bitsyIconId;
        Integer amount;
    }
    
    @Data
    public static class MonsterConfig {
        int towerId;
        private int hp;         // 生命值
        private int attack;     // 攻击力
        private int defend;     // 防御力
        private int money;      // 金钱
        private int exp;        // 经验
        String towerName;
        String frameCode;
    }
    
    @Data
    public static class RoomConfig {
        String roomData;
    }
}
