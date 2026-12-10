package net.entropy.entity;

public enum BlotState {
    NORMAL("normal", -1),
    FLYING("flying", -1),
    THROW("throw", 16),
    CAST_SPELL("cast_spell", 60),
    SPAWN("spawn", 14);

    private final String name;
    private final int animationLength;

    BlotState(String name, int animationLength) {
        this.name = name;
        this.animationLength = animationLength;
    }

    public int getAnimationLength() {
        return animationLength;
    }

    public String getSerializedName() {
        return name;
    }

    public static BlotState byId(int id) {
        BlotState[] values = values();
        return id >= 0 && id < values.length ? values[id] : NORMAL;
    }
}
