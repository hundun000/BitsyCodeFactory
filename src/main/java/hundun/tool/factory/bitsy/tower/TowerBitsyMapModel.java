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
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
    static String mapTemplate = ""
            + "ROOM #roomId#\n"
            + "#roomCode#\n"
            + "NAME #roomId#\n"
            + "#allItemCode#\n"
            + "END #exitDlgId# #exitX#,#exitY#\n"
            + "PAL 0";
    
    /**
     * e.g.
        DLG dlg_end
        jump to #nextRoomId# #x#,#y# 
        NAME dlg_end
     */
    static String exitDlgTemplate= ""
            + "DLG dlg_end\n"
            + "jump to #nextRoomId# #x#,#y#\n"
            + "NAME dlg_end"
            ;
    
    
    static final String cellSplit = ",";
    static String wallCode = "sourcp";
    static List<String> defaultTopBoardCodes = Arrays.asList(
            "sourcf,0,0,0,0,0,0,0,source_icon_HP,sourcv,sourcu,sourct,sourcs,UI_playerHP_bit_2,UI_playerHP_bit_1,UI_playerHP_bit_0",
            "sourcg,0,0,0,0,0,0,0,source_icon_ATK,0,0,0,0,0,0,0",
            "source_icon_money,0,0,0,0,0,0,0,source_icon_DEF,0,0,0,0,0,0,0",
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
    @Getter
    private String bitsyId;
    private String baseId;
    @Getter
    private int floor;
    private int exitX;
    private int exitY;
    private int nextRoomStartX;
    private int nextRoomStartY;
    
    private List<String> playAreaCodes;
    
    private List<ItemInstanceInfo> itemInstanceInfos = new ArrayList<>();
    
    public TowerBitsyMapModel(int floor) {
        this.floor = floor;
        this.baseId = "floor" + floor;
        this.bitsyId = "room_" + baseId;
    }
    
    public void lazyInit(TowerTile[][] towerTiles) {
        
         
        
        
        this.playAreaCodes = IntStream.range(0, MAP_HEIGHT)
            .mapToObj(row -> {
                String lineCode = IntStream
                        .range(0, MAP_WIDTH)
                        .mapToObj(col -> {
                            TowerTile tile = towerTiles[row][col];
                            String code = tileCodeMap.get(tile);
                            if (code == null) {
                                code = "TILE_CODE_NOT_FOUND";
                                log.warn("tile = {} not found code", tile);
                            }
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
        String roomId;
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
    
    private void appendMapPart(StringBuilder builder, List<ItemInstanceInfo> itemInstanceInfos) {
        
        
        var exitDlgId = "dlg_" + baseId + "_exit";
        var roomCode = dataToCode();
        
        String allItemCode = itemInstanceInfos.stream()
                .map(info -> "ITM " + info.getItemId() + " " + info.getX() + "," + info.getY())
                .collect(Collectors.joining("\n"));
        builder.append(mapTemplate
                .replace("#roomId#", bitsyId)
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
                    builder.append(",").append(wallCode).append(",");
                    builder.append(playAreaCodes.get(index));
                    builder.append(",").append(wallCode).append("\n");
                });
        builder.append(defaultBottomBoardCode);
        return builder.toString();
    }

    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        var nextBaseId = "floor" + (floor + 1);
        var nextRoomId = "room_" + nextBaseId;
        var itemInstanceInfos = gameDataBuilder.getItemInstancesMap().values().stream()
                .flatMap(list -> list.stream())
                .filter(info -> info.getRoomId().equals(this.bitsyId))
                .collect(Collectors.toList());
        appendMapPart(gameDataBuilder.getMapPartBuilder(), itemInstanceInfos);
        appendExitDlgPart(gameDataBuilder.getMapDialogPartBuilder(), nextRoomId);
    }
    
}
