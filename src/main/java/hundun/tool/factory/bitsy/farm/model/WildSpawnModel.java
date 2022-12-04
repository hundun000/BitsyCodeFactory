package hundun.tool.factory.bitsy.farm.model;

import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.AbstractModel;
import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import hundun.tool.factory.bitsy.farm.GameDataBuilder;
import hundun.tool.factory.bitsy.farm.room.BaseRoom;
import hundun.tool.factory.bitsy.tower.TowerBitsyMapModel;
import hundun.tool.factory.bitsy.tower.TowerBitsyMonsterModel;
import hundun.tool.factory.bitsy.tower.TowerBitsyMonsterModel.MonsterInstanceInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/05/25
 */
public class WildSpawnModel extends AbstractModel implements IBitsyCodeProvider<GameDataBuilder>{
    
    @Getter
    @Setter
    private String prototypeId;
    @Getter
    @Setter
    private String gainItemGameDescription;

    @Setter
    String prototypeItemFrameCode;
    @Setter
    Map<String, Integer> instanceMapCount;
    @Getter
    @Setter
    private String gainItemId;
    
    public WildSpawnModel() {
        codeReplaceActionMap.put("prototypeId", () -> prototypeId);
        codeReplaceActionMap.put("prototypeItemId", () -> prototypeItemId());
        codeReplaceActionMap.put("gainItemGameDescription", () -> gainItemGameDescription);
        codeReplaceActionMap.put("prototypeItemFrameCode", () -> prototypeItemFrameCode);
        codeReplaceActionMap.put("gainItemId", () -> gainItemId);
        
        
        codeReplaceActionMap.put("stateVarArrayId", () -> spawnVarArrayId());
        codeReplaceActionMap.put("prototypeItemDialogId", () -> prototypeItemDialogId());
    }
    
    String spawnVarArrayId() {
        return String.format("var_%s_spawn", prototypeId);
    }

    String prototypeItemId() {
        return String.format("itm_%s", prototypeId);
    };
    
    String prototypeItemDialogId() {
        return String.format("dlg_%s_general", prototypeId);
    };

    
    static String prototypeItemDialogCodeTemplate =
            "DLG ▷prototypeItemDialogId◁\n" + 
            "\"\"\"\n" + 
            "You gather a wild ▷gainItemGameDescription◁.\n" + 
            "{item \"▷gainItemId◁\" {{item \"▷gainItemId◁\"} + 1}}\n" + 
            "\"\"\"\n" + 
            "NAME ▷prototypeItemDialogId◁";

    
    static String prototyItemCodeTemplate = ""
            + "ITM ▷prototypeItemId◁\n"
            + "▷prototypeItemFrameCode◁"
            + "NAME ▷prototypeItemId◁\n"
            + "DLG ▷prototypeItemDialogId◁\n"
            ;

    
    
    @Getter
    @Setter
    public static class WildSpawnInstanceInfo extends AbstractInstanceInfo<WildSpawnModel>{
        int index;
        String roomGameId;
        int x;
        int y;
        
        public WildSpawnInstanceInfo(WildSpawnModel model, int index, String roomId, String roomGameId, int x, int y) {
            super(model);
            this.index = index;
            this.x = x;
            this.y = y;
            this.roomGameId = roomGameId;
        }

        
        
        public String spawnVarArrayIdX() {
            return String.format("%sX_%s_%s", 
                    model.spawnVarArrayId(),
                    roomGameId,
                    String.valueOf(index)
                    );
        }
        
        public String spawnVarArrayIdY() {
            return String.format("%sY_%s_%s", 
                    model.spawnVarArrayId(),
                    roomGameId,
                    String.valueOf(index)
                    );
        }

        
    }
    
    
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        List<WildSpawnInstanceInfo> instanceInfos = gameDataBuilder.getWildSpawnInstancesMap().get(this.prototypeId);
        for (var instanceInfo : instanceInfos) {
            gameDataBuilder.getVarDefines().put(instanceInfo.spawnVarArrayIdX(), String.valueOf(instanceInfo.x));
            gameDataBuilder.getVarDefines().put(instanceInfo.spawnVarArrayIdY(), String.valueOf(instanceInfo.y));
        }
        appendProtptypePart(gameDataBuilder);
    }



    private void appendProtptypePart(GameDataBuilder gameDataBuilder) {
        
        gameDataBuilder.getItemPartBuilder()
                .append(providerComment())
                .append(codeReplaceActionAll(prototyItemCodeTemplate))
                .append("\n");
        
        
        gameDataBuilder.getDialogPartBuilder()
                .append(providerComment())
                .append(codeReplaceActionAll(prototypeItemDialogCodeTemplate))
                .append("\n");
    }

    @Override
    public void appendGlobalReplaceMap(GameDataBuilder gameDataBuilder, Map<String, String> globalReplaceMap) {
        instanceMapCount.forEach((roomGameId, instanceCount) -> {
            globalReplaceMap.put(String.format("NUM_SNOW_YAM_WILD_SPAWN_%s", roomGameId.toUpperCase()) , String.valueOf(instanceCount));
        });
        
    }
    
}
