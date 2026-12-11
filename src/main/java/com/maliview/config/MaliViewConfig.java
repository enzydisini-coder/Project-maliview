package com.maliview.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class MaliViewConfig {
    private static final Path FILE = Paths.get("config", "maliview.properties");

    public static boolean lodEnabled = true;
    public static int lodDistance = 4096;
    public static int detailLevel = 1;
    public static int updateRate = 2;
    public static int memoryBudgetMb = 256;
    public static int workloadMode = 1;
    public static boolean adaptiveLod = true;
    public static boolean terrainFade = true;
    public static boolean terrainCulling = true;

    public static boolean fogEnabled = true;
    public static int fogStart = 512;
    public static int fogEnd = 4096;
    public static float fogDensity = 1.0f;

    private MaliViewConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }

        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            lodEnabled = Boolean.parseBoolean(p.getProperty("lodEnabled", "true"));
            lodDistance = bounded(p.getProperty("lodDistance"), 4096, 8, 4096);
            detailLevel = bounded(p.getProperty("detailLevel"), 1, 0, 2);
            updateRate = bounded(p.getProperty("updateRate"), 2, 1, 4);
            memoryBudgetMb = bounded(p.getProperty("memoryBudgetMb"), 256, 64, 512);
            workloadMode = bounded(p.getProperty("workloadMode"), 1, 0, 2);
            adaptiveLod = Boolean.parseBoolean(p.getProperty("adaptiveLod", "true"));
            terrainFade = Boolean.parseBoolean(p.getProperty("terrainFade", "true"));
            terrainCulling = Boolean.parseBoolean(p.getProperty("terrainCulling", "true"));
            fogEnabled = Boolean.parseBoolean(p.getProperty("fogEnabled", "true"));
            fogStart = bounded(p.getProperty("fogStart"), 512, 0, 4096);
            fogEnd = bounded(p.getProperty("fogEnd"), 4096, 1, 8192);
            try {
                fogDensity = Math.max(0.0f, Math.min(2.0f,
                    Float.parseFloat(p.getProperty("fogDensity", "1.0"))));
            } catch (NumberFormatException ignored) {
                fogDensity = 1.0f;
            }
        } catch (IOException e) {
            System.err.println("[MaliView] Failed to load config: " + e.getMessage());
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("lodEnabled", Boolean.toString(lodEnabled));
        p.setProperty("lodDistance", Integer.toString(lodDistance));
        p.setProperty("detailLevel", Integer.toString(detailLevel));
        p.setProperty("updateRate", Integer.toString(updateRate));
        p.setProperty("memoryBudgetMb", Integer.toString(memoryBudgetMb));
        p.setProperty("workloadMode", Integer.toString(workloadMode));
        p.setProperty("adaptiveLod", Boolean.toString(adaptiveLod));
        p.setProperty("terrainFade", Boolean.toString(terrainFade));
        p.setProperty("terrainCulling", Boolean.toString(terrainCulling));
        p.setProperty("fogEnabled", Boolean.toString(fogEnabled));
        p.setProperty("fogStart", Integer.toString(fogStart));
        p.setProperty("fogEnd", Integer.toString(fogEnd));
        p.setProperty("fogDensity", Float.toString(fogDensity));

        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "MaliView Configuration");
            }
        } catch (IOException e) {
            System.err.println("[MaliView] Failed to save config: " + e.getMessage());
        }
    }

    private static int bounded(String value, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(value)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
