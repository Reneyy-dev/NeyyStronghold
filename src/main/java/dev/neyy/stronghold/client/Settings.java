package dev.neyy.stronghold.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** HUD position is stored as a fraction of the screen so it survives GUI scale changes. */
final class Settings {
    static boolean auto = true;
    static boolean hudVisible = true;
    static float hudX = 0.01f;
    static float hudY = 0.25f;
    static float hudScale = 1.0f;
    static int hudOpacity = 70;

    private Settings() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("neyystronghold.properties");
    }

    static void load() {
        if (!Files.exists(file())) {
            return;
        }
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file())) {
            p.load(reader);
            auto = Boolean.parseBoolean(p.getProperty("auto", "true"));
            hudVisible = Boolean.parseBoolean(p.getProperty("hudVisible", "true"));
            hudX = Float.parseFloat(p.getProperty("hudX", "0.01"));
            hudY = Float.parseFloat(p.getProperty("hudY", "0.25"));
            hudScale = Float.parseFloat(p.getProperty("hudScale", "1.0"));
            hudOpacity = Integer.parseInt(p.getProperty("hudOpacity", "70"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("[NeyyStronghold] Could not read settings: " + e.getMessage());
        }
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("auto", Boolean.toString(auto));
        p.setProperty("hudVisible", Boolean.toString(hudVisible));
        p.setProperty("hudX", Float.toString(hudX));
        p.setProperty("hudY", Float.toString(hudY));
        p.setProperty("hudScale", Float.toString(hudScale));
        p.setProperty("hudOpacity", Integer.toString(hudOpacity));
        try (Writer writer = Files.newBufferedWriter(file())) {
            p.store(writer, "Neyy Stronghold");
        } catch (IOException e) {
            System.err.println("[NeyyStronghold] Could not save settings: " + e.getMessage());
        }
    }
}
