import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Pindutan sa loob ng laro (gumagana sa mouse at sa touch screen). */
final class Button {
    final String label;
    final double x, y, w, h;
    final Color accent;
    final Runnable action;
    final boolean small;
    final int style;        // 0 = lila, 1 = pangunahin (cyan), 2 = bato, 3 = berde, 4 = pula, 9 = hindi nakikita (hit area lang)
    final boolean enabled;
    double hoverAmt, pressAmt;   // 0..1: pinapakinis ang hover at pindot (animation)

    Button(String label, double x, double y, double w, double h, Color accent, boolean small, Runnable action) {
        this(label, x, y, w, h, accent, small, 0, true, action);
    }

    Button(String label, double x, double y, double w, double h, Color accent, boolean small, int style, boolean enabled, Runnable action) {
        this.style = style;
        this.enabled = enabled;
        this.label = label;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.accent = accent;
        this.small = small;
        this.action = action;
    }

    boolean contains(double px, double py) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }
}

/** Isang ulap sa intro. dir = kung saang direksyon ito hahawi kapag binuksan ang laro. */
final class Cloud {
    final double x, y, speed, phase;
    final int dir;
    final boolean front;
    final java.awt.image.BufferedImage img;

    Cloud(double x, double y, java.awt.image.BufferedImage img, boolean front, java.util.Random r) {
        this.x = x;
        this.y = y;
        this.img = img;
        this.front = front;
        this.speed = 0.35 + r.nextDouble() * 0.5;
        this.phase = r.nextDouble() * 6.28;
        this.dir = x < Config.W / 2.0 ? -1 : 1;
    }
}

/** Lahat ng pagguhit ng laro: hiwalay sa logic para malinis ang istruktura. */
final class Ui {
    static final Color GOLD = new Color(255, 215, 120);
    static final Color INK = new Color(235, 228, 250);
    /** Lapad at kaliwang gilid ng buong screen sa lohikal na coordinates (lumalaki sa malapad na monitor). */
    static double OX = 0, LW = Config.W;
    private static String serifFamily;

