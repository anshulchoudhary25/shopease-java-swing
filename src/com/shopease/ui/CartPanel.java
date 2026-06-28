package com.shopease.ui;

import com.shopease.dao.OrderDAO;
import com.shopease.dao.ProductDAO;
import com.shopease.models.OrderItem;
import com.shopease.models.Product;
import com.shopease.utils.CartManager;
import com.shopease.utils.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class CartPanel extends JPanel implements Refreshable {

    private MainFrame mainFrame;
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private OrderDAO orderDAO = new OrderDAO();
    private ProductDAO productDAO = new ProductDAO();

    public CartPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        buildUI();
    }

    private void buildUI() {
        // Navbar
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(41, 128, 185));
        navbar.setPreferredSize(new Dimension(0, 60));
        navbar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("🛒 Your Cart");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        navbar.add(title, BorderLayout.WEST);

        JButton backBtn = new JButton("← Continue Shopping");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        backBtn.setForeground(Color.WHITE);
        backBtn.setBackground(new Color(52, 152, 219));
        backBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.HOME));
        navbar.add(backBtn, BorderLayout.EAST);
        add(navbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"Product", "Price", "Quantity", "Subtotal", "Remove"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        cartTable = new JTable(tableModel);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 14));
        cartTable.setRowHeight(40);
        cartTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        cartTable.getTableHeader().setBackground(new Color(41, 128, 185));
        cartTable.getTableHeader().setForeground(Color.WHITE);
        cartTable.setSelectionBackground(new Color(210, 230, 250));

        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBorder(new EmptyBorder(15, 15, 0, 15));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
            new EmptyBorder(20, 20, 20, 20)
        ));

        totalLabel = new JLabel("Total: Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));
        totalLabel.setForeground(new Color(41, 128, 185));
        bottom.add(totalLabel, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton clearBtn = new JButton("Clear Cart");
        clearBtn.setFont(new Font("Arial", Font.BOLD, 14));
        clearBtn.setBackground(new Color(231, 76, 60));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setPreferredSize(new Dimension(120, 40));
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> {
            CartManager.getInstance().clearCart();
            refresh();
        });

        JButton checkoutBtn = new JButton("Checkout →");
        checkoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        checkoutBtn.setBackground(new Color(39, 174, 96));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.setFocusPainted(false);
        checkoutBtn.setBorderPainted(false);
        checkoutBtn.setPreferredSize(new Dimension(130, 40));
        checkoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        checkoutBtn.addActionListener(e -> handleCheckout());

        btnPanel.add(clearBtn);
        btnPanel.add(checkoutBtn);
        bottom.add(btnPanel, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // Remove button in table
        cartTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = cartTable.getSelectedRow();
                int col = cartTable.getSelectedColumn();
                if (col == 4 && row >= 0) {
                    String productName = tableModel.getValueAt(row, 0).toString();
                    CartManager cart = CartManager.getInstance();
                    for (Product p : cart.getProductList()) {
                        if (p.getName().equals(productName)) {
                            cart.removeItem(p);
                            break;
                        }
                    }
                    refresh();
                }
            }
        });
    }

    private void handleCheckout() {
        CartManager cart = CartManager.getInstance();
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Place order for Rs. " + String.format("%.2f", cart.getTotal()) + "?",
            "Confirm Order", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            List<OrderItem> items = new ArrayList<>();
            for (Map.Entry<Product, Integer> entry : cart.getCartItems().entrySet()) {
                OrderItem item = new OrderItem();
                item.setProductId(entry.getKey().getId());
                item.setQuantity(entry.getValue());
                item.setPrice(entry.getKey().getPrice());
                items.add(item);
            }

            int orderId = orderDAO.placeOrder(
                SessionManager.getCurrentUser().getId(),
                cart.getTotal(), items);

            if (orderId > 0) {
                // Update stock for each product
                for (Map.Entry<Product, Integer> entry : cart.getCartItems().entrySet()) {
                    Product p = entry.getKey();
                    productDAO.updateStock(p.getId(), p.getStock() - entry.getValue());
                }
                cart.clearCart();
                JOptionPane.showMessageDialog(this,
                    "Order placed! Order ID: #" + orderId,
                    "Order Successful", JOptionPane.INFORMATION_MESSAGE);
                mainFrame.showPanel(MainFrame.ORDERS);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Order failed. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        CartManager cart = CartManager.getInstance();
        for (Map.Entry<Product, Integer> entry : cart.getCartItems().entrySet()) {
            Product p = entry.getKey();
            int qty = entry.getValue();
            double subtotal = p.getPrice() * qty;
            tableModel.addRow(new Object[]{
                p.getName(),
                "Rs. " + String.format("%.2f", p.getPrice()),
                qty,
                "Rs. " + String.format("%.2f", subtotal),
                "❌ Remove"
            });
        }
        totalLabel.setText("Total: Rs. " + String.format("%.2f", cart.getTotal()));
    }
}