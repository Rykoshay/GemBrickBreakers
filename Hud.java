import java.awt.*;
import java.awt.geom.*;
import java.util.Random;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/** Slider para sa volume at iba pang setting (hinihila gamit ang mouse o daliri). */
final class Slider {
    final String label;
    final double x, y, w;
    final DoubleSupplier get;
    final DoubleConsumer set;
    boolean dragging;

    Slider(String label, double x, double y, double w, DoubleSupplier get, DoubleConsumer set) {
        this.label = label;
        this.x = x;
        this.y = y;
        this.w = w;
        this.get = get;
        this.set = set;
    }

    boolean contains(double px, double py) {
        return px >= x - 12 && px <= x + w + 12 && py >= y - 22 && py <= y + 24;
    }

    void setFromX(double px) {
        set.accept(Math.max(0, Math.min(1, (px - x) / w)));
    }
}

/**
 * Mga bahagi ng interface habang naglalaro at sa mga overlay: HUD, side panel sa malapad na screen,
 * ambient effect ng bawat kaharian, banner, settings, pause, game over, at victory.
 */
final class Hud {
    private static final int N = 80;
    private static final double[] AX = new double[N], AY = new double[N], AS = new double[N], AP = new double[N];

    static {
        Random r = new Random(99);
        for (int i = 0; i < N; i++) {
            AX[i] = r.nextDouble();
            AY[i] = r.nextDouble();
            AS[i] = r.nextDouble();
            AP[i] = r.nextDouble() * Math.PI * 2;
        }
    }

    private Hud() {}

    private static double wrap(double v, double m) {
        return ((v % m) + m) % m;
    }

    static String time(double seconds) {
        int s = (int) seconds;
        return String.format("%d:%02d", s / 60, s % 60);
    }

    // ===================== ambient effect ng bawat kaharian =====================

