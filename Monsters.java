import java.awt.*;
import java.awt.geom.*;

/**
 * Ang apat na halimaw na boss, iginuhit sa code: Bathalumang Ether (itim na ahas) sa Lireo, Mitena sa Adamya,
 * Hagorn (pula) sa Hatoria, at Gargan sa Sapiro. Nakasentro sa (0, 0) ang disenyo at humigit-kumulang 190x190 ang laki.
 */
final class Monsters {
    static final int W = 240, H = 200;   // kahon ng sprite (nakasentro)

    /** Posisyon ng dalawang mata ng bawat halimaw (para sa kumikinang na epekto). */
    private static final double[][][] EYES = {
            {{-17, -12}, {17, -12}},   // Ether
            {{-14, -30}, {14, -30}},   // Mitena
            {{-17, -4}, {17, -4}},     // Hagorn
            {{-24, -30}, {24, -30}}};  // Gargan

    private Monsters() {}

    private static Color a(Color c, int alpha) {
        return Ui.alpha(c, alpha);
    }

    /** Iginuguhit ang sprite (naka-cache) sa gitna (cx, cy) na may scale s. */
    static void sprite(Graphics2D g, int realm, double cx, double cy, double s) {
        Cache.draw(g, "monster" + realm, cx - W / 2.0 * s, cy - H / 2.0 * s, W * s, H * s, ig -> {
            ig.scale(s, s);
            ig.translate(W / 2.0, H / 2.0);
            drawStatic(ig, realm);
        });
    }

    /** Kumikinang na mata; mas pula at mas matindi kapag galit na galit na ang boss (rage 0..1). */
    static void eyes(Graphics2D g, int realm, double cx, double cy, double s, double t, double rage) {
        double pulse = 0.55 + 0.45 * Math.sin(t * 5);
        Color c = rage > 0.9 ? new Color(255, 70, 60) : LevelManager.REALM_ELEMENT[realm].light;
        for (double[] e : EYES[realm]) {
            double ex = cx + e[0] * s, ey = cy + e[1] * s, r = (14 + 8 * rage) * s;
            g.setPaint(new RadialGradientPaint((float) ex, (float) ey, (float) r, new float[]{0f, 1f},
                    new Color[]{a(c, (int) ((90 + 90 * rage) * pulse)), a(c, 0)}));
            g.fill(new Ellipse2D.Double(ex - r, ey - r, r * 2, r * 2));
        }
    }

    static void drawStatic(Graphics2D g, int realm) {
        switch (realm) {
            case 0: ether(g); break;
            case 1: mitena(g); break;
            case 2: hagorn(g); break;
            default: gargan(g); break;
        }
    }

    private static void aura(Graphics2D g, Color c) {
        g.setPaint(new RadialGradientPaint(0f, 0f, 112f, new float[]{0f, 1f}, new Color[]{a(c, 100), a(c, 0)}));
        g.fill(new Ellipse2D.Double(-112, -112, 224, 224));
    }

    // ===================== Bathalumang Ether: itim na ahas =====================

