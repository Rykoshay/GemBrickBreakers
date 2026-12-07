import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;

/** Ang Brilyante (ang bolang gem). Gumagalaw ito gamit ang unit vector (dx, dy) at bilis na hawak ng GamePanel. */
class Ball {
    static final double RADIUS = 9;
    double x, y;
    double dx = 0, dy = -1;     // direksyon (laging haba 1)
    boolean stuck = true;       // nakadikit sa paddle hangga't hindi pa nilulunsad
    boolean lost = false;       // True kapag nahulog na sa ibaba
    final ArrayList<double[]> trail = new ArrayList<>();

    Ball(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** Ilulunsad ang bola; ang anggulo ay sa digri mula sa tuwid na pataas. */
    void launch(double angleDegrees) {
        double a = Math.toRadians(angleDegrees);
        dx = Math.sin(a);
        dy = -Math.cos(a);
        stuck = false;
    }

    /** Ibinabalik sa haba 1 ang direksyon para pare-pareho ang bilis. */
    void normalize() {
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len < 1e-9) { dx = 0; dy = -1; }
        else { dx /= len; dy /= len; }
    }

    /** Iniiwasan na halos pahalang ang galaw ng bola para hindi ito maipit sa walang katapusang pag-ikot. */
    void fixFlatAngle() {
        final double min = 0.30;
        if (Math.abs(dy) < min) {
            dy = (dy < 0 || dy == 0 ? -1 : 1) * min;
            dx = (dx < 0 ? -1 : 1) * Math.sqrt(1 - min * min);
        }
    }

    void recordTrail() {
        trail.add(new double[]{x, y});
        if (trail.size() > 14) trail.remove(0);
    }

    void draw(Graphics2D g, Element realm, boolean slowed, double t) {
        Color c = slowed ? Element.ICE_WIND.main : realm.light;
        // buntot ng bola
        for (int i = 0; i < trail.size(); i++) {
            double[] p = trail.get(i);
            float f = (i + 1f) / trail.size();
            double s = RADIUS * (0.35 + 0.8 * f);
            g.setColor(Ui.alpha(c, (int) (80 * f)));
            g.fill(new Ellipse2D.Double(p[0] - s, p[1] - s, s * 2, s * 2));
        }
        // glow sa paligid
        double ar = RADIUS * 2.8;
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) ar, new float[]{0f, 1f},
                new Color[]{Ui.alpha(c, 140), Ui.alpha(c, 0)}));
        g.fill(new Ellipse2D.Double(x - ar, y - ar, ar * 2, ar * 2));
        // katawan ng gem
        g.setPaint(new RadialGradientPaint((float) (x - 2.5), (float) (y - 3), (float) RADIUS, new float[]{0f, 0.45f, 1f},
                new Color[]{Color.WHITE, c, realm.main}));
        g.fill(new Ellipse2D.Double(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2));
        g.setColor(new Color(255, 255, 255, 200));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Ellipse2D.Double(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2));
        // kumikislap na krus
        double a = t * 2.0, l = RADIUS * 1.5;
        g.setColor(new Color(255, 255, 255, 150));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(x - Math.cos(a) * l, y - Math.sin(a) * l, x + Math.cos(a) * l, y + Math.sin(a) * l));
        g.draw(new Line2D.Double(x - Math.sin(a) * l, y + Math.cos(a) * l, x + Math.sin(a) * l, y - Math.cos(a) * l));
        if (slowed) {
            g.setColor(Ui.alpha(Element.ICE_WIND.light, 170));
            g.setStroke(new BasicStroke(1.6f));
            g.draw(new Ellipse2D.Double(x - RADIUS - 5, y - RADIUS - 5, (RADIUS + 5) * 2, (RADIUS + 5) * 2));
        }
    }
}

/** Ang Paddle ng Sang'gre. Nakapribado ang posisyon at laki (encapsulation). */
class Paddle {
    private double cx = Config.W / 2.0;
    private final double y = Config.H - 78;
    private final double w;
    private final double h = 16;
    private final double speed;
    private final Element skin;     // kulay ng nabiling paddle (null = karaniwan)
    double stun = 0;                // natitirang frames na nakatigil/mabagal dahil sa atake ng boss

    Paddle() {
        this(1.0, 1.0, null);
    }

