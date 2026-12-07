package hundun.tool.factory.bitsy.tower;

import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import hundun.tool.factory.bitsy.tower.TowerBitsyMonsterModel.MonsterInstanceInfo;
import lombok.Getter;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/04/16
 */
public class TowerBitsyItemModel  implements IBitsyCodeProvider<GameDataBuilder>{

    static String itemCodeTemplate = ""
            + "ITM #itemId#\n"
            + "#frameCode#"
            + "NAME #itemId#\n"
            + "DLG #itemDlgId#\n"
            + "#colorLine#"
            ;
    @Setter
    @Getter
    String bitsyBaseId;    
    @Setter
    @Getter
    int towerId;


    /**
     * e.g. 
        00010000
        00101000
        01000100
        10100010
        10000010
        01000100
        00101000
        00010000
     */
    @Setter
    String frameCode;
    @Setter
    Integer color;
    @Getter
    @Setter
    Map<String, String> inlineValues;
    
    public String getItemId() {
        return "item_" + bitsyBaseId;
    }
    
    private void appendPrototypePart(StringBuilder builder) {
        
        var itemDlgId = "dlg_" + bitsyBaseId;
        var code = itemCodeTemplate
                .replace("#itemId#", getItemId())
                .replace("#frameCode#", frameCode)
                .replace("#itemDlgId#", itemDlgId)
                .replace("#colorLine#", color == null ? "" : "COL " + color + "\n")
                ;
        builder.append(code).append("\n");
    }
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        appendPrototypePart(gameDataBuilder.getItemPartBuilder());
    }


}
