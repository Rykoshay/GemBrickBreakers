import java.awt.Color;

/** Mga magical upgrade na binibili gamit ang barya. */
final class Upgrades {
    static final int COUNT = 6;
    static final String[] NAMES = {"Sphere Speed Boost", "Triple Sphere", "Shield Barrier", "Elemental Strike", "Gold Magnet", "Time Slow"};
    static final int[] MAX = {5, 5, 3, 5, 5, 5};
    private static final int[] BASE = {100, 120, 180, 150, 100, 120};
    static final String[] SHORT = {
            "The Brilyante flies faster and earns bonus energy.",
            "Three Gems crystals appear more often.",
            "Adds a protective barrier at the bottom.",
            "Lightning shatters an extra brick every few breaks.",
            "Earn more gold coins from every level.",
            "Wind bricks slow the Brilyante for longer."};

    /** Presyo para umakyat mula sa kasalukuyang antas. */
    static int cost(int idx, int level) {
        return BASE[idx] * (level + 1);
    }

    /** Paglalarawan ng epekto sa isang antas. */
    static String effect(int idx, int lv) {
        switch (idx) {
            case 0: return "Ball speed +" + (lv * 4) + "%, energy +" + (lv * 5) + "%";
            case 1: return "Three Gems drop chance +" + (lv * 10) + "%";
            case 2: return "Start each level with " + lv + " shield charge" + (lv == 1 ? "" : "s");
            case 3: return lv == 0 ? "No strike yet" : "Strike every " + strikeEvery(lv) + " bricks";
            case 4: return "Coins earned +" + (lv * 15) + "%";
            default: return "Slow lasts +" + lv + " second" + (lv == 1 ? "" : "s");
        }
    }

    static int strikeEvery(int lv) { return 13 - 2 * lv; }

    static Color color(int idx) {
        Color[] c = {new Color(190, 110, 255), new Color(255, 200, 80), new Color(80, 170, 255), new Color(255, 110, 50), new Color(255, 210, 60), new Color(90, 210, 240)};
        return c[idx];
    }

    private Upgrades() {}
}
