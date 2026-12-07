package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import hundun.tool.factory.bitsy.tower.TowerConfig.MultiPartConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.MultiPartData;
import hundun.tool.factory.bitsy.tower.TowerConfig.NpcConfig;
import hundun.tool.factory.bitsy.tower.TowerConfig.NpcInstanceConfig;
import lombok.Data;
import lombok.Getter;

/**
 * NPC 的 sprite 由 YAML 的 npcConfigs 管理。
 * <p>
 * 单格 NPC 用 frameCode；多格 NPC（例如商店）用 multiPartData 描述每一格的图形和后缀/偏移。
 * 同一原型的多个实例共用原型图形，但每个实例仍生成独立的 SPR，
 * 因为 bitsy 8.x 一个 sprite 只能有一个 POS，且不同实例需要不同的 DLG。
 */
public class TowerBitsyNpcModel implements IBitsyCodeProvider<GameDataBuilder> {

    @Getter
    private final String prototypeId;
    @Getter
    private final String frameCode;
    @Getter
    private final MultiPartData multiPartData;
    @Getter
    private final List<NpcInstanceInfo> instances = new ArrayList<>();

    public TowerBitsyNpcModel(NpcConfig config, TowerVariantColorPalette colorPalette) {
        this.prototypeId = config.getPrototypeId();
        this.frameCode = config.getFrameCode();
        this.multiPartData = config.getMultiPartData();

        boolean singlePart = frameCode != null && !frameCode.isBlank();
        boolean multiPart = multiPartData != null;
        if (singlePart == multiPart) {
            throw new IllegalArgumentException("npc " + prototypeId
                    + " must define exactly one of frameCode / multiPartData");
        }
        if (multiPart) {
            validateMultiPartData();
        }

        if (config.getInstances() == null) {
            throw new IllegalArgumentException("npc " + prototypeId + " has no instances");
        }
        for (NpcInstanceConfig instanceConfig : config.getInstances()) {
            instances.add(new NpcInstanceInfo(instanceConfig));
        }
        if (config.getBaseColor() != null) {
            for (NpcInstanceInfo instance : instances) {
                if (instance.getColor() != null) {
                    throw new IllegalArgumentException("npc " + prototypeId
                            + " instance " + instance.getBitsyBaseId()
                            + " must not set color when prototype has baseColor");
                }
            }
            for (int index = 0; index < instances.size(); index++) {
                instances.get(index).setColor(
                        colorPalette.getColorIndex(config.getBaseColor(), index, prototypeId));
            }
        }
    }

    private void validateMultiPartData() {
        List<MultiPartConfig> parts = multiPartData.getParts();
        if (parts == null || parts.isEmpty()) {
            throw new IllegalArgumentException("npc " + prototypeId + " multiPartData has no parts");
        }
        Set<String> suffixes = new HashSet<>();
        for (MultiPartConfig part : parts) {
            if (part.getSuffix() == null || part.getSuffix().isBlank()) {
                throw new IllegalArgumentException("npc " + prototypeId + " multiPartData part suffix must not be blank");
            }
            if (part.getFrameCode() == null || part.getFrameCode().isBlank()) {
                throw new IllegalArgumentException("npc " + prototypeId + " multiPartData part "
                        + part.getSuffix() + " has no frameCode");
            }
            if (!suffixes.add(part.getSuffix())) {
                throw new IllegalArgumentException("npc " + prototypeId + " duplicated multiPart suffix = "
                        + part.getSuffix());
            }
        }
    }

    @Data
    public static class NpcInstanceInfo {
        private final int towerId;
        private final String bitsyBaseId;
        private final String dialogId;
        private Integer color;
        private final boolean lazyDraw;

        // 由房间扫描填充；未被放置时为 null
        private String roomId;
        private String roomBaseId;
        private int x;
        private int y;

        public NpcInstanceInfo(NpcInstanceConfig config) {
            this.towerId = config.getTowerId();
            this.bitsyBaseId = config.getBitsyBaseId();
            this.dialogId = config.getDialogId();
            this.color = config.getColor();
            this.lazyDraw = config.isLazyDraw();
        }
    }

    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        for (NpcInstanceInfo instance : instances) {
            if (instance.getRoomId() == null) {
                continue;
            }
            appendInstance(gameDataBuilder, instance);
        }
    }

    private void appendInstance(GameDataBuilder gameDataBuilder, NpcInstanceInfo instance) {
        if (multiPartData == null) {
            appendSprite(gameDataBuilder, instance, "", frameCode, 0, 0);
            return;
        }
        for (MultiPartConfig part : multiPartData.getParts()) {
            appendSprite(gameDataBuilder, instance, part.getSuffix(), part.getFrameCode(),
                    part.getOffsetX(), part.getOffsetY());
        }
    }

    private void appendSprite(GameDataBuilder gameDataBuilder, NpcInstanceInfo instance, String suffix,
            String frameCode, int offsetX, int offsetY) {
        String sprId = "spr_" + instance.getBitsyBaseId() + suffix;

        StringBuilder code = new StringBuilder();
        code.append(providerComment());
        code.append("SPR ").append(sprId).append("\n");
        code.append(frameCode);
        if (!frameCode.endsWith("\n")) {
            code.append("\n");
        }
        if (instance.isLazyDraw()) {
            code.append("# lazy draw\n");
        } else {
            code.append("POS ")
                    .append(instance.getRoomId())
                    .append(" ")
                    .append(instance.getX() + offsetX + TowerBitsyMapModel.playArea_X_offset)
                    .append(",")
                    .append(instance.getY() + offsetY + TowerBitsyMapModel.playArea_Y_offset)
                    .append("\n");
        }
        if (instance.getDialogId() != null) {
            code.append("DLG ").append(instance.getDialogId()).append("\n");
        }
        if (instance.getColor() != null) {
            code.append("COL ").append(instance.getColor()).append("\n");
        }
        code.append("\n");

        gameDataBuilder.getSpritePartBuilder().append(code);
    }
}
