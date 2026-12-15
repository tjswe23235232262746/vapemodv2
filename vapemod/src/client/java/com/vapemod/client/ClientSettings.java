package com.vapemod.client;

import com.vapemod.Flavor;
import com.vapemod.Settings;
import com.vapemod.Trick;
import com.vapemod.net.SettingsPayload;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Remembers your trick / flavor / intensity between sessions (config/vapemod.properties). */
public final class ClientSettings {
    public static Trick trick = Trick.CLOUD;
    public static Flavor flavor = Flavor.CLASSIC;
    public static int intensity = 1;

    private ClientSettings() {}

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("vapemod.properties"); }

    public static void load() {
        try (InputStream in = Files.newInputStream(file())) {
            Properties pr = new Properties();
            pr.load(in);
            trick = Trick.byId(Integer.parseInt(pr.getProperty("trick", "0")));
            flavor = Flavor.byId(Integer.parseInt(pr.getProperty("flavor", "0")));
            intensity = Math.floorMod(Integer.parseInt(pr.getProperty("intensity", "1")), Settings.INTENSITY_PERCENT.length);
        } catch (Exception ignored) { /* first run */ }
    }

    public static void save() {
        try (OutputStream out = Files.newOutputStream(file())) {
            Properties pr = new Properties();
            pr.setProperty("trick", Integer.toString(trick.ordinal()));
            pr.setProperty("flavor", Integer.toString(flavor.ordinal()));
            pr.setProperty("intensity", Integer.toString(intensity));
            pr.store(out, "Vape Mod settings");
        } catch (Exception ignored) { }
    }

    public static SettingsPayload payload() {
        return new SettingsPayload(trick.ordinal(), flavor.ordinal(), intensity);
    }
}
