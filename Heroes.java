import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/**
 * Ang mga Sang'gre bilang buong katawan: mahabang buhok, baluti, tungkod ng elemento, korona o pakpak,
 * at aura (hangin, apoy, tubig-kalikasan, lupa). Iginuhit sa code at naka-cache bilang sprite.
 * Ginagamit sa Choose Your Champion at (nakakrop sa baywang) sa mga eksena ng kuwento.
 */
final class Heroes {
    static final int BW = 320, BH = 560;   // laki ng kahon ng sprite
    static final String[] IDS = {"AMIHAN", "PIRENA", "ALENA", "DANAYA", "QUEEN MINE-A"};
    static final String[] FULL = {"AMIHAN - HARA OF LIREO", "PIRENA - HARA OF HATORIA", "ALENA - HARA OF ADAMYA", "DANAYA - HARA OF SAPIRO"};
    static final Element[] ELEM = {Element.ICE_WIND, Element.FIRE, Element.WATER, Element.EARTH};
    static final String[][] STATS = {{"Speed", "9/10", "Magic", "8/10"}, {"Power", "10/10", "Magic", "7/10"},
            {"Defense", "9/10", "Magic", "8/10"}, {"Nature", "10/10", "Defense", "7/10"}};
    /** Ang paddle ng bawat karakter: kasama na siya kapag pinili ang karakter (wala nang hiwalay na shop). */
    static final String[] PADDLES = {"Wind & Air Paddle", "Brilyante of Fire Paddle", "Water Jewel Paddle", "Earth Paddle"};
    static final String[] PADDLE_PERKS = {
            "Double Multi-ball: the Three Gems power-up summons five Brilyantes instead of three.",
            "+15% Speed: the paddle glides faster across the field.",
            "+20% Size: the paddle is wider, so catching the Brilyante is easier.",
            "Heavy Force: every strike deals double damage to Earth bricks."};
    /** Ang sariling kakayahan ng karakter (bukod sa paddle). */
    static final String[] PASSIVES = {
            "Paddle moves 10% faster, and Wind bricks slow the Brilyante 1 second longer.",
            "Fire bricks burn two neighboring bricks instead of one.",
            "Every level starts with a shield charge, and Water chain reactions are more likely.",
            "Paddle is 12% wider."};
    /** Presyo sa hiyas para i-unlock ang karakter (si Amihan ay libre mula sa simula). */
    static final int[] COST = {0, 20, 40, 30};

    private static final double CX = BW / 2.0;

    private static final class Look {
        final Color skin, hair1, hair2, armor, dark, trim, cloth, cloth2, eye, lip;

        Look(Color skin, Color hair1, Color hair2, Color armor, Color dark, Color trim, Color cloth, Color cloth2, Color eye, Color lip) {
            this.skin = skin;
            this.hair1 = hair1;
            this.hair2 = hair2;
            this.armor = armor;
            this.dark = dark;
            this.trim = trim;
            this.cloth = cloth;
            this.cloth2 = cloth2;
            this.eye = eye;
            this.lip = lip;
        }
    }

    private static final Look[] LOOKS = {
            new Look(new Color(244, 216, 192), new Color(20, 30, 92), new Color(90, 170, 245), new Color(78, 150, 224), new Color(22, 58, 134),
                    new Color(218, 234, 252), new Color(46, 108, 205), new Color(170, 222, 255), new Color(130, 235, 255), new Color(205, 95, 120)),
            new Look(new Color(242, 204, 176), new Color(150, 24, 12), new Color(255, 178, 56), new Color(196, 44, 30), new Color(84, 10, 10),
                    new Color(255, 200, 84), new Color(142, 24, 20), new Color(255, 120, 40), new Color(255, 214, 90), new Color(170, 30, 40)),
            new Look(new Color(240, 208, 182), new Color(8, 92, 54), new Color(96, 232, 140), new Color(34, 156, 96), new Color(8, 66, 38),
                    new Color(208, 244, 206), new Color(18, 128, 78), new Color(120, 236, 168), new Color(160, 255, 196), new Color(200, 90, 110)),
            new Look(new Color(206, 156, 104), new Color(150, 98, 24), new Color(255, 216, 112), new Color(204, 156, 54), new Color(104, 68, 16),
                    new Color(255, 234, 156), new Color(146, 98, 38), new Color(244, 204, 104), new Color(255, 232, 130), new Color(176, 80, 70)),
            new Look(new Color(242, 220, 202), new Color(196, 196, 222), new Color(246, 246, 255), new Color(146, 108, 210), new Color(70, 40, 132),
                    new Color(255, 228, 146), new Color(124, 88, 196), new Color(206, 176, 255), new Color(214, 166, 255), new Color(190, 90, 130))};

    private Heroes() {}

