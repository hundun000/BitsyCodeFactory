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
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TowerBitsyMapModel  implements IBitsyCodeProvider<GameDataBuilder>{
    
    public static final int MAP_WIDTH = 11;
    public static final int MAP_HEIGHT = 11;
    public static final int playArea_X_offset = 16 - 1 - MAP_WIDTH;
    public static final int playArea_Y_offset = 16 - 1 - MAP_HEIGHT;
    
    static String itemInstanceTemplate = "ITM #itemId# #x#,#y#\n";
    
    static String mapTemplate =
            "ROOM #roomId#\n" +
            "#roomCode#\n" +
            "NAME #roomId#\n" +
            "#allItemCode#" +
            "#optionalPreExtLine#" +
            "#optionalNextExtLine#" +
            "PAL 0\n";
    
    static String dlgPreExtId = "fun_downstair";
    static String dlgNextExtId = "fun_upstair";
    static String preExtLineTemplate = "EXT #downstairX#,#downstairY# #preRoomId# #toPreX#,#toPreY# DLG " + dlgPreExtId + "\n";
    static String nextExtLineTemplate = "EXT #upstairX#,#upstairY# #nextRoomId# #toNextX#,#toNextY# DLG " + dlgNextExtId + "\n";
    static String endLineTemplate = "END dlg_end #endX#,#endY#\n";
    
    static String exitDlgTemplate= ""
            + "DLG dlg_end\n"
            + "demo end\n"
            + "NAME dlg_end\n"
            ;
    
    
    static final String cellSplit = ",";
    static String wallCode = "tile_block";
    
    static String defaultBottomBoardCode = String.format("0,0,0,%s",
            (wallCode + ",").repeat(12) + wallCode
            );
    
    static List<String> defaultTopBoardCodes = Arrays.asList(
            String.format("UI_floor,%s0,UI_Hp,%s0",
                    "#PLAYER_FLOOR#,".repeat(3) + "0,".repeat(3),
                    "#PLAYER_HP#,".repeat(5) + "0,".repeat(1)
                    ),
            String.format("UI_exp,%s0,UI_Atk,%s0",
                    "#PLAYER_EXP#,".repeat(5) + "0,".repeat(1),
                    "#PLAYER_ATK#,".repeat(3) + "0,".repeat(3)
                    ),
            String.format("UI_money,%s0,UI_Def,%s0",
                    "#PLAYER_MONEY#,".repeat(5) + "0,".repeat(1),
                    "#PLAYER_DEF#,".repeat(3) + "0,".repeat(3)
                    ),
            defaultBottomBoardCode
    );

    static List<String> defaultLeftBoardCodes = Arrays.asList(
            "UI_level,#PLAYER_LEVEL#,#PLAYER_LEVEL#",
            "UI_yellowKey,#PLAYER_YELLOW_KEY#,#PLAYER_YELLOW_KEY#",
            "UI_blueKey,#PLAYER_BLUE_KEY#,#PLAYER_BLUE_KEY#",
            "UI_redKey,#PLAYER_RED_KEY#,#PLAYER_RED_KEY#",
            "tile_playerFaeryCross,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0",
            "0,0,0"
    );
    
    
    static Map<TowerTile, String> tileCodeMap = new HashMap<>();
    
    
    static {
        tileCodeMap.put(TowerTile.EMPTY, "0");
        tileCodeMap.put(TowerTile.WALL, wallCode);
        tileCodeMap.put(TowerTile.WALL_INNER, "tile_blockInner");
        tileCodeMap.put(TowerTile.DOWNSTAIR, "tile_downstair");
        tileCodeMap.put(TowerTile.UPSTAIR, "tile_upstair");
        tileCodeMap.put(TowerTile.DOWNSTAIR_READY, "0");
        tileCodeMap.put(TowerTile.UPSTAIR_READY, "0");
        tileCodeMap.put(TowerTile.NPC, "0");
        
        
    }
    @Getter
    private final String bitsyBaseId;
    @Getter
    private final String roomId;
    @Getter
    private final String nextRoomBaseId;
    
    
    // --- lazy 1---
    @Getter
    private Integer upstairReadyX;
    @Getter
    private Integer upstairReadyY;
    @Getter
    private Integer downstairReadyX;
    @Getter
    private Integer downstairReadyY;
    
    private Integer upstairX;
    private Integer upstairY;
    private Integer downstairX;
    private Integer downstairY;
    
    private List<String> playAreaCodes;
    
    // --- lazy 2---
    private String preRoomId;
    private Integer toPreX;
    private Integer toPreY;
    private Integer toNextX;
    private Integer toNextY;
    private String nextRoomId;
    
    public TowerBitsyMapModel(String bitsyBaseId, String nextRoomBitsyBaseId) {
        this.bitsyBaseId = bitsyBaseId;
        this.roomId = "room_" + bitsyBaseId;
        // lazyInitNext will reassign
        this.nextRoomBaseId = nextRoomBitsyBaseId;
    }
    
    public void lazyInitPre(TowerBitsyMapModel preRoom) {
        this.preRoomId = preRoom.getRoomId();
        this.toPreX = preRoom.getUpstairReadyX();
        this.toPreY = preRoom.getUpstairReadyY();
        //log.info("{} lazyInit toPreX, toPreY", this.getBitsyBaseId());
    }
    
    public void lazyInitNext(TowerBitsyMapModel nextRoom) {
        this.nextRoomId = nextRoom.getRoomId();
        this.toNextX = nextRoom.getDownstairReadyX();
        this.toNextY = nextRoom.getDownstairReadyY();
        //log.info("{} lazyInit toNextX, toNextY", this.getBitsyBaseId());
    }
    
    public void initTiles(TowerTile[][] towerTiles) {
        

        this.playAreaCodes = IntStream.range(0, MAP_HEIGHT)
            .mapToObj(row -> {
                String lineCode = IntStream
                        .range(0, MAP_WIDTH)
                        .mapToObj(col -> {
                            TowerTile tile = towerTiles[col][row];
                            if (tile == TowerTile.DOWNSTAIR) {
                                this.downstairX = col;
                                this.downstairY = row;
                            } else if (tile == TowerTile.UPSTAIR) {
                                this.upstairX = col;
                                this.upstairY = row;
                            } else if (tile == TowerTile.DOWNSTAIR_READY) {
                                this.downstairReadyX = col;
                                this.downstairReadyY = row;
                            } else if (tile == TowerTile.UPSTAIR_READY) {
                                this.upstairReadyX = col;
                                this.upstairReadyY = row;
                            } else if (tile == TowerTile.NPC) {
                                this.upstairReadyX = col;
                                this.upstairReadyY = row;
                            }
                            String code = tileCodeMap.get(tile);
                            if (code == null) {
                                code = "ERROR";
                                log.warn("tile = {} not found code, col = {}, row = {}", tile, col, row);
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
        String roomBaseId;
        int x;
        int y;
    }
    
    
    
    
    private void appendMapPart(GameDataBuilder gameDataBuilder, List<ItemInstanceInfo> itemInstanceInfos) {
        
        var roomCode = dataToCode(gameDataBuilder);
        
        String allItemCode = itemInstanceInfos.stream()
                .map(info -> { return itemInstanceTemplate
                        .replace("#itemId#", info.getItemId())
                        .replace("#x#", String.valueOf(info.getX() + playArea_X_offset))
                        .replace("#y#", String.valueOf(info.getY() + playArea_Y_offset))
                        ;
                })
                .collect(Collectors.joining(""));
        
        String optionalPreExtLine;
        if (preRoomId != null) {
            optionalPreExtLine = preExtLineTemplate
                    .replace("#preRoomId#", preRoomId)
                    .replace("#downstairX#", String.valueOf(downstairX + playArea_X_offset))
                    .replace("#downstairY#", String.valueOf(downstairY + playArea_Y_offset))
                    .replace("#toPreX#", String.valueOf(toPreX + playArea_X_offset))
                    .replace("#toPreY#", String.valueOf(toPreY + playArea_Y_offset))
                    ;
        } else {
            optionalPreExtLine = "";
        }
        String optionalNextExtLine;
        if (nextRoomId != null) {
            optionalNextExtLine = nextExtLineTemplate
                    .replace("#nextRoomId#", nextRoomId)
                    .replace("#upstairX#", String.valueOf(upstairX + playArea_X_offset))
                    .replace("#upstairY#", String.valueOf(upstairY + playArea_Y_offset))
                    .replace("#toNextX#", String.valueOf(toNextX + playArea_X_offset))
                    .replace("#toNextY#", String.valueOf(toNextY + playArea_Y_offset))
                    ;
        } else {
            optionalNextExtLine = endLineTemplate
                    .replace("#endX#", String.valueOf(upstairX + playArea_X_offset))
                    .replace("#endY#", String.valueOf(upstairY + playArea_Y_offset))
                    
                    ;
        }
        
        gameDataBuilder.getRoomPartBuilder()
                .append(providerComment())
                .append(mapTemplate
                        .replace("#roomId#", roomId)
                        .replace("#roomCode#", roomCode)
                        .replace("#allItemCode#", allItemCode)
                        .replace("#optionalPreExtLine#", optionalPreExtLine)
                        .replace("#optionalNextExtLine#", optionalNextExtLine)
                )
                .append("\n");
    }
    
    private List<String> getTopBoardCodes(GameDataBuilder gameDataBuilder, List<String> templateLines) {
        List<String> result = new ArrayList<>(templateLines);
        for (var type : PlayerMemberType.values()) {
            var uiModel = gameDataBuilder.getUiModelMap().get(type);
            if (uiModel != null) {
                var uiTileIds = uiModel.getUiTileIdList();
                result = result.stream()
                        .map(line -> {
//                            if (line.endsWith(",")) {
//                                line = line.substring(0, line.length() - 1);
//                            }
                            for (int i = uiTileIds.size() - 1; i >= 0; i--) {
                                line = line.replaceFirst("#" + type.name() + "#", uiTileIds.get(i));
                            }
                            return line;
                        })
                        .collect(Collectors.toList());
                        ;
            }
        }
        return result;
    }
    
    private String dataToCode(GameDataBuilder gameDataBuilder) {
        StringBuilder builder = new StringBuilder();
        
        List<String> modifiedTopBoardCodes = getTopBoardCodes(gameDataBuilder, defaultTopBoardCodes);
        List<String> modifiedLeftBoardCodes = getTopBoardCodes(gameDataBuilder, defaultLeftBoardCodes);
        modifiedTopBoardCodes.forEach(line -> builder.append(line).append("\n"));
        
        IntStream
                .range(0, MAP_HEIGHT)
                .forEach(index -> {
                    builder.append(modifiedLeftBoardCodes.get(index));
                    builder.append(",").append(wallCode).append(",");
                    builder.append(playAreaCodes.get(index));
                    builder.append(",").append(wallCode).append("\n");
                });
        builder.append(defaultBottomBoardCode);
        return builder.toString();
    }

    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        var itemInstanceInfos = gameDataBuilder.getItemInstancesMap().values().stream()
                .flatMap(list -> list.stream())
                .filter(info -> info.getRoomBaseId().equals(this.bitsyBaseId))
                .collect(Collectors.toList());
        appendMapPart(gameDataBuilder, itemInstanceInfos);
    }

    
    
}
