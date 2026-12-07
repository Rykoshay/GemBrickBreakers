import java.awt.*;
import java.awt.geom.*;

/**
 * Batayang klase ng lahat ng brick. Ang bawat elemental brick ay may sariling
 * epekto (polymorphism): onDamaged() kapag natamaan at onDestroyed() kapag nasira.
 */
abstract class Brick {
    protected final Element element;
    protected double x, y, w, h;
    protected final int row, col;      // posisyon sa grid (para sa pagsabog at chain reaction)
    private int hp;
    private final int maxHp;
    private boolean alive = true;
    private final int points;
    protected double flash;            // puting kislap kapag natamaan

    Brick(Element element, int row, int col, double x, double y, double w, double h, int hp, int points) {
        this.element = element;
        this.row = row;
        this.col = col;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.hp = hp;
        this.maxHp = hp;
        this.points = points;
    }

    int getHp() { return hp; }
    int getMaxHp() { return maxHp; }
    int getPoints() { return points; }
    boolean isAlive() { return alive; }
    Element getElement() { return element; }
    double centerX() { return x + w / 2; }
    double centerY() { return y + h / 2; }

    /** Pinapatay agad ang brick (ginagamit sa chain reaction at pagkatalo ng boss). */
    void kill() {
        hp = 0;
        alive = false;
    }

    /** Binabawasan ang HP. Ibinabalik ang true kung nasira na. Hindi na tatamaan ang patay na brick. */
    boolean damage(int amount) {
        if (!alive) return false;
        hp -= amount;
        flash = 1.0;
        if (hp <= 0) {
            hp = 0;
            alive = false;
            return true;
        }
        return false;
    }

    void update(double dt) {
        flash = Math.max(0, flash - 0.07 * dt);
    }

    /** Epekto kapag natamaan pero hindi pa nasisira (default: wala). */
    void onDamaged(GamePanel game) {}

    /** Epekto kapag nasira ang brick. */
    abstract void onDestroyed(GamePanel game);

    /** Susi ng cache ng sprite (isang larawan bawat uri at lagay ng brick). */
    String spriteKey() { return null; }

    /** Iginuguhit ang katawan at simbolo ng brick sa lohikal na kahon (0, 0, w, h). */
    void paintSprite(Graphics2D g) {}

    /** Naka-cache ang katawan ng brick; tanging ang kumikislap na glow at puting flash lang ang iginuguhit sa bawat frame. */
    void draw(Graphics2D g, double t) {
        double pulse = 0.5 + 0.5 * Math.sin(t * 2.5 + row * 0.7 + col * 0.45);
        Composite oldC = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.45 + 0.5 * pulse)));
        final Color auraColor = Ui.alpha(element.main, 80);
        final double bw = w, bh = h;
        Cache.draw(g, "aura-" + element + "-" + w + "x" + h, x - 3, y - 3, w + 6, h + 6, ig -> {
            ig.setColor(auraColor);
            ig.fill(new RoundRectangle2D.Double(0, 0, bw + 6, bh + 6, 12, 12));
        });
        g.setComposite(oldC);
        Cache.draw(g, spriteKey(), x, y, w, h, this::paintSprite);
        if (flash > 0) {
            g.setColor(new Color(255, 255, 255, (int) (170 * flash)));
            g.fill(new RoundRectangle2D.Double(x, y, w, h, 8, 8));
        }
    }

    /** Karaniwang katawan ng brick: gradient, kislap at gilid. */
    protected void paintBody(Graphics2D g) {
        RoundRectangle2D body = new RoundRectangle2D.Double(0, 0, w, h, 8, 8);
        g.setPaint(new GradientPaint(0, 0, element.light, 0, (float) h, element.dark));
        g.fill(body);
        g.setColor(new Color(255, 255, 255, 80));
        g.fill(new RoundRectangle2D.Double(3, 2, w - 6, h * 0.34, 6, 6));
        g.setColor(Ui.alpha(element.light, 210));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(body);
    }
}

/** Fire brick: isang tama lang, sumasabog at sinisira ang mga katabi. */
class FireBrick extends Brick {
    FireBrick(int row, int col, double x, double y) {
        super(Element.FIRE, row, col, x, y, Config.BRICK_W, Config.BRICK_H, 1, Config.FIRE_POINTS);
    }

