package com.shark.mapradar;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class WaypointManager {
    public static final WaypointManager INSTANCE = new WaypointManager();
    private final List<Waypoint> waypoints = new ArrayList<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private Path file;

    public void init() {
        file = FabricLoader.getInstance().getConfigDir().resolve("sharkmap_waypoints.json");
        load();
    }

    public List<Waypoint> getWaypoints() {
        return waypoints;
    }

    public List<Waypoint> getForDimension(String dim) {
        List<Waypoint> list = new ArrayList<>();
        for (Waypoint w : waypoints) {
            if (w.dimension.equals(dim)) list.add(w);
        }
        return list;
    }

    public void add(Waypoint wp) {
        waypoints.add(wp);
        save();
    }

    public void remove(Waypoint wp) {
        waypoints.remove(wp);
        save();
    }

    private void load() {
        if (file == null || !file.toFile().exists()) return;
        try (Reader reader = new FileReader(file.toFile())) {
            Waypoint[] arr = gson.fromJson(reader, Waypoint[].class);
            if (arr != null) {
                waypoints.clear();
                for (Waypoint w : arr) waypoints.add(w);
            }
        } catch (Exception e) {
            System.err.println("[SharkMapRadar] Gagal load waypoints: " + e.getMessage());
        }
    }

    public void save() {
        if (file == null) return;
        try (Writer writer = new FileWriter(file.toFile())) {
            gson.toJson(waypoints, writer);
        } catch (Exception e) {
            System.err.println("[SharkMapRadar] Gagal save waypoints: " + e.getMessage());
        }
    }
}