    private static void ether(Graphics2D g) {
        Color glow = new Color(70, 160, 255);
        aura(g, glow);
        // mga ikid ng katawan
        for (int side = -1; side <= 1; side += 2) {
            Path2D coil = new Path2D.Double();
            coil.moveTo(side * 14, 92);
            coil.curveTo(side * 96, 98, side * 112, 50, side * 76, 34);
            coil.curveTo(side * 54, 24, side * 40, 48, side * 60, 60);
            g.setStroke(new BasicStroke(32f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(8, 8, 16));
            g.draw(coil);
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(a(new Color(100, 150, 255), 120));
            g.draw(coil);
            g.setStroke(new BasicStroke(1.4f));
            g.setColor(a(new Color(120, 170, 255), 90)); // kaliskis
            for (int i = 0; i < 9; i++) {
                double t = i / 8.0;
                g.draw(new Arc2D.Double(side * (22 + 62 * t) - 5, 84 - 36 * Math.sin(t * 2.4) - 5, 12, 10, 200, 140, Arc2D.OPEN));
            }
        }
        Path2D neck = new Path2D.Double();
        neck.moveTo(0, 96);
        neck.curveTo(-12, 70, 14, 52, 0, 26);
        g.setStroke(new BasicStroke(46f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(10, 10, 20));
        g.draw(neck);
        g.setStroke(new BasicStroke(3f));
        g.setColor(a(new Color(110, 160, 255), 110));
        g.draw(neck);
        // hood ng cobra
        Path2D hood = new Path2D.Double();
        hood.moveTo(-88, -2);
        hood.curveTo(-96, -62, -42, -84, 0, -84);
        hood.curveTo(42, -84, 96, -62, 88, -2);
        hood.curveTo(72, 32, 30, 44, 0, 46);
        hood.curveTo(-30, 44, -72, 32, -88, -2);
        g.setPaint(new GradientPaint(0, -84, new Color(54, 60, 100), 0, 46, new Color(6, 6, 14)));
        g.fill(hood);
        g.setColor(a(glow, 220));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(hood);
        for (int side = -1; side <= 1; side += 2) { // mga markang parang mata sa hood
            double ex = side * 52, ey = -30;
            g.setColor(new Color(6, 8, 20));
            g.fill(new Ellipse2D.Double(ex - 19, ey - 26, 38, 52));
            g.setPaint(new RadialGradientPaint((float) ex, (float) ey, 22f, new float[]{0f, 1f}, new Color[]{new Color(190, 235, 255), new Color(30, 90, 220)}));
            g.fill(new Ellipse2D.Double(ex - 13, ey - 19, 26, 38));
            g.setColor(new Color(4, 6, 16));
            g.fill(new Ellipse2D.Double(ex - 4, ey - 15, 8, 30));
        }
        g.setColor(a(glow, 110));
        g.setStroke(new BasicStroke(1.6f));
        for (int i = 0; i < 6; i++) g.draw(new Arc2D.Double(-70 + i * 4, -78 + i * 8, 140 - i * 8, 90, 200, 140, Arc2D.OPEN)); // guhit sa hood
        // ulo
        Path2D head = new Path2D.Double();
        head.moveTo(-36, -34);
        head.quadTo(0, -56, 36, -34);
        head.quadTo(42, 12, 0, 44);
        head.quadTo(-42, 12, -36, -34);
        g.setPaint(new GradientPaint(0, -50, new Color(40, 44, 72), 0, 44, new Color(2, 2, 8)));
        g.fill(head);
        g.setColor(a(glow, 170));
        g.setStroke(new BasicStroke(2f));
        g.draw(head);
        for (int side = -1; side <= 1; side += 2) { // mga mata na may patayong pupil
            double ex = side * 17, ey = -12;
            Path2D eye = new Path2D.Double();
            eye.moveTo(ex - side * 12, ey - 5); eye.quadTo(ex, ey - 12, ex + side * 12, ey + 2); eye.quadTo(ex, ey + 8, ex - side * 12, ey - 5);
            g.setPaint(new GradientPaint(0, (float) (ey - 10), new Color(220, 250, 255), 0, (float) (ey + 8), new Color(60, 200, 255)));
            g.fill(eye);
            g.setColor(new Color(0, 0, 8));
            g.fill(new Ellipse2D.Double(ex - 2, ey - 8, 4, 14));
        }
        g.setColor(new Color(0, 0, 0)); // butas ng ilong
        g.fill(new Ellipse2D.Double(-8, 12, 4, 6));
        g.fill(new Ellipse2D.Double(4, 12, 4, 6));
        for (int side = -1; side <= 1; side += 2) { // pangil
            Path2D fang = new Path2D.Double();
            fang.moveTo(side * 13, 26); fang.lineTo(side * 7, 26); fang.lineTo(side * 10, 46); fang.closePath();
            g.setColor(new Color(240, 248, 255));
            g.fill(fang);
        }
        g.setColor(new Color(130, 210, 255)); // nagsasangang dila
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D tongue = new Path2D.Double();
        tongue.moveTo(0, 40); tongue.lineTo(0, 64); tongue.lineTo(-8, 76);
        tongue.moveTo(0, 64); tongue.lineTo(8, 76);
        g.draw(tongue);
    }

    // ===================== Mitena: hooded na mangkukulam ng Adamya =====================

    private static void mitena(Graphics2D g) {
        Color glow = new Color(90, 255, 150);
        aura(g, glow);
        Path2D robe = new Path2D.Double();
        robe.moveTo(-26, 26);
        robe.curveTo(-70, 40, -96, 80, -92, 98);
        robe.lineTo(92, 98);
        robe.curveTo(96, 80, 70, 40, 26, 26);
        robe.closePath();
        g.setPaint(new GradientPaint(0, 26, new Color(24, 90, 50), 0, 98, new Color(4, 22, 12)));
        g.fill(robe);
        g.setColor(a(new Color(120, 255, 170), 90));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = -4; i <= 4; i++) { // tupi ng balabal
            Path2D f = new Path2D.Double();
            f.moveTo(i * 8, 34); f.curveTo(i * 14, 60, i * 20, 80, i * 22, 96);
            g.draw(f);
        }
        g.setColor(new Color(40, 140, 70)); // mga baging na may tinik at dahon
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int side = -1; side <= 1; side += 2) {
            Path2D v = new Path2D.Double();
            v.moveTo(side * 20, 30); v.curveTo(side * 70, 40, side * 90, 70, side * 70, 94);
            g.draw(v);
            for (int i = 0; i < 5; i++) {
                double t = (i + 1) / 6.0, vx = side * (20 + 56 * t), vy = 32 + 62 * t * t;
                AffineTransform keep = g.getTransform();
                g.rotate(side * (0.6 + i * 0.3), vx, vy);
                g.setColor(new Color(110, 255, 150, 230));
                g.fill(new Ellipse2D.Double(vx - 2, vy - 9, 5, 16));
                g.setTransform(keep);
            }
        }
        // hood
        Path2D hood = new Path2D.Double();
        hood.moveTo(-56, 44);
        hood.curveTo(-78, -8, -38, -72, 0, -94);
        hood.curveTo(38, -72, 78, -8, 56, 44);
        hood.curveTo(34, 20, -34, 20, -56, 44);
        g.setPaint(new GradientPaint(0, -94, new Color(36, 120, 66), 0, 44, new Color(6, 28, 16)));
        g.fill(hood);
        g.setColor(a(glow, 220));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(hood);
        // mukha sa loob ng hood
        g.setPaint(new RadialGradientPaint(0f, -18f, 40f, new float[]{0f, 1f}, new Color[]{new Color(10, 26, 16), new Color(0, 4, 2)}));
        g.fill(new Ellipse2D.Double(-31, -52, 62, 68));
        for (int side = -1; side <= 1; side += 2) {
            double ex = side * 14, ey = -30;
            Path2D eye = new Path2D.Double();
            eye.moveTo(ex - side * 11, ey + 3); eye.quadTo(ex, ey - 9, ex + side * 11, ey - 2); eye.quadTo(ex, ey + 6, ex - side * 11, ey + 3);
            g.setPaint(new GradientPaint(0, (float) (ey - 9), new Color(230, 255, 240), 0, (float) (ey + 6), new Color(60, 230, 120)));
            g.fill(eye);
        }
        g.setColor(new Color(150, 255, 190)); // nakangising bibig
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D mouth = new Path2D.Double();
        mouth.moveTo(-16, -6); mouth.quadTo(0, 8, 16, -6);
        g.draw(mouth);
        for (int i = 0; i < 3; i++) { // lumulutang na berdeng orb
            double ox = -78 + i * 78, oy = -50 + (i % 2) * 70;
            g.setPaint(new RadialGradientPaint((float) ox, (float) oy, 14f, new float[]{0f, 1f}, new Color[]{new Color(220, 255, 230), a(glow, 0)}));
            g.fill(new Ellipse2D.Double(ox - 14, oy - 14, 28, 28));
        }
        for (int i = 0; i < 5; i++) { // tinik sa gilid ng hood
            double tx = -40 + i * 20;
            Path2D th = new Path2D.Double();
            th.moveTo(tx - 4, 22); th.lineTo(tx, 36); th.lineTo(tx + 4, 22); th.closePath();
            g.setColor(new Color(60, 170, 90));
            g.fill(th);
        }
    }

