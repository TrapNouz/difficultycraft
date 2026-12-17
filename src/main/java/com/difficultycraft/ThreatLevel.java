package com.difficultycraft;

import net.minecraft.ChatFormatting;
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

    /** Named difficulty tiers shown in the HUD and the new-day title. */
    public enum Tier {
        CALM(ChatFormatting.GREEN, 0x55FF55),
        UNEASY(ChatFormatting.YELLOW, 0xFFFF55),
        DANGEROUS(ChatFormatting.GOLD, 0xFFAA00),
        BRUTAL(ChatFormatting.RED, 0xFF5555),
        NIGHTMARE(ChatFormatting.DARK_RED, 0xAA0000),
        APOCALYPTIC(ChatFormatting.DARK_PURPLE, 0xAA00AA),
        DOOM(ChatFormatting.DARK_PURPLE, 0x7A00CC);

        public final ChatFormatting format;
        public final int rgb;

        Tier(ChatFormatting format, int rgb) {
            this.format = format;
            this.rgb = rgb;
        }

        public String translationKey() {
            return "difficultycraft.tier." + name().toLowerCase(java.util.Locale.ROOT);
        }

        public static Tier of(float progress) {
            if (progress <= 0f) return CALM;
            if (progress >= 1f) return DOOM;
            if (progress < 0.2f) return UNEASY;
            if (progress < 0.4f) return DANGEROUS;
            if (progress < 0.6f) return BRUTAL;
            if (progress < 0.8f) return NIGHTMARE;
            return APOCALYPTIC;
        }
    }

    public Tier tier() {
        return Tier.of(progress);
    }
}
