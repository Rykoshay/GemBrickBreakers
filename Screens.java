import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

/** Isang text box sa loob ng laro (para sa login, register, at iba pa). */
final class Field {
    final String label;
    final StringBuilder text = new StringBuilder();
    final boolean secret;
    final int max;
    final double x, y, w, h;

    Field(String label, boolean secret, int max, double x, double y, double w, double h) {
        this.label = label;
        this.secret = secret;
        this.max = max;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    boolean contains(double px, double py) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }
}

/** Mga screen na hango sa disenyo: main menu, login, high scores, mapa ng mga kaharian, shop, at upgrades. */
final class Screens {
    // mga posisyon ng mga kaharian sa mapa: Lireo, Adamya, Hatoria, Sapiro
    static final double[][] NODE = {{170, 270}, {470, 255}, {470, 560}, {170, 575}};
    static final double[][] UP_CENTER = {{130, 215}, {320, 215}, {510, 215}, {130, 365}, {320, 365}, {510, 365}};
    private static BufferedImage mapImage;

    private Screens() {}

    /** Posisyon ng bilog ng level sa mapa: {x, y, radius}. */
    static double[] chip(int level) {
        int realm = (level - 1) / 3, k = (level - 1) % 3;
        return new double[]{NODE[realm][0] - 46 + k * 46, NODE[realm][1] + 88, 18};
    }

    // ===================== maliliit na icon =====================

    static void coin(Graphics2D g, double cx, double cy, double r) {
        g.setPaint(new GradientPaint((float) cx, (float) (cy - r), new Color(255, 240, 150), (float) cx, (float) (cy + r), new Color(200, 130, 20)));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(new Color(120, 74, 8));
        g.setStroke(new BasicStroke((float) Math.max(1, r * 0.14)));
        g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.draw(new Ellipse2D.Double(cx - r * 0.62, cy - r * 0.62, r * 1.24, r * 1.24));
    }

    static void purpleGem(Graphics2D g, double cx, double cy, double r) {
        Path2D d = new Path2D.Double();
        d.moveTo(cx, cy - r); d.lineTo(cx + r * 0.85, cy - r * 0.15); d.lineTo(cx + r * 0.5, cy + r); d.lineTo(cx - r * 0.5, cy + r); d.lineTo(cx - r * 0.85, cy - r * 0.15);
        d.closePath();
        g.setPaint(new GradientPaint((float) cx, (float) (cy - r), new Color(240, 190, 255), (float) cx, (float) (cy + r), new Color(140, 50, 210)));
        g.fill(d);
        g.setColor(new Color(255, 255, 255, 200));
        g.setStroke(new BasicStroke(1f));
        g.draw(d);
        g.draw(new Line2D.Double(cx - r * 0.85, cy - r * 0.15, cx + r * 0.85, cy - r * 0.15));
    }

    static void lock(Graphics2D g, double cx, double cy, double s) {
        g.setColor(new Color(235, 200, 110));
        g.setStroke(new BasicStroke((float) (3 * s)));
        g.draw(new Arc2D.Double(cx - 7 * s, cy - 15 * s, 14 * s, 18 * s, 0, 180, Arc2D.OPEN));
        g.setPaint(new GradientPaint((float) cx, (float) (cy - 4 * s), new Color(255, 225, 130), (float) cx, (float) (cy + 12 * s), new Color(180, 120, 30)));
        g.fill(new RoundRectangle2D.Double(cx - 10 * s, cy - 3 * s, 20 * s, 16 * s, 5, 5));
        g.setColor(new Color(60, 30, 5));
        g.fill(new Ellipse2D.Double(cx - 2 * s, cy + 2 * s, 4 * s, 4 * s));
    }

    static void trophy(Graphics2D g, double cx, double cy, double s) {
        g.setColor(new Color(255, 215, 100));
        g.setStroke(new BasicStroke((float) (3.2 * s)));
        g.draw(new Arc2D.Double(cx - 24 * s, cy - 12 * s, 16 * s, 20 * s, 90, 180, Arc2D.OPEN));
        g.draw(new Arc2D.Double(cx + 8 * s, cy - 12 * s, 16 * s, 20 * s, -90, 180, Arc2D.OPEN));
        Path2D cup = new Path2D.Double();
        cup.moveTo(cx - 17 * s, cy - 18 * s); cup.lineTo(cx + 17 * s, cy - 18 * s);
        cup.curveTo(cx + 17 * s, cy + 10 * s, cx + 8 * s, cy + 16 * s, cx, cy + 16 * s);
        cup.curveTo(cx - 8 * s, cy + 16 * s, cx - 17 * s, cy + 10 * s, cx - 17 * s, cy - 18 * s);
        cup.closePath();
        g.setPaint(new GradientPaint((float) (cx - 17 * s), 0, new Color(255, 245, 170), (float) (cx + 17 * s), 0, new Color(205, 140, 30)));
        g.fill(cup);
        g.fill(new Rectangle2D.Double(cx - 4 * s, cy + 14 * s, 8 * s, 10 * s));
        g.fill(new RoundRectangle2D.Double(cx - 14 * s, cy + 23 * s, 28 * s, 7 * s, 4, 4));
        g.setColor(new Color(255, 255, 255, 130));
        g.fill(new Ellipse2D.Double(cx - 11 * s, cy - 14 * s, 5 * s, 18 * s));
    }

    /** Barya at hiyas ng kasalukuyang manlalaro, nakahanay sa kanan. */
    static void currency(Graphics2D g, GamePanel p, double rightX, double y) {
        Account a = p.accounts.getCurrent();
        if (a == null) return;
        Font f = new Font("SansSerif", Font.BOLD, 15);
        String gs = String.format("%,d", a.getGems()), cs = String.format("%,d", a.getCoins());
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        double w1 = fm.stringWidth(gs) + 40, w2 = fm.stringWidth(cs) + 40;
        double x2 = rightX - w1, x1 = x2 - 10 - w2;
        for (int i = 0; i < 2; i++) {
            double x = i == 0 ? x1 : x2, w = i == 0 ? w2 : w1;
            g.setColor(new Color(10, 8, 28, 220));
            g.fill(new RoundRectangle2D.Double(x, y - 14, w, 28, 16, 16));
            g.setColor(Ui.alpha(Ui.GOLD, 160));
            g.setStroke(new BasicStroke(1.6f));
            g.draw(new RoundRectangle2D.Double(x, y - 14, w, 28, 16, 16));
            if (i == 0) coin(g, x + 15, y, 9); else purpleGem(g, x + 15, y, 9);
            Ui.text(g, i == 0 ? cs : gs, f, i == 0 ? new Color(255, 230, 140) : new Color(235, 190, 255), x + 30, y + 5, 0);
        }
    }

    // ===================== main menu =====================