    Paddle(double widthMul, double speedMul, Element skin) {
        this.w = Settings.paddleWidth() * widthMul;
        this.speed = 9.5 * speedMul;
        this.skin = skin;
    }

    double getCx() { return cx; }
    double getY() { return y; }
    double getW() { return w; }
    double getH() { return h; }

    /** Inililipat ang paddle pero hindi lalabas sa pader. */
    void setCenterX(double v) {
        cx = Math.max(w / 2 + 2, Math.min(Config.W - w / 2 - 2, v));
    }

    void move(double dir, double dt) {
        setCenterX(cx + dir * speed * (stun > 0 ? 0.35 : 1.0) * dt);
    }

    Rectangle2D.Double bounds() {
        return new Rectangle2D.Double(cx - w / 2, y, w, h);
    }

    void draw(Graphics2D g, double t, Element realm) {
        double x = cx - w / 2;
        // aura
        g.setColor(Ui.alpha(realm.main, 55));
        g.fill(new RoundRectangle2D.Double(x - 7, y - 5, w + 14, h + 12, 28, 28));
        // mga pakpak
        Path2D wl = new Path2D.Double();
        wl.moveTo(x + 6, y + h * 0.6); wl.lineTo(x - 14, y - 6); wl.lineTo(x + 20, y + 2); wl.closePath();
        Path2D wr = new Path2D.Double();
        wr.moveTo(x + w - 6, y + h * 0.6); wr.lineTo(x + w + 14, y - 6); wr.lineTo(x + w - 20, y + 2); wr.closePath();
        g.setColor(Ui.alpha(skin != null ? skin.light : realm.light, 215));
        g.fill(wl);
        g.fill(wr);
        // katawan na ginto
        RoundRectangle2D body = new RoundRectangle2D.Double(x, y, w, h, h, h);
        Color bodyTop = new Color(255, 242, 175), bodyBottom = new Color(150, 95, 20);
        if (skin == Element.FIRE) { bodyTop = new Color(255, 205, 120); bodyBottom = new Color(150, 30, 10); }
        else if (skin == Element.WATER) { bodyTop = new Color(190, 255, 240); bodyBottom = new Color(10, 110, 110); }
        else if (skin == Element.EARTH) { bodyTop = new Color(205, 232, 140); bodyBottom = new Color(80, 60, 20); }
        else if (skin == Element.ICE_WIND) { bodyTop = new Color(245, 250, 255); bodyBottom = new Color(100, 140, 190); }
        g.setPaint(new GradientPaint((float) x, (float) y, bodyTop, (float) x, (float) (y + h), bodyBottom));
        g.fill(body);
        g.setColor(new Color(255, 255, 255, 120));
        g.fill(new RoundRectangle2D.Double(x + 9, y + 2, w - 18, 4, 4, 4));
        g.setColor(new Color(105, 65, 10));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(body);
        // gem sa gitna
        double gy = y + h / 2, pulse = 0.6 + 0.4 * Math.sin(t * 4);
        Path2D gem = new Path2D.Double();
        gem.moveTo(cx, gy - 10); gem.lineTo(cx + 8, gy); gem.lineTo(cx, gy + 10); gem.lineTo(cx - 8, gy); gem.closePath();
        g.setPaint(new GradientPaint((float) cx, (float) (gy - 10), realm.light, (float) cx, (float) (gy + 10), realm.main));
        g.fill(gem);
        g.setColor(new Color(255, 255, 255, (int) (190 * pulse)));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(gem);
        if (stun > 0) { // nanginginig na kuryente habang naka-stun
            g.setColor(new Color(255, 255, 140, 220));
            g.setStroke(new BasicStroke(1.6f));
            for (int i = 0; i < 4; i++) {
                double sx = x + w * (0.1 + 0.8 * Math.abs(Math.sin(t * 17 + i * 2.1)));
                g.draw(new Line2D.Double(sx, y - 7, sx + 5 * Math.sin(t * 40 + i), y + h + 7));
            }
        }
        // apat na maliliit na hiyas ng elemento
        Element[] es = {Element.FIRE, Element.ICE_WIND, Element.WATER, Element.EARTH};
        double[] off = {-w * 0.36, -w * 0.22, w * 0.22, w * 0.36};
        for (int i = 0; i < 4; i++) {
            g.setColor(es[i].main);
            g.fill(new Ellipse2D.Double(cx + off[i] - 3, gy - 3, 6, 6));
            g.setColor(new Color(255, 255, 255, 170));
            g.fill(new Ellipse2D.Double(cx + off[i] - 1.5, gy - 2.5, 2, 2));
        }
    }
}

