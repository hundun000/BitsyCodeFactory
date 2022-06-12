package hundun.tool.factory.bitsy.farm;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.yaml.snakeyaml.Yaml;

import com.mymt.bean.MonsterBean;
import com.mymt.data.MonsterData;

import hundun.tool.factory.bitsy.farm.config.FarmConfig;
import hundun.tool.factory.bitsy.farm.config.FarmConfig.WildSlotConfig;
import hundun.tool.factory.bitsy.farm.model.WildSlotModel;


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
        System.out.println(gameDataBuilder.build());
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
        gameDataBuilder.setGlobalInlineMap(farmConfig.getGlobalInlineValues());
        gameDataBuilder.loadInlinePartsFolder("data/farm/constInlineParts");
        
        
        
        gameDataBuilder.registerMap();
        gameDataBuilder.registerNewDayLogic();
        
        for (var config : farmConfig.getWildSlotConfigs()) {
            var model = new WildSlotModel();
            model.setGameId(config.getGameId());
            model.setGainItemId(config.getGainItemId());
            model.setEmptyFrameCode(config.getEmptyFrameCode());
            model.setHarvestFrameCode(config.getHarvestFrameCode());
            gameDataBuilder.registerWildSlotModel(model);
            config.getInstanceListOfRoomMap().forEach((roomGameId, instanceList) -> {
                instanceList.forEach(pos -> {
                    gameDataBuilder.tryAddWildSlotInstance(config.getGameId(), roomGameId, pos.get(0), pos.get(1));
                });
            });
        }

        
    }
}
