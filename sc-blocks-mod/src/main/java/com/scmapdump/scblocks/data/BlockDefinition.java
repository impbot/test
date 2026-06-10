package com.scmapdump.scblocks.data;

/**
 * Immutable description of a single STALCRAFT block, decoded from the game's
 * {@code external_config_block_registry.json}. This is a plain data carrier:
 * it holds the mechanic flags but contains no behaviour, so the same record can
 * drive both block creation and (potential) tooling.
 */
public final class BlockDefinition {

    /** Block mechanic family. Mirrors the game's {@code config_type}. */
    public enum Category {
        BLOCK,
        CONTAMINATION,
        CONTAMINATION_WATER,
        CONTAMINATION_LEAVES;

        public static Category fromConfigType(String configType) {
            if (configType == null) {
                return BLOCK;
            }
            switch (configType) {
                case "contamination":
                    return CONTAMINATION;
                case "contamination_water":
                    return CONTAMINATION_WATER;
                case "contamination_leaves":
                    return CONTAMINATION_LEAVES;
                default:
                    return BLOCK;
            }
        }
    }

    private final String name;
    private final int gameId;
    private final Category category;
    private final String icon;
    private final boolean opaque;
    private final boolean collide;
    private final boolean rotatable;
    private final boolean transparent;
    private final float[] bounds; // {minX, minY, minZ, maxX, maxY, maxZ} or null for a full cube
    private final String contaminationKind; // null for plain blocks
    private final int contaminationLevel;

    public BlockDefinition(String name, int gameId, Category category, String icon, boolean opaque,
                           boolean collide, boolean rotatable, boolean transparent, float[] bounds,
                           String contaminationKind, int contaminationLevel) {
        this.name = name;
        this.gameId = gameId;
        this.category = category;
        this.icon = icon;
        this.opaque = opaque;
        this.collide = collide;
        this.rotatable = rotatable;
        this.transparent = transparent;
        this.bounds = bounds;
        this.contaminationKind = contaminationKind;
        this.contaminationLevel = contaminationLevel;
    }

    public String name() {
        return name;
    }

    public int gameId() {
        return gameId;
    }

    public Category category() {
        return category;
    }

    public String icon() {
        return icon;
    }

    public boolean opaque() {
        return opaque;
    }

    public boolean collide() {
        return collide;
    }

    public boolean rotatable() {
        return rotatable;
    }

    public boolean transparent() {
        return transparent;
    }

    public boolean hasCustomBounds() {
        return bounds != null;
    }

    public float[] bounds() {
        return bounds;
    }

    public String contaminationKind() {
        return contaminationKind;
    }

    public int contaminationLevel() {
        return contaminationLevel;
    }
}
