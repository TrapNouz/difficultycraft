package com.difficultycraft.client;

import java.util.Locale;

import com.difficultycraft.ThreatLevel.Tier;
import com.difficultycraft.network.ClientThreatData;
import com.difficultycraft.network.ThreatSyncPayload;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The blocky threat panel in the corner of the screen. All sizes are GUI pixels.
 *
 * <pre>
 *  ┌──────┐ RAVAGE II               THREAT
 *  │ DAY  │ ■■■■■■□□□□                 60%
 *  │  61  │ ♥ +180%  ⚔ +120%  ϟ +18%  ⛉ +6
 *  └──────┘
 * </pre>
 *
 * Every box has a 1px dark outline with the corner pixels left out (the "notched" cubic
 * look), a light top/left edge and a dark bottom/right edge.
 */
public final class DifficultyHud implements LayeredDraw.Layer {
    private static final int OUTLINE = 0xFF0A0A0E;
    private static final int PANEL = 0xF21E2029;
    private static final int PANEL_LIGHT = 0x17FFFFFF;
    private static final int PANEL_DARK = 0x73000000;
    private static final int BLOCK_LIGHT = 0x59FFFFFF;
    private static final int BLOCK_DARK = 0x59000000;
    private static final int SEGMENT_EMPTY = 0xFF0C0D11;
    private static final int SEGMENT_INNER_SHADOW = 0x99000000;
    private static final int GREY_LABEL = 0xFF8A8F9C;
    private static final int STAT_TEXT = 0xFFC9CDD6;
    private static final int WHITE = 0xFFFFFFFF;

    private static final int PAD = 4;
    private static final int EMBLEM_WIDTH = 31;
    private static final int EMBLEM_MIN_HEIGHT = 26;
    private static final int COLUMN_GAP = 6;
    private static final int ROW_GAP = 3;
    private static final int TEXT_HEIGHT = 8;
    private static final int SEGMENTS = 10;
    private static final int SEGMENT_WIDTH = 8;
    private static final int SEGMENT_HEIGHT = 5;
    private static final int SEGMENT_GAP = 1;
    private static final float SMALL = 0.75f;
    private static final long FLASH_MILLIS = 1500;

    // Pixel-art stat icons, one character per GUI pixel.
    private static final String[] HEART = { ".XX.XX.", "XXXXXXX", "XXXXXXX", ".XXXXX.", "..XXX..", "...X..." };
    private static final String[] SWORD = { "......XX", ".....XXX", "....XXX.", "X..XXX..", ".XXXX...", "..XX....", ".X.XX...", "X......." };
    private static final String[] BOLT = { "...XXX", "..XXX.", ".XXX..", "XXXXXX", "..XXX.", ".XXX..", ".XX...", "X....." };
    private static final String[] SHIELD = { "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", ".XXXXX.", ".XXXXX.", "..XXX..", "...X..." };
    private static final int HEART_COLOR = 0xFFE84A4A;
    private static final int SWORD_COLOR = 0xFFD9DEE7;
    private static final int BOLT_COLOR = 0xFFF2D64B;
    private static final int SHIELD_COLOR = 0xFF6FA8DC;

    /** Bar fill shown on screen, eased toward the real value so day changes animate. */
    private float shownProgress = -1f;
    private int lastDay = -1;
    private long flashUntil;

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        ThreatSyncPayload data = ClientThreatData.get();
        if (data == null || !HudConfig.ENABLED.get() || mc.options.hideGui
                || mc.getDebugOverlay().showDebugScreen() || mc.player == null) {
            shownProgress = -1f;
            return;
        }

        float progress = Mth.clamp(data.progress(), 0f, 1f);
        shownProgress = shownProgress < 0f ? progress
                : Mth.lerp(Math.min(1f, deltaTracker.getRealtimeDeltaTicks() * 0.1f), shownProgress, progress);
        if (Math.abs(shownProgress - progress) < 0.0005f) shownProgress = progress;

        long now = Util.getMillis();
        if (data.day() != lastDay) {
            if (lastDay != -1) flashUntil = now + FLASH_MILLIS; // new day: flash the day block
            lastDay = data.day();
        }

        Font font = mc.font;
        Tier tier = Tier.of(progress);
        int color = 0xFF000000 | tier.rgb;
        int dark = 0xFF000000 | tier.dark;
        boolean details = HudConfig.SHOW_DETAILS.get();

