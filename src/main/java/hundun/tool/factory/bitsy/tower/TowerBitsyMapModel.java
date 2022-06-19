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
    public static final int playArea_X_offset = 16 - MAP_WIDTH;
    public static final int playArea_Y_offset = 16 - MAP_HEIGHT;
    
    static String itemInstanceTemplate = "ITM #itemId# #x#,#y#\n";
    
    static String mapTemplate =
            "ROOM #roomId#\n" +
            "#roomCode#\n" +
            "NAME #roomId#\n" +
            "#allItemCode#" +
            "#optionalPreExtLine#" +
            "#optionalNextExtLine#" +
            "PAL 0\n";
    
    static String preExtLineTemplate = "EXT #downstairX#,#downstairY# #preRoomId# #toPreX#,#toPreY#\n";
    static String nextExtLineTemplate = "EXT #upstairX#,#upstairY# #nextRoomId# #toNextX#,#toNextY#\n";
    static String endLineTemplate = "EXT dlg_end";
    
    static String exitDlgTemplate= ""
            + "DLG dlg_end\n"
            + "demo end\n"
            + "NAME dlg_end\n"
            ;
    
    
    static final String cellSplit = ",";
    static String wallCode = "block";

    static List<String> defaultTopBoardCodes = Arrays.asList(
            "icon_floor,0,0,0,0,0,0,0,icon_Hp,#hp#,#hp#,#hp#,#hp#,#hp#,#hp#,0",
            "icon_level,0,0,0,0,0,0,0,icon_Atk,#atk#,#atk#,#atk#,0,0,0,0",
            "icon_money,0,0,0,0,0,0,0,icon_Def,0,0,0,0,0,0,0",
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
        tileCodeMap.put(TowerTile.WALL_INNER, "til_blockInner");
        tileCodeMap.put(TowerTile.DOWNSTAIR, "til_downstair");
        tileCodeMap.put(TowerTile.UPSTAIR, "til_upstair");
        tileCodeMap.put(TowerTile.DOWNSTAIR_READY, "0");
        tileCodeMap.put(TowerTile.UPSTAIR_READY, "0");
    }
    @Getter
    private String bitsyBaseId;
    @Getter
    private String roomId;
    @Getter
    private String nextRoomId;
    
    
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
    
    
    public TowerBitsyMapModel(String bitsyBaseId, String nextRoomBitsyBaseId) {
        this.bitsyBaseId = bitsyBaseId;
        this.roomId = "room_" + bitsyBaseId;
        this.nextRoomId = nextRoomBitsyBaseId != null ? "room_" + nextRoomBitsyBaseId : null;
    }
    
    public void lazyInitPre(TowerBitsyMapModel preRoom) {
        this.preRoomId = preRoom.getRoomId();
        this.toPreX = preRoom.getUpstairReadyX();
        this.toPreY = preRoom.getUpstairReadyY();
        //log.info("{} lazyInit toPreX, toPreY", this.getBitsyBaseId());
    }
    
    public void lazyInitNext(TowerBitsyMapModel nextRoom) {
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
                            }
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
            optionalNextExtLine = endLineTemplate;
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
    
    private List<String> getTopBoardCodes(GameDataBuilder gameDataBuilder) {
        var hpVarIds = gameDataBuilder.getUiModelMap().get(PlayerMemberType.PLAYER_HP).getVarIdList();
        var atkVarIds = gameDataBuilder.getUiModelMap().get(PlayerMemberType.PLAYER_ATK).getVarIdList();
        
        List<String> result = defaultTopBoardCodes.stream()
                .map(line -> {
                    for (int i = hpVarIds.size() - 1; i >= 0; i--) {
                        line = line.replaceFirst("#hp#", hpVarIds.get(i));
                    }
                    for (int i = atkVarIds.size() - 1; i >= 0; i--) {
                        line = line.replaceFirst("#atk#", atkVarIds.get(i));
                    }
                    return line;
                })
                .collect(Collectors.toList());
                ;
        return result;
    }
    
    private String dataToCode(GameDataBuilder gameDataBuilder) {
        StringBuilder builder = new StringBuilder();
        
        List<String> topBoardCodes = getTopBoardCodes(gameDataBuilder);
        topBoardCodes.forEach(line -> builder.append(line).append("\n"));
        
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
        var itemInstanceInfos = gameDataBuilder.getItemInstancesMap().values().stream()
                .flatMap(list -> list.stream())
                .filter(info -> info.getRoomBaseId().equals(this.roomId))
                .collect(Collectors.toList());
        appendMapPart(gameDataBuilder, itemInstanceInfos);
    }

    
    
}
