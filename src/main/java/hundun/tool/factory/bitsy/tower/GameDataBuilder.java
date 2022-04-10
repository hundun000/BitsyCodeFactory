package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author hundun
 * Created on 2022/04/16
 */
@Slf4j
public class GameDataBuilder {
    @Getter
    private StringBuilder mapPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder mapDialogPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder monsterPartBuilder = new StringBuilder();
    @Getter
    private StringBuilder monsterDialogPartBuilder = new StringBuilder();
    @Setter
    private String headConstPart;
    @Setter
    private String tailConstPart;
    
    private List<TowerBitsyMapModel> mapModels = new ArrayList<>();
    private Map<Integer, String> itemTowerIdToBistyIdMap = new HashMap<>();
    private Map<Integer, TowerBitsyMonsterModel> monsterModels = new HashMap<>();
    

    public void registerMonster(TowerBitsyMonsterModel monsterModel) {
        monsterModels.put(monsterModel.getTowerId(), monsterModel);
    }
    
    public void registerMap(int floor, int[][] rawFloorData) {
        
        TowerTile[][] towerTiles = new TowerTile[TowerBitsyMapModel.MAP_WIDTH][TowerBitsyMapModel.MAP_HEIGHT];
        for (int row = 0; row < TowerBitsyMapModel.MAP_HEIGHT; row++) {
            for (int col = 0; col < TowerBitsyMapModel.MAP_WIDTH; col++) {
                int current = rawFloorData[col][row];
                switch (current) {
                    case 1:
                    case 5:
                        towerTiles[col][row] = TowerTile.WALL;
                        break;
                    default:
                        towerTiles[col][row] = TowerTile.EMPTY;
                        break;
                }
            }
        }
        TowerBitsyMapModel mapModel = new TowerBitsyMapModel(floor, towerTiles);
        for (int row = 0; row < TowerBitsyMapModel.MAP_HEIGHT; row++) {
            for (int col = 0; col < TowerBitsyMapModel.MAP_WIDTH; col++) {
                int towerId = rawFloorData[col][row];
                switch (towerId) {
                    case 2:
                        String itemBistyId = itemTowerIdToBistyIdMap.get(towerId);
                        if (itemBistyId == null) {
                            log.warn("id = {} not found itemBistyId", towerId);
                            continue;
                        }
                        mapModel.addItemInstance(itemBistyId, row, col);
                        break;
                    case 40:
                        var monsterModel = monsterModels.get(towerId);
                        if (monsterModel == null) {
                            log.warn("id = {} not found monsterModel", towerId);
                            continue;
                        }
                        monsterModel.addInstance(mapModel.bitsyId, row, col, towerId);
                        break;
                    default:
                        towerTiles[col][row] = TowerTile.EMPTY;
                        break;
                }
            }
        }
        
        
        
    }
    
    public String buildGameData() {
        mapModels.forEach(model -> model.appendAsBitsyCode(this));
        monsterModels.values().forEach(model -> model.appendAsBitsyCode(this));
        
        return headConstPart + "\n<!-- map object -->\n"
                + mapPartBuilder.toString() + "\n<!-- monster object -->\n"
                + monsterPartBuilder.toString() + "\n<!-- map dlg -->\n"
                + mapDialogPartBuilder.toString() + "\n<!-- monster dlg -->\n"
                + monsterDialogPartBuilder.toString() + "\n<!-- tail const -->\n"
                + tailConstPart
                ;
    }
    

}