    @Override
    void onDestroyed(GamePanel game) {
        game.fireExplosion(this);
    }

    @Override
    String spriteKey() {
        return "brick-FIRE";
    }

    @Override
    void paintSprite(Graphics2D g) {
        paintBody(g);
        Ui.icon(g, element, w / 2, h / 2, 1.0, 0);
    }
}

/** Ice/Wind brick: kapag nasira, bumabagal ang Brilyante nang ilang segundo. */
class IceWindBrick extends Brick {
    IceWindBrick(int row, int col, double x, double y) {
        super(Element.ICE_WIND, row, col, x, y, Config.BRICK_W, Config.BRICK_H, 1, Config.ICE_POINTS);
    }

    @Override
    void onDestroyed(GamePanel game) {
        game.windSlow(this);
    }

    @Override
    String spriteKey() {
        return "brick-ICE_WIND";
    }

    @Override
    void paintSprite(Graphics2D g) {
        paintBody(g);
        Ui.icon(g, element, w / 2, h / 2, 1.0, 0);
    }
}

/** Water brick: bonus na puntos at may tsansang magdulot ng chain reaction. */
class WaterBrick extends Brick {
    WaterBrick(int row, int col, double x, double y) {
        super(Element.WATER, row, col, x, y, Config.BRICK_W, Config.BRICK_H, 1, Config.WATER_POINTS);
    }

    @Override
    void onDestroyed(GamePanel game) {
        game.waterSurge(this);
    }

    @Override
    String spriteKey() {
        return "brick-WATER";
    }

    @Override
    void paintSprite(Graphics2D g) {
        paintBody(g);
        Ui.icon(g, element, w / 2, h / 2, 1.0, 0);
    }
}

/** Earth brick: matibay (tatlong tama), nagbabago ang itsura at may lumilitaw na biyak. */
class EarthBrick extends Brick {
    EarthBrick(int row, int col, double x, double y) {
        super(Element.EARTH, row, col, x, y, Config.BRICK_W, Config.BRICK_H, Config.EARTH_HITS, Config.EARTH_POINTS);
    }

    @Override
    void onDamaged(GamePanel game) {
        game.earthHit(this, false);
    }

    @Override
    void onDestroyed(GamePanel game) {
        game.earthShatter(this);
    }

    @Override
    String spriteKey() {
        return "brick-EARTH-" + getHp() + "-" + getMaxHp();
    }

    @Override
    void paintSprite(Graphics2D g) {
        paintBody(g);
        int damage = getMaxHp() - getHp();
        // dumidilim ang brick habang nasisira
        if (damage > 0) {
            g.setColor(new Color(60, 30, 0, Math.min(255, 45 * damage)));
            g.fill(new RoundRectangle2D.Double(0, 0, w, h, 8, 8));
        }
        Ui.icon(g, element, w / 2, h / 2, 1.0, 0);
        // mga biyak
        g.setColor(new Color(70, 38, 4, 235));
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (damage >= 1) {
            Path2D c1 = new Path2D.Double();
            c1.moveTo(w * 0.46, 1); c1.lineTo(w * 0.40, h * 0.40);
            c1.lineTo(w * 0.53, h * 0.62); c1.lineTo(w * 0.47, h - 1);
            g.draw(c1);
        }
        if (damage >= 2) {
            Path2D c2 = new Path2D.Double();
            c2.moveTo(w * 0.76, 1); c2.lineTo(w * 0.68, h * 0.5); c2.lineTo(w * 0.80, h - 1);
            g.draw(c2);
            g.draw(new Line2D.Double(w * 0.40, h * 0.40, w * 0.18, h * 0.58));
        }
        if (damage >= 3) {
            g.draw(new Line2D.Double(w * 0.10, 2, w * 0.28, h - 2));
            g.draw(new Line2D.Double(w * 0.90, 2, w * 0.62, h * 0.7));
        }
        // mga tuldok ng natitirang HP
        for (int i = 0; i < getMaxHp(); i++) {
            double px = w - 9 - i * 6, py = h / 2;
            g.setColor(i < getHp() ? new Color(255, 250, 200) : new Color(80, 45, 5, 160));
            g.fill(new Ellipse2D.Double(px - 2.2, py - 2.2, 4.4, 4.4));
        }
    }
}