    /**
     * Mga gumagalaw na epekto ng bawat kaharian: ulap at alikabok ng hangin (Lireo), alitaptap at dahon (Adamya),
     * baga at abo (Hatoria), buhangin at kislap ng ginto (Sapiro), at kislap ng mahika sa menu.
     */
    static void ambient(Graphics2D g, GamePanel p, int theme) {
        double t = p.time, lw = Ui.LW, ox = Ui.OX, h = Config.H;
        int n = Settings.highEffects ? 34 : 14;
        if (theme == 2) { // init mula sa lava
            int al = (int) (60 + 26 * Math.sin(t * 2));
            g.setPaint(new GradientPaint(0, (float) (h - 260), new Color(255, 90, 20, 0), 0, (float) h, new Color(255, 90, 20, al)));
            g.fillRect((int) -ox, (int) h - 260, (int) lw + 1, 260);
        } else if (theme == 3) { // alikabok ng buhangin
            int al = (int) (40 + 16 * Math.sin(t * 1.3));
            g.setPaint(new GradientPaint(0, (float) (h - 230), new Color(255, 220, 120, 0), 0, (float) h, new Color(255, 220, 120, al)));
            g.fillRect((int) -ox, (int) h - 230, (int) lw + 1, 230);
        }
        Object aaOld = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF); // maliliit na tuldok lang kaya hindi na kailangan
        for (int i = 0; i < n; i++) {
            double fx = AX[i] * lw - ox;
            switch (theme) {
                case 2: { // baga at abo
                    double y = h + 20 - wrap(AY[i] * (h + 40) + t * (28 + AS[i] * 52), h + 40);
                    double x = fx + Math.sin(t * 1.3 + AP[i]) * 14;
                    double sz = 1.6 + AS[i] * 2.6, a = 0.4 + 0.4 * Math.sin(t * 5 + AP[i]);
                    if (i % 4 == 0) { // abo
                        g.setColor(new Color(150, 130, 130, 120));
                        g.fillRect((int) x, (int) y, 2, 2);
                    } else {
                        g.setColor(new Color(255, 160, 50, (int) (50 * a)));
                        g.fillOval((int) (x - sz * 2.4), (int) (y - sz * 2.4), (int) (sz * 4.8), (int) (sz * 4.8));
                        g.setColor(new Color(255, 220, 120, (int) (230 * a)));
                        g.fillOval((int) (x - sz), (int) (y - sz), (int) (sz * 2), (int) (sz * 2));
                    }
                    break;
                }
                case 1: { // alitaptap at nalalagas na dahon
                    if (i % 3 == 0) {
                        double y = -20 + wrap(AY[i] * (h + 40) + t * (16 + AS[i] * 18), h + 40);
                        double x = fx + Math.sin(t * 0.9 + AP[i]) * 36;
                        g.setColor(i % 2 == 0 ? new Color(110, 230, 140, 210) : new Color(70, 190, 100, 210));
                        g.fillOval((int) x, (int) y, 6, 3);
                    } else {
                        double x = fx + Math.sin(t * 0.6 + AP[i]) * 24, y = AY[i] * h * 0.92 + Math.cos(t * 0.5 + AP[i] * 1.3) * 18;
                        double a = Math.max(0, Math.sin(t * 1.8 + AP[i] * 3)) * 0.9 + 0.1;
                        g.setColor(new Color(255, 245, 140, (int) (60 * a)));
                        g.fillOval((int) (x - 6), (int) (y - 6), 12, 12);
                        g.setColor(new Color(255, 255, 210, (int) (230 * a)));
                        g.fillRect((int) x - 1, (int) y - 1, 3, 3);
                    }
                    break;
                }
                case 0: { // alikabok at ulap ng hangin
                    double x = -ox + wrap(fx + ox + t * (8 + AS[i] * 18), lw + 120) - 60, y = AY[i] * h + Math.sin(t * 0.8 + AP[i]) * 10;
                    if (i % 7 == 0) {
                        g.setColor(new Color(255, 255, 255, 18));
                        g.fillOval((int) (x - 50), (int) (y - 8), 100, 16);
                    } else {
                        g.setColor(new Color(235, 250, 255, (int) (60 + 90 * AS[i])));
                        int sz = 1 + (int) (AS[i] * 2);
                        g.fillRect((int) x, (int) y, sz, sz);
                    }
                    break;
                }
                case 3: { // buhangin at kumikislap na ginto
                    double x = -ox + wrap(fx + ox + t * (36 + AS[i] * 70), lw + 120) - 60, y = h * 0.25 + AY[i] * h * 0.7 + Math.sin(t + AP[i]) * 8;
                    if (i % 5 == 0) {
                        double tw = Math.pow(Math.max(0, Math.sin(t * 2 + AP[i] * 4)), 3);
                        if (tw > 0.05) {
                            g.setColor(new Color(255, 236, 150, (int) (230 * tw)));
                            g.drawLine((int) x - 4, (int) y, (int) x + 4, (int) y);
                            g.drawLine((int) x, (int) y - 4, (int) x, (int) y + 4);
                        }
                    } else {
                        g.setColor(new Color(255, 225, 140, (int) (80 + 100 * AS[i])));
                        int sz = 1 + (int) (AS[i] * 2);
                        g.fillRect((int) x, (int) y, sz + 1, sz);
                    }
                    break;
                }
                default: { // gintong kislap sa menu
                    double x = fx, y = AY[i] * h * 0.9, a = Math.pow(Math.max(0, Math.sin(t * 1.4 + AP[i] * 4)), 3);
                    if (a < 0.05) break;
                    double sz = 2 + AS[i] * 4;
                    g.setColor(new Color(255, 235, 170, (int) (230 * a)));
                    g.drawLine((int) (x - sz), (int) y, (int) (x + sz), (int) y);
                    g.drawLine((int) x, (int) (y - sz), (int) x, (int) (y + sz));
                    break;
                }
            }
        }
        if (aaOld != null) g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aaOld);
    }

    // ===================== HUD =====================

    private static void chip(Graphics2D g, double x, double y, double w, Color c, String text, int icon, double t) {
        g.setColor(new Color(6, 4, 20, 220));
        g.fill(new RoundRectangle2D.Double(x, y, w, 20, 12, 12));
        g.setColor(Ui.alpha(c, 230));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(x, y, w, 20, 12, 12));
        double ix = x + 11, iy = y + 10;
        if (icon == 0) { // kalasag
            Path2D sh = new Path2D.Double();
            sh.moveTo(ix - 5, iy - 6); sh.lineTo(ix + 5, iy - 6); sh.lineTo(ix + 5, iy + 1); sh.quadTo(ix + 4, iy + 6, ix, iy + 8); sh.quadTo(ix - 4, iy + 6, ix - 5, iy + 1); sh.closePath();
            g.setColor(c);
            g.fill(sh);
        } else if (icon == 1) {
            Ui.icon(g, Element.ICE_WIND, ix, iy, 0.7, t);
        } else { // kidlat
            Path2D z = new Path2D.Double();
            z.moveTo(ix + 3, iy - 8); z.lineTo(ix - 4, iy + 1); z.lineTo(ix, iy + 1); z.lineTo(ix - 3, iy + 8); z.lineTo(ix + 5, iy - 2); z.lineTo(ix + 1, iy - 2); z.closePath();
            g.setColor(c);
            g.fill(z);
        }
        Ui.text(g, text, new Font("SansSerif", Font.BOLD, 11), Color.WHITE, x + 21, y + 14.5, 0);
    }

    /** Ang HUD sa itaas: kaharian, level, enerhiya, buhay, combo, at mga epektong aktibo. */
    static void hud(Graphics2D g, GamePanel p) {
        // ina-update ang HUD ~20 beses kada segundo (sapat para sa makinis na bilang) para gumaan ang bawat frame
        Cache.drawDynamic(g, "hud", -Ui.OX, 0, Ui.LW + 2, 96, 3, ig -> {
            ig.translate(Ui.OX, 0);
            hudBody(ig, p);
        });
    }

    private static void hudBody(Graphics2D g, GamePanel p) {
        int realm = LevelManager.realmOf(p.level);
        Element re = LevelManager.REALM_ELEMENT[realm];
        double t = p.time, ox = Ui.OX, lw = Ui.LW;
        g.setPaint(new GradientPaint(0, 0, new Color(28, 17, 58, 246), 0, Config.HUD_HEIGHT, new Color(8, 6, 24, 236)));
        g.fillRect((int) -ox, 0, (int) lw + 1, Config.HUD_HEIGHT);
        g.setColor(Ui.alpha(re.main, 235));
        g.fillRect((int) -ox, Config.HUD_HEIGHT - 2, (int) lw + 1, 2);
        g.setPaint(new GradientPaint(0, Config.HUD_HEIGHT - 2, Ui.alpha(re.main, 90), 0, Config.HUD_HEIGHT + 8, Ui.alpha(re.main, 0)));
        g.fillRect((int) -ox, Config.HUD_HEIGHT - 2, (int) lw + 1, 10);

        // kaliwa: sagisag ng kaharian, pangalan, level, at mga hiyas
        double ex = 38, ey = 40;
        g.setPaint(new RadialGradientPaint((float) ex, (float) ey, 34f, new float[]{0f, 1f}, new Color[]{Ui.alpha(re.main, 120), Ui.alpha(re.main, 0)}));
        g.fill(new Ellipse2D.Double(ex - 34, ey - 34, 68, 68));
        g.setPaint(new GradientPaint(0, (float) (ey - 24), new Color(70, 52, 120), 0, (float) (ey + 24), new Color(18, 10, 44)));
        g.fill(new Ellipse2D.Double(ex - 24, ey - 24, 48, 48));
        g.setColor(re.light);
        g.setStroke(new BasicStroke(2.4f));
        g.draw(new Ellipse2D.Double(ex - 24, ey - 24, 48, 48));
        Ui.icon(g, re, ex, ey, 1.5, t);
        String realmName = LevelManager.REALMS[realm].charAt(0) + LevelManager.REALMS[realm].substring(1).toLowerCase();
        Ui.text(g, realmName, Ui.serif(Font.BOLD, 19), Ui.GOLD, 72, 28, 0);
        Ui.text(g, (p.endless ? "WAVE " + p.wave : "LEVEL " + p.level + " / " + Config.TOTAL_LEVELS) + "  -  " + re.label, new Font("SansSerif", Font.BOLD, 11), Color.WHITE, 72, 45, 0);
        for (int i = 0; i < 4; i++) Ui.gem(g, 80 + i * 20, 66, 6, LevelManager.REALM_ELEMENT[i], p.gems[i]);
        // gitna: enerhiya (puntos)
        double cx = 300;
        Ui.text(g, "MAGICAL ENERGY", new Font("SansSerif", Font.BOLD, 10), Ui.alpha(Ui.GOLD, 220), cx, 18, 1);
        Ui.glowText(g, String.format("%,d", Math.round(p.dispScore)), Ui.serif(Font.BOLD, 30), Color.WHITE, cx, 50);
        if (p.combo >= 2) {
            int m = p.multiplier();
            Color c = m >= 4 ? new Color(255, 120, 255) : m == 3 ? new Color(255, 160, 70) : m == 2 ? new Color(255, 225, 100) : new Color(200, 235, 255);
            double frac = Math.max(0, Math.min(1, p.comboTimer / Config.COMBO_TIMEOUT));
            g.setColor(new Color(0, 0, 0, 170));
            g.fill(new RoundRectangle2D.Double(cx - 70, 59, 140, 18, 12, 12));
            g.setColor(Ui.alpha(c, 200));
            g.fill(new RoundRectangle2D.Double(cx - 70, 59, 140 * frac, 18, 12, 12));
            g.setColor(c);
            g.setStroke(new BasicStroke(1.4f));
            g.draw(new RoundRectangle2D.Double(cx - 70, 59, 140, 18, 12, 12));
            Ui.text(g, "COMBO x" + m + "   (" + p.combo + ")", new Font("SansSerif", Font.BOLD, 11), Color.WHITE, cx, 72, 1);
        } else {
            int left = 0;
            for (Brick b : p.bricks) if (b.isAlive()) left++;
            Ui.text(g, p.boss != null && p.boss.isAlive() ? "DEFEAT THE GUARDIAN" : "BRICKS LEFT: " + left, new Font("SansSerif", Font.BOLD, 11), new Color(190, 235, 255), cx, 72, 1);
        }
        // kanan: buhay, mga epekto, at buhay ng boss
        double rx = 424;
        Ui.text(g, "SANG'GRE LIVES", new Font("SansSerif", Font.BOLD, 10), Ui.alpha(Ui.GOLD, 220), rx, 18, 0);
        for (int i = 0; i < Math.min(p.lives, 6); i++) Ui.gem(g, rx + 8 + i * 17, 34, 6.5, Element.FIRE, true);
        if (p.lives > 6) Ui.text(g, "x" + p.lives, new Font("SansSerif", Font.BOLD, 11), Color.WHITE, rx + 8 + 6 * 17, 38, 0);
        double cxp = rx;
        if (p.shieldCharges > 0) { chip(g, cxp, 44, 54, new Color(120, 190, 255), "x" + p.shieldCharges, 0, t); cxp += 58; }
        if (p.slowTimer > 0) { chip(g, cxp, 44, 56, Element.ICE_WIND.main, String.format("%.1fs", p.slowTimer), 1, t); cxp += 60; }
        if (p.paddle.stun > 0) { chip(g, cxp, 44, 56, new Color(255, 220, 90), String.format("%.1fs", p.paddle.stun / 60.0), 2, t); cxp += 60; }
        if (p.boss != null && p.boss.isAlive()) {
            double ratio = p.boss.healthRatio(), bx = rx, by = 68, bw = 160, bh = 12;
            g.setColor(new Color(0, 0, 0, 190));
            g.fill(new RoundRectangle2D.Double(bx - 2, by - 2, bw + 4, bh + 4, 12, 12));
            g.setPaint(new GradientPaint((float) bx, (float) by, new Color(255, 130, 110), (float) bx, (float) (by + bh), new Color(150, 20, 20)));
            g.fill(new RoundRectangle2D.Double(bx, by, bw * ratio, bh, 10, 10));
            g.setColor(Ui.GOLD);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new RoundRectangle2D.Double(bx - 2, by - 2, bw + 4, bh + 4, 12, 12));
            Ui.text(g, p.boss.name.toUpperCase() + " " + (int) Math.ceil(ratio * 100) + "%", new Font("SansSerif", Font.BOLD, 10), Color.WHITE, bx + bw / 2, by + 10, 1);
        }
    }

    // ===================== side panel sa malapad na screen =====================

    private static void statLine(Graphics2D g, String label, String value, double x, double y, double w) {
        Ui.text(g, label, new Font("SansSerif", Font.PLAIN, 12), new Color(190, 200, 230), x, y, 0);
        Ui.text(g, value, new Font("SansSerif", Font.BOLD, 13), Color.WHITE, x + w, y, 2);
    }

    /** Sa malapad na monitor, ginagamit ang mga gilid para sa dagdag na impormasyon (hindi nakaharang sa laro). */
    static void sidePanels(Graphics2D g, GamePanel p) {
        double ox = Ui.OX;
        // pinadidilim ang labas ng playfield para ang laro ang manatiling sentro
        g.setColor(new Color(4, 3, 14, 130));
        g.fillRect((int) -ox, Config.HUD_HEIGHT, (int) ox, Config.H);
        g.fillRect(Config.W, Config.HUD_HEIGHT, (int) ox + 1, Config.H);
        if (ox < 130) return;
        double pw = Math.min(ox - 18, 250), ly = 110, lx = -pw - 12, rx = Config.W + 12;
        // naka-cache ang mga panel at nire-refresh lang paminsan-minsan (mabigat ang maraming teksto at gradient)
        Cache.drawDynamic(g, "sideL", lx - 12, ly - 12, pw + 24, 584, 15, ig -> {
            ig.translate(-(lx - 12), -(ly - 12));
            leftPanel(ig, p, lx, ly, pw);
        });
        Cache.drawDynamic(g, "sideR", rx - 12, ly - 12, pw + 24, 584, 6, ig -> {
            ig.translate(-(rx - 12), -(ly - 12));
            rightPanel(ig, p, rx, ly, pw);
        });
    }

    /** Kaliwang panel: kaharian, progreso, barya, paddle, at mga kontrol. */
    private static void leftPanel(Graphics2D g, GamePanel p, double lx, double ly, double pw) {
        int realm = LevelManager.realmOf(p.level);
        Element re = LevelManager.REALM_ELEMENT[realm];
        double t = p.time;
        Account a = p.accounts.getCurrent();
        Ui.panel(g, lx, ly, pw, 560, re.main);
        double mx = lx + pw / 2;
        g.setPaint(new RadialGradientPaint((float) mx, (float) (ly + 80), 70f, new float[]{0f, 1f}, new Color[]{Ui.alpha(re.main, 140), Ui.alpha(re.main, 0)}));
        g.fill(new Ellipse2D.Double(mx - 70, ly + 10, 140, 140));
        g.setPaint(new GradientPaint(0, (float) (ly + 40), new Color(70, 52, 120), 0, (float) (ly + 120), new Color(18, 10, 44)));
        g.fill(new Ellipse2D.Double(mx - 40, ly + 40, 80, 80));
        g.setColor(re.light);
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Double(mx - 40, ly + 40, 80, 80));
        Ui.icon(g, re, mx, ly + 80, 2.8, t);
        String rn = LevelManager.REALMS[realm];
        Ui.glowText(g, rn, Ui.serif(Font.BOLD, 28), Ui.GOLD, mx, ly + 175);
        Ui.text(g, "Realm of " + re.label.charAt(0) + re.label.substring(1).toLowerCase(), Ui.serif(Font.ITALIC, 14), Ui.INK, mx, ly + 196, 1);
        double bx = lx + 22, bw = pw - 44;
        Ui.text(g, "QUEST PROGRESS", new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), bx, ly + 232, 0);
        g.setColor(new Color(0, 0, 0, 160));
        g.fill(new RoundRectangle2D.Double(bx, ly + 240, bw, 12, 10, 10));
        g.setPaint(new GradientPaint((float) bx, 0, re.dark, (float) (bx + bw), 0, re.light));
        g.fill(new RoundRectangle2D.Double(bx, ly + 240, bw * (p.level - 1 + 0.5) / Config.TOTAL_LEVELS, 12, 10, 10));
        Ui.text(g, p.endless ? "Wave " + p.wave + "  (round " + ((p.wave - 1) / Config.TOTAL_LEVELS + 1) + ")" : "Level " + p.level + " of " + Config.TOTAL_LEVELS, new Font("SansSerif", Font.BOLD, 12), Color.WHITE, mx, ly + 272, 1);
        for (int i = 0; i < 4; i++) Ui.gem(g, mx - 54 + i * 36, ly + 304, 10, LevelManager.REALM_ELEMENT[i], p.gems[i]);
        if (a != null) {
            Screens.coin(g, bx + 10, ly + 350, 9);
            Ui.text(g, String.format("%,d", a.getCoins()), new Font("SansSerif", Font.BOLD, 14), new Color(255, 230, 140), bx + 26, ly + 355, 0);
            Screens.purpleGem(g, bx + bw / 2 + 12, ly + 350, 9);
            Ui.text(g, String.format("%,d", a.getGems()), new Font("SansSerif", Font.BOLD, 14), new Color(235, 190, 255), bx + bw / 2 + 28, ly + 355, 0);
            int eq = a.ownsHero(a.getHero()) ? a.getHero() : 0;
            Ui.text(g, "CHAMPION: " + Heroes.FULL[a.ownsHero(a.getHero()) ? a.getHero() : 0].split(" - ")[0], new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), bx, ly + 384, 0);
            Ui.text(g, "PADDLE", new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), bx, ly + 400, 0);
            Ui.text(g, Heroes.PADDLES[eq], new Font("SansSerif", Font.PLAIN, 13), Color.WHITE, bx, ly + 418, 0);
        }
        Ui.text(g, "CONTROLS", new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), bx, ly + 450, 0);
        String[] hints = {"A / D or arrows: move", "SPACE or click: release", "ESC: pause", "F11: fullscreen"};
        for (int i = 0; i < hints.length; i++) Ui.text(g, hints[i], new Font("SansSerif", Font.PLAIN, 12), new Color(215, 220, 240), bx, ly + 470 + i * 18, 0);
    }

    /** Kanang panel: mga aktibong epekto, combo, estadistika, at gabay sa power-up. */
    private static void rightPanel(Graphics2D g, GamePanel p, double rx, double ly, double pw) {
        int realm = LevelManager.realmOf(p.level);
        Element re = LevelManager.REALM_ELEMENT[realm];
        double t = p.time, bw = pw - 44;
        Ui.panel(g, rx, ly, pw, 560, re.main);
        double rmx = rx + pw / 2, rbx = rx + 22;
        Ui.glowText(g, "STATUS", Ui.serif(Font.BOLD, 24), Ui.GOLD, rmx, ly + 40);
        Ui.text(g, "ACTIVE EFFECTS", new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), rbx, ly + 74, 0);
        boolean any = false;
        double ey = ly + 98;
        if (p.shieldCharges > 0) { chip(g, rbx, ey, bw, new Color(120, 190, 255), "Shield barrier x" + p.shieldCharges, 0, t); ey += 28; any = true; }
        if (p.slowTimer > 0) { chip(g, rbx, ey, bw, Element.ICE_WIND.main, String.format("Time slow %.1fs", p.slowTimer), 1, t); ey += 28; any = true; }
        if (p.paddle.stun > 0) { chip(g, rbx, ey, bw, new Color(255, 220, 90), String.format("Stunned %.1fs", p.paddle.stun / 60.0), 2, t); ey += 28; any = true; }
        if (!any) Ui.text(g, "None right now", new Font("SansSerif", Font.ITALIC, 12), new Color(170, 180, 210), rbx, ey + 12, 0);
        Ui.text(g, "COMBO", new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), rbx, ly + 190, 0);
        int m = p.multiplier();
        Ui.glowText(g, "x" + m, Ui.serif(Font.BOLD, 46), m >= 4 ? new Color(255, 120, 255) : m == 3 ? new Color(255, 160, 70) : m == 2 ? new Color(255, 225, 100) : Color.WHITE, rmx, ly + 244);
        g.setColor(new Color(0, 0, 0, 160));
        g.fill(new RoundRectangle2D.Double(rbx, ly + 256, bw, 10, 10, 10));
        g.setColor(new Color(255, 225, 100));
        g.fill(new RoundRectangle2D.Double(rbx, ly + 256, bw * (p.combo > 0 ? Math.max(0, Math.min(1, p.comboTimer / Config.COMBO_TIMEOUT)) : 0), 10, 10, 10));
        Ui.text(g, "THIS RUN", new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), rbx, ly + 304, 0);
        statLine(g, "Bricks broken", String.format("%,d", p.runBricks), rbx, ly + 328, bw);
        statLine(g, "Best combo", String.valueOf(p.maxCombo), rbx, ly + 350, bw);
        statLine(g, "Time", time(p.runSeconds), rbx, ly + 372, bw);
        statLine(g, "Lives lost", String.valueOf(p.livesLost), rbx, ly + 394, bw);
        Ui.text(g, "POWER-UPS", new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), rbx, ly + 440, 0);
        new PowerUp(PowerType.MULTI_BALL, rbx + 14, ly + 470).draw(g, t);
        Ui.text(g, "Three Gems", new Font("SansSerif", Font.PLAIN, 12), Color.WHITE, rbx + 38, ly + 474, 0);
        new PowerUp(PowerType.SHIELD, rbx + 14, ly + 510).draw(g, t);
        Ui.text(g, "Sang'gre Shield", new Font("SansSerif", Font.PLAIN, 12), Color.WHITE, rbx + 38, ly + 514, 0);
    }

    // ===================== banner (pagpasok sa kaharian, boss) =====================

    static void banner(Graphics2D g, GamePanel p) {
        if (p.bannerLife <= 0) return;
        double f = 1 - p.bannerLife / p.bannerMax;                // 0 -> 1
        double fadeIn = Math.min(1, f / 0.12), fadeOut = Math.min(1, (1 - f) / 0.25);
        double a = Math.min(fadeIn, fadeOut);
        double pop = 0.7 + 0.3 * (1 - Math.pow(1 - Math.min(1, f / 0.2), 3));
        double cx = Config.W / 2.0, cy = 330;
        Color c = p.bannerColor;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.max(0, Math.min(1, a))));
        // singsing na lumalawak
        g.setColor(Ui.alpha(c, (int) (150 * (1 - f))));
        g.setStroke(new BasicStroke(6f));
        double r = f * 620;
        g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        // guhit na laso
        double bh = 112 * pop;
        g.setPaint(new GradientPaint(0, (float) (cy - bh / 2), new Color(8, 4, 24, 0), 0, (float) cy, new Color(8, 4, 24, 215), true));
        g.fill(new Rectangle2D.Double(-Ui.OX, cy - bh / 2, Ui.LW + 1, bh));
        g.setColor(Ui.alpha(c, 230));
        g.fill(new Rectangle2D.Double(-Ui.OX, cy - bh / 2, Ui.LW + 1, 2));
        g.fill(new Rectangle2D.Double(-Ui.OX, cy + bh / 2 - 2, Ui.LW + 1, 2));
        AffineTransform keep = g.getTransform();
        g.translate(cx, cy);
        g.scale(pop, pop);
        Ui.glowText(g, p.bannerTitle, Ui.serif(Font.BOLD, 40), Color.WHITE, 0, 6);
        Ui.text(g, p.bannerSub, Ui.serif(Font.ITALIC, 19), c, 0, 38, 1);
        g.setTransform(keep);
        g.setComposite(old);
    }

    // ===================== settings =====================

    static void slider(Graphics2D g, Slider s, double t) {
        double v = s.get.getAsDouble();
        Ui.text(g, s.label, Ui.serif(Font.BOLD, 17), Ui.GOLD, s.x, s.y - 12, 0);
        Ui.text(g, Math.round(v * 100) + "%", new Font("SansSerif", Font.BOLD, 14), Color.WHITE, s.x + s.w, s.y - 12, 2);
        g.setColor(new Color(0, 0, 0, 180));
        g.fill(new RoundRectangle2D.Double(s.x, s.y, s.w, 14, 14, 14));
        g.setPaint(new GradientPaint((float) s.x, 0, new Color(80, 150, 255), (float) (s.x + s.w), 0, new Color(150, 230, 255)));
        g.fill(new RoundRectangle2D.Double(s.x, s.y, Math.max(6, s.w * v), 14, 14, 14));
        g.setColor(Ui.alpha(Ui.GOLD, 180));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new RoundRectangle2D.Double(s.x, s.y, s.w, 14, 14, 14));
        double kx = s.x + s.w * v, ky = s.y + 7;
        if (s.dragging) {
            g.setColor(new Color(150, 230, 255, 110));
            g.fill(new Ellipse2D.Double(kx - 19, ky - 19, 38, 38));
        }
        g.setPaint(new GradientPaint((float) kx, (float) (ky - 12), new Color(255, 246, 190), (float) kx, (float) (ky + 12), new Color(200, 140, 40)));
        g.fill(new Ellipse2D.Double(kx - 12, ky - 12, 24, 24));
        g.setColor(new Color(110, 70, 10));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Double(kx - 12, ky - 12, 24, 24));
    }

    static void settings(Graphics2D g, GamePanel p) {
        Ui.backdrop(g, p, -1);
        Ui.panel(g, 70, 90, 500, 670, Ui.GOLD);
        Ui.glowText(g, "SETTINGS", Ui.serif(Font.BOLD, 38), Ui.GOLD, Config.W / 2.0, 150);
        for (Slider s : p.sliders) slider(g, s, p.time);
        Ui.buttons(g, p);
        Ui.paragraph(g, "Move the sliders to set the music and sound effect volume. Press F11 any time to switch fullscreen.",
                new Font("SansSerif", Font.PLAIN, 13), new Color(200, 190, 230), Config.W / 2.0, 640, 420, 19, 1);
        Ui.paragraph(g, AudioEngine.musicStatus, new Font("SansSerif", Font.BOLD, 12), new Color(150, 235, 190), Config.W / 2.0, 684, 420, 17, 1);
        Ui.text(g, "Music: \"Encantadia: Opening Theme Song\" by Jason Sumalinog", new Font("SansSerif", Font.ITALIC, 12), new Color(190, 180, 225), Config.W / 2.0, 730, 1);
    }

    // ===================== pause, game over, victory =====================

    /** Maliit na hanay ng estadistika (label sa kaliwa, halaga sa kanan). */
    private static double stats(Graphics2D g, GamePanel p, double x, double y, double w) {
        String[][] rows = {{"Magical Energy", String.format("%,d", p.score)}, {p.endless ? "Wave reached" : "Level reached", p.endless ? String.valueOf(p.wave) : p.level + " of " + Config.TOTAL_LEVELS},
                {"Bricks broken", String.format("%,d", p.runBricks)}, {"Best combo", String.valueOf(p.maxCombo)},
                {"Lives lost", String.valueOf(p.livesLost)}, {"Time played", time(p.runSeconds)}};
        for (int i = 0; i < rows.length; i++) {
            if (i % 2 == 0) {
                g.setColor(new Color(60, 70, 140, 50));
                g.fill(new RoundRectangle2D.Double(x - 8, y - 16 + i * 22, w + 16, 22, 8, 8));
            }
            Ui.text(g, rows[i][0], new Font("SansSerif", Font.PLAIN, 14), new Color(200, 210, 235), x, y + i * 22, 0);
            Ui.text(g, rows[i][1], new Font("SansSerif", Font.BOLD, 14), Ui.GOLD, x + w, y + i * 22, 2);
        }
        return y + rows.length * 22;
    }

    static void paused(Graphics2D g, GamePanel p) {
        int realm = LevelManager.realmOf(p.level);
        Element re = LevelManager.REALM_ELEMENT[realm];
        Ui.dim(g, 120, new Color(5, 3, 18)); // hindi ganap na natatakpan ang laro sa likod
        Ui.panel(g, 110, 190, 420, 430, re.main);
        double pulse = 0.5 + 0.5 * Math.sin(p.time * 3);
        g.setColor(Ui.alpha(re.main, (int) (50 + 40 * pulse)));
        g.fill(new Ellipse2D.Double(Config.W / 2.0 - 60, 205, 120, 50));
        Ui.glowText(g, "PAUSED", Ui.serif(Font.BOLD, 46), Ui.GOLD, Config.W / 2.0, 258);
        String rn = LevelManager.REALMS[realm];
        Ui.text(g, (p.endless ? "Endless - Wave " + p.wave : "Level " + p.level) + " - " + rn.charAt(0) + rn.substring(1).toLowerCase() + " (" + re.label.charAt(0) + re.label.substring(1).toLowerCase() + ")",
                new Font("SansSerif", Font.BOLD, 14), Ui.INK, Config.W / 2.0, 288, 1);
        for (int i = 0; i < 4; i++) Ui.gem(g, 262 + i * 40, 318, 9, LevelManager.REALM_ELEMENT[i], p.gems[i]);
        Ui.buttons(g, p);
        Ui.text(g, "Press ESC to resume", new Font("SansSerif", Font.PLAIN, 12), new Color(200, 205, 230), Config.W / 2.0, 598, 1);
    }

    private static void shatteredGem(Graphics2D g, double cx, double cy, double r, double t) {
        for (int i = 0; i < 7; i++) { // mga pira-piraso na bumabagsak
            double a = i * 0.9 + 0.3, d = r * 0.5 + (t * 12 + i * 9) % 30;
            double x = cx + Math.cos(a) * d * 0.9, y = cy + Math.sin(a) * d * 0.6 + (t * 8 + i * 5) % 18;
            Path2D sh = new Path2D.Double();
            sh.moveTo(x, y - 5); sh.lineTo(x + 4, y + 3); sh.lineTo(x - 4, y + 4); sh.closePath();
            g.setColor(new Color(240, 70, 80, (int) (220 - d * 3)));
            g.fill(sh);
        }
        Ui.gemC(g, cx - 7, cy, r, new Color(255, 190, 190), new Color(240, 40, 50), new Color(120, 8, 20));
        g.setColor(new Color(20, 6, 8));
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D crack = new Path2D.Double();
        crack.moveTo(cx - 4, cy - r); crack.lineTo(cx - 12, cy - r * 0.3); crack.lineTo(cx - 3, cy + r * 0.1); crack.lineTo(cx - 14, cy + r * 0.8);
        g.draw(crack);
    }

    static void gameOver(Graphics2D g, GamePanel p) {
        Ui.dim(g, 175, new Color(40, 0, 6));
        double pulse = 0.5 + 0.5 * Math.sin(p.time * 2);
        g.setPaint(new RadialGradientPaint(Config.W / 2f, 300f, 520f, new float[]{0.4f, 1f}, new Color[]{new Color(120, 0, 10, 0), new Color(120, 0, 10, (int) (90 + 50 * pulse))}));
        g.fillRect((int) -Ui.OX, 0, (int) Ui.LW + 1, Config.H);
        Ui.panel(g, 70, 70, 500, 690, new Color(255, 90, 70));
        shatteredGem(g, Config.W / 2.0, 150, 34, p.time);
        Ui.titleText(g, "GAME OVER", Ui.serif(Font.BOLD, 56), new Color(255, 200, 190), new Color(230, 60, 50), new Color(255, 80, 60), Config.W / 2.0, 250);
        Ui.paragraph(g, Msg.GAME_OVER, Ui.serif(Font.ITALIC, 18), Ui.INK, Config.W / 2.0, 288, 420, 25, 1);
        stats(g, p, 120, 372, 400);
        if (!p.rewardText.isEmpty()) Ui.text(g, p.rewardText, new Font("SansSerif", Font.BOLD, 14), new Color(255, 230, 150), Config.W / 2.0, 520, 1);
        Ui.buttons(g, p);
    }

    static void victory(Graphics2D g, GamePanel p) {
        Ui.backdrop(g, p, 3);
        // umiikot na sinag ng ginto
        AffineTransform keep = g.getTransform();
        g.translate(Config.W / 2.0, 330);
        g.rotate(p.time * 0.12);
        for (int i = 0; i < 14; i++) {
            Path2D ray = new Path2D.Double();
            ray.moveTo(0, 0); ray.lineTo(-30, -900); ray.lineTo(30, -900); ray.closePath();
            g.setColor(new Color(255, 210, 110, 22));
            g.fill(ray);
            g.rotate(Math.PI * 2 / 14);
        }
        g.setTransform(keep);
        for (Particle pt : p.particles) pt.draw(g);
        Ui.panel(g, 40, 50, 560, 730, Ui.GOLD);
        Ui.titleText(g, "VICTORY!", Ui.serif(Font.BOLD, 64), new Color(255, 250, 200), new Color(245, 160, 40), new Color(255, 200, 80), Config.W / 2.0, 140);
        for (int i = 0; i < 4; i++) {
            double pulse = 1 + 0.08 * Math.sin(p.time * 3 + i);
            Ui.gem(g, 222 + i * 65, 196, 15 * pulse, LevelManager.REALM_ELEMENT[i], true);
        }
        Ui.paragraph(g, Msg.VICTORY, Ui.serif(Font.ITALIC, 20), Ui.INK, Config.W / 2.0, 252, 460, 27, 1);
        double y = stats(g, p, 120, 346, 400);
        Ui.text(g, "ACHIEVEMENTS", Ui.serif(Font.BOLD, 17), Ui.GOLD, Config.W / 2.0, y + 30, 1);
        String[] names = {"Balance Restored", "Combo Master (x15)", "Untouched", "Brick Crusher (400+)", "Swift Quest (under 20 min)"};
        boolean[] earned = {true, p.maxCombo >= 15, p.livesLost == 0, p.runBricks >= 400, p.runSeconds <= 1200};
        for (int i = 0; i < names.length; i++) {
            double bx = 80 + (i % 2) * 245, by = y + 46 + (i / 2) * 36;
            g.setColor(earned[i] ? new Color(90, 60, 10, 230) : new Color(30, 30, 50, 200));
            g.fill(new RoundRectangle2D.Double(bx, by, 235, 28, 16, 16));
            g.setColor(earned[i] ? Ui.GOLD : new Color(100, 105, 130));
            g.setStroke(new BasicStroke(1.6f));
            g.draw(new RoundRectangle2D.Double(bx, by, 235, 28, 16, 16));
            if (earned[i]) Ui.gem(g, bx + 16, by + 13, 6, Element.EARTH, true); else Screens.lock(g, bx + 16, by + 15, 0.5);
            Ui.text(g, names[i], new Font("SansSerif", Font.BOLD, 12), earned[i] ? Color.WHITE : new Color(130, 135, 160), bx + 30, by + 19, 0);
        }
        Account a = p.accounts.getCurrent();
        if (a != null) Ui.text(g, "Your High Score: " + String.format("%,d", a.getHighScore()), new Font("SansSerif", Font.BOLD, 14), Ui.INK, Config.W / 2.0, y + 176, 1);
        Ui.buttons(g, p);
    }
}
