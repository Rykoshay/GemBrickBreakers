import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/**
 * Mga detalyadong tanawin ng bawat kaharian na idinadagdag sa background (ginagawa nang isang beses at naka-cache):
 * Lireo (asul na langit na may lumulutang na isla), Adamya (berdeng sinaunang gubat), Hatoria (pulang bulkan at kuta ng Hathor),
 * at Sapiro (gintong canyon, guho ng templo, at kristal).
 */
final class Scenery {
    private Scenery() {}

    private static Color a(Color c, int alpha) {
        return Ui.alpha(c, alpha);
    }

    static void paint(Graphics2D g, int theme, int w, int h, Random r) {
        switch (theme) {
            case 0: lireo(g, w, h, r); break;
            case 1: adamya(g, w, h, r); break;
            case 2: hatoria(g, w, h, r); break;
            default: sapiro(g, w, h, r); break;
        }
    }

    // ===================== mga pangkaraniwang bahagi =====================

    private static void ellipseBlob(Graphics2D g, double cx, double cy, double rx, double ry, Color c) {
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) Math.max(rx, ry), new float[]{0f, 1f}, new Color[]{c, a(c, 0)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        AffineTransform keep = g.getTransform();
        g.translate(cx, cy);
        g.scale(1, ry / rx);
        g.translate(-cx, -cy);
        g.fill(new Ellipse2D.Double(cx - rx, cy - rx, rx * 2, rx * 2));
        g.setTransform(keep);
    }

    private static void ridge(Graphics2D g, int w, double base, double amp, double freq, double phase, Color c, Random r) {
        Path2D p = new Path2D.Double();
        p.moveTo(0, Config.H);
        for (int x = 0; x <= w; x += 20) {
            p.lineTo(x, base - amp * (0.5 + 0.5 * Math.sin(x * freq + phase)) - amp * 0.35 * Math.sin(x * freq * 2.7 + phase * 2) - r.nextInt(6));
        }
        p.lineTo(w, Config.H);
        p.closePath();
        g.setColor(c);
        g.fill(p);
    }

    // ===================== LIREO: kaharian ng hangin (asul) =====================

    private static void floatingIsland(Graphics2D g, double cx, double cy, double iw, double ih, Random r, boolean castle) {
        // talon sa ilalim ng isla
        Path2D rock = new Path2D.Double();
        rock.moveTo(cx - iw / 2, cy);
        rock.lineTo(cx + iw / 2, cy);
        int n = 8;
        for (int i = 1; i < n; i++) {
            double px = cx + iw / 2 - iw * i / n, depth = ih * (1 - Math.abs(i - n / 2.0) / (n / 2.0) * 0.6) * (0.75 + 0.5 * r.nextDouble());
            rock.lineTo(px, cy + depth);
        }
        rock.closePath();
        g.setPaint(new GradientPaint(0, (float) cy, new Color(96, 118, 160), 0, (float) (cy + ih), new Color(26, 36, 70)));
        g.fill(rock);
        g.setColor(new Color(160, 190, 235, 110));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(rock);
        // talon ng tubig mula sa isla
        g.setPaint(new GradientPaint(0, (float) (cy + 6), new Color(210, 240, 255, 150), 0, (float) (cy + ih + 170), new Color(210, 240, 255, 0)));
        g.fill(new Rectangle2D.Double(cx + iw * 0.12, cy + 6, 9, ih + 170));
        // damo sa ibabaw
        Ellipse2D top = new Ellipse2D.Double(cx - iw / 2, cy - 15, iw, 30);
        g.setPaint(new GradientPaint(0, (float) (cy - 15), new Color(120, 220, 200), 0, (float) (cy + 14), new Color(30, 110, 130)));
        g.fill(top);
        // mga puno
        for (int i = 0; i < 5; i++) {
            double tx = cx - iw * 0.4 + r.nextDouble() * iw * 0.8, ty = cy - 4;
            g.setColor(new Color(26, 80, 90));
            g.fill(new Ellipse2D.Double(tx - 7, ty - 18, 14, 20));
        }
        if (castle) {
            g.setColor(new Color(34, 48, 96));
            for (int i = 0; i < 5; i++) {
                double bx = cx - iw * 0.2 + i * iw * 0.1, bh = 36 + r.nextInt(46) + (i == 2 ? 30 : 0), bw = 13 + r.nextInt(6);
                g.fill(new Rectangle2D.Double(bx, cy - 8 - bh, bw, bh));
                Path2D roof = new Path2D.Double();
                roof.moveTo(bx - 3, cy - 8 - bh); roof.lineTo(bx + bw / 2, cy - 8 - bh - bw * 1.6); roof.lineTo(bx + bw + 3, cy - 8 - bh); roof.closePath();
                g.fill(roof);
                g.setColor(new Color(255, 236, 170, 210));
                g.fill(new Rectangle2D.Double(bx + bw / 2 - 1.5, cy - 8 - bh + 10, 3, 6));
                g.setColor(new Color(34, 48, 96));
            }
        }
    }

