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
public class TowerBitsyMonsterModel implements IBitsyCodeProvider<GameDataBuilder>{
    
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
            + "{arg_calculateBattle_ememyATK = ▷atk◁}\n"
            + "{arg_calculateBattle_ememyDEF = ▷def◁}\n"
            + "{arg_calculateBattle_ememyHP = ▷hp◁}\n"
            + "{arg_calculateBattle_ememyReward = ▷reward◁}\n"
            + "{arg_calculateBattle_ememyExp = ▷exp◁}\n"
            + "{arg_calculateBattle_ememyName = \"▷name◁\"}\n"
            + "(jump \"fun_calculateBattle\")\n"
            + "\"\"\"\n"
            + "NAME ▷prototypeDlgId◁\n"
            ;
    /**
     * e.g. smallSlime
     */
    String bitsyBaseId;
    String prototypeDlgId;
    
    public TowerBitsyMonsterModel(String bitsyBaseId) {
        this.bitsyBaseId = bitsyBaseId;
        this.prototypeDlgId = "dlg_" + bitsyBaseId + "_prototype";
    }
    
    
    /**
     * e.g. small-slime
     */
    @Setter
    private String name;
    @Setter
    private int atk;
    @Setter
    private int def;
    @Setter
    private int hp;
    @Setter
    private int reward;
    @Setter
    private int exp;
    /**
     * e.g. 
        00000000
        00000000
        00111000
        01000100
        10000010
        10101010
        10000010
        01111100
        >
        00000000
        00000000
        00011100
        00100010
        01000001
        01010101
        01000001
        00111110
     */
    @Setter
    private String frameCode;

    /**
     * PAL 0 的 COL 索引；null 表示使用默认 sprite 色。
     */
    @Setter
    private Integer color;
    
    @Getter
    @Setter
    private int towerId;

    
    
    @Data
    @AllArgsConstructor
    public static class MonsterInstanceInfo {
        String roomId;
        String roomBaseId;
        int x;
        int y;
    }
    
    
    private void appendInstanceSpritePart(StringBuilder builder, MonsterInstanceInfo monsterInstanceInfo, String sprId, String instanceDlgId) {
        var code = instanceSpriteTemplate
                .replace("▷sprId◁", sprId)
                .replace("▷frameCode◁", frameCode)
                .replace("▷instanceDlgId◁", instanceDlgId)
                .replace("▷instanceFloorId◁", monsterInstanceInfo.getRoomId())
                .replace("▷x◁", String.valueOf(monsterInstanceInfo.getX() + TowerBitsyMapModel.playArea_X_offset))
                .replace("▷y◁", String.valueOf(monsterInstanceInfo.getY() + TowerBitsyMapModel.playArea_Y_offset))
                .replace("▷colorLine◁", color == null ? "" : "COL " + color + "\n")
                ;
        builder.append(providerComment()).append(code).append("\n");
    }
    
    private void appendInstanceDialogPart(StringBuilder builder, MonsterInstanceInfo monsterInstanceInfo, String sprId, String prototypeDlgId, String instanceDlgId) {
        var code = instanceDialogCodeTemplate
                .replace("▷instanceDlgId◁", instanceDlgId)
                .replace("▷sprId◁", sprId)
                .replace("▷instanceFloorId◁", monsterInstanceInfo.getRoomId())
                .replace("▷prototypeDlgId◁", prototypeDlgId)
                ;
        builder.append(providerComment()).append(code).append("\n");
    }
    
    private void appendPrototypeDialogPart(StringBuilder builder) {
        var code = prototypeDialogTemplate
                .replace("▷prototypeDlgId◁", prototypeDlgId)
                .replace("▷atk◁", String.valueOf(atk))
                .replace("▷def◁", String.valueOf(def))
                .replace("▷hp◁", String.valueOf(hp))
                .replace("▷reward◁", String.valueOf(reward))
                .replace("▷exp◁", String.valueOf(exp))
                .replace("▷name◁", name)
                ;
        builder.append(providerComment()).append(code).append("\n");
    }
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        List<MonsterInstanceInfo> monsterInstanceInfos = gameDataBuilder.getMonsterInstancesMap().get(this.towerId);
        if (monsterInstanceInfos == null || monsterInstanceInfos.isEmpty()) {
            return;
        }
        for (var instanceInfo : monsterInstanceInfos) {
            var instanceBaseId = bitsyBaseId + "_" + instanceInfo.getRoomBaseId() + "_" + instanceInfo.getX() + "_" + instanceInfo.getY();
            var sprId = "spr_" + instanceBaseId;
            var instanceDlgId = "dlg_" + instanceBaseId + "_instance";
            appendInstanceSpritePart(gameDataBuilder.getSpritePartBuilder(), instanceInfo, sprId, instanceDlgId);
            appendInstanceDialogPart(gameDataBuilder.getDialogPartBuilder(), instanceInfo, sprId, prototypeDlgId, instanceDlgId);
        }
        appendPrototypeDialogPart(gameDataBuilder.getDialogPartBuilder());
    }

    
}