    /** Posisyon ng hero sa listahan (0..4), o -1 kung hindi hero. */
    static int indexOf(String who) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(who)) return i;
        return -1;
    }

    private static Color a(Color c, int alpha) {
        return Ui.alpha(c, alpha);
    }

    private static Color mix(Color c1, Color c2, double t) {
        return new Color((int) (c1.getRed() + (c2.getRed() - c1.getRed()) * t), (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t),
                (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t));
    }

    private static void fillV(Graphics2D g, Shape s, double y0, double y1, Color top, Color bottom) {
        g.setPaint(new GradientPaint(0, (float) y0, top, 0, (float) y1, bottom));
        g.fill(s);
    }

    private static void edge(Graphics2D g, Shape s, Color c, double w) {
        g.setColor(c);
        g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(s);
    }

    // ===================== sprite at epekto =====================

    /** Iginuguhit ang sprite (naka-cache) sa posisyon (x, y) na kaliwang itaas ng kahon, sa scale s. */
    static void sprite(Graphics2D g, int hero, double x, double y, double s) {
        Cache.draw(g, "hero" + hero, x, y, BW * s, BH * s, ig -> {
            ig.scale(s, s);
            drawFigure(ig, hero);
        });
    }

    /** Mga gumagalaw na epekto: baga, hangin, dahon, at kislap ng lupa. */
    static void effects(Graphics2D g, int hero, double x, double y, double s, double t) {
        if (hero < 0 || hero > 3) return;
        Object aaOld = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        for (int i = 0; i < 14; i++) {
            double ph = i * 1.9, fx = (0.15 + 0.7 * ((i * 37 % 100) / 100.0)) * BW;
            double px, py, sz = (2 + (i % 3)) * Math.max(0.7, s);
            switch (hero) {
                case 1: { // baga na umaakyat
                    double k = ((t * 0.45 + i * 0.137) % 1.0);
                    px = x + (fx + Math.sin(t * 2 + ph) * 12) * s;
                    py = y + (500 - k * 420) * s;
                    g.setColor(new Color(255, (int) (190 - k * 90), 50, (int) (230 * (1 - k))));
                    g.fillOval((int) px, (int) py, (int) sz, (int) sz);
                    break;
                }
                case 0: { // umiikot na hangin
                    double ang = t * 1.4 + ph;
                    px = x + (CX + Math.cos(ang) * (90 + (i % 4) * 14)) * s;
                    py = y + (300 + Math.sin(ang) * 26 + (i % 5) * 44 - 90) * s;
                    g.setColor(new Color(200, 245, 255, 190));
                    g.fillOval((int) px, (int) py, (int) sz, (int) sz);
                    break;
                }
                case 2: { // dahon at patak
                    double k = ((t * 0.18 + i * 0.09) % 1.0);
                    px = x + (fx + Math.sin(t * 1.3 + ph) * 20) * s;
                    py = y + (120 + k * 400) * s;
                    g.setColor(i % 2 == 0 ? new Color(120, 240, 150, 210) : new Color(190, 255, 235, 200));
                    g.fillOval((int) px, (int) py, (int) (sz + 1), (int) sz);
                    break;
                }
                default: { // kumikislap na ginto
                    double tw = Math.max(0, Math.sin(t * 2.4 + ph));
                    px = x + fx * s;
                    py = y + (110 + (i * 53 % 380)) * s;
                    g.setColor(new Color(255, 240, 150, (int) (230 * tw)));
                    g.fillRect((int) px, (int) py, (int) sz, (int) sz);
                    break;
                }
            }
        }
        if (aaOld != null) g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aaOld);
    }

    // ===================== ang katawan =====================

    static void drawFigure(Graphics2D g, int h) {
        Look L = LOOKS[h];
        aura(g, h, L);
        hairBack(g, h, L);
        skirt(g, h, L);
        staff(g, h, L);
        torso(g, h, L);
        arms(g, h, L);
        head(g, h, L);
        if (h == 1) { // apoy sa harap sa paa at sa kamay
            g.setPaint(new GradientPaint(0, 470, a(L.cloth2, 0), 0, 520, a(L.cloth2, 150)));
            g.fill(new Rectangle2D.Double(CX - 130, 470, 260, 50));
        }
    }

    private static void aura(Graphics2D g, int h, Look L) {
        Color c = h == 4 ? L.eye : L.cloth2;
        g.setPaint(new RadialGradientPaint((float) CX, 300f, 210f, new float[]{0f, 1f}, new Color[]{a(c, 90), a(c, 0)}));
        g.fill(new Ellipse2D.Double(CX - 210, 90, 420, 420));
        switch (h) {
            case 0: // mga singsing ng hangin at pakpak ng balahibo
                for (int i = 0; i < 4; i++) {
                    double y = 210 + i * 70, rx = 120 + i * 8, ry = 16 + i * 4;
                    g.setStroke(new BasicStroke(5 - i * 0.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setColor(a(new Color(190, 240, 255), 150 - i * 20));
                    g.draw(new Arc2D.Double(CX - rx, y - ry, rx * 2, ry * 2, 200, 250, Arc2D.OPEN));
                    g.setColor(a(Color.WHITE, 90));
                    g.draw(new Arc2D.Double(CX - rx + 6, y - ry + 4, rx * 2 - 12, ry * 2 - 8, 20, 120, Arc2D.OPEN));
                }
                break;
            case 1: // apoy sa paligid
                for (int i = 0; i < 11; i++) {
                    double fx = CX - 125 + i * 25, r = 26 + (i * 17 % 28) + (i % 2) * 10;
                    Path2D fl = Ui.flame(fx, 500 - r * 0.2, r);
                    g.setPaint(new GradientPaint(0, (float) (500 - r * 1.2), new Color(255, 230, 110, 230), 0, 510, new Color(230, 50, 20, 200)));
                    g.fill(fl);
                }
                for (int i = 0; i < 6; i++) { // apoy sa likod ng balikat
                    double fx = CX - 100 + i * 40;
                    g.setColor(a(new Color(255, 150, 40), 90));
                    g.fill(Ui.flame(fx, 190 + (i % 2) * 20, 30 + (i % 3) * 8));
                }
                break;
            case 2: // baging, dahon, at bula
                g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int side = -1; side <= 1; side += 2) {
                    Path2D v = new Path2D.Double();
                    v.moveTo(CX + side * 40, 508);
                    v.curveTo(CX + side * 120, 500, CX + side * 150, 440, CX + side * 112, 410);
                    g.setColor(new Color(40, 120, 60, 230));
                    g.draw(v);
                }
                Random r = new Random(4);
                for (int i = 0; i < 18; i++) {
                    double lx = CX - 130 + r.nextDouble() * 260, ly = 430 + r.nextDouble() * 80;
                    AffineTransform keep = g.getTransform();
                    g.rotate(r.nextDouble() * 6.28, lx, ly);
                    g.setColor(i % 2 == 0 ? new Color(70, 190, 100, 230) : new Color(140, 240, 170, 220));
                    g.fill(new Ellipse2D.Double(lx - 10, ly - 5, 20, 10));
                    g.setTransform(keep);
                }
                break;
            case 3: // gintong singsing at baging
                g.setStroke(new BasicStroke(12f));
                g.setColor(new Color(255, 214, 100, 70));
                g.draw(new Ellipse2D.Double(CX - 128, 120, 256, 330));
                g.setStroke(new BasicStroke(4f));
                g.setColor(new Color(255, 236, 160, 200));
                g.draw(new Ellipse2D.Double(CX - 124, 124, 248, 322));
                g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int side = -1; side <= 1; side += 2) {
                    Path2D v = new Path2D.Double();
                    v.moveTo(CX + side * 30, 510);
                    v.curveTo(CX + side * 110, 515, CX + side * 150, 450, CX + side * 120, 400);
                    v.curveTo(CX + side * 100, 370, CX + side * 130, 340, CX + side * 150, 350);
                    g.setColor(new Color(112, 76, 30, 240));
                    g.draw(v);
                }
                break;
            default: // mga bituin ng reyna
                for (int i = 0; i < 12; i++) {
                    double sx = CX - 120 + (i * 61 % 240), sy = 110 + (i * 97 % 360);
                    g.setColor(new Color(255, 240, 200, 200));
                    g.fill(new Rectangle2D.Double(sx - 1, sy - 5, 2, 10));
                    g.fill(new Rectangle2D.Double(sx - 5, sy - 1, 10, 2));
                }
                break;
        }
    }

    private static void hairBack(Graphics2D g, int h, Look L) {
        if (h == 3) { // Danaya: nakatago sa helm; maikling likod na buhok
            Path2D p = new Path2D.Double();
            p.moveTo(CX - 40, 100); p.curveTo(CX - 70, 170, CX - 64, 250, CX - 52, 290); p.lineTo(CX + 52, 290); p.curveTo(CX + 64, 250, CX + 70, 170, CX + 40, 100); p.closePath();
            fillV(g, p, 100, 290, L.hair1, L.hair2);
            return;
        }
        double flare = h == 1 ? 1.55 : 1.0;
        double len = h == 4 ? 420 : 390;
        for (int side = -1; side <= 1; side += 2) {
            Path2D p = new Path2D.Double();
            p.moveTo(CX + side * 34, 92);
            p.curveTo(CX + side * 84 * flare, 108, CX + side * 80 * flare, 250, CX + side * 106 * flare, len);
            p.curveTo(CX + side * 82 * flare, len - 18, CX + side * 62, len - 50, CX + side * 46, 300);
            p.lineTo(CX + side * 38, 170);
            p.closePath();
            fillV(g, p, 92, len, L.hair1, L.hair2);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 6; i++) { // mga hibla
                Path2D s = new Path2D.Double();
                s.moveTo(CX + side * (38 + i * 7), 112);
                s.curveTo(CX + side * (72 + i * 10) * flare, 160, CX + side * (66 + i * 9) * flare, 270, CX + side * (94 + i * 3) * flare, len - 6 - i * 12);
                g.setColor(a(L.hair2, 130));
                g.draw(s);
            }
            if (h == 1) { // dulo ng buhok na parang apoy
                for (int i = 0; i < 4; i++) {
                    g.setPaint(new GradientPaint(0, (float) (len - 90), new Color(255, 170, 50, 230), 0, (float) (len + 30), new Color(255, 230, 120, 200)));
                    g.fill(Ui.flame(CX + side * (104 * flare - i * 22), len - 30 - i * 12, 34 - i * 4));
                }
            }
        }
        if (h == 1) { // buhok na umaangat pataas
            for (int i = 0; i < 7; i++) {
                double px = CX + (i - 3) * 22, py = 96 - Math.abs(i - 3) * 6;
                g.setPaint(new GradientPaint(0, (float) (py - 60), new Color(255, 200, 70, 235), 0, (float) py, new Color(170, 30, 14, 240)));
                g.fill(Ui.flame(px, py - 22, 26 + (i == 3 ? 10 : (i % 2) * 4)));
            }
        }
    }

    private static void skirt(Graphics2D g, int h, Look L) {
        double hem = 508;
        if (h == 1) { // Pirena: mahabang coat at may baluting palda
            for (int side = -1; side <= 1; side += 2) {
                Path2D coat = new Path2D.Double();
                coat.moveTo(CX + side * 24, 300);
                coat.curveTo(CX + side * 80, 340, CX + side * 120, 430, CX + side * 128, hem);
                coat.lineTo(CX + side * 70, hem - 14); coat.lineTo(CX + side * 56, hem); coat.lineTo(CX + side * 22, 420);
                coat.closePath();
                fillV(g, coat, 300, hem, L.cloth, L.dark);
                edge(g, coat, a(L.trim, 220), 2.4);
            }
        } else if (h == 3) { // Danaya: mga plato ng baluti
            for (int i = 0; i < 9; i++) {
                double ang = Math.PI * (0.18 + 0.64 * i / 8.0), px = CX + Math.cos(ang) * 6, len = 150 + 20 * Math.sin(Math.PI * i / 8);
                Path2D pl = new Path2D.Double();
                double dx = Math.cos(ang) * -1;
                pl.moveTo(CX + (i - 4) * 12 - 8, 300); pl.lineTo(CX + (i - 4) * 12 + 8, 300);
                pl.lineTo(CX + (i - 4) * 19 + 10, 300 + len); pl.lineTo(CX + (i - 4) * 19 - 10, 300 + len); pl.closePath();
                fillV(g, pl, 300, 300 + len, L.trim, L.armor);
                edge(g, pl, L.dark, 2);
            }
            Path2D cloth = new Path2D.Double();
            cloth.moveTo(CX - 40, 300); cloth.curveTo(CX - 100, 380, CX - 110, 450, CX - 100, hem); cloth.lineTo(CX + 100, hem);
            cloth.curveTo(CX + 110, 450, CX + 100, 380, CX + 40, 300); cloth.closePath();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
            fillV(g, cloth, 300, hem, L.cloth, L.dark);
            g.setComposite(AlphaComposite.SrcOver);
        } else { // mahabang bestida
            Path2D gown = new Path2D.Double();
            double w = h == 0 ? 150 : 138;
            gown.moveTo(CX - 34, 296);
            gown.curveTo(CX - 66, 360, CX - w, 440, CX - w - 10, hem);
            int n = 8;
            for (int i = 0; i < n; i++) {
                double x1 = CX - w - 10 + (w * 2 + 20) * (i + 0.5) / n, x2 = CX - w - 10 + (w * 2 + 20) * (i + 1) / n;
                gown.quadTo(x1, hem + (i % 2 == 0 ? 16 : -10), x2, hem);
            }
            gown.curveTo(CX + w, 440, CX + 66, 360, CX + 34, 296);
            gown.closePath();
            fillV(g, gown, 296, hem, L.cloth, L.cloth2);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = -4; i <= 4; i++) { // tupi ng tela
                Path2D f = new Path2D.Double();
                f.moveTo(CX + i * 7, 312);
                f.curveTo(CX + i * 18, 380, CX + i * 26, 450, CX + i * 30, hem - 4);
                g.setColor(a(Color.WHITE, 40 + (i % 2 == 0 ? 25 : 0)));
                g.draw(f);
            }
            edge(g, gown, a(L.trim, 190), 2.2);
            Path2D slit = new Path2D.Double(); // bukas na bahagi sa harap
            slit.moveTo(CX - 20, 330); slit.curveTo(CX - 40, 400, CX - 30, 450, CX - 36, hem); slit.lineTo(CX + 36, hem); slit.curveTo(CX + 30, 450, CX + 40, 400, CX + 20, 330); slit.closePath();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            fillV(g, slit, 330, hem, L.cloth2, L.cloth);
            g.setComposite(AlphaComposite.SrcOver);
        }
        if (h == 1 || h == 3) { // mga bota
            for (int side = -1; side <= 1; side += 2) {
                Path2D bt = new Path2D.Double();
                bt.moveTo(CX + side * 12, 400); bt.lineTo(CX + side * 40, 400); bt.lineTo(CX + side * 44, 500); bt.lineTo(CX + side * 58, 512); bt.lineTo(CX + side * 10, 512); bt.closePath();
                fillV(g, bt, 400, 512, L.armor, L.dark);
                edge(g, bt, L.trim, 2.4);
                g.setColor(L.trim);
                g.fill(new RoundRectangle2D.Double(CX + side * 26 - 16, 404, 32, 12, 6, 6));
            }
        }
    }

    private static void staff(Graphics2D g, int h, Look L) {
        double[] xs = h == 0 ? new double[]{CX - 88, CX + 88} : new double[]{CX - 92};
        for (double x : xs) {
            double side = x < CX ? -1 : 1;
            double topX = x + side * 8, topY = 52, botX = x - side * 10, botY = 512;
            Color shaft = h == 0 ? new Color(206, 224, 244) : h == 1 ? new Color(120, 40, 28) : h == 2 ? new Color(70, 130, 64) : h == 3 ? new Color(130, 88, 44) : new Color(240, 210, 120);
            g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(shade(shaft, 0.45));
            g.draw(new Line2D.Double(topX, topY, botX, botY));
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(shaft);
            g.draw(new Line2D.Double(topX, topY, botX, botY));
            g.setStroke(new BasicStroke(1.6f));
            g.setColor(a(Color.WHITE, 150));
            g.draw(new Line2D.Double(topX - 1, topY, botX - 1, botY));
            for (int i = 0; i < 3; i++) { // mga singsing na palamuti
                double k = 0.45 + i * 0.18, rx = topX + (botX - topX) * k, ry = topY + (botY - topY) * k;
                g.setColor(L.trim);
                g.fill(new RoundRectangle2D.Double(rx - 6, ry - 4, 12, 8, 4, 4));
            }
            staffHead(g, h, L, topX, topY);
        }
    }

    private static Color shade(Color c, double f) {
        return new Color(Math.min(255, (int) (c.getRed() * f)), Math.min(255, (int) (c.getGreen() * f)), Math.min(255, (int) (c.getBlue() * f)));
    }

    private static void staffHead(Graphics2D g, int h, Look L, double x, double y) {
        switch (h) {
            case 0: { // sumpang ng hangin
                Path2D sp = new Path2D.Double();
                for (int i = 0; i <= 80; i++) {
                    double t = i / 80.0, ang = t * Math.PI * 5, r = 4 + t * 32;
                    double px = x + Math.cos(ang) * r, py = y - 6 + Math.sin(ang) * r;
                    if (i == 0) sp.moveTo(px, py); else sp.lineTo(px, py);
                }
                g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(60, 170, 255, 110));
                g.draw(sp);
                g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setPaint(new GradientPaint((float) (x - 30), 0, new Color(120, 220, 255), (float) (x + 30), 0, new Color(240, 255, 255)));
                g.draw(sp);
                break;
            }
            case 1: { // gintong diyamante na may apoy
                Path2D d = new Path2D.Double();
                d.moveTo(x, y - 16); d.lineTo(x + 18, y + 14); d.lineTo(x, y + 46); d.lineTo(x - 18, y + 14); d.closePath();
                g.setColor(new Color(60, 10, 8));
                g.fill(d);
                g.setPaint(new GradientPaint(0, (float) y, new Color(255, 230, 120), 0, (float) (y + 40), new Color(255, 90, 30)));
                g.fill(Ui.flame(x, y + 16, 15));
                edge(g, d, L.trim, 4.5);
                g.setPaint(new GradientPaint(0, (float) (y - 50), new Color(255, 120, 30, 230), 0, (float) (y - 10), new Color(255, 240, 130, 230)));
                g.fill(Ui.flame(x, y - 30, 17));
                break;
            }
            case 2: { // berdeng orb na may baging
                g.setPaint(new RadialGradientPaint((float) (x - 5), (float) (y + 4), 22f, new float[]{0f, 0.5f, 1f}, new Color[]{Color.WHITE, new Color(100, 240, 150), new Color(16, 110, 60)}));
                g.fill(new Ellipse2D.Double(x - 20, y - 16, 40, 40));
                g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(60, 150, 70));
                g.draw(new Arc2D.Double(x - 26, y - 22, 52, 52, 200, 200, Arc2D.OPEN));
                g.draw(new Arc2D.Double(x - 14, y - 34, 28, 28, 120, 280, Arc2D.OPEN));
                g.setColor(a(new Color(200, 255, 230), 200));
                g.fill(new Ellipse2D.Double(x + 22, y - 30, 9, 9));
                g.fill(new Ellipse2D.Double(x - 32, y - 12, 6, 6));
                break;
            }
            case 3: { // kristal na amber
                Path2D c = new Path2D.Double();
                c.moveTo(x, y - 40); c.lineTo(x + 14, y - 12); c.lineTo(x + 10, y + 30); c.lineTo(x, y + 40); c.lineTo(x - 10, y + 30); c.lineTo(x - 14, y - 12); c.closePath();
                g.setPaint(new GradientPaint((float) (x - 14), 0, new Color(255, 240, 150), (float) (x + 14), 0, new Color(200, 130, 20)));
                g.fill(c);
                edge(g, c, new Color(120, 76, 14), 2.4);
                g.setColor(a(Color.WHITE, 160));
                g.draw(new Line2D.Double(x, y - 40, x - 4, y + 36));
                g.setColor(new Color(70, 150, 70));
                for (int i = 0; i < 4; i++) g.fill(new Ellipse2D.Double(x + (i % 2 == 0 ? -22 : 10), y + 28 + i * 8, 14, 7));
                break;
            }
            default: { // setro ng reyna
                g.setPaint(new RadialGradientPaint((float) x, (float) y, 22f, new float[]{0f, 1f}, new Color[]{new Color(230, 190, 255), new Color(120, 60, 200)}));
                g.fill(new Ellipse2D.Double(x - 16, y - 16, 32, 32));
                edge(g, new Ellipse2D.Double(x - 16, y - 16, 32, 32), L.trim, 4);
            }
        }
    }

    private static void torso(Graphics2D g, int h, Look L) {
        Path2D t = new Path2D.Double();
        t.moveTo(CX - 42, 196); t.curveTo(CX - 52, 238, CX - 34, 272, CX - 30, 308);
        t.lineTo(CX + 30, 308); t.curveTo(CX + 34, 272, CX + 52, 238, CX + 42, 196); t.closePath();
        fillV(g, t, 196, 308, mix(L.armor, Color.WHITE, 0.25), L.dark);
        edge(g, t, L.dark, 2.6);
        g.setColor(a(Color.WHITE, 90)); // kintab ng dibdib
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(CX - 38, 214, 36, 36, 200, 120, Arc2D.OPEN));
        g.draw(new Arc2D.Double(CX + 2, 214, 36, 36, 220, 120, Arc2D.OPEN));
        Path2D neck = new Path2D.Double();
        neck.moveTo(CX - 20, 196); neck.lineTo(CX, 240); neck.lineTo(CX + 20, 196); neck.closePath();
        g.setColor(h == 3 ? shade(L.skin, 0.95) : L.skin);
        g.fill(neck);
        g.setColor(L.trim);
        g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(CX - 20, 196, CX, 240));
        g.draw(new Line2D.Double(CX + 20, 196, CX, 240));
        gem(g, CX, 252, 9, L.eye);
        g.setPaint(new GradientPaint(0, 296, L.trim, 0, 316, shade(L.trim, 0.55))); // sinturon
        g.fill(new RoundRectangle2D.Double(CX - 36, 296, 72, 16, 8, 8));
        edge(g, new RoundRectangle2D.Double(CX - 36, 296, 72, 16, 8, 8), L.dark, 2);
        gem(g, CX, 304, 7, L.eye);
        for (int side = -1; side <= 1; side += 2) { // mga balikat
            double px = CX + side * 64;
            if (h == 0) { // pakpak ng balahibo sa balikat
                for (int i = 0; i < 4; i++) {
                    AffineTransform keep = g.getTransform();
                    g.rotate(Math.toRadians(side * (-30 - i * 16)), px, 190);
                    g.setPaint(new GradientPaint((float) px, 0, new Color(230, 250, 255, 230), (float) (px + side * 70), 0, new Color(80, 170, 240, 200)));
                    g.fill(new Ellipse2D.Double(side > 0 ? px : px - 62 + i * 3, 182, 62 - i * 3, 11));
                    g.setTransform(keep);
                }
            }
            Ellipse2D pad = new Ellipse2D.Double(px - 35, 172, 70, 50);
            fillV(g, pad, 172, 222, mix(L.trim, Color.WHITE, 0.3), shade(L.trim, 0.55));
            edge(g, pad, L.dark, 2.6);
            g.setColor(a(L.trim, 220));
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(px - 27, 178, 54, 36));
            gem(g, px, 196, 6, L.eye);
        }
    }

    private static void gem(Graphics2D g, double cx, double cy, double r, Color c) {
        Path2D d = new Path2D.Double();
        d.moveTo(cx, cy - r); d.lineTo(cx + r * 0.8, cy); d.lineTo(cx, cy + r * 1.15); d.lineTo(cx - r * 0.8, cy); d.closePath();
        g.setPaint(new GradientPaint(0, (float) (cy - r), Color.WHITE, 0, (float) (cy + r), c));
        g.fill(d);
        g.setColor(a(Color.WHITE, 200));
        g.setStroke(new BasicStroke(1f));
        g.draw(d);
    }

    private static void limb(Graphics2D g, Look L, double[][] pts) {
        Path2D p = new Path2D.Double();
        p.moveTo(pts[0][0], pts[0][1]);
        for (int i = 1; i < pts.length; i++) p.lineTo(pts[i][0], pts[i][1]);
        g.setStroke(new BasicStroke(19f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(L.dark);
        g.draw(p);
        g.setStroke(new BasicStroke(14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(mix(L.armor, L.skin, 0.25));
        g.draw(p);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(a(Color.WHITE, 90));
        g.draw(p);
        double[] e = pts[pts.length - 1], b = pts[pts.length - 2];
        double bx = b[0] + (e[0] - b[0]) * 0.45, by = b[1] + (e[1] - b[1]) * 0.45, ex = b[0] + (e[0] - b[0]) * 0.85, ey = b[1] + (e[1] - b[1]) * 0.85;
        g.setStroke(new BasicStroke(17f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND)); // pulsera
        g.setColor(L.trim);
        g.draw(new Line2D.Double(bx, by, ex, ey));
        g.setColor(L.skin);
        g.fill(new Ellipse2D.Double(e[0] - 8, e[1] - 8, 16, 16));
        edge(g, new Ellipse2D.Double(e[0] - 8, e[1] - 8, 16, 16), shade(L.skin, 0.7), 1.6);
    }

    private static void arms(Graphics2D g, int h, Look L) {
        switch (h) {
            case 0:
                limb(g, L, new double[][]{{CX - 60, 204}, {CX - 94, 252}, {CX - 90, 292}});
                limb(g, L, new double[][]{{CX + 60, 204}, {CX + 94, 252}, {CX + 90, 292}});
                break;
            case 1:
                limb(g, L, new double[][]{{CX - 60, 204}, {CX - 96, 252}, {CX - 92, 292}});
                limb(g, L, new double[][]{{CX + 60, 204}, {CX + 104, 246}, {CX + 112, 286}});
                g.setPaint(new GradientPaint(0, 210, new Color(255, 236, 130, 240), 0, 290, new Color(255, 100, 30, 220))); // apoy sa kamay
                g.fill(Ui.flame(CX + 112, 262, 26));
                g.setPaint(new RadialGradientPaint((float) (CX + 112), 262f, 44f, new float[]{0f, 1f}, new Color[]{new Color(255, 170, 60, 120), new Color(255, 170, 60, 0)}));
                g.fill(new Ellipse2D.Double(CX + 68, 218, 88, 88));
                break;
            case 2:
                limb(g, L, new double[][]{{CX - 60, 204}, {CX - 96, 252}, {CX - 92, 290}});
                limb(g, L, new double[][]{{CX + 60, 204}, {CX + 92, 258}, {CX + 102, 306}});
                g.setColor(new Color(190, 255, 230, 200));
                g.fill(new Ellipse2D.Double(CX + 108, 280, 8, 8));
                g.fill(new Ellipse2D.Double(CX + 118, 296, 6, 6));
                break;
            case 3:
                limb(g, L, new double[][]{{CX - 60, 204}, {CX - 98, 254}, {CX - 94, 292}});
                limb(g, L, new double[][]{{CX + 60, 204}, {CX + 88, 262}, {CX + 52, 304}});
                break;
            default:
                limb(g, L, new double[][]{{CX - 60, 204}, {CX - 96, 252}, {CX - 92, 292}});
                limb(g, L, new double[][]{{CX + 60, 204}, {CX + 74, 262}, {CX + 30, 298}});
        }
    }

    private static void head(Graphics2D g, int h, Look L) {
        double hx = CX, hy = 128;
        // leeg
        g.setColor(shade(L.skin, 0.9));
        g.fill(new RoundRectangle2D.Double(hx - 11, hy + 30, 22, 50, 10, 10));
        // tenga
        g.setColor(shade(L.skin, 0.95));
        g.fill(new Ellipse2D.Double(hx - 37, hy - 2, 10, 24));
        g.fill(new Ellipse2D.Double(hx + 27, hy - 2, 10, 24));
        // mukha
        Path2D face = new Path2D.Double();
        face.moveTo(hx - 31, hy - 14);
        face.curveTo(hx - 34, hy + 30, hx - 16, hy + 50, hx, hy + 52);
        face.curveTo(hx + 16, hy + 50, hx + 34, hy + 30, hx + 31, hy - 14);
        face.curveTo(hx + 26, hy - 44, hx - 26, hy - 44, hx - 31, hy - 14);
        face.closePath();
        g.setPaint(new GradientPaint((float) (hx - 31), 0, L.skin, (float) (hx + 31), 0, shade(L.skin, 0.9)));
        g.fill(face);
        // buhok sa unahan at mga hibla sa gilid
        if (h != 3) {
            Path2D bang = new Path2D.Double();
            bang.moveTo(hx - 36, hy + 2);
            bang.curveTo(hx - 42, hy - 56, hx + 42, hy - 56, hx + 36, hy + 2);
            bang.curveTo(hx + 30, hy - 22, hx + 10, hy - 36, hx - 4, hy - 28);
            bang.curveTo(hx - 16, hy - 30, hx - 30, hy - 18, hx - 36, hy + 2);
            bang.closePath();
            fillV(g, bang, hy - 52, hy, L.hair2, L.hair1);
            for (int side = -1; side <= 1; side += 2) {
                Path2D lock = new Path2D.Double();
                lock.moveTo(hx + side * 33, hy - 10);
                lock.curveTo(hx + side * 52, hy + 40, hx + side * 56, hy + 110, hx + side * 44, hy + 170);
                lock.curveTo(hx + side * 38, hy + 120, hx + side * 36, hy + 60, hx + side * 28, hy + 10);
                lock.closePath();
                fillV(g, lock, hy - 10, hy + 170, L.hair1, L.hair2);
            }
        }
        // mga mata
        for (int side = -1; side <= 1; side += 2) {
            double ex = hx + side * 15, ey = hy + 6;
            Path2D eye = new Path2D.Double();
            eye.moveTo(ex - 10, ey); eye.quadTo(ex, ey - 9, ex + 10, ey - 1); eye.quadTo(ex, ey + 7, ex - 10, ey); eye.closePath();
            g.setColor(Color.WHITE);
            g.fill(eye);
            g.setPaint(new RadialGradientPaint((float) ex, (float) ey, 7f, new float[]{0f, 1f}, new Color[]{Color.WHITE, L.eye}));
            g.fill(new Ellipse2D.Double(ex - 4.6, ey - 4.6, 9.2, 9.2));
            g.setColor(new Color(20, 12, 30));
            g.fill(new Ellipse2D.Double(ex - 2.2, ey - 2.4, 4.4, 4.8));
            g.setColor(shade(L.hair1, 0.8));
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Arc2D.Double(ex - 11, ey - 10, 22, 14, 20, 140, Arc2D.OPEN));
            g.draw(new Line2D.Double(hx + side * 26, hy - 6, hx + side * 6, hy - 9 + side * 0.5));
        }
        g.setColor(shade(L.skin, 0.72));
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(hx, hy + 14, hx - 2, hy + 25));
        g.draw(new Line2D.Double(hx - 2, hy + 25, hx + 3, hy + 26));
        g.setColor(a(new Color(255, 120, 130), 45));
        g.fill(new Ellipse2D.Double(hx - 28, hy + 18, 18, 10));
        g.fill(new Ellipse2D.Double(hx + 10, hy + 18, 18, 10));
        g.setColor(L.lip);
        g.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D lip = new Path2D.Double();
        lip.moveTo(hx - 8, hy + 35); lip.quadTo(hx, hy + 40, hx + 8, hy + 35);
        g.draw(lip);
        headgear(g, h, L, hx, hy);
        if (h == 3) braid(g, L, hx, hy);
    }

    private static void braid(Graphics2D g, Look L, double hx, double hy) {
        for (int i = 0; i < 12; i++) {
            double t = i / 11.0, bx = hx + 40 + Math.sin(t * 2.6) * 30 + t * 12, by = hy + 20 + t * 190;
            g.setPaint(new GradientPaint((float) bx, (float) (by - 10), i % 2 == 0 ? L.hair2 : L.hair1, (float) bx, (float) (by + 10), i % 2 == 0 ? L.hair1 : L.hair2));
            g.fill(new Ellipse2D.Double(bx - 11, by - 12, 22, 24));
            g.setColor(a(L.dark, 160));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new Ellipse2D.Double(bx - 11, by - 12, 22, 24));
        }
    }

    private static void headgear(Graphics2D g, int h, Look L, double hx, double hy) {
        switch (h) {
            case 0: { // pakpak na tiara
                for (int side = -1; side <= 1; side += 2) {
                    for (int i = 0; i < 4; i++) {
                        AffineTransform keep = g.getTransform();
                        g.rotate(Math.toRadians(side * (-52 + i * 18)), hx + side * 30, hy - 30);
                        g.setPaint(new GradientPaint(0, (float) (hy - 90), new Color(240, 252, 255), 0, (float) (hy - 28), new Color(70, 170, 250)));
                        g.fill(new Ellipse2D.Double(hx + side * 30 - 7 + (side > 0 ? 0 : 0), hy - 96 + i * 3, 14, 70 - i * 6));
                        g.setTransform(keep);
                    }
                }
                circlet(g, L, hx, hy);
                break;
            }
            case 1: { // korona ng apoy
                Path2D c = new Path2D.Double();
                c.moveTo(hx - 36, hy - 26);
                c.lineTo(hx - 34, hy - 66); c.lineTo(hx - 18, hy - 42); c.lineTo(hx - 8, hy - 82); c.lineTo(hx, hy - 48);
                c.lineTo(hx + 8, hy - 82); c.lineTo(hx + 18, hy - 42); c.lineTo(hx + 34, hy - 66); c.lineTo(hx + 36, hy - 26); c.closePath();
                fillV(g, c, hy - 82, hy - 26, new Color(255, 220, 110), new Color(190, 60, 20));
                edge(g, c, new Color(110, 30, 10), 2.4);
                gem(g, hx, hy - 38, 8, new Color(255, 70, 50));
                break;
            }
            case 2: { // tiara ng dahon
                circlet(g, L, hx, hy);
                for (int side = -1; side <= 1; side += 2) {
                    for (int i = 0; i < 3; i++) {
                        AffineTransform keep = g.getTransform();
                        g.rotate(Math.toRadians(side * (30 + i * 24)), hx + side * 18, hy - 36);
                        g.setPaint(new GradientPaint(0, (float) (hy - 66), new Color(170, 255, 190), 0, (float) (hy - 36), new Color(30, 150, 80)));
                        g.fill(new Ellipse2D.Double(hx + side * 18 - 5, hy - 70 + i * 2, 10, 34));
                        g.setTransform(keep);
                    }
                }
                break;
            }
            case 3: { // helm na ginto
                Path2D helm = new Path2D.Double();
                helm.moveTo(hx - 38, hy + 4);
                helm.curveTo(hx - 44, hy - 62, hx + 44, hy - 62, hx + 38, hy + 4);
                helm.lineTo(hx + 31, hy - 8); helm.curveTo(hx + 20, hy - 30, hx - 20, hy - 30, hx - 31, hy - 8); helm.closePath();
                fillV(g, helm, hy - 56, hy + 4, L.trim, L.armor);
                edge(g, helm, L.dark, 2.6);
                Path2D crest = new Path2D.Double();
                crest.moveTo(hx - 8, hy - 54); crest.curveTo(hx - 6, hy - 84, hx + 10, hy - 90, hx + 18, hy - 82);
                crest.curveTo(hx + 6, hy - 78, hx + 6, hy - 64, hx + 8, hy - 52); crest.closePath();
                fillV(g, crest, hy - 90, hy - 52, L.trim, L.armor);
                edge(g, crest, L.dark, 2);
                for (int side = -1; side <= 1; side += 2) { // proteksyon sa tenga
                    Path2D guard = new Path2D.Double();
                    guard.moveTo(hx + side * 33, hy - 4); guard.lineTo(hx + side * 44, hy + 6); guard.lineTo(hx + side * 36, hy + 36); guard.lineTo(hx + side * 28, hy + 22); guard.closePath();
                    fillV(g, guard, hy, hy + 36, L.trim, L.armor);
                    edge(g, guard, L.dark, 2);
                }
                gem(g, hx, hy - 20, 6, L.eye);
                break;
            }
            default: { // korona ng reyna at belo
                Path2D veil = new Path2D.Double();
                veil.moveTo(hx - 34, hy - 30); veil.curveTo(hx - 80, hy + 10, hx - 70, hy + 140, hx - 84, hy + 240);
                veil.lineTo(hx + 84, hy + 240); veil.curveTo(hx + 70, hy + 140, hx + 80, hy + 10, hx + 34, hy - 30); veil.closePath();
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
                g.setColor(L.cloth2);
                g.fill(veil);
                g.setComposite(AlphaComposite.SrcOver);
                Path2D c = new Path2D.Double();
                c.moveTo(hx - 38, hy - 26);
                c.lineTo(hx - 34, hy - 62); c.lineTo(hx - 17, hy - 42); c.lineTo(hx, hy - 74); c.lineTo(hx + 17, hy - 42); c.lineTo(hx + 34, hy - 62); c.lineTo(hx + 38, hy - 26); c.closePath();
                fillV(g, c, hy - 74, hy - 26, new Color(255, 242, 170), new Color(200, 140, 30));
                edge(g, c, new Color(120, 80, 10), 2.2);
                gem(g, hx, hy - 42, 8, L.eye);
            }
        }
    }

    private static void circlet(Graphics2D g, Look L, double hx, double hy) {
        Path2D t = new Path2D.Double();
        t.moveTo(hx - 35, hy - 8);
        t.quadTo(hx, hy - 44, hx + 35, hy - 8);
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(L.dark);
        g.draw(t);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(L.trim);
        g.draw(t);
        gem(g, hx, hy - 28, 8, L.eye);
    }
}
