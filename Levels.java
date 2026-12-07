import java.awt.Color;
import java.util.ArrayList;
import java.util.Random;

/** Isang "pahina" ng kuwento (dialogue card) na ipinapakita bago, habang, at pagkatapos ng mga level. */
class Card {
    final String speaker, tag, title, text;
    final Color color;

    Card(String speaker, Color color, String tag, String title, String text) {
        this.speaker = speaker;
        this.color = color;
        this.tag = tag;
        this.title = title;
        this.text = text;
    }
}

/** Lahat ng maiikling mensahe sa gameplay (English) para madaling baguhin sa iisang lugar. */
final class Msg {
    static final String READY = "Are You Ready to Restore the Balance of Encantadia?";
    static final String LAUNCH = "Release the Power of the Brilyante!";
    static final String LOST = "The Magical Gem Has Fallen! Be Careful, Sang'gre!";
    static final String GAME_OVER = "The Light of Your Gem Has Faded. Rise Again and Continue Your Quest!";
    static final String VICTORY = "Triumph, Sang'gre! The Four Elements Are Balanced, and Encantadia Is Saved!";

    static final String[] FIRE = {"The Fire Element Awakens!", "Flames of Encantadia! A nearby brick has been shattered!", "The Power of Fire Spreads!"};
    static final String[] WIND = {"Winds of the Elemental Realm! The magical ball has slowed!", "The Frozen Winds Have Been Unleashed!"};
    static final String[] WATER = {"The Water Element Flows with Power!", "A Wave of Magic Has Triggered a Chain Reaction!", "Bonus Energy Acquired!"};
    static final String[] EARTH = {"The Earth Element Stands Strong!", "The Earth Brick Has Been Weakened!", "One More Strike to Break the Earth Seal!"};
    static final String[] MULTI = {"The Three Gems Awaken!", "The Power of the Gems Multiplies!", "Three Magical Orbs, One Elemental Quest!"};
    static final String[] SHIELD = {"The Sang'gre's Shield Has Been Activated!", "The Magical Barrier Has Protected Your Gem!", "One Fall Prevented. Continue Your Quest!"};
    static final String[] COMBO = {"Elemental Power Rising! COMBO x2!", "Unstoppable Magic! COMBO x3!", "The Elements Are United! COMBO x4!"};
    static final String COMBO_END = "Your Magical Streak Has Ended!";
    static final String COMBO_KEEP = "Keep the Elemental Energy Flowing!";

    static final String BOSS_AWAKE = "The Guardian of the Realm Has Awakened!";
    static final String BOSS_DODGE = "Dodge the Moving Obstacles!";
    static final String BOSS_STRIKE = "Strike the Guardian with the Power of the Elements!";
    static final String BOSS_FADING = "The Guardian's Power Is Fading!";
    static final String BOSS_FIERCE = "The Guardian Grows Fiercer!";
    static final String[] BOSS_DEFEAT = {"The Elemental Guardian Has Fallen!", "Victory! The Realm's Magical Balance Is Restored!", "The Path to the Next Realm Is Now Open!"};

    private static final Random RND = new Random();

    static String pick(String... options) {
        return options[RND.nextInt(options.length)];
    }

    private Msg() {}
}

/** Ang kuwento ng Encantadia: prologue, pagpasok sa bawat kaharian, boss dialogue, at epilogue. */
final class Story {
    static final Color NARR = new Color(255, 215, 120);
    static final Color MINEA = new Color(215, 175, 255);
    static final Color PIRENA = new Color(255, 95, 65);
    static final Color AMIHAN = new Color(110, 215, 255);
    static final Color ALENA = new Color(60, 215, 160);
    static final Color DANAYA = new Color(240, 190, 70);

    private static final String[] ORD = {"FIRST", "SECOND", "THIRD", "FOURTH", "FIFTH", "SIXTH",
            "SEVENTH", "EIGHTH", "NINTH", "TENTH", "ELEVENTH", "TWELFTH"};
    private static final String[] GEM_NAMES = {"WIND GEM", "WATER GEM", "FIRE GEM", "EARTH GEM"};

