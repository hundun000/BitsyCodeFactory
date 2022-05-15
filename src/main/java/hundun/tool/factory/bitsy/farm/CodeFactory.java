package hundun.tool.factory.bitsy.farm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.yaml.snakeyaml.Yaml;

import com.mymt.bean.MonsterBean;
import com.mymt.data.MonsterData;

import hundun.tool.factory.bitsy.farm.FarmConfig.WildSlotConfig;


/**
 * @author hundun
 * Created on 2022/05/27
 */
public class CodeFactory {
    public static void main(String[] args) throws IOException {
        GameDataBuilder gameDataBuilder = new GameDataBuilder();
        initFromYml(gameDataBuilder);
//        initInstance(gameDataBuilder);
//        initMap(gameDataBuilder);
        System.out.println(gameDataBuilder.buildGameData());
        //log.info("done");
    }
    
    
    private static void initFromYml(GameDataBuilder gameDataBuilder) throws IOException {
        
        Path filePath = Path.of("data/farm/BitsyCodeFactoryData.yml");

        String content = Files.readString(filePath);
        Yaml yaml = new Yaml();
        FarmConfig farmConfig = yaml.load(content);
        
        Path templatePath = Path.of("data/farm/GameDataTemplate.txt");
        String template = Files.readString(templatePath);
        
        gameDataBuilder.setGameDataTemplate(template);
        gameDataBuilder.setGlobalInlineValues(farmConfig.getGlobalInlineValues());

        
        for (var config : farmConfig.getWildSlotConfigs()) {
            var model = new WildSlotModel();
            model.setGameId(config.getGameId());
            model.setGainItemId(config.getGainItemId());
            gameDataBuilder.registerWildSlotModel(model);
        }

        
    }
}
