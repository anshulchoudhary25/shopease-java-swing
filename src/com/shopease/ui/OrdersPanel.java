package com.shopease.ui;

import com.shopease.dao.OrderDAO;
import com.shopease.models.Order;
import com.shopease.utils.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class OrdersPanel extends JPanel implements Refreshable {

    private MainFrame mainFrame;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private OrderDAO orderDAO = new OrderDAO();
    private JLabel totalOrdersLabel, totalSpentLabel;

    public OrdersPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        buildUI();
    }

    private void buildUI() {
        // Navbar
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(26, 35, 126));
        navbar.setPreferredSize(new Dimension(0, 70));
        navbar.setBorder(new EmptyBorder(0, 25, 0, 25));

        JLabel title = new JLabel("📦 My Orders");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        navbar.add(title, BorderLayout.WEST);

        JButton backBtn = new JButton("🏠 Continue Shopping");
        backBtn.setFont(new Font("Arial", Font.BOLD, 13));
        backBtn.setForeground(Color.WHITE);
        backBtn.setBackground(new Color(255, 152, 0));
        backBtn.setBorder(new EmptyBorder(10, 18, 10, 18));
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.HOME));
        navbar.add(backBtn, BorderLayout.EAST);
        add(navbar, BorderLayout.NORTH);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setBackground(new Color(240, 242, 245));
        statsPanel.setBorder(new EmptyBorder(20, 25, 10, 25));

        totalOrdersLabel = new JLabel("0", SwingConstants.CENTER);
        totalSpentLabel = new JLabel("Rs. 0.00", SwingConstants.CENTER);

        statsPanel.add(makeStatCard("📦 Total Orders", totalOrdersLabel, new Color(26, 35, 126)));
        statsPanel.add(makeStatCard("💰 Total Spent", totalSpentLabel, new Color(230, 81, 0)));
        statsPanel.add(makeStatCard("🚀 Latest Status", new JLabel("View below", SwingConstants.CENTER), new Color(27, 94, 32)));
        add(statsPanel, BorderLayout.NORTH);

        // Wrap NORTH with a Box
        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(new Color(240, 242, 245));
        topSection.add(navbar, BorderLayout.NORTH);
        topSection.add(statsPanel, BorderLayout.CENTER);
        add(topSection, BorderLayout.NORTH);

        // Table
        String[] columns = {"Order ID", "Items", "Total Amount", "Status", "Order Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(tableModel) {
            public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                if (col == 3) {
                    String status = getValueAt(row, 3).toString();
                    c.setForeground(getStatusColor(status));
                    c.setFont(new Font("Arial", Font.BOLD, 13));
                } else {
                    c.setForeground(new Color(30, 30, 60));
                    c.setFont(new Font("Arial", Font.PLAIN, 13));
                }
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 255));
                }
                return c;
            }
        };
        ordersTable.setRowHeight(48);
        ordersTable.setShowHorizontalLines(true);
        ordersTable.setGridColor(new Color(230, 230, 240));
        ordersTable.setSelectionBackground(new Color(210, 225, 255));

        JTableHeader header = ordersTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setBackground(new Color(26, 35, 126));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 45));

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(new EmptyBorder(0, 25, 25, 25));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel makeStatCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 230), 1, true),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel topBar = new JPanel();
        topBar.setBackground(color);
        topBar.setPreferredSize(new Dimension(0, 6));
        card.add(topBar, BorderLayout.NORTH);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        lbl.setForeground(Color.GRAY);
        card.add(lbl, BorderLayout.CENTER);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
        valueLabel.setForeground(color);
        card.add(valueLabel, BorderLayout.SOUTH);
        return card;
    }

    private Color getStatusColor(String status) {
        switch (status.toUpperCase()) {
            case "PENDING": return new Color(230, 81, 0);
            case "PROCESSING": return new Color(26, 35, 126);
            case "SHIPPED": return new Color(0, 96, 170);
            case "DELIVERED": return new Color(27, 94, 32);
            case "CANCELLED": return new Color(183, 28, 28);
            default: return Color.GRAY;
        }
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        if (SessionManager.getCurrentUser() == null) return;

        new Thread(() -> {
            List<Order> orders = orderDAO.getOrdersByUser(
                SessionManager.getCurrentUser().getId());
            SwingUtilities.invokeLater(() -> {
                double totalSpent = 0;
                for (Order o : orders) {
                    tableModel.addRow(new Object[]{
                        "#" + String.format("%04d", o.getId()),
                        "View items",
                        "Rs. " + String.format("%.2f", o.getTotal()),
                        o.getStatus(),
                        o.getCreatedAt().toString().substring(0, 16)
                    });
                    totalSpent += o.getTotal();
                }
                totalOrdersLabel.setText(String.valueOf(orders.size()));
                totalSpentLabel.setText("Rs. " + String.format("%.2f", totalSpent));

                if (orders.isEmpty()) {
                    tableModel.addRow(new Object[]{
                        "—", "No orders yet", "—", "—", "Start shopping!"
                    });
                }
            });
        }).start();
    }
}