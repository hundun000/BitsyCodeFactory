package hundun.tool.factory.bitsy.farm.model;

import java.util.List;
import java.util.Map;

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
public class WildSlotModel implements IBitsyCodeProvider<GameDataBuilder>{
    
    @Setter
    String emptyFrameCode;
    @Setter
    String harvestFrameCode;
    
    static String protytypeEmptyOrHarvestSpriteTemplate = ""
            + "SPR #sprId#\n"
            + "#frameCode#"
            + "NAME #sprId#\n"
            ;
    
    
    static String instanceSpriteTemplate = ""
            + "SPR #sprId#\n"
            + "00000000\n"
            + "00111000\n"
            + "01000100\n"
            + "00000100\n"
            + "00001000\n"
            + "00010000\n"
            + "00000000\n"
            + "00010000\n"
            + "NAME #sprId#\n"
            + "DLG #instanceDlgId#\n"
            + "POS #instanceFloorId# #x#,#y#\n"
            ;
    
    static String instanceDialogCodeTemplate = ""
            + "DLG #instanceDlgId#\n"
            + "\"\"\"\n"
            + "{\n"
            + "  - #stateVarId# == 1 ?\n"
            + "    You gather 1 wild {printItem \"#gainItemId#\"}.\n"
            + "    {item \"#gainItemId#\" {{item \"#gainItemId#\"} + 1}}\n"
            + "    {#stateVarId# = 0}\n"
            + "    (image \"SPR, #sprId#, #emptySprId#\")\n"
            + "  - else ?\n"
            + "    Here is empty!\n"
            + "}"
            + "\"\"\"\n"
            + "NAME #instanceDlgId#\n"
            ;
    
    
    @Data
    @AllArgsConstructor
    public static class WildSlotInstanceInfo {
        String roomId;
        String roomGameId;
        int x;
        int y;
    }
    
    @Getter
    @Setter
    private String gameId;
    
    //private String name = "forestWildSlot";
    @Getter
    @Setter
    private String gainItemId;
    
    
    
    public static String toStateVarId(String baseId) {
        return "var_" + baseId + "_state";
    }
    
    public static String toBaseId(String gameId, WildSlotInstanceInfo instanceInfo) {
        return gameId + "_" + instanceInfo.getRoomGameId() + "_" + instanceInfo.getX() + "_" + instanceInfo.getY();
    }
    
    public static String toInstanceSprId(String baseId) {
        return "spr_" + baseId;
    }
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        List<WildSlotInstanceInfo> instanceInfos = gameDataBuilder.getWildSlotInstancesMap().get(this.gameId);
        for (var instanceInfo : instanceInfos) {
            var baseId = toBaseId(gameId, instanceInfo);
            var sprId = toInstanceSprId(baseId);
            var instanceDlgId = "dlg_" + baseId + "";
            var stateVarId = toStateVarId(baseId);
            appendInstanceSpritePart(gameDataBuilder.getSpritePartBuilder(), instanceInfo, sprId, instanceDlgId);
            appendInstanceDialogPart(gameDataBuilder.getDialogPartBuilder(), instanceInfo, sprId, instanceDlgId, stateVarId);
            gameDataBuilder.getVarDefines().add(stateVarId);
        }
        appendProtptypePart(gameDataBuilder);
    }


    public static String toEmptySprId(String gameId) {
        return "spr_" + gameId + "_protytypeEmpty";
    }
    
    public static String toHarvestSprId(String gameId) {
        return "spr_" + gameId + "_protytypeHarvest";
    }

    private void appendProtptypePart(GameDataBuilder gameDataBuilder) {
        var protytypeEmptySpriteId = toEmptySprId(gameId);
        var protytypeEmptyCode = protytypeEmptyOrHarvestSpriteTemplate
                .replace("#sprId#", protytypeEmptySpriteId)
                .replace("#frameCode#", emptyFrameCode)
                ;
        gameDataBuilder.getSpritePartBuilder().append(protytypeEmptyCode).append("\n");
        
        var protytypeHarvestSpriteId = toHarvestSprId(gameId);
        var protytypeHarvestCode = protytypeEmptyOrHarvestSpriteTemplate
                .replace("#sprId#", protytypeHarvestSpriteId)
                .replace("#frameCode#", harvestFrameCode)
                ;
        gameDataBuilder.getSpritePartBuilder().append(protytypeHarvestCode).append("\n");
    }

    private void appendInstanceDialogPart(StringBuilder builder, WildSlotInstanceInfo instanceInfo,
            String sprId, String instanceDlgId, String stateVarId) {
        var code = instanceDialogCodeTemplate
                .replace("#instanceDlgId#", instanceDlgId)
                .replace("#sprId#", sprId)
                .replace("#stateVarId#", stateVarId)
                .replace("#gainItemId#", gainItemId)
                .replace("#emptySprId#", toEmptySprId(gameId))
                ;
        builder.append(code).append("\n");
    }

    private void appendInstanceSpritePart(StringBuilder builder,
            WildSlotInstanceInfo instanceInfo, String sprId, String instanceDlgId) {
        var code = instanceSpriteTemplate
                .replace("#sprId#", sprId)
                .replace("#instanceDlgId#", instanceDlgId)
                .replace("#instanceFloorId#", instanceInfo.getRoomId())
                .replace("#x#", String.valueOf(instanceInfo.getX() + BaseRoom.playArea_X_offset))
                .replace("#y#", String.valueOf(instanceInfo.getY() + BaseRoom.playArea_Y_offset))
                ;
        builder.append(code).append("\n");
        
    }
    
}
