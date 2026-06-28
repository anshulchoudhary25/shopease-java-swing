package com.shopease.ui;

import com.shopease.dao.OrderDAO;
import com.shopease.dao.ProductDAO;
import com.shopease.models.Order;
import com.shopease.models.Product;
import com.shopease.utils.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel implements Refreshable {

    private MainFrame mainFrame;
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private DefaultTableModel productModel, orderModel;

    public AdminPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // Navbar
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(44, 62, 80));
        navbar.setPreferredSize(new Dimension(0, 60));
        navbar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("⚙ Admin Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        navbar.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(231, 76, 60));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            mainFrame.showPanel(MainFrame.LOGIN);
        });
        navbar.add(logoutBtn, BorderLayout.EAST);
        add(navbar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 14));
        tabs.addTab("📦 Products", buildProductsTab());
        tabs.addTab("📋 Orders", buildOrdersTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildProductsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 250));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(new Color(245, 245, 250));

        JButton addBtn = new JButton("+ Add Product");
        addBtn.setBackground(new Color(39, 174, 96));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.setFont(new Font("Arial", Font.BOLD, 13));
        addBtn.addActionListener(e -> showAddProductDialog());

        JButton editBtn = new JButton("✏ Edit");
        editBtn.setBackground(new Color(243, 156, 18));
        editBtn.setForeground(Color.WHITE);
        editBtn.setFocusPainted(false);
        editBtn.setBorderPainted(false);
        editBtn.setFont(new Font("Arial", Font.BOLD, 13));
        editBtn.addActionListener(e -> showEditProductDialog());

        JButton deleteBtn = new JButton("🗑 Delete");
        deleteBtn.setBackground(new Color(231, 76, 60));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 13));
        deleteBtn.addActionListener(e -> deleteProduct());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Name", "Price", "Stock", "Category"};
        productModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(productModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(44, 62, 80));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane sp = new JScrollPane(table);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(new Color(245, 245, 250));

        String[] statuses = {"PENDING", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};
        JComboBox<String> statusBox = new JComboBox<>(statuses);
        JButton updateBtn = new JButton("Update Status");
        updateBtn.setBackground(new Color(41, 128, 185));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);
        updateBtn.setBorderPainted(false);
        updateBtn.setFont(new Font("Arial", Font.BOLD, 13));

        toolbar.add(new JLabel("Status: "));
        toolbar.add(statusBox);
        toolbar.add(updateBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Order ID", "User ID", "Total", "Status", "Date"};
        orderModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(orderModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(44, 62, 80));
        table.getTableHeader().setForeground(Color.WHITE);

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an order first!");
                return;
            }
            String orderId = orderModel.getValueAt(row, 0).toString().replace("#", "");
            String status = statusBox.getSelectedItem().toString();
            if (orderDAO.updateStatus(Integer.parseInt(orderId), status)) {
                JOptionPane.showMessageDialog(this, "Order status updated!");
                refresh();
            }
        });

        JScrollPane sp = new JScrollPane(table);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private void showAddProductDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Product", true);
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));
        dialog.getRootPane().setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField nameF = new JTextField();
        JTextField descF = new JTextField();
        JTextField priceF = new JTextField();
        JTextField stockF = new JTextField();
        JTextField catF = new JTextField();
        catF.setText("1");

        dialog.add(new JLabel("Name:")); dialog.add(nameF);
        dialog.add(new JLabel("Description:")); dialog.add(descF);
        dialog.add(new JLabel("Price:")); dialog.add(priceF);
        dialog.add(new JLabel("Stock:")); dialog.add(stockF);
        dialog.add(new JLabel("Category ID (1-4):")); dialog.add(catF);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(39, 174, 96));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.addActionListener(e -> {
            try {
                Product p = new Product();
                p.setName(nameF.getText());
                p.setDescription(descF.getText());
                p.setPrice(Double.parseDouble(priceF.getText()));
                p.setStock(Integer.parseInt(stockF.getText()));
                p.setCategoryId(Integer.parseInt(catF.getText()));
                if (productDAO.addProduct(p)) {
                    JOptionPane.showMessageDialog(dialog, "Product added!");
                    dialog.dispose();
                    refresh();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Enter valid numbers for price/stock!");
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        dialog.setVisible(true);
    }

    private void showEditProductDialog() {
        JOptionPane.showMessageDialog(this, "Select a product row first, then click Edit.");
    }

    private void deleteProduct() {
        JOptionPane.showMessageDialog(this, "Select a product row to delete.");
    }

    @Override
    public void refresh() {
        // Load products
        productModel.setRowCount(0);
        new Thread(() -> {
            List<Product> products = productDAO.getAllProducts();
            SwingUtilities.invokeLater(() -> {
                for (Product p : products) {
                    productModel.addRow(new Object[]{
                        p.getId(), p.getName(),
                        "Rs. " + p.getPrice(),
                        p.getStock(),
                        p.getCategoryName()
                    });
                }
            });
        }).start();

        // Load orders
        orderModel.setRowCount(0);
        new Thread(() -> {
            List<Order> orders = orderDAO.getAllOrders();
            SwingUtilities.invokeLater(() -> {
                for (Order o : orders) {
                    orderModel.addRow(new Object[]{
                        "#" + o.getId(), o.getUserId(),
                        "Rs. " + o.getTotal(),
                        o.getStatus(), o.getCreatedAt()
                    });
                }
            });
        }).start();
    }
}