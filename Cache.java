import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cache ng mga larawang hindi nagbabago (background, panel, brick, pamagat). Ginagawa ang larawan nang isang beses
 * sa mismong resolution ng screen at iginuguhit nang 1:1, kaya mabilis ang bawat frame kahit malaki ang screen.
 */
final class Cache {
    /** Kasalukuyang scale ng display (itinatakda ng GamePanel sa bawat paint). */
    static double SC = 1;
    private static final long MAX_PIXELS = 18_000_000L;   // ~72 MB na pinakamataas
    private static long pixels = 0;
    private static final LinkedHashMap<String, BufferedImage> MAP = new LinkedHashMap<>(64, 0.75f, true);

    interface Painter {
        /** Iguhit sa lohikal na coordinates; ang (0, 0) ay ang kaliwang itaas ng kahon. */
        void paint(Graphics2D g);
    }

    /** Bilang ng frame na na-paint na (para sa mga larawang nire-refresh paminsan-minsan). */
    static int FRAME = 0;
    private static final java.util.HashMap<String, Object[]> DYN = new java.util.HashMap<>();

    private Cache() {}

    /**
     * Para sa bahaging nagbabago pero hindi kailangang mag-update sa bawat frame (hal. mga panel sa gilid).
     * Nire-render ang larawan tuwing "period" na frame; sa pagitan, kinokopya lang ang huling larawan.
     */
    static void drawDynamic(Graphics2D g, String key, double x, double y, double w, double h, int period, Painter painter) {
        int pw = Math.max(1, (int) Math.ceil(w * SC)), ph = Math.max(1, (int) Math.ceil(h * SC));
        String k = key + "@" + pw + "x" + ph;
        Object[] e = DYN.get(k);
        if (e == null) {
            if (DYN.size() > 30) DYN.clear(); // nagbago-bago ang laki ng bintana: linisin
            e = new Object[]{new BufferedImage(pw, ph, BufferedImage.TYPE_INT_ARGB), -1000};
            DYN.put(k, e);
        }
        BufferedImage img = (BufferedImage) e[0];
        if (FRAME - (Integer) e[1] >= period) {
            Graphics2D ig = img.createGraphics();
            ig.setComposite(AlphaComposite.Clear);
            ig.fillRect(0, 0, pw, ph);
            ig.setComposite(AlphaComposite.SrcOver);
            Ui.aa(ig);
            ig.scale(pw / w, ph / h);
            painter.paint(ig);
            ig.dispose();
            e[1] = FRAME;
        }
        AffineTransform at = g.getTransform();
        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.translate(x, y);
        g.scale(w / pw, h / ph);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(img, 0, 0, null);
        if (old != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
        g.setTransform(at);
    }

    /** Iginuguhit ang kahon na may lohikal na posisyon (x, y) at laki (w, h). Ang painter ay tatawagin lang kung wala pa sa cache. */
    static void draw(Graphics2D g, String key, double x, double y, double w, double h, Painter painter) {
        draw(g, key, x, y, w, h, false, painter);
    }

    /** Kapag opaque=true, walang transparency ang larawan kaya mas mabilis i-blit (para sa mga background). */
    static void draw(Graphics2D g, String key, double x, double y, double w, double h, boolean opaque, Painter painter) {
        int pw = Math.max(1, (int) Math.ceil(w * SC)), ph = Math.max(1, (int) Math.ceil(h * SC));
        String k = key + "@" + pw + "x" + ph;
        BufferedImage img = MAP.get(k);
        if (img == null) {
            img = new BufferedImage(pw, ph, opaque ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
            Graphics2D ig = img.createGraphics();
            Ui.aa(ig);
            ig.scale(pw / w, ph / h);
            painter.paint(ig);
            ig.dispose();
            MAP.put(k, img);
            pixels += (long) pw * ph;
            Iterator<Map.Entry<String, BufferedImage>> it = MAP.entrySet().iterator();
            while (pixels > MAX_PIXELS && it.hasNext()) { // alisin ang pinakamatagal nang hindi nagagamit
                Map.Entry<String, BufferedImage> e = it.next();
                if (e.getValue() == img) continue;
                pixels -= (long) e.getValue().getWidth() * e.getValue().getHeight();
                it.remove();
            }
        }
        AffineTransform at = g.getTransform();
        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.translate(x, y);
        g.scale(w / pw, h / ph);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(img, 0, 0, null);
        if (old != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
        g.setTransform(at);
    }
}