    // ===================== Hagorn: pulang hari ng Hatoria =====================

    private static void hagorn(Graphics2D g) {
        Color glow = new Color(255, 70, 50);
        aura(g, glow);
        Path2D cape = new Path2D.Double();
        cape.moveTo(-82, 8);
        cape.curveTo(-116, 56, -104, 92, -72, 98);
        cape.lineTo(72, 98);
        cape.curveTo(104, 92, 116, 56, 82, 8);
        cape.closePath();
        g.setPaint(new GradientPaint(0, 8, new Color(120, 14, 18), 0, 98, new Color(34, 4, 6)));
        g.fill(cape);
        g.setColor(a(new Color(255, 120, 60), 120));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = -4; i <= 4; i++) {
            Path2D f = new Path2D.Double();
            f.moveTo(i * 18, 16); f.curveTo(i * 24, 50, i * 28, 76, i * 30, 96);
            g.draw(f);
        }
        // dibdib na baluti na may kumikinang na rune
        Path2D chest = new Path2D.Double();
        chest.moveTo(-60, 34); chest.lineTo(60, 34); chest.lineTo(40, 98); chest.lineTo(-40, 98); chest.closePath();
        g.setPaint(new GradientPaint(0, 34, new Color(70, 62, 84), 0, 98, new Color(14, 10, 20)));
        g.fill(chest);
        g.setColor(new Color(255, 80, 50));
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-40, 44, 0, 74));
        g.draw(new Line2D.Double(40, 44, 0, 74));
        g.draw(new Line2D.Double(0, 74, 0, 96));
        g.setPaint(new RadialGradientPaint(0f, 74f, 14f, new float[]{0f, 1f}, new Color[]{new Color(255, 230, 160), new Color(255, 70, 40, 0)}));
        g.fill(new Ellipse2D.Double(-14, 60, 28, 28));
        for (int side = -1; side <= 1; side += 2) { // matutulis na balikat
            Path2D p = new Path2D.Double();
            p.moveTo(side * 44, 22); p.lineTo(side * 90, 4); p.lineTo(side * 112, 54); p.lineTo(side * 86, 76); p.lineTo(side * 52, 58); p.closePath();
            g.setPaint(new GradientPaint(0, 4, new Color(96, 88, 110), 0, 76, new Color(16, 12, 24)));
            g.fill(p);
            g.setColor(new Color(255, 90, 50));
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
            for (int i = 0; i < 3; i++) {
                Path2D sp = new Path2D.Double();
                sp.moveTo(side * (70 + i * 12), 12 + i * 12); sp.lineTo(side * (84 + i * 14), -14 + i * 8); sp.lineTo(side * (84 + i * 14), 22 + i * 12); sp.closePath();
                g.setColor(new Color(40, 34, 52));
                g.fill(sp);
                g.setColor(new Color(255, 90, 50));
                g.draw(sp);
            }
        }
        // mga sungay
        for (int side = -1; side <= 1; side += 2) {
            Path2D horn = new Path2D.Double();
            horn.moveTo(side * 34, -44);
            horn.curveTo(side * 84, -52, side * 108, -96, side * 92, -140 + 40);
            horn.curveTo(side * 84, -98, side * 58, -80, side * 26, -70);
            horn.closePath();
            g.setPaint(new GradientPaint(0, -100, new Color(255, 110, 60), 0, -44, new Color(60, 8, 10)));
            g.fill(horn);
            g.setColor(new Color(255, 170, 90));
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(horn);
        }
        // helm
        Ellipse2D helm = new Ellipse2D.Double(-46, -68, 92, 108);
        g.setPaint(new GradientPaint(0, -68, new Color(96, 88, 112), 0, 40, new Color(14, 10, 22)));
        g.fill(helm);
        g.setColor(new Color(255, 100, 60));
        g.setStroke(new BasicStroke(3f));
        g.draw(helm);
        Path2D crown = new Path2D.Double(); // korona
        crown.moveTo(-34, -52); crown.lineTo(-30, -84); crown.lineTo(-16, -62); crown.lineTo(-6, -96); crown.lineTo(0, -66);
        crown.lineTo(6, -96); crown.lineTo(16, -62); crown.lineTo(30, -84); crown.lineTo(34, -52); crown.closePath();
        g.setPaint(new GradientPaint(0, -96, new Color(255, 190, 90), 0, -52, new Color(150, 20, 14)));
        g.fill(crown);
        g.setColor(new Color(255, 120, 60));
        g.setStroke(new BasicStroke(2.2f));
        g.draw(crown);
        g.setColor(new Color(6, 3, 10)); // mukha
        g.fill(new RoundRectangle2D.Double(-31, -22, 62, 52, 22, 22));
        for (int side = -1; side <= 1; side += 2) {
            double ex = side * 17, ey = -4;
            Path2D eye = new Path2D.Double();
            eye.moveTo(ex - side * 13, ey - 8); eye.lineTo(ex + side * 11, ey + 1); eye.lineTo(ex - side * 8, ey + 7); eye.closePath();
            g.setPaint(new GradientPaint(0, (float) (ey - 8), new Color(255, 250, 220), 0, (float) (ey + 7), new Color(255, 70, 40)));
            g.fill(eye);
        }
        Path2D teeth = new Path2D.Double();
        teeth.moveTo(-22, 18);
        for (int i = 1; i <= 10; i++) teeth.lineTo(-22 + i * 4.4, 18 + (i % 2 == 1 ? 9 : 0));
        g.setColor(new Color(255, 150, 70));
        g.setStroke(new BasicStroke(2.4f));
        g.draw(teeth);
        g.setColor(new Color(255, 80, 50)); // tatak sa noo
        Path2D sigil = new Path2D.Double();
        sigil.moveTo(0, -48); sigil.lineTo(8, -34); sigil.lineTo(0, -22); sigil.lineTo(-8, -34); sigil.closePath();
        g.fill(sigil);
    }

    // ===================== Gargan: gintong bato ng Sapiro =====================

    private static void gargan(Graphics2D g) {
        Color glow = new Color(255, 215, 80);
        aura(g, glow);
        for (int side = -1; side <= 1; side += 2) { // malalaking balikat na bato
            Path2D sh = new Path2D.Double();
            sh.moveTo(side * 40, 28); sh.lineTo(side * 74, 6); sh.lineTo(side * 112, 22); sh.lineTo(side * 108, 70); sh.lineTo(side * 78, 92); sh.lineTo(side * 44, 70); sh.closePath();
            g.setPaint(new GradientPaint(0, 6, new Color(206, 172, 96), 0, 92, new Color(74, 56, 26)));
            g.fill(sh);
            g.setColor(new Color(255, 226, 120));
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(sh);
            g.setColor(new Color(50, 36, 14, 220)); // mga biyak
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(side * 70, 12, side * 82, 44));
            g.draw(new Line2D.Double(side * 82, 44, side * 96, 56));
            g.draw(new Line2D.Double(side * 82, 44, side * 70, 74));
            g.setColor(new Color(255, 230, 120)); // rune
            g.draw(new Line2D.Double(side * 92, 30, side * 100, 40));
        }
        RoundRectangle2D body = new RoundRectangle2D.Double(-58, 30, 116, 68, 20, 20);
        g.setPaint(new GradientPaint(0, 30, new Color(176, 144, 78), 0, 98, new Color(58, 42, 18)));
        g.fill(body);
        g.setColor(new Color(255, 220, 110));
        g.setStroke(new BasicStroke(2.6f));
        g.draw(body);
        g.setPaint(new RadialGradientPaint(0f, 64f, 26f, new float[]{0f, 1f}, new Color[]{new Color(255, 245, 170), a(glow, 0)}));
        g.fill(new Ellipse2D.Double(-26, 38, 52, 52));
        g.setColor(new Color(255, 230, 120));
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(-17, 47, 34, 34)); // bilog ng rune sa dibdib
        g.draw(new Line2D.Double(-12, 64, 12, 64));
        g.draw(new Line2D.Double(0, 52, 0, 76));
        // mga sungay
        for (int side = -1; side <= 1; side += 2) {
            Path2D horn = new Path2D.Double();
            horn.moveTo(side * 38, -52);
            horn.curveTo(side * 74, -56, side * 92, -84, side * 80, -104);
            horn.curveTo(side * 70, -82, side * 56, -70, side * 28, -66);
            horn.closePath();
            g.setPaint(new GradientPaint(0, -104, new Color(255, 232, 150), 0, -52, new Color(122, 88, 34)));
            g.fill(horn);
            g.setColor(new Color(90, 62, 22));
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(horn);
        }
        // ulo
        RoundRectangle2D head = new RoundRectangle2D.Double(-54, -66, 108, 92, 34, 34);
        g.setPaint(new GradientPaint(0, -66, new Color(222, 188, 112), 0, 26, new Color(96, 72, 34)));
        g.fill(head);
        g.setColor(new Color(255, 232, 140));
        g.setStroke(new BasicStroke(3f));
        g.draw(head);
        g.setColor(new Color(60, 42, 16, 230)); // mga biyak sa ulo
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-30, -64, -20, -40));
        g.draw(new Line2D.Double(-20, -40, -34, -22));
        g.draw(new Line2D.Double(34, -64, 24, -48));
        g.draw(new Line2D.Double(24, -48, 38, -30));
        Path2D brow = new Path2D.Double(); // mabigat na kilay
        brow.moveTo(-50, -42); brow.lineTo(-6, -26); brow.lineTo(-6, -44); brow.lineTo(-50, -54); brow.closePath();
        brow.moveTo(50, -42); brow.lineTo(6, -26); brow.lineTo(6, -44); brow.lineTo(50, -54); brow.closePath();
        g.setColor(new Color(72, 52, 20));
        g.fill(brow);
        for (int side = -1; side <= 1; side += 2) { // mga matang parang biyak na kumikinang
            RoundRectangle2D eye = new RoundRectangle2D.Double(side * 24 - 12, -35, 24, 10, 6, 6);
            g.setPaint(new GradientPaint(0, -35, new Color(255, 252, 200), 0, -25, new Color(255, 190, 40)));
            g.fill(eye);
        }
        g.setColor(new Color(40, 28, 10)); // bibig
        g.fill(new RoundRectangle2D.Double(-34, -4, 68, 22, 10, 10));
        for (int side = -1; side <= 1; side += 2) { // mga pangil na paakyat
            Path2D tusk = new Path2D.Double();
            tusk.moveTo(side * 22, 16); tusk.lineTo(side * 32, -18); tusk.lineTo(side * 12, 8); tusk.closePath();
            g.setColor(new Color(252, 244, 214));
            g.fill(tusk);
            g.setColor(new Color(150, 120, 60));
            g.setStroke(new BasicStroke(1.6f));
            g.draw(tusk);
        }
        g.setColor(new Color(255, 232, 130)); // rune sa noo
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-8, -60, 8, -60));
        g.draw(new Line2D.Double(0, -64, 0, -52));
    }
}
