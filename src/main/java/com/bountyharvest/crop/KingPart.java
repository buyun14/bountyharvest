package com.bountyharvest.crop;

import net.minecraft.util.StringRepresentable;

/**
 * The four cells of a 2x2 Fruit King, named relative to its north-west origin.
 */
public enum KingPart implements StringRepresentable {
    NORTH_WEST("north_west", 0, 0),
    NORTH_EAST("north_east", 1, 0),
    SOUTH_WEST("south_west", 0, 1),
    SOUTH_EAST("south_east", 1, 1);

    private final String name;
    private final int offsetX;
    private final int offsetZ;

    KingPart(String name, int offsetX, int offsetZ) {
        this.name = name;
        this.offsetX = offsetX;
        this.offsetZ = offsetZ;
    }

    public int offsetX() {
        return offsetX;
    }

    public int offsetZ() {
        return offsetZ;
    }

    public static KingPart at(int offsetX, int offsetZ) {
        for (KingPart part : values()) {
            if (part.offsetX == offsetX && part.offsetZ == offsetZ) {
                return part;
            }
        }
        throw new IllegalArgumentException("Not a 2x2 Fruit King offset: " + offsetX + ", " + offsetZ);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