/** Ang Elemental Guardian: malaking boss na may health bar at gumagalaw na pahalang. */
class BossBrick extends Brick {
    final int realm;
    final String name, title;
    private double dir = 1, hitCooldown = 0;
    private final double minX, maxX, speedMul;
    int phase = 0;

    BossBrick(int realm) {
        this(realm, 1.0);
    }

    /** hpScale > 1 para sa mas matibay na boss sa mga susunod na round ng Endless Mode. */
    BossBrick(int realm, double hpScale) {
        super(LevelManager.REALM_ELEMENT[realm], 0, 0, (Config.W - 200) / 2.0, 132, 200, 80,
                (int) Math.round(LevelManager.BOSS_HP[realm] * hpScale), Config.BOSS_BONUS);
        this.realm = realm;
        this.name = LevelManager.GUARDIANS[realm];
        this.title = LevelManager.GUARDIAN_TITLES[realm];
        this.minX = 14;
        this.maxX = Config.W - 14 - 200;
        this.speedMul = LevelManager.BOSS_SPEED[realm];
    }

    double healthRatio() { return (double) getHp() / getMaxHp(); }

    /** Phase 0 = >66% HP, 1 = >33%, 2 = nasa 33% pababa (mas mabilis at mas maraming hadlang). */
    int computePhase() {
        double r = healthRatio();
        return r > 0.66 ? 0 : r > 0.33 ? 1 : 2;
    }

    /** May maikling cooldown para hindi ma-double hit ng iisang bounce. */
    boolean canBeHit() { return hitCooldown <= 0; }

    void startCooldown() { hitCooldown = 12; }

    @Override
    void update(double dt) {
        super.update(dt);
        if (hitCooldown > 0) hitCooldown -= dt;
        phase = computePhase();
        double v = (1.1 + 0.45 * phase) * speedMul;
        x += dir * v * dt;
        if (x < minX) { x = minX; dir = 1; }
        if (x > maxX) { x = maxX; dir = -1; }
    }

    @Override
    void onDamaged(GamePanel game) {
        game.bossHit(this);
    }

    @Override
    void onDestroyed(GamePanel game) {
        game.bossDefeated(this);
    }

    @Override
    void draw(Graphics2D g, double t) {
        Color m = element.main, l = element.light;
        double cx = x + w / 2, cy = y + h / 2 + 10, s = 0.86;
        Monsters.sprite(g, realm, cx, cy, s);                       // ang halimaw (naka-cache)
        Monsters.eyes(g, realm, cx, cy, s, t, phase / 2.0);         // kumikinang na mata; mas pula kapag galit na galit
        if (flash > 0) {
            g.setColor(new Color(255, 255, 255, (int) (150 * flash)));
            g.fill(new Ellipse2D.Double(cx - 86, cy - 70, 172, 140));
        }
        // health bar sa ibaba ng boss
        double bx = x, by = y + h + 10, bw = w, bh = 10;
        g.setColor(new Color(0, 0, 0, 170));
        g.fill(new RoundRectangle2D.Double(bx - 2, by - 2, bw + 4, bh + 4, 10, 10));
        double ratio = healthRatio();
        Color barColor = ratio > 0.5 ? m : new Color(255, 80, 60);
        g.setPaint(new GradientPaint((float) bx, (float) by, l, (float) bx, (float) (by + bh), barColor));
        g.fill(new RoundRectangle2D.Double(bx, by, bw * ratio, bh, 8, 8));
        g.setColor(new Color(255, 255, 255, 120));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(bx + bw * 0.33, by, bx + bw * 0.33, by + bh));
        g.draw(new Line2D.Double(bx + bw * 0.66, by, bx + bw * 0.66, by + bh));
        g.setColor(Ui.GOLD);
        g.draw(new RoundRectangle2D.Double(bx, by, bw, bh, 8, 8));
        Ui.text(g, name.toUpperCase() + " - " + title.toUpperCase(), new Font("SansSerif", Font.BOLD, 11), Color.WHITE, x + w / 2, y + h + 32, 1);
    }
}
