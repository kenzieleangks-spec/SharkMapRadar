package com.shark.mapradar;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class MapCache {
    public static final int RADIUS = 24;       // radius blok (kotak 48x48)
    public static final int SIZE = RADIUS * 2 + 1;
    private static final int UPDATE_TICKS = 5; // update tiap 5 tick (4x/detik)

    public static final int[] COLORS = new int[SIZE * SIZE];
    public static int centerX = 0;
    public static int centerZ = 0;
    public static boolean initialized = false;

    private static int tickCounter = 0;
    private static int cacheMinY = 64;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        tickCounter++;
        if (tickCounter < UPDATE_TICKS) return;
        tickCounter = 0;
        update(mc);
    }

    public static void update(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        ClientWorld world = mc.world;
        int px = (int) mc.player.getX();
        int pz = (int) mc.player.getZ();
        centerX = px;
        centerZ = pz;
        cacheMinY = mc.player.getBlockY();

        for (int dz = -RADIUS; dz <= RADIUS; dz++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                int wx = px + dx;
                int wz = pz + dz;
                int y = world.getTopY(Heightmap.Type.WORLD_SURFACE, wx, wz) - 1;
                if (y < world.getBottomY()) y = cacheMinY;
                BlockPos pos = new BlockPos(wx, y, wz);
                BlockState state = world.getBlockState(pos);
                int color = state.getMapColor(world, pos).color | 0xFF000000;
                COLORS[(dz + RADIUS) * SIZE + (dx + RADIUS)] = color;
            }
        }
        initialized = true;
    }

    public static int getColor(int dx, int dz) {
        if (dx < -RADIUS || dx > RADIUS || dz < -RADIUS || dz > RADIUS) return 0xFF000000;
        return COLORS[(dz + RADIUS) * SIZE + (dx + RADIUS)];
    }
}
