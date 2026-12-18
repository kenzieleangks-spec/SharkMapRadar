package com.shark.mapradar;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;

public class MinimapRenderer {
    private static final int MAP_SIZE = 90;
    private static final int PADDING = 5;
    private static final int BORDER = 0xFF00E5FF;
    private static final int BG = 0xCC0B0F14;

    public static void register() {
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;

            MapCache.tick(mc);
            if (!MapCache.initialized) return;

            TextRenderer tr = mc.textRenderer;
            int x = PADDING;
            int y = PADDING;

            // Background + border kotak
            ctx.fill(x, y, x + MAP_SIZE, y + MAP_SIZE, BG);
            ctx.fill(x, y, x + MAP_SIZE, y + 1, BORDER);
            ctx.fill(x, y + MAP_SIZE - 1, x + MAP_SIZE, y + MAP_SIZE, BORDER);
            ctx.fill(x, y, x + 1, y + MAP_SIZE, BORDER);
            ctx.fill(x + MAP_SIZE - 1, y, x + MAP_SIZE, y + MAP_SIZE, BORDER);

            // Render blok (area dalam kotak, 1 blok = 2px, radius 22)
            int cell = 2;
            int innerSize = MAP_SIZE - 2;
            int blocksWide = innerSize / cell;

            for (int dz = -blocksWide / 2; dz < blocksWide / 2; dz++) {
                for (int dx = -blocksWide / 2; dx < blocksWide / 2; dx++) {
                    int color = MapCache.getColor(dx, dz);
                    int px = x + 1 + (dx + blocksWide / 2) * cell;
                    int py = y + 1 + (dz + blocksWide / 2) * cell;
                    ctx.fill(px, py, px + cell, py + cell, color);
                }
            }

            // Radar pemain lain (dot merah)
            int cx = x + MAP_SIZE / 2;
            int cy = y + MAP_SIZE / 2;
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                double dist = p.distanceTo(mc.player);
                if (dist > MapCache.RADIUS) continue;
                int dx = (int)(p.getX() - mc.player.getX());
                int dz = (int)(p.getZ() - mc.player.getZ());
                int px = cx + dx * (innerSize / MapCache.RADIUS / 2);
                int py = cy + dz * (innerSize / MapCache.RADIUS / 2);
                ctx.fill(px - 1, py - 1, px + 2, py + 2, 0xFFFF3333);
            }

            // Panah arah pemain (di tengah)
            ctx.fill(cx - 1, cy - 4, cx + 1, cy + 1, 0xFF00E5FF);
            ctx.fill(cx - 2, cy - 4, cx + 2, cy - 3, 0xFF00E5FF);

            // Coords di bawah kotak
            int textY = y + MAP_SIZE + 4;
            int px = (int) mc.player.getX();
            int py = (int) mc.player.getY();
            int pz = (int) mc.player.getZ();
            String dim = mc.player.getWorld().getRegistryKey().getValue().getPath();

            if (dim.contains("the_nether")) {
                ctx.drawText(tr, "Nether: " + px + ", " + py + ", " + pz, x, textY, 0xFFFF6666, true);
                textY += 10;
                ctx.drawText(tr, "OW: " + (px * 8) + ", " + (pz * 8), x, textY, 0xFFFFAA00, true);
            } else if (dim.contains("the_end")) {
                ctx.drawText(tr, "End: " + px + ", " + py + ", " + pz, x, textY, 0xFFCC66FF, true);
            } else {
                ctx.drawText(tr, "OW: " + px + ", " + py + ", " + pz, x, textY, 0xFF66FF66, true);
                textY += 10;
                ctx.drawText(tr, "Nether: " + (px / 8) + ", " + (pz / 8), x, textY, 0xFFFFAA00, true);
            }
        });
    }
}