    private static final String[] HINTS = {
            "Fire bricks burn one neighboring brick when they break. Wind bricks slow the Brilyante for a short while. Keep it alive with your paddle!",
            "Water bricks give bonus energy and may start a chain reaction. Break bricks quickly to build a COMBO and multiply your energy.",
            "", // boss
            "Earth bricks are sturdy and need three strikes to crack. Watch their cracks to see how close they are to breaking.",
            "Catch the falling Power Crystals! The Three Gems split your Brilyante, and the Sang'gre Shield saves one fall.",
            "", // boss
            "The elements are mixing now. Flames that spread onto an Earth seal will weaken it for you.",
            "Water chains can sweep across whole rows. Time your shots for a huge combo.",
            "", // boss
            "The Hathors' magic is strongest here. Stay calm and keep the Brilyante in play.",
            "Only one trial remains before Gargan, the Guardian of Sapiro. Keep the elements in balance.",
            "" // boss
    };

    /** Ang simula ng kuwento. */
    static ArrayList<Card> prologue() {
        ArrayList<Card> c = new ArrayList<>();
        c.add(new Card("NARRATOR", NARR, "A THOUSAND YEARS AFTER THE LIREAN WAR", "THE LAND OF ENCANTADIA",
                "Peace rests upon Encantadia, guarded by four sacred gems of Fire, Earth, Water and Wind. But in the halls of Lireo, a shadow is waking."));
        c.add(new Card("QUEEN MINE-A", MINEA, "THE QUEEN'S WARNING", "A MOTHER'S FAREWELL",
                "My daughters, I sense danger beyond the horizon. Soon I must answer the call of the world of the dead. Before I leave, I must know that Lireo will be left in good hands."));
        c.add(new Card("NARRATOR", NARR, "THE TRIALS OF THE SANG'GRE", "A QUEEN IS CHOSEN",
                "She set trials for her daughters Pirena, Amihan, Alena and Danaya, each a guardian of a sacred gem. When the trials ended, Amihan was chosen as the next queen of Lireo."));
        c.add(new Card("PIRENA", PIRENA, "JEALOUSY BURNS", "\"WHY HER?\"",
                "Amihan? Always Amihan! I carry the fire that burns brightest. If the throne will not be mine, then the Fire Gem will be!"));
        c.add(new Card("NARRATOR", NARR, "THE BALANCE IS BROKEN", "THE FIRE GEM IS STOLEN",
                "In a fit of jealousy, Pirena stole the Fire Gem and sided with the Hathors, who now hold more power than they can handle. The elements fell out of balance, and cursed bricks of living magic have sealed the four kingdoms."));
        c.add(new Card("AMIHAN", AMIHAN, "THE NEW QUEEN SPEAKS", "TAKE THE BRILYANTE",
                "A shadow has fallen over our home, young Sang'gre. Only the Brilyante can break the seals. Guide it through Lireo, Adamya, Hatoria and Sapiro, and restore the balance of Encantadia."));
        c.add(new Card("NARRATOR", NARR, "YOUR QUEST BEGINS", "RESTORE THE ELEMENTS",
                "Move the Sang'gre Paddle to bounce the Brilyante. Shatter the cursed bricks, catch the Power Crystals, and defeat the four Elemental Guardians to win back the gems."));
        return c;
    }

    private static Card realmIntro(int realm) {
        String tag = realm == 0 ? "THE FIRST ELEMENTAL REALM" : "A NEW ELEMENTAL REALM AWAITS!";
        switch (realm) {
            case 0:
                return new Card("AMIHAN", AMIHAN, tag, "LIREO - THE BLUE REALM",
                        "My home lies silent, Sang'gre. The winds have stopped and a black serpent coils around the sky. Break through the frozen bricks and wake the Wind Gem.");
            case 1:
                return new Card("ALENA", ALENA, tag, "ADAMYA - THE EMERALD REALM",
                        "The ancient forests of Adamya have fallen into shadow, and the waters stand still. Cursed bricks choke every path. Be swift, and wake the Water Gem.");
            case 2:
                return new Card("PIRENA", PIRENA, tag, "HATORIA - THE CRIMSON REALM",
                        "So you have come to my realm, little Sang'gre. Hagorn's fires burn here, and the Fire Gem is mine. Burn with us, or turn back while you still can!");
            default:
                return new Card("DANAYA", DANAYA, tag, "SAPIRO - THE GOLDEN REALM",
                        "The golden lands of Sapiro are cracking. The earth seals are stubborn and need more than one strike. Be patient, and strike again.");
        }
    }

