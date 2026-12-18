package com.shark.mapradar;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class FullMapScreen extends Screen {
    private int offsetX = 0;
    private int offsetZ = 0;
    private boolean dragging = false;
    private double lastMouseX, lastMouseY;

    private static final int CELL = 4; // 1 blok = 4px (skala tetap)
    private static final int VIEW_BLOCKS = 32; // radius blok yang dirender

    public FullMapScreen() {
        super(Text.literal("Shark Map"));
    }

    @Override
    protected void init() {
        if (client != null && client.player != null) {
            offsetX = (int) client.player.getX();
            offsetZ = (int) client.player.getZ();
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xDD0B0F14);

        // Header
        ctx.fill(0, 0, width, 28, 0xFF000000);
        ctx.drawText(textRenderer, "SHARK MAP", 10, 10, 0xFF00E5FF, true);
        ctx.drawText(textRenderer, "M = Tutup | Drag = Geser | Klik Kanan = Waypoint", width - 320, 10, 0xFF888888, true);

        // Render peta di tengah
        int mapPixels = VIEW_BLOCKS * 2 * CELL;
        int mapX = width / 2 - mapPixels / 2;
        int mapY = height / 2 - mapPixels / 2;

        // Background peta
        ctx.fill(mapX, mapY, mapX + mapPixels, mapY + mapPixels, 0xFF000000);

        // Gambar blok (pakai cache kalau di sekitar player, atau baca world langsung saat di full map)
        if (client != null && client.world != null && client.player != null) {
            for (int dz = -VIEW_BLOCKS; dz < VIEW_BLOCKS; dz++) {
                for (int dx = -VIEW_BLOCKS; dx < VIEW_BLOCKS; dx++) {
                    int wx = offsetX + dx;
                    int wz = offsetZ + dz;
                    int y = client.world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, wx, wz) - 1;
                    if (y < client.world.getBottomY()) y = 64;
                    var pos = new net.minecraft.util.math.BlockPos(wx, y, wz);
                    int color = client.world.getBlockState(pos).getMapColor(client.world, pos).color | 0xFF000000;

                    int px = mapX + (dx + VIEW_BLOCKS) * CELL;
                    int py = mapY + (dz + VIEW_BLOCKS) * CELL;
                    ctx.fill(px, py, px + CELL, py + CELL, color);
                }
            }

            // Panah player di tengah
            int cx = mapX + mapPixels / 2;
            int cy = mapY + mapPixels / 2;
            ctx.fill(cx - 2, cy - 6, cx + 2, cy + 2, 0xFF00E5FF);
            ctx.fill(cx - 3, cy - 6, cx + 3, cy - 4, 0xFF00E5FF);

            // Waypoint
            String dim = client.player.getWorld().getRegistryKey().getValue().getPath();
            for (Waypoint w : WaypointManager.INSTANCE.getForDimension(dim)) {
                int wdx = w.x - offsetX;
                int wdz = w.z - offsetZ;
                if (Math.abs(wdx) > VIEW_BLOCKS || Math.abs(wdz) > VIEW_BLOCKS) continue;
                int wx = mapX + (wdx + VIEW_BLOCKS) * CELL;
                int wy = mapY + (wdz + VIEW_BLOCKS) * CELL;
                ctx.fill(wx - 2, wy - 2, wx + 3, wy + 3, w.color | 0xFF000000);
                ctx.drawText(textRenderer, w.name, wx + 5, wy - 4, 0xFFFFFFFF, true);
            }
        }

        // Border peta
        ctx.fill(mapX, mapY, mapX + mapPixels, mapY + 1, 0xFF00E5FF);
        ctx.fill(mapX, mapY + mapPixels - 1, mapX + mapPixels, mapY + mapPixels, 0xFF00E5FF);
        ctx.fill(mapX, mapY, mapX + 1, mapY + mapPixels, 0xFF00E5FF);
        ctx.fill(mapX + mapPixels - 1, mapY, mapX + mapPixels, mapY + mapPixels, 0xFF00E5FF);

        // Footer coords
        int px = (int) client.player.getX();
        int py = (int) client.player.getY();
        int pz = (int) client.player.getZ();
        String dim = client.player.getWorld().getRegistryKey().getValue().getPath();
        if (dim.contains("the_nether")) {
            ctx.drawText(textRenderer, "Nether: " + px + ", " + py + ", " + pz + " | OW: " + (px * 8) + ", " + (pz * 8),
                width / 2 - 120, height - 20, 0xFFFFAA00, true);
        } else if (dim.contains("the_end")) {
            ctx.drawText(textRenderer, "End: " + px + ", " + py + ", " + pz,
                width / 2 - 60, height - 20, 0xFFCC66FF, true);
        } else {
            ctx.drawText(textRenderer, "OW: " + px + ", " + py + ", " + pz + " | Nether: " + (px / 8) + ", " + (pz / 8),
                width / 2 - 120, height - 20, 0xFF66FF66, true);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (client == null || client.world == null) return false;

        int mapPixels = VIEW_BLOCKS * 2 * CELL;
        int mapX = width / 2 - mapPixels / 2;
        int mapY = height / 2 - mapPixels / 2;

        // Klik kanan = tambah waypoint di posisi blok
        if (button == 1 && mouseX >= mapX && mouseX < mapX + mapPixels
                && mouseY >= mapY && mouseY < mapY + mapPixels) {
            int dx = (int)((mouseX - mapX) / CELL) - VIEW_BLOCKS;
            int dz = (int)((mouseY - mapY) / CELL) - VIEW_BLOCKS;
            int wx = offsetX + dx;
            int wz = offsetZ + dz;
            int wy = client.world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, wx, wz);
            String dim = client.player.getWorld().getRegistryKey().getValue().getPath();
            String name = "WP " + (WaypointManager.INSTANCE.getWaypoints().size() + 1);
            WaypointManager.INSTANCE.add(new Waypoint(name, wx, wy, wz, dim, 0xFF00E5FF));
            return true;
        }

        // Klik kiri = mulai drag atau hapus waypoint
        if (button == 0) {
            String dim = client.player.getWorld().getRegistryKey().getValue().getPath();
            for (Waypoint w : new java.util.ArrayList<>(WaypointManager.INSTANCE.getForDimension(dim))) {
                int wdx = w.x - offsetX;
                int wdz = w.z - offsetZ;
                int wx = mapX + (wdx + VIEW_BLOCKS) * CELL;
                int wy = mapY + (wdz + VIEW_BLOCKS) * CELL;
                if (Math.abs(mouseX - wx) < 6 && Math.abs(mouseY - wy) < 6) {
                    WaypointManager.INSTANCE.remove(w);
                    return true;
                }
            }
            dragging = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            int ddx = (int)((lastMouseX - mouseX) / CELL);
            int ddz = (int)((lastMouseY - mouseY) / CELL);
            offsetX += ddx;
            offsetZ += ddz;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