/** Power Crystal na nahuhulog at kailangang saluhin ng paddle. */
class PowerUp {
    static final double RADIUS = 15;
    final PowerType type;
    double x, y;
    boolean alive = true;

    PowerUp(PowerType type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    void update(double dt) {
        y += 2.6 * dt; // tuloy-tuloy na bilis ng pagbagsak
    }

    Rectangle2D.Double bounds() {
        return new Rectangle2D.Double(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
    }

    Color color() {
        return type == PowerType.MULTI_BALL ? new Color(200, 100, 255) : new Color(255, 215, 90);
    }

    void draw(Graphics2D g, double t) {
        Color c = color();
        double pulse = 0.5 + 0.5 * Math.sin(t * 6 + x);
        double ar = RADIUS * (2.1 + 0.3 * pulse);
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) ar, new float[]{0f, 1f},
                new Color[]{Ui.alpha(c, 150), Ui.alpha(c, 0)}));
        g.fill(new Ellipse2D.Double(x - ar, y - ar, ar * 2, ar * 2));
        // hugis kristal (hexagon)
        Path2D hex = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i + Math.PI / 6;
            double px = x + Math.cos(a) * RADIUS, py = y + Math.sin(a) * RADIUS;
            if (i == 0) hex.moveTo(px, py); else hex.lineTo(px, py);
        }
        hex.closePath();
        g.setPaint(new GradientPaint((float) x, (float) (y - RADIUS), Color.WHITE, (float) x, (float) (y + RADIUS), c));
        g.fill(hex);
        g.setColor(Ui.alpha(c.darker(), 230));
        g.setStroke(new BasicStroke(2f));
        g.draw(hex);
        // icon sa loob
        g.setColor(new Color(60, 20, 90));
        if (type == PowerType.MULTI_BALL) {
            g.fill(new Ellipse2D.Double(x - 2.5, y - 8, 5, 5));
            g.fill(new Ellipse2D.Double(x - 8, y + 1, 5, 5));
            g.fill(new Ellipse2D.Double(x + 3, y + 1, 5, 5));
        } else {
            Path2D sh = new Path2D.Double();
            sh.moveTo(x - 7, y - 7); sh.lineTo(x + 7, y - 7); sh.lineTo(x + 7, y + 1);
            sh.quadTo(x + 6, y + 7, x, y + 10); sh.quadTo(x - 6, y + 7, x - 7, y + 1); sh.closePath();
            g.setColor(new Color(120, 80, 0));
            g.fill(sh);
        }
    }
}

/** Isang piraso ng particle effect (kislap, singsing, o baga). */
class Particle {
    static final int SPARK = 0, RING = 1, EMBER = 2;
    double x, y, vx, vy, life, maxLife, size, maxRadius;
    Color color;
    int kind;

    Particle(int kind, double x, double y, double vx, double vy, double life, double size, Color color) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.size = size;
        this.color = color;
    }

    /** Ibinabalik ang false kapag tapos na ang buhay ng particle. */
    boolean update(double dt) {
        life -= dt;
        if (kind == SPARK) { vy += 0.09 * dt; vx *= 0.992; }
        else if (kind == EMBER) { vy -= 0.025 * dt; }
        x += vx * dt;
        y += vy * dt;
        return life > 0;
    }

    void draw(Graphics2D g) {
        double f = Math.max(0, life / maxLife);
        if (kind == RING) {
            double r = maxRadius * (1 - f);
            g.setStroke(new BasicStroke((float) (1 + 3 * f)));
            g.setColor(Ui.alpha(color, (int) (210 * f)));
            g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        } else {
            double s = size * (kind == EMBER ? f : 0.45 + 0.55 * f);
            g.setColor(Ui.alpha(color, (int) (255 * f)));
            g.fill(new Ellipse2D.Double(x - s, y - s, s * 2, s * 2));
        }
    }
}

/** Lumulutang na teksto (hal. "+200") sa posisyon ng nasirang brick. */
class FloatText {
    double x, y, life;
    final double maxLife = 55;
    final String text;
    final Color color;
    final int size;