    /** Font para sa mga pamagat: pinipili ang pinakamagandang fantasy-style na font na nasa computer. */
    static Font serif(int style, int size) {
        if (serifFamily == null) {
            java.util.Set<String> have = new java.util.HashSet<>(java.util.Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            serifFamily = "Serif";
            String[] wish = {"Cinzel", "Cinzel Decorative", "Trajan Pro", "Trajan Pro 3", "Copperplate Gothic Bold", "Constantia",
                    "Palatino Linotype", "Book Antiqua", "Palatino", "Georgia", "TeX Gyre Pagella", "Lora"};
            for (String f : wish) {
                if (have.contains(f)) {
                    serifFamily = f;
                    break;
                }
            }
        }
        return new Font(serifFamily, style, size);
    }

    private Ui() {}

    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); // malinis kapag pinalaki sa fullscreen
    }

    // ===================== teksto =====================

    /** align: 0 = kaliwa, 1 = gitna, 2 = kanan. May anino para madaling basahin. */
    static void text(Graphics2D g, String s, Font f, Color c, double x, double y, int align) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        double w = fm.stringWidth(s);
        double px = align == 1 ? x - w / 2 : align == 2 ? x - w : x;
        g.setColor(new Color(0, 0, 0, 170));
        g.drawString(s, (float) px + 1.5f, (float) y + 1.5f);
        g.setColor(c);
        g.drawString(s, (float) px, (float) y);
    }

    /** Nagliliwanag na teksto sa gitna. */
    static void glowText(Graphics2D g, String s, Font f, Color c, double cx, double baseY) {
        g.setFont(f);
        double x = cx - g.getFontMetrics().stringWidth(s) / 2.0;
        for (int i = 5; i >= 1; i--) {
            g.setColor(alpha(c, 26));
            for (int dx = -i; dx <= i; dx += i)
                for (int dy = -i; dy <= i; dy += i)
                    g.drawString(s, (float) (x + dx), (float) (baseY + dy));
        }
        g.setColor(new Color(0, 0, 0, 170));
        g.drawString(s, (float) x + 2f, (float) baseY + 2f);
        g.setColor(c);
        g.drawString(s, (float) x, (float) baseY);
    }

    /** Pamagat na may gradient na kulay at glow. */
    static void titleText(Graphics2D g, String s, Font f, Color top, Color bottom, Color glow, double cx, double baseY) {
        g.setFont(f);
        double x = cx - g.getFontMetrics().stringWidth(s) / 2.0;
        int size = f.getSize();
        for (int i = 6; i >= 1; i--) {
            g.setColor(alpha(glow, 22));
            for (int dx = -i; dx <= i; dx += i)
                for (int dy = -i; dy <= i; dy += i)
                    g.drawString(s, (float) (x + dx), (float) (baseY + dy));
        }
        g.setColor(new Color(0, 0, 0, 190));
        g.drawString(s, (float) x + 3f, (float) baseY + 3f);
        g.setPaint(new GradientPaint(0, (float) (baseY - size * 0.8), top, 0, (float) baseY, bottom));
        g.drawString(s, (float) x, (float) baseY);
    }

    static List<String> wrap(Graphics2D g, String text, double maxW) {
        List<String> lines = new ArrayList<>();
        FontMetrics fm = g.getFontMetrics();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            } else {
                cur = new StringBuilder(test);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines;
    }

    /** Nagsusulat ng talata na may word-wrap. Ibinabalik ang y pagkatapos ng huling linya. */
    static double paragraph(Graphics2D g, String s, Font f, Color c, double cx, double y, double maxW, double lineH, int align) {
        g.setFont(f);
        for (String line : wrap(g, s, maxW)) {
            text(g, line, f, c, cx, y, align);
            y += lineH;
        }
        return y;
    }

    // ===================== mga hugis at bahagi ng UI =====================

    static void panel(Graphics2D g, double x, double y, double w, double h, Color accent) {
        // may palugit na 10 pixel sa paligid para sa glow; naka-cache dahil hindi nagbabago ang itsura
        Cache.draw(g, "panel" + accent.getRGB(), x - 10, y - 10, w + 20, h + 20, ig -> {
            ig.translate(10, 10);
            RoundRectangle2D r = new RoundRectangle2D.Double(0, 0, w, h, 24, 24);
            ig.setColor(alpha(accent, 40));
            ig.fill(new RoundRectangle2D.Double(-5, -5, w + 10, h + 10, 30, 30));
            ig.setPaint(new GradientPaint(0, 0, new Color(30, 20, 56, 238), 0, (float) h, new Color(10, 8, 26, 240)));
            ig.fill(r);
            ig.setColor(alpha(accent, 210));
            ig.setStroke(new BasicStroke(2.2f));
            ig.draw(r);
            ig.setColor(alpha(GOLD, 70));
            ig.setStroke(new BasicStroke(1f));
            ig.draw(new RoundRectangle2D.Double(6, 6, w - 12, h - 12, 18, 18));
        });
    }

    static void button(Graphics2D g, Button b, boolean hover) {
        if (b.style == 9) return; // hit area lang, iginuguhit ng ibang screen
        if (b.hoverAmt < 0.02 && b.pressAmt < 0.02) { // nakatigil na button: naka-cache ang itsura
            Cache.draw(g, "btn|" + b.style + "|" + b.label + "|" + b.enabled + "|" + b.small, b.x - 10, b.y - 10, b.w + 20, b.h + 20, ig -> {
                ig.translate(10 - b.x, 10 - b.y);
                buttonLive(ig, b, false);
            });
            return;
        }
        buttonLive(g, b, hover);
    }

    private static void buttonLive(Graphics2D g, Button b, boolean hover) {
        boolean on = b.enabled;
        double ha = on ? b.hoverAmt : 0;
        hover = ha > 0.45;
        double grow = 3.5 * ha - 4 * b.pressAmt;   // lumalaki sa hover, lumiliit nang kaunti kapag pinindot
        double x = b.x - grow, y = b.y - grow, w = b.w + grow * 2, h = b.h + grow * 2;
        double arc = b.small ? 14 : 22;
        Color a = b.accent, top, bottom, edge, label;
        switch (b.style) {
            case 1: top = hover ? new Color(60, 150, 210) : new Color(30, 90, 160); bottom = new Color(10, 30, 80); edge = new Color(110, 235, 255); label = Color.WHITE; break;
            case 2: top = hover ? new Color(120, 126, 164) : new Color(88, 92, 124); bottom = new Color(40, 44, 70); edge = new Color(170, 176, 210); label = new Color(236, 236, 248); break;
            case 3: top = hover ? new Color(60, 180, 110) : new Color(30, 130, 80); bottom = new Color(10, 60, 40); edge = new Color(140, 255, 180); label = Color.WHITE; break;
            case 4: top = hover ? new Color(200, 60, 60) : new Color(150, 36, 40); bottom = new Color(70, 12, 20); edge = new Color(255, 150, 140); label = Color.WHITE; break;
            default: top = hover ? new Color(125, 82, 190) : new Color(80, 52, 128); bottom = new Color(30, 18, 62); edge = alpha(a, hover ? 255 : 190); label = hover ? Color.WHITE : GOLD;
        }
        Composite old = g.getComposite();
        if (!on) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        Shape shape;
        if (b.style == 1) { // may tulis na dulo sa magkabilang gilid
            Path2D p = new Path2D.Double();
            double t = Math.min(16, h / 2);
            p.moveTo(x + t, y); p.lineTo(x + w - t, y); p.lineTo(x + w, y + h / 2); p.lineTo(x + w - t, y + h); p.lineTo(x + t, y + h); p.lineTo(x, y + h / 2); p.closePath();
            shape = p;
        } else {
            shape = new RoundRectangle2D.Double(x, y, w, h, arc, arc);
        }
        if (ha > 0.02) {
            g.setColor(alpha(b.style == 1 ? new Color(90, 220, 255) : a, (int) (85 * ha)));
            g.fill(new RoundRectangle2D.Double(x - 5, y - 5, w + 10, h + 10, arc + 8, arc + 8));
        }
        g.setPaint(new GradientPaint((float) x, (float) y, top, (float) x, (float) (y + h), bottom));
        g.fill(shape);
        g.setColor(new Color(255, 255, 255, hover ? 62 : 36));
        g.fill(new RoundRectangle2D.Double(x + 4, y + 3, w - 8, h * 0.40, arc * 0.6, arc * 0.6));
        g.setColor(edge);
        g.setStroke(new BasicStroke(2f));
        g.draw(shape);
        if (b.label.equals("II")) { // icon ng pause
            g.setColor(hover ? Color.WHITE : GOLD);
            g.fill(new RoundRectangle2D.Double(x + w / 2 - 8, y + h / 2 - 9, 5.5, 18, 3, 3));
            g.fill(new RoundRectangle2D.Double(x + w / 2 + 2.5, y + h / 2 - 9, 5.5, 18, 3, 3));
        } else {
            int size = b.small ? 15 : (b.h < 40 ? 17 : 20);
            Font f = Ui.serif(Font.BOLD, size);
            g.setFont(f);
            while (g.getFontMetrics().stringWidth(b.label) > w - 22 && size > 11) {
                size--;
                f = Ui.serif(Font.BOLD, size);
                g.setFont(f);
            }
            text(g, b.label, f, label, x + w / 2, y + h / 2 + size * 0.34, 1);
        }
        g.setComposite(old);
    }

    static void buttons(Graphics2D g, GamePanel p) {
        for (Button b : p.buttons) button(g, b, b == p.hover);
    }

    static Path2D flame(double cx, double cy, double r) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - r);
        p.curveTo(cx + r * 0.3, cy - r * 0.45, cx + r * 0.9, cy - r * 0.2, cx + r * 0.75, cy + r * 0.35);
        p.curveTo(cx + r * 0.6, cy + r * 0.95, cx - r * 0.6, cy + r * 0.95, cx - r * 0.75, cy + r * 0.35);
        p.curveTo(cx - r * 0.85, cy - r * 0.2, cx - r * 0.3, cy - r * 0.45, cx, cy - r);
        p.closePath();
        return p;
    }

    static Path2D droplet(double cx, double cy, double r) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - r);
        p.curveTo(cx + r * 0.15, cy - r * 0.5, cx + r * 0.85, cy, cx + r * 0.85, cy + r * 0.35);
        p.curveTo(cx + r * 0.85, cy + r * 0.9, cx - r * 0.85, cy + r * 0.9, cx - r * 0.85, cy + r * 0.35);
        p.curveTo(cx - r * 0.85, cy, cx - r * 0.15, cy - r * 0.5, cx, cy - r);
        p.closePath();
        return p;
    }

    /** Simbolo ng elemento (apoy, hangin, tubig, lupa) na ginagamit sa bricks, boss, at menu. */
    static void icon(Graphics2D g, Element e, double cx, double cy, double s, double t) {
        switch (e) {
            case FIRE: {
                double f = 1 + 0.07 * Math.sin(t * 9 + cx);
                g.setColor(new Color(255, 255, 255, 220));
                g.fill(flame(cx, cy, 9 * s * f));
                g.setColor(new Color(240, 90, 30, 235));
                g.fill(flame(cx, cy + 2 * s, 5 * s * f));
                break;
            }
            case ICE_WIND: {
                g.setColor(new Color(255, 255, 255, 240));
                g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int k = 0; k < 3; k++) {
                    double a = t * 0.4 + k * Math.PI / 3;
                    double dx = Math.cos(a) * 8 * s, dy = Math.sin(a) * 8 * s;
                    g.draw(new Line2D.Double(cx - dx, cy - dy, cx + dx, cy + dy));
                }
                g.fill(new Ellipse2D.Double(cx - 1.8 * s, cy - 1.8 * s, 3.6 * s, 3.6 * s));
                break;
            }
            case WATER: {
                g.setColor(new Color(255, 255, 255, 235));
                g.fill(droplet(cx, cy, 8.5 * s));
                g.setColor(new Color(20, 150, 120, 220));
                g.fill(new Ellipse2D.Double(cx - 3.2 * s, cy + 0.5 * s, 3 * s, 4 * s));
                break;
            }
            default: {
                Path2D hex = new Path2D.Double();
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI / 3 * i;
                    double px = cx + Math.cos(a) * 8.5 * s, py = cy + Math.sin(a) * 7 * s;
                    if (i == 0) hex.moveTo(px, py); else hex.lineTo(px, py);
                }
                hex.closePath();
                g.setColor(new Color(110, 70, 8, 190));
                g.fill(hex);
                g.setColor(new Color(255, 240, 170, 200));
                g.setStroke(new BasicStroke((float) (1.2 * s)));
                g.draw(hex);
                g.draw(new Line2D.Double(cx - 4 * s, cy - 3 * s, cx + 1 * s, cy + 1 * s));
                break;
            }
        }
    }

    /** Hugis-hiyas. lit=false ay madilim (hindi pa nakukuha). */
    static void gem(Graphics2D g, double cx, double cy, double r, Element e, boolean lit) {
        Color light = lit ? e.light : new Color(90, 85, 110);
        Color main = lit ? e.main : new Color(50, 46, 70);
        if (lit) {
            g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) (r * 2.4), new float[]{0f, 1f},
                    new Color[]{alpha(e.main, 120), alpha(e.main, 0)}));
            g.fill(new Ellipse2D.Double(cx - r * 2.4, cy - r * 2.4, r * 4.8, r * 4.8));
        }
        Path2D d = new Path2D.Double();
        d.moveTo(cx, cy - r);
        d.lineTo(cx + r * 0.85, cy);
        d.lineTo(cx, cy + r * 1.15);
        d.lineTo(cx - r * 0.85, cy);
        d.closePath();
        g.setPaint(new GradientPaint((float) cx, (float) (cy - r), light, (float) cx, (float) (cy + r * 1.15), main));
        g.fill(d);
        g.setColor(new Color(255, 255, 255, lit ? 190 : 70));
        g.setStroke(new BasicStroke(1f));
        g.draw(d);
        g.draw(new Line2D.Double(cx - r * 0.85, cy, cx + r * 0.85, cy));
        g.draw(new Line2D.Double(cx, cy - r, cx, cy + r * 1.15));
    }

    /** Sagisag ng laro: ginintuang singsing, bituin, at apat na umiikot na hiyas. */
    static void emblem(Graphics2D g, double cx, double cy, double r, double t) {
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) (r * 1.9), new float[]{0f, 1f},
                new Color[]{new Color(190, 140, 255, 120), new Color(190, 140, 255, 0)}));
        g.fill(new Ellipse2D.Double(cx - r * 1.9, cy - r * 1.9, r * 3.8, r * 3.8));
        g.setColor(alpha(GOLD, 160));
        g.setStroke(new BasicStroke(2.2f));
        g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(alpha(GOLD, 70));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Ellipse2D.Double(cx - r * 0.72, cy - r * 0.72, r * 1.44, r * 1.44));
        Path2D star = new Path2D.Double();
        for (int i = 0; i < 8; i++) {
            double a = t * 0.3 + Math.PI / 4 * i - Math.PI / 2;
            double rr = i % 2 == 0 ? r * 0.55 : r * 0.17;
            double px = cx + Math.cos(a) * rr, py = cy + Math.sin(a) * rr;
            if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
        }
        star.closePath();
        g.setPaint(new GradientPaint((float) cx, (float) (cy - r * 0.5), Color.WHITE, (float) cx, (float) (cy + r * 0.5), new Color(240, 170, 60)));
        g.fill(star);
        Element[] es = {Element.FIRE, Element.ICE_WIND, Element.WATER, Element.EARTH};
        for (int i = 0; i < 4; i++) {
            double a = t * 0.6 + i * Math.PI / 2;
            gem(g, cx + Math.cos(a) * r, cy + Math.sin(a) * r, r * 0.19, es[i], true);
        }
    }

    // ===================== background =====================

    /** Gumagawa ng background na may madilim na kulay ng kaharian, nebula, at mga tore. theme -1 = menu. */
    static BufferedImage makeBackground(int theme, int w) {
        BufferedImage img = new BufferedImage(w, Config.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        aa(g);
        Color top, bot, glow;
        switch (theme) {
            case 0: top = new Color(6, 18, 46); bot = new Color(22, 78, 120); glow = new Color(90, 210, 255); break;
            case 1: top = new Color(3, 26, 16); bot = new Color(20, 100, 52); glow = new Color(120, 255, 160); break;    // Adamya: berde
            case 2: top = new Color(28, 4, 8); bot = new Color(136, 22, 14); glow = new Color(255, 90, 50); break;         // Hatoria: pula
            case 3: top = new Color(40, 28, 6); bot = new Color(168, 120, 22); glow = new Color(255, 225, 100); break;     // Sapiro: dilaw
            default: top = new Color(12, 7, 38); bot = new Color(66, 26, 98); glow = new Color(200, 140, 255); break;
        }
        g.setPaint(new GradientPaint(0, 0, top, 0, Config.H, bot));
        g.fillRect(0, 0, w, Config.H);
        Random r = new Random(theme * 31L + 7);
        for (int i = 0; i < 8 + w / 200; i++) { // nebula
            double bx = r.nextDouble() * w, by = r.nextDouble() * Config.H * 0.8, br = 120 + r.nextDouble() * 200;
            g.setPaint(new RadialGradientPaint((float) bx, (float) by, (float) br, new float[]{0f, 1f},
                    new Color[]{alpha(glow, 34), alpha(glow, 0)}));
            g.fill(new Ellipse2D.Double(bx - br, by - br, br * 2, br * 2));
        }
        if (theme >= 0) {
            Scenery.paint(g, theme, w, Config.H, r); // detalyadong tanawin ng kaharian
        } else {
            // malayong bundok
            Path2D far = new Path2D.Double();
            far.moveTo(0, Config.H);
            for (int x = 0; x <= w; x += 32) far.lineTo(x, Config.H - (110 + 55 * Math.sin(x * 0.018 + theme) + r.nextInt(40)));
            far.lineTo(w, Config.H);
            far.closePath();
            g.setColor(alpha(top.darker(), 150));
            g.fill(far);
            // mga tore at kristal sa harapan
            for (int i = 0; i * 76 < w; i++) {
                double bx = i * 76 + r.nextInt(26), bh = 60 + r.nextInt(120);
                Path2D sp = new Path2D.Double();
                sp.moveTo(bx, Config.H);
                sp.lineTo(bx + 8, Config.H - bh * 0.78);
                sp.lineTo(bx + 16, Config.H - bh);
                sp.lineTo(bx + 24, Config.H - bh * 0.78);
                sp.lineTo(bx + 34, Config.H);
                sp.closePath();
                g.setColor(alpha(top.darker().darker(), 225));
                g.fill(sp);
                g.setColor(alpha(glow, 60));
                g.fill(new Ellipse2D.Double(bx + 13, Config.H - bh - 3, 6, 6));
            }
        }
        g.setPaint(new GradientPaint(0, Config.H - 150, alpha(glow, 0), 0, Config.H, alpha(glow, 70)));
        g.fillRect(0, Config.H - 150, w, 150);
        if (theme == -1) { // ulap-ulap sa ibaba ng menu
            g.setPaint(new GradientPaint(0, 430, new Color(200, 180, 255, 0), 0, Config.H, new Color(190, 170, 255, 70)));
            g.fillRect(0, 430, w, Config.H - 430);
        }
        g.dispose();
        return img;
    }

    static void stars(Graphics2D g, GamePanel p) {
        for (double[] s : p.stars) {
            int a = (int) (120 + 110 * Math.sin(p.time * 2 + s[3]));
            g.setColor(new Color(255, 255, 255, Math.max(30, Math.min(255, a))));
            double x = s[0] / Config.W * LW - OX; // ikalat ang mga bituin sa buong lapad ng screen
            g.fillRect((int) x, (int) s[1], Math.max(1, (int) Math.round(s[2])), Math.max(1, (int) Math.round(s[2])));
        }
    }

    /** Iginuguhit ang background ng kaharian na sumasakop sa buong lapad ng screen. */
    static void bg(Graphics2D g, GamePanel p, int theme) {
        BufferedImage img = p.background(theme);
        Cache.draw(g, "bg" + theme + "#" + img.getWidth(), Config.W / 2.0 - img.getWidth() / 2.0, 0, img.getWidth(), Config.H, true,
                ig -> ig.drawImage(img, 0, 0, null));
    }

    static void backdrop(Graphics2D g, GamePanel p, int theme) {
        bg(g, p, theme);
        stars(g, p);
    }

    // ===================== ang pamagat na gawa sa tanso at hiyas =====================

    /** Hiyas na may facet (para sa pamagat). */
    static void gemC(Graphics2D g, double cx, double cy, double r, Color light, Color main, Color dark) {
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) (r * 2.3), new float[]{0f, 1f},
                new Color[]{alpha(main, 110), alpha(main, 0)}));
        g.fill(new Ellipse2D.Double(cx - r * 2.3, cy - r * 2.3, r * 4.6, r * 4.6));
        Path2D d = new Path2D.Double();
        d.moveTo(cx, cy - r); d.lineTo(cx + r * 0.78, cy - r * 0.25); d.lineTo(cx + r * 0.52, cy + r * 0.85);
        d.lineTo(cx - r * 0.52, cy + r * 0.85); d.lineTo(cx - r * 0.78, cy - r * 0.25); d.closePath();
        g.setPaint(new GradientPaint((float) cx, (float) (cy - r), light, (float) cx, (float) (cy + r), dark));
        g.fill(d);
        g.setColor(alpha(light, 230));
        g.setStroke(new BasicStroke((float) Math.max(1, r * 0.1)));
        g.draw(d);
        // mga facet
        g.setColor(new Color(255, 255, 255, 120));
        g.draw(new Line2D.Double(cx - r * 0.78, cy - r * 0.25, cx + r * 0.78, cy - r * 0.25));
        g.draw(new Line2D.Double(cx, cy - r, cx - r * 0.25, cy - r * 0.25));
        g.draw(new Line2D.Double(cx, cy - r, cx + r * 0.25, cy - r * 0.25));
        g.setColor(alpha(main, 170));
                Path2D hi = new Path2D.Double();
        hi.moveTo(cx - r * 0.5, cy - r * 0.35); hi.lineTo(cx - r * 0.1, cy - r * 0.8); hi.lineTo(cx + r * 0.05, cy - r * 0.35); hi.closePath();
        g.setColor(new Color(255, 255, 255, 150));
        g.fill(hi);
    }

    private static final Color[][] GEM_SET = {
            {new Color(190, 240, 255), new Color(40, 160, 255), new Color(10, 60, 170)},
            {new Color(200, 255, 220), new Color(30, 200, 110), new Color(8, 90, 50)},
            {new Color(255, 190, 190), new Color(240, 40, 50), new Color(120, 8, 20)},
            {new Color(235, 200, 255), new Color(160, 70, 240), new Color(70, 16, 140)},
            {new Color(255, 240, 180), new Color(230, 170, 40), new Color(130, 80, 8)}};

    /**
     * Ang pamagat na "GEM BREAKERS": mga letrang parang tanso at bato na may bevel,
     * mga hiyas na nakabaon, at ginintuang palamuti sa ilalim. Ibinabalik ang ilalim na y.
     */
    static double gemTitle(Graphics2D g, double cx, double top, double s, double t) {
        // iginuguhit nang isang beses sa cache (mabigat ang mga letrang tanso), tapos kinokopya na lang sa bawat frame
        String key = "title" + s;
        Cache.draw(g, key, cx - 380, top - 16, 760, 330 * s + 40, ig -> titleBottom.put(key, gemTitleRaw(ig, 380, 16, s, 0)));
        Double bottom = titleBottom.get(key);
        return bottom == null ? top + 220 * s : bottom - 16 + top;
    }

    private static final java.util.HashMap<String, Double> titleBottom = new java.util.HashMap<>();

    private static double gemTitleRaw(Graphics2D g, double cx, double top, double s, double t) {
        String[] lines = {"GEM", "BREAKERS"};
        int[] sizes = {(int) (88 * s), (int) (72 * s)};
        double y = top;
        double[] baseY = new double[2];
        Shape[] shapes = new Shape[2];
        java.awt.font.FontRenderContext frc = g.getFontRenderContext();
        java.awt.font.GlyphVector[] gvs = new java.awt.font.GlyphVector[2];
        double[] xs = new double[2];
        for (int i = 0; i < 2; i++) {
            Font f = serif(Font.BOLD, sizes[i]);
            gvs[i] = f.createGlyphVector(frc, lines[i]);
            Rectangle2D vb = gvs[i].getVisualBounds();
            xs[i] = cx - vb.getWidth() / 2 - vb.getX();
            baseY[i] = y + sizes[i] * 0.78;
            shapes[i] = gvs[i].getOutline((float) xs[i], (float) baseY[i]);
            y = baseY[i] + sizes[i] * (i == 0 ? 0.16 : 0.0);
        }
        // bundok na bato sa likod ng "GEM"
        Rectangle2D gb = shapes[0].getBounds2D();
        double px = cx, pyBase = gb.getY() + gb.getHeight() * 0.12;
        Path2D peak = new Path2D.Double();
        peak.moveTo(px - 74 * s, pyBase + 20 * s); peak.lineTo(px - 36 * s, pyBase - 16 * s); peak.lineTo(px - 14 * s, pyBase - 2 * s);
        peak.lineTo(px + 4 * s, pyBase - 52 * s); peak.lineTo(px + 40 * s, pyBase - 10 * s); peak.lineTo(px + 74 * s, pyBase + 20 * s); peak.closePath();
        g.setPaint(new GradientPaint((float) px, (float) (pyBase - 52 * s), new Color(210, 190, 170, 230), (float) px, (float) (pyBase + 20 * s), new Color(90, 70, 70, 120)));
        g.fill(peak);
        g.setColor(new Color(255, 245, 225, 160));
        g.setStroke(new BasicStroke((float) (1.6 * s)));
        g.draw(peak);
        for (int i = 0; i < 2; i++) drawBronze(g, shapes[i], s, t);
        // mga hiyas na nakabaon sa mga letra ng BREAKERS
        Rectangle2D bb = shapes[1].getBounds2D();
        int[] letter = {0, 1, 2, 4, 5, 6};
        int[] colorOf = {0, 0, 0, 1, 4, 3};
        for (int k = 0; k < letter.length; k++) {
            Rectangle2D gl = gvs[1].getGlyphVisualBounds(letter[k]).getBounds2D();
            double gx = xs[1] + gl.getCenterX(), gy = baseY[1] + gl.getCenterY();
            double r = (k == 4 ? 7 : 9) * s;
            if (k == 4) { // gintong rune sa "K"
                g.setColor(new Color(250, 200, 80));
                g.setStroke(new BasicStroke((float) (2 * s)));
                g.draw(new Line2D.Double(gx - 6 * s, gy - 6 * s, gx + 6 * s, gy + 6 * s));
                g.draw(new Line2D.Double(gx + 6 * s, gy - 6 * s, gx - 6 * s, gy + 6 * s));
            } else {
                Color[] c = GEM_SET[colorOf[k]];
                gemC(g, gx, gy, r, c[0], c[1], c[2]);
            }
        }
        // malalaking hiyas sa magkabilang gilid ng "GEM"
        double l = gb.getX(), rt = gb.getMaxX(), gt = gb.getY();
        double[][] big = {{l - 6 * s, gt + 8 * s, 22 * s, 2}, {l - 38 * s, gt + 40 * s, 10 * s, 0}, {rt + 6 * s, gt + 12 * s, 20 * s, 1}, {rt + 38 * s, gt + 38 * s, 11 * s, 3}};
        for (double[] b : big) {
            g.setColor(new Color(96, 70, 46));
            g.fill(new Ellipse2D.Double(b[0] - b[2] * 1.25, b[1] - b[2] * 1.25, b[2] * 2.5, b[2] * 2.5));
            g.setColor(new Color(190, 150, 90, 200));
            g.setStroke(new BasicStroke((float) (2 * s)));
            g.draw(new Ellipse2D.Double(b[0] - b[2] * 1.25, b[1] - b[2] * 1.25, b[2] * 2.5, b[2] * 2.5));
            Color[] c = GEM_SET[(int) b[3]];
            gemC(g, b[0], b[1], b[2], c[0], c[1], c[2]);
        }
        // pangalawang pamagat at palamuti
        double sy = bb.getMaxY() + 44 * s;
        Font sf = serif(Font.BOLD, (int) (32 * s));
        Shape sub = sf.createGlyphVector(frc, "THE ENCANTADIA QUEST").getOutline();
        Rectangle2D sbb = sub.getBounds2D();
        AffineTransform keep = g.getTransform();
        g.translate(cx - sbb.getCenterX(), sy);
        g.setStroke(new BasicStroke((float) (4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(40, 22, 8, 230));
        g.draw(sub);
        g.setPaint(new GradientPaint(0, (float) (sbb.getY()), new Color(255, 236, 170), 0, (float) (sbb.getMaxY()), new Color(196, 132, 44)));
        g.fill(sub);
        g.setTransform(keep);
        double fy = sy + 18 * s;
        g.setColor(new Color(236, 190, 90));
        g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int side = -1; side <= 1; side += 2) {
            Path2D c = new Path2D.Double();
            c.moveTo(cx + side * 30 * s, fy + 4 * s);
            c.curveTo(cx + side * 80 * s, fy + 12 * s, cx + side * 120 * s, fy - 6 * s, cx + side * 180 * s, fy + 2 * s);
            g.draw(c);
            Path2D curl = new Path2D.Double();
            curl.moveTo(cx + side * 180 * s, fy + 2 * s);
            curl.curveTo(cx + side * 192 * s, fy - 4 * s, cx + side * 198 * s, fy + 8 * s, cx + side * 188 * s, fy + 10 * s);
            g.draw(curl);
            g.fill(new Ellipse2D.Double(cx + side * 62 * s - 2 * s, fy + 4 * s - 2 * s, 4 * s, 4 * s));
        }
        Path2D tip = new Path2D.Double();
        tip.moveTo(cx - 22 * s, fy + 3 * s); tip.quadTo(cx - 8 * s, fy + 24 * s, cx, fy + 28 * s); tip.quadTo(cx + 8 * s, fy + 24 * s, cx + 22 * s, fy + 3 * s);
        g.draw(tip);
        Color[] rc = GEM_SET[2];
        gemC(g, cx, fy + 12 * s, 9 * s, rc[0], rc[1], rc[2]);
        return fy + 30 * s;
    }

    /** Letra na parang tanso at bato: anino, balangkas, gradient, bevel, at kislap. */
    private static void drawBronze(Graphics2D g, Shape sh, double s, double t) {
        Rectangle2D bb = sh.getBounds2D();
        for (int w : new int[]{16, 10, 5}) { // glow
            g.setStroke(new BasicStroke((float) (w * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(255, 190, 80, w == 16 ? 20 : w == 10 ? 30 : 46));
            g.draw(sh);
        }
        AffineTransform keep = g.getTransform();
        g.translate(3 * s, 7 * s);
        g.setColor(new Color(0, 0, 0, 170));
        g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(sh);
        g.fill(sh);
        g.setTransform(keep);
        g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(52, 26, 12));
        g.draw(sh);
        g.setPaint(new LinearGradientPaint((float) bb.getX(), (float) bb.getY(), (float) bb.getX(), (float) bb.getMaxY(),
                new float[]{0f, 0.42f, 0.55f, 1f},
                new Color[]{new Color(252, 218, 146), new Color(200, 146, 80), new Color(158, 104, 56), new Color(92, 52, 28)}));
        g.fill(sh);
        Shape oldClip = g.getClip();
        g.clip(sh);
        g.setStroke(new BasicStroke((float) (4 * s)));
        g.translate(-1.8 * s, -1.8 * s);
        g.setColor(new Color(255, 240, 190, 200));
        g.draw(sh);
        g.translate(3.6 * s, 3.6 * s);
        g.setColor(new Color(46, 24, 10, 210));
        g.draw(sh);
        g.setTransform(keep);
        Random r = new Random((long) bb.getX());
        for (int i = 0; i < 220; i++) { // butil-butil na parang bato
            double x = bb.getX() + r.nextDouble() * bb.getWidth(), y = bb.getY() + r.nextDouble() * bb.getHeight();
            g.setColor(r.nextBoolean() ? new Color(40, 22, 10, 30 + r.nextInt(30)) : new Color(255, 230, 170, 20 + r.nextInt(25)));
            g.fill(new Ellipse2D.Double(x, y, (1 + r.nextInt(3)) * s, (1 + r.nextInt(2)) * s));
        }
        double sx = bb.getX() + ((t * 90) % (bb.getWidth() + 160)) - 80; // kumikislap na guhit
        g.setPaint(new LinearGradientPaint((float) (sx - 30), 0, (float) (sx + 30), 0, new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(255, 255, 255, 0), new Color(255, 255, 255, 80), new Color(255, 255, 255, 0)}));
        g.fill(new Rectangle2D.Double(sx - 30, bb.getY(), 60, bb.getHeight()));
        g.setClip(oldClip);
    }

    // ===================== mga ulap (intro) =====================

    /** Gumagawa ng malambot na ulap mula sa maraming magkakapatong na radial gradient. */
    static BufferedImage makeCloud(long seed, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        aa(g);
        Random r = new Random(seed);
        int puffs = 18;
        for (int i = 0; i < puffs; i++) {
            double t = i / (double) (puffs - 1);
            double cx = w * (0.14 + 0.72 * t) + r.nextGaussian() * w * 0.03;
            double cy = h * 0.64 - Math.sin(t * Math.PI) * h * 0.26 + r.nextGaussian() * h * 0.05;
            double rad = h * (0.2 + 0.17 * Math.sin(t * Math.PI)) * (0.8 + 0.4 * r.nextDouble());
            g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) rad, new float[]{0f, 0.72f, 1f},
                    new Color[]{new Color(255, 255, 255, 250), new Color(238, 232, 255, 235), new Color(215, 205, 245, 0)}));
            g.fill(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2, rad * 2));
        }
        // anino sa ilalim ng ulap (tumatama lang sa bahaging may kulay na)
        g.setComposite(AlphaComposite.SrcAtop);
        g.setPaint(new GradientPaint(0, h * 0.30f, new Color(140, 125, 210, 0), 0, h * 0.92f, new Color(70, 55, 150, 215)));
        g.fillRect(0, 0, w, h);
        g.dispose();
        return img;
    }

    /** Mga ulap na tumatakip sa buong screen bago magbukas ang laro, at humahawi pakaliwa/pakanan kapag binuksan. */
    static void clouds(Graphics2D g, GamePanel p) {
        double prog = p.cloudProgress, ease = prog * prog, w = LW, mid = w / 2;
        Composite old = g.getComposite();
        // maulap na hamog na tumatakip sa buong screen
        int mist = (int) (215 * (1 - prog));
        g.setPaint(new GradientPaint(0, 0, new Color(28, 20, 78, mist), 0, Config.H, new Color(88, 66, 150, mist)));
        g.fillRect(0, 0, (int) w + 1, Config.H);
        double shift = (w - Config.W) / 2; // ang mga ulap ay nakasentro sa gitna ng screen
        for (int layer = 0; layer < 2; layer++) {
            for (Cloud c : p.clouds) {
                if (c.front != (layer == 1)) continue;
                double sway = Math.sin(p.time * c.speed + c.phase) * (c.front ? 34 : 20);
                double bx = c.x + shift - 640;
                int dir = bx < mid ? -1 : 1;
                double x = bx + sway + dir * ease * (mid + 500) * (c.front ? 1.0 : 0.8);
                double y = c.y - ease * 90;
                if (x + c.img.getWidth() / 2.0 < 0 || x - c.img.getWidth() / 2.0 > w) continue; // nasa labas ng screen
                float a = (float) Math.max(0, Math.min(1, 1 - Math.pow(prog, 1.4)));
                if (!c.front) a *= 0.8f;
                if (a <= 0.01f) continue;
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
                g.drawImage(c.img, (int) (x - c.img.getWidth() / 2.0), (int) (y - c.img.getHeight() / 2.0), null);
            }
        }
        g.setComposite(old);
        // logo sa ibabaw ng mga ulap (nawawala habang humahawi)
        double la = Math.max(0, 1 - prog * 2.6);
        if (la > 0.02) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) la));
            g.setPaint(new RadialGradientPaint((float) mid, 380f, 360f, new float[]{0f, 0.7f, 1f},
                    new Color[]{new Color(26, 10, 70, 225), new Color(26, 10, 70, 170), new Color(26, 10, 70, 0)}));
            g.fill(new Ellipse2D.Double(mid - 360, 20, 720, 720));
            gemTitle(g, mid, 110, 1.3, p.time);
            text(g, "Press F11 for fullscreen", new Font("SansSerif", Font.PLAIN, 13), new Color(220, 215, 245), mid, 640, 1);
            int pulse = (int) (170 + 85 * Math.sin(p.time * 4));
            glowText(g, "PRESS SPACE OR TAP TO ENTER ENCANTADIA", serif(Font.BOLD, 18),
                    new Color(255, 250, 215, Math.max(110, Math.min(255, pulse))), mid, 590);
            g.setComposite(old);
        }
    }

    // ===================== pangunahing render =====================

    static void render(Graphics2D g, GamePanel p) {
        AffineTransform full = g.getTransform();
        g.translate(OX, 0); // ang mga screen ay dinisenyo sa 640 na lapad at nakasentro sa malapad na screen
        switch (p.state) {
            case SPLASH: backdrop(g, p, -1); break;
            case LOGIN: case REGISTER: case EDIT_PROFILE: case DELETE_ACCOUNT: Screens.formScreen(g, p); break;
            case MAIN_MENU: Screens.menu(g, p); break;
            case LEADERBOARD: Screens.leaderboard(g, p); break;
            case MODE_SELECT: Screens.modeSelect(g, p); break;
            case HERO_SELECT: Screens.heroSelect(g, p); break;
            case WORLD_MAP: Screens.worldMap(g, p); break;
            case UPGRADES: Screens.upgrades(g, p); break;
            case HOW_TO_PLAY: howTo(g, p); break;
            case SETTINGS: Hud.settings(g, p); break;
            case PROFILE: profile(g, p); break;
            case STORY: case LEVEL_TRANSITION: Scenes.card(g, p); break;
            case PLAYING: case BOSS_FIGHT: game(g, p); break;
            case PAUSED: game(g, p); Hud.paused(g, p); break;
            case GAME_OVER: game(g, p); Hud.gameOver(g, p); break;
            case VICTORY: Hud.victory(g, p); break;
            default: break;
        }
        g.setTransform(full);
        if (p.cloudsActive) clouds(g, p); // ulap bago magbukas ang laro
        if (p.fade > 0) { // makinis na paglipat sa pagitan ng mga screen
            g.setColor(new Color(0, 0, 0, (int) (255 * Math.min(1, p.fade))));
            g.fillRect(0, 0, (int) LW + 1, Config.H);
        }
    }

    // ===================== mga screen =====================

    static void howTo(Graphics2D g, GamePanel p) {
        backdrop(g, p, -1);
        panel(g, 22, 56, 596, 684, GOLD);
        glowText(g, "HOW TO PLAY", Ui.serif(Font.BOLD, 34), GOLD, Config.W / 2.0, 104);
        Font head = Ui.serif(Font.BOLD, 19), body = new Font("SansSerif", Font.PLAIN, 14);
        double y = 138;
        text(g, "CONTROLS", head, new Color(150, 220, 255), 48, y, 0);
        String[][] keys = {{"LEFT / A", "Move the paddle left"}, {"RIGHT / D", "Move the paddle right"},
                {"SPACE or TAP", "Release the Brilyante"}, {"MOUSE or TOUCH DRAG", "Move the paddle"},
                {"ESC", "Pause the game or skip the story"}, {"R", "Rise again after Game Over"}};
        for (String[] k : keys) {
            y += 21;
            text(g, k[0], new Font("SansSerif", Font.BOLD, 14), GOLD, 62, y, 0);
            text(g, k[1], body, INK, 250, y, 0);
        }
        y += 34;
        text(g, "ELEMENTAL BRICKS", head, new Color(150, 220, 255), 48, y, 0);
        Element[] es = {Element.FIRE, Element.ICE_WIND, Element.WATER, Element.EARTH};
        String[] ds = {"Fire: burns one random neighboring brick.", "Wind: slows the Brilyante for 3 seconds.",
                "Water: bonus energy, may start a chain reaction.", "Earth: needs three strikes. Watch the cracks!"};
        for (int i = 0; i < 4; i++) {
            y += 30;
            gem(g, 72, y - 5, 8, es[i], true);
            text(g, ds[i], body, INK, 98, y, 0);
        }
        y += 34;
        text(g, "POWER CRYSTALS", head, new Color(150, 220, 255), 48, y, 0);
        y += 24;
        text(g, "Purple: Three Gems split the Brilyante into three.", body, INK, 62, y, 0);
        y += 22;
        text(g, "Gold: Sang'gre Shield saves one fallen Brilyante.", body, INK, 62, y, 0);
        y += 34;
        text(g, "COMBO", head, new Color(150, 220, 255), 48, y, 0);
        y = paragraph(g, "Break 5 / 10 / 15 bricks in a row to raise your multiplier to x2 / x3 / x4. The streak ends if you wait too long or lose the Brilyante.",
                body, INK, 62, y + 24, 520, 20, 0);
        y += 14;
        text(g, "GUARDIANS", head, new Color(150, 220, 255), 48, y, 0);
        paragraph(g, "Every third level an Elemental Guardian blocks your path. Strike it until its health bar is empty, and watch out for the moving obstacles.",
                body, INK, 62, y + 24, 520, 20, 0);
        buttons(g, p);
    }

    static void profile(Graphics2D g, GamePanel p) {
        backdrop(g, p, -1);
        panel(g, 70, 90, 500, 620, GOLD);
        glowText(g, "SANG'GRE PROFILE", Ui.serif(Font.BOLD, 34), GOLD, Config.W / 2.0, 150);
        Account a = p.accounts.getCurrent();
        if (a != null) {
            Font lab = new Font("SansSerif", Font.BOLD, 15), val = new Font("SansSerif", Font.PLAIN, 15);
            boolean guest = p.accounts.isGuest();
            String[][] rows = {{"Sang'gre Name", a.getDisplayName()}, {"Username", guest ? "Guest (not saved)" : a.getUsername()},
                    {"High Score", String.format("%,d", a.getHighScore())}, {"Furthest Level", a.getBestLevel() + " of " + Config.TOTAL_LEVELS},
                    {"Quests Started", String.valueOf(a.getGamesPlayed())}, {"Bricks Broken", String.format("%,d", a.getBricksBroken())},
                    {"Endless Best Wave", String.valueOf(a.getEndlessWave())}, {"Endless Best Score", String.format("%,d", a.getEndlessScore())}};
            double y = 200;
            for (String[] r : rows) {
                text(g, r[0], lab, new Color(150, 220, 255), 110, y, 0);
                text(g, r[1], val, INK, 530, y, 2);
                g.setColor(alpha(GOLD, 40));
                g.draw(new Line2D.Double(104, y + 9, 536, y + 9));
                y += 28;
            }
            if (guest) {
                paragraph(g, "You are playing as a guest. Your progress is lost when you close the game. Create an account to keep your high score.",
                        new Font("SansSerif", Font.PLAIN, 13), new Color(255, 225, 150), Config.W / 2.0, 428, 400, 19, 1);
            }
        }
        buttons(g, p);
    }

    static void game(Graphics2D g, GamePanel p) {
        int realm = LevelManager.realmOf(p.level);
        Element re = LevelManager.REALM_ELEMENT[realm];
        backdrop(g, p, realm);
        Hud.ambient(g, p, realm);   // atmosphere ng kaharian: baga, bula, alitaptap, o ulap
        Hud.sidePanels(g, p);       // sa malapad na screen: impormasyon sa mga gilid
        AffineTransform old = g.getTransform();
        if (p.shake > 0.3) g.translate((p.rnd.nextDouble() - 0.5) * p.shake, (p.rnd.nextDouble() - 0.5) * p.shake);
        // mga gilid ng playfield
        g.setColor(alpha(re.main, 90));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Line2D.Double(1.5, Config.HUD_HEIGHT, 1.5, Config.H));
        g.draw(new Line2D.Double(Config.W - 1.5, Config.HUD_HEIGHT, Config.W - 1.5, Config.H));
        for (Brick b : p.bricks) if (b.isAlive() && !(b instanceof BossBrick)) b.draw(g, p.time);
        for (MovingObstacle o : p.obstacles) o.draw(g, p.time);
        if (p.boss != null && p.boss.isAlive()) p.boss.draw(g, p.time);
        if (p.shieldCharges > 0) { // panangga sa ibaba (mas makapal kapag mas maraming charge)
            double sy = Config.H - 36;
            Path2D wave = new Path2D.Double();
            wave.moveTo(0, sy + 8);
            for (int x = 0; x <= Config.W; x += 16) wave.lineTo(x, sy + 3 * Math.sin(p.time * 6 + x * 0.05));
            wave.lineTo(Config.W, sy + 8);
            wave.closePath();
            g.setPaint(new GradientPaint(0, (float) (sy - 14), alpha(GOLD, 0), 0, (float) (sy + 8), alpha(GOLD, 200)));
            g.fill(new Rectangle2D.Double(0, sy - 14, Config.W, 22));
            g.setColor(new Color(255, 245, 190, 230));
            g.fill(wave);
            for (int i = 1; i < p.shieldCharges; i++) {
                g.setColor(new Color(255, 245, 190, 150 - i * 30));
                g.draw(new Line2D.Double(0, sy - 6 * i, Config.W, sy - 6 * i));
            }
        }
        for (Hazard h : p.hazards) h.draw(g, p.time);
        for (PowerUp u : p.powerUps) u.draw(g, p.time);
        p.paddle.draw(g, p.time, re);
        for (Ball b : p.balls) b.draw(g, re, p.slowTimer > 0, p.time);
        for (Particle pt : p.particles) pt.draw(g);
        for (FloatText f : p.floaters) {
            double a = Math.min(1, f.life / 25.0);
            text(g, f.text, new Font("SansSerif", Font.BOLD, f.size), alpha(f.color, (int) (255 * a)), f.x, f.y, 1);
        }
        g.setTransform(old);
        Hud.hud(g, p);
        combo(g, p);
        hint(g, p);
        toasts(g, p);
        Hud.banner(g, p);
        if (p.state == GameState.PLAYING || p.state == GameState.BOSS_FIGHT) buttons(g, p);
    }

    static void combo(Graphics2D g, GamePanel p) {
        if (p.combo < 2) return;
        int m = p.multiplier();
        Color c = m >= 4 ? new Color(255, 120, 255) : m == 3 ? new Color(255, 160, 70) : m == 2 ? new Color(255, 225, 100) : new Color(200, 235, 255);
        double pulse = 1 + 0.04 * Math.sin(p.time * 10);
        glowText(g, "COMBO x" + m, Ui.serif(Font.BOLD, (int) (30 * pulse)), c, 112, 668);
        text(g, p.combo + " BRICKS IN A ROW", new Font("SansSerif", Font.BOLD, 12), Color.WHITE, 112, 688, 1);
        double frac = Math.max(0, Math.min(1, p.comboTimer / Config.COMBO_TIMEOUT));
        g.setColor(new Color(0, 0, 0, 150));
        g.fill(new RoundRectangle2D.Double(52, 696, 120, 6, 6, 6));
        g.setColor(c);
        g.fill(new RoundRectangle2D.Double(52, 696, 120 * frac, 6, 6, 6));
    }

    static void hint(Graphics2D g, GamePanel p) {
        if (p.state != GameState.PLAYING && p.state != GameState.BOSS_FIGHT) return;
        boolean waiting = false;
        for (Ball b : p.balls) if (b.stuck) waiting = true;
        if (!waiting) return;
        int a = (int) (170 + 85 * Math.sin(p.time * 5));
        glowText(g, "PRESS SPACE OR TAP TO RELEASE THE BRILYANTE", Ui.serif(Font.BOLD, 17), new Color(255, 235, 160, Math.max(0, Math.min(255, a))),
                Config.W / 2.0, p.paddle.getY() + 44);
        text(g, "Move with A / D, the arrow keys, or drag with mouse or finger", new Font("SansSerif", Font.PLAIN, 12), new Color(220, 215, 245),
                Config.W / 2.0, p.paddle.getY() + 62, 1);
    }

    static void toasts(Graphics2D g, GamePanel p) {
        Font f = Ui.serif(Font.BOLD, 16);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i < p.toasts.size(); i++) {
            Toast t = p.toasts.get(i);
            double a = Math.max(0, Math.min(1, Math.min((t.maxLife - t.life) * 5, t.life * 3)));
            double w = Math.min(Config.W - 20, fm.stringWidth(t.text) + 36);
            double x = (Config.W - w) / 2, y = 556 + i * 36 + (1 - a) * 10;
            g.setColor(new Color(10, 6, 28, (int) (190 * a)));
            g.fill(new RoundRectangle2D.Double(x, y, w, 30, 18, 18));
            g.setColor(alpha(t.color, (int) (230 * a)));
            g.setStroke(new BasicStroke(1.8f));
            g.draw(new RoundRectangle2D.Double(x, y, w, 30, 18, 18));
            g.setColor(new Color(255, 255, 255, (int) (255 * a)));
            g.drawString(t.text, (float) (x + (w - fm.stringWidth(t.text)) / 2), (float) (y + 21));
        }
    }

    static void dim(Graphics2D g, int alpha, Color tint) {
        g.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), alpha));
        g.fillRect((int) -OX, 0, (int) LW + 1, Config.H);
    }
}
