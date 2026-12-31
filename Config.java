package com.vibehud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean card = true;
    public boolean pill = true;
    public boolean lyrics = true;
    public boolean orbit = true; // lyrics hang in the world around you (first + third person)
    public boolean rainbow = false; // rainbow-coloured lyric letters
    public boolean fx = false;   // extra effects (only used when style = fancy)
    public String highlight = "white"; // colour of the word being sung: white (bubble in the pill) | yellow
    public String pvp = "auto"; // auto (calms the HUD during fights) | on | off
    public String style = "simple"; // simple (plain text like the reference) | fancy (outline, particles, glow)
    public String layout = "wrap"; // wrap (one line curved around you) | orbit (3-line ring) | scatter | flat
    public int layoutVersion = 0;
    public String coverMode = "mosaic"; // mosaic (always works) | texture (sharper)
    public String cardStyle = "big";  // big | mini
    public int lyricsOffsetMs = 0;
    // HUD positions: pixel offsets (GUI scale) from the default spot
    public int cardX = 0, cardY = 0, pillX = 0, pillY = 0, lyricsX = 0, lyricsY = 0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("vibehud.json");
    }

    public static Config load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null) {
                    if (c.layoutVersion < 5) {   // one line curved around you, simple white text
                        c.layout = "wrap";
                        c.orbit = true;
                        c.style = "simple";
                        c.fx = false;
                        c.highlight = "white";
                        c.layoutVersion = 5;
                        c.save();
                    }
                    return c;
                }
            }
        } catch (Exception ignored) {
        }
        Config c = new Config();
        c.layoutVersion = 5;
        c.save();
        return c;
    }

    public synchronized void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (Exception ignored) {
        }
    }
}
