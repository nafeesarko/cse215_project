import java.awt.*;

public class Theme {
    public static final Color BG_DARK      = new Color(15, 17, 26);
    public static final Color BG_CARD      = new Color(24, 28, 42);
    public static final Color BG_SIDEBAR   = new Color(19, 22, 34);
    public static final Color ACCENT       = new Color(99, 102, 241);
    public static final Color ACCENT_HOVER = new Color(79, 82, 221);
    public static final Color SUCCESS      = new Color(34, 197, 94);
    public static final Color DANGER       = new Color(239, 68, 68);
    public static final Color WARNING      = new Color(245, 158, 11);
    public static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    public static final Color TEXT_MUTED   = new Color(100, 116, 139);
    public static final Color BORDER       = new Color(40, 46, 66);
    public static final Color TAG_BG       = new Color(30, 35, 55);

    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_EMOJI  = new Font("Segoe UI Emoji", Font.PLAIN, 36);

    public static void styleButton(javax.swing.JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static void styleTextField(javax.swing.JTextField tf) {
        tf.setBackground(new Color(30, 35, 55));
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(FONT_BODY);
        tf.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER, 1),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }
}
