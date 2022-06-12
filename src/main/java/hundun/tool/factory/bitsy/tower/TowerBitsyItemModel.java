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
            ;
    @Setter
    @Getter
    int towerId;
    @Getter
    @Setter
    String itemId;
    @Getter
    @Setter
    String name;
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
    @Getter
    @Setter
    Map<String, String> inlineValues;
    
    private void appendPrototypePart(StringBuilder builder) {
        
        var itemDlgId = "dlg_" + name;
        var code = itemCodeTemplate
                .replace("#itemId#", itemId)
                .replace("#frameCode#", frameCode)
                .replace("#itemDlgId#", itemDlgId)
                ;
        builder.append(code).append("\n");
    }
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        appendPrototypePart(gameDataBuilder.getItemPartBuilder());
    }


}
