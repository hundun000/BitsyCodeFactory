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
public class WildSlotModel extends AbstractModel implements IBitsyCodeProvider<GameDataBuilder>{
    
    @Getter
    @Setter
    private String prototypeId;
    @Getter
    @Setter
    private String gameDescription;
    @Setter
    String prototypeEmptySprFrameCode;
    @Setter
    String prototypeHarvestSprFrameCode;
    @Getter
    @Setter
    private String gainItemId;
    
    public WildSlotModel() {
        codeReplaceActionMap.put("prototypeId", () -> prototypeId);
        codeReplaceActionMap.put("gameDescription", () -> gameDescription);
        codeReplaceActionMap.put("prototypeEmptySprFrameCode", () -> prototypeEmptySprFrameCode);
        codeReplaceActionMap.put("prototypeHarvestSprFrameCode", () -> prototypeHarvestSprFrameCode);
        codeReplaceActionMap.put("gainItemId", () -> gainItemId);
        
        
        codeReplaceActionMap.put("protytypeEmptySprId", () -> protytypeEmptySprId());
        codeReplaceActionMap.put("protytypeHarvestSprId", () -> protytypeHarvestSprId());
        codeReplaceActionMap.put("stateVarArrayId", () -> stateVarArrayId());
        codeReplaceActionMap.put("prototypeDialogId", () -> prototypeDialogId());
        codeReplaceActionMap.put("prototypeDialogArg0Id", () -> prototypeDialogArg0Id());
        codeReplaceActionMap.put("instanceSprArrayId", () -> instanceSprArrayId());
    }

    public String protytypeEmptySprId() {
        return "spr_" + prototypeId + "_protytypeEmpty";
    }
    
    public String protytypeHarvestSprId() {
        return "spr_" + prototypeId + "_protytypeHarvest";
    }
    
    String stateVarArrayId() {
        return String.format("var_%s_states", prototypeId);
    }

    String prototypeDialogId() {
        return String.format("dlg_%s_general", prototypeId);
    };
    
    String prototypeDialogArg0Id() {
        return String.format("arg_dlg_%s_general_0", prototypeId);
    };
    
    public String instanceSprArrayId() {
        return String.format("spr_%s_instances",
                this.prototypeId
                );
    }
    
    static String prototypeDialogCodeTemplate =
            "# ###\n" + 
            "# arg_0 means index\n" + 
            "# ###\n" + 
            "DLG ▷prototypeDialogId◁\n" + 
            "\"\"\"\n" + 
            "{let_arrayItemValue = (getVariableByArrayItemNow \"▷stateVarArrayId◁, *▷prototypeDialogArg0Id◁\")}\n" + 
            "{\n" + 
            "  - let_arrayItemValue == 1 ?\n" + 
            "    You gather a wild ▷gameDescription◁.\n" + 
            "    {item \"▷gainItemId◁\" {{item \"▷gainItemId◁\"} + 1}}\n" + 
            "    (setVariableByArrayItemNow \"▷stateVarArrayId◁, *▷prototypeDialogArg0Id◁, 0\")\n" + 
            "    (imageByVarArrayItem \"SPR, ▷instanceSprArrayId◁, *▷prototypeDialogArg0Id◁, ▷protytypeEmptySprId◁\")\n" + 
            "  - else ?\n" + 
            "    Here is empty!\n" + 
            "}\n" + 
            "\"\"\"\n" + 
            "NAME ▷prototypeDialogId◁";
    
    
    static String prototypeEmptySprCodeTemplate = ""
            + "SPR ▷protytypeEmptySprId◁\n"
            + "▷prototypeEmptySprFrameCode◁"
            + "NAME ▷protytypeEmptySprId◁\n"
            ;
    
    static String prototypeHarvestSprCodeTemplate = ""
            + "SPR ▷protytypeHarvestSprId◁\n"
            + "▷prototypeHarvestSprFrameCode◁"
            + "NAME ▷protytypeHarvestSprId◁\n"
            ;
    