    private static void lireo(Graphics2D g, int w, int h, Random r) {
        // aurora sa itaas
        Color[] au = {new Color(110, 255, 220), new Color(130, 170, 255), new Color(210, 150, 255)};
        for (int k = 0; k < 3; k++) {
            Path2D band = new Path2D.Double();
            band.moveTo(0, 60 + k * 50);
            for (int x = 0; x <= w; x += 30) band.lineTo(x, 70 + k * 50 + 38 * Math.sin(x * 0.006 + k * 1.7) + 16 * Math.sin(x * 0.019 + k));
            for (int x = w; x >= 0; x -= 30) band.lineTo(x, 150 + k * 50 + 30 * Math.sin(x * 0.007 + k * 2.1));
            band.closePath();
            g.setPaint(new GradientPaint(0, 60 + k * 50, a(au[k], 54), 0, 190 + k * 50, a(au[k], 0)));
            g.fill(band);
        }
        // buwan
        double mx = w * 0.8, my = 170;
        ellipseBlob(g, mx, my, 240, 240, new Color(190, 225, 255, 70));
        g.setPaint(new RadialGradientPaint((float) mx, (float) my, 64f, new float[]{0f, 1f}, new Color[]{new Color(255, 255, 255), new Color(190, 215, 250)}));
        g.fill(new Ellipse2D.Double(mx - 64, my - 64, 128, 128));
        g.setColor(new Color(150, 180, 230, 90));
        for (int i = 0; i < 6; i++) g.fill(new Ellipse2D.Double(mx - 40 + r.nextInt(70), my - 40 + r.nextInt(70), 8 + r.nextInt(14), 8 + r.nextInt(14)));
        // mga ulap sa malayo
        for (int layer = 0; layer < 3; layer++) {
            for (int i = 0; i < w / 130; i++) {
                double cx = r.nextDouble() * w, cy = 210 + layer * 120 + r.nextInt(60);
                ellipseBlob(g, cx, cy, 130 + r.nextInt(80), 24 + layer * 8, new Color(210, 230, 255, 38 + layer * 14));
            }
        }
        // mga lumulutang na isla (mas malayo = mas maliit at mas malabo)
        double[][] isl = {{0.1, 330, 190, 90, 1}, {0.33, 500, 150, 70, 0}, {0.66, 400, 170, 80, 1}, {0.9, 560, 200, 90, 1}, {0.5, 250, 110, 50, 0}};
        for (double[] s : isl) floatingIsland(g, w * s[0], s[1], s[2], s[3], r, s[4] > 0);
        // dagat ng ulap at mga tuktok ng bundok
        ridge(g, w, 700, 70, 0.012, 1.0, new Color(30, 52, 108, 240), r);
        for (int i = 0; i < w / 90; i++) ellipseBlob(g, i * 90 + r.nextInt(60), 700 + r.nextInt(60), 120 + r.nextInt(60), 30, new Color(220, 238, 255, 80));
        ridge(g, w, 760, 40, 0.017, 2.4, new Color(18, 34, 80, 255), r);
        // mga guhit ng hangin
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 14; i++) {
            double sx = r.nextDouble() * w, sy = 130 + r.nextDouble() * 560;
            g.setColor(new Color(225, 245, 255, 40 + r.nextInt(40)));
            g.draw(new Arc2D.Double(sx, sy, 60 + r.nextInt(80), 14 + r.nextInt(16), 20, 200, Arc2D.OPEN));
        }
    }

    // ===================== ADAMYA: sinaunang gubat (berde) =====================

    private static void tree(Graphics2D g, double x, double base, double th, double canopy, Color trunk, Color leaf) {
        g.setColor(trunk);
        Path2D t = new Path2D.Double();
        t.moveTo(x - th / 2, base); t.curveTo(x - th * 0.4, base - canopy * 0.4, x - th * 0.3, base - canopy * 0.8, x - th * 0.25, base - canopy);
        t.lineTo(x + th * 0.25, base - canopy); t.curveTo(x + th * 0.3, base - canopy * 0.8, x + th * 0.4, base - canopy * 0.4, x + th / 2, base);
        t.closePath();
        g.fill(t);
        g.setColor(leaf);
        for (int i = 0; i < 7; i++) {
            double ang = i * 0.9, rr = canopy * (0.34 + 0.12 * (i % 3));
            g.fill(new Ellipse2D.Double(x + Math.cos(ang) * canopy * 0.32 - rr, base - canopy - 8 + Math.sin(ang) * canopy * 0.2 - rr * 0.8, rr * 2, rr * 1.6));
        }
    }

    private static void adamya(Graphics2D g, int w, int h, Random r) {
        // sinag ng liwanag mula sa itaas ng gubat
        for (int k = 0; k < 3 + w / 400; k++) {
            double bx = w * (0.08 + 0.84 * k / (2.0 + w / 400.0));
            Path2D ray = new Path2D.Double();
            ray.moveTo(bx, 0); ray.lineTo(bx + 56, 0); ray.lineTo(bx + 230, h); ray.lineTo(bx + 90, h); ray.closePath();
            g.setPaint(new GradientPaint((float) bx, 0, new Color(200, 255, 190, 46), (float) bx, h, new Color(200, 255, 190, 0)));
            g.fill(ray);
        }
        // mga punong nasa malayo (tatlong patong ng hamog)
        Color[] leaf = {new Color(16, 70, 40, 160), new Color(10, 54, 30, 210), new Color(6, 38, 22, 255)};
        Color[] trunk = {new Color(14, 50, 30, 150), new Color(8, 38, 24, 200), new Color(4, 26, 16, 255)};
        double[] base = {600, 660, 730};
        for (int layer = 0; layer < 3; layer++) {
            for (double x = -30; x < w + 30; x += 46 + r.nextInt(40) - layer * 8) {
                tree(g, x, base[layer], 12 + layer * 8, 110 + r.nextInt(70) + layer * 24, trunk[layer], leaf[layer]);
            }
            ellipseBlob(g, w / 2.0, base[layer] - 40, w * 0.7, 46, new Color(150, 255, 190, 30 + layer * 8)); // hamog
        }
        // mga higanteng puno sa gilid na may kumikinang na rune
        for (int side = 0; side < 2; side++) {
            double gx = side == 0 ? w * 0.03 : w * 0.97;
            tree(g, gx, 800, 150, 560, new Color(34, 22, 12), new Color(12, 70, 36));
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 7; i++) {
                double ry = 480 + i * 42;
                g.setColor(new Color(120, 255, 170, 150));
                g.draw(new Line2D.Double(gx - 18 + (i % 2) * 12, ry, gx + 8 + (i % 2) * 10, ry + 16));
            }
        }
        // mga nakabiting baging
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < w / 50; i++) {
            double vx = r.nextDouble() * w, len = 60 + r.nextInt(150);
            Path2D v = new Path2D.Double();
            v.moveTo(vx, 0); v.curveTo(vx + 20, len * 0.3, vx - 20, len * 0.7, vx + 6, len);
            g.setColor(new Color(40, 120, 60, 190));
            g.draw(v);
            for (int k = 1; k <= 4; k++) {
                g.setColor(new Color(110, 230, 140, 200));
                g.fill(new Ellipse2D.Double(vx + (k % 2 == 0 ? -9 : 3), len * k / 4.5, 10, 6));
            }
        }
        // lupa: lumot, kabute, at kristal
        g.setPaint(new GradientPaint(0, 730, new Color(20, 90, 44, 0), 0, h, new Color(26, 120, 60, 230)));
        g.fillRect(0, 730, w, h - 730);
        for (int i = 0; i < w / 60; i++) {
            double mx = r.nextDouble() * w, my = 730 + r.nextInt(60), sz = 8 + r.nextInt(14);
            Color cap = r.nextBoolean() ? new Color(90, 255, 200) : new Color(150, 255, 120);
            ellipseBlob(g, mx, my - sz, sz * 3, sz * 2.4, a(cap, 70));
            g.setColor(new Color(220, 245, 220));
            g.fill(new Rectangle2D.Double(mx - 2, my - sz, 4, sz));
            g.setPaint(new GradientPaint(0, (float) (my - sz * 1.8), cap, 0, (float) (my - sz * 0.6), cap.darker()));
            g.fill(new Arc2D.Double(mx - sz, my - sz * 1.9, sz * 2, sz * 1.6, 0, 180, Arc2D.CHORD));
        }
        for (int i = 0; i < w / 200 + 2; i++) { // berdeng kristal
            double kx = r.nextDouble() * w, ky = 770 + r.nextInt(25), kh = 26 + r.nextInt(30);
            ellipseBlob(g, kx, ky - kh / 2, 40, kh, new Color(100, 255, 170, 60));
            for (int j = -1; j <= 1; j++) {
                Path2D c = new Path2D.Double();
                double cx = kx + j * 11, ch = kh * (j == 0 ? 1 : 0.7);
                c.moveTo(cx - 6, ky); c.lineTo(cx - 4, ky - ch + 8); c.lineTo(cx, ky - ch); c.lineTo(cx + 4, ky - ch + 8); c.lineTo(cx + 6, ky); c.closePath();
                g.setPaint(new GradientPaint(0, (float) (ky - ch), new Color(210, 255, 225), 0, (float) ky, new Color(30, 170, 100)));
                g.fill(c);
            }
        }
        ellipseBlob(g, w * 0.5, 765, 150, 22, new Color(150, 255, 230, 90)); // maliit na lawa
    }

    // ===================== HATORIA: bulkan ng mga Hathor (pula) =====================

    private static void hatoria(Graphics2D g, int w, int h, Random r) {
        // maiitim na ulap ng bagyo
        for (int i = 0; i < w / 90 + 4; i++) ellipseBlob(g, r.nextDouble() * w, 60 + r.nextInt(220), 140 + r.nextInt(120), 34 + r.nextInt(24), new Color(24, 6, 10, 90));
        // malayong mga bundok na may pulang liwanag
        ridge(g, w, 560, 120, 0.009, 0.4, new Color(60, 12, 14, 200), r);
        // ang malaking bulkan (nasa gitna para kita sa likod ng laro)
        double vx = w * 0.5, vb = 700;
        Path2D vol = new Path2D.Double();
        vol.moveTo(vx - 300, vb); vol.lineTo(vx - 160, vb - 190); vol.lineTo(vx - 46, vb - 330); vol.lineTo(vx + 46, vb - 330); vol.lineTo(vx + 160, vb - 190); vol.lineTo(vx + 300, vb); vol.closePath();
        g.setPaint(new GradientPaint(0, (float) (vb - 330), new Color(70, 20, 20), 0, (float) vb, new Color(20, 6, 8)));
        g.fill(vol);
        ellipseBlob(g, vx, vb - 336, 190, 90, new Color(255, 110, 40, 150)); // liwanag ng bunganga
        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int k = 0; k < 4; k++) { // agos ng lava
            Path2D lava = new Path2D.Double();
            double sx = vx - 30 + k * 20;
            lava.moveTo(sx, vb - 326);
            lava.curveTo(sx + (k - 1.5) * 60, vb - 250, sx + (k - 1.5) * 110, vb - 160, sx + (k - 1.5) * 150, vb - 20);
            g.setColor(new Color(255, 150, 40, 90));
            g.draw(lava);
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(255, 220, 90, 200));
            g.draw(lava);
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        }
        for (int i = 0; i < 5; i++) { // usok at abo mula sa bulkan
            ellipseBlob(g, vx + (i - 2) * 36 + r.nextInt(30), vb - 380 - i * 54, 70 + i * 20, 46 + i * 10, new Color(60 + i * 8, 22, 20, 120));
        }
        // kuta ng mga Hathor sa kaliwa
        double fx = w * 0.18;
        g.setColor(new Color(22, 8, 12));
        double[][] tw = {{-110, 150, 32}, {-70, 230, 40}, {-24, 190, 34}, {26, 290, 46}, {80, 200, 36}, {122, 150, 30}};
        for (double[] t : tw) {
            g.fill(new Rectangle2D.Double(fx + t[0] - t[2] / 2, 700 - t[1], t[2], t[1]));
            Path2D spike = new Path2D.Double();
            spike.moveTo(fx + t[0] - t[2] / 2 - 4, 700 - t[1]); spike.lineTo(fx + t[0], 700 - t[1] - t[2] * 1.8); spike.lineTo(fx + t[0] + t[2] / 2 + 4, 700 - t[1]); spike.closePath();
            g.fill(spike);
            g.setColor(new Color(255, 90, 40, 220));
            for (int j = 0; j < 3; j++) g.fill(new Rectangle2D.Double(fx + t[0] - 2, 700 - t[1] + 20 + j * 42, 4, 11));
            g.setColor(new Color(22, 8, 12));
        }
        g.fill(new Rectangle2D.Double(fx - 130, 640, 280, 70));
        // matatalim na bato na may biyak ng lava
        for (int i = 0; i < w / 110; i++) {
            double sx = r.nextDouble() * w, sh = 60 + r.nextInt(120);
            Path2D rk = new Path2D.Double();
            rk.moveTo(sx - 24, 790); rk.lineTo(sx - 8, 790 - sh * 0.7); rk.lineTo(sx + 2, 790 - sh); rk.lineTo(sx + 10, 790 - sh * 0.6); rk.lineTo(sx + 26, 790); rk.closePath();
            g.setColor(new Color(14, 6, 8));
            g.fill(rk);
            g.setColor(new Color(255, 110, 40, 200));
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(sx - 2, 790 - sh * 0.3, sx + 4, 790 - sh * 0.62));
            g.draw(new Line2D.Double(sx + 4, 790 - sh * 0.62, sx - 4, 790 - sh * 0.86));
        }
        // ilog ng lava sa ilalim
        Path2D river = new Path2D.Double();
        river.moveTo(0, h);
        for (int x = 0; x <= w; x += 20) river.lineTo(x, 758 + 10 * Math.sin(x * 0.03) + 6 * Math.sin(x * 0.09));
        river.lineTo(w, h);
        river.closePath();
        g.setPaint(new GradientPaint(0, 752, new Color(255, 210, 70), 0, h, new Color(190, 30, 10)));
        g.fill(river);
        ellipseBlob(g, w / 2.0, 750, w * 0.6, 40, new Color(255, 120, 40, 90));
        g.setColor(new Color(255, 245, 160, 170));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < w / 40; i++) g.draw(new Line2D.Double(i * 40 + r.nextInt(20), 770 + r.nextInt(24), i * 40 + 24 + r.nextInt(20), 770 + r.nextInt(24)));
    }

    // ===================== SAPIRO: gintong canyon at guho (dilaw) =====================

    private static void pillar(Graphics2D g, double x, double base, double ph, boolean broken) {
        double pw = 30;
        g.setPaint(new GradientPaint((float) (x - pw / 2), 0, new Color(214, 176, 100), (float) (x + pw / 2), 0, new Color(110, 78, 30)));
        double top = base - ph;
        Path2D p = new Path2D.Double();
        p.moveTo(x - pw / 2, base); p.lineTo(x - pw / 2, top + (broken ? 14 : 0));
        if (broken) { p.lineTo(x - 6, top - 6); p.lineTo(x + 4, top + 10); p.lineTo(x + pw / 2, top - 4); }
        else { p.lineTo(x + pw / 2, top); }
        p.lineTo(x + pw / 2, base);
        p.closePath();
        g.fill(p);
        g.setColor(new Color(70, 48, 16, 200));
        g.setStroke(new BasicStroke(1.6f));
        for (int i = 0; i < 5; i++) g.draw(new Line2D.Double(x - pw / 2 + 6 + i * 5, top + 12, x - pw / 2 + 6 + i * 5, base)); // mga uka
        if (!broken) {
            g.setColor(new Color(230, 190, 110));
            g.fill(new RoundRectangle2D.Double(x - pw / 2 - 7, top - 12, pw + 14, 14, 4, 4));
            g.fill(new RoundRectangle2D.Double(x - pw / 2 - 5, base - 8, pw + 10, 10, 4, 4));
        }
    }

    private static void sapiro(Graphics2D g, int w, int h, Random r) {
        // napakalaking araw
        double sx = w * 0.5, sy = 500;
        ellipseBlob(g, sx, sy, 420, 330, new Color(255, 230, 120, 90));
        g.setPaint(new RadialGradientPaint((float) sx, (float) sy, 110f, new float[]{0f, 0.8f, 1f}, new Color[]{new Color(255, 255, 220), new Color(255, 226, 120), new Color(255, 190, 60, 0)}));
        g.fill(new Ellipse2D.Double(sx - 110, sy - 110, 220, 220));
        // mga mesa ng canyon
        ridge(g, w, 600, 110, 0.007, 0.5, new Color(168, 112, 30, 190), r);
        ridge(g, w, 650, 90, 0.011, 1.8, new Color(124, 78, 20, 230), r);
        ridge(g, w, 700, 70, 0.015, 3.1, new Color(84, 52, 14, 255), r);
        g.setColor(new Color(255, 215, 120, 60));
        g.setStroke(new BasicStroke(1.4f));
        for (int i = 0; i < w / 14; i++) g.draw(new Line2D.Double(i * 14, 640 + r.nextInt(50), i * 14 + 30, 640 + r.nextInt(50))); // patong-patong na bato
        // guho ng templo sa magkabilang gilid
        for (int side = 0; side < 2; side++) {
            double bx = side == 0 ? w * 0.1 : w * 0.9, dir = side == 0 ? 1 : -1;
            g.setColor(new Color(120, 82, 30));
            g.fill(new Rectangle2D.Double(bx - 120, 740, 240, 14));
            g.setColor(new Color(150, 106, 40));
            g.fill(new Rectangle2D.Double(bx - 100, 726, 200, 14));
            pillar(g, bx - 70 * dir, 726, 230, false);
            pillar(g, bx - 10 * dir, 726, 170, true);
            pillar(g, bx + 50 * dir, 726, 260, false);
            g.setColor(new Color(214, 176, 100));
            g.setStroke(new BasicStroke(18f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND)); // sirang arko
            g.draw(new Arc2D.Double(bx - 70 * dir - (dir > 0 ? 0 : 120), 490, 120, 90, dir > 0 ? 90 : 0, 90, Arc2D.OPEN));
        }
        // mga gintong kristal
        for (int i = 0; i < w / 150 + 3; i++) {
            double kx = r.nextDouble() * w, ky = 760 + r.nextInt(20), kh = 40 + r.nextInt(60);
            ellipseBlob(g, kx, ky - kh / 2, 60, kh * 0.9, new Color(255, 220, 90, 70));
            for (int j = -2; j <= 2; j++) {
                Path2D c = new Path2D.Double();
                double cx = kx + j * 11, ch = kh * (1 - Math.abs(j) * 0.2);
                c.moveTo(cx - 6, ky); c.lineTo(cx - 5, ky - ch + 10); c.lineTo(cx, ky - ch); c.lineTo(cx + 5, ky - ch + 10); c.lineTo(cx + 6, ky); c.closePath();
                g.setPaint(new GradientPaint(0, (float) (ky - ch), new Color(255, 250, 200), 0, (float) ky, new Color(220, 150, 20)));
                g.fill(c);
                g.setColor(new Color(255, 255, 255, 120));
                g.setStroke(new BasicStroke(1f));
                g.draw(new Line2D.Double(cx - 1, ky - ch + 4, cx - 2, ky - 4));
            }
        }
        // buhanginan sa harapan
        Path2D dune = new Path2D.Double();
        dune.moveTo(0, h);
        for (int x = 0; x <= w; x += 20) dune.lineTo(x, 776 + 16 * Math.sin(x * 0.01 + 1) + 7 * Math.sin(x * 0.04));
        dune.lineTo(w, h);
        dune.closePath();
        g.setPaint(new GradientPaint(0, 760, new Color(214, 164, 70), 0, h, new Color(130, 88, 28)));
        g.fill(dune);
        g.setColor(new Color(255, 222, 130, 70));
        g.setStroke(new BasicStroke(1.2f));
        for (int i = 0; i < w / 18; i++) g.draw(new Arc2D.Double(i * 18, 782 + r.nextInt(14), 36, 7, 0, 180, Arc2D.OPEN)); // guhit ng hangin sa buhangin
        // mga lumulutang na rune
        for (int i = 0; i < w / 90 + 5; i++) {
            double rx = r.nextDouble() * w, ry = 140 + r.nextDouble() * 400, sz = 5 + r.nextInt(6);
            Path2D d = new Path2D.Double();
            d.moveTo(rx, ry - sz * 1.4); d.lineTo(rx + sz, ry); d.lineTo(rx, ry + sz * 1.4); d.lineTo(rx - sz, ry); d.closePath();
            g.setColor(new Color(255, 236, 150, 120));
            g.fill(d);
        }
    }
}
