package hundun.tool.factory.bitsy.farm;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.yaml.snakeyaml.Yaml;

import com.mymt.bean.MonsterBean;
import com.mymt.data.MonsterData;

import hundun.tool.factory.bitsy.farm.config.FarmConfig;
import hundun.tool.factory.bitsy.farm.config.FarmConfig.WildSlotConfig;
import hundun.tool.factory.bitsy.farm.model.WildSlotModel;
import hundun.tool.factory.bitsy.farm.model.WildSpawnModel;
import lombok.extern.slf4j.Slf4j;


/**
 * @author hundun
 * Created on 2022/05/27
 */
@Slf4j
public class CodeFactory {
    
    public static void main(String[] args) throws IOException {
        GameDataBuilder gameDataBuilder = new GameDataBuilder();
        initFromYml(gameDataBuilder);
//        initInstance(gameDataBuilder);
//        initMap(gameDataBuilder);
        writeToFile(gameDataBuilder);
        log.info("done");
    }
    
    private static void writeToFile(GameDataBuilder gameDataBuilder) throws IOException  {
        String text = gameDataBuilder.build();
        Path filePath = Path.of("data/farm/output/gamedata.bitsy");
        Files.writeString(filePath, text);
    }
    
    private static void initFromYml(GameDataBuilder gameDataBuilder) throws IOException {
        
        Path filePath = Path.of("data/farm/BitsyCodeFactoryData.yml");

        String content = Files.readString(filePath);
        Yaml yaml = new Yaml();
        FarmConfig farmConfig = yaml.load(content);
        
        Path templatePath = Path.of("data/farm/GameDataTemplate.txt");
        String template = Files.readString(templatePath);
        
        gameDataBuilder.setGameDataTemplate(template);
        gameDataBuilder.setGlobalReplaceMap(farmConfig.getGlobalInlineValues());
        gameDataBuilder.loadInlinePartsFolder("data/farm/constInlineParts");
        
        
        
        gameDataBuilder.registerMap();
        
        for (var config : farmConfig.getWildSlotConfigs()) {
            var model = new WildSlotModel();
            model.setPrototypeId(config.getGameId());
            model.setGameDescription(config.getGainItemGameDescription());
            model.setGainItemId(config.getGainItemId());
            model.setPrototypeEmptySprFrameCode(config.getEmptyFrameCode());
            model.setPrototypeHarvestSprFrameCode(config.getHarvestFrameCode());
            gameDataBuilder.registerWildSlotModel(model);
            gameDataBuilder.addGlobalReplaceMap(config.getGlobalReplaceMap());
            config.getInstanceListOfRoomMap().forEach((roomGameId, instanceList) -> {
                for (int i = 0; i < instanceList.size(); i++) {
                    List<Integer> pos = instanceList.get(i);
                    gameDataBuilder.tryAddWildSlotInstance(model, i, config.getGameId(), roomGameId, pos.get(0), pos.get(1));
                }
            });
        }

        for (var config : farmConfig.getWildSpawnConfigs()) {
            var model = new WildSpawnModel();
            model.setPrototypeId(config.getPrototypeId());
            model.setGainItemGameDescription(config.getGainItemGameDescription());
            model.setGainItemId(config.getGainItemId());
            model.setPrototypeItemFrameCode(config.getFrameCode());
            var instanceMapCount = config.getInstanceListOfRoomMap().entrySet().stream()
                    .collect(Collectors.toMap(
                            entry -> entry.getKey(), 
                            entry -> entry.getValue().size()
                            ))
                    ;
            model.setInstanceMapCount(instanceMapCount);        
                    
            gameDataBuilder.registerWildSpawnModel(model);
            gameDataBuilder.addGlobalReplaceMap(config.getGlobalReplaceMap());
            config.getInstanceListOfRoomMap().forEach((roomGameId, instanceList) -> {
                for (int i = 0; i < instanceList.size(); i++) {
                    List<Integer> pos = instanceList.get(i);
                    gameDataBuilder.tryAddWildSpawnInstance(model, i, config.getPrototypeId(), roomGameId, pos.get(0), pos.get(1));
                }
            });
        }
    }
}