    private static final String[] GUARDIAN_LINES = {
            "Hssss... little Sang'gre, the ether devours light and hope alike. Turn back, or be swallowed by the dark!",
            "The forests of Adamya answer to me now, child. Every root and every vine bends to my will!",
            "I am Hagorn, king of Hatoria! Bow before the fire of the Hathors, or burn!",
            "None pass the golden gates of Sapiro. I will crush you beneath stone and gold!"};

    private static final String[] GUARDIAN_LAST = {
            "The darkness... recedes. The wind... may blow free again, Sang'gre.",
            "The forest... breathes again. Take what is yours, Sang'gre.",
            "The fire... was never meant for a king. Take it, and end this war.",
            "The gold... returns to the earth. The balance is yours to keep, Sang'gre..."};

    private static final String[] REALM_SAVED = {
            "Lireo breathes again as the winds return.",
            "Adamya's forests wake as the waters run clean.",
            "The fires of Hatoria burn warm instead of cruel.",
            "The gold of Sapiro shines again, and the earth grows calm."};

    /** Mga card bago magsimula ang isang level (pagpasok sa kaharian, hint, o boss intro). */
    static ArrayList<Card> beforeLevel(int level) {
        ArrayList<Card> c = new ArrayList<>();
        int realm = LevelManager.realmOf(level);
        Element e = LevelManager.REALM_ELEMENT[realm];
        if ((level - 1) % 3 == 0) c.add(realmIntro(realm));
        if (LevelManager.isBoss(level)) {
            c.add(new Card("NARRATOR", NARR, "THE " + ORD[level - 1] + " TRIAL BEGINS", "PREPARE FOR THE GUARDIAN!",
                    "A Powerful Elemental Guardian Blocks Your Path! Prepare yourself, Sang'gre. The Guardian Must Be Defeated!"));
            c.add(new Card(LevelManager.GUARDIANS[realm].toUpperCase(), e.main, "THE GUARDIAN OF THE REALM HAS AWAKENED!",
                    LevelManager.GUARDIANS[realm].toUpperCase() + ", " + LevelManager.GUARDIAN_TITLES[realm].toUpperCase(),
                    GUARDIAN_LINES[realm]));
        } else {
            c.add(new Card("NARRATOR", NARR, "LEVEL " + level + " OF " + Config.TOTAL_LEVELS,
                    LevelManager.REALMS[realm] + " - TRIAL " + level, HINTS[level - 1]));
        }
        return c;
    }

    /** Mga card pagkatapos malinis ang isang level o matalo ang boss. */
    static ArrayList<Card> afterLevel(int level, int score, String reward) {
        ArrayList<Card> c = new ArrayList<>();
        int realm = LevelManager.realmOf(level);
        Element e = LevelManager.REALM_ELEMENT[realm];
        if (LevelManager.isBoss(level)) {
            c.add(new Card(LevelManager.GUARDIANS[realm].toUpperCase(), e.main, "THE ELEMENTAL GUARDIAN HAS FALLEN!",
                    "THE GUARDIAN IS DEFEATED", GUARDIAN_LAST[realm] + (level >= Config.TOTAL_LEVELS ? " " + reward : "")));
            if (level < Config.TOTAL_LEVELS) {
                c.add(new Card("NARRATOR", e.light, "VICTORY! THE REALM'S MAGICAL BALANCE IS RESTORED!",
                        "THE " + GEM_NAMES[realm] + " IS RESTORED",
                        REALM_SAVED[realm] + " Gems restored: " + (realm + 1) + " of 4. The Path to the Next Realm Is Now Open! " + reward));
            }
            if (realm == 1) {
                c.add(new Card("QUEEN MINE-A", MINEA, "A WHISPER FROM BEYOND", "THE QUEEN WATCHES",
                        "I feel the balance returning, my child. Two gems shine again. Do not stop now."));
            } else if (realm == 2) {
                c.add(new Card("PIRENA", PIRENA, "A VOICE FROM THE FLAMES", "\"YOU ARE CLOSE...\"",
                        "You broke Hagorn, little Sang'gre, and the Fire Gem is yours again. But the final trial waits in Sapiro. Come, if you dare."));
            }
        } else {
            String flavor = level % 2 == 0 ? "The Next Trial Will Test Your Elemental Strength!" : "The Four Elements Must Remain in Balance!";
            c.add(new Card("NARRATOR", NARR, "YOUR QUEST CONTINUES, SANG'GRE!", "TRIAL COMPLETE",
                    "Level " + level + " of " + Config.TOTAL_LEVELS + " is clear. Magical Energy: " + String.format("%,d", score) + ". " + reward + " " + flavor));
        }
        return c;
    }

