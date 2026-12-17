package com.difficultycraft.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client-only settings for the on-screen panel: config/difficultycraft-client.toml */
public final class HudConfig {
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Show the day / difficulty panel.")
            .define("hudEnabled", true);

    public static final ModConfigSpec.EnumValue<Corner> CORNER = BUILDER
            .comment("Which corner of the screen the panel sits in.")
            .defineEnum("hudCorner", Corner.TOP_LEFT);

    public static final ModConfigSpec.BooleanValue SHOW_DETAILS = BUILDER
            .comment("Show the individual stat bonuses (health, damage, speed, armor) under the bar.")
            .define("showDetails", true);

    public static final ModConfigSpec.IntValue OFFSET_X = BUILDER
            .comment("Horizontal distance from the screen edge, in GUI pixels.")
            .defineInRange("offsetX", 4, 0, 1000);

    public static final ModConfigSpec.IntValue OFFSET_Y = BUILDER
            .comment("Vertical distance from the screen edge, in GUI pixels.")
            .defineInRange("offsetY", 4, 0, 1000);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private HudConfig() {}
}
