package com.bountyharvest.crop;

/**
 * NORMAL is only used while resolving an outcome; it is never a placed block variant.
 */
public enum VariantKind {
    NORMAL("normal"),
    STRANGE("strange"),
    BOUNTIFUL("bountiful"),
    KING("king");

    private final String id;

    VariantKind(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public boolean isSingleVariant() {
        return this == STRANGE || this == BOUNTIFUL;
    }
}