    /** Wakas ng kuwento pagkatapos matalo ang huling boss. */
    static ArrayList<Card> epilogue() {
        ArrayList<Card> c = new ArrayList<>();
        c.add(new Card("NARRATOR", Element.EARTH.light, "THE LAST GEM RETURNS", "THE FOUR GEMS SHINE AS ONE",
                "As Gargan falls, the last sacred gem rises from the golden rubble and floats gently into your hands. Wind, Water, Fire and Earth glow together for the first time in a thousand years."));
        c.add(new Card("PIRENA", PIRENA, "A SISTER'S REGRET", "\"I ONLY WANTED TO BE SEEN\"",
                "The Fire Gem is warm, not cruel. I only wanted to be seen. I understand now that power was never the throne."));
        c.add(new Card("AMIHAN", AMIHAN, "A SISTER'S FORGIVENESS", "\"COME HOME, PIRENA\"",
                "The throne was never the prize, sister. Balance was. You were always one of us."));
        c.add(new Card("QUEEN MINE-A", MINEA, "A BLESSING FROM THE WORLD OF THE DEAD", "WELL DONE, MY CHILDREN",
                "The four gems shine as one. Encantadia is safe once more, and its Sang'gre will guard it, together."));
        return c;
    }

    private Story() {}
}

/** Gumagawa ng mga level: pattern ng bricks, bilis ng bola, boss at mga hadlang. */
final class LevelManager {
    static final String[] REALMS = {"LIREO", "ADAMYA", "HATORIA", "SAPIRO"};   // asul, berde, pula, dilaw
    static final Element[] REALM_ELEMENT = {Element.ICE_WIND, Element.WATER, Element.FIRE, Element.EARTH};
    static final String[] GUARDIANS = {"Bathalumang Ether", "Mitena", "Hagorn", "Gargan"};
    static final String[] GUARDIAN_TITLES = {"The Black Serpent", "Guardian of Adamya", "King of Hatoria", "Guardian of Sapiro"};
    static final int[] BOSS_HP = {14, 20, 26, 30};
    static final double[] BOSS_SPEED = {1.7, 1.0, 1.15, 0.7};
    // aling pattern ang gamit ng bawat level (hindi ginagamit sa boss levels)
    private static final int[] PATTERN = {0, 1, 0, 2, 3, 0, 4, 5, 0, 6, 7, 0};

    /** 3 level kada kaharian: 1-3 Lireo, 4-6 Adamya, 7-9 Hatoria, 10-12 Sapiro. */
    static int realmOf(int level) {
        return Math.max(0, Math.min(3, (level - 1) / 3));
    }

    static boolean isBoss(int level) {
        return level % 3 == 0;
    }

    /** Unti-unting bumibilis ang bola kada level. */
    static double ballSpeed(int level) {
        return (5.4 + 0.24 * level) * Settings.speedFactor();
    }

    static ArrayList<Brick> build(int level) {
        return build(level, 0);
    }

