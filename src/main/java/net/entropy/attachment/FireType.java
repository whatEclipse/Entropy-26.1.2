package net.entropy.attachment;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum FireType implements StringRepresentable {
    DEFAULT("default"), SOUL("soul"), WARDING("warding"), CURSED("cursed");

    public static final Codec<FireType> CODEC = StringRepresentable.fromEnum(FireType::values);
    private final String name;

    FireType(String name) { this.name = name; }

    @Override
    public String getSerializedName() { return name; }
}
