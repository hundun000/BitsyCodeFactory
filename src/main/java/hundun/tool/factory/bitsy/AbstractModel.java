package hundun.tool.factory.bitsy;
/**
 * @author hundun
 * Created on 2022/11/19
 */

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import hundun.tool.factory.bitsy.farm.GameDataBuilder;

public abstract class AbstractModel {
    protected Map<String, Supplier<String>> codeReplaceActionMap = new HashMap<>();
    
    public abstract void appendGlobalReplaceMap(GameDataBuilder gameDataBuilder, Map<String, String> globalReplaceMap);
    
    protected String toGlobalReplaceKey(String base, String sub) {
        return "G_" + base + "_" + sub;
    }
    
    protected String codeReplaceActionAll(String codeTempalte) {
        String code = codeTempalte;
        for (var entry : codeReplaceActionMap.entrySet()) {
            code = code.replace("▷" + entry.getKey() + "◁", entry.getValue().get());
        }
        return code;
    }
    
    public static abstract class AbstractInstanceInfo<T_MODEL extends AbstractModel> {
        protected final T_MODEL model;
        protected Map<String, Supplier<String>> codeReplaceActionMap = new HashMap<>();
        
        public AbstractInstanceInfo(T_MODEL model) {
            this.model = model;
        }
        
        public String codeReplaceActionAll(String codeTempalte) {
            String code = model.codeReplaceActionAll(codeTempalte);
            for (var entry : codeReplaceActionMap.entrySet()) {
                code = code.replace("▷" + entry.getKey() + "◁", entry.getValue().get());
            }
            return code;
        }
    }
}
