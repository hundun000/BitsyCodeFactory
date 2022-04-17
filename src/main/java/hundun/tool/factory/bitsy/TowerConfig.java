package hundun.tool.factory.bitsy;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Data;

/**
 * @author hundun
 * Created on 2022/04/21
 */
@Data
public class TowerConfig {
    
    String headConstPart;
    String tailConstPart;
    LinkedHashMap<String, MonsterConfig> monsterConfigMap;
    
    @Data
    public static class MonsterConfig {
        int towerId;
        String frameCode;
    }
}
