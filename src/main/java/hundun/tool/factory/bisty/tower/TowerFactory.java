package hundun.tool.factory.bisty.tower;

import java.awt.event.ItemEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TowerFactory {
    public static final String cellSplit = ",";
    static String wall = "sourcp";
    static List<String> defaultTopBoardCodes = Arrays.asList(
            "sourcf,0,0,0,0,0,0,0,source_icon__HP,sourcv,sourcu,sourct,sourcs,UI_playerHP_bit_2,UI_playerHP_bit_1,UI_playerHP_bit_0",
            "sourcg,0,0,0,0,0,0,0,source_icon__ATK,0,0,0,0,0,0,0",
            "source_icon__money,0,0,0,0,0,0,0,source_icon__DEF,0,0,0,0,0,0,0"
    );
    
    static List<String> defaultLeftBoardCodes = Arrays.asList(
            "0,0,0,",
            "sourcj,0,0,",
            "sourcl,0,0,",
            "sourcm,0,0,",
            "0,0,0,",
            "0,0,0,",
            "0,0,0,",
            "0,0,0,",
            "0,0,0,",
            "0,0,0,",
            "0,0,0,",
            "0,0,0,",
            "0,0,0,"
    );
    
    public static final int topBoardHeight = 3;
    public static final int leftBoardHeight = 13;
    public static final int wallHeight = 1;
    public static final int wallWidth = 1;
    public static final int leftBoardWidth = 3;
    public static final int mapWidth = 16;
    public static final int wallAreaWidth = mapWidth - leftBoardWidth;
    public static final int playAreaHeight = leftBoardHeight - wallHeight * 2;
    
    public static final int wallStartY = topBoardHeight - 1;
    public static final int playAreaStartY = topBoardHeight + wallHeight - 1;
    public static final int playAreaStartX = leftBoardWidth + wallWidth - 1;
    
    public List<String> bistyMapTextToPlayAreaText(List<String> playAreaLines) {
        TowerBistyMap bistyMap = newBistyMap(playAreaLines);
        return bistyMap.getPlayAreaCodes();
    }
    
    public List<String> playAreaTextToBistyMapText(List<String> lines) {
        TowerBistyMap bistyMap = newBistyMap(lines);
        List<String> result = new ArrayList<>();
        result.addAll(bistyMap.getTopBoardCodes());
        result.addAll(IntStream
                .range(0, leftBoardHeight)
                .mapToObj(item -> {
                    int playAreaIndex = item - wallHeight;
                    if (playAreaIndex > 0 && playAreaIndex < playAreaHeight) {
                        return leftBoardCodeAndWallAndPlayAreaToLine(bistyMap.getLeftBoardCodes().get(item), bistyMap.getPlayAreaCodes().get(playAreaIndex));
                    } else {
                        return leftBoardCodeAndWallToLine(bistyMap.getLeftBoardCodes().get(item));
                    }
                })
                .collect(Collectors.toList()));
        return result;
    }
    
    private static String leftBoardCodeAndWallToLine(String leftBoardCode) {
        return leftBoardCode + IntStream.range(0, wallAreaWidth).mapToObj(i -> wall).collect(Collectors.joining(cellSplit));
    }
    
    private static String leftBoardCodeAndWallAndPlayAreaToLine(String leftBoardCode, String playAreaCode) {
        return leftBoardCode + wall + cellSplit + playAreaCode + wall;
    }
    
    private static TowerBistyMap newBistyMap(List<String> playAreaLines) {
        return new TowerBistyMap(
                defaultTopBoardCodes,
                defaultLeftBoardCodes,       
                playAreaLines
                );
    }
    
    private static TowerBistyMap textToBistyMap(List<String> lines) {
        return new TowerBistyMap(
                lines.subList(0, topBoardHeight),
                lines.subList(topBoardHeight, topBoardHeight + leftBoardHeight).stream()
                        .map(item -> item.substring(0, leftBoardWidth))
                        .collect(Collectors.toList()),       
                textToPlayArea(lines.subList(topBoardHeight, topBoardHeight + leftBoardHeight))
                );
    }


    private static List<String> textToPlayArea(List<String> lines) {
        return lines.stream().map(item -> item).collect(Collectors.toList());
    }
    
    
}
