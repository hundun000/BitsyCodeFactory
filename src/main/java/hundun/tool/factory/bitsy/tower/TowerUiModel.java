package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.List;

import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import lombok.Getter;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/06/21
 */
public class TowerUiModel implements IBitsyCodeProvider<GameDataBuilder>{
    
    static String tileCodeTemplate =
            "TIL #tileId#\n" + 
            "00111000\n" + 
            "01000100\n" + 
            "00001000\n" + 
            "00010000\n" + 
            "00100000\n" + 
            "00000000\n" + 
            "00100000\n" + 
            "00000001\n" + 
            "NAME #tileId#\n"
            ;
    
    //private int bit;
    
    //private String varIdStart;
    @Getter
    private List<String> uiTileIdList = new ArrayList<>();
    @Getter
    private List<String> varIdList = new ArrayList<>();
    
    public TowerUiModel(int bit, String varIdStart, String uiTileIdStart) {
        //this.bit = bit;
        //this.varIdStart = varIdStart;
        
        for (int i = 0; i < bit; i++) {
            if (varIdStart != null) {
                varIdList.add(varIdStart + i);
            }
            uiTileIdList.add(uiTileIdStart + i);
        }
    }
    

    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        varIdList.forEach(varId -> gameDataBuilder.getVarDefines().put(varId, "-1"));
        
        var stringBuilder = new StringBuilder();
        uiTileIdList.forEach(uiTileId -> {
            String code = tileCodeTemplate
                    .replace("#tileId#", uiTileId);
            stringBuilder.append(providerComment()).append(code).append("\n");
        });
        gameDataBuilder.getTilePartBuilder().append(stringBuilder.toString());
        
    }
}
