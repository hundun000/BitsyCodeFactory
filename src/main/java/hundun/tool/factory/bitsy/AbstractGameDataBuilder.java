package hundun.tool.factory.bitsy;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.tower.GameDataBuilder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author hundun
 * Created on 2022/05/24
 */
@Slf4j
public abstract class AbstractGameDataBuilder {
    public static final String TEMPLATE_REPLACE_START_PLACEHOLD = "▷";
    public static final String TEMPLATE_REPLACE_END_PLACEHOLD = "◁";
    
    @Setter
    protected String gameDataTemplate;
    protected boolean skipConstPart = false;
    
    @Getter
    protected StringBuilder tilePartBuilder = new StringBuilder();
    @Getter
    protected StringBuilder roomPartBuilder = new StringBuilder();
    @Getter
    protected StringBuilder dialogPartBuilder = new StringBuilder();
    @Getter
    protected StringBuilder spritePartBuilder = new StringBuilder();
    @Getter
    protected StringBuilder itemPartBuilder = new StringBuilder();
    
    @Getter
    @Setter
    protected Map<String, String> templatePartInlineMap = new HashMap<>();
    @Getter
    @Setter
    protected Map<String, String> globalReplaceMap = new HashMap<>();
    @Getter
    protected Map<String, String> varDefines = new LinkedHashMap<>();
    
    protected abstract void appendAll();
    
    public String build() {
        appendAll();
        
        String modifiedGameDataTemplate = gameDataTemplate;
        
        modifiedGameDataTemplate = handleGlobalAndTemplatePartInlineReplace(modifiedGameDataTemplate);
        
        return modifiedGameDataTemplate
                .replace(toKey("dynamic_tilePart"), tilePartBuilder.toString())
                .replace(toKey("dynamic_roomPart"), roomPartBuilder.toString())
                .replace(toKey("dynamic_itemPart"), itemPartBuilder.toString())
                .replace(toKey("dynamic_spritePart"), spritePartBuilder.toString())
                .replace(toKey("dynamic_dialogPart"), dialogPartBuilder.toString())
                .replace(toKey("dynamic_varPart"), buildVarDefinePartCode())
                ;
    }
    
    private static String toKey(String id) {
        return TEMPLATE_REPLACE_START_PLACEHOLD + id + TEMPLATE_REPLACE_END_PLACEHOLD;
    }
    
    private static String handleInlineReplace(String gameDataTemplate, Map<String, String> map) {
        if (map != null) {
            for (var entry : map.entrySet()) {
                String realKey = toKey(entry.getKey());
                gameDataTemplate = gameDataTemplate.replace(realKey, entry.getValue());
            }
        }
        return gameDataTemplate;
    }
    
    public void addGlobalReplaceMap(Map<String, String> map) {
        if (map != null) {
            globalReplaceMap.putAll(map);
        }
    }
    
    protected String handleGlobalAndTemplatePartInlineReplace(String gameDataTemplate) {
        gameDataTemplate = handleInlineReplace(gameDataTemplate, templatePartInlineMap);
        gameDataTemplate = handleInlineReplace(gameDataTemplate, globalReplaceMap);
        return gameDataTemplate;
    }

    protected String buildVarDefinePartCode() {
        StringBuilder varDefinePartBuilder = new StringBuilder();
        varDefinePartBuilder.append(IBitsyCodeProvider.providerComment(this.getClass())).append("# --------------------\n\n");
        varDefines.entrySet().forEach(entry -> {
            varDefinePartBuilder.append("VAR ").append(entry.getKey()).append("\n");
            varDefinePartBuilder.append(entry.getValue()).append("\n\n");
        });
        return varDefinePartBuilder.toString();
    }
    
    public void loadInlinePartsFolder(String folder) {
        if (!skipConstPart) {
            try {
                File inlinePartsFolder = new File(folder);
                for (var inlineFile : inlinePartsFolder.listFiles()) {
                    String inlinePart = Files.readString(inlineFile.toPath());
                    inlinePart = "# ------ file " + inlineFile.getName() + " ------\n\n" + inlinePart;
                    templatePartInlineMap.put(inlineFile.getName(), inlinePart);
                }
            } catch (Exception e) {
                log.error("loadInlinePartsFolder error: ", e);
            }
        }
        
    }
            
            
}
