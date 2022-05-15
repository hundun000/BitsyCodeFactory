package hundun.tool.factory.bitsy.farm;

import java.util.List;
import java.util.Map;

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
public class WildSlotModel {
    
    static final String SPR_WILDSLOT_EMPTY = "spr_wildSlot_empty";
    
    static String instanceSpriteTemplate = ""
            + "SPR #sprId#\n"
            + "00000000\n"
            + "11100111\n"
            + "01000110\n"
            + "01000111\n"
            + "00000000\n"
            + "11100111\n"
            + "11100111\n"
            + "10100100\n"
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
            + "    (image \"SPR, #sprId#, spr_wildSlot_empty\")\n"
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
        String roomDisplayName;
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
    
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        List<WildSlotInstanceInfo> instanceInfos = gameDataBuilder.getWildSlotInstancesMap().get(this.gameId);
        var prototypeDlgId = "fun_" + gameId + "_intoBattle";
        for (var instanceInfo : instanceInfos) {
            var baseId = gameId + "_" + instanceInfo.getRoomDisplayName() + "_" + instanceInfo.getX() + "_" + instanceInfo.getY();
            var sprId = "spr_" + baseId;
            var instanceDlgId = "dlg_" + baseId + "_intoBattle";
            var stateVarId = "var_" + baseId + "_state";
            appendInstanceSpritePart(gameDataBuilder.getWildSlotSpritePartBuilder(), instanceInfo, sprId, instanceDlgId);
            appendInstanceDialogPart(gameDataBuilder.getWildSlotDialogPartBuilder(), instanceInfo, sprId, prototypeDlgId, instanceDlgId, stateVarId);
        }
    }

    private void appendInstanceDialogPart(StringBuilder builder, WildSlotInstanceInfo instanceInfo,
            String sprId, String prototypeDlgId, String instanceDlgId, String stateVarId) {
        var code = instanceDialogCodeTemplate
                .replace("#instanceDlgId#", instanceDlgId)
                .replace("#sprId#", sprId)
                .replace("#stateVarId#", prototypeDlgId)
                .replace("#gainItemId#", gainItemId)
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
