import java.awt.Color;

/** Lahat ng estado (game states) ng laro. */
enum GameState {
    SPLASH, LOGIN, REGISTER, MAIN_MENU, HOW_TO_PLAY, SETTINGS, PROFILE, EDIT_PROFILE, DELETE_ACCOUNT,
    LEADERBOARD, MODE_SELECT, HERO_SELECT, WORLD_MAP, UPGRADES,
    STORY, LEVEL_TRANSITION, PLAYING, BOSS_FIGHT, PAUSED, GAME_OVER, VICTORY
}

/** Ang apat na elemento ng Encantadia at ang kani-kanilang kulay (madilim, pangunahin, maliwanag). */
enum Element {
    FIRE("FIRE", new Color(150, 25, 10), new Color(240, 75, 30), new Color(255, 215, 100)),
    ICE_WIND("WIND", new Color(20, 95, 165), new Color(70, 195, 245), new Color(230, 252, 255)),
    WATER("WATER", new Color(0, 100, 75), new Color(25, 195, 145), new Color(160, 255, 220)),
    EARTH("EARTH", new Color(125, 80, 10), new Color(225, 170, 45), new Color(255, 238, 140));

    final String label;
    final Color dark, main, light;

    Element(String label, Color dark, Color main, Color light) {
        this.label = label;
        this.dark = dark;
        this.main = main;
        this.light = light;
    }
}

/** Mga uri ng Power Crystal na nahuhulog mula sa mga sirang brick. */
enum PowerType { MULTI_BALL, SHIELD }

/** Mga setting na puwedeng baguhin ng manlalaro sa SETTINGS screen. */
final class Settings {
    static boolean sound = true;      // sound effects
    static boolean music = true;      // background song
    static boolean highEffects = true;
    static int difficulty = 1; // 0 = easy, 1 = normal, 2 = hard
    static double musicVolume = 0.8, sfxVolume = 0.9;   // 0.0 hanggang 1.0 (0 = patay)
    private static final String FILE = "gembreakers_settings.txt";

    /** Binabasa ang mga naka-save na setting (kung mayroon). */
    static void load() {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(FILE);
            if (!java.nio.file.Files.exists(path)) return;
            java.util.Properties pr = new java.util.Properties();
            try (java.io.InputStream in = java.nio.file.Files.newInputStream(path)) {
                pr.load(in);
            }
            musicVolume = clamp(Double.parseDouble(pr.getProperty("music", "0.8")));
            sfxVolume = clamp(Double.parseDouble(pr.getProperty("sfx", "0.9")));
            difficulty = Math.max(0, Math.min(2, Integer.parseInt(pr.getProperty("difficulty", "1"))));
            highEffects = Boolean.parseBoolean(pr.getProperty("effects", "true"));
            music = musicVolume > 0.005;
            sound = sfxVolume > 0.005;
        } catch (Exception ex) {
            System.out.println("Could not read settings: " + ex.getMessage());
        }
    }

    /** Sine-save ang mga setting para manatili kapag binuksan ulit ang laro. */
    static void save() {
        try {
            java.util.Properties pr = new java.util.Properties();
            pr.setProperty("music", String.valueOf(musicVolume));
            pr.setProperty("sfx", String.valueOf(sfxVolume));
            pr.setProperty("difficulty", String.valueOf(difficulty));
            pr.setProperty("effects", String.valueOf(highEffects));
            try (java.io.OutputStream out = java.nio.file.Files.newOutputStream(java.nio.file.Paths.get(FILE))) {
                pr.store(out, "Gem Breakers settings");
            }
        } catch (Exception ex) {
            System.out.println("Could not save settings: " + ex.getMessage());
        }
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }

    static String difficultyName() {
        return difficulty == 0 ? "EASY" : difficulty == 1 ? "NORMAL" : "HARD";
    }

    static int startingLives() {
        return difficulty == 0 ? 4 : difficulty == 1 ? 3 : 2;
    }

    static double speedFactor() {
        return difficulty == 0 ? 0.9 : difficulty == 1 ? 1.0 : 1.12;
    }

    static double paddleWidth() {
        return difficulty == 0 ? 126 : difficulty == 1 ? 112 : 98;
    }

    private Settings() {}
}

/** Lahat ng puwedeng i-configure na halaga: puntos, tagal ng epekto, tsansa, atbp. */
final class Config {
    // lohikal na laki ng playfield (nag-i-scale ang bintana kaya gumagana rin sa maliit na screen)
    static final int W = 640, H = 800;
    static final int HUD_HEIGHT = 84;
    // sukat ng grid ng mga brick
    static final int COLS = 10, BRICK_W = 56, BRICK_H = 24, GAP = 4, GRID_X = 22, GRID_Y = 122;
    static final int TOTAL_LEVELS = 12;

    // puntos (puwedeng baguhin)
    static int FIRE_POINTS = 100, ICE_POINTS = 100, WATER_POINTS = 150, EARTH_POINTS = 200;
    static int WATER_BONUS = 50, BOSS_BONUS = 1000, BOSS_HIT_POINTS = 50;

    // epekto ng mga elemento
    static int EARTH_HITS = 3;            // ilang tama bago masira ang Earth brick
    static int FIRE_SPREAD_TILES = 1;     // ilang katabing brick ang nasusunog (random: kaliwa, kanan, taas, baba)
    static double SLOW_SECONDS = 3.0;     // tagal ng pagbagal ng bola
    static double SLOW_FACTOR = 0.6;      // bilis habang mabagal
    static double WATER_CHAIN_CHANCE = 0.35;

    // power-ups
    static double DROP_CHANCE = 0.12;     // tsansa na mag-drop ang sirang brick
    static double DROP_COOLDOWN = 4.0;    // minimum na segundo sa pagitan ng dalawang drop
    static int MAX_FALLING_POWERUPS = 2;
    static int MAX_BALLS = 7;

    // combo
    static int[] COMBO_STEPS = {5, 10, 15}; // x2, x3, x4
    static double COMBO_TIMEOUT = 4.0;      // segundo bago mag-reset ang combo

    private Config() {}
}
