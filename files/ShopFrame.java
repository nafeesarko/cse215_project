package lab_project;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ShopFrame extends JFrame {
    private AppState state = AppState.getInstance();
    private JPanel productsGrid;
    private JPanel cartPanel;
    private JLabel cartBadge;
    private JLabel totalLabel;
    private JTextField searchField;
    private String currentCategory = "All";
    private String currentSort = "Default";
    private JTextField couponField;
    private JLabel discountLabel;
    private double discountRate = 0;
    private String appliedCoupon = "";

    public ShopFrame() {
        setTitle("ShopEasy – Browse Products");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Theme.BG_DARK);

        root.add(buildTopBar(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildShopPanel(), buildCartPanel());
        split.setDividerLocation(820);
        split.setDividerSize(2);
        split.setBackground(Theme.BORDER);
        split.setBorder(null);
        root.add(split, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ─── TOP BAR ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Theme.BG_SIDEBAR);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel logo = new JLabel("🛍️  ShopEasy");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Theme.TEXT_PRIMARY);

        // Search
        JPanel searchPanel = new JPanel(new BorderLayout(6, 0));
        searchPanel.setOpaque(false);
        searchPanel.setMaximumSize(new Dimension(380, 36));
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(300, 34));
        Theme.styleTextField(searchField);
        searchField.putClientProperty("JTextField.placeholderText", "Search products...");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshProducts(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshProducts(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        searchPanel.add(searchField, BorderLayout.CENTER);

        // User info + logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        JLabel userLabel = new JLabel("👤 " + state.getCurrentUser().getUsername());
        userLabel.setFont(Theme.FONT_BODY);
        userLabel.setForeground(Theme.TEXT_PRIMARY);

        JButton ordersBtn = new JButton("📋 Orders");
        Theme.styleButton(ordersBtn, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        ordersBtn.addActionListener(e -> showOrderHistory());

        JButton logoutBtn = new JButton("Logout");
        Theme.styleButton(logoutBtn, Theme.DANGER, Color.WHITE);
        logoutBtn.addActionListener(e -> {
            state.setCurrentUser(null);
            dispose();
            new LoginFrame().setVisible(true);
        });

        rightPanel.add(userLabel);
        rightPanel.add(ordersBtn);
        rightPanel.add(logoutBtn);

        bar.add(logo, BorderLayout.WEST);
        bar.add(searchPanel, BorderLayout.CENTER);
        bar.add(rightPanel, BorderLayout.EAST);
        return bar;
    }

    // ─── SHOP PANEL (sidebar + grid) ──────────────────────────────────────────
    private JPanel buildShopPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(Theme.BG_DARK);
        panel.add(buildCategorySidebar(), BorderLayout.WEST);
        panel.add(buildProductsArea(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCategorySidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 0, 1, Theme.BORDER),
            new EmptyBorder(16, 12, 16, 12)
        ));
        sidebar.setPreferredSize(new Dimension(170, 0));

        JLabel catTitle = new JLabel("CATEGORIES");
        catTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        catTitle.setForeground(Theme.TEXT_MUTED);
        catTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(catTitle);
        sidebar.add(Box.createVerticalStrut(10));

        for (String cat : state.getCategories()) {
            JButton btn = new JButton(getCatEmoji(cat) + " " + cat);
            btn.setFont(Theme.FONT_BODY);
            btn.setForeground(cat.equals(currentCategory) ? Theme.ACCENT : Theme.TEXT_PRIMARY);
            btn.setBackground(cat.equals(currentCategory) ? new Color(40, 42, 70) : Theme.BG_SIDEBAR);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.addActionListener(e -> {
                currentCategory = cat;
                refreshProducts();
                // Rebuild sidebar
                Container parent = sidebar.getParent();
                parent.remove(sidebar);
                parent.add(buildCategorySidebar(), BorderLayout.WEST);
                parent.revalidate();
                parent.repaint();
            });
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        // Sort
        sidebar.add(Box.createVerticalStrut(20));
        JLabel sortTitle = new JLabel("SORT BY");
        sortTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        sortTitle.setForeground(Theme.TEXT_MUTED);
        sortTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sortTitle);
        sidebar.add(Box.createVerticalStrut(8));

        String[] sorts = {"Default", "Price ↑", "Price ↓", "Name A-Z"};
        JComboBox<String> sortBox = new JComboBox<>(sorts);
        sortBox.setBackground(Theme.TAG_BG);
        sortBox.setForeground(Theme.TEXT_PRIMARY);
        sortBox.setFont(Theme.FONT_BODY);
        sortBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        sortBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        sortBox.setSelectedItem(currentSort);
        sortBox.addActionListener(e -> {
            currentSort = (String) sortBox.getSelectedItem();
            refreshProducts();
        });
        sidebar.add(sortBox);

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JScrollPane buildProductsArea() {
        productsGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        productsGrid.setBackground(Theme.BG_DARK);
        productsGrid.setBorder(new EmptyBorder(16, 16, 16, 16));

        refreshProducts();

        JScrollPane scroll = new JScrollPane(productsGrid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private void refreshProducts() {
        String query = searchField != null ? searchField.getText().trim() : "";
        List<Product> list;
        if (!query.isEmpty()) {
            list = state.searchProducts(query);
            if (!currentCategory.equals("All"))
                list.removeIf(p -> !p.getCategory().equals(currentCategory));
        } else {
            list = state.getProductsByCategory(currentCategory);
        }

        // Sort
        if ("Price ↑".equals(currentSort))
            list.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        else if ("Price ↓".equals(currentSort))
            list.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
        else if ("Name A-Z".equals(currentSort))
            list.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));

        productsGrid.removeAll();
        if (list.isEmpty()) {
            JLabel empty = new JLabel("No products found.", SwingConstants.CENTER);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setFont(Theme.FONT_HEADING);
            productsGrid.setLayout(new BorderLayout());
            productsGrid.add(empty, BorderLayout.CENTER);
        } else {
            productsGrid.setLayout(new GridLayout(0, 3, 14, 14));
            for (Product p : list) productsGrid.add(buildProductCard(p));
        }
        productsGrid.revalidate();
        productsGrid.repaint();
    }

    private JPanel buildProductCard(Product product) {
        JPanel card = new JPanel();
        card.setBackground(Theme.BG_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(16, 14, 14, 14)
        ));

        // Emoji
        JLabel emoji = new JLabel(product.getEmoji(), SwingConstants.CENTER);
        emoji.setFont(Theme.FONT_EMOJI);
        emoji.setAlignmentX(Component.CENTER_ALIGNMENT);
        emoji.setBackground(Theme.TAG_BG);
        emoji.setOpaque(true);
        emoji.setBorder(new EmptyBorder(14, 0, 14, 0));
        emoji.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel category = new JLabel(product.getCategory());
        category.setFont(Theme.FONT_SMALL);
        category.setForeground(Theme.ACCENT);
        category.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel(product.getName());
        name.setFont(Theme.FONT_HEADING);
        name.setForeground(Theme.TEXT_PRIMARY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Stock badge
        JLabel stockLabel = product.getStock() > 0
            ? new JLabel("✓ In Stock (" + product.getStock() + ")")
            : new JLabel("✗ Out of Stock");
        stockLabel.setFont(Theme.FONT_SMALL);
        stockLabel.setForeground(product.getStock() > 0 ? Theme.SUCCESS : Theme.DANGER);
        stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel price = new JLabel("$" + String.format("%.2f", product.getPrice()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 18));
        price.setForeground(Theme.ACCENT);
        price.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Qty spinner + Add to Cart
        JPanel btnRow = new JPanel(new BorderLayout(6, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        SpinnerNumberModel spinModel = new SpinnerNumberModel(1, 1, Math.max(1, product.getStock()), 1);
        JSpinner qtySpinner = new JSpinner(spinModel);
        qtySpinner.setPreferredSize(new Dimension(55, 32));
        qtySpinner.setFont(Theme.FONT_BODY);
        qtySpinner.setBackground(Theme.TAG_BG);

        JButton addBtn = new JButton(product.getStock() > 0 ? "+ Add" : "Unavailable");
        Theme.styleButton(addBtn, product.getStock() > 0 ? Theme.ACCENT : Theme.TEXT_MUTED, Color.WHITE);
        addBtn.setEnabled(product.getStock() > 0);
        addBtn.addActionListener(e -> {
            int qty = (int) qtySpinner.getValue();
            state.addToCart(state.getCurrentUser().getUsername(), product, qty);
            refreshCart();
            showToast("Added " + qty + "x " + product.getName() + " to cart!");
        });

        JButton detailBtn = new JButton("Details");
        Theme.styleButton(detailBtn, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        detailBtn.addActionListener(e -> showProductDetail(product));

        btnRow.add(qtySpinner, BorderLayout.WEST);
        btnRow.add(addBtn, BorderLayout.CENTER);
        btnRow.add(detailBtn, BorderLayout.EAST);

        card.add(emoji);
        card.add(Box.createVerticalStrut(10));
        card.add(category);
        card.add(Box.createVerticalStrut(2));
        card.add(name);
        card.add(Box.createVerticalStrut(4));
        card.add(stockLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(price);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(10));
        card.add(btnRow);
        return card;
    }

    // ─── CART PANEL ────────────────────────────────────────────────────────────
    private JPanel buildCartPanel() {
        cartPanel = new JPanel(new BorderLayout(0, 0));
        cartPanel.setBackground(Theme.BG_SIDEBAR);
        cartPanel.setPreferredSize(new Dimension(360, 0));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        header.setBackground(Theme.BG_SIDEBAR);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER));

        JLabel cartTitle = new JLabel("🛒  Shopping Cart");
        cartTitle.setFont(Theme.FONT_HEADING);
        cartTitle.setForeground(Theme.TEXT_PRIMARY);

        cartBadge = new JLabel("0");
        cartBadge.setFont(Theme.FONT_SMALL);
        cartBadge.setForeground(Color.WHITE);
        cartBadge.setBackground(Theme.ACCENT);
        cartBadge.setOpaque(true);
        cartBadge.setBorder(new EmptyBorder(2, 7, 2, 7));

        header.add(cartTitle);
        header.add(cartBadge);
        cartPanel.add(header, BorderLayout.NORTH);

        refreshCart();
        return cartPanel;
    }

    void refreshCart() {
        // Remove old center+south
        Component center = ((BorderLayout) cartPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        Component south = ((BorderLayout) cartPanel.getLayout()).getLayoutComponent(BorderLayout.SOUTH);
        if (center != null) cartPanel.remove(center);
        if (south != null) cartPanel.remove(south);

        String username = state.getCurrentUser().getUsername();
        List<CartItem> cartItems = state.getCart(username);

        // Badge
        int itemCount = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
        cartBadge.setText(String.valueOf(itemCount));

        // Items list
        JPanel itemsPanel = new JPanel();
        itemsPanel.setBackground(Theme.BG_SIDEBAR);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(new EmptyBorder(8, 0, 8, 0));

        if (cartItems.isEmpty()) {
            JLabel empty = new JLabel("Your cart is empty");
            empty.setFont(Theme.FONT_BODY);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            itemsPanel.add(Box.createVerticalStrut(30));
            itemsPanel.add(empty);
        } else {
            for (CartItem item : cartItems) {
                itemsPanel.add(buildCartItemRow(item));
                itemsPanel.add(makeSeparator());
            }
        }

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_SIDEBAR);
        cartPanel.add(scroll, BorderLayout.CENTER);

        // Footer
        JPanel footer = buildCartFooter();
        cartPanel.add(footer, BorderLayout.SOUTH);

        cartPanel.revalidate();
        cartPanel.repaint();
    }

    private JPanel buildCartItemRow(CartItem item) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setBackground(Theme.BG_SIDEBAR);
        row.setBorder(new EmptyBorder(8, 14, 8, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel nameLabel = new JLabel(item.getProduct().getEmoji() + " " + item.getProduct().getName());
        nameLabel.setFont(Theme.FONT_BOLD);
        nameLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        controls.setOpaque(false);

        JButton minus = new JButton("−");
        Theme.styleButton(minus, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        minus.setPreferredSize(new Dimension(28, 26));
        minus.addActionListener(e -> {
            state.updateCartQty(state.getCurrentUser().getUsername(), item.getProduct().getId(), item.getQuantity() - 1);
            refreshCart();
            refreshProducts();
        });

        JLabel qtyLabel = new JLabel(String.valueOf(item.getQuantity()), SwingConstants.CENTER);
        qtyLabel.setFont(Theme.FONT_BOLD);
        qtyLabel.setForeground(Theme.TEXT_PRIMARY);
        qtyLabel.setPreferredSize(new Dimension(26, 26));

        JButton plus = new JButton("+");
        Theme.styleButton(plus, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        plus.setPreferredSize(new Dimension(28, 26));
        plus.addActionListener(e -> {
            state.updateCartQty(state.getCurrentUser().getUsername(), item.getProduct().getId(), item.getQuantity() + 1);
            refreshCart();
        });

        JButton removeBtn = new JButton("✕");
        Theme.styleButton(removeBtn, Theme.DANGER, Color.WHITE);
        removeBtn.setPreferredSize(new Dimension(26, 26));
        removeBtn.addActionListener(e -> {
            state.removeFromCart(state.getCurrentUser().getUsername(), item.getProduct().getId());
            refreshCart();
            refreshProducts();
        });

        controls.add(minus); controls.add(qtyLabel); controls.add(plus); controls.add(removeBtn);

        JLabel subtotal = new JLabel("$" + String.format("%.2f", item.getSubtotal()));
        subtotal.setFont(Theme.FONT_BOLD);
        subtotal.setForeground(Theme.ACCENT);

        row.add(nameLabel, BorderLayout.NORTH);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(subtotal, BorderLayout.WEST);
        bottom.add(controls, BorderLayout.EAST);
        row.add(bottom, BorderLayout.CENTER);
        return row;
    }

    private JPanel buildCartFooter() {
        JPanel footer = new JPanel();
        footer.setBackground(Theme.BG_SIDEBAR);
        footer.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, Theme.BORDER),
            new EmptyBorder(14, 14, 14, 14)
        ));
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));

        String username = state.getCurrentUser().getUsername();
        double subtotal = state.getCartTotal(username);
        double discount = subtotal * discountRate;
        double total = subtotal - discount;

        // Coupon row
        JPanel couponRow = new JPanel(new BorderLayout(6, 0));
        couponRow.setOpaque(false);
        couponRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        couponField = new JTextField(appliedCoupon);
        Theme.styleTextField(couponField);
        couponField.setPreferredSize(new Dimension(120, 32));
        JButton applyBtn = new JButton("Apply");
        Theme.styleButton(applyBtn, Theme.WARNING, Color.BLACK);
        applyBtn.setPreferredSize(new Dimension(70, 32));
        applyBtn.addActionListener(e -> applyCoupon());
        couponRow.add(couponField, BorderLayout.CENTER);
        couponRow.add(applyBtn, BorderLayout.EAST);

        discountLabel = new JLabel(discountRate > 0
            ? "✓ Coupon applied: -" + (int) (discountRate * 100) + "% (-$" + String.format("%.2f", discount) + ")"
            : "Have a coupon code?");
        discountLabel.setFont(Theme.FONT_SMALL);
        discountLabel.setForeground(discountRate > 0 ? Theme.SUCCESS : Theme.TEXT_MUTED);
        discountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Totals
        JPanel totalsPanel = new JPanel(new GridLayout(0, 2, 4, 4));
        totalsPanel.setOpaque(false);
        addTotalRow(totalsPanel, "Subtotal:", "$" + String.format("%.2f", subtotal), Theme.TEXT_MUTED);
        if (discountRate > 0)
            addTotalRow(totalsPanel, "Discount:", "-$" + String.format("%.2f", discount), Theme.SUCCESS);

        totalLabel = new JLabel("$" + String.format("%.2f", total));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(Theme.ACCENT);
        JLabel totalTitle = new JLabel("Total:");
        totalTitle.setFont(Theme.FONT_HEADING);
        totalTitle.setForeground(Theme.TEXT_PRIMARY);
        totalsPanel.add(totalTitle);
        totalsPanel.add(totalLabel);

        JButton checkoutBtn = new JButton("Checkout →");
        Theme.styleButton(checkoutBtn, Theme.SUCCESS, Color.WHITE);
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        checkoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutBtn.addActionListener(e -> doCheckout());

        JButton clearBtn = new JButton("Clear Cart");
        Theme.styleButton(clearBtn, Theme.TAG_BG, Theme.DANGER);
        clearBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        clearBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        clearBtn.addActionListener(e -> {
            if (!state.getCart(username).isEmpty()) {
                state.clearCart(username);
                discountRate = 0;
                appliedCoupon = "";
                refreshCart();
                refreshProducts();
            }
        });

        footer.add(couponRow);
        footer.add(Box.createVerticalStrut(4));
        footer.add(discountLabel);
        footer.add(Box.createVerticalStrut(10));
        footer.add(totalsPanel);
        footer.add(Box.createVerticalStrut(12));
        footer.add(checkoutBtn);
        footer.add(Box.createVerticalStrut(6));
        footer.add(clearBtn);
        return footer;
    }

    private void addTotalRow(JPanel panel, String label, String value, Color valueColor) {
        JLabel l = new JLabel(label); l.setFont(Theme.FONT_BODY); l.setForeground(Theme.TEXT_MUTED);
        JLabel v = new JLabel(value); v.setFont(Theme.FONT_BODY); v.setForeground(valueColor);
        panel.add(l); panel.add(v);
    }

    private JSeparator makeSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setBackground(Theme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ─── ACTIONS ───────────────────────────────────────────────────────────────
    private void applyCoupon() {
        String code = couponField.getText().trim();
        if (code.isEmpty()) return;
        double rate = state.applyCoupon(code);
        if (rate < 0) {
            discountLabel.setForeground(Theme.DANGER);
            discountLabel.setText("Invalid coupon code.");
            discountRate = 0;
            appliedCoupon = "";
        } else {
            discountRate = rate;
            appliedCoupon = code.toUpperCase();
            refreshCart();
        }
    }

    private void doCheckout() {
        String username = state.getCurrentUser().getUsername();
        List<CartItem> cart = state.getCart(username);
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double subtotal = state.getCartTotal(username);
        double discount = subtotal * discountRate;
        double total = subtotal - discount;

        // Confirm dialog
        JDialog confirm = new JDialog(this, "Confirm Order", true);
        confirm.setSize(420, 460);
        confirm.setLocationRelativeTo(this);

        JPanel p = new JPanel();
        p.setBackground(Theme.BG_DARK);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("📦 Order Summary");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(title);
        p.add(Box.createVerticalStrut(16));

        JTextArea receipt = new JTextArea();
        receipt.setEditable(false);
        receipt.setBackground(Theme.TAG_BG);
        receipt.setForeground(Theme.TEXT_PRIMARY);
        receipt.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receipt.setBorder(new EmptyBorder(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-22s %5s %9s%n", "Item", "Qty", "Price"));
        sb.append("─".repeat(40)).append("\n");
        for (CartItem item : cart)
            sb.append(String.format("%-22s %5d $%8.2f%n",
                item.getProduct().getName().substring(0, Math.min(21, item.getProduct().getName().length())),
                item.getQuantity(), item.getSubtotal()));
        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-28s $%8.2f%n", "Subtotal:", subtotal));
        if (discountRate > 0)
            sb.append(String.format("%-28s -$%7.2f%n", "Discount (" + appliedCoupon + "):", discount));
        sb.append(String.format("%-28s $%8.2f%n", "TOTAL:", total));
        receipt.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(receipt);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        scroll.setPreferredSize(new Dimension(370, 220));
        scroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(scroll);
        p.add(Box.createVerticalStrut(16));

        JButton placeBtn = new JButton("✓ Place Order");
        Theme.styleButton(placeBtn, Theme.SUCCESS, Color.WHITE);
        placeBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        placeBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        placeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        placeBtn.addActionListener(e -> {
            state.placeOrder(username, appliedCoupon, total);
            discountRate = 0; appliedCoupon = "";
            confirm.dispose();
            refreshCart();
            refreshProducts();
            JOptionPane.showMessageDialog(this,
                "🎉 Order placed successfully!\nThank you for shopping at ShopEasy.",
                "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton cancelBtn = new JButton("Cancel");
        Theme.styleButton(cancelBtn, Theme.TAG_BG, Theme.TEXT_PRIMARY);
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> confirm.dispose());

        p.add(placeBtn);
        p.add(Box.createVerticalStrut(8));
        p.add(cancelBtn);

        confirm.setContentPane(p);
        confirm.setVisible(true);
    }

    private void showProductDetail(Product product) {
        JDialog d = new JDialog(this, product.getName(), true);
        d.setSize(380, 380);
        d.setLocationRelativeTo(this);

        JPanel p = new JPanel();
        p.setBackground(Theme.BG_DARK);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel emoji = new JLabel(product.getEmoji(), SwingConstants.CENTER);
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        emoji.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = new JLabel(product.getName());
        name.setFont(Theme.FONT_TITLE);
        name.setForeground(Theme.TEXT_PRIMARY);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel cat = new JLabel(product.getCategory());
        cat.setFont(Theme.FONT_SMALL);
        cat.setForeground(Theme.ACCENT);
        cat.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("<html><center>" + product.getDescription() + "</center></html>");
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.TEXT_MUTED);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel price = new JLabel("$" + String.format("%.2f", product.getPrice()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 26));
        price.setForeground(Theme.ACCENT);
        price.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel stock = new JLabel(product.getStock() > 0
            ? "✓ In Stock (" + product.getStock() + " available)"
            : "✗ Out of Stock");
        stock.setFont(Theme.FONT_BODY);
        stock.setForeground(product.getStock() > 0 ? Theme.SUCCESS : Theme.DANGER);
        stock.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton addBtn = new JButton("Add to Cart");
        Theme.styleButton(addBtn, Theme.ACCENT, Color.WHITE);
        addBtn.setEnabled(product.getStock() > 0);
        addBtn.setMaximumSize(new Dimension(200, 40));
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.addActionListener(e -> {
            state.addToCart(state.getCurrentUser().getUsername(), product, 1);
            refreshCart();
            d.dispose();
            showToast("Added " + product.getName() + " to cart!");
        });

        p.add(emoji); p.add(Box.createVerticalStrut(8));
        p.add(name); p.add(Box.createVerticalStrut(4));
        p.add(cat); p.add(Box.createVerticalStrut(12));
        p.add(desc); p.add(Box.createVerticalStrut(14));
        p.add(price); p.add(Box.createVerticalStrut(6));
        p.add(stock); p.add(Box.createVerticalStrut(16));
        p.add(addBtn);

        d.setContentPane(p);
        d.setVisible(true);
    }

    private void showOrderHistory() {
        List<Order> orders = state.getOrdersForUser(state.getCurrentUser().getUsername());
        JDialog d = new JDialog(this, "Order History", true);
        d.setSize(520, 480);
        d.setLocationRelativeTo(this);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);
        p.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("📋 Your Orders");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        p.add(title, BorderLayout.NORTH);

        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No orders yet.", SwingConstants.CENTER);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setFont(Theme.FONT_HEADING);
            p.add(empty, BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel();
            list.setBackground(Theme.BG_DARK);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setBorder(new EmptyBorder(10, 0, 0, 0));

            for (Order order : orders) {
                JPanel row = new JPanel(new BorderLayout(10, 4));
                row.setBackground(Theme.BG_CARD);
                row.setBorder(new CompoundBorder(
                    new LineBorder(Theme.BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)
                ));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

                JLabel idLabel = new JLabel("Order #" + order.getOrderId());
                idLabel.setFont(Theme.FONT_HEADING);
                idLabel.setForeground(Theme.TEXT_PRIMARY);

                JLabel dateLabel = new JLabel(order.getDate());
                dateLabel.setFont(Theme.FONT_SMALL);
                dateLabel.setForeground(Theme.TEXT_MUTED);

                StringBuilder items = new StringBuilder();
                for (CartItem ci : order.getItems())
                    items.append(ci.getProduct().getName()).append(" x").append(ci.getQuantity()).append(", ");
                JLabel itemsLabel = new JLabel("<html>" + items.toString().replaceAll(", $", "") + "</html>");
                itemsLabel.setFont(Theme.FONT_SMALL);
                itemsLabel.setForeground(Theme.TEXT_MUTED);

                JLabel totalLbl = new JLabel("$" + String.format("%.2f", order.getTotal()));
                totalLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
                totalLbl.setForeground(Theme.ACCENT);

                JPanel left = new JPanel();
                left.setOpaque(false);
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                left.add(idLabel); left.add(dateLabel); left.add(itemsLabel);

                row.add(left, BorderLayout.CENTER);
                row.add(totalLbl, BorderLayout.EAST);
                list.add(row);
                list.add(Box.createVerticalStrut(8));
            }
            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(Theme.BG_DARK);
            p.add(scroll, BorderLayout.CENTER);
        }

        d.setContentPane(p);
        d.setVisible(true);
    }

    private void showToast(String message) {
        JWindow toast = new JWindow(this);
        JLabel label = new JLabel("  ✓  " + message + "  ");
        label.setFont(Theme.FONT_BOLD);
        label.setForeground(Color.WHITE);
        label.setBackground(new Color(30, 150, 80));
        label.setOpaque(true);
        label.setBorder(new EmptyBorder(10, 16, 10, 16));
        toast.add(label);
        toast.pack();

        int x = getX() + (getWidth() - toast.getWidth()) / 2;
        int y = getY() + getHeight() - 80;
        toast.setLocation(x, y);
        toast.setVisible(true);

        Timer timer = new Timer(2200, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    private String getCatEmoji(String cat) {
        return switch (cat) {
            case "Electronics" -> "💡";
            case "Clothing" -> "👗";
            case "Books" -> "📚";
            case "Food & Drink" -> "🍽️";
            case "Home" -> "🏠";
            default -> "🏪";
        };
    }
}
