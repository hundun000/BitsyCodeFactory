package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.List;

import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/04/16
 */
public class TowerBitsyDoorModel implements IBitsyCodeProvider<GameDataBuilder>{
    
    static String instanceSpriteTemplate = ""
            + "SPR ▷sprId◁\n"
            + "▷frameCode◁"
            + "NAME ▷sprId◁\n"
            + "DLG ▷instanceDlgId◁\n"
            + "POS ▷instanceFloorId◁ ▷x◁,▷y◁\n"
            + "▷colorLine◁"
            ;

    static String instanceDialogCodeTemplate = ""
            + "DLG ▷instanceDlgId◁\n"
            + "\"\"\"\n"
            + "{var_pointer_eraseTargetId = \"▷sprId◁\"}\n"
            + "{var_pointer_eraseSpriteRoomId = \"▷instanceFloorId◁\"}\n"
            + "(jump \"▷prototypeDlgId◁\")\n"
            + "\"\"\"\n"
            + "NAME ▷instanceDlgId◁\n"
            ;

    static String prototypeDialogTemplate = ""
            + "DLG ▷prototypeDlgId◁\n"
            + "\"\"\"\n"
            + "{\n" + 
            "  - {item \"▷keyItemId◁\"} > 0 ?\n" + 
            "    {item \"▷keyItemId◁\" {{item \"▷keyItemId◁\"} - 1}}\n" + 
            "    You use {printItem \"▷keyItemId◁\"} open it.(eraseAllByPointerNow \"SPR, var_pointer_eraseTargetId, var_pointer_eraseSpriteRoomId\")(jump \"fun_updateUI_all\")\n" + 
            "  - else\n" + 
            "    The door need {printItem \"▷keyItemId◁\"}, You can't open it.\n" + 
            "}\n"
            + "\"\"\"\n"
            + "NAME ▷prototypeDlgId◁\n"
            ;
    /**
     * e.g. yellowDoor
     */
    @Getter
    String bitsyBaseId;
    String prototypeDlgId;
    /**
     * e.g. item_yellowKey
     */
    @Setter
    String keyItemId;
    
    public TowerBitsyDoorModel(String bitsyBaseId) {
        this.bitsyBaseId = bitsyBaseId;
        this.prototypeDlgId = "dlg_" + bitsyBaseId + "_prototype";
    }

    @Setter
    private String frameCode;
    @Setter
    private Integer color;
    
    @Getter
    @Setter
    private int towerId;

    
    
    @Data
    @AllArgsConstructor
    public static class DoorInstanceInfo {
        String roomId;
        String roomBaseId;
        int x;
        int y;
    }
    
    
    private void appendInstanceSpritePart(StringBuilder builder, DoorInstanceInfo instanceInfo, String sprId, String instanceDlgId) {
        var code = instanceSpriteTemplate
                .replace("▷sprId◁", sprId)
                .replace("▷frameCode◁", frameCode)
                .replace("▷instanceDlgId◁", instanceDlgId)
                .replace("▷instanceFloorId◁", instanceInfo.getRoomId())
                .replace("▷x◁", String.valueOf(instanceInfo.getX() + TowerBitsyMapModel.playArea_X_offset))
                .replace("▷y◁", String.valueOf(instanceInfo.getY() + TowerBitsyMapModel.playArea_Y_offset))
                .replace("▷colorLine◁", color == null ? "" : "COL " + color + "\n")
                ;
        builder.append(providerComment()).append(code).append("\n");
    }
    
    private void appendInstanceDialogPart(StringBuilder builder, DoorInstanceInfo instanceInfo, String sprId, String instanceDlgId) {
        var code = instanceDialogCodeTemplate
                .replace("▷instanceDlgId◁", instanceDlgId)
                .replace("▷sprId◁", sprId)
                .replace("▷instanceFloorId◁", instanceInfo.getRoomId())
                .replace("▷prototypeDlgId◁", prototypeDlgId)
                ;
        builder.append(providerComment()).append(code).append("\n");
    }
    
    private void appendPrototypeDialogPart(StringBuilder builder) {
        var code = prototypeDialogTemplate
                .replace("▷prototypeDlgId◁", prototypeDlgId)
                .replace("▷keyItemId◁", keyItemId)
                ;
        builder.append(providerComment()).append(code).append("\n");
    }

    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        List<DoorInstanceInfo> instanceInfos = gameDataBuilder.getDoorInstanceInfoMap().get(this.towerId);
        if (instanceInfos == null || instanceInfos.isEmpty()) {
            return;
        }
        for (var instanceInfo : instanceInfos) {
            var instanceBaseId = bitsyBaseId + "_" + instanceInfo.getRoomBaseId() + "_" + instanceInfo.getX() + "_" + instanceInfo.getY();
            var sprId = "spr_" + instanceBaseId;
            var instanceDlgId = "dlg_" + instanceBaseId + "_instance";
            appendInstanceSpritePart(gameDataBuilder.getSpritePartBuilder(), instanceInfo, sprId, instanceDlgId);
            appendInstanceDialogPart(gameDataBuilder.getDialogPartBuilder(), instanceInfo, sprId, instanceDlgId);
        }
        appendPrototypeDialogPart(gameDataBuilder.getDialogPartBuilder());
    }

    
}