    /** Ang cycle ay para sa Endless Mode: kapag nalampasan ang level 12, umuulit ang mga level pero mas mahirap (mas maraming hilera, mas matibay na boss). */
    static ArrayList<Brick> build(int level, int cycle) {
        ArrayList<Brick> list = new ArrayList<>();
        Random rnd = new Random(level * 7919L + cycle * 104729L);
        int pitchX = Config.BRICK_W + Config.GAP, pitchY = Config.BRICK_H + Config.GAP;
        if (isBoss(level)) {
            int realm = realmOf(level);
            // tatlong hanay sa kaliwa at kanan; bukas ang gitna para maabot ng bola ang boss
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < Config.COLS; c++) {
                    if (c >= 3 && c <= 6) continue;
                    if (realm == 0 && (r + c) % 2 == 1) continue;
                    list.add(create(pickElement(level + 12 * cycle, rnd), r, c, Config.GRID_X + c * pitchX, 262 + r * pitchY));
                }
            }
            list.add(new BossBrick(realm, 1 + 0.4 * cycle));
        } else {
            int rows = Math.min(8, 3 + (level + 1) / 2 + cycle);
            int pattern = PATTERN[level - 1];
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < Config.COLS; c++) {
                    if (!inPattern(pattern, r, c, rows)) continue;
                    list.add(create(pickElement(level + 12 * cycle, rnd), r, c, Config.GRID_X + c * pitchX, Config.GRID_Y + r * pitchY));
                }
            }
        }
        return list;
    }

    private static Brick create(Element e, int r, int c, double x, double y) {
        switch (e) {
            case FIRE: return new FireBrick(r, c, x, y);
            case ICE_WIND: return new IceWindBrick(r, c, x, y);
            case WATER: return new WaterBrick(r, c, x, y);
            default: return new EarthBrick(r, c, x, y);
        }
    }

    /** Unti-unting ipinapakilala ang mga elemento: L1 apoy at hangin, L2 tubig, L4 lupa. */
    private static Element pickElement(int level, Random rnd) {
        int fire, ice, water, earth;
        if (level == 1) { fire = 50; ice = 50; water = 0; earth = 0; }
        else if (level <= 3) { fire = 35; ice = 35; water = 30; earth = 0; }
        else { fire = 28; ice = 22; water = 20; earth = Math.min(34, 22 + level); }
        int roll = rnd.nextInt(fire + ice + water + earth);
        if (roll < fire) return Element.FIRE;
        if (roll < fire + ice) return Element.ICE_WIND;
        if (roll < fire + ice + water) return Element.WATER;
        return Element.EARTH;
    }

    private static boolean inPattern(int p, int r, int c, int rows) {
        switch (p) {
            case 0: return true;
            case 1: return (r + c) % 2 == 0;
            case 2: return Math.abs(c - 4.5) <= 0.5 + r;
            case 3: return Math.abs(c - 4.5) + Math.abs(r - (rows - 1) / 2.0) * 1.6 <= 5.0;
            case 4: return c % 3 != 2;
            case 5: return r == 0 || r == rows - 1 || c == 0 || c == 9 || (r % 2 == 0 && c % 3 == 0);
            case 6: return (c + (r % 2) * 2) % 4 != 3;
            default: return r % 2 == 0 || c == 0 || c == 9 || c == 4 || c == 5;
        }
    }

    /** Mga gumagalaw na hadlang ng boss; dumadami at bumibilis habang bumababa ang HP ng boss. */
    static ArrayList<MovingObstacle> obstacles(int level, int phase) {
        ArrayList<MovingObstacle> list = new ArrayList<>();
        int realm = realmOf(level);
        int count = Math.min(4, 1 + phase + (realm >= 2 ? 1 : 0));
        double speed = 1.3 + 0.25 * realm + 0.5 * phase;
        if (realm == 0) speed *= 1.25; // mabilis ang hangin
        for (int i = 0; i < count; i++) {
            double x = 40 + (i * 210) % (Config.W - 180);
            list.add(new MovingObstacle(REALM_ELEMENT[realm], x, 392 + i * 58, speed * (1 + 0.1 * i), i % 2 == 0 ? 1 : -1));
        }
        return list;
    }

    private LevelManager() {}
}