        Component label = Component.literal(Tier.displayName(progress).getString().toUpperCase(Locale.ROOT))
                .withStyle(ChatFormatting.BOLD);
        String threatText = Component.translatable("difficultycraft.hud.threat").getString();
        String dayLabel = Component.translatable("difficultycraft.hud.day").getString();
        String dayText = Integer.toString(data.day());
        String percentText = Math.round(progress * 100) + "%";
        Stat[] stats = {
                new Stat(HEART, HEART_COLOR, "+" + Math.round(data.health() * 100) + "%"),
                new Stat(SWORD, SWORD_COLOR, "+" + Math.round(data.damage() * 100) + "%"),
                new Stat(BOLT, BOLT_COLOR, "+" + Math.round(data.speed() * 100) + "%"),
                new Stat(SHIELD, SHIELD_COLOR, "+" + Math.round(data.armor())),
        };

        // --- measure -------------------------------------------------------------------
        int threatWidth = Math.round(font.width(threatText) * SMALL);
        int barWidth = SEGMENTS * SEGMENT_WIDTH + (SEGMENTS - 1) * SEGMENT_GAP;
        int statsWidth = 0;
        for (Stat stat : stats) statsWidth += stat.width(font) + 6;
        statsWidth -= 6;
        int columnWidth = Math.max(font.width(label) + 8 + threatWidth, barWidth + 6 + font.width("100%"));
        if (details) columnWidth = Math.max(columnWidth, statsWidth);
        int columnHeight = TEXT_HEIGHT + ROW_GAP + SEGMENT_HEIGHT + (details ? ROW_GAP + TEXT_HEIGHT : 0);
        int innerHeight = Math.max(columnHeight, EMBLEM_MIN_HEIGHT);
        // Stretch the bar so it runs right up to the percentage; spare pixels go to the
        // first segments so the bar always ends at exactly the same spot.
        int stretchedBar = columnWidth - 4 - font.width("100%");
        int segmentSpace = stretchedBar - (SEGMENTS - 1) * SEGMENT_GAP;
        int segmentWidth = Math.max(SEGMENT_WIDTH, segmentSpace / SEGMENTS);
        int extraPixels = segmentWidth > SEGMENT_WIDTH ? segmentSpace - segmentWidth * SEGMENTS : 0;
        int panelWidth = PAD + EMBLEM_WIDTH + COLUMN_GAP + columnWidth + PAD;
        int panelHeight = PAD + innerHeight + PAD;

        // --- place (the outline sits 1px outside the panel) ----------------------------
        HudConfig.Corner corner = HudConfig.CORNER.get();
        boolean right = corner == HudConfig.Corner.TOP_RIGHT || corner == HudConfig.Corner.BOTTOM_RIGHT;
        boolean bottom = corner == HudConfig.Corner.BOTTOM_LEFT || corner == HudConfig.Corner.BOTTOM_RIGHT;
        int offX = HudConfig.OFFSET_X.get() + 1;
        int offY = HudConfig.OFFSET_Y.get() + 1;
        int x = right ? g.guiWidth() - panelWidth - offX : offX;
        int y = bottom ? g.guiHeight() - panelHeight - offY : offY;

        // --- panel ---------------------------------------------------------------------
        drawBlock(g, x, y, panelWidth, panelHeight, PANEL, PANEL_LIGHT, PANEL_DARK);

        // --- day block -----------------------------------------------------------------
        int ex = x + PAD;
        int ey = y + PAD;
        drawBlock(g, ex, ey, EMBLEM_WIDTH, innerHeight, color, BLOCK_LIGHT, BLOCK_DARK);
        if (now < flashUntil) {
            int alpha = (int) (0xB0 * (flashUntil - now) / (float) FLASH_MILLIS);
            g.fill(ex, ey, ex + EMBLEM_WIDTH, ey + innerHeight, (alpha << 24) | 0xFFFFFF);
        }
        float dayScale = dayScale(font.width(dayText));
        float labelHeight = 7 * SMALL;
        float numberHeight = 7 * dayScale;
        float blockTop = ey + (innerHeight - (labelHeight + 3 + numberHeight)) / 2f;
        float labelX = ex + (EMBLEM_WIDTH - font.width(dayLabel) * SMALL) / 2f;
        drawScaled(g, font, dayLabel, labelX, blockTop, SMALL, dark);
        float numberX = ex + (EMBLEM_WIDTH - font.width(dayText) * dayScale) / 2f;
        float numberY = blockTop + labelHeight + 3;
        drawScaled(g, font, dayText, numberX + 1, numberY + 1, dayScale, dark); // 1px hard shadow
        drawScaled(g, font, dayText, numberX, numberY, dayScale, WHITE);

