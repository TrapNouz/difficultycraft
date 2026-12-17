package com.difficultycraft.client;

import com.difficultycraft.ThreatLevel;
import com.difficultycraft.network.ClientThreatData;
import com.difficultycraft.network.ThreatSyncPayload;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The small panel in the corner of the screen:
 *
 *   Day 12                 Uneasy
 *   [######--------------]  11%
 *   HP +33%  DMG +22%  SPD +3%  ARM +1
 */
public final class DifficultyHud implements LayeredDraw.Layer {
    private static final int PAD = 4;
    private static final int BAR_HEIGHT = 5;
    private static final int MIN_WIDTH = 110;
    private static final int BACKGROUND = 0x90000000;
    private static final int BAR_BACKGROUND = 0xFF2A2A2A;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int SUBTLE_TEXT = 0xFFAAAAAA;

    /** Bar fill shown on screen, eased toward the real value so day changes animate. */
    private float shownProgress = -1f;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        ThreatSyncPayload data = ClientThreatData.get();
        if (data == null || !HudConfig.ENABLED.get() || mc.options.hideGui
                || mc.getDebugOverlay().showDebugScreen() || mc.player == null) {
            shownProgress = -1f;
            return;
        }

        float target = Mth.clamp(data.progress(), 0f, 1f);
        shownProgress = shownProgress < 0f ? target
                : Mth.lerp(Math.min(1f, deltaTracker.getRealtimeDeltaTicks() * 0.1f), shownProgress, target);

        Font font = mc.font;
        ThreatLevel.Tier tier = ThreatLevel.Tier.of(data.progress());

        Component dayText = Component.translatable("difficultycraft.hud.day", data.day());
        Component tierText = Component.translatable(tier.translationKey());
        String percentText = Math.round(data.progress() * 100) + "%";
        Component details = Component.translatable("difficultycraft.hud.details",
                Math.round(data.health() * 100), Math.round(data.damage() * 100),
                Math.round(data.speed() * 100), Math.round(data.armor()));
        boolean showDetails = HudConfig.SHOW_DETAILS.get();

        int percentWidth = font.width("100%");
        int width = Math.max(MIN_WIDTH, font.width(dayText) + font.width(tierText) + 12);
        if (showDetails) width = Math.max(width, font.width(details));
        int panelWidth = width + PAD * 2;
        int panelHeight = PAD + font.lineHeight + 3 + BAR_HEIGHT + PAD
                + (showDetails ? font.lineHeight + 2 : 0);

        int screenW = graphics.guiWidth();
        int screenH = graphics.guiHeight();
        int offX = HudConfig.OFFSET_X.get();
        int offY = HudConfig.OFFSET_Y.get();
        HudConfig.Corner corner = HudConfig.CORNER.get();
        boolean right = corner == HudConfig.Corner.TOP_RIGHT || corner == HudConfig.Corner.BOTTOM_RIGHT;
        boolean bottom = corner == HudConfig.Corner.BOTTOM_LEFT || corner == HudConfig.Corner.BOTTOM_RIGHT;
        int x = right ? screenW - panelWidth - offX : offX;
        int y = bottom ? screenH - panelHeight - offY : offY;

        graphics.fill(x, y, x + panelWidth, y + panelHeight, BACKGROUND);

        // Row 1: "Day 12" on the left, tier name on the right in its colour.
        int textY = y + PAD;
        graphics.drawString(font, dayText, x + PAD, textY, TEXT, true);
        graphics.drawString(font, tierText, x + panelWidth - PAD - font.width(tierText), textY, 0xFF000000 | tier.rgb, true);

        // Row 2: progress bar + percent.
        int barY = textY + font.lineHeight + 3;
        int barX = x + PAD;
        int barWidth = width - percentWidth - 4;
        graphics.fill(barX, barY, barX + barWidth, barY + BAR_HEIGHT, BAR_BACKGROUND);
        int filled = Math.round(barWidth * shownProgress);
        if (filled > 0) {
            graphics.fill(barX, barY, barX + filled, barY + BAR_HEIGHT, 0xFF000000 | barColor(shownProgress));
            // thin highlight on top of the fill
            graphics.fill(barX, barY, barX + filled, barY + 1, 0x40FFFFFF);
        }
        int percentX = x + panelWidth - PAD - font.width(percentText);
        graphics.drawString(font, percentText, percentX, barY + BAR_HEIGHT / 2 - font.lineHeight / 2 + 1, TEXT, true);

        // Row 3: what mobs currently spawn with.
        if (showDetails) {
            graphics.drawString(font, details, x + PAD, barY + BAR_HEIGHT + 3, SUBTLE_TEXT, true);
        }
    }

    /** Green -> yellow -> red -> purple as the threat grows. */
    private static int barColor(float p) {
        if (p < 0.5f) return lerpColor(0x55FF55, 0xFFDD33, p / 0.5f);
        if (p < 0.8f) return lerpColor(0xFFDD33, 0xFF3333, (p - 0.5f) / 0.3f);
        return lerpColor(0xFF3333, 0xAA22DD, (p - 0.8f) / 0.2f);
    }

    private static int lerpColor(int a, int b, float t) {
        t = Mth.clamp(t, 0f, 1f);
        int r = (int) Mth.lerp(t, (a >> 16) & 0xFF, (b >> 16) & 0xFF);
        int g = (int) Mth.lerp(t, (a >> 8) & 0xFF, (b >> 8) & 0xFF);
        int bl = (int) Mth.lerp(t, a & 0xFF, b & 0xFF);
        return (r << 16) | (g << 8) | bl;
    }
}
