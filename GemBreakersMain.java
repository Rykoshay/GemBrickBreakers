import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;

/** Simula ng programa: gumagawa ng bintana at inilalagay ang GamePanel. */
public class GemBreakersMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("GEM BREAKERS: THE ENCANTADIA QUEST");
            GamePanel panel = new GamePanel();
            panel.setPreferredSize(new Dimension(560, 700));
            frame.setContentPane(panel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(360, 480));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
            panel.start();
        });
    }
}
