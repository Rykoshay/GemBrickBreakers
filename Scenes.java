import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

/**
 * Ang storyline scene (parang visual novel): larawan ng kaharian sa itaas, mga karakter na
 * nag-uusap, at dialogue box sa ibaba. Ang lahat ng larawan ay iginuhit sa code at ini-cache.
 */
final class Scenes {
    static final int PW = 280, PH = 330;   // laki ng larawan ng portrait
    private static final HashMap<String, BufferedImage> PORTRAITS = new HashMap<>();
    private static final HashMap<Integer, BufferedImage> SCENES = new HashMap<>();

    private Scenes() {}

    // ===================== mga karakter =====================

    /** Kung ang pangalan ay isa sa mga halimaw na boss, ibinabalik ang kaharian nito (0..3); kung hindi, -1. */
    private static int guardianRealm(String who) {
        for (int i = 0; i < LevelManager.GUARDIANS.length; i++) {
            if (LevelManager.GUARDIANS[i].equalsIgnoreCase(who)) return i;
        }
        return -1;
    }

    /** Aling gilid ng eksena nakatayo ang karakter. */
    private static boolean onLeft(String who) {
        return who.equals("AMIHAN") || who.equals("ALENA") || who.equals("QUEEN MINE-A");
    }

    static String pretty(String speaker) {
        StringBuilder sb = new StringBuilder();
        boolean up = true;
        for (char c : speaker.toLowerCase().toCharArray()) {
            sb.append(up ? Character.toUpperCase(c) : c);
            up = c == ' ';
        }
        return sb.toString();
    }

