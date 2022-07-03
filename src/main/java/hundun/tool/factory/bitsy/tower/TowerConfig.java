package hundun.tool.factory.bitsy.tower;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/04/21
 */
@Data
public class TowerConfig {
    
    List<MonsterConfig> monsterConfigs;
    List<ItemConfig> itemConfigs;
    List<RoomConfig> roomConfigs;
    List<DoorConfig> doorConfigs;
    Map<String, String> globalInlineValues;
    Map<String, Integer> playerStarterItemBitsyBaseIdToAmountMap;
    Map<PlayerMemberType, PlayerMemberConfig> playerMemberConfigMap;
    
    @Data
    public static class PlayerMemberConfig {
        int bit;
        String varIdStart;
        String uiTileIdStart;
    }
    
    @Data
    public static class ItemConfig {
        String bitsyBaseId;
        int towerId;
        String frameCode;
        Map<String, String> inlineValues;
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
        String bitsyBaseId;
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
    public static class DoorConfig {
        String bitsyBaseId;
        int towerId;
        private String keyBitsyBaseId;
        String frameCode;
    }
    
    @Data
    public static class RoomConfig {
        String bitsyBaseId;
        String nextRoomBitsyBaseId;
        String roomData;
        Map<String, String> inlineValues;
    }
}