    FloatText(String text, double x, double y, Color color, int size) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color;
        this.size = size;
        this.life = maxLife;
    }

    boolean update(double dt) {
        life -= dt;
        y -= 0.8 * dt;
        return life > 0;
    }
}

/** Maikling mensahe (notification) na lumilitaw sa gameplay. */
class Toast {
    final String text;
    final Color color;
    double life;
    final double maxLife;

    Toast(String text, Color color, double seconds) {
        this.text = text;
        this.color = color;
        this.life = seconds;
        this.maxLife = seconds;
    }
}

/** Gumagalaw na hadlang sa boss fight. Predictable ang galaw: pabalik-balik na pahalang. */
class MovingObstacle {
    double x, y, w = 100, h = 16, speed;
    int dir;
    final double minX, maxX;
    final Element element;

    MovingObstacle(Element element, double x, double y, double speed, int dir) {
        this.element = element;
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.dir = dir;
        this.minX = 14;
        this.maxX = Config.W - 14;
    }

    void update(double dt) {
        x += dir * speed * dt;
        if (x < minX) { x = minX; dir = 1; }
        if (x + w > maxX) { x = maxX - w; dir = -1; }
    }

    Rectangle2D.Double bounds() {
        return new Rectangle2D.Double(x, y, w, h);
    }

    void draw(Graphics2D g, double t) {
        Color m = element.main, l = element.light, d = element.dark;
        g.setColor(Ui.alpha(m, 60));
        g.fill(new RoundRectangle2D.Double(x - 5, y - 5, w + 10, h + 10, 18, 18));
        // nagliliyab na gilid sa itaas
        Path2D flame = new Path2D.Double();
        flame.moveTo(x, y + 2);
        int n = 10;
        for (int i = 0; i <= n; i++) {
            double px = x + w * i / n;
            double py = y - 3 - 4 * (0.5 + 0.5 * Math.sin(t * 9 + i * 1.3));
            flame.lineTo(px, i % 2 == 0 ? y + 1 : py);
        }
        flame.lineTo(x + w, y + 4);
        flame.closePath();
        g.setColor(Ui.alpha(l, 170));
        g.fill(flame);
        g.setPaint(new GradientPaint((float) x, (float) y, l, (float) x, (float) (y + h), d));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 12, 12));
        g.setColor(Ui.alpha(Color.WHITE, 90));
        g.fill(new RoundRectangle2D.Double(x + 4, y + 2, w - 8, 4, 4, 4));
        g.setColor(l);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 12, 12));
        Ui.icon(g, element, x + w / 2, y + h / 2, 0.75, t);
    }
}

/** Madilim na orb na ibinabagsak ng boss. Kapag tumama sa paddle, magiging mabagal ang paddle (stun). */
class Hazard {
    static final double RADIUS = 13;
    double x, y, vy;
    boolean alive = true;
    final Element element;

    Hazard(Element element, double x, double y, double vy) {
        this.element = element;
        this.x = x;
        this.y = y;
        this.vy = vy;
    }

    void update(double dt) {
        y += vy * dt;
    }

    Rectangle2D.Double bounds() {
        return new Rectangle2D.Double(x - RADIUS * 0.8, y - RADIUS * 0.8, RADIUS * 1.6, RADIUS * 1.6);
    }

    void draw(Graphics2D g, double t) {
        double pulse = 0.5 + 0.5 * Math.sin(t * 9 + x);
        double ar = RADIUS * (2.0 + 0.4 * pulse);
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) ar, new float[]{0f, 1f},
                new Color[]{Ui.alpha(element.main, 150), Ui.alpha(element.main, 0)}));
        g.fill(new Ellipse2D.Double(x - ar, y - ar, ar * 2, ar * 2));
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) RADIUS, new float[]{0f, 0.7f, 1f},
                new Color[]{new Color(5, 2, 12), new Color(25, 10, 40), element.dark}));
        g.fill(new Ellipse2D.Double(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2));
        g.setColor(Ui.alpha(element.light, 220));
        g.setStroke(new BasicStroke(1.8f));
        g.draw(new Ellipse2D.Double(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2));
        // buntot na paitaas
        g.setColor(Ui.alpha(element.main, 120));
        g.fill(new Ellipse2D.Double(x - 4, y - RADIUS - 12, 8, 14));
    }
}
