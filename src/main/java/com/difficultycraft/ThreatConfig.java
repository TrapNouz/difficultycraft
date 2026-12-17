package com.difficultycraft;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server (per-world) settings that control how fast mobs get stronger.
 * The file lives in each world's serverconfig folder: difficultycraft-server.toml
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
            .comment("Also scale bosses (Ender Dragon, Wither, and modded bosses tagged c:bosses).")
            .define("scaleBosses", false);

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

    private ThreatConfig() {}
}
