package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

public class TowerBitsyMapModel {
    
    static final int MAP_WIDTH = 11;
    static final int MAP_HEIGHT = 11;
    
    /**
     * e.g.
        
        ROOM #roomId#
        #roomCode#
        NAME #roomId#
        #allItemCode#
        END #exitDlgId# #exitX#,#exitY#
        PAL 0
     */
    static String mapTemplate;
    
    /**
     * e.g.
        DLG dlg_end
        jump to #nextRoomId# #x#,#y# 
        NAME dlg_end
     */
    static String exitDlgTemplate;
    static final String cellSplit = ",";
    static String wallCode = "sourcp";
    static List<String> defaultTopBoardCodes = Arrays.asList(
            "sourcf,0,0,0,0,0,0,0,source_icon__HP,sourcv,sourcu,sourct,sourcs,UI_playerHP_bit_2,UI_playerHP_bit_1,UI_playerHP_bit_0",
            "sourcg,0,0,0,0,0,0,0,source_icon__ATK,0,0,0,0,0,0,0",
            "source_icon__money,0,0,0,0,0,0,0,source_icon__DEF,0,0,0,0,0,0,0",
            "0,0,0,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp"
    );
    
    static List<String> defaultLeftBoardCodes = Arrays.asList(
            "sourcj,0,0",
            "sourcl,0,0",
            "sourcm,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0"
    );
    
    
    static Map<TowerTile, String> tileCodeMap = new HashMap<>();
    
    static String defaultBottomBoardCode = "0,0,0,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp,sourcp";
    
    static {
        tileCodeMap.put(TowerTile.EMPTY, "0");
        tileCodeMap.put(TowerTile.WALL, wallCode);
    }
    
    String bitsyId;
    int floor;
    int exitX;
    int exitY;
    int nextRoomStartX;
    int nextRoomStartY;
    
    List<String> playAreaCodes;
    
    List<ItemInstanceInfo> itemInstanceInfos = new ArrayList<>();
    
    public TowerBitsyMapModel(int floor, TowerTile[][] dataArray) {
        this.floor = floor;
        init(dataArray);
    }
    
    private void init(TowerTile[][] dataArray) {
        
         
        
        
        this.playAreaCodes = IntStream.range(0, MAP_HEIGHT)
            .mapToObj(row -> {
                String lineCode = IntStream
                        .range(0, MAP_WIDTH)
                        .mapToObj(col -> {
                            TowerTile tile = dataArray[row][col];
                            String code = tileCodeMap.getOrDefault(tile, "til_error");
                            return code;
                        })
                        .collect(Collectors.joining(cellSplit))
                        ;
                return lineCode;
            })
            .collect(Collectors.toList())
            ;
    }
    
    
    @Data
    @AllArgsConstructor
    public static class ItemInstanceInfo {
        String itemId;
        int x;
        int y;
    }
    
    private void appendExitDlgPart(StringBuilder builder, String nextRoomId) {
        builder.append(exitDlgTemplate
                .replace("#nextRoomId#", nextRoomId)
                .replace("#x#", String.valueOf(nextRoomStartX))
                .replace("#y#", String.valueOf(nextRoomStartY))
                );
    }
    
    private void appendMapPart(StringBuilder builder) {
        var baseId = "floor" + floor;
        
        var roomId = "room_" + baseId;
        
        var exitDlgId = "dlg_" + baseId + "_exit";
        var roomCode = dataToCode();
        String allItemCode = itemInstanceInfos.stream()
                .map(info -> "ITM " + info.getItemId() + " " + info.getX() + "," + info.getY())
                .collect(Collectors.joining("\n"));
        builder.append(mapTemplate
                .replace("#roomId#", roomId)
                .replace("#roomCode#", roomCode)
                .replace("#allItemCode#", allItemCode)
                .replace("#exitDlgId#", exitDlgId)
                .replace("#exitX#", String.valueOf(exitX))
                .replace("#exitY#", String.valueOf(exitY))
                );
    }
    
    private String dataToCode() {
        StringBuilder builder = new StringBuilder();
        defaultTopBoardCodes.forEach(line -> builder.append(line).append("\n"));
        IntStream
                .range(0, MAP_HEIGHT)
                .forEach(index -> {
                    builder.append(defaultLeftBoardCodes.get(index));
                    builder.append(playAreaCodes.get(index));
                    builder.append("\n");
                });
        builder.append(defaultBottomBoardCode);
        return builder.toString();
    }

    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        var nextBaseId = "floor" + (floor + 1);
        var nextRoomId = "room_" + nextBaseId;
        appendMapPart(gameDataBuilder.getMapPartBuilder());
        appendExitDlgPart(gameDataBuilder.getMapDialogPartBuilder(), nextRoomId);
    }

    public void addItemInstance(String itemBistyId, int x, int y) {
        
        
    }
    
}