        // --- right column --------------------------------------------------------------
        int cx = ex + EMBLEM_WIDTH + COLUMN_GAP;
        int cy = ey + (innerHeight - columnHeight) / 2;

        // Row 1: tier name, and a small "THREAT" caption on the right.
        g.drawString(font, label, cx, cy, color, true);
        drawScaled(g, font, threatText, cx + columnWidth - threatWidth, cy + 2, SMALL, GREY_LABEL);

        // Row 2: ten block segments that fill one after another, and the percentage.
        int by = cy + TEXT_HEIGHT + ROW_GAP;
        int sx0 = cx;
        for (int i = 0; i < SEGMENTS; i++) {
            int sw = segmentWidth + (i < extraPixels ? 1 : 0);
            int sx = sx0;
            sx0 += sw + SEGMENT_GAP;
            g.fill(sx, by, sx + sw, by + SEGMENT_HEIGHT, SEGMENT_EMPTY);
            g.fill(sx, by, sx + sw, by + 1, SEGMENT_INNER_SHADOW);
            g.fill(sx, by + 1, sx + 1, by + SEGMENT_HEIGHT, SEGMENT_INNER_SHADOW);
            int filled = Math.round(sw * Mth.clamp(shownProgress * SEGMENTS - i, 0f, 1f));
            if (filled > 0) {
                g.fill(sx, by, sx + filled, by + SEGMENT_HEIGHT, color);
                g.fill(sx, by, sx + filled, by + 1, BLOCK_LIGHT);
                g.fill(sx, by + SEGMENT_HEIGHT - 1, sx + filled, by + SEGMENT_HEIGHT, BLOCK_DARK);
            }
        }
        int percentX = cx + columnWidth - font.width(percentText);
        g.drawString(font, percentText, percentX, by + (SEGMENT_HEIGHT - TEXT_HEIGHT) / 2 + 1, WHITE, true);

        // Row 3: what mobs spawn with right now.
        if (details) {
            int sy = by + SEGMENT_HEIGHT + ROW_GAP;
            int sx = cx;
            for (Stat stat : stats) {
                int iconHeight = stat.icon.length;
                drawIcon(g, stat.icon, stat.color, sx, sy + (TEXT_HEIGHT - iconHeight) / 2);
                int textX = sx + stat.icon[0].length() + 3;
                g.drawString(font, stat.text, textX, sy, STAT_TEXT, true);
                sx += stat.width(font) + 6;
            }
        }
    }

    /** Biggest of 2x / 1.5x / 1x / 0.75x that fits; whole numbers keep the pixel font crisp. */
    private static float dayScale(int textWidth) {
        int room = EMBLEM_WIDTH - 5;
        for (float scale : new float[] { 2f, 1.5f, 1f }) {
            if (textWidth * scale <= room) return scale;
        }
        return Math.min(1f, room / (float) textWidth);
    }

    /** A filled box with a notched 1px outline, a light top/left edge and a dark bottom/right edge. */
    private static void drawBlock(GuiGraphics g, int x, int y, int w, int h, int fill, int light, int darkEdge) {
        g.fill(x, y - 1, x + w, y, OUTLINE);
        g.fill(x, y + h, x + w, y + h + 1, OUTLINE);
        g.fill(x - 1, y, x, y + h, OUTLINE);
        g.fill(x + w, y, x + w + 1, y + h, OUTLINE);
        g.fill(x, y, x + w, y + h, fill);
        g.fill(x, y, x + w, y + 1, light);
        g.fill(x, y + 1, x + 1, y + h, light);
        g.fill(x, y + h - 1, x + w, y + h, darkEdge);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, darkEdge);
    }

    private static void drawIcon(GuiGraphics g, String[] rows, int color, int x, int y) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == 'X') {
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, color);
                }
            }
        }
    }

    private static void drawScaled(GuiGraphics g, Font font, String text, float x, float y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }

    private record Stat(String[] icon, int color, String text) {
        int width(Font font) {
            return icon[0].length() + 3 + font.width(text);
        }
    }
}
