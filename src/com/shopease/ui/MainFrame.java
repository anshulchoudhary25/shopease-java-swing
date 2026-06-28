package com.shopease.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String HOME = "HOME";
    public static final String CART = "CART";
    public static final String ORDERS = "ORDERS";
    public static final String ADMIN = "ADMIN";

    public MainFrame() {
        setTitle("ShopEase - Online Shopping");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Full screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1024, 700));
        setResizable(true);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(new LoginPanel(this), LOGIN);
        mainPanel.add(new RegisterPanel(this), REGISTER);
        mainPanel.add(new HomePanel(this), HOME);
        mainPanel.add(new CartPanel(this), CART);
        mainPanel.add(new OrdersPanel(this), ORDERS);
        mainPanel.add(new AdminPanel(this), ADMIN);

        add(mainPanel);
        showPanel(LOGIN);
        setVisible(true);
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
        for (Component c : mainPanel.getComponents()) {
            if (c.isVisible() && c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}