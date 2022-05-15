package hundun.tool.factory.bitsy;

import java.util.Map;

import hundun.tool.factory.bitsy.tower.GameDataBuilder;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/05/24
 */
public abstract class AbstractGameDataBuilder {
    public static final String TEMPLATE_REPLACE_START_PLACEHOLD = "$";
    
    @Setter
    protected String gameDataTemplate;
    
    @Setter
    protected Map<String, String> globalInlineValues;
    
    public abstract String buildGameData();
    
    protected static String handleInlineReplace(String gameDataTemplate, Map<String, String> inlineValues) {
        if (inlineValues != null) {
            for (var entry : inlineValues.entrySet()) {
                String realKey = GameDataBuilder.TEMPLATE_REPLACE_START_PLACEHOLD + entry.getKey();
                gameDataTemplate = gameDataTemplate.replace(realKey, entry.getValue());
            }
        }
        return gameDataTemplate;
    }
}
