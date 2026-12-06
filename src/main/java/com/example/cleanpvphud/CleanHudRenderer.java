package com.example.cleanpvphud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CleanHudRenderer {
    private static final int LEFT_X = 4;
    private static final int TOP_Y = 4;
    private static final int LINE_HEIGHT = 10;

    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static long lastSampleTime = 0;
    private static int cpsLeft = 0;
    private static int cpsRight = 0;
    private static int ping = 0;

    private CleanHudRenderer() {
    }

    public static void render(GuiGraphics gfx, net.minecraft.client.DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) {
            return;
        }

        sampleClicks(mc);

        int y = TOP_Y;
        Font font = mc.font;

        if (HudConfig.showFps) {
            y = drawLine(gfx, font, "FPS: " + mc.getFps(), y);
        }
        if (HudConfig.showCps) {
            y = drawLine(gfx, font, "CPS: L " + cpsLeft + " | R " + cpsRight, y);
        }
        if (HudConfig.showPing) {
            y = drawLine(gfx, font, "Ping: " + ping + " ms", y);
        }
        if (HudConfig.showCoords) {
            String coords = String.format("XYZ: %.0f / %.0f / %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            y = drawLine(gfx, font, coords, y);
        }
        if (HudConfig.showDirection) {
            y = drawLine(gfx, font, "Facing: " + facingName(mc.player.getDirection()), y);
        }
        if (HudConfig.showKeystrokes) {
            drawKeystrokes(gfx, mc, font);
        }
    }

    private static int drawLine(GuiGraphics gfx, Font font, String text, int y) {
        gfx.fill(LEFT_X - 2, y - 2, LEFT_X + font.width(text) + 2, y + LINE_HEIGHT - 2, 0x88000000);
        gfx.drawString(font, text, LEFT_X, y, HudConfig.TEXT_COLOR, true);
        return y + LINE_HEIGHT + 2;
    }

    private static void drawKeystrokes(GuiGraphics gfx, Minecraft mc, Font font) {
        int box = 18;
        int gap = 2;
        int bx = LEFT_X;
        int by = TOP_Y;

        drawKeyBox(gfx, font, bx, by, box, mc.options.keyUp.isDown(), "W");
        drawKeyBox(gfx, font, bx, by + box + gap, box, mc.options.keyLeft.isDown(), "A");
        drawKeyBox(gfx, font, bx + box + gap, by + box + gap, box, mc.options.keyDown.isDown(), "S");
        drawKeyBox(gfx, font, bx + 2 * (box + gap), by + box + gap, box, mc.options.keyRight.isDown(), "D");
    }

    private static void drawKeyBox(GuiGraphics gfx, Font font, int x, int y, int size, boolean pressed, String label) {
        int bg = pressed ? 0x8855FFAA : 0x88000000;
        gfx.fill(x, y, x + size, y + size, bg);
        int tx = x + (size - font.width(label)) / 2;
        int ty = y + (size - 8) / 2;
        gfx.drawString(font, label, tx, ty, 0xFFFFFF, true);
    }

    private static void sampleClicks(Minecraft mc) {
        long now = System.currentTimeMillis();

        if (mc.mouseHandler.isLeftPressed()) {
            LEFT_CLICKS.addLast(now);
        }
        if (mc.mouseHandler.isRightPressed()) {
            RIGHT_CLICKS.addLast(now);
        }

        if (lastSampleTime == 0 || now - lastSampleTime >= 250) {
            lastSampleTime = now;
            cpsLeft = countRecent(LEFT_CLICKS, now);
            cpsRight = countRecent(RIGHT_CLICKS, now);
        }
        if (mc.getConnection() != null) {
            ping = mc.getConnection().getPlayerInfo(mc.player.getUUID()) != null
                    ? mc.getConnection().getPlayerInfo(mc.player.getUUID()).getLatency()
                    : 0;
        }
    }

    private static int countRecent(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) {
            clicks.pollFirst();
        }
        return clicks.size();
    }

    private static String facingName(Direction dir) {
        return switch (dir) {
            case NORTH -> "North (-Z)";
            case SOUTH -> "South (+Z)";
            case EAST -> "East (+X)";
            case WEST -> "West (-X)";
            case UP -> "Up";
            case DOWN -> "Down";
        };
    }
}
