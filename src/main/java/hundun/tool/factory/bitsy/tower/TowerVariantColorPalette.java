package hundun.tool.factory.bitsy.tower;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import hundun.tool.factory.bitsy.tower.TowerConfig.SpriteVariantColorConfig;

/**
 * 把“全局基础色 + 变种 RGB 偏移”展开成 PAL 0 的额外颜色，并给每个变种分配 COL 索引。
 * 相同 RGB 只占一个 PAL 条目：所有怪物共用基础色时，同一 variantIndex 会复用同一个 COL 索引。
 */
public class TowerVariantColorPalette {

    public static final int PALETTE_INDEX_START = 3;
    private static final int PALETTE_SIZE = 64;

    private final List<Integer> baseColor;
    private final List<List<Integer>> variantOffsets;
    private final List<String> paletteLines = new ArrayList<>();
    private final Map<String, Integer> colorIndexByRgb = new LinkedHashMap<>();

    public TowerVariantColorPalette(SpriteVariantColorConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("spriteVariantColorConfig is required");
        }
        this.baseColor = requireColor(config.getBaseColor(), "spriteVariantColorConfig.baseColor");
        this.variantOffsets = config.getVariantOffsets();
        if (variantOffsets == null || variantOffsets.isEmpty()) {
            throw new IllegalArgumentException("spriteVariantColorConfig.variantOffsets is required");
        }
        for (int i = 0; i < variantOffsets.size(); i++) {
            requireRgbTriple(variantOffsets.get(i), "spriteVariantColorConfig.variantOffsets[" + i + "]");
        }
        if (PALETTE_INDEX_START + variantOffsets.size() > PALETTE_SIZE) {
            throw new IllegalArgumentException("too many variantOffsets: " + variantOffsets.size());
        }
    }

    public int getMonsterColorIndex(int variantIndex, String ownerId) {
        return getColorIndex(baseColor, variantIndex, ownerId);
    }

    public int getColorIndex(List<Integer> groupBaseColor, int variantIndex, String ownerId) {
        List<Integer> rgbBase = requireColor(groupBaseColor, ownerId + " baseColor");
        if (variantIndex < 0 || variantIndex >= variantOffsets.size()) {
            throw new IllegalArgumentException(ownerId + " needs variant color index " + variantIndex
                    + " but variantOffsets only has " + variantOffsets.size() + " entries");
        }
        List<Integer> offset = variantOffsets.get(variantIndex);
        int r = clampChannel(rgbBase.get(0) + offset.get(0));
        int g = clampChannel(rgbBase.get(1) + offset.get(1));
        int b = clampChannel(rgbBase.get(2) + offset.get(2));
        return allocateColor(r, g, b);
    }

    public int getExplicitColorIndex(List<Integer> rgb, String ownerId) {
        List<Integer> color = requireColor(rgb, ownerId + " color");
        return allocateColor(color.get(0), color.get(1), color.get(2));
    }

    private int allocateColor(int r, int g, int b) {
        String rgbCode = r + "," + g + "," + b;
        Integer existing = colorIndexByRgb.get(rgbCode);
        if (existing != null) {
            return existing;
        }
        int colorIndex = PALETTE_INDEX_START + paletteLines.size();
        if (colorIndex >= PALETTE_SIZE) {
            throw new IllegalArgumentException("too many generated sprite colors");
        }
        paletteLines.add(rgbCode);
        colorIndexByRgb.put(rgbCode, colorIndex);
        return colorIndex;
    }

    public String buildPaletteExtraLines() {
        return String.join("\n", paletteLines);
    }

    private static List<Integer> requireColor(List<Integer> rgb, String name) {
        requireRgbTriple(rgb, name);
        for (Integer channel : rgb) {
            if (channel < 0 || channel > 255) {
                throw new IllegalArgumentException(name + " channel must be 0..255");
            }
        }
        return rgb;
    }

    private static List<Integer> requireRgbTriple(List<Integer> rgb, String name) {
        if (rgb == null || rgb.size() != 3) {
            throw new IllegalArgumentException(name + " must contain exactly 3 values");
        }
        for (Integer channel : rgb) {
            if (channel == null) {
                throw new IllegalArgumentException(name + " must not contain null");
            }
        }
        return rgb;
    }

    private int clampChannel(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
