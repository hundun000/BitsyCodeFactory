package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/04/16
 */
public class TowerBitsyMonsterModel {
    
    /**
     * e.g. 
        SPR #sprId#
        #frameCode#
        NAME #sprId#
        DLG #instanceDlgId#
        POS #instanceFloorId# #x#,#y#
        
     */
    static String monsterCodeTemplate = ""
            + "SPR #sprId#\n"
            + "#frameCode#\n"
            + "NAME #sprId#\n"
            + "DLG #instanceDlgId#\n"
            + "POS #instanceFloorId# #x#,#y#\n"
            ;
    /**
     * e.g. 
     
        DLG #instanceDlgId#
        """
        {var_pointer_eraseTargetId = "#sprId#"}
        {var_pointer_eraseSpriteRoomId = "#floorId#"}
        (jump "#prototypeDlgId#")
        """
        NAME #instanceDlgId#
     */
    static String instanceDialogCodeTemplate = ""
            + "DLG #instanceDlgId#\n"
            + "\"\"\"\n"
            + "{var_pointer_eraseTargetId = \"#sprId#\"}\n"
            + "{var_pointer_eraseSpriteRoomId = \"#floorId#\"}\n"
            + "(jump \"#prototypeDlgId#\")\n"
            + "\"\"\"\n"
            + "NAME #instanceDlgId#\n"
            ;
    /**
     * e.g. 

        DLG #prototypeDlgId#
        """
        {arg_calculateBattle_ememyATK = #atk#}
        {arg_calculateBattle_ememyDEF = #def#}
        {arg_calculateBattle_ememyHP = #hp#}
        {arg_calculateBattle_ememyReward = #reward#}
        {arg_calculateBattle_ememyName = "#name#"}
        (jump "fun_calculateBattle")
        """
        NAME #prototypeDlgId#
        
     */
    static String prototypeDialogTemplate = ""
            + "DLG #prototypeDlgId#\n"
            + "\"\"\"\n"
            + "{arg_calculateBattle_ememyATK = #atk#}\n"
            + "{arg_calculateBattle_ememyDEF = #def#}\n"
            + "{arg_calculateBattle_ememyHP = #hp#}\n"
            + "{arg_calculateBattle_ememyReward = #reward#}\n"
            + "{arg_calculateBattle_ememyName = \"#name#\"}\n"
            + "(jump \"fun_calculateBattle\")\n"
            + "\"\"\"\n"
            + "NAME #prototypeDlgId#\n"
            ;
    
    /**
     * e.g. slime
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
    
    private List<MonsterInstanceInfo> monsterInstanceInfos = new ArrayList<>();
    @Getter
    @Setter
    private int towerId;

    
    
    @Data
    @AllArgsConstructor
    public static class MonsterInstanceInfo {
        String floorId;
        int floor;
        int x;
        int y;
    }
    
    
    private void appendInstanceMonsterPart(StringBuilder builder, MonsterInstanceInfo monsterInstanceInfo, String sprId, String instanceDlgId) {
        var code = instanceDialogCodeTemplate
                .replace("#sprId#", sprId)
                .replace("#instanceDlgId#", instanceDlgId)
                .replace("#instanceFloorId#", monsterInstanceInfo.getFloorId())
                .replace("#x#", String.valueOf(monsterInstanceInfo.getX()))
                .replace("#y#", String.valueOf(monsterInstanceInfo.getX()))
                ;
        builder.append(code).append("\n");
    }
    
    private void appendInstanceDialogPart(StringBuilder builder, MonsterInstanceInfo monsterInstanceInfo, String sprId, String prototypeDlgId, String instanceDlgId) {
        var code = instanceDialogCodeTemplate
                .replace("#instanceDlgId#", instanceDlgId)
                .replace("#sprId#", sprId)
                .replace("#floorId#", monsterInstanceInfo.getFloorId())
                .replace("#prototypeDlgId#", prototypeDlgId)
                ;
        builder.append(code).append("\n");
    }
    
    private void appendPrototypeDialogPart(StringBuilder builder, String prototypeDlgId) {
        var code = prototypeDialogTemplate
                .replace("#prototypeDlgId#", prototypeDlgId)
                .replace("#atk#", String.valueOf(atk))
                .replace("#def#", String.valueOf(def))
                .replace("#hp#", String.valueOf(hp))
                .replace("#reward#", String.valueOf(reward))
                .replace("#name#", name)
                ;
        builder.append(code).append("\n");
    }
    
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        var prototypeDlgId = "fun_" + name + "_intoBattle";
        for (var instanceInfo : monsterInstanceInfos) {
            var baseId = name + "_" + instanceInfo.getFloor() + "_" + instanceInfo.getX() + "_" + instanceInfo.getY();
            var sprId = "spr_" + baseId;
            var instanceDlgId = "dlg_" + baseId + "_intoBattle";
            appendInstanceMonsterPart(gameDataBuilder.getMonsterPartBuilder(), instanceInfo, sprId, instanceDlgId);
            appendInstanceDialogPart(gameDataBuilder.getMonsterDialogPartBuilder(), instanceInfo, sprId, prototypeDlgId, instanceDlgId);
        }
        appendPrototypeDialogPart(gameDataBuilder.getMonsterDialogPartBuilder(), prototypeDlgId);
    }

    public void addInstance(String floorId, int floor, int row, int col) {
        monsterInstanceInfos.add(new MonsterInstanceInfo(floorId, floor, col, row));
    }

    
}
