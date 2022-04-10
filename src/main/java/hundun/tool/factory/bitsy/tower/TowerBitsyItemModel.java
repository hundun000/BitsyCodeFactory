package hundun.tool.factory.bitsy.tower;
/**
 * @author hundun
 * Created on 2022/04/16
 */
@Deprecated
public class TowerBitsyItemModel {
    /**
     * e.g. 
        ITM #sprId#
        #frameCode#
        NAME #sprId#
        DLG #instanceDlgId#
     */
    static String itemCodeTemplate;
    
    int towerId;
    String bitsyId;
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
    String frameCodes;
    String instanceDlgId;
    

}
