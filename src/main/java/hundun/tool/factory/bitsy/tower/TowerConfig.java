package hundun.tool.factory.bitsy.tower;

import java.util.List;
import java.util.Map;

import lombok.Data;

/**
 * @author hundun
 * Created on 2022/04/21
 */
@Data
public class TowerConfig {
    
    /**
     * dlg_end 显示的结局文案；21 层版和 26 层版各自在 YAML 里配置。
     */
    String endingText;
    List<MonsterCategoryConfig> monsterCategoryConfigs;
    List<MonsterConfig> monsterConfigs;
    List<ItemCategoryConfig> itemCategoryConfigs;
    List<ItemConfig> itemConfigs;
    List<RoomConfig> roomConfigs;
    List<DoorCategoryConfig> doorCategoryConfigs;
    List<NpcConfig> npcConfigs;
    SpriteVariantColorConfig spriteVariantColorConfig;
    Map<String, String> globalInlineValues;
    Map<String, Integer> playerStarterItemBitsyBaseIdToAmountMap;
    Map<PlayerMemberType, PlayerMemberConfig> playerMemberConfigMap;
    
    @Data
    public static class SpriteVariantColorConfig {
        /**
         * 所有怪物变种共用的基础色（第 0 个变种的颜色）。
         */
        List<Integer> baseColor;
        /**
         * 每个变种相对基础色的 RGB 三通道偏移；第 i 项对应第 i 个变种，
         * 不再限制为“变深”，可以改色相。
         */
        List<List<Integer>> variantOffsets;
    }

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
        /**
         * 可选：显式 RGB 颜色；用于药水/宝石这类按变种配色的道具。
         */
        List<Integer> color;
        Map<String, String> inlineValues;
    }

    @Data
    public static class ItemCategoryConfig {
        String categoryId;
        String frameCode;
        List<ItemVariantConfig> variants;
    }

    @Data
    public static class ItemVariantConfig {
        String bitsyBaseId;
        int towerId;
        List<Integer> color;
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
    public static class MonsterCategoryConfig {
        String categoryId;
        String frameCode;
        List<MonsterVariantConfig> variants;
    }

    @Data
    public static class MonsterVariantConfig {
        String bitsyBaseId;
        int towerId;
        private int hp;         // 生命值
        private int attack;     // 攻击力
        private int defend;     // 防御力
        private int money;      // 金钱
        private int exp;        // 经验
        String towerName;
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
    public static class DoorCategoryConfig {
        String categoryId;
        String frameCode;
        List<DoorVariantConfig> variants;
    }

    @Data
    public static class DoorVariantConfig {
        String bitsyBaseId;
        int towerId;
        private String keyBitsyBaseId;
    }
    
    @Data
    public static class NpcConfig {
        /**
         * NPC 原型的 id，只用于日志与报错；真正出现在 gamedata 的 sprite id 由实例的 bitsyBaseId 决定。
         */
        String prototypeId;
        /**
         * 单格 NPC 的图形；与 multiPartData 二选一。
         */
        String frameCode;
        /**
         * 多格 NPC（例如商店）的图形与相对位置；与 frameCode 二选一。
         */
        MultiPartData multiPartData;
        /**
         * 原型的基础 RGB 色；设置后，每个实例按 variantOffsets 依次得到 COL 颜色。
         */
        List<Integer> baseColor;
        List<NpcInstanceConfig> instances;
    }

    @Data
    public static class MultiPartData {
        List<MultiPartConfig> parts;
    }

    @Data
    public static class MultiPartConfig {
        /**
         * 拼到实例 bitsyBaseId 后面的后缀，例如商店的 L / M / R。
         */
        String suffix;
        /**
         * 相对实例定位格（towerId 所在格）的偏移。
         */
        int offsetX;
        int offsetY;
        String frameCode;
    }

    @Data
    public static class NpcInstanceConfig {
        /**
         * roomData 中用于定位该实例的 towerId。多格 NPC（商店）填中间格（M）的 id。
         */
        int towerId;
        String bitsyBaseId;
        String dialogId;
        /**
         * bitsy 的 COL 覆盖值；不写则使用默认值。
         */
        Integer color;
        /**
         * true 表示生成 SPR 但不写 POS，由对话里的 drawNow 在运行时放置（例如 tradeFaery）。
         */
        boolean lazyDraw;
    }

    @Data
    public static class RoomConfig {
        String bitsyBaseId;
        String nextRoomBitsyBaseId;
        String roomData;
        Map<String, String> inlineValues;
    }
}
