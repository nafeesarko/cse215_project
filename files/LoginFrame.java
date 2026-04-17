import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginFrame() {
        setTitle("ShopEasy – Sign In");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 17, 26), getWidth(), getHeight(), new Color(22, 25, 42));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setBorder(new EmptyBorder(40, 50, 40, 50));

        // Logo area
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel("🛍️", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("ShopEasy", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Your premium shopping destination", SwingConstants.CENTER);
        subLabel.setFont(Theme.FONT_SMALL);
        subLabel.setForeground(Theme.TEXT_MUTED);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoPanel.add(iconLabel);
        logoPanel.add(Box.createVerticalStrut(6));
        logoPanel.add(titleLabel);
        logoPanel.add(Box.createVerticalStrut(4));
        logoPanel.add(subLabel);

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(30, 0, 0, 0));

        formPanel.add(makeLabel("Username"));
        formPanel.add(Box.createVerticalStrut(6));
        usernameField = new JTextField();
        Theme.styleTextField(usernameField);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formPanel.add(usernameField);

        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(makeLabel("Password"));
        formPanel.add(Box.createVerticalStrut(6));
        passwordField = new JPasswordField();
        Theme.styleTextField(passwordField);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formPanel.add(passwordField);

        formPanel.add(Box.createVerticalStrut(8));
        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(statusLabel);

        formPanel.add(Box.createVerticalStrut(16));

        JButton loginBtn = new JButton("Sign In");
        Theme.styleButton(loginBtn, Theme.ACCENT, Color.WHITE);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());
        formPanel.add(loginBtn);

        formPanel.add(Box.createVerticalStrut(12));

        JButton registerBtn = new JButton("Create Account");
        Theme.styleButton(registerBtn, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> showRegisterDialog());
        formPanel.add(registerBtn);

        formPanel.add(Box.createVerticalStrut(16));

        JLabel hint = new JLabel("Demo: admin/admin123  or  john/pass123");
        hint.setFont(Theme.FONT_SMALL);
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(hint);

        // Enter key
        passwordField.addActionListener(e -> doLogin());

        root.add(logoPanel, BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_BOLD);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            return;
        }
        User user = AppState.getInstance().login(username, password);
        if (user == null) {
            statusLabel.setText("Invalid username or password.");
            passwordField.setText("");
        } else {
            AppState.getInstance().setCurrentUser(user);
            dispose();
            if (user.isAdmin()) {
                new AdminFrame().setVisible(true);
            } else {
                new ShopFrame().setVisible(true);
            }
        }
    }

    private void showRegisterDialog() {
        JDialog dialog = new JDialog(this, "Create Account", true);
        dialog.setSize(380, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(Theme.BG_DARK);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel title = new JLabel("Create Account");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        JTextField uField = new JTextField(); Theme.styleTextField(uField);
        uField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JTextField eField = new JTextField(); Theme.styleTextField(eField);
        eField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JPasswordField pField = new JPasswordField(); Theme.styleTextField(pField);
        pField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JPasswordField p2Field = new JPasswordField(); Theme.styleTextField(p2Field);
        p2Field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel errLabel = new JLabel(" ");
        errLabel.setFont(Theme.FONT_SMALL);
        errLabel.setForeground(Theme.DANGER);
        errLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(fieldRow("Username")); panel.add(Box.createVerticalStrut(4));
        panel.add(uField); panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Email")); panel.add(Box.createVerticalStrut(4));
        panel.add(eField); panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Password")); panel.add(Box.createVerticalStrut(4));
        panel.add(pField); panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Confirm Password")); panel.add(Box.createVerticalStrut(4));
        panel.add(p2Field); panel.add(Box.createVerticalStrut(8));
        panel.add(errLabel); panel.add(Box.createVerticalStrut(12));

        JButton regBtn = new JButton("Register");
        Theme.styleButton(regBtn, Theme.ACCENT, Color.WHITE);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        regBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        regBtn.addActionListener(e -> {
            String u = uField.getText().trim();
            String em = eField.getText().trim();
            String p = new String(pField.getPassword());
            String p2 = new String(p2Field.getPassword());
            if (u.isEmpty() || em.isEmpty() || p.isEmpty()) { errLabel.setText("All fields required."); return; }
            if (!p.equals(p2)) { errLabel.setText("Passwords do not match."); return; }
            if (p.length() < 4) { errLabel.setText("Password must be 4+ characters."); return; }
            if (AppState.getInstance().register(u, p, em)) {
                JOptionPane.showMessageDialog(dialog, "Account created! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                errLabel.setText("Username already exists.");
            }
        });
        panel.add(regBtn);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private JLabel fieldRow(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BOLD);
        l.setForeground(Theme.TEXT_PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