    /** Lumulutang na isla: naka-cache ang larawan, at ang pag-angat-baba lang ang gumagalaw. */
    private static void island(Graphics2D g, double cx, double cy, double w, double h, double t, long seed, boolean castle, double alpha) {
        double y = cy + Math.sin(t * 0.8 + seed) * 6;
        double bx = cx - w / 2 - 12, by = cy - 210, bw = w + 24, bh = 210 + h * 1.3 + 20;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) alpha));
        Cache.draw(g, "island" + seed + castle, bx, by + (y - cy), bw, bh, ig -> {
            ig.translate(-bx, -by);
            islandRaw(ig, cx, cy, w, h, seed, castle);
        });
        g.setComposite(old);
    }

    private static void islandRaw(Graphics2D g, double cx, double y, double w, double h, long seed, boolean castle) {
        Random r = new Random(seed);
        Composite old = g.getComposite();
        Path2D rock = new Path2D.Double();
        rock.moveTo(cx - w / 2, y);
        rock.lineTo(cx + w / 2, y);
        int n = 7;
        for (int i = 1; i < n; i++) {
            double px = cx + w / 2 - w * i / n, py = y + h * (1 - Math.abs(i - n / 2.0) / (n / 2.0) * 0.55) * (0.7 + 0.5 * r.nextDouble());
            rock.lineTo(px, py);
        }
        rock.closePath();
        g.setPaint(new GradientPaint(0, (float) y, new Color(110, 96, 130), 0, (float) (y + h), new Color(34, 26, 52)));
        g.fill(rock);
        Ellipse2D top = new Ellipse2D.Double(cx - w / 2, y - 14, w, 28);
        g.setPaint(new GradientPaint(0, (float) (y - 14), new Color(120, 200, 140), 0, (float) (y + 12), new Color(30, 110, 100)));
        g.fill(top);
        if (castle) {
            g.setColor(new Color(44, 30, 74));
            for (int i = 0; i < 5; i++) {
                double bx = cx - w * 0.22 + i * w * 0.11, bh = 40 + r.nextInt(46) + (i == 2 ? 36 : 0), bw = 14 + r.nextInt(6);
                g.fill(new Rectangle2D.Double(bx, y - 6 - bh, bw, bh));
                Path2D roof = new Path2D.Double();
                roof.moveTo(bx - 3, y - 6 - bh); roof.lineTo(bx + bw / 2, y - 6 - bh - bw * 1.5); roof.lineTo(bx + bw + 3, y - 6 - bh); roof.closePath();
                g.fill(roof);
                g.setColor(new Color(255, 215, 120, 200));
                g.fill(new Rectangle2D.Double(bx + bw / 2 - 1.5, y - 6 - bh + 10, 3, 6));
                g.setColor(new Color(44, 30, 74));
            }
        }
        g.setComposite(old);
    }

    /** Wings at hiyas, ang sagisag ng laro sa menu. */
    static void wingedGem(Graphics2D g, double cx, double cy, double s, double t) {
        AffineTransform old = g.getTransform();
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 5; i++) {
                AffineTransform at = new AffineTransform(old);
                at.rotate(Math.toRadians(side * (-8 - i * 15) + Math.sin(t * 2) * side * 1.5), cx, cy);
                g.setTransform(at);
                double len = (86 - i * 10) * s, th = (15 - i) * s;
                double x0 = side == 1 ? cx + 10 * s : cx - 10 * s - len;
                g.setPaint(new GradientPaint((float) x0, 0, new Color(40, 170, 160), (float) (x0 + len), 0, new Color(170, 255, 235)));
                g.fill(new Ellipse2D.Double(x0, cy - th / 2, len, th));
                g.setColor(new Color(220, 255, 245, 160));
                g.setStroke(new BasicStroke(1f));
                g.draw(new Ellipse2D.Double(x0, cy - th / 2, len, th));
            }
        }
        g.setTransform(old);
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) (40 * s), new float[]{0f, 1f}, new Color[]{new Color(255, 80, 90, 150), new Color(255, 80, 90, 0)}));
        g.fill(new Ellipse2D.Double(cx - 40 * s, cy - 40 * s, 80 * s, 80 * s));
        Path2D gem = new Path2D.Double();
        gem.moveTo(cx, cy - 22 * s); gem.lineTo(cx + 15 * s, cy); gem.lineTo(cx, cy + 26 * s); gem.lineTo(cx - 15 * s, cy); gem.closePath();
        g.setPaint(new GradientPaint((float) cx, (float) (cy - 22 * s), new Color(255, 180, 190), (float) cx, (float) (cy + 26 * s), new Color(190, 20, 50)));
        g.fill(gem);
        g.setColor(new Color(255, 230, 150));
        g.setStroke(new BasicStroke((float) (2 * s)));
        g.draw(gem);
    }

    private static void flourish(Graphics2D g, double cx, double y, double halfW) {
        g.setColor(Ui.alpha(Ui.GOLD, 190));
        g.setStroke(new BasicStroke(1.6f));
        for (int side = -1; side <= 1; side += 2) {
            Path2D p = new Path2D.Double();
            p.moveTo(cx + side * 14, y);
            p.curveTo(cx + side * halfW * 0.5, y - 8, cx + side * halfW * 0.7, y + 8, cx + side * halfW, y);
            g.draw(p);
            g.fill(new Ellipse2D.Double(cx + side * halfW - 3, y - 3, 6, 6));
        }
        Path2D d = new Path2D.Double();
        d.moveTo(cx, y - 6); d.lineTo(cx + 6, y); d.lineTo(cx, y + 6); d.lineTo(cx - 6, y); d.closePath();
        g.fill(d);
    }

    static void menu(Graphics2D g, GamePanel p) {
        Ui.backdrop(g, p, -1);
        double ox = Ui.OX;
        island(g, 100 - ox * 0.6, 330, 230, 120, p.time, 3, true, 0.95);
        island(g, 548 + ox * 0.6, 290, 190, 100, p.time, 5, true, 0.9);
        island(g, 330, 400, 120, 70, p.time, 9, false, 0.5);
        if (ox > 110) { // mas maraming isla sa malapad na screen
            island(g, -ox + 70, 560, 150, 80, p.time, 11, false, 0.65);
            island(g, Config.W + ox - 70, 520, 160, 86, p.time, 13, true, 0.7);
        }
        Hud.ambient(g, p, -1);
        Ui.gemTitle(g, Config.W / 2.0, 34, 0.86, p.time);
        Ui.text(g, "Restore the Elements. Awaken the Gems. Save the Kingdom.", Ui.serif(Font.ITALIC, 16), Ui.INK, Config.W / 2.0, 246, 1);
        Account a = p.accounts.getCurrent();
        if (a != null) {
            boolean guest = p.accounts.isGuest();
            Ui.text(g, guest ? "Guest Sang'gre (progress is not saved)" : "Sang'gre " + a.getDisplayName(), new Font("SansSerif", Font.BOLD, 13), Ui.GOLD, 16 - ox, 24, 0);
            Ui.text(g, "High Score: " + String.format("%,d", a.getHighScore()), new Font("SansSerif", Font.PLAIN, 13), Ui.INK, 16 - ox, 42, 0);
            currency(g, p, Config.W + ox - 14, 30);
        }
        Ui.buttons(g, p);
    }

    // ===================== mga form (login, register, ...) =====================

    private static void backMap(Graphics2D g, double dim) {
        drawMap(g);
        g.setColor(new Color(6, 12, 30, (int) (255 * dim)));
        g.fillRect((int) -Ui.OX, 0, (int) Ui.LW + 1, Config.H);
    }

    static void formScreen(Graphics2D g, GamePanel p) {
        backMap(g, p.state == GameState.LOGIN ? 0.55 : 0.7);
        if (p.state == GameState.LOGIN) {
            Ui.titleText(g, "Gem Breakers:", Ui.serif(Font.BOLD, 46), new Color(255, 245, 190), new Color(235, 140, 40), new Color(255, 190, 70), Config.W / 2.0, 100);
            Ui.glowText(g, "The Encantadia Quest", Ui.serif(Font.BOLD, 26), new Color(225, 205, 255), Config.W / 2.0, 138);
        }
        double[] r = p.formPanel;
        Ui.panel(g, r[0], r[1], r[2], r[3], new Color(70, 200, 255));
        // laso ng pamagat sa itaas ng panel
        double rw = 240, rx = r[0] + r[2] / 2 - rw / 2, ry = r[1] - 20;
        Path2D rib = new Path2D.Double();
        rib.moveTo(rx - 16, ry + 20); rib.lineTo(rx, ry); rib.lineTo(rx + rw, ry); rib.lineTo(rx + rw + 16, ry + 20); rib.lineTo(rx + rw, ry + 40); rib.lineTo(rx, ry + 40); rib.closePath();
        g.setPaint(new GradientPaint(0, (float) ry, new Color(36, 52, 110), 0, (float) (ry + 40), new Color(12, 18, 50)));
        g.fill(rib);
        g.setColor(new Color(120, 220, 255));
        g.setStroke(new BasicStroke(2f));
        g.draw(rib);
        Ui.text(g, p.formTitle, Ui.serif(Font.BOLD, 20), Color.WHITE, rx + rw / 2, ry + 27, 1);
        for (int i = 0; i < p.fields.size(); i++) {
            Field f = p.fields.get(i);
            boolean focus = i == p.focus;
            Ui.text(g, f.label, new Font("SansSerif", Font.BOLD, 12), new Color(190, 225, 255), f.x + 4, f.y - 7, 0);
            RoundRectangle2D box = new RoundRectangle2D.Double(f.x, f.y, f.w, f.h, 14, 14);
            if (focus) {
                g.setColor(new Color(90, 210, 255, 70));
                g.fill(new RoundRectangle2D.Double(f.x - 4, f.y - 4, f.w + 8, f.h + 8, 18, 18));
            }
            g.setPaint(new GradientPaint(0, (float) f.y, new Color(14, 22, 54), 0, (float) (f.y + f.h), new Color(8, 12, 34)));
            g.fill(box);
            g.setColor(focus ? new Color(120, 230, 255) : new Color(90, 130, 190));
            g.setStroke(new BasicStroke(focus ? 2.2f : 1.4f));
            g.draw(box);
            String shown = f.secret ? "*".repeat(f.text.length()) : f.text.toString();
            Font tf = new Font("SansSerif", Font.PLAIN, 17);
            g.setFont(tf);
            FontMetrics fm = g.getFontMetrics();
            while (shown.length() > 1 && fm.stringWidth(shown) > f.w - 28) shown = shown.substring(1); // ipakita ang dulo kapag mahaba
            Ui.text(g, shown, tf, Color.WHITE, f.x + 12, f.y + f.h / 2 + 6, 0);
            if (focus && (int) (p.time * 2.2) % 2 == 0) {
                g.setColor(new Color(150, 240, 255));
                g.fill(new Rectangle2D.Double(f.x + 13 + fm.stringWidth(shown), f.y + 9, 2, f.h - 18));
            }
        }
        if (!p.formMessage.isEmpty()) {
            Ui.paragraph(g, p.formMessage, new Font("SansSerif", Font.BOLD, 13), p.formColor, r[0] + r[2] / 2, p.formMessageY, r[2] - 50, 17, 1);
        }
        Ui.buttons(g, p);
        if (p.state == GameState.LOGIN) {
            Ui.text(g, "TAB switches fields, ENTER logs in", new Font("SansSerif", Font.PLAIN, 12), new Color(200, 215, 240), Config.W / 2.0, r[1] + r[3] + 28, 1);
        }
    }

    // ===================== leaderboard =====================

    static void leaderboard(Graphics2D g, GamePanel p) {
        Ui.backdrop(g, p, -1);
        boolean endless = p.lbEndless;
        Ui.panel(g, 24, 56, 592, 650, Ui.GOLD);
        trophy(g, 100, 100, 1.0);
        trophy(g, 540, 100, 1.0);
        Ui.glowText(g, "HIGH SCORES", Ui.serif(Font.BOLD, 38), Ui.GOLD, Config.W / 2.0, 112);
        double tx = 44, ty = 166, tw = 552;
        g.setColor(new Color(8, 14, 40, 235));
        g.fill(new RoundRectangle2D.Double(tx, ty, tw, 526, 16, 16));
        g.setColor(new Color(90, 210, 255, 200));
        g.setStroke(new BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(tx, ty, tw, 526, 16, 16));
        Font hf = new Font("SansSerif", Font.BOLD, 13);
        Color hc = new Color(190, 225, 255);
        Ui.text(g, "RANK", hf, hc, 62, ty + 26, 0);
        Ui.text(g, "NAME", hf, hc, 118, ty + 26, 0);
        Ui.text(g, "SCORE", hf, hc, 400, ty + 26, 2);
        Ui.text(g, endless ? "WAVE" : "LEVEL", hf, hc, 425, ty + 26, 0);
        Ui.text(g, endless ? "REALM" : "KINGDOM", hf, hc, 498, ty + 26, 0);
        g.setColor(new Color(90, 210, 255, 120));
        g.draw(new Line2D.Double(tx + 10, ty + 36, tx + tw - 10, ty + 36));
        ArrayList<Account> list = p.accounts.leaderboard(10, endless);
        Account me = p.accounts.getCurrent();
        Font rf = new Font("SansSerif", Font.BOLD, 15);
        Color[] medal = {new Color(255, 215, 90), new Color(215, 220, 235), new Color(205, 135, 70)};
        for (int i = 0; i < 10; i++) {
            double ry = ty + 42 + i * 47.5;
            if (i % 2 == 0) {
                g.setColor(new Color(40, 70, 130, 60));
                g.fill(new RoundRectangle2D.Double(tx + 8, ry, tw - 16, 40, 10, 10));
            }
            if (i < list.size()) {
                Account a = list.get(i);
                boolean mine = me != null && !p.accounts.isGuest() && a.getUsername().equals(me.getUsername());
                if (mine) {
                    g.setColor(new Color(120, 230, 255, 200));
                    g.setStroke(new BasicStroke(2f));
                    g.draw(new RoundRectangle2D.Double(tx + 8, ry, tw - 16, 40, 10, 10));
                }
                if (i < 3) {
                    g.setColor(medal[i]);
                    g.fill(new Ellipse2D.Double(60, ry + 7, 26, 26));
                    Ui.text(g, String.valueOf(i + 1), new Font("SansSerif", Font.BOLD, 15), new Color(60, 35, 5), 73, ry + 26, 1);
                } else {
                    Ui.text(g, String.valueOf(i + 1), rf, Ui.INK, 73, ry + 26, 1);
                }
                int shownLevel = endless ? (a.getEndlessWave() - 1) % Config.TOTAL_LEVELS + 1 : a.getBestLevel();
                int realmIdx = LevelManager.realmOf(Math.max(1, shownLevel));
                String realm = LevelManager.REALMS[realmIdx];
                realm = realm.charAt(0) + realm.substring(1).toLowerCase();
                Ui.text(g, a.getDisplayName(), rf, mine ? new Color(150, 240, 255) : Color.WHITE, 118, ry + 26, 0);
                Ui.text(g, String.format("%,d", endless ? a.getEndlessScore() : a.getHighScore()), rf, Ui.GOLD, 400, ry + 26, 2);
                Ui.text(g, endless ? "Wave " + a.getEndlessWave() : "Lvl " + a.getBestLevel(), rf, Ui.INK, 425, ry + 26, 0);
                Ui.text(g, realm, rf, LevelManager.REALM_ELEMENT[realmIdx].light, 498, ry + 26, 0);
            } else {
                Ui.text(g, String.valueOf(i + 1), rf, new Color(120, 130, 160), 73, ry + 26, 1);
                Ui.text(g, i == list.size() ? "Be the next Sang'gre!" : "-", rf, new Color(120, 130, 160), 118, ry + 26, 0);
            }
        }
        Ui.buttons(g, p);
    }

    // ===================== Choose Your Champion =====================

    /** Heometriya ng screen: {pagitan ng mga hero, scale, y ng itaas ng sprite}. Pareho ang gamit sa pag-click at pagguhit. */
    static double[] heroGeom() {
        double spacing = Math.min(260, (Ui.LW - 24) / 4.0);
        double s = Math.min(0.72, spacing / 300.0);
        double y0 = Math.max(100, 110 + (460 - (560 * s + 98)) / 2);
        return new double[]{spacing, s, y0};
    }

    /** Aling hero ang nasa posisyon (x, y) (content coordinates)? -1 kung wala. */
    static int heroAt(double x, double y) {
        double[] gm = heroGeom();
        for (int i = 0; i < 4; i++) {
            double cx = Config.W / 2.0 + (i - 1.5) * gm[0];
            if (x >= cx - gm[0] / 2 && x <= cx + gm[0] / 2 && y >= gm[2] - 10 && y <= gm[2] + 560 * gm[1] + 110) return i;
        }
        return -1;
    }

    private static void paintHeroBg(Graphics2D g, double w) {
        double h = Config.H;
        g.setPaint(new LinearGradientPaint(0, 0, 0, (float) h, new float[]{0f, 0.35f, 0.62f, 0.78f, 1f},
                new Color[]{new Color(40, 34, 96), new Color(150, 80, 140), new Color(250, 150, 110), new Color(255, 190, 120), new Color(40, 28, 56)}));
        g.fillRect(0, 0, (int) w + 1, (int) h);
        g.setPaint(new RadialGradientPaint((float) (w / 2), 520f, 360f, new float[]{0f, 1f}, new Color[]{new Color(255, 230, 160, 220), new Color(255, 200, 120, 0)}));
        g.fillRect(0, 160, (int) w + 1, 520);
        Random r = new Random(21);
        for (int layer = 0; layer < 2; layer++) { // mga kastilyo sa malayo
            g.setColor(layer == 0 ? new Color(120, 70, 130, 120) : new Color(70, 44, 96, 170));
            for (double x = -20; x < w; x += 70 + r.nextInt(60)) {
                double bw = 26 + r.nextInt(26), bh = 60 + r.nextInt(130) + (layer == 1 ? 20 : 0), by = 560 + layer * 10;
                g.fill(new Rectangle2D.Double(x, by - bh, bw, bh + 60));
                Path2D roof = new Path2D.Double();
                roof.moveTo(x - 4, by - bh); roof.lineTo(x + bw / 2, by - bh - bw * 1.3); roof.lineTo(x + bw + 4, by - bh); roof.closePath();
                g.fill(roof);
            }
        }
        g.setPaint(new GradientPaint(0, 520, new Color(255, 220, 200, 0), 0, 640, new Color(255, 210, 180, 90))); // ulap-ulap sa lupa
        g.fillRect(0, 520, (int) w + 1, 140);
        g.setPaint(new GradientPaint(0, 600, new Color(40, 28, 60, 0), 0, (float) h, new Color(24, 16, 40, 255)));
        g.fillRect(0, 600, (int) w + 1, (int) h - 600);
    }

    static void heroSelect(Graphics2D g, GamePanel p) {
        double ox = Ui.OX, lw = Ui.LW;
        Cache.draw(g, "herobg", -ox, 0, lw, Config.H, true, ig -> paintHeroBg(ig, lw));
        Account acc = p.accounts.getCurrent();
        double[] gm = heroGeom();
        double spacing = gm[0], sc = gm[1], y0 = gm[2];
        int hoverHero = heroAt(p.mouseX, p.mouseY);
        for (int i = 0; i < 4; i++) {
            double cx = Config.W / 2.0 + (i - 1.5) * spacing, x0 = cx - Heroes.BW * sc / 2;
            double feetY = y0 + 512 * sc;
            Element e = Heroes.ELEM[i];
            boolean sel = p.heroSel == i, chosen = acc != null && acc.getHero() == i, hov = hoverHero == i;
            double pr = 100 * sc * 1.05;
            // entablado
            if (sel || hov) {
                double pulse = 0.5 + 0.5 * Math.sin(p.time * 3);
                g.setColor(Ui.alpha(e.main, (int) ((sel ? 120 : 60) + 40 * pulse)));
                g.fill(new Ellipse2D.Double(cx - pr * 1.25, feetY - pr * 0.16, pr * 2.5, pr * 0.56));
            }
            g.setPaint(new GradientPaint((float) (cx - pr), 0, new Color(74, 64, 96), (float) (cx + pr), 0, new Color(36, 30, 56)));
            g.fill(new Rectangle2D.Double(cx - pr, feetY, pr * 2, 40 * sc + 12));
            g.fill(new Ellipse2D.Double(cx - pr, feetY + 40 * sc + 12 - pr * 0.14, pr * 2, pr * 0.28));
            g.setPaint(new GradientPaint(0, (float) (feetY - pr * 0.14), new Color(150, 134, 170), 0, (float) (feetY + pr * 0.14), new Color(84, 72, 108)));
            g.fill(new Ellipse2D.Double(cx - pr, feetY - pr * 0.14, pr * 2, pr * 0.28));
            g.setColor(Ui.alpha(e.light, sel ? 230 : 130));
            g.setStroke(new BasicStroke(2.4f));
            g.draw(new Ellipse2D.Double(cx - pr, feetY - pr * 0.14, pr * 2, pr * 0.28));
            // ang karakter
            double lift = (hov || sel) ? -4 : 0;
            boolean owned = acc != null && acc.ownsHero(i);
            Composite keepC = g.getComposite();
            if (!owned) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); // hindi pa naka-unlock: malabo
            Heroes.sprite(g, i, x0, y0 + lift, sc);
            g.setComposite(keepC);
            if (!owned) lock(g, cx, y0 + 230 * sc, 1.6 + sc);
            Heroes.effects(g, i, x0, y0 + lift, sc, p.time);
            // medalyon ng elemento
            double my = feetY + 24 * sc + 8;
            g.setColor(new Color(12, 10, 30));
            g.fill(new Ellipse2D.Double(cx - 17, my - 17, 34, 34));
            g.setColor(Ui.alpha(e.light, 240));
            g.setStroke(new BasicStroke(2.4f));
            g.draw(new Ellipse2D.Double(cx - 17, my - 17, 34, 34));
            Ui.icon(g, e, cx, my, 1.1, p.time);
            // name plate at estadistika
            double pw = spacing - 14, py = feetY + 40 * sc + 22;
            g.setColor(new Color(10, 8, 28, sel ? 235 : 190));
            g.fill(new RoundRectangle2D.Double(cx - pw / 2, py, pw, 80, 14, 14));
            g.setColor(Ui.alpha(sel ? e.light : e.main, sel ? 255 : 150));
            g.setStroke(new BasicStroke(sel ? 2.6f : 1.6f));
            g.draw(new RoundRectangle2D.Double(cx - pw / 2, py, pw, 80, 14, 14));
            int fs = (int) Math.max(11, Math.min(15, pw / 15.5));
            Font nf = Ui.serif(Font.BOLD, fs);
            g.setFont(nf);
            String nm = Heroes.FULL[i];
            while (g.getFontMetrics().stringWidth(nm) > pw - 10 && fs > 9) {
                fs--;
                nf = Ui.serif(Font.BOLD, fs);
                g.setFont(nf);
            }
            Ui.text(g, nm, nf, new Color(255, 232, 170), cx, py + 22, 1);
            Font sf = new Font("SansSerif", Font.BOLD, (int) Math.max(11, Math.min(14, pw / 15)));
            Ui.text(g, Heroes.STATS[i][0] + "  " + Heroes.STATS[i][1], sf, Color.WHITE, cx, py + 44, 1);
            Ui.text(g, Heroes.STATS[i][2] + "  " + Heroes.STATS[i][3], sf, Ui.INK, cx, py + 64, 1);
            if (chosen) {
                Ui.text(g, "YOUR CHAMPION", new Font("SansSerif", Font.BOLD, 10), new Color(130, 255, 170), cx, py - 5, 1);
            } else if (!owned) { // presyo para i-unlock
                g.setColor(new Color(50, 20, 90, 235));
                g.fill(new RoundRectangle2D.Double(cx - 44, py - 25, 88, 21, 12, 12));
                g.setColor(new Color(190, 120, 255, 220));
                g.setStroke(new BasicStroke(1.4f));
                g.draw(new RoundRectangle2D.Double(cx - 44, py - 25, 88, 21, 12, 12));
                purpleGem(g, cx - 28, py - 14.5, 7);
                Ui.text(g, Heroes.COST[i] + " gems", new Font("SansSerif", Font.BOLD, 12), Color.WHITE, cx + 8, py - 9.5, 1);
            }
        }
        // pamagat
        double rw = Math.min(540, Config.W - 30), rx = Config.W / 2.0 - rw / 2, ry = 44;
        Path2D rib = new Path2D.Double();
        rib.moveTo(rx - 22, ry + 26); rib.lineTo(rx, ry); rib.lineTo(rx + rw, ry); rib.lineTo(rx + rw + 22, ry + 26); rib.lineTo(rx + rw, ry + 52); rib.lineTo(rx, ry + 52); rib.closePath();
        g.setPaint(new GradientPaint(0, (float) ry, new Color(34, 52, 112, 240), 0, (float) (ry + 52), new Color(12, 18, 52, 240)));
        g.fill(rib);
        g.setColor(new Color(110, 220, 255));
        g.setStroke(new BasicStroke(2.4f));
        g.draw(rib);
        int ts = 22;
        Font tf = Ui.serif(Font.BOLD, ts);
        g.setFont(tf);
        while (g.getFontMetrics().stringWidth("ENCANTADIA HEROES: CHOOSE YOUR CHAMPION") > rw - 20 && ts > 12) {
            ts--;
            tf = Ui.serif(Font.BOLD, ts);
            g.setFont(tf);
        }
        Ui.text(g, "ENCANTADIA HEROES: CHOOSE YOUR CHAMPION", tf, new Color(255, 234, 170), Config.W / 2.0, ry + 33, 1);
        currency(g, p, Config.W + ox - 14, 30);
        // ang paddle at kakayahan ng napiling champion (iisa na ang karakter at paddle)
        double ppw = Math.min(590, Config.W - 30), ppx = Config.W / 2.0 - ppw / 2;
        g.setColor(new Color(8, 10, 34, 228));
        g.fill(new RoundRectangle2D.Double(ppx, 608, ppw, 80, 16, 16));
        g.setColor(Ui.alpha(Heroes.ELEM[p.heroSel].light, 200));
        g.setStroke(new BasicStroke(1.8f));
        g.draw(new RoundRectangle2D.Double(ppx, 608, ppw, 80, 16, 16));
        Ui.text(g, "PADDLE: " + Heroes.PADDLES[p.heroSel], Ui.serif(Font.BOLD, 15), Ui.GOLD, Config.W / 2.0, 628, 1);
        double ny = Ui.paragraph(g, Heroes.PADDLE_PERKS[p.heroSel], new Font("SansSerif", Font.PLAIN, 12), Color.WHITE, Config.W / 2.0, 645, ppw - 30, 15, 1);
        Ui.paragraph(g, "PASSIVE: " + Heroes.PASSIVES[p.heroSel], new Font("SansSerif", Font.BOLD, 12), new Color(160, 235, 255), Config.W / 2.0, Math.max(ny + 2, 675), ppw - 30, 15, 1);
        if (!p.formMessage.isEmpty()) Ui.text(g, p.formMessage, new Font("SansSerif", Font.BOLD, 13), p.formColor, Config.W / 2.0, 770, 1);
        Ui.buttons(g, p);
    }

    // ===================== pagpili ng mode =====================

    /** Hugis na walang hanggan (infinity) para sa Endless Mode. */
    private static void infinity(Graphics2D g, double cx, double cy, double t) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy);
        p.curveTo(cx + 22, cy - 34, cx + 56, cy - 34, cx + 56, cy);
        p.curveTo(cx + 56, cy + 34, cx + 22, cy + 34, cx, cy);
        p.curveTo(cx - 22, cy - 34, cx - 56, cy - 34, cx - 56, cy);
        p.curveTo(cx - 56, cy + 34, cx - 22, cy + 34, cx, cy);
        g.setStroke(new BasicStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(255, 150, 60, (int) (40 + 20 * Math.sin(t * 3))));
        g.draw(p);
        g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(new GradientPaint((float) (cx - 56), 0, new Color(255, 120, 60), (float) (cx + 56), 0, new Color(255, 220, 110)));
        g.draw(p);
        double a = t * 1.6;
        Ui.gem(g, cx + 56 * Math.sin(a), cy + 18 * Math.sin(2 * a), 7, Element.FIRE, true); // hiyas na tumatakbo sa guhit
    }

    /** Bukas na aklat para sa Story Mode. */
    private static void book(Graphics2D g, double cx, double cy, double t) {
        for (int side = -1; side <= 1; side += 2) {
            Path2D page = new Path2D.Double();
            page.moveTo(cx, cy + 22); page.curveTo(cx + side * 20, cy + 14, cx + side * 46, cy + 14, cx + side * 62, cy + 22);
            page.lineTo(cx + side * 62, cy - 24); page.curveTo(cx + side * 46, cy - 32, cx + side * 20, cy - 32, cx, cy - 24); page.closePath();
            g.setPaint(new GradientPaint((float) cx, (float) (cy - 30), new Color(255, 246, 215), (float) cx, (float) (cy + 22), new Color(214, 184, 120)));
            g.fill(page);
            g.setColor(new Color(110, 76, 30));
            g.setStroke(new BasicStroke(2.4f));
            g.draw(page);
            g.setColor(new Color(140, 100, 50, 150));
            g.setStroke(new BasicStroke(1.4f));
            for (int i = 0; i < 4; i++) g.draw(new Line2D.Double(cx + side * 12, cy - 14 + i * 9, cx + side * 52, cy - 16 + i * 9));
        }
        double bob = Math.sin(t * 2) * 3;
        Ui.gem(g, cx, cy - 44 + bob, 11, Element.ICE_WIND, true);
    }

    /** Pagpili: Story Mode o Endless Mode. */
    static void modeSelect(Graphics2D g, GamePanel p) {
        Ui.backdrop(g, p, -1);
        Hud.ambient(g, p, -1);
        Ui.glowText(g, "CHOOSE YOUR PATH", Ui.serif(Font.BOLD, 40), Ui.GOLD, Config.W / 2.0, 108);
        Ui.text(g, "How will you defend Encantadia, Sang'gre?", Ui.serif(Font.ITALIC, 17), Ui.INK, Config.W / 2.0, 140, 1);
        Account a = p.accounts.getCurrent();
        String[] titles = {"STORY MODE", "ENDLESS MODE"};
        String[] tags = {"THE ENCANTADIA QUEST", "HOW LONG CAN YOU LAST?"};
        String[][] bullets = {
                {"12 levels across 4 realms", "A Guardian boss every 3rd level", "Full storyline, gems, and a victory ending"},
                {"Waves that never stop", "A stronger Guardian every 3rd wave", "Faster Brilyante, extra life every 4th wave"}};
        Color[] accent = {new Color(110, 200, 255), new Color(255, 150, 70)};
        for (int i = 0; i < 2; i++) {
            double x = 30 + i * 310, y = 180, w = 280, h = 500;
            Button hb = p.buttons.get(i);
            double ha = hb.hoverAmt;
            g.setColor(Ui.alpha(accent[i], (int) (70 * ha)));
            g.fill(new RoundRectangle2D.Double(x - 8 * ha, y - 8 * ha, w + 16 * ha, h + 16 * ha, 32, 32));
            Ui.panel(g, x, y, w, h, accent[i]);
            double cx = x + w / 2;
            g.setPaint(new RadialGradientPaint((float) cx, (float) (y + 100), 80f, new float[]{0f, 1f}, new Color[]{Ui.alpha(accent[i], 90), Ui.alpha(accent[i], 0)}));
            g.fill(new Ellipse2D.Double(cx - 80, y + 20, 160, 160));
            if (i == 0) book(g, cx, y + 104, p.time); else infinity(g, cx, y + 100, p.time);
            Ui.glowText(g, titles[i], Ui.serif(Font.BOLD, 28), Color.WHITE, cx, y + 196);
            Ui.text(g, tags[i], new Font("SansSerif", Font.BOLD, 11), Ui.alpha(Ui.GOLD, 230), cx, y + 220, 1);
            for (int k = 0; k < bullets[i].length; k++) {
                Ui.gem(g, x + 30, y + 256 + k * 36, 6, i == 0 ? Element.ICE_WIND : Element.FIRE, true);
                Ui.paragraph(g, bullets[i][k], new Font("SansSerif", Font.PLAIN, 14), Ui.INK, x + 46, y + 261 + k * 36, w - 64, 17, 0);
            }
            // pinakamagandang resulta ng manlalaro
            g.setColor(new Color(6, 10, 34, 210));
            g.fill(new RoundRectangle2D.Double(x + 18, y + 370, w - 36, 58, 14, 14));
            g.setColor(Ui.alpha(accent[i], 150));
            g.setStroke(new BasicStroke(1.4f));
            g.draw(new RoundRectangle2D.Double(x + 18, y + 370, w - 36, 58, 14, 14));
            if (a != null) {
                String l1 = i == 0 ? "Furthest level: " + a.getBestLevel() + " / " + Config.TOTAL_LEVELS : "Best wave: " + a.getEndlessWave();
                String l2 = "Best score: " + String.format("%,d", i == 0 ? a.getHighScore() : a.getEndlessScore());
                Ui.text(g, l1, new Font("SansSerif", Font.BOLD, 14), Color.WHITE, cx, y + 394, 1);
                Ui.text(g, l2, new Font("SansSerif", Font.PLAIN, 13), Ui.GOLD, cx, y + 415, 1);
            }
            // "pindutan" sa ibaba ng card
            double by = y + 444;
            g.setPaint(new GradientPaint(0, (float) by, ha > 0.4 ? Ui.alpha(accent[i], 255) : Ui.alpha(accent[i], 200), 0, (float) (by + 40), Ui.alpha(accent[i].darker().darker(), 255)));
            g.fill(new RoundRectangle2D.Double(x + 30, by, w - 60, 40, 20, 20));
            g.setColor(new Color(255, 255, 255, 200));
            g.setStroke(new BasicStroke(1.6f));
            g.draw(new RoundRectangle2D.Double(x + 30, by, w - 60, 40, 20, 20));
            Ui.text(g, i == 0 ? "PLAY STORY" : "PLAY ENDLESS", Ui.serif(Font.BOLD, 19), Color.WHITE, cx, by + 27, 1);
        }
        Ui.buttons(g, p);
    }

    // ===================== mapa ng mga kaharian =====================

    private static void blob(Graphics2D g, double cx, double cy, double rx, double ry, long seed, Color inner, Color outer) {
        Random r = new Random(seed);
        Path2D path = new Path2D.Double();
        int n = 30;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n, k = 0.82 + 0.3 * r.nextDouble();
            double px = cx + Math.cos(a) * rx * k, py = cy + Math.sin(a) * ry * k;
            if (i == 0) path.moveTo(px, py); else path.lineTo(px, py);
        }
        path.closePath();
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) Math.max(rx, ry), new float[]{0f, 1f}, new Color[]{inner, outer}));
        g.fill(path);
        g.setColor(new Color(20, 40, 40, 140));
        g.setStroke(new BasicStroke(2f));
        g.draw(path);
    }

    private static void tree(Graphics2D g, double x, double y, double s) {
        g.setColor(new Color(20, 70, 40));
        Path2D t = new Path2D.Double();
        t.moveTo(x, y - 16 * s); t.lineTo(x + 8 * s, y); t.lineTo(x - 8 * s, y); t.closePath();
        g.fill(t);
        g.setColor(new Color(40, 110, 60));
        Path2D t2 = new Path2D.Double();
        t2.moveTo(x, y - 24 * s); t2.lineTo(x + 7 * s, y - 8 * s); t2.lineTo(x - 7 * s, y - 8 * s); t2.closePath();
        g.fill(t2);
    }

    private static void mountain(Graphics2D g, double x, double y, double s) {
        Path2D m = new Path2D.Double();
        m.moveTo(x - 30 * s, y); m.lineTo(x, y - 46 * s); m.lineTo(x + 30 * s, y); m.closePath();
        g.setPaint(new GradientPaint((float) x, (float) (y - 46 * s), new Color(246, 220, 140), (float) x, (float) y, new Color(128, 88, 30)));
        g.fill(m);
        g.setColor(new Color(255, 246, 205));
        Path2D cap = new Path2D.Double();
        cap.moveTo(x - 9 * s, y - 33 * s); cap.lineTo(x, y - 46 * s); cap.lineTo(x + 9 * s, y - 33 * s); cap.lineTo(x + 3 * s, y - 37 * s); cap.lineTo(x - 3 * s, y - 32 * s); cap.closePath();
        g.fill(cap);
    }

    private static int mapW = -1;

    /** Iginuguhit ang mapa na sumasakop sa buong lapad ng screen. */
    static void drawMap(Graphics2D g) {
        BufferedImage img = mapImage();
        g.drawImage(img, (int) (Config.W / 2.0 - img.getWidth() / 2.0), 0, null);
    }

    /** Ang mapa ng Encantadia (naka-cache; ginagawa ulit kapag nagbago ang lapad ng screen). */
    static BufferedImage mapImage() {
        int iw = Math.max(Config.W, (int) Math.ceil(Ui.LW / 80.0) * 80);
        if (mapImage != null && iw == mapW) return mapImage;
        mapW = iw;
        BufferedImage img = new BufferedImage(iw, Config.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Ui.aa(g);
        g.setPaint(new GradientPaint(0, 0, new Color(10, 40, 70), 0, Config.H, new Color(8, 70, 90)));
        g.fillRect(0, 0, iw, Config.H);
        Random r = new Random(77);
        g.setColor(new Color(255, 255, 255, 14));
        for (int i = 0; i < 40 + iw / 20; i++) { // maliliit na alon
            double x = r.nextDouble() * iw, y = r.nextDouble() * Config.H;
            g.draw(new Arc2D.Double(x, y, 26, 8, 0, 180, Arc2D.OPEN));
        }
        g.translate((iw - Config.W) / 2.0, 0); // ang mga lupain ay nasa gitna
        blob(g, 330, 410, 330, 300, 1, new Color(120, 160, 90), new Color(60, 90, 60));   // pangunahing lupain
        blob(g, NODE[0][0], NODE[0][1], 150, 120, 2, new Color(190, 222, 248), new Color(70, 120, 190));   // Lireo: asul
        blob(g, NODE[1][0], NODE[1][1], 150, 120, 3, new Color(100, 170, 90), new Color(40, 100, 60));    // Adamya
        blob(g, NODE[2][0], NODE[2][1], 150, 125, 4, new Color(200, 70, 50), new Color(96, 24, 20));      // Hatoria: pula
        blob(g, NODE[3][0], NODE[3][1], 150, 125, 5, new Color(244, 208, 100), new Color(150, 104, 34));   // Sapiro: dilaw
        for (int i = 0; i < 16; i++) tree(g, NODE[1][0] - 110 + r.nextInt(220), NODE[1][1] - 60 + r.nextInt(130), 0.9 + r.nextDouble() * 0.5);
        for (int i = 0; i < 5; i++) mountain(g, NODE[3][0] - 100 + i * 50, NODE[3][1] - 40 + r.nextInt(70), 0.9 + r.nextDouble() * 0.5);
        // bulkan ng Hatoria
        Path2D v = new Path2D.Double();
        v.moveTo(NODE[2][0] + 20, NODE[2][1] - 6); v.lineTo(NODE[2][0] + 62, NODE[2][1] - 66); v.lineTo(NODE[2][0] + 104, NODE[2][1] - 6); v.closePath();
        g.setPaint(new GradientPaint(0, (float) (NODE[2][1] - 66), new Color(120, 50, 30), 0, (float) NODE[2][1], new Color(50, 22, 18)));
        g.fill(v);
        g.setPaint(new RadialGradientPaint((float) (NODE[2][0] + 62), (float) (NODE[2][1] - 64), 30f, new float[]{0f, 1f}, new Color[]{new Color(255, 140, 40, 230), new Color(255, 80, 20, 0)}));
        g.fill(new Ellipse2D.Double(NODE[2][0] + 32, NODE[2][1] - 94, 60, 60));
        // mga bahay-tore sa Lireo
        g.setColor(new Color(70, 100, 160));
        for (int i = 0; i < 4; i++) g.fill(new Rectangle2D.Double(NODE[0][0] - 90 + i * 20, NODE[0][1] - 34 - (i % 2) * 14, 12, 28 + (i % 2) * 14));
        g.translate(-(iw - Config.W) / 2.0, 0);
        g.setPaint(new RadialGradientPaint(iw / 2f, Config.H / 2f, (float) Math.max(520, iw * 0.62), new float[]{0.55f, 1f}, new Color[]{new Color(0, 0, 0, 0), new Color(0, 10, 30, 190)}));
        g.fillRect(0, 0, iw, Config.H);
        g.dispose();
        mapImage = img;
        return img;
    }

    static void worldMap(Graphics2D g, GamePanel p) {
        drawMap(g);
        Account a = p.accounts.getCurrent();
        int best = a == null ? 1 : a.getBestLevel();
        Ui.panel(g, 24, 36, 592, 64, Ui.GOLD);
        Ui.glowText(g, "ENCANTADIA REALMS", Ui.serif(Font.BOLD, 30), Ui.GOLD, Config.W / 2.0, 79);
        currency(g, p, Config.W - 30, 124);
        // landas sa pagitan ng mga kaharian
        for (int i = 0; i < 3; i++) {
            boolean open = best >= (i + 1) * 3 + 1;
            double[] s = NODE[i], e = NODE[i + 1];
            Path2D path = new Path2D.Double();
            path.moveTo(s[0], s[1]);
            path.quadTo((s[0] + e[0]) / 2 + (i == 1 ? 80 : 0), (s[1] + e[1]) / 2 + (i == 0 ? -40 : 10), e[0], e[1]);
            g.setColor(open ? new Color(255, 225, 130, 230) : new Color(210, 210, 220, 130));
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{2f, 11f}, (float) (p.time * 10)));
            g.draw(path);
        }
        for (int realm = 0; realm < 4; realm++) {
            Element e = LevelManager.REALM_ELEMENT[realm];
            boolean unlocked = best >= realm * 3 + 1;
            double nx = NODE[realm][0], ny = NODE[realm][1];
            g.setPaint(new RadialGradientPaint((float) nx, (float) ny, 64f, new float[]{0f, 1f}, new Color[]{Ui.alpha(unlocked ? e.main : Color.GRAY, 140), Ui.alpha(unlocked ? e.main : Color.GRAY, 0)}));
            g.fill(new Ellipse2D.Double(nx - 64, ny - 64, 128, 128));
            g.setPaint(new GradientPaint((float) nx, (float) (ny - 36), unlocked ? new Color(70, 52, 120) : new Color(60, 60, 70), (float) nx, (float) (ny + 36), new Color(20, 12, 44)));
            g.fill(new Ellipse2D.Double(nx - 36, ny - 36, 72, 72));
            g.setColor(unlocked ? e.light : new Color(150, 150, 160));
            g.setStroke(new BasicStroke(3.4f));
            g.draw(new Ellipse2D.Double(nx - 36, ny - 36, 72, 72));
            if (unlocked) {
                if (realm == 0) { // korona ng Lireo
                    Path2D crown = new Path2D.Double();
                    crown.moveTo(nx - 18, ny + 10); crown.lineTo(nx - 22, ny - 14); crown.lineTo(nx - 9, ny - 2); crown.lineTo(nx, ny - 20);
                    crown.lineTo(nx + 9, ny - 2); crown.lineTo(nx + 22, ny - 14); crown.lineTo(nx + 18, ny + 10); crown.closePath();
                    g.setPaint(new GradientPaint(0, (float) (ny - 20), new Color(255, 240, 150), 0, (float) (ny + 10), new Color(210, 140, 30)));
                    g.fill(crown);
                } else {
                    Ui.icon(g, e, nx, ny, 2.0, p.time);
                }
            } else {
                lock(g, nx, ny, 1.4);
            }
            String name = LevelManager.REALMS[realm];
            name = name.charAt(0) + name.substring(1).toLowerCase();
            double pw = 150, py = ny + 40;
            g.setColor(new Color(10, 8, 28, 225));
            g.fill(new RoundRectangle2D.Double(nx - pw / 2, py, pw, 28, 12, 12));
            g.setColor(Ui.alpha(unlocked ? e.main : Color.GRAY, 230));
            g.setStroke(new BasicStroke(1.8f));
            g.draw(new RoundRectangle2D.Double(nx - pw / 2, py, pw, 28, 12, 12));
            Ui.text(g, name + " - " + e.label, Ui.serif(Font.BOLD, 15), unlocked ? Color.WHITE : new Color(170, 170, 180), nx, py + 19, 1);
            if (a != null && realm < 4) Ui.gem(g, nx + 54, ny - 30, 9, e, p.gems[realm]);
        }
        // mga bilog ng level
        for (int level = 1; level <= Config.TOTAL_LEVELS; level++) {
            double[] c = chip(level);
            boolean unlocked = best >= level, cleared = level < best;
            Element e = LevelManager.REALM_ELEMENT[LevelManager.realmOf(level)];
            boolean hover = p.hover != null && p.hover == p.buttons.get(level - 1);
            double gr = c[2] + (hover && unlocked ? 3 : 0);
            if (unlocked && level == best) {
                g.setColor(Ui.alpha(Ui.GOLD, (int) (110 + 80 * Math.sin(p.time * 5))));
                g.fill(new Ellipse2D.Double(c[0] - gr - 6, c[1] - gr - 6, (gr + 6) * 2, (gr + 6) * 2));
            }
            g.setPaint(unlocked ? new GradientPaint((float) c[0], (float) (c[1] - gr), e.light, (float) c[0], (float) (c[1] + gr), e.dark)
                    : new GradientPaint((float) c[0], (float) (c[1] - gr), new Color(110, 110, 124), (float) c[0], (float) (c[1] + gr), new Color(48, 48, 60)));
            g.fill(new Ellipse2D.Double(c[0] - gr, c[1] - gr, gr * 2, gr * 2));
            g.setColor(Ui.alpha(unlocked ? Color.WHITE : new Color(150, 150, 160), 220));
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(c[0] - gr, c[1] - gr, gr * 2, gr * 2));
            if (!unlocked) lock(g, c[0], c[1] + 1, 0.62);
            else Ui.text(g, String.valueOf(level), new Font("SansSerif", Font.BOLD, 14), Color.WHITE, c[0], c[1] + 5, 1);
            if (level % 3 == 0) { // simbolo ng boss
                g.setColor(Ui.alpha(new Color(255, 80, 70), unlocked ? 255 : 120));
                g.fill(new Ellipse2D.Double(c[0] + 8, c[1] - 24, 11, 11));
                Ui.text(g, "B", new Font("SansSerif", Font.BOLD, 9), Color.WHITE, c[0] + 13.5, c[1] - 15.5, 1);
            }
            if (cleared) {
                g.setColor(new Color(255, 230, 120));
                g.setStroke(new BasicStroke(2.4f));
                g.draw(new Line2D.Double(c[0] - 18, c[1] + 24, c[0] + 18, c[1] + 24));
            }
        }
        Ui.text(g, "Tap an unlocked level to begin. B marks a Guardian trial.", new Font("SansSerif", Font.PLAIN, 13), new Color(235, 240, 255), Config.W / 2.0, 702, 1);
        Ui.buttons(g, p);
    }

    // ===================== upgrades =====================

    private static void upgradeIcon(Graphics2D g, int idx, double cx, double cy, double t) {
        Color c = Upgrades.color(idx);
        switch (idx) {
            case 0: { // mabilis na bola
                for (int i = 0; i < 3; i++) {
                    g.setColor(Ui.alpha(c, 110 - i * 30));
                    g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(new Line2D.Double(cx - 30, cy - 12 + i * 12, cx - 8 - i * 4, cy - 12 + i * 12));
                }
                g.setPaint(new RadialGradientPaint((float) (cx + 6), (float) (cy - 4), 24f, new float[]{0f, 0.5f, 1f}, new Color[]{Color.WHITE, c, new Color(60, 20, 110)}));
                g.fill(new Ellipse2D.Double(cx - 18, cy - 28, 48, 48));
                break;
            }
            case 1: { // tatlong sphere
                Color[] cs = {new Color(255, 90, 90), new Color(90, 150, 255), new Color(255, 205, 70)};
                double[][] pos = {{0, -16}, {-17, 12}, {17, 12}};
                for (int i = 0; i < 3; i++) {
                    g.setPaint(new RadialGradientPaint((float) (cx + pos[i][0] - 3), (float) (cy + pos[i][1] - 3), 15f, new float[]{0f, 1f}, new Color[]{Color.WHITE, cs[i]}));
                    g.fill(new Ellipse2D.Double(cx + pos[i][0] - 14, cy + pos[i][1] - 14, 28, 28));
                }
                break;
            }
            case 2: { // kalasag
                Path2D sh = new Path2D.Double();
                sh.moveTo(cx - 24, cy - 26); sh.lineTo(cx + 24, cy - 26); sh.lineTo(cx + 24, cy + 2);
                sh.quadTo(cx + 22, cy + 22, cx, cy + 32); sh.quadTo(cx - 22, cy + 22, cx - 24, cy + 2); sh.closePath();
                g.setPaint(new GradientPaint(0, (float) (cy - 26), new Color(170, 220, 255), 0, (float) (cy + 32), new Color(30, 90, 200)));
                g.fill(sh);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2.4f));
                g.draw(sh);
                g.draw(new Line2D.Double(cx, cy - 22, cx, cy + 26));
                break;
            }
            case 3: { // elemental strike
                g.setPaint(new RadialGradientPaint((float) cx, (float) (cy + 4), 30f, new float[]{0f, 1f}, new Color[]{new Color(255, 190, 90), new Color(150, 40, 10)}));
                g.fill(new Ellipse2D.Double(cx - 28, cy - 22, 56, 52));
                Ui.icon(g, Element.FIRE, cx, cy + 4, 2.0, t);
                Path2D bolt = new Path2D.Double();
                bolt.moveTo(cx + 14, cy - 34); bolt.lineTo(cx + 2, cy - 8); bolt.lineTo(cx + 12, cy - 8); bolt.lineTo(cx - 2, cy + 18); bolt.lineTo(cx + 2, cy - 2); bolt.lineTo(cx - 8, cy - 2); bolt.closePath();
                g.setColor(new Color(255, 250, 160));
                g.fill(bolt);
                break;
            }
            case 4: { // magnet
                g.setStroke(new BasicStroke(13f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255, 205, 70));
                g.draw(new Arc2D.Double(cx - 22, cy - 26, 44, 52, 0, 180, Arc2D.OPEN));
                g.setColor(new Color(235, 60, 60));
                g.fill(new Rectangle2D.Double(cx - 28.5, cy + 0, 13, 14));
                g.setColor(new Color(235, 235, 245));
                g.fill(new Rectangle2D.Double(cx + 15.5, cy + 0, 13, 14));
                coin(g, cx, cy + 26, 6);
                break;
            }
            default: { // stopwatch
                g.setPaint(new GradientPaint(0, (float) (cy - 28), new Color(190, 240, 255), 0, (float) (cy + 28), new Color(30, 120, 170)));
                g.fill(new Ellipse2D.Double(cx - 26, cy - 24, 52, 52));
                g.setColor(new Color(10, 30, 60));
                g.fill(new Ellipse2D.Double(cx - 21, cy - 19, 42, 42));
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(cx, cy + 2, cx, cy - 14));
                g.draw(new Line2D.Double(cx, cy + 2, cx + 10, cy + 8));
                g.setColor(new Color(190, 240, 255));
                g.fill(new Rectangle2D.Double(cx - 5, cy - 32, 10, 8));
            }
        }
    }

    static void upgrades(Graphics2D g, GamePanel p) {
        Ui.backdrop(g, p, -1);
        Account a = p.accounts.getCurrent();
        Ui.panel(g, 16, 40, 608, 676, Ui.GOLD);
        Ui.glowText(g, "MAGICAL UPGRADES", Ui.serif(Font.BOLD, 30), Ui.GOLD, Config.W / 2.0, 92);
        currency(g, p, Config.W - 30, 124);
        for (int i = 0; i < Upgrades.COUNT; i++) {
            double cx = UP_CENTER[i][0], cy = UP_CENTER[i][1] + 10;
            boolean sel = p.upSel == i, hover = p.hover != null && p.hover == p.buttons.get(i);
            int lv = a == null ? 0 : a.getUpgrade(i);
            if (sel) {
                g.setColor(new Color(90, 220, 255, 90));
                g.fill(new Ellipse2D.Double(cx - 62, cy - 62, 124, 124));
            }
            g.setPaint(new GradientPaint(0, (float) (cy - 52), new Color(214, 160, 90), 0, (float) (cy + 52), new Color(90, 56, 24)));
            g.fill(new Ellipse2D.Double(cx - 52, cy - 52, 104, 104));
            g.setPaint(new GradientPaint(0, (float) (cy - 44), new Color(60, 40, 110), 0, (float) (cy + 44), new Color(16, 10, 40)));
            g.fill(new Ellipse2D.Double(cx - 44, cy - 44, 88, 88));
            g.setColor(sel || hover ? new Color(150, 240, 255) : new Color(255, 225, 150));
            g.setStroke(new BasicStroke(sel ? 3.4f : 2f));
            g.draw(new Ellipse2D.Double(cx - 52, cy - 52, 104, 104));
            upgradeIcon(g, i, cx, cy, p.time);
            Ui.text(g, Upgrades.NAMES[i], Ui.serif(Font.BOLD, 14), Color.WHITE, cx, cy + 74, 1);
            int max = Upgrades.MAX[i];
            for (int k = 0; k < max; k++) {
                double px = cx - (max - 1) * 7 + k * 14;
                g.setColor(k < lv ? Upgrades.color(i) : new Color(70, 70, 100));
                g.fill(new Ellipse2D.Double(px - 4, cy + 82, 8, 8));
            }
        }
        // detalye ng napiling upgrade
        double dx = 32, dy = 470, dw = 576, dh = 226;
        g.setColor(new Color(8, 14, 40, 240));
        g.fill(new RoundRectangle2D.Double(dx, dy, dw, dh, 18, 18));
        g.setColor(new Color(90, 210, 255, 200));
        g.setStroke(new BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(dx, dy, dw, dh, 18, 18));
        int i = p.upSel;
        int lv = a == null ? 0 : a.getUpgrade(i), max = Upgrades.MAX[i];
        Ui.text(g, Upgrades.NAMES[i], Ui.serif(Font.BOLD, 24), Ui.GOLD, dx + 20, dy + 36, 0);
        Ui.text(g, "Level " + lv + " / " + max, new Font("SansSerif", Font.BOLD, 14), Ui.INK, dx + dw - 20, dy + 34, 2);
        g.setColor(new Color(0, 0, 0, 150));
        g.fill(new RoundRectangle2D.Double(dx + 20, dy + 48, dw - 40, 14, 10, 10));
        g.setPaint(new GradientPaint((float) (dx + 20), 0, new Color(60, 160, 255), (float) (dx + dw - 20), 0, new Color(120, 230, 255)));
        g.fill(new RoundRectangle2D.Double(dx + 20, dy + 48, (dw - 40) * lv / max, 14, 10, 10));
        Ui.paragraph(g, Upgrades.SHORT[i], new Font("SansSerif", Font.PLAIN, 14), Ui.INK, dx + 20, dy + 90, dw - 40, 19, 0);
        Ui.text(g, "Now: " + Upgrades.effect(i, lv), new Font("SansSerif", Font.BOLD, 14), new Color(190, 235, 255), dx + 20, dy + 130, 0);
        if (lv < max) Ui.text(g, "Next: " + Upgrades.effect(i, lv + 1), new Font("SansSerif", Font.BOLD, 14), new Color(150, 255, 190), dx + 20, dy + 152, 0);
        if (lv < max) {
            Ui.text(g, "Upgrade Cost:", new Font("SansSerif", Font.BOLD, 14), Ui.INK, dx + 20, dy + 196, 0);
            coin(g, dx + 138, dy + 191, 10);
            Ui.text(g, String.valueOf(Upgrades.cost(i, lv)), new Font("SansSerif", Font.BOLD, 18), new Color(255, 230, 140), dx + 156, dy + 197, 0);
        } else {
            Ui.text(g, "MAX LEVEL", new Font("SansSerif", Font.BOLD, 16), new Color(130, 255, 170), dx + 20, dy + 196, 0);
        }
        if (!p.formMessage.isEmpty()) Ui.text(g, p.formMessage, new Font("SansSerif", Font.BOLD, 13), p.formColor, Config.W / 2.0, 710, 1);
        Ui.buttons(g, p);
    }
}
