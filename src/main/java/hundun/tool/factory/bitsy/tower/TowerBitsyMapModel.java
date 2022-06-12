package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TowerBitsyMapModel  implements IBitsyCodeProvider<GameDataBuilder>{
    
    public static final int MAP_WIDTH = 11;
    public static final int MAP_HEIGHT = 11;
    public static final int playArea_X_offset = 16 - MAP_WIDTH;
    public static final int playArea_Y_offset = 16 - MAP_HEIGHT;
    
    static String itemInstanceTemplate = "ITM #itemId# #x#,#y#\n";
    
    static String mapTemplate = ""
            + "ROOM #roomId#\n"
            + "#roomCode#\n"
            + "NAME #roomId#\n"
            + "#allItemCode#"
            + "END #exitDlgId# #exitX#,#exitY#\n"
            + "PAL 0";
    
    static String exitDlgTemplate= ""
            + "DLG #exitDlgId#\n"
            + "jump to #nextRoomId# #x#,#y#\n"
            + "NAME #exitDlgId#"
            ;
    
    
    static final String cellSplit = ",";
    static String wallCode = "block";
    static List<String> defaultTopBoardCodes = Arrays.asList(
            "icon_floor,0,0,0,0,0,0,0,icon_HP,UI_playerHP_bit_6,UI_playerHP_bit_5,UI_playerHP_bit_4,UI_playerHP_bit_3,UI_playerHP_bit_2,UI_playerHP_bit_1,UI_playerHP_bit_0",
            "icon_level,0,0,0,0,0,0,0,icon_ATK,0,0,0,0,0,0,0",
            "icon_money,0,0,0,0,0,0,0,icon_DEF,0,0,0,0,0,0,0",
            "0,0,0,block,block,block,block,block,block,block,block,block,block,block,block,block"
    );
    
    static List<String> defaultLeftBoardCodes = Arrays.asList(
            "icon_key_a,0,0",
            "icon_key_b,0,0",
            "icon_key_c,0,0",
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
    
    static String defaultBottomBoardCode = "0,0,0,block,block,block,block,block,block,block,block,block,block,block,block,block";
    
    static {
        tileCodeMap.put(TowerTile.EMPTY, "0");
        tileCodeMap.put(TowerTile.WALL, wallCode);
    }
    @Getter
    private String roomId;
    private String name;
    @Getter
    private int floor;
    private int exitX;
    private int exitY;
    private int nextRoomStartX;
    private int nextRoomStartY;
    
    private List<String> playAreaCodes;
    
    public TowerBitsyMapModel(int floor) {
        this.floor = floor;
        this.name = "floor" + floor;
        this.roomId = "room_" + name;
    }
    
    public void lazyInit(TowerTile[][] towerTiles) {
        
         
        
        
        this.playAreaCodes = IntStream.range(0, MAP_HEIGHT)
            .mapToObj(row -> {
                String lineCode = IntStream
                        .range(0, MAP_WIDTH)
                        .mapToObj(col -> {
                            TowerTile tile = towerTiles[col][row];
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
    
    private void appendExitDlgPart(StringBuilder builder, String exitDlgId, String nextRoomId) {
        builder.append(exitDlgTemplate
                .replace("#exitDlgId#", exitDlgId)
                .replace("#nextRoomId#", nextRoomId)
                .replace("#x#", String.valueOf(nextRoomStartX + playArea_X_offset))
                .replace("#y#", String.valueOf(nextRoomStartY + playArea_Y_offset))
                );
    }
    
    private void appendMapPart(StringBuilder builder, List<ItemInstanceInfo> itemInstanceInfos) {
        
        
        var exitDlgId = "dlg_" + name + "_exit";
        var roomCode = dataToCode();
        
        String allItemCode = itemInstanceInfos.stream()
                .map(info -> { return itemInstanceTemplate
                        .replace("#itemId#", info.getItemId())
                        .replace("#x#", String.valueOf(info.getX() + playArea_X_offset))
                        .replace("#y#", String.valueOf(info.getY() + playArea_Y_offset))
                        ;
                })
                .collect(Collectors.joining(""));
        builder.append(mapTemplate
                .replace("#roomId#", roomId)
                .replace("#roomCode#", roomCode)
                .replace("#allItemCode#", allItemCode)
                .replace("#exitDlgId#", exitDlgId)
                .replace("#exitX#", String.valueOf(exitX + playArea_X_offset))
                .replace("#exitY#", String.valueOf(exitY + playArea_Y_offset))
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

    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        var nextBaseId = "floor" + (floor + 1);
        var nextRoomId = "room_" + nextBaseId;
        var exitDlgId = "dlg_exit_" + name;
        var itemInstanceInfos = gameDataBuilder.getItemInstancesMap().values().stream()
                .flatMap(list -> list.stream())
                .filter(info -> info.getRoomId().equals(this.roomId))
                .collect(Collectors.toList());
        appendMapPart(gameDataBuilder.getRoomPartBuilder(), itemInstanceInfos);
        appendExitDlgPart(gameDataBuilder.getDialogPartBuilder(), exitDlgId, nextRoomId);
    }
    
}
