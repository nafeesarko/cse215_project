import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminFrame extends JFrame {
    private AppState state = AppState.getInstance();
    private JTable productsTable;
    private DefaultTableModel productsModel;
    private JTable ordersTable;
    private DefaultTableModel ordersModel;
    private JTable usersTable;
    private DefaultTableModel usersModel;
    private JLabel statsLabel;

    public AdminFrame() {
        setTitle("ShopEasy – Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_DARK);
        root.add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG_DARK);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.setFont(Theme.FONT_BOLD);
        tabs.addTab("📦 Products", buildProductsTab());
        tabs.addTab("📋 Orders", buildOrdersTab());
        tabs.addTab("👥 Users", buildUsersTab());
        tabs.addTab("📊 Dashboard", buildDashboardTab());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_SIDEBAR);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel logo = new JLabel("🛍️  ShopEasy  |  Admin Panel");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Theme.TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel userLabel = new JLabel("🔑 " + state.getCurrentUser().getUsername());
        userLabel.setFont(Theme.FONT_BODY);
        userLabel.setForeground(Theme.WARNING);

        JButton shopBtn = new JButton("View Shop");
        Theme.styleButton(shopBtn, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        shopBtn.addActionListener(e -> {
            dispose();
            new ShopFrame().setVisible(true);
        });

        JButton logoutBtn = new JButton("Logout");
        Theme.styleButton(logoutBtn, Theme.DANGER, Color.WHITE);
        logoutBtn.addActionListener(e -> {
            state.setCurrentUser(null);
            dispose();
            new LoginFrame().setVisible(true);
        });

        right.add(userLabel);
        right.add(shopBtn);
        right.add(logoutBtn);

        bar.add(logo, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─── PRODUCTS TAB ──────────────────────────────────────────────────────────
    private JPanel buildProductsTab() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(Theme.BG_DARK);

        String[] cols = {"ID", "Name", "Category", "Price ($)", "Stock", "Description"};
        productsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        productsTable = new JTable(productsModel);
        styleTable(productsTable);
        productsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        productsTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        productsTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        productsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        productsTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        productsTable.getColumnModel().getColumn(5).setPreferredWidth(260);
        loadProducts();

        JScrollPane scroll = new JScrollPane(productsTable);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.BG_CARD);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        toolbar.setBackground(Theme.BG_DARK);

        JButton addBtn = new JButton("+ Add Product");
        Theme.styleButton(addBtn, Theme.ACCENT, Color.WHITE);
        addBtn.addActionListener(e -> showAddProductDialog());

        JButton editBtn = new JButton("✏ Edit");
        Theme.styleButton(editBtn, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        editBtn.addActionListener(e -> editSelectedProduct());

        JButton deleteBtn = new JButton("🗑 Delete");
        Theme.styleButton(deleteBtn, Theme.DANGER, Color.WHITE);
        deleteBtn.addActionListener(e -> deleteSelectedProduct());

        toolbar.add(addBtn); toolbar.add(editBtn); toolbar.add(deleteBtn);

        p.add(toolbar, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void loadProducts() {
        productsModel.setRowCount(0);
        for (Product pr : state.getProducts()) {
            productsModel.addRow(new Object[]{
                pr.getId(), pr.getName(), pr.getCategory(),
                String.format("%.2f", pr.getPrice()), pr.getStock(), pr.getDescription()
            });
        }
    }

    private void showAddProductDialog() {
        showProductDialog(null);
    }

    private void editSelectedProduct() {
        int row = productsTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product first."); return; }
        int id = (int) productsModel.getValueAt(row, 0);
        Product p = state.getProducts().stream().filter(pr -> pr.getId() == id).findFirst().orElse(null);
        if (p != null) showProductDialog(p);
    }

    private void showProductDialog(Product existing) {
        JDialog d = new JDialog(this, existing == null ? "Add Product" : "Edit Product", true);
        d.setSize(420, 440);
        d.setLocationRelativeTo(this);

        JPanel p = new JPanel();
        p.setBackground(Theme.BG_DARK);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel(existing == null ? "Add New Product" : "Edit Product");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(title); p.add(Box.createVerticalStrut(16));

        JTextField nameF = new JTextField(existing != null ? existing.getName() : "");
        JTextField catF = new JTextField(existing != null ? existing.getCategory() : "");
        JTextField priceF = new JTextField(existing != null ? String.valueOf(existing.getPrice()) : "");
        JTextField stockF = new JTextField(existing != null ? String.valueOf(existing.getStock()) : "");
        JTextField descF = new JTextField(existing != null ? existing.getDescription() : "");
        JTextField emojiF = new JTextField(existing != null ? existing.getEmoji() : "🎁");

        JTextField[] fields = {nameF, catF, priceF, stockF, descF, emojiF};
        String[] labels = {"Name", "Category", "Price ($)", "Stock", "Description", "Emoji"};
        for (int i = 0; i < fields.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(Theme.FONT_BOLD); lbl.setForeground(Theme.TEXT_PRIMARY);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(lbl); p.add(Box.createVerticalStrut(4));
            Theme.styleTextField(fields[i]);
            fields[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            p.add(fields[i]); p.add(Box.createVerticalStrut(8));
        }

        JLabel errLabel = new JLabel(" ");
        errLabel.setFont(Theme.FONT_SMALL);
        errLabel.setForeground(Theme.DANGER);
        errLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(errLabel);

        JButton saveBtn = new JButton("Save");
        Theme.styleButton(saveBtn, Theme.ACCENT, Color.WHITE);
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                String cat = catF.getText().trim();
                double price = Double.parseDouble(priceF.getText().trim());
                int stock = Integer.parseInt(stockF.getText().trim());
                String desc = descF.getText().trim();
                String emoji = emojiF.getText().trim();
                if (name.isEmpty() || cat.isEmpty()) throw new Exception("Name/category required.");
                if (price < 0 || stock < 0) throw new Exception("Price/stock must be ≥ 0.");
                if (existing == null) {
                    state.addProduct(new Product(state.getNextProductId(), name, cat, price, stock, desc, emoji));
                } else {
                    existing.setName(name); existing.setPrice(price); existing.setStock(stock);
                }
                loadProducts();
                d.dispose();
            } catch (NumberFormatException ex) {
                errLabel.setText("Invalid number format.");
            } catch (Exception ex) {
                errLabel.setText(ex.getMessage());
            }
        });
        p.add(Box.createVerticalStrut(8));
        p.add(saveBtn);

        d.setContentPane(p);
        d.setVisible(true);
    }

    private void deleteSelectedProduct() {
        int row = productsTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product first."); return; }
        int id = (int) productsModel.getValueAt(row, 0);
        int choice = JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            state.removeProduct(id);
            loadProducts();
        }
    }

    // ─── ORDERS TAB ────────────────────────────────────────────────────────────
    private JPanel buildOrdersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);

        String[] cols = {"Order ID", "Username", "Date", "Coupon", "Total ($)", "Items"};
        ordersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        styleTable(ordersTable);
        loadOrders();

        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.BG_CARD);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        toolbar.setBackground(Theme.BG_DARK);
        JButton refreshBtn = new JButton("↻ Refresh");
        Theme.styleButton(refreshBtn, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        refreshBtn.addActionListener(e -> loadOrders());
        toolbar.add(refreshBtn);

        p.add(toolbar, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        for (Order o : state.getAllOrders()) {
            StringBuilder items = new StringBuilder();
            for (CartItem ci : o.getItems())
                items.append(ci.getProduct().getName()).append(" x").append(ci.getQuantity()).append("; ");
            ordersModel.addRow(new Object[]{
                o.getOrderId(), o.getUsername(), o.getDate(),
                o.getCouponUsed().isEmpty() ? "—" : o.getCouponUsed(),
                String.format("%.2f", o.getTotal()),
                items.toString()
            });
        }
    }

    // ─── USERS TAB ─────────────────────────────────────────────────────────────
    private JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);

        String[] cols = {"Username", "Email", "Role"};
        usersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        usersTable = new JTable(usersModel);
        styleTable(usersTable);
        loadUsers();

        JScrollPane scroll = new JScrollPane(usersTable);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.BG_CARD);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void loadUsers() {
        usersModel.setRowCount(0);
        for (User u : state.getUsers()) {
            usersModel.addRow(new Object[]{
                u.getUsername(), u.getEmail(), u.isAdmin() ? "Admin" : "Customer"
            });
        }
    }

    // ─── DASHBOARD TAB ─────────────────────────────────────────────────────────
    private JPanel buildDashboardTab() {
        JPanel p = new JPanel();
        p.setBackground(Theme.BG_DARK);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel heading = new JLabel("📊 Dashboard Overview");
        heading.setFont(Theme.FONT_TITLE);
        heading.setForeground(Theme.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(heading);
        p.add(Box.createVerticalStrut(20));

        // Stats cards in a grid
        JPanel cards = new JPanel(new GridLayout(2, 3, 16, 16));
        cards.setOpaque(false);

        int totalOrders = state.getAllOrders().size();
        double totalRevenue = state.getAllOrders().stream().mapToDouble(Order::getTotal).sum();
        int totalProducts = state.getProducts().size();
        int totalUsers = state.getUsers().size();
        long outOfStock = state.getProducts().stream().filter(pr -> pr.getStock() == 0).count();
        double avgOrder = totalOrders > 0 ? totalRevenue / totalOrders : 0;

        cards.add(statCard("📋", "Total Orders", String.valueOf(totalOrders), Theme.ACCENT));
        cards.add(statCard("💰", "Total Revenue", "$" + String.format("%.2f", totalRevenue), Theme.SUCCESS));
        cards.add(statCard("📦", "Products", String.valueOf(totalProducts), Theme.WARNING));
        cards.add(statCard("👥", "Registered Users", String.valueOf(totalUsers), new Color(139, 92, 246)));
        cards.add(statCard("🚫", "Out of Stock", String.valueOf(outOfStock), Theme.DANGER));
        cards.add(statCard("📈", "Avg. Order Value", "$" + String.format("%.2f", avgOrder), new Color(20, 184, 166)));

        cards.setMaximumSize(new Dimension(900, 300));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(cards);

        p.add(Box.createVerticalStrut(24));

        // Coupon hint
        JLabel couponHint = new JLabel("💡 Active coupons: SAVE10 (10%), SAVE20 (20%), HALFOFF (50%)");
        couponHint.setFont(Theme.FONT_BODY);
        couponHint.setForeground(Theme.TEXT_MUTED);
        couponHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(couponHint);

        return p;
    }

    private JPanel statCard(String icon, String label, String value, Color color) {
        JPanel card = new JPanel();
        card.setBackground(Theme.BG_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLabel.setForeground(color);
        valLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(Theme.FONT_BODY);
        lblLabel.setForeground(Theme.TEXT_MUTED);
        lblLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(iconLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(lblLabel);
        return card;
    }

    private void styleTable(JTable table) {
        table.setBackground(Theme.BG_CARD);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setFont(Theme.FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(new Color(60, 65, 100));
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(10, 4));
        table.getTableHeader().setBackground(Theme.BG_SIDEBAR);
        table.getTableHeader().setForeground(Theme.TEXT_MUTED);
        table.getTableHeader().setFont(Theme.FONT_BOLD);
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER));
    }
}
