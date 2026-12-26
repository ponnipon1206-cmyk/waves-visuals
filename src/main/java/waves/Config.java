package waves;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static final Map<String, Boolean> ON = new LinkedHashMap<>();
    public static int swapMode = 0;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("waves.properties");

    static {
        for (String n : new String[]{"Watermark", "Инфо", "Броня", "Кейстроки", "Target HUD", "Прицел", "Партиклы удара", "Круг прыжка"}) ON.put(n, true);
    }

    public static boolean on(String n) { return ON.getOrDefault(n, false); }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            ON.replaceAll((k, v) -> Boolean.parseBoolean(p.getProperty(k, "true")));
            swapMode = Integer.parseInt(p.getProperty("swapMode", "0"));
        } catch (IOException | NumberFormatException ignored) {}
    }

    public static void save() {
        Properties p = new Properties();
        ON.forEach((k, v) -> p.setProperty(k, v.toString()));
        p.setProperty("swapMode", String.valueOf(swapMode));
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "Waves Visuals"); } catch (IOException ignored) {}
    }
}
