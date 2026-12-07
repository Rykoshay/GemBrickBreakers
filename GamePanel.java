import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import javax.swing.*;

/**
 * Ang puso ng laro: game loop, input (keyboard, mouse, touch), collision at game logic.
 * Ang lahat ng pagguhit ay nasa klaseng Ui; ang mga entity ay nasa Entities.java at Bricks.java.
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    // ===== estado ng laro =====
    GameState state = GameState.SPLASH;
    private GameState resumeState = GameState.PLAYING;
    final AccountManager accounts = new AccountManager("gembreakers_players.txt");
    final Random rnd = new Random();
    double time = 0;          // oras (segundo) para sa mga animation
    double fade = 1;          // pag-fade sa paglipat ng screen
    double shake = 0;         // yanig ng screen
    private long lastNano;
    private final javax.swing.Timer timer = new javax.swing.Timer(16, this);

    // ===== datos ng kasalukuyang laro =====
    int level = 1, score = 0, lives = 3;
    private int levelStartScore, levelStartLives, unsavedBricks;
    final boolean[] gems = new boolean[4];
    ArrayList<Brick> bricks = new ArrayList<>();
    final ArrayList<Ball> balls = new ArrayList<>();
    final ArrayList<PowerUp> powerUps = new ArrayList<>();
    final ArrayList<Particle> particles = new ArrayList<>();
    final ArrayList<FloatText> floaters = new ArrayList<>();
    ArrayList<MovingObstacle> obstacles = new ArrayList<>();
    final ArrayList<Toast> toasts = new ArrayList<>();
    Paddle paddle = new Paddle();
    BossBrick boss;
    private int bossPhase;
    private boolean bossHalfWarned, bossFirstHit;
    int shieldCharges;          // ilang beses pang masasalo ng panangga ang bola
    final ArrayList<Hazard> hazards = new ArrayList<>();
    private double hazardTimer;
    private int strikeCounter;
    double slowTimer;
    private double levelSpeed = 6, levelEndTimer = -1, dropCooldown;
    int combo, comboTier;
    double comboTimer;
    private boolean comboWarned;
    private final ArrayDeque<Brick> breakQueue = new ArrayDeque<>();
    private boolean processingBreaks;

    // ===== kuwento =====
    ArrayList<Card> cards = new ArrayList<>();
    int cardIndex, cardTheme = -1;
    double cardChars;
    private Runnable onCardsDone;

    // ===== input at UI =====
    private boolean left, right, mouseDriven;
    ArrayList<Button> buttons = new ArrayList<>();
    Button hover;
    private double viewScale = 1, viewOx, viewOy;
    final double[][] stars = new double[90][4];
    private final BufferedImage[] backgrounds = new BufferedImage[5];
    private double victoryTimer;
    String rewardText = "";   // gantimpalang ipinapakita sa Game Over
    boolean endless;          // True kapag Endless Mode ang nilalaro
    int wave = 1;             // bilang ng wave sa Endless Mode (sa Story Mode, kapareho ng level)
    boolean lbEndless;        // alin ang ipinapakita sa leaderboard
    int heroSel;              // napiling hero sa Choose Your Champion (hindi pa kinukumpirma)
    double mouseX = -1, mouseY = -1;   // huling posisyon ng mouse (content coordinates)
    // estadistika ng kasalukuyang quest (ipinapakita sa Game Over at Victory)
    int runBricks, maxCombo, livesLost;
    double runSeconds, dispScore;
    // banner (pagpasok sa kaharian, boss)
    String bannerTitle = "", bannerSub = "";
    Color bannerColor = Color.WHITE;
    double bannerLife, bannerMax = 1;
    final ArrayList<Slider> sliders = new ArrayList<>();
    private Slider dragSlider;

    void showBanner(String title, String sub, Color color, double seconds) {
        bannerTitle = title;
        bannerSub = sub;
        bannerColor = color;
        bannerLife = seconds;
        bannerMax = seconds;
    }

    // ===== ulap bago magbukas ang laro =====
    final ArrayList<Cloud> clouds = new ArrayList<>();
    boolean cloudsActive = true, cloudsOpening;
    double cloudProgress = 0;   // 0 = takip ng ulap ang screen, 1 = bukas na

    public GamePanel() {
        setFocusable(true);
        setBackground(new Color(8, 6, 20));
        setDoubleBuffered(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        for (double[] s : stars) {
            s[0] = rnd.nextDouble() * Config.W;
            s[1] = rnd.nextDouble() * Config.H;
            s[2] = 0.8 + rnd.nextDouble() * 2.0;
            s[3] = rnd.nextDouble() * 6.28;
        }
        Settings.load();
        Ui.serif(Font.PLAIN, 12); // ihanda ang font ng pamagat
        buildClouds();
        buildButtons();
    }

    /** Sinisimulan ang timer ng laro (javax.swing.Timer, tumatakbo sa Swing thread). */
    public void start() {
        lastNano = System.nanoTime();
        timer.start();
        MusicPlayer.refreshAsync(); // simulan ang background song
    }

    /** Gumagawa ng mga ulap: makapal na harapang layer at mas maliit na likurang layer. */
    private void buildClouds() {
        BufferedImage[] big = new BufferedImage[3], small = new BufferedImage[2];
        for (int i = 0; i < big.length; i++) big[i] = Ui.makeCloud(11L + i * 7, 640, 330);
        for (int i = 0; i < small.length; i++) small[i] = Ui.makeCloud(40L + i * 5, 420, 220);
        // ang x ay sinusukat mula -640 para masakop ang kahit gaano kalapad na screen (hanggang ~2560)
        for (int i = 0; i < 12; i++) { // likuran
            clouds.add(new Cloud(640 + rnd.nextDouble() * 2000 - 400, 40 + (i % 8) * 100 + rnd.nextInt(40), small[i % 2], false, rnd));
        }
        for (int row = 0; row < 8; row++) { // harapan: nagsasalitan ang posisyon para natatakpan pero kita pa ang hugis
            for (int k = 0; k < 9; k++) {
                double x = 640 - 400 + k * 330 + (row % 2 == 0 ? 0 : 150) + rnd.nextInt(50) - 25;
                clouds.add(new Cloud(x, 10 + row * 108 + rnd.nextInt(24), big[rnd.nextInt(3)], true, rnd));
            }
        }
    }

    /** Binubuksan ang ulap: pumupunta sa SPLASH -> LOGIN at humahawi ang mga ulap pakaliwa at pakanan. */
    void openClouds() {
        if (state != GameState.SPLASH) return;
        cloudsOpening = true;
        setState(GameState.LOGIN);
        fade = 0;
    }

    private int bgWidth = Config.W;

    /** Background ng kaharian; ginagawa sa lapad na kasya sa buong screen (nakukuwenta sa bawat 80 pixel para hindi paulit-ulit). */
    BufferedImage background(int theme) {
        int w = Math.max(Config.W, (int) Math.ceil(Ui.LW / 80.0) * 80);
        if (w != bgWidth) {
            java.util.Arrays.fill(backgrounds, null);
            bgWidth = w;
        }
        int i = theme + 1;
        if (backgrounds[i] == null) backgrounds[i] = Ui.makeBackground(theme, bgWidth);
        return backgrounds[i];
    }

    // =====================================================================
    //  GAME LOOP
    // =====================================================================

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double dt = (now - lastNano) / 16_666_667.0; // 1.0 = isang frame sa 60 FPS
        lastNano = now;
        if (dt > 3) dt = 3;
        if (dt < 0.2) dt = 0.2;
        time += dt / 60.0;
        for (double[] s : stars) {
            s[1] += s[2] * 0.12 * dt;
            if (s[1] > Config.H) { s[1] = 0; s[0] = rnd.nextDouble() * Config.W; }
        }
        if (fade > 0) fade = Math.max(0, fade - 0.045 * dt);
        for (Button b : buttons) { // makinis na hover at pindot ng mga button
            double target = (b == hover && b.enabled) ? 1 : 0;
            b.hoverAmt += (target - b.hoverAmt) * Math.min(1, 0.3 * dt);
            b.pressAmt = Math.max(0, b.pressAmt - 0.09 * dt);
        }
        if (cloudsOpening) {
            cloudProgress = Math.min(1, cloudProgress + 0.011 * dt);
            if (cloudProgress >= 1) { cloudsActive = false; cloudsOpening = false; }
        }
        switch (state) {
            case PLAYING:
            case BOSS_FIGHT:
                updateGame(dt);
                break;
            case STORY:
            case LEVEL_TRANSITION:
                if (cardIndex < cards.size()) {
                    cardChars = Math.min(cards.get(cardIndex).text.length(), cardChars + 1.5 * dt);
                }
                break;
            case VICTORY:
                victoryTimer -= dt;
                if (victoryTimer <= 0) {
                    Element[] es = Element.values();
                    burst(-Ui.OX + 60 + rnd.nextDouble() * (Ui.LW - 120), 80 + rnd.nextDouble() * 300, es[rnd.nextInt(4)].light, 30, 4.6);
                    victoryTimer = 25 + rnd.nextDouble() * 25;
                }
                break;
            default:
                break;
        }
        if (state != GameState.PAUSED) updateEffects(dt);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Ui.aa(g);
        int pw = getWidth(), ph = getHeight();
        // Ang playfield ay 640x800. Sa malapad na screen, pinapalaki ang lohikal na lapad (Ui.LW) at nasa gitna ang laro;
        // ang mga gilid ay pinupunan ng background at mga panel. Sa tall na bintana, naka-fit ang lapad.
        if (pw / (double) ph >= Config.W / (double) Config.H) {
            viewScale = ph / (double) Config.H;
            Ui.LW = Math.max(Config.W, pw / viewScale);
            viewOx = 0;
            viewOy = 0;
        } else {
            viewScale = pw / (double) Config.W;
            Ui.LW = Config.W;
            viewOx = 0;
            viewOy = (ph - Config.H * viewScale) / 2;
        }
        Ui.OX = (Ui.LW - Config.W) / 2;
        Cache.SC = viewScale;
        Cache.FRAME++;
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, pw, ph);
        if (viewOy > 1) { // napakataas na bintana: punuin ng malabong background ang itaas at ibaba
            double cover = ph / (double) Config.H;
            AffineTransform keep = g.getTransform();
            g.translate((pw - Config.W * cover) / 2, 0);
            g.scale(cover, cover);
            g.drawImage(background(backdropTheme()), 0, 0, null);
            g.setTransform(keep);
            g.setColor(new Color(4, 3, 14, 150));
            g.fillRect(0, 0, pw, ph);
        }
        g.translate(viewOx, viewOy);
        g.scale(viewScale, viewScale);
        g.setClip(0, 0, (int) Math.ceil(Ui.LW), Config.H);
        Ui.render(g, this);
        g.dispose();
    }

    /** Aling background ang gagamitin sa mga gilid ng screen ayon sa kasalukuyang eksena. */
    private int backdropTheme() {
        switch (state) {
            case PLAYING: case BOSS_FIGHT: case PAUSED: case GAME_OVER: return LevelManager.realmOf(level);
            case STORY: case LEVEL_TRANSITION: return cardTheme;
            case VICTORY: return 3;
            default: return -1;
        }
    }

    // =====================================================================
    //  FULLSCREEN (F11 o Alt+Enter, o sa Settings)
    // =====================================================================

    boolean fullscreen;
    private Rectangle windowedBounds;

    /** Pinapalitan ang laro sa pagitan ng fullscreen at bintana. Ang laro ay kusang nag-i-scale sa laki ng screen. */
    void toggleFullscreen() {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (!(w instanceof JFrame)) return;
        JFrame f = (JFrame) w;
        GraphicsDevice gd = f.getGraphicsConfiguration().getDevice();
        try {
            if (!fullscreen) {
                windowedBounds = f.getBounds();
                f.dispose();
                f.setUndecorated(true);
                if (gd.isFullScreenSupported()) {
                    gd.setFullScreenWindow(f);
                } else {
                    f.setBounds(gd.getDefaultConfiguration().getBounds());
                    f.setVisible(true);
                }
                fullscreen = true;
            } else {
                if (gd.getFullScreenWindow() == f) gd.setFullScreenWindow(null);
                f.dispose();
                f.setUndecorated(false);
                if (windowedBounds != null) f.setBounds(windowedBounds);
                f.setVisible(true);
                fullscreen = false;
            }
        } catch (Throwable ex) {
            System.out.println("Could not change screen mode: " + ex);
            f.setVisible(true);
        }
        requestFocusInWindow();
        if (state == GameState.SETTINGS) buildButtons();
    }

    private void updateEffects(double dt) {
        for (int i = particles.size() - 1; i >= 0; i--) if (!particles.get(i).update(dt)) particles.remove(i);
        for (int i = floaters.size() - 1; i >= 0; i--) if (!floaters.get(i).update(dt)) floaters.remove(i);
        for (int i = toasts.size() - 1; i >= 0; i--) {
            Toast t = toasts.get(i);
            t.life -= dt / 60.0;
            if (t.life <= 0) toasts.remove(i);
        }
        shake = Math.max(0, shake - 0.6 * dt);
        bannerLife = Math.max(0, bannerLife - dt / 60.0);
        dispScore += (score - dispScore) * Math.min(1, 0.16 * dt); // makinis na pagtaas ng puntos
        if (Math.abs(score - dispScore) < 1) dispScore = score;
    }

    // =====================================================================
    //  PAGBABAGO NG ESTADO AT PAGSISIMULA
    // =====================================================================

    void setState(GameState s) {
        boolean quick = (s == GameState.PAUSED && (state == GameState.PLAYING || state == GameState.BOSS_FIGHT))
                || (state == GameState.PAUSED && (s == GameState.PLAYING || s == GameState.BOSS_FIGHT));
        state = s;
        fade = quick ? 0 : 1;
        hover = null;
        buildButtons();
    }

    /** Bagong quest. Kapag level 1, ipinapakita muna ang buong prologue ng kuwento. */
    void startRun(int startLevel) {
        endless = false;
        wave = startLevel;
        rewardText = "";
        runBricks = 0;
        maxCombo = 0;
        livesLost = 0;
        runSeconds = 0;
        dispScore = 0;
        level = startLevel;
        score = 0;
        lives = Settings.startingLives();
        unsavedBricks = 0;
        for (int i = 0; i < 4; i++) gems[i] = i < LevelManager.realmOf(startLevel);
        accounts.recordGameStart();
        ArrayList<Card> list = new ArrayList<>();
        if (startLevel == 1) list.addAll(Story.prologue());
        list.addAll(Story.beforeLevel(startLevel));
        showCards(list, startLevel == 1 ? GameState.STORY : GameState.LEVEL_TRANSITION,
                startLevel == 1 ? -1 : LevelManager.realmOf(startLevel), this::beginLevel);
    }

    void showCards(ArrayList<Card> list, GameState st, int theme, Runnable done) {
        cards = list;
        cardIndex = 0;
        cardChars = 0;
        cardTheme = theme;
        onCardsDone = done;
        if (list.isEmpty()) { done.run(); return; }
        setState(st);
    }

    void advanceCard() {
        if (cardIndex >= cards.size()) return;
        Card c = cards.get(cardIndex);
        if (cardChars < c.text.length()) { cardChars = c.text.length(); return; } // ipakita muna ang buong teksto
        SoundManager.play("ui_page");
        cardIndex++;
        cardChars = 0;
        if (cardIndex >= cards.size()) finishCards();
    }

    void skipCards() {
        cardIndex = cards.size();
        finishCards();
    }

    private void finishCards() {
        Runnable r = onCardsDone;
        onCardsDone = null;
        if (r != null) r.run();
    }

    /** Inihahanda ang level: bricks, boss, bola, at lahat ng timer. */
    /** Endless Mode: walang katapusang wave. Umuulit ang 12 level pero palakas nang palakas ang bawat round. */
    void startEndless() {
        endless = true;
        wave = 1;
        level = 1;
        rewardText = "";
        runBricks = 0;
        maxCombo = 0;
        livesLost = 0;
        runSeconds = 0;
        dispScore = 0;
        score = 0;
        lives = Settings.startingLives();
        unsavedBricks = 0;
        java.util.Arrays.fill(gems, false);
        accounts.recordGameStart();
        beginLevel();
        showBanner("ENDLESS MODE", "Survive as many waves as you can", Ui.GOLD, 2.8);
    }

    /** Ilang beses nang umulit ang 12 level sa Endless Mode (0 sa Story Mode). */
    private int cycle() {
        return endless ? (wave - 1) / Config.TOTAL_LEVELS : 0;
    }

    void beginLevel() {
        bricks = LevelManager.build(level, cycle());
        boss = null;
        for (Brick b : bricks) if (b instanceof BossBrick) boss = (BossBrick) b;
        obstacles = boss != null ? LevelManager.obstacles(level, 0) : new ArrayList<>();
        bossPhase = 0;
        bossHalfWarned = false;
        bossFirstHit = false;
        levelSpeed = LevelManager.ballSpeed(level) * (1 + 0.04 * upg(0)) * (1 + Math.min(0.35, 0.05 * cycle()));
        paddle = new Paddle(heroSize(), heroSpeed(), Heroes.ELEM[hero()]); // ang paddle ay sa napiling karakter
        resetBalls();
        powerUps.clear();
        floaters.clear();
        particles.clear();
        toasts.clear();
        breakQueue.clear();
        processingBreaks = false;
        shieldCharges = Math.min(3, upg(2) + (hero() == 2 ? 1 : 0));   // Shield Barrier upgrade at ang champion na si Alena
        hazards.clear();
        hazardTimer = 4;
        strikeCounter = 0;
        slowTimer = 0;
        combo = 0;
        comboTier = 0;
        comboTimer = 0;
        dropCooldown = 0;
        levelEndTimer = -1;
        levelStartScore = score;
        levelStartLives = lives;
        setState(boss != null ? GameState.BOSS_FIGHT : GameState.PLAYING);
        if (boss != null) {
            toast(Msg.BOSS_AWAKE, boss.getElement().light);
            toast(Msg.BOSS_DODGE, Ui.GOLD);
            showBanner(boss.name.toUpperCase(), boss.title.toUpperCase() + " BLOCKS YOUR PATH", boss.getElement().light, 2.8);
            shake = 8;
        } else if ((level - 1) % 3 == 0) {
            Element re = LevelManager.REALM_ELEMENT[LevelManager.realmOf(level)];
            showBanner("ENTERING " + LevelManager.REALMS[LevelManager.realmOf(level)], "The Realm of " + re.label.charAt(0) + re.label.substring(1).toLowerCase(), re.main, 3.0);
        }
        if (endless && boss == null) {
            Element we = LevelManager.REALM_ELEMENT[LevelManager.realmOf(level)];
            String rn = LevelManager.REALMS[LevelManager.realmOf(level)];
            showBanner("WAVE " + wave, ((level - 1) % 3 == 0 ? "Entering " : "Realm of ") + rn.charAt(0) + rn.substring(1).toLowerCase(), we.main, 2.4);
        }
        if (boss == null && level == 1 && !endless) {
            toast(Msg.READY, Ui.GOLD);
        }
    }

    /** Antas ng isang magical upgrade ng kasalukuyang manlalaro. */
    private int upg(int i) {
        Account a = accounts.getCurrent();
        return a == null ? 0 : a.getUpgrade(i);
    }

    /** Napiling champion ng manlalaro (0 Amihan, 1 Pirena, 2 Alena, 3 Danaya). Ang paddle niya ang gamit. */
    private int hero() {
        Account a = accounts.getCurrent();
        return a == null || !a.ownsHero(a.getHero()) ? 0 : a.getHero();
    }

    /** Bilis ng paddle: Pirena (Fire Paddle) +15%, Amihan (kakayahan niya) +10%. */
    private double heroSpeed() {
        int h = hero();
        return h == 1 ? 1.15 : h == 0 ? 1.10 : 1.0;
    }

    /** Lapad ng paddle: Alena (Water Jewel Paddle) +20%, Danaya (kakayahan niya) +12%. */
    private double heroSize() {
        int h = hero();
        return h == 2 ? 1.2 : h == 3 ? 1.12 : 1.0;
    }

    private void resetBalls() {
        balls.clear();
        balls.add(new Ball(paddle.getCx(), paddle.getY() - Ball.RADIUS - 1));
    }

    void launchBall() {
        boolean any = false;
        for (Ball b : balls) {
            if (b.stuck) { b.launch(rnd.nextDouble() * 30 - 15); any = true; }
        }
        if (any) {
            toast(Msg.LAUNCH, Ui.GOLD);
            SoundManager.play("paddle");
        }
    }

    void pauseGame() {
        if (state == GameState.PLAYING || state == GameState.BOSS_FIGHT) {
            resumeState = state;
            left = right = false;
            setState(GameState.PAUSED);
        }
    }

    void resumeGame() {
        if (state == GameState.PAUSED) setState(resumeState);
    }

    void restartLevel() {
        score = levelStartScore;
        lives = Math.max(levelStartLives, 1);
        beginLevel();
    }

    /** Pagkatapos ng Game Over: ulitin ang parehong level na may buong buhay. */
    void riseAgain() {
        if (endless) { // sa Endless Mode, bagong takbo ang RETRY
            startEndless();
            return;
        }
        rewardText = "";
        score = levelStartScore;
        lives = Settings.startingLives();
        beginLevel();
    }

    void toMainMenu() {
        left = right = false;
        setState(GameState.MAIN_MENU);
    }

    // =====================================================================
    //  GAMEPLAY UPDATE
    // =====================================================================

    private void updateGame(double dt) {
        double sec = dt / 60.0;
        runSeconds += sec;
        int dir = (left ? -1 : 0) + (right ? 1 : 0);
        if (dir != 0) paddle.move(dir, dt);
        if (slowTimer > 0) slowTimer = Math.max(0, slowTimer - sec);
        if (dropCooldown > 0) dropCooldown -= sec;
        for (Brick b : bricks) b.update(dt);
        for (MovingObstacle o : obstacles) o.update(dt);
        if (paddle.stun > 0) paddle.stun = Math.max(0, paddle.stun - dt);
        updateHazards(dt, sec);
        moveBalls(dt);
        updatePowerUps(dt);
        // timer ng combo: nagre-reset kapag natagalan
        if (combo > 0) {
            comboTimer -= sec;
            if (!comboWarned && combo >= 3 && comboTimer < 1.2) {
                comboWarned = true;
                toast(Msg.COMBO_KEEP, new Color(255, 225, 120));
            }
            if (comboTimer <= 0) endCombo(true);
        }
        // yelo/hangin na buntot habang mabagal ang bola
        if (slowTimer > 0 && Settings.highEffects) {
            for (Ball b : balls) {
                if (!b.stuck && rnd.nextDouble() < 0.5) {
                    particles.add(new Particle(Particle.SPARK, b.x + rnd.nextGaussian() * 4, b.y + rnd.nextGaussian() * 4,
                            rnd.nextGaussian() * 0.4, rnd.nextGaussian() * 0.4, 22, 2.2, Element.ICE_WIND.light));
                }
            }
        }
        // pagtatapos ng level
        if (levelEndTimer >= 0) {
            levelEndTimer -= sec;
            if (levelEndTimer < 0) {
                levelEndTimer = -1;
                onLevelComplete();
            }
        } else if (boss == null) {
            boolean any = false;
            for (Brick b : bricks) if (b.isAlive()) { any = true; break; }
            if (!any) levelEndTimer = 0.9;
        }
    }

    /** Ang boss ay nagbabagsak ng madilim na orb; kapag tumama sa paddle, mabagal ito sandali (stun). */
    private void updateHazards(double dt, double sec) {
        if (boss != null && boss.isAlive() && levelEndTimer < 0) {
            boolean launched = false;
            for (Ball b : balls) if (!b.stuck) launched = true;
            if (launched) {
                hazardTimer -= sec;
                if (hazardTimer <= 0) {
                    hazardTimer = (3.4 - 0.8 * bossPhase) * (0.8 + 0.4 * rnd.nextDouble());
                    double hx = boss.x + 20 + rnd.nextDouble() * (boss.w - 40);
                    hazards.add(new Hazard(boss.getElement(), hx, boss.y + boss.h, 2.2 + 0.45 * bossPhase));
                    if (hazards.size() > 6) hazards.remove(0);
                }
            }
        } else {
            hazards.clear();
        }
        Rectangle2D.Double pr = paddle.bounds();
        for (int i = hazards.size() - 1; i >= 0; i--) {
            Hazard h = hazards.get(i);
            h.update(dt);
            if (h.bounds().intersects(pr)) {
                paddle.stun = 90;
                burst(h.x, h.y, h.element.light, 14, 3.5);
                toast("A dark orb stunned your paddle!", new Color(255, 190, 120));
                SoundManager.play("zap");
                hazards.remove(i);
            } else if (h.y > Config.H + 20) {
                hazards.remove(i);
            }
        }
    }

    private void moveBalls(double dt) {
        double speed = levelSpeed * (slowTimer > 0 ? Config.SLOW_FACTOR : 1.0);
        for (int i = balls.size() - 1; i >= 0; i--) {
            Ball b = balls.get(i);
            if (b.stuck) {
                b.x = paddle.getCx();
                b.y = paddle.getY() - Ball.RADIUS - 1;
                continue;
            }
            // hinahati sa maliliit na hakbang para hindi tumagos ang bola sa mga brick
            double dist = speed * dt;
            int steps = Math.max(1, (int) Math.ceil(dist / 4.0));
            double step = dist / steps;
            for (int s = 0; s < steps && !b.lost; s++) {
                b.x += b.dx * step;
                b.y += b.dy * step;
                collideWalls(b);
                collidePaddle(b);
                collideObstacles(b);
                collideBricks(b);
                checkBottom(b);
            }
            b.recordTrail();
            b.fixFlatAngle();
            if (b.lost) balls.remove(i);
        }
        // mawawalan lang ng buhay kapag wala nang natirang bola
        if (balls.isEmpty() && levelEndTimer < 0) loseLife();
    }

    private void collideWalls(Ball b) {
        double r = Ball.RADIUS, top = Config.HUD_HEIGHT + 4;
        boolean bounced = false;
        if (b.x - r < 0) { b.x = r; b.dx = Math.abs(b.dx); bounced = true; }
        if (b.x + r > Config.W) { b.x = Config.W - r; b.dx = -Math.abs(b.dx); bounced = true; }
        if (b.y - r < top) { b.y = top + r; b.dy = Math.abs(b.dy); bounced = true; }
        if (bounced) SoundManager.play("wall");
    }

    private void collidePaddle(Ball b) {
        Rectangle2D.Double pr = paddle.bounds();
        if (b.dy > 0 && b.y < pr.y + pr.height && overlaps(b, pr.x, pr.y, pr.width, pr.height)) {
            // ang anggulo ng talbog ay depende kung saang bahagi ng paddle tumama
            double rel = Math.max(-1, Math.min(1, (b.x - paddle.getCx()) / (paddle.getW() / 2)));
            double ang = Math.toRadians(rel * 62);
            b.dx = Math.sin(ang);
            b.dy = -Math.cos(ang);
            b.y = pr.y - Ball.RADIUS - 0.5;
            SoundManager.play("paddle");
        }
    }

    private void collideObstacles(Ball b) {
        for (MovingObstacle o : obstacles) {
            if (overlaps(b, o.x, o.y, o.w, o.h)) {
                reflectOffRect(b, o.x, o.y, o.w, o.h);
                SoundManager.play("clank");
            }
        }
    }

    /** Hinahanap ang pinakamalapit na brick na natamaan; isang tama lang kada hakbang para walang double score. */
    private void collideBricks(Ball b) {
        double r = Ball.RADIUS;
        Brick hit = null;
        double best = Double.MAX_VALUE;
        for (Brick br : bricks) {
            if (!br.isAlive()) continue;
            if (b.x + r < br.x || b.x - r > br.x + br.w || b.y + r < br.y || b.y - r > br.y + br.h) continue;
            double cx = Math.max(br.x, Math.min(b.x, br.x + br.w)), cy = Math.max(br.y, Math.min(b.y, br.y + br.h));
            double d = (b.x - cx) * (b.x - cx) + (b.y - cy) * (b.y - cy);
            if (d <= r * r && d < best) { best = d; hit = br; }
        }
        if (hit == null) return;
        reflectOffRect(b, hit.x, hit.y, hit.w, hit.h);
        hitBrick(hit);
    }

    private void checkBottom(Ball b) {
        double shieldY = Config.H - 36;
        if (b.dy > 0 && b.y + Ball.RADIUS >= shieldY) {
            if (levelEndTimer >= 0) {          // tapos na ang level: huwag nang mawalan ng bola
                b.dy = -Math.abs(b.dy);
                b.y = shieldY - Ball.RADIUS;
            } else if (shieldCharges > 0) {    // sinasalo ng Panangga ng Sang'gre; nababawasan ng isang charge
                shieldCharges--;
                b.dy = -Math.abs(b.dy);
                b.y = shieldY - Ball.RADIUS;
                ring(b.x, shieldY, Ui.GOLD, 70, 28);
                burst(b.x, shieldY, Ui.GOLD, 16, 3);
                toast(Msg.SHIELD[1], Ui.GOLD);
                toast(Msg.SHIELD[2], Ui.GOLD);
                SoundManager.play("shield");
            }
        }
        if (b.y - Ball.RADIUS > Config.H) b.lost = true;
    }

    private static boolean overlaps(Ball b, double rx, double ry, double rw, double rh) {
        double cx = Math.max(rx, Math.min(b.x, rx + rw)), cy = Math.max(ry, Math.min(b.y, ry + rh));
        double dx = b.x - cx, dy = b.y - cy;
        return dx * dx + dy * dy <= Ball.RADIUS * Ball.RADIUS;
    }

    /** Itinutulak palabas ang bola sa parihaba at ibinabalik ang direksyon (iniiwasan ang pagkaipit). */
    private static void reflectOffRect(Ball b, double rx, double ry, double rw, double rh) {
        double R = Ball.RADIUS;
        double cx = Math.max(rx, Math.min(b.x, rx + rw)), cy = Math.max(ry, Math.min(b.y, ry + rh));
        double nx = b.x - cx, ny = b.y - cy, d = Math.sqrt(nx * nx + ny * ny);
        if (d < 1e-6) { // nasa loob ang gitna ng bola: hanapin ang pinakamalapit na gilid
            double l = b.x - rx, rr = rx + rw - b.x, t = b.y - ry, bt = ry + rh - b.y;
            double m = Math.min(Math.min(l, rr), Math.min(t, bt));
            if (m == l) { nx = -1; ny = 0; b.x = rx - R; }
            else if (m == rr) { nx = 1; ny = 0; b.x = rx + rw + R; }
            else if (m == t) { nx = 0; ny = -1; b.y = ry - R; }
            else { nx = 0; ny = 1; b.y = ry + rh + R; }
        } else {
            nx /= d;
            ny /= d;
            b.x = cx + nx * R;
            b.y = cy + ny * R;
        }
        double dot = b.dx * nx + b.dy * ny;
        if (dot < 0) { b.dx -= 2 * dot * nx; b.dy -= 2 * dot * ny; }
        b.normalize();
    }

    // =====================================================================
    //  BRICKS, COMBO AT PUNTOS
    // =====================================================================

    private void hitBrick(Brick br) {
        if (br instanceof BossBrick) {
            BossBrick bb = (BossBrick) br;
            if (!bb.canBeHit()) return;       // may cooldown para hindi ma-double hit
            bb.startCooldown();
            boolean dead = bb.damage(1);
            bossStrike(bb);
            if (dead) bb.onDestroyed(this); else bb.onDamaged(this);
            return;
        }
        int dmg = (hero() == 3 && br instanceof EarthBrick) ? 2 : 1; // Earth Paddle ni Danaya: Heavy Force
        if (br.damage(dmg)) breakBrick(br); else br.onDamaged(this);
    }

    /**
     * Sinisira ang brick at lahat ng chain reaction nito gamit ang queue (walang recursion),
     * kaya hindi nagkakaroon ng infinite loop at isang beses lang binibilang ang bawat brick.
     */
    private void breakBrick(Brick first) {
        breakQueue.add(first);
        if (processingBreaks) return;
        processingBreaks = true;
        try {
            while (!breakQueue.isEmpty()) {
                Brick b = breakQueue.poll();
                creditBrick(b);
                b.onDestroyed(this);
            }
        } finally {
            processingBreaks = false;
        }
    }

    /** Tinatamaan ng chain reaction ang katabing brick. Ibinabalik ang true kung nasira. */
    private boolean chainDamage(Brick v) {
        if (!v.isAlive() || v instanceof BossBrick) return false;
        boolean dead = v.damage(1);
        if (dead) breakQueue.add(v);
        else if (v instanceof EarthBrick) earthHit((EarthBrick) v, true);
        return dead;
    }

    /** Puntos at combo para sa nasirang brick, kasama ang tsansa ng power-up drop. */
    private void creditBrick(Brick b) {
        combo++;
        runBricks++;
        maxCombo = Math.max(maxCombo, combo);
        comboTimer = Config.COMBO_TIMEOUT;
        comboWarned = false;
        int m = multiplier();
        int tier = m - 1;
        if (tier > comboTier) {
            comboTier = tier;
            toast(Msg.COMBO[Math.min(tier, Msg.COMBO.length) - 1], new Color(255, 190, 255));
            SoundManager.play("combo");
        }
        int pts = (int) Math.round(b.getPoints() * m * (1 + 0.05 * upg(0)));
        score += pts;
        unsavedBricks++;
        floatText("+" + pts, b.centerX(), b.centerY(), b.getElement().light, 13);
        burst(b.centerX(), b.centerY(), b.getElement().light, 10, 3.2);
        maybeDropPowerUp(b);
        strikeCounter++;
        int strikeLevel = upg(3);
        if (strikeLevel > 0 && strikeCounter % Upgrades.strikeEvery(strikeLevel) == 0) elementalStrike();
    }

    /** Elemental Strike upgrade: kidlat na sumisira ng isa pang random na brick. */
    private void elementalStrike() {
        ArrayList<Brick> candidates = new ArrayList<>();
        for (Brick o : bricks) if (o.isAlive() && !(o instanceof BossBrick)) candidates.add(o);
        if (candidates.isEmpty()) return;
        Brick target = candidates.get(rnd.nextInt(candidates.size()));
        for (double y = Config.HUD_HEIGHT; y < target.centerY(); y += 12) {
            particles.add(new Particle(Particle.SPARK, target.centerX() + rnd.nextGaussian() * 5, y, rnd.nextGaussian() * 0.5, 0, 16, 2.4, new Color(255, 250, 170)));
        }
        ring(target.centerX(), target.centerY(), new Color(255, 250, 170), 55, 22);
        SoundManager.play("strike");
        toast("Elemental Strike! Lightning shatters a brick!", new Color(255, 240, 150));
        chainDamage(target);
    }

    int multiplier() {
        int m = 1;
        for (int step : Config.COMBO_STEPS) if (combo >= step) m++;
        return m;
    }

    private void endCombo(boolean showMessage) {
        if (combo >= Config.COMBO_STEPS[0] && showMessage) toast(Msg.COMBO_END, new Color(200, 200, 230));
        combo = 0;
        comboTier = 0;
        comboTimer = 0;
    }

    private void maybeDropPowerUp(Brick b) {
        if (dropCooldown > 0 || powerUps.size() >= Config.MAX_FALLING_POWERUPS || rnd.nextDouble() >= Config.DROP_CHANCE) return;
        boolean canMulti = balls.size() <= Config.MAX_BALLS - 2;
        boolean canShield = shieldCharges < 3;
        PowerType type;
        if (canMulti && canShield) type = rnd.nextDouble() < 0.5 + 0.1 * upg(1) ? PowerType.MULTI_BALL : PowerType.SHIELD; // Triple Sphere upgrade
        else if (canMulti) type = PowerType.MULTI_BALL;
        else if (canShield) type = PowerType.SHIELD;
        else return;
        powerUps.add(new PowerUp(type, b.centerX(), b.centerY()));
        dropCooldown = Config.DROP_COOLDOWN;
    }

    // =====================================================================
    //  EPEKTO NG MGA ELEMENTO (tinatawag ng mga brick)
    // =====================================================================

    /**
     * Fire: kapag nasira, nasusunog ang ISANG katabing brick lang (random: kaliwa, kanan, taas o baba).
     * Kung Fire brick ang nasunog, puwedeng magpatuloy ang apoy nang isang tile kada brick.
     */
    void fireExplosion(FireBrick f) {
        SoundManager.play("fire");
        shake = Math.max(shake, 3);
        ring(f.centerX(), f.centerY(), Element.FIRE.main, 45, 22);
        embers(f.centerX(), f.centerY(), 8);
        // hanapin ang mga buhay na katabi (hindi dayagonal): kaliwa, kanan, taas, baba
        ArrayList<Brick> neighbors = new ArrayList<>();
        for (Brick o : bricks) {
            if (o == f || !o.isAlive() || o instanceof BossBrick) continue;
            if (Math.abs(o.row - f.row) + Math.abs(o.col - f.col) == 1) neighbors.add(o);
        }
        Collections.shuffle(neighbors, rnd);
        int broken = 0;
        boolean spread = false;
        int count = Math.min(Config.FIRE_SPREAD_TILES + (hero() == 1 ? 1 : 0), neighbors.size()); // si Pirena: dalawang tile
        for (int i = 0; i < count; i++) {
            Brick target = neighbors.get(i);
            fireBolt(f, target);
            boolean isFire = target instanceof FireBrick;
            if (chainDamage(target)) {
                broken++;
                if (isFire) spread = true;
            }
        }
        toast(spread ? Msg.FIRE[2] : broken > 0 ? Msg.FIRE[1] : Msg.FIRE[0], Element.FIRE.main);
    }

    /** Guhit ng apoy mula sa sirang Fire brick papunta sa nasunog na katabing brick. */
    private void fireBolt(Brick from, Brick to) {
        int n = Settings.highEffects ? 10 : 4;
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double px = from.centerX() + (to.centerX() - from.centerX()) * t;
            double py = from.centerY() + (to.centerY() - from.centerY()) * t;
            particles.add(new Particle(Particle.EMBER, px, py, rnd.nextGaussian() * 0.3, -0.3 - rnd.nextDouble() * 0.6, 26 + rnd.nextInt(10), 3.5,
                    i % 2 == 0 ? Element.FIRE.light : Element.FIRE.main));
        }
        ring(to.centerX(), to.centerY(), Element.FIRE.light, 40, 20);
    }

    /** Wind: bumabagal ang lahat ng Brilyante nang ilang segundo, tapos kusang babalik sa normal. */
    void windSlow(IceWindBrick b) {
        slowTimer = Config.SLOW_SECONDS + upg(5) + (hero() == 0 ? 1 : 0);   // Time Slow upgrade at ang champion na si Amihan
        SoundManager.play("wind");
        ring(b.centerX(), b.centerY(), Element.ICE_WIND.light, 60, 26);
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI * 2 / 14;
            particles.add(new Particle(Particle.SPARK, b.centerX(), b.centerY(), Math.cos(a) * 2.4, Math.sin(a) * 2.4 - 0.4, 34, 2.6, Element.ICE_WIND.light));
        }
        toast(Msg.pick(Msg.WIND), Element.ICE_WIND.main);
    }

    /** Water: bonus na puntos at tsansang masira ang mga katabing brick. */
    void waterSurge(WaterBrick w) {
        SoundManager.play("water");
        int bonus = Config.WATER_BONUS * multiplier();
        score += bonus;
        floatText("BONUS +" + bonus, w.centerX(), w.centerY() - 16, Element.WATER.light, 13);
        ring(w.centerX(), w.centerY(), Element.WATER.light, 80, 30);
        ring(w.centerX(), w.centerY(), Element.WATER.main, 50, 22);
        boolean chain = rnd.nextDouble() < Config.WATER_CHAIN_CHANCE + (hero() == 2 ? 0.2 : 0);
        int broken = 0;
        if (chain) {
            for (Brick o : bricks) {
                if (o == w || !o.isAlive() || o instanceof BossBrick) continue;
                if (Math.abs(o.row - w.row) <= 1 && Math.abs(o.col - w.col) <= 1 && chainDamage(o)) broken++;
            }
        }
        if (chain && broken > 0) toast(Msg.WATER[1], Element.WATER.main);
        else toast(rnd.nextBoolean() ? Msg.WATER[0] : Msg.WATER[2], Element.WATER.main);
    }

    /** Earth: ipinapakita ang natitirang HP at ang mensahe ayon sa lagay ng brick. */
    void earthHit(EarthBrick e, boolean fromChain) {
        floatText(e.getHp() + " HIT" + (e.getHp() == 1 ? "" : "S") + " LEFT", e.centerX(), e.centerY() - 14, Element.EARTH.light, 12);
        burst(e.centerX(), e.centerY(), Element.EARTH.main, 8, 2.4);
        SoundManager.play("stone");
        if (fromChain) toast(Msg.EARTH[0], Element.EARTH.main);
        else if (e.getHp() == 1) toast(Msg.EARTH[2], Element.EARTH.main);
        else toast(Msg.EARTH[1], Element.EARTH.main);
    }

    void earthShatter(EarthBrick e) {
        burst(e.centerX(), e.centerY(), Element.EARTH.dark, 14, 3.6);
        shake = Math.max(shake, 3);
        SoundManager.play("earth");
    }

    // =====================================================================
    //  BOSS
    // =====================================================================

    /** Karaniwang epekto sa bawat tama ng boss: puntos, kislap, at yanig. */
    private void bossStrike(BossBrick b) {
        score += Config.BOSS_HIT_POINTS;
        floatText("+" + Config.BOSS_HIT_POINTS, b.centerX(), b.y + b.h + 28, Color.WHITE, 15);
        burst(b.centerX(), b.y + b.h, b.getElement().light, 16, 4);
        shake = Math.max(shake, 5);
        SoundManager.play("bosshit");
    }

    /** Tinamaan ang boss pero buhay pa: tingnan ang phase at mga babala. */
    void bossHit(BossBrick b) {
        if (!bossFirstHit) {
            bossFirstHit = true;
            toast(Msg.BOSS_STRIKE, b.getElement().light);
        }
        int ph = b.computePhase();
        if (ph > bossPhase) { // lumalakas ang boss: mas maraming hadlang
            bossPhase = ph;
            obstacles = LevelManager.obstacles(level, ph);
            toast(Msg.BOSS_FIERCE, new Color(255, 120, 100));
            toast(Msg.BOSS_DODGE, Ui.GOLD);
        }
        if (!bossHalfWarned && b.healthRatio() <= 0.5) {
            bossHalfWarned = true;
            toast(Msg.BOSS_FADING, b.getElement().light);
        }
    }

    /** Natalo ang boss: malaking bonus, nawawala ang mga natirang brick, at magbubukas ang susunod na kaharian. */
    void bossDefeated(BossBrick b) {
        score += Config.BOSS_BONUS;
        gems[b.realm] = true;
        SoundManager.play("bossdie");
        shake = 14;
        floatText("GUARDIAN DEFEATED +" + Config.BOSS_BONUS, b.centerX(), b.centerY(), Ui.GOLD, 20);
        for (int i = 0; i < 4; i++) burst(b.x + rnd.nextDouble() * b.w, b.y + rnd.nextDouble() * b.h, b.getElement().light, 26, 5);
        ring(b.centerX(), b.centerY(), b.getElement().light, 200, 50);
        for (Brick o : bricks) {
            if (o != b && o.isAlive()) {
                o.kill();
                burst(o.centerX(), o.centerY(), o.getElement().light, 6, 2.5);
            }
        }
        obstacles.clear();
        hazards.clear();
        endCombo(false);
        toast(Msg.BOSS_DEFEAT[0], b.getElement().light);
        toast(Msg.BOSS_DEFEAT[1], Ui.GOLD);
        showBanner("GUARDIAN DEFEATED", "+" + String.format("%,d", Config.BOSS_BONUS) + " Magical Energy", Ui.GOLD, 2.8);
        levelEndTimer = 2.0;
    }

    // =====================================================================
    //  POWER-UPS
    // =====================================================================

    private void updatePowerUps(double dt) {
        Rectangle2D.Double pr = paddle.bounds();
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp u = powerUps.get(i);
            u.update(dt);
            if (u.bounds().intersects(pr)) {
                activate(u);
                powerUps.remove(i);
            } else if (u.y > Config.H + 30) {
                powerUps.remove(i); // hindi nasalo
            }
        }
    }

    private void activate(PowerUp u) {
        SoundManager.play(u.type == PowerType.MULTI_BALL ? "multi" : "shield");
        ring(u.x, u.y, u.color(), 60, 26);
        burst(u.x, u.y, u.color(), 14, 3);
        if (u.type == PowerType.MULTI_BALL) activateMultiBall();
        else {
            shieldCharges = Math.min(3, shieldCharges + 1);
            toast(Msg.SHIELD[0], Ui.GOLD);
        }
    }

    /** Multi-Ball: hinahati ang aktibong bola sa tatlo; bawat isa ay may sariling posisyon at direksyon. */
    private void activateMultiBall() {
        Ball src = null;
        for (Ball b : balls) if (!b.stuck) { src = b; break; }
        if (src == null && !balls.isEmpty()) {
            src = balls.get(0);
            src.launch(rnd.nextDouble() * 20 - 10);
        }
        if (src == null) return;
        // Wind & Air Paddle: Double Multi-ball (limang bola sa halip na tatlo)
        double[] angles = hero() == 0 ? new double[]{-0.5, 0.5, -0.95, 0.95} : new double[]{-0.5, 0.5};
        for (double ang : angles) {
            if (balls.size() >= Config.MAX_BALLS) break;
            Ball nb = new Ball(src.x, src.y);
            nb.stuck = false;
            nb.dx = src.dx * Math.cos(ang) - src.dy * Math.sin(ang);
            nb.dy = src.dx * Math.sin(ang) + src.dy * Math.cos(ang);
            nb.normalize();
            nb.fixFlatAngle();
            balls.add(nb);
        }
        toast(Msg.pick(Msg.MULTI), new Color(210, 130, 255));
    }

    // =====================================================================
    //  BUHAY, GAME OVER, PAGTATAPOS NG LEVEL
    // =====================================================================

    private void loseLife() {
        lives--;
        livesLost++;
        endCombo(true);
        shake = 10;
        SoundManager.play("lose");
        if (lives <= 0) {
            Account acc = accounts.getCurrent();
            int coins = (int) Math.round((score - levelStartScore) / 40.0 * (1 + 0.15 * upg(4)));
            if (acc != null) acc.addCoins(coins);
            rewardText = "Coins earned: +" + coins;
            if (endless) accounts.saveEndless(score, wave, unsavedBricks);
            else accounts.saveProgress(score, level, unsavedBricks);
            unsavedBricks = 0;
            SoundManager.play("over");
            setState(GameState.GAME_OVER);
            return;
        }
        toast(Msg.LOST, new Color(255, 120, 120));
        powerUps.clear();
        slowTimer = 0;
        resetBalls();
    }

    private void onLevelComplete() {
        // gantimpala: barya (may Gold Magnet bonus) at hiyas
        boolean bossLevel = LevelManager.isBoss(level);
        int coins = (int) Math.round(((score - levelStartScore) / 25.0 + 20 + (bossLevel ? 150 : 0)) * (1 + 0.15 * upg(4)));
        int gemsReward = endless ? (bossLevel ? 5 : 1) : (bossLevel ? 10 : 2);
        Account acc = accounts.getCurrent();
        if (acc != null) {
            acc.addCoins(coins);
            acc.addGems(gemsReward);
        }
        String reward = "Rewards: +" + coins + " coins, +" + gemsReward + " gems.";
        if (endless) { // Endless Mode: diretso sa susunod na wave, walang kuwento
            accounts.saveEndless(score, wave + 1, unsavedBricks);
            unsavedBricks = 0;
            String extra = "";
            if (wave % 4 == 0 && lives < 6) { // dagdag na buhay kada ika-4 na wave
                lives++;
                extra = " Extra life!";
            }
            wave++;
            level = (wave - 1) % Config.TOTAL_LEVELS + 1;
            beginLevel();
            toast(reward + extra, Ui.GOLD);
            SoundManager.play("power");
            return;
        }
        accounts.saveProgress(score, Math.min(Config.TOTAL_LEVELS, level + 1), unsavedBricks);
        unsavedBricks = 0;
        ArrayList<Card> list = Story.afterLevel(level, score, reward);
        if (level >= Config.TOTAL_LEVELS) {
            list.addAll(Story.epilogue());
            showCards(list, GameState.STORY, 3, this::enterVictory);
            return;
        }
        final int next = level + 1;
        list.addAll(Story.beforeLevel(next));
        showCards(list, GameState.LEVEL_TRANSITION, LevelManager.realmOf(next), () -> {
            level = next;
            beginLevel();
        });
    }

    private void enterVictory() {
        accounts.saveProgress(score, Config.TOTAL_LEVELS, 0);
        SoundManager.play("win");
        particles.clear();
        victoryTimer = 0;
        setState(GameState.VICTORY);
    }

    // =====================================================================
    //  EFFECTS AT MENSAHE
    // =====================================================================

    /** Nagdaragdag ng lumulutang na teksto pero may limitasyon para hindi magkalat sa screen. */
    private void floatText(String text, double x, double y, Color c, int size) {
        if (floaters.size() >= 7) floaters.remove(0);
        floaters.add(new FloatText(text, x, y, c, size));
    }

    void toast(String text, Color c) {
        for (Toast t : toasts) if (t.text.equals(text)) return;
        toasts.add(new Toast(text, c, 2.6));
        if (toasts.size() > 3) toasts.remove(0);
    }

    private void burst(double x, double y, Color c, int n, double speed) {
        int count = Settings.highEffects ? n : Math.max(2, n / 3);
        for (int i = 0; i < count; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, v = speed * (0.3 + rnd.nextDouble());
            particles.add(new Particle(Particle.SPARK, x, y, Math.cos(a) * v, Math.sin(a) * v, 26 + rnd.nextInt(18), 1.8 + rnd.nextDouble() * 2, c));
        }
    }

    private void ring(double x, double y, Color c, double radius, double life) {
        if (radius <= 0) return;
        Particle p = new Particle(Particle.RING, x, y, 0, 0, life, 0, c);
        p.maxRadius = radius;
        particles.add(p);
    }

    private void embers(double x, double y, int n) {
        int count = Settings.highEffects ? n : n / 3;
        Color[] cs = {Element.FIRE.main, Element.FIRE.light, new Color(255, 140, 40)};
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(Particle.EMBER, x + rnd.nextGaussian() * 10, y + rnd.nextGaussian() * 6,
                    rnd.nextGaussian() * 1.4, -0.6 - rnd.nextDouble() * 1.8, 34 + rnd.nextInt(24), 3 + rnd.nextDouble() * 3, cs[rnd.nextInt(3)]));
        }
    }

    // =====================================================================
    //  MGA PINDUTAN, FORM, SHOP AT UPGRADE
    // =====================================================================

    // ===== estado ng mga form (login, register, ...), shop, at upgrade =====
    final ArrayList<Field> fields = new ArrayList<>();
    int focus;
    String formTitle = "", formMessage = "";
    Color formColor = Color.WHITE;
    double formMessageY = 480;
    double[] formPanel = {120, 250, 400, 420};
    int upSel = 0;

    private static final Color BAD = new Color(255, 150, 140), GOOD = new Color(140, 255, 180);

    private Button btn(String label, double y, Runnable action) {
        return new Button(label, 170, y, 300, 46, Ui.GOLD, false, action);
    }

    private Button btn(String label, double y, double h, int style, Runnable action) {
        return new Button(label, 170, y, 300, h, Ui.GOLD, false, style, true, action);
    }

    private Button menuBtn(String label, double y, double h, int style, Runnable action) {
        return new Button(label, 180, y, 280, h, Ui.GOLD, false, style, true, action);
    }

    private Button hit(double x, double y, double w, double h, boolean enabled, Runnable action) {
        return new Button("", x, y, w, h, Ui.GOLD, true, 9, enabled, action);
    }

    private boolean isForm() {
        return state == GameState.LOGIN || state == GameState.REGISTER || state == GameState.EDIT_PROFILE || state == GameState.DELETE_ACCOUNT;
    }

    /** Inihahanda ang mga text box ng kasalukuyang form. */
    private void initForm() {
        fields.clear();
        focus = 0;
        formMessage = "";
        formColor = BAD;
        switch (state) {
            case LOGIN:
                formTitle = "PLAYER LOGIN";
                formPanel = new double[]{120, 250, 400, 420};
                fields.add(new Field("ENTER USERNAME", false, 12, 170, 330, 300, 40));
                fields.add(new Field("PASSWORD", true, 20, 170, 410, 300, 40));
                formMessageY = 476;
                break;
            case REGISTER:
                formTitle = "CREATE ACCOUNT";
                formPanel = new double[]{110, 160, 420, 540};
                fields.add(new Field("USERNAME (3-12 LETTERS, NUMBERS, _)", false, 12, 160, 270, 320, 38));
                fields.add(new Field("SANG'GRE NAME (SHOWN IN GAME)", false, 14, 160, 342, 320, 38));
                fields.add(new Field("PASSWORD (4-20 CHARACTERS)", true, 20, 160, 414, 320, 38));
                fields.add(new Field("CONFIRM PASSWORD", true, 20, 160, 486, 320, 38));
                formMessageY = 556;
                break;
            case EDIT_PROFILE: {
                formTitle = "EDIT PROFILE";
                formPanel = new double[]{110, 250, 420, 360};
                Field name = new Field("SANG'GRE NAME", false, 14, 160, 340, 320, 38);
                Account a = accounts.getCurrent();
                if (a != null) name.text.append(a.getDisplayName());
                fields.add(name);
                fields.add(new Field("NEW PASSWORD (LEAVE EMPTY TO KEEP)", true, 20, 160, 412, 320, 38));
                formMessageY = 478;
                break;
            }
            default:
                formTitle = "DELETE ACCOUNT";
                formPanel = new double[]{110, 260, 420, 340};
                fields.add(new Field("ENTER YOUR PASSWORD", true, 20, 160, 370, 320, 38));
                formMessageY = 440;
                formMessage = "This cannot be undone. Enter your password to delete your account.";
                formColor = new Color(255, 200, 130);
                break;
        }
    }

    private String val(int i) {
        return fields.get(i).text.toString();
    }

    private void formError(String msg) {
        formMessage = msg;
        formColor = BAD;
        SoundManager.play("ui_error");
    }

    private void submitForm() {
        String err;
        switch (state) {
            case LOGIN:
                err = accounts.login(val(0).trim(), val(1));
                if (err != null) formError(err); else setState(GameState.MAIN_MENU);
                break;
            case REGISTER:
                err = accounts.register(val(0).trim(), val(2), val(3), val(1).trim());
                if (err != null) {
                    formError(err);
                } else {
                    if (accounts.isGuest()) accounts.logout(); // umalis sa guest mode para makapag-login sa bagong account
                    setState(GameState.LOGIN);
                    formMessage = "Account created! Log in to start your quest.";
                    formColor = GOOD;
                    SoundManager.play("ui_buy");
                }
                break;
            case EDIT_PROFILE:
                err = accounts.update(val(0).trim(), val(1));
                if (err != null) formError(err); else setState(GameState.PROFILE);
                break;
            default:
                err = accounts.deleteCurrent(val(0));
                if (err != null) {
                    formError(err);
                } else {
                    setState(GameState.LOGIN);
                    formMessage = "Your account has been deleted.";
                    formColor = GOOD;
                }
                break;
        }
    }

    /** Bumabalik mula sa isang form (ESC o BACK). */
    private void formBack() {
        switch (state) {
            case REGISTER: setState(accounts.getCurrent() == null ? GameState.LOGIN : GameState.PROFILE); break;
            case EDIT_PROFILE:
            case DELETE_ACCOUNT: setState(GameState.PROFILE); break;
            default: break;
        }
    }

    private void pasteIntoField() {
        try {
            String clip = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            Field f = fields.get(focus);
            for (char ch : clip.toCharArray()) if (ch >= 32 && ch != 127 && f.text.length() < f.max) f.text.append(ch);
        } catch (Exception ignored) {
            // walang laman ang clipboard o hindi teksto
        }
    }

    void buildButtons() {
        buttons = new ArrayList<>();
        sliders.clear();
        dragSlider = null;
        if (isForm()) initForm();
        Account acc = accounts.getCurrent();
        switch (state) {
            case LOGIN:
                buttons.add(btn("LOGIN", 500, 44, 1, this::submitForm));
                buttons.add(btn("CREATE NEW ACCOUNT", 552, 38, 2, () -> setState(GameState.REGISTER)));
                buttons.add(btn("PLAY AS GUEST", 598, 38, 2, () -> { accounts.loginGuest(); setState(GameState.MAIN_MENU); }));
                break;
            case REGISTER:
                buttons.add(btn("CREATE ACCOUNT", 590, 44, 1, this::submitForm));
                buttons.add(btn("BACK", 642, 38, 2, this::formBack));
                break;
            case EDIT_PROFILE:
                buttons.add(btn("SAVE CHANGES", 500, 44, 1, this::submitForm));
                buttons.add(btn("BACK", 552, 38, 2, this::formBack));
                break;
            case DELETE_ACCOUNT:
                buttons.add(btn("DELETE FOREVER", 500, 44, 4, this::submitForm));
                buttons.add(btn("CANCEL", 552, 38, 2, this::formBack));
                break;
            case MAIN_MENU: {
                buttons.add(menuBtn("PLAY", 268, 48, 1, () -> setState(GameState.MODE_SELECT)));
                String[] labels = {"HEROES AND PADDLES", "UPGRADES", "LEADERBOARD", "PROFILE", "HOW TO PLAY", "SETTINGS", "EXIT"};
                Runnable[] acts = {() -> { heroSel = hero(); formMessage = ""; setState(GameState.HERO_SELECT); }, () -> setState(GameState.UPGRADES),
                        () -> setState(GameState.LEADERBOARD), () -> setState(GameState.PROFILE), () -> setState(GameState.HOW_TO_PLAY),
                        () -> setState(GameState.SETTINGS), () -> System.exit(0)};
                double y = 332;
                for (int i = 0; i < labels.length; i++) {
                    buttons.add(menuBtn(labels[i], y, 42, 2, acts[i]));
                    y += 54;
                }
                break;
            }
            case HOW_TO_PLAY:
                buttons.add(new Button("BACK", 230, 694, 180, 38, Ui.GOLD, true, 2, true, this::toMainMenu));
                break;
            case SETTINGS:
                sliders.add(new Slider("MUSIC VOLUME", 110, 240, 420, () -> Settings.musicVolume, v -> { Settings.musicVolume = v; Settings.music = v > 0.005; }));
                sliders.add(new Slider("SOUND EFFECTS VOLUME", 110, 320, 420, () -> Settings.sfxVolume, v -> { Settings.sfxVolume = v; Settings.sound = v > 0.005; }));
                buttons.add(new Button("DIFFICULTY: " + Settings.difficultyName(), 140, 372, 360, 50, Ui.GOLD, false,
                        () -> { Settings.difficulty = (Settings.difficulty + 1) % 3; Settings.save(); buildButtons(); }));
                buttons.add(new Button("EFFECTS: " + (Settings.highEffects ? "HIGH" : "LOW"), 140, 432, 360, 50, Ui.GOLD, false,
                        () -> { Settings.highEffects = !Settings.highEffects; Settings.save(); buildButtons(); }));
                buttons.add(new Button("SCREEN: " + (fullscreen ? "FULLSCREEN" : "WINDOWED"), 140, 492, 360, 50, Ui.GOLD, false, 1, true,
                        this::toggleFullscreen));
                buttons.add(new Button("BACK", 140, 566, 360, 50, Ui.GOLD, false, 2, true, this::toMainMenu));
                break;
            case PROFILE:
                if (accounts.isGuest()) { // bisita: puwede lang gumawa ng totoong account o umalis
                    buttons.add(btn("CREATE ACCOUNT", 470, 46, 1, () -> setState(GameState.REGISTER)));
                    buttons.add(btn("LEAVE GUEST MODE", 528, 46, 0, () -> { accounts.logout(); setState(GameState.LOGIN); }));
                    buttons.add(btn("BACK", 586, 46, 2, this::toMainMenu));
                } else {
                    buttons.add(btn("EDIT PROFILE", 440, 46, 1, () -> setState(GameState.EDIT_PROFILE)));
                    buttons.add(btn("DELETE ACCOUNT", 498, 46, 4, () -> setState(GameState.DELETE_ACCOUNT)));
                    buttons.add(btn("LOGOUT", 556, 46, 0, () -> { accounts.logout(); setState(GameState.LOGIN); }));
                    buttons.add(btn("BACK", 614, 46, 2, this::toMainMenu));
                }
                break;
            case LEADERBOARD:
                buttons.add(new Button("STORY", 190, 124, 120, 30, Ui.GOLD, true, lbEndless ? 2 : 1, true, () -> { lbEndless = false; buildButtons(); }));
                buttons.add(new Button("ENDLESS", 330, 124, 120, 30, Ui.GOLD, true, lbEndless ? 1 : 2, true, () -> { lbEndless = true; buildButtons(); }));
                buttons.add(new Button("BACK", 220, 722, 200, 40, Ui.GOLD, false, 2, true, this::toMainMenu));
                break;
            case HERO_SELECT: {
                boolean owned = acc != null && acc.ownsHero(heroSel), chosenNow = acc != null && acc.getHero() == heroSel;
                String label = !owned ? "UNLOCK - " + Heroes.COST[heroSel] + " GEMS" : chosenNow ? "SELECTED" : "SELECT";
                buttons.add(new Button(label, 200, 700, 240, 42, Ui.GOLD, false, owned ? 3 : 1, !(owned && chosenNow), this::confirmHero));
                buttons.add(new Button("BACK", -Ui.OX + 16, 752, 110, 34, Ui.GOLD, true, 2, true, this::toMainMenu));
                break;
            }
            case MODE_SELECT:
                buttons.add(hit(30, 180, 280, 500, true, () -> setState(GameState.WORLD_MAP)));   // Story Mode
                buttons.add(hit(340, 180, 280, 500, true, this::startEndless));                  // Endless Mode
                buttons.add(new Button("BACK", 220, 722, 200, 40, Ui.GOLD, false, 2, true, this::toMainMenu));
                break;
            case WORLD_MAP: {
                int best = acc == null ? 1 : acc.getBestLevel();
                for (int level = 1; level <= Config.TOTAL_LEVELS; level++) {
                    final int lv = level;
                    double[] c = Screens.chip(level);
                    buttons.add(hit(c[0] - c[2] - 4, c[1] - c[2] - 4, c[2] * 2 + 8, c[2] * 2 + 8, best >= level, () -> startRun(lv)));
                }
                buttons.add(new Button("BACK", 220, 722, 200, 40, Ui.GOLD, false, 2, true, () -> setState(GameState.MODE_SELECT)));
                break;
            }
            case UPGRADES: {
                for (int i = 0; i < Upgrades.COUNT; i++) {
                    final int idx = i;
                    double cx = Screens.UP_CENTER[i][0], cy = Screens.UP_CENTER[i][1] + 10;
                    buttons.add(hit(cx - 60, cy - 56, 120, 150, true, () -> { upSel = idx; formMessage = ""; buildButtons(); }));
                }
                int lv = acc == null ? 0 : acc.getUpgrade(upSel);
                boolean can = acc != null && lv < Upgrades.MAX[upSel] && acc.getCoins() >= Upgrades.cost(upSel, lv);
                buttons.add(new Button(lv >= Upgrades.MAX[upSel] ? "MAX LEVEL" : "UPGRADE", 408, 628, 180, 44, Ui.GOLD, false, 3, can, this::buyUpgrade));
                buttons.add(new Button("BACK", 220, 722, 200, 40, Ui.GOLD, false, 2, true, this::toMainMenu));
                break;
            }
            case STORY:
            case LEVEL_TRANSITION:
                buttons.add(new Button("SKIP", 506, 88, 90, 30, Ui.GOLD, true, 2, true, this::skipCards));
                buttons.add(new Button("NEXT", 472, 676, 128, 38, Ui.GOLD, false, 1, true, this::advanceCard));
                break;
            case PLAYING:
            case BOSS_FIGHT:
                buttons.add(new Button("II", 594, 6, 38, 38, Ui.GOLD, true, this::pauseGame));
                break;
            case PAUSED:
                buttons.add(btn("RESUME", 352, this::resumeGame));
                buttons.add(btn("RESTART LEVEL", 414, this::restartLevel));
                buttons.add(btn("MAIN MENU", 476, this::toMainMenu));
                break;
            case GAME_OVER:
                buttons.add(btn("RETRY", 548, 46, 1, this::riseAgain));
                buttons.add(endless ? btn("CHANGE MODE", 604, 42, 2, () -> setState(GameState.MODE_SELECT))
                        : btn("NEW QUEST", 604, 42, 2, () -> startRun(1)));
                buttons.add(btn("MAIN MENU", 654, 42, 2, this::toMainMenu));
                break;
            case VICTORY:
                buttons.add(btn("PLAY AGAIN", 668, 46, 1, () -> startRun(1)));
                buttons.add(btn("MAIN MENU", 722, 42, 2, this::toMainMenu));
                break;
            default:
                break;
        }
    }

    // ----- shop at upgrade -----

    /** I-unlock (kung kulang pa) at piliin ang karakter. Ang paddle niya ang awtomatikong gagamitin. */
    private void confirmHero() {
        Account a = accounts.getCurrent();
        if (a == null) return;
        String name = Scenes.pretty(Heroes.FULL[heroSel].split(" - ")[0]);
        String msg = "";
        if (!a.ownsHero(heroSel)) {
            int cost = Heroes.COST[heroSel];
            if (a.getGems() < cost) {
                formMessage = "Not enough gems. " + name + " costs " + cost + " gems.";
                formColor = BAD;
                SoundManager.play("ui_error");
                return;
            }
            a.addGems(-cost);
            a.own(heroSel);
            msg = name + " unlocked! ";
        }
        a.setHero(heroSel);
        accounts.saveCurrent();
        formMessage = msg + name + " is now your champion, and her paddle is equipped!";
        formColor = GOOD;
        SoundManager.play("ui_buy");
        buildButtons();
    }

    private void buyUpgrade() {
        Account a = accounts.getCurrent();
        if (a == null) return;
        int lv = a.getUpgrade(upSel);
        a.addCoins(-Upgrades.cost(upSel, lv));
        a.setUpgrade(upSel, lv + 1);
        accounts.saveCurrent();
        formMessage = Upgrades.NAMES[upSel] + " upgraded to level " + (lv + 1) + "!";
        formColor = GOOD;
        SoundManager.play("ui_buy");
        buildButtons();
    }

    // =====================================================================
    //  INPUT: KEYBOARD
    // =====================================================================

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_F11 || (e.getKeyCode() == KeyEvent.VK_ENTER && e.isAltDown())) {
            toggleFullscreen();
            return;
        }
        if (state == GameState.SPLASH) { // kahit anong key ay magbubukas ng ulap
            openClouds();
            return;
        }
        int k = e.getKeyCode();
        if (isForm()) { // nasa form: ang mga key ay para sa pag-type
            int n = fields.size();
            if (k == KeyEvent.VK_TAB || k == KeyEvent.VK_DOWN) {
                focus = (focus + (e.isShiftDown() && k == KeyEvent.VK_TAB ? n - 1 : 1)) % n;
                SoundManager.play("ui_tick");
            } else if (k == KeyEvent.VK_UP) {
                focus = (focus + n - 1) % n;
                SoundManager.play("ui_tick");
            } else if (k == KeyEvent.VK_ENTER) {
                if (focus < n - 1) { focus++; SoundManager.play("ui_tick"); } else submitForm();
            } else if (k == KeyEvent.VK_ESCAPE) {
                formBack();
            } else if (k == KeyEvent.VK_V && e.isControlDown()) {
                pasteIntoField();
            }
            return;
        }
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) { left = true; mouseDriven = false; }
        else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) { right = true; mouseDriven = false; }
        else if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER) onConfirm();
        else if (k == KeyEvent.VK_ESCAPE) onEscape();
        else if (k == KeyEvent.VK_R) {
            if (state == GameState.GAME_OVER) riseAgain();
            else if (state == GameState.PAUSED) restartLevel();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) left = false;
        else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) right = false;
    }

    /** Pag-type sa text box: titik, numero, simbolo, at backspace. */
    @Override
    public void keyTyped(KeyEvent e) {
        if (!isForm() || fields.isEmpty()) return;
        char c = e.getKeyChar();
        Field f = fields.get(focus);
        if (c == '\b') {
            if (f.text.length() > 0) f.text.deleteCharAt(f.text.length() - 1);
        } else if (c >= 32 && c != 127 && f.text.length() < f.max) {
            f.text.append(c);
            SoundManager.play("ui_tick");
        }
    }

    private void onConfirm() {
        switch (state) {
            case PLAYING:
            case BOSS_FIGHT: launchBall(); break;
            case PAUSED: resumeGame(); break;
            case STORY:
            case LEVEL_TRANSITION: advanceCard(); break;
            case GAME_OVER: riseAgain(); break;
            default: break;
        }
    }

    private void onEscape() {
        switch (state) {
            case PLAYING:
            case BOSS_FIGHT: pauseGame(); break;
            case PAUSED: resumeGame(); break;
            case STORY:
            case LEVEL_TRANSITION: skipCards(); break;
            case HOW_TO_PLAY:
            case SETTINGS:
            case PROFILE:
            case LEADERBOARD:
            case MODE_SELECT:
            case HERO_SELECT:
            case WORLD_MAP:
            case UPGRADES: toMainMenu(); break;
            default: break;
        }
    }

    // =====================================================================
    //  INPUT: MOUSE AT TOUCH (iko-convert muna sa lohikal na coordinates)
    // =====================================================================

    private double lx(MouseEvent e) { return (e.getX() - viewOx) / viewScale - Ui.OX; }

    private double ly(MouseEvent e) { return (e.getY() - viewOy) / viewScale; }

    @Override
    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        double x = lx(e), y = ly(e);
        for (Button b : new ArrayList<>(buttons)) {
            if (b.contains(x, y)) {
                if (!b.enabled) { // hindi pa magagamit ang pindutan
                    SoundManager.play("ui_error");
                    return;
                }
                SoundManager.play(b.label.equals("BACK") || b.label.equals("CANCEL") ? "ui_back" : "ui_click");
                b.pressAmt = 1;
                b.action.run();
                return;
            }
        }
        for (Slider s : sliders) { // simulan ang paghila ng slider
            if (s.contains(x, y)) {
                s.dragging = true;
                dragSlider = s;
                s.setFromX(x);
                return;
            }
        }
        if (state == GameState.HERO_SELECT) { // pindot sa isang hero
            int hi = Screens.heroAt(x, y);
            if (hi >= 0) {
                heroSel = hi;
                formMessage = "";
                SoundManager.play("ui_click");
                buildButtons();
                return;
            }
        }
        if (isForm()) { // pindot sa text box
            for (int i = 0; i < fields.size(); i++) {
                if (fields.get(i).contains(x, y)) {
                    focus = i;
                    SoundManager.play("ui_tick");
                    return;
                }
            }
        }
        switch (state) {
            case SPLASH:
                openClouds();
                break;
            case PLAYING:
            case BOSS_FIGHT:
                mouseDriven = true;
                paddle.setCenterX(x);
                launchBall();
                break;
            case STORY:
            case LEVEL_TRANSITION:
                advanceCard();
                break;
            default:
                break;
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        double x = lx(e), y = ly(e);
        mouseX = x;
        mouseY = y;
        Button before = hover;
        hover = null;
        for (Button b : buttons) if (b.contains(x, y)) hover = b;
        if (hover != null && hover != before && hover.enabled && hover.style != 9) SoundManager.play("ui_tick"); // tunog sa paglapit ng cursor
        if ((state == GameState.PLAYING || state == GameState.BOSS_FIGHT) && hover == null) {
            mouseDriven = true;
            paddle.setCenterX(x);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (dragSlider != null) {
            dragSlider.setFromX(lx(e));
            return;
        }
        if (state == GameState.PLAYING || state == GameState.BOSS_FIGHT) {
            mouseDriven = true;
            paddle.setCenterX(lx(e));
        }
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {
        if (dragSlider != null) { // tapos ang paghila: i-save at magpatugtog ng halimbawa ng tunog
            dragSlider.dragging = false;
            dragSlider = null;
            Settings.save();
            SoundManager.play("paddle");
        }
    }
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
