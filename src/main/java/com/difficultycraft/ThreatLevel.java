package com.difficultycraft;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;

/**
 * A snapshot of how dangerous the world is on a given day.
 *
 * @param day      the in-game day, starting at 1
 * @param progress 0.0 (vanilla) to 1.0 (maximum bonuses), grows linearly each day
 */
public record ThreatLevel(int day, float progress) {

    /** Reads the current day from the overworld clock (sleeping skips days too). */
    public static ThreatLevel current(MinecraftServer server) {
        long dayTime = server.overworld().getDayTime();
        int day = (int) Math.min(Integer.MAX_VALUE, dayTime / 24000L + 1L);
        return forDay(day);
    }

    public static ThreatLevel forDay(int day) {
        int effectiveDays = day - ThreatConfig.GRACE_DAYS.get();
        float progress = effectiveDays <= 0 ? 0f
                : Math.min(1f, effectiveDays / (float) ThreatConfig.DAYS_TO_MAX.get());
        return new ThreatLevel(day, progress);
    }

    public double healthBonus()     { return progress * ThreatConfig.MAX_HEALTH_BONUS.get(); }
    public double damageBonus()     { return progress * ThreatConfig.MAX_DAMAGE_BONUS.get(); }
    public double speedBonus()      { return progress * ThreatConfig.MAX_SPEED_BONUS.get(); }
    public double armorBonus()      { return progress * ThreatConfig.MAX_ARMOR_BONUS.get(); }
    public double toughnessBonus()  { return progress * ThreatConfig.MAX_ARMOR_TOUGHNESS_BONUS.get(); }
    public double knockbackBonus()  { return progress * ThreatConfig.MAX_KNOCKBACK_RESISTANCE_BONUS.get(); }
    public double followBonus()     { return progress * ThreatConfig.MAX_FOLLOW_RANGE_BONUS.get(); }

    /**
     * Named difficulty tiers. Each band between the first and the last is split into
     * three ranks (I, II, III), so the name ticks up every few days.
     */
    public enum Tier {
        DAWN(ChatFormatting.GREEN, 0x7EE07E, 0x2F5A2F),
        WANDERER(ChatFormatting.GREEN, 0x55D46A, 0x1F5428),
        VENTURE(ChatFormatting.YELLOW, 0xF2D64B, 0x5E5216),
        PERIL(ChatFormatting.GOLD, 0xF29B38, 0x5E3910),
        RAVAGE(ChatFormatting.RED, 0xE8553D, 0x5A1A10),
        CALAMITY(ChatFormatting.RED, 0xD6384A, 0x4E0F18),
        CATACLYSM(ChatFormatting.DARK_PURPLE, 0xB04CD6, 0x3E1450),
        APOCALYPSE(ChatFormatting.LIGHT_PURPLE, 0xF05BE6, 0x5A1655);

        /** Tiers between DAWN and APOCALYPSE that share the 0-100% range. */
        private static final Tier[] BANDS = { WANDERER, VENTURE, PERIL, RAVAGE, CALAMITY, CATACLYSM };
        private static final String[] ROMAN = { "I", "II", "III" };

        public final ChatFormatting format;
        /** Main colour (bar, name, day block). */
        public final int rgb;
        /** Dark shade of the same colour, for text and shadows on top of {@link #rgb}. */
        public final int dark;

        Tier(ChatFormatting format, int rgb, int dark) {
            this.format = format;
            this.rgb = rgb;
            this.dark = dark;
        }

        public String translationKey() {
            return "difficultycraft.tier." + name().toLowerCase(java.util.Locale.ROOT);
        }

        public static Tier of(float progress) {
            if (progress <= 0f) return DAWN;
            if (progress >= 1f) return APOCALYPSE;
            return BANDS[Math.min(BANDS.length - 1, (int) (progress * BANDS.length))];
        }

        /** Rank inside the tier: 1-3, or 0 for DAWN / APOCALYPSE which have no rank. */
        public static int rank(float progress) {
            if (progress <= 0f || progress >= 1f) return 0;
            float inBand = progress * BANDS.length - Math.min(BANDS.length - 1, (int) (progress * BANDS.length));
            return 1 + Math.min(2, (int) (inBand * 3));
        }

        /** e.g. "Peril II", uncoloured. */
        public static Component displayName(float progress) {
            Tier tier = of(progress);
            int rank = rank(progress);
            MutableComponent name = Component.translatable(tier.translationKey());
            return rank == 0 ? name : name.append(" " + ROMAN[rank - 1]);
        }
    }

    public Tier tier() {
        return Tier.of(progress);
    }
}
