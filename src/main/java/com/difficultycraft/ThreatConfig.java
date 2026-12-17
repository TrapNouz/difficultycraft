package com.difficultycraft;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server settings that control how fast mobs get stronger: config/difficultycraft-server.toml
 * (on NeoForge 1.21.1 this one file is used by every world on that game or server).
 */
public final class ThreatConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment("How the difficulty ramps up over time").push("progression");
    }

    public static final ModConfigSpec.IntValue GRACE_DAYS = BUILDER
            .comment("Number of days at the start of the world where mobs stay vanilla.")
            .defineInRange("graceDays", 1, 0, 10_000);

    public static final ModConfigSpec.IntValue DAYS_TO_MAX = BUILDER
            .comment("How many days (after the grace period) it takes to reach the maximum bonuses below.",
                     "The ramp is linear: at half of this many days, mobs get half of every bonus.")
            .defineInRange("daysToMax", 100, 1, 100_000);

    public static final ModConfigSpec.BooleanValue SCALE_BOSSES = BUILDER
            .comment("Also scale bosses (Wither and modded bosses tagged c:bosses).",
                     "Mobs in excludedMobs below are never scaled, even when this is true.")
            .define("scaleBosses", true);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXCLUDED_MOBS = BUILDER
            .comment("Mobs that always stay vanilla, whatever the day. Use entity ids like \"minecraft:ender_dragon\".",
                     "The Ender Dragon is here by default so the final fight stays beatable.")
            .defineListAllowEmpty("excludedMobs", List.of("minecraft:ender_dragon"), () -> "",
                    ThreatConfig::isEntityId);

    public static final ModConfigSpec.BooleanValue ANNOUNCE_NEW_DAY = BUILDER
            .comment("Show a title on screen to every player when a new day begins.")
            .define("announceNewDay", true);

    static {
        BUILDER.pop();
        BUILDER.comment("Bonuses reached at maximum difficulty. 1.0 = +100%.").push("maxBonuses");
    }

    public static final ModConfigSpec.DoubleValue MAX_HEALTH_BONUS = BUILDER
            .comment("Extra max health, as a fraction of the mob's base health.")
            .defineInRange("health", 3.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue MAX_DAMAGE_BONUS = BUILDER
            .comment("Extra damage dealt to players (melee, arrows, explosions, fireballs...), as a fraction.")
            .defineInRange("damage", 2.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue MAX_SPEED_BONUS = BUILDER
            .comment("Extra movement speed, as a fraction. Keep this small, fast mobs get silly quickly.")
            .defineInRange("speed", 0.3, 0.0, 5.0);

    public static final ModConfigSpec.DoubleValue MAX_ARMOR_BONUS = BUILDER
            .comment("Extra armor points (a full diamond set is 20).")
            .defineInRange("armor", 10.0, 0.0, 30.0);

    public static final ModConfigSpec.DoubleValue MAX_ARMOR_TOUGHNESS_BONUS = BUILDER
            .comment("Extra armor toughness points.")
            .defineInRange("armorToughness", 4.0, 0.0, 20.0);

    public static final ModConfigSpec.DoubleValue MAX_KNOCKBACK_RESISTANCE_BONUS = BUILDER
            .comment("Extra knockback resistance (1.0 = immune to knockback).")
            .defineInRange("knockbackResistance", 0.5, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue MAX_FOLLOW_RANGE_BONUS = BUILDER
            .comment("Extra detection/follow range, as a fraction.")
            .defineInRange("followRange", 1.0, 0.0, 10.0);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean isEntityId(Object value) {
        return value instanceof String id && ResourceLocation.tryParse(id) != null;
    }

    private ThreatConfig() {}
}