    static String instanceSprCodeTemplate = ""
            + "SPR ▷instanceSprId◁\n"
            + "00000000\n"
            + "00111000\n"
            + "01000100\n"
            + "00000100\n"
            + "00001000\n"
            + "00010000\n"
            + "00000000\n"
            + "00010000\n"
            + "NAME ▷instanceSprId◁\n"
            + "DLG ▷instanceDlgId◁\n"
            + "POS ▷roomId◁ ▷x◁,▷y◁\n"
            ;
    
    static String instanceDialogCodeTemplate = ""
            + "DLG ▷instanceDlgId◁\n"
            + "\"\"\"\n"
            + "{▷prototypeDialogArg0Id◁ = ▷index◁}\n"
            + "(jump \"▷prototypeDialogId◁\")\n"
            + "\"\"\"\n"
            + "NAME ▷instanceDlgId◁\n"
            ;
    
    
    
    @Getter
    @Setter
    public static class WildSlotInstanceInfo extends AbstractInstanceInfo<WildSlotModel>{
        int index;
        String roomId;
        String roomGameId;
        int x;
        int y;
        
        public WildSlotInstanceInfo(WildSlotModel model, int index, String roomId, String roomGameId, int x, int y) {
            super(model);
            this.index = index;
            this.roomId = roomId;
            this.roomGameId = roomGameId;
            this.x = x;
            this.y = y;

            codeReplaceActionMap.put("index", () -> String.valueOf(index));
            codeReplaceActionMap.put("roomId", () -> roomId);
            codeReplaceActionMap.put("roomGameId", () -> roomGameId);
            codeReplaceActionMap.put("x", () -> String.valueOf(x));
            codeReplaceActionMap.put("y", () -> String.valueOf(y));
            codeReplaceActionMap.put("instanceId", () -> instanceId());
            codeReplaceActionMap.put("instanceSprId", () -> instanceSprId());
            codeReplaceActionMap.put("stateVarArrayItemId", () -> stateVarArrayItemId());
            codeReplaceActionMap.put("instanceDlgId", () -> instanceDlgId());
        }
        
        public String instanceId() {
            return model.prototypeId + "_" + roomGameId + "_" + index;
        }
        
        public String instanceSprId() {
            return model.instanceSprArrayId() + "_" + roomGameId + "_" + index;
        }
        
        
        
        public String stateVarArrayItemId() {
            return model.stateVarArrayId() + "_" + roomGameId + "_" + index;
        }
        
        public String instanceDlgId() {
            return "dlg_" + instanceId();
        }

        
    }
    
    
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        List<WildSlotInstanceInfo> instanceInfos = gameDataBuilder.getWildSlotInstancesMap().get(this.prototypeId);
        for (var instanceInfo : instanceInfos) {
            gameDataBuilder.getSpritePartBuilder()
                    .append(providerComment())
                    .append(instanceInfo.codeReplaceActionAll(instanceSprCodeTemplate))
                    .append("\n");
            gameDataBuilder.getDialogPartBuilder()
                    .append(providerComment())
                    .append(instanceInfo.codeReplaceActionAll(instanceDialogCodeTemplate))
                    .append("\n");
            gameDataBuilder.getVarDefines().put(instanceInfo.stateVarArrayItemId(), "-1");
        }
        appendProtptypePart(gameDataBuilder);
    }



    private void appendProtptypePart(GameDataBuilder gameDataBuilder) {
        gameDataBuilder.getSpritePartBuilder()
                .append(providerComment())
                .append(codeReplaceActionAll(prototypeEmptySprCodeTemplate))
                .append("\n");
        
        gameDataBuilder.getSpritePartBuilder()
                .append(providerComment())
                .append(codeReplaceActionAll(prototypeHarvestSprCodeTemplate))
                .append("\n");
    
        
        gameDataBuilder.getDialogPartBuilder()
                .append(providerComment())
                .append(codeReplaceActionAll(prototypeDialogCodeTemplate))
                .append("\n");
    }

    @Override
    public void appendGlobalReplaceMap(GameDataBuilder gameDataBuilder, Map<String, String> globalReplaceMap) {
        var instanceInfos = gameDataBuilder.getWildSlotInstancesMap().get(this.prototypeId);
        globalReplaceMap.put("NUM_SNOW_YAM_WILD_SLOT", String.valueOf(instanceInfos.size()));
    }
    
}