    static BufferedImage portrait(String who, boolean dim) {
        String key = who + (dim ? "#dim" : "");
        BufferedImage img = PORTRAITS.get(key);
        if (img != null) return img;
        img = new BufferedImage(PW, PH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Ui.aa(g);
        int gr = guardianRealm(who);
        int hi = Heroes.indexOf(who);
        if (gr >= 0) { // ang mga halimaw na boss ay kapareho ng nasa laban
            g.translate(PW / 2.0, 190);
            g.scale(1.45, 1.45);
            Monsters.drawStatic(g, gr);
            g.scale(1 / 1.45, 1 / 1.45);
            g.translate(-PW / 2.0, -190);
        } else if (hi >= 0) { // ang mga Sang'gre ay kapareho ng sa Choose Your Champion, nakakrop mula baywang pataas
            AffineTransform keepT = g.getTransform();
            g.translate(-52, -36);
            g.scale(1.2, 1.2);
            Heroes.drawFigure(g, hi);
            g.setTransform(keepT);
        }
        if (dim) { // mas madilim ang hindi nagsasalita
            g.setComposite(AlphaComposite.SrcAtop);
            g.setColor(new Color(10, 6, 30, 150));
            g.fillRect(0, 0, PW, PH);
        }
        g.dispose();
        PORTRAITS.put(key, img);
        return img;
    }

    private static Color shade(Color c, double f) {
        return new Color(Math.max(0, Math.min(255, (int) (c.getRed() * f))), Math.max(0, Math.min(255, (int) (c.getGreen() * f))),
                Math.max(0, Math.min(255, (int) (c.getBlue() * f))));
    }

    // ===================== larawan ng kaharian =====================

    /** Larawan ng kaharian sa likod ng mga karakter: maulap na langit, kastilyo, at usok. */
    static BufferedImage scene(int theme) {
        BufferedImage img = SCENES.get(theme);
        if (img != null) return img;
        int w = 592, h = 400;
        img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Ui.aa(g);
        Color top, bot, glow;
        switch (theme) {
            case 0: top = new Color(10, 28, 58); bot = new Color(86, 142, 176); glow = new Color(190, 235, 255); break;
            case 1: top = new Color(4, 34, 20); bot = new Color(44, 150, 84); glow = new Color(170, 255, 190); break;
            case 2: top = new Color(40, 6, 10); bot = new Color(210, 60, 30); glow = new Color(255, 170, 90); break;
            case 3: top = new Color(50, 36, 8); bot = new Color(220, 170, 50); glow = new Color(255, 236, 140); break;
            default: top = new Color(26, 18, 52); bot = new Color(168, 78, 66); glow = new Color(255, 190, 120); break;
        }
        g.setPaint(new GradientPaint(0, 0, top, 0, h, bot));
        g.fillRect(0, 0, w, h);
        Random r = new Random(theme * 17L + 5);
        g.setPaint(new RadialGradientPaint(w / 2f, 250f, 280f, new float[]{0f, 1f}, new Color[]{Ui.alpha(glow, 150), Ui.alpha(glow, 0)}));
        g.fillRect(0, 0, w, h);
        for (int i = 0; i < 14; i++) { // maitim na ulap at usok
            double x = r.nextDouble() * w, y = 20 + r.nextDouble() * 220, rw = 90 + r.nextDouble() * 150, rh = 24 + r.nextDouble() * 36;
            g.setColor(new Color(20, 14, 30, 60));
            g.fill(new Ellipse2D.Double(x - rw / 2, y - rh / 2, rw, rh));
        }
        Path2D hills = new Path2D.Double();
        hills.moveTo(0, h);
        for (int x = 0; x <= w; x += 24) hills.lineTo(x, 300 - 40 * Math.sin(x * 0.012 + theme) - r.nextInt(18));
        hills.lineTo(w, h);
        hills.closePath();
        g.setColor(new Color(24, 18, 34, 200));
        g.fill(hills);
        // kastilyo
        Color stone = new Color(14, 10, 22);
        double[] tx = {170, 205, 240, 276, 296, 316, 352, 388, 424};
        double[] th = {110, 150, 124, 170, 230, 170, 124, 150, 110};
        for (int i = 0; i < tx.length; i++) {
            double wdt = i == 4 ? 46 : 30 + r.nextInt(8);
            double x = tx[i] + 40, bottom = 330;
            g.setColor(stone);
            g.fill(new Rectangle2D.Double(x - wdt / 2, bottom - th[i], wdt, th[i]));
            Path2D roof = new Path2D.Double();
            roof.moveTo(x - wdt / 2 - 5, bottom - th[i]); roof.lineTo(x, bottom - th[i] - wdt * 1.15); roof.lineTo(x + wdt / 2 + 5, bottom - th[i]); roof.closePath();
            g.fill(roof);
            g.setColor(new Color(255, 205, 100, 210));
            for (int j = 0; j < 3; j++) g.fill(new Rectangle2D.Double(x - 3, bottom - th[i] + 22 + j * 34, 6, 12));
        }
        g.setColor(stone);
        g.fill(new Rectangle2D.Double(150, 318, 340, 40));
        Path2D rubble = new Path2D.Double();
        rubble.moveTo(0, h);
        for (int x = 0; x <= w; x += 20) rubble.lineTo(x, 356 + r.nextInt(20) - 10);
        rubble.lineTo(w, h);
        rubble.closePath();
        g.setColor(new Color(10, 7, 16));
        g.fill(rubble);
        for (int i = 0; i < 6; i++) { // mga hanay ng usok
            double x = 120 + r.nextDouble() * 360;
            g.setPaint(new GradientPaint(0, 330, new Color(30, 20, 30, 140), 0, 60, new Color(30, 20, 30, 0)));
            g.fill(new Ellipse2D.Double(x - 12, 60, 24, 280));
        }
        g.setPaint(new RadialGradientPaint(w / 2f, h / 2f, 360f, new float[]{0.45f, 1f}, new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 170)}));
        g.fillRect(0, 0, w, h);
        g.dispose();
        SCENES.put(theme, img);
        return img;
    }

    // ===================== ang storyline card =====================

    static void card(Graphics2D g, GamePanel p) {
        Ui.backdrop(g, p, p.cardTheme);
        if (p.cardIndex >= p.cards.size()) return;
        Card c = p.cards.get(p.cardIndex);
        double fx = 24, fy = 76, fw = 592, fh = 400;
        RoundRectangle2D frame = new RoundRectangle2D.Double(fx, fy, fw, fh, 24, 24);
        Shape oldClip = g.getClip();
        g.clip(frame);
        g.drawImage(scene(p.cardTheme), (int) fx, (int) fy, null);

        // hanapin ang kasalukuyang kaliwa at kanang karakter sa eksena
        String left = null, right = null;
        for (int i = p.cardIndex; i >= 0 && (left == null || right == null); i--) {
            String s = p.cards.get(i).speaker;
            if (s.equals("NARRATOR")) continue;
            if (onLeft(s)) { if (left == null) left = s; } else if (right == null) right = s;
        }
        boolean narrator = c.speaker.equals("NARRATOR");
        if (left == null && right == null) Ui.emblem(g, fx + fw / 2, fy + 200, 78, p.time);
        for (int side = 0; side < 2; side++) {
            String who = side == 0 ? left : right;
            if (who == null) continue;
            boolean active = who.equals(c.speaker);
            double sc = active ? 1.08 : 0.94;
            double w = PW * sc, h = PH * sc;
            double bob = active ? Math.sin(p.time * 2.2) * 2.5 : 0;
            double x = side == 0 ? fx + 6 : fx + fw - 6 - w;
            double y = fy + fh - h + 12 + bob;
            if (active) {
                g.setPaint(new RadialGradientPaint((float) (x + w / 2), (float) (y + h * 0.4), 150f, new float[]{0f, 1f},
                        new Color[]{Ui.alpha(c.color, 130), Ui.alpha(c.color, 0)}));
                g.fill(new Ellipse2D.Double(x + w / 2 - 150, y + h * 0.4 - 150, 300, 300));
            }
            BufferedImage img = portrait(who, !active && !narrator ? true : narrator);
            if (side == 0) g.drawImage(img, (int) x, (int) y, (int) w, (int) h, null);
            else g.drawImage(img, (int) (x + w), (int) y, (int) -w, (int) h, null);
        }
        g.setClip(oldClip);
        g.setColor(Ui.alpha(c.color, 70));
        g.setStroke(new BasicStroke(8f));
        g.draw(frame);
        g.setColor(Ui.alpha(c.color, 230));
        g.setStroke(new BasicStroke(2.4f));
        g.draw(frame);
        // mga name plate
        String[] names = {left, right};
        for (int side = 0; side < 2; side++) {
            if (names[side] == null) continue;
            boolean active = names[side].equals(c.speaker);
            double pw = 190, px = side == 0 ? fx + 22 : fx + fw - 22 - pw, py = fy + fh - 44;
            g.setColor(new Color(10, 8, 28, active ? 225 : 150));
            g.fill(new RoundRectangle2D.Double(px, py, pw, 30, 14, 14));
            g.setColor(Ui.alpha(c.color, active ? 255 : 110));
            g.setStroke(new BasicStroke(1.8f));
            g.draw(new RoundRectangle2D.Double(px, py, pw, 30, 14, 14));
            Ui.text(g, pretty(names[side]), Ui.serif(Font.BOLD, 17), active ? Color.WHITE : new Color(180, 175, 205), px + pw / 2, py + 21, 1);
        }

        // dialogue box
        double bx = 24, by = 488, bw = 592, bh = 236;
        Ui.panel(g, bx, by, bw, bh, c.color);
        g.setColor(new Color(20, 12, 46));
        g.fill(new RoundRectangle2D.Double(bx + 18, by - 14, 220, 30, 14, 14));
        g.setColor(c.color);
        g.setStroke(new BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(bx + 18, by - 14, 220, 30, 14, 14));
        Ui.text(g, pretty(c.speaker), Ui.serif(Font.BOLD, 18), c.color, bx + 128, by + 7, 1);
        if (c.tag != null && !c.tag.isEmpty()) Ui.text(g, c.tag, new Font("SansSerif", Font.BOLD, 12), Ui.GOLD, bx + 24, by + 44, 0);
        int size = 23;
        Font tf = Ui.serif(Font.BOLD, size);
        g.setFont(tf);
        while (g.getFontMetrics().stringWidth(c.title) > 540 && size > 15) {
            size--;
            tf = Ui.serif(Font.BOLD, size);
            g.setFont(tf);
        }
        Ui.text(g, c.title, tf, Color.WHITE, bx + 24, by + 74, 0);
        Font bf = Ui.serif(Font.PLAIN, 18);
        g.setFont(bf);
        List<String> lines = Ui.wrap(g, c.text, 540);
        int budget = (int) p.cardChars;
        double y = by + 106;
        for (String line : lines) {
            if (budget <= 0) break;
            String shown = line.length() <= budget ? line : line.substring(0, budget);
            budget -= line.length() + 1;
            Ui.text(g, shown, bf, Ui.INK, bx + 24, y, 0);
            y += 25;
        }
        int n = p.cards.size();
        for (int i = 0; i < n; i++) {
            g.setColor(i == p.cardIndex ? c.color : new Color(255, 255, 255, 70));
            g.fill(new Ellipse2D.Double(bx + 26 + i * 14, by + bh - 24, 7, 7));
        }
        Ui.buttons(g, p);
    }
}
