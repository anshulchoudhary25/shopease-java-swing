package com.shopease.ui;

import com.shopease.dao.ProductDAO;
import com.shopease.exceptions.OutOfStockException;
import com.shopease.models.Product;
import com.shopease.utils.CartManager;
import com.shopease.utils.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class HomePanel extends JPanel implements Refreshable {

    private MainFrame mainFrame;
    private ProductDAO productDAO = new ProductDAO();
    private JPanel productsGrid;
    private JTextField searchField;
    private JLabel welcomeLabel, cartCountLabel;
    private List<Product> allProducts;
    private String activeCategory = "All";

    public HomePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        buildUI();
    }

    private void buildUI() {
        add(buildNavbar(), BorderLayout.NORTH);

        // Main content area
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(240, 242, 245));
        content.add(buildSidebar(), BorderLayout.WEST);
        content.add(buildProductsArea(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildNavbar() {
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(26, 35, 126));
        navbar.setPreferredSize(new Dimension(0, 70));
        navbar.setBorder(new EmptyBorder(0, 25, 0, 25));

        // Logo
        JLabel logo = new JLabel("🛒 ShopEase");
        logo.setFont(new Font("Arial", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);
        navbar.add(logo, BorderLayout.WEST);

        // Search bar center
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        searchPanel.setOpaque(false);
        JPanel searchBox = new JPanel(new BorderLayout());
        searchBox.setPreferredSize(new Dimension(420, 40));
        searchBox.setBackground(Color.WHITE);
        searchBox.setBorder(new LineBorder(Color.WHITE, 1, true));

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(new EmptyBorder(5, 15, 5, 5));
        searchField.setForeground(Color.DARK_GRAY);

        JButton searchBtn = new JButton("🔍 Search");
        searchBtn.setBackground(new Color(255, 152, 0));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFont(new Font("Arial", Font.BOLD, 13));
        searchBtn.setBorderPainted(false);
        searchBtn.setFocusPainted(false);
        searchBtn.setPreferredSize(new Dimension(110, 40));
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchBtn.addActionListener(e -> searchProducts());
        searchField.addActionListener(e -> searchProducts());

        searchBox.add(searchField, BorderLayout.CENTER);
        searchBox.add(searchBtn, BorderLayout.EAST);
        searchPanel.add(searchBox);
        navbar.add(searchPanel, BorderLayout.CENTER);

        // Right side
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 18));
        rightPanel.setOpaque(false);

        welcomeLabel = new JLabel("Hi, User! 👋");
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        welcomeLabel.setForeground(new Color(200, 220, 255));

        cartCountLabel = new JLabel("🛒 Cart (0)");
        cartCountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        cartCountLabel.setForeground(Color.WHITE);
        cartCountLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cartCountLabel.setBorder(new CompoundBorder(
            new LineBorder(new Color(255,152,0), 1, true),
            new EmptyBorder(4, 12, 4, 12)
        ));
        cartCountLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { mainFrame.showPanel(MainFrame.CART); }
            public void mouseEntered(MouseEvent e) { cartCountLabel.setBackground(new Color(255,152,0)); }
        });

        JButton ordersBtn = makeNavBtn("📦 My Orders");
        ordersBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.ORDERS));

        JButton logoutBtn = makeNavBtn("🚪 Logout");
        logoutBtn.setBackground(new Color(198, 40, 40));
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            CartManager.getInstance().clearCart();
            mainFrame.showPanel(MainFrame.LOGIN);
        });

        rightPanel.add(welcomeLabel);
        rightPanel.add(cartCountLabel);
        rightPanel.add(ordersBtn);
        rightPanel.add(logoutBtn);
        navbar.add(rightPanel, BorderLayout.EAST);
        return navbar;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel catTitle = new JLabel("  📂 Categories");
        catTitle.setFont(new Font("Arial", Font.BOLD, 16));
        catTitle.setForeground(new Color(26, 35, 126));
        catTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        catTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(catTitle);

        String[] categories = {"All", "Electronics", "Clothing", "Books", "Home & Kitchen"};
        String[] icons = {"🏠", "📱", "👕", "📚", "🏡"};

        for (int i = 0; i < categories.length; i++) {
            sidebar.add(makeCategoryBtn(categories[i], icons[i]));
        }

        sidebar.add(Box.createVerticalGlue());

        // Stats box at bottom
        JPanel statsBox = new JPanel();
        statsBox.setLayout(new BoxLayout(statsBox, BoxLayout.Y_AXIS));
        statsBox.setBackground(new Color(232, 240, 254));
        statsBox.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(200, 210, 230)),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel tip = new JLabel("<html><center>💡 Free delivery<br>on orders over<br><b>Rs. 999!</b></center></html>");
        tip.setFont(new Font("Arial", Font.PLAIN, 13));
        tip.setForeground(new Color(26, 35, 126));
        tip.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsBox.add(tip);
        sidebar.add(statsBox);
        return sidebar;
    }

    private JButton makeCategoryBtn(String name, String icon) {
        JButton btn = new JButton(icon + "  " + name);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setForeground(new Color(50, 50, 80));
        btn.setBackground(name.equals(activeCategory) ? new Color(232, 240, 254) : Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 10));

        btn.addActionListener(e -> {
            activeCategory = name;
            filterByCategory(name);
        });

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(232, 240, 254)); }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(name.equals(activeCategory) ? new Color(232, 240, 254) : Color.WHITE);
            }
        });
        return btn;
    }

    private JPanel buildProductsArea() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(new Color(240, 242, 245));
        area.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(255, 152, 0));
        banner.setPreferredSize(new Dimension(0, 80));
        banner.setBorder(new EmptyBorder(15, 25, 15, 25));
        banner.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 130, 0), 1, true),
            new EmptyBorder(15, 25, 15, 25)
        ));

        JLabel bannerText = new JLabel("🔥 Big Sale! Up to 50% off on Electronics this week!");
        bannerText.setFont(new Font("Arial", Font.BOLD, 18));
        bannerText.setForeground(Color.WHITE);
        banner.add(bannerText, BorderLayout.WEST);

        JLabel bannerSub = new JLabel("Limited time offer →");
        bannerSub.setFont(new Font("Arial", Font.PLAIN, 14));
        bannerSub.setForeground(new Color(255, 240, 200));
        banner.add(bannerSub, BorderLayout.EAST);
        area.add(banner, BorderLayout.NORTH);

        // Products grid
        productsGrid = new JPanel(new GridLayout(0, 3, 15, 15));
        productsGrid.setBackground(new Color(240, 242, 245));
        productsGrid.setBorder(new EmptyBorder(20, 0, 0, 0));

        JScrollPane scrollPane = new JScrollPane(productsGrid);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(240, 242, 245));
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getViewport().setBackground(new Color(240, 242, 245));
        area.add(scrollPane, BorderLayout.CENTER);
        return area;
    }

    private JButton makeNavBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(40, 53, 147));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(57, 73, 171)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(40, 53, 147)); }
        });
        return btn;
    }

    private void filterByCategory(String category) {
        if (category.equals("All")) {
            loadProducts(allProducts);
        } else {
            java.util.List<Product> filtered = new java.util.ArrayList<>();
            for (Product p : allProducts) {
                if (category.equals(p.getCategoryName())) filtered.add(p);
            }
            loadProducts(filtered);
        }
    }

    private void loadProducts(List<Product> products) {
        productsGrid.removeAll();
        if (products == null || products.isEmpty()) {
            JLabel empty = new JLabel("No products found.", SwingConstants.CENTER);
            empty.setFont(new Font("Arial", Font.ITALIC, 18));
            empty.setForeground(Color.GRAY);
            productsGrid.setLayout(new BorderLayout());
            productsGrid.add(empty, BorderLayout.CENTER);
        } else {
            productsGrid.setLayout(new GridLayout(0, 3, 15, 15));
            for (Product p : products) productsGrid.add(makeProductCard(p));
        }
        productsGrid.revalidate();
        productsGrid.repaint();
    }

    private JPanel makeProductCard(Product product) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(225, 225, 230), 1, true),
            new EmptyBorder(0, 0, 0, 0)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Top colored band
        JPanel band = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 18));
        band.setBackground(getCategoryColor(product.getCategoryName()));
        band.setPreferredSize(new Dimension(0, 90));
        JLabel icon = new JLabel(getCategoryIcon(product.getCategoryName()));
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));
        band.add(icon);
        card.add(band, BorderLayout.NORTH);

        // Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Color.WHITE);
        info.setBorder(new EmptyBorder(12, 15, 5, 15));

        // Category badge
        JLabel catBadge = new JLabel(product.getCategoryName() != null ? product.getCategoryName() : "");
        catBadge.setFont(new Font("Arial", Font.BOLD, 10));
        catBadge.setForeground(Color.WHITE);
        catBadge.setBackground(getCategoryColor(product.getCategoryName()));
        catBadge.setOpaque(true);
        catBadge.setBorder(new EmptyBorder(2, 8, 2, 8));
        catBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(catBadge);
        info.add(Box.createVerticalStrut(8));

        JLabel name = new JLabel("<html><b>" + product.getName() + "</b></html>");
        name.setFont(new Font("Arial", Font.BOLD, 14));
        name.setForeground(new Color(30, 30, 50));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(name);
        info.add(Box.createVerticalStrut(5));

        JLabel desc = new JLabel("<html><small>" +
            (product.getDescription() != null && product.getDescription().length() > 40
                ? product.getDescription().substring(0, 40) + "..." : product.getDescription()) +
            "</small></html>");
        desc.setFont(new Font("Arial", Font.PLAIN, 12));
        desc.setForeground(Color.GRAY);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(desc);
        info.add(Box.createVerticalStrut(10));

        JLabel price = new JLabel("Rs. " + String.format("%.2f", product.getPrice()));
        price.setFont(new Font("Arial", Font.BOLD, 18));
        price.setForeground(new Color(26, 35, 126));
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(price);
        info.add(Box.createVerticalStrut(5));

        boolean inStock = product.getStock() > 0;
        JLabel stock = new JLabel(inStock ? "✅ In Stock (" + product.getStock() + " left)" : "❌ Out of Stock");
        stock.setFont(new Font("Arial", Font.PLAIN, 12));
        stock.setForeground(inStock ? new Color(46, 125, 50) : Color.RED);
        stock.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(stock);
        card.add(info, BorderLayout.CENTER);

        // Bottom button
        JButton addBtn = new JButton(inStock ? "🛒  Add to Cart" : "Out of Stock");
        addBtn.setFont(new Font("Arial", Font.BOLD, 13));
        addBtn.setBackground(inStock ? new Color(26, 35, 126) : new Color(180, 180, 180));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.setPreferredSize(new Dimension(0, 42));
        addBtn.setEnabled(inStock);
        addBtn.setCursor(inStock ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());

        addBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (inStock) addBtn.setBackground(new Color(40, 53, 147));
            }
            public void mouseExited(MouseEvent e) {
                if (inStock) addBtn.setBackground(new Color(26, 35, 126));
            }
        });

        addBtn.addActionListener(e -> {
            try {
                CartManager.getInstance().addItem(product, 1);
                updateCartCount();
                showToast("✅ " + product.getName() + " added to cart!");
            } catch (OutOfStockException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Out of Stock", JOptionPane.WARNING_MESSAGE);
            }
        });

        card.add(addBtn, BorderLayout.SOUTH);

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBorder(new CompoundBorder(
                    new LineBorder(new Color(26, 35, 126), 2, true),
                    new EmptyBorder(0, 0, 0, 0)
                ));
            }
            public void mouseExited(MouseEvent e) {
                card.setBorder(new CompoundBorder(
                    new LineBorder(new Color(225, 225, 230), 1, true),
                    new EmptyBorder(0, 0, 0, 0)
                ));
            }
        });
        return card;
    }

    private void showToast(String message) {
        JDialog toast = new JDialog((Frame) SwingUtilities.getWindowAncestor(this));
        toast.setUndecorated(true);
        toast.setLayout(new FlowLayout());
        JLabel lbl = new JLabel("  " + message + "  ");
        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        lbl.setForeground(Color.WHITE);
        lbl.setBorder(new EmptyBorder(10, 20, 10, 20));
        toast.setBackground(new Color(46, 125, 50));
        toast.getRootPane().setBackground(new Color(46, 125, 50));
        toast.add(lbl);
        toast.pack();
        // Position bottom right
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        toast.setLocation(screen.width - toast.getWidth() - 30, screen.height - toast.getHeight() - 60);
        toast.setVisible(true);
        new Timer(2000, ev -> toast.dispose()).start();
    }

    private Color getCategoryColor(String cat) {
        if (cat == null) return new Color(100, 100, 180);
        switch (cat.toLowerCase()) {
            case "electronics": return new Color(26, 35, 126);
            case "clothing": return new Color(136, 14, 79);
            case "books": return new Color(230, 81, 0);
            case "home & kitchen": return new Color(27, 94, 32);
            default: return new Color(69, 90, 100);
        }
    }

    private String getCategoryIcon(String cat) {
        if (cat == null) return "📦";
        switch (cat.toLowerCase()) {
            case "electronics": return "📱";
            case "clothing": return "👕";
            case "books": return "📚";
            case "home & kitchen": return "🏠";
            default: return "📦";
        }
    }

    private void searchProducts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadProducts(allProducts);
        } else {
            loadProducts(productDAO.searchProducts(keyword));
        }
    }

    private void updateCartCount() {
        int count = CartManager.getInstance().getItemCount();
        cartCountLabel.setText("🛒 Cart (" + count + ")");
    }

    @Override
    public void refresh() {
        if (SessionManager.getCurrentUser() != null) {
            welcomeLabel.setText("Hi, " + SessionManager.getCurrentUser().getUsername() + "! 👋");
        }
        updateCartCount();
        new Thread(() -> {
            allProducts = productDAO.getAllProducts();
            SwingUtilities.invokeLater(() -> loadProducts(allProducts));
        }).start();
    }
}