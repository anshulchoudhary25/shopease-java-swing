package com.shopease.ui;

import com.shopease.dao.UserDAO;
import com.shopease.exceptions.InvalidLoginException;
import com.shopease.models.User;
import com.shopease.utils.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class LoginPanel extends JPanel implements Refreshable {

    private MainFrame mainFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDAO userDAO = new UserDAO();

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(41, 128, 185));
        header.setPreferredSize(new Dimension(0, 80));
        JLabel title = new JLabel("🛒 ShopEase");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Center form
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(new Color(245, 245, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(40, 50, 40, 50)
        ));
        card.setPreferredSize(new Dimension(400, 380));

        // Login title
        JLabel loginTitle = new JLabel("Welcome Back!");
        loginTitle.setFont(new Font("Arial", Font.BOLD, 22));
        loginTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(loginTitle);
        card.add(Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel("Login to your account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Arial", Font.BOLD, 13));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(userLabel);
        card.add(Box.createVerticalStrut(5));

        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(300, 38));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(15));

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Arial", Font.BOLD, 13));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(5));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(25));

        // Login button
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Arial", Font.BOLD, 15));
        loginBtn.setBackground(new Color(41, 128, 185));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Lambda for action (Unit IV)
        loginBtn.addActionListener(e -> handleLogin());

        // Also login on Enter key
        passwordField.addActionListener(e -> handleLogin());

        card.add(loginBtn);
        card.add(Box.createVerticalStrut(15));

        // Register link
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        linkPanel.setBackground(Color.WHITE);
        linkPanel.add(new JLabel("Don't have an account?"));
        JButton regBtn = new JButton("Register");
        regBtn.setFont(new Font("Arial", Font.BOLD, 13));
        regBtn.setForeground(new Color(41, 128, 185));
        regBtn.setBorderPainted(false);
        regBtn.setContentAreaFilled(false);
        regBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        regBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.REGISTER));
        linkPanel.add(regBtn);
        linkPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(linkPanel);

        center.add(card);
        add(center, BorderLayout.CENTER);

        // Footer hint
        JLabel hint = new JLabel("Admin: admin/admin123  |  User: john/john123",
            SwingConstants.CENTER);
        hint.setFont(new Font("Arial", Font.ITALIC, 12));
        hint.setForeground(Color.GRAY);
        hint.setBorder(new EmptyBorder(0, 0, 15, 0));
        add(hint, BorderLayout.SOUTH);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter username and password!",
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.login(username, password);
            SessionManager.setCurrentUser(user);

            // Clear fields
            usernameField.setText("");
            passwordField.setText("");

            // Go to admin or home
            if (user.getRole().equals("admin")) {
                mainFrame.showPanel(MainFrame.ADMIN);
            } else {
                mainFrame.showPanel(MainFrame.HOME);
            }

        } catch (InvalidLoginException ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(), "Login Failed",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        usernameField.setText("");
        passwordField.setText("");
    }
}