package net.entropy.entity;

public enum BlotBehavior {
    MELEE("melee"),
    SPREADER("spreader"),
    THROWER("thrower"),
    THROWN("thrown");

    private final String name;

    BlotBehavior(String name) {
        this.name = name;
    }

    public String getSerializedName() {
        return name;
    }

    public static BlotBehavior fromString(String name) {
        for (BlotBehavior behavior : values()) {
            if (behavior.name.equals(name)) return behavior;
        }
        return MELEE;
    }
}
