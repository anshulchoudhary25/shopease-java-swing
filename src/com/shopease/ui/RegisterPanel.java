package com.shopease.ui;

import com.shopease.dao.UserDAO;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RegisterPanel extends JPanel implements Refreshable {

    private MainFrame mainFrame;
    private JTextField usernameField, emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private UserDAO userDAO = new UserDAO();

    public RegisterPanel(MainFrame mainFrame) {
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
            new EmptyBorder(35, 50, 35, 50)
        ));
        card.setPreferredSize(new Dimension(400, 450));

        JLabel regTitle = new JLabel("Create Account");
        regTitle.setFont(new Font("Arial", Font.BOLD, 22));
        regTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(regTitle);
        card.add(Box.createVerticalStrut(25));

        // Username
        card.add(makeLabel("Username"));
        card.add(Box.createVerticalStrut(5));
        usernameField = makeTextField();
        card.add(usernameField);
        card.add(Box.createVerticalStrut(12));

        // Email
        card.add(makeLabel("Email"));
        card.add(Box.createVerticalStrut(5));
        emailField = makeTextField();
        card.add(emailField);
        card.add(Box.createVerticalStrut(12));

        // Password
        card.add(makeLabel("Password"));
        card.add(Box.createVerticalStrut(5));
        passwordField = new JPasswordField();
        styleField(passwordField);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(12));

        // Confirm Password
        card.add(makeLabel("Confirm Password"));
        card.add(Box.createVerticalStrut(5));
        confirmPasswordField = new JPasswordField();
        styleField(confirmPasswordField);
        card.add(confirmPasswordField);
        card.add(Box.createVerticalStrut(25));

        // Register button
        JButton registerBtn = new JButton("Create Account");
        registerBtn.setFont(new Font("Arial", Font.BOLD, 15));
        registerBtn.setBackground(new Color(39, 174, 96));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorderPainted(false);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(e -> handleRegister());
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(15));

        // Back to login
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        linkPanel.setBackground(Color.WHITE);
        linkPanel.add(new JLabel("Already have an account?"));
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Arial", Font.BOLD, 13));
        loginBtn.setForeground(new Color(41, 128, 185));
        loginBtn.setBorderPainted(false);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.LOGIN));
        linkPanel.add(loginBtn);
        linkPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(linkPanel);

        center.add(card);
        add(center, BorderLayout.CENTER);
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField makeTextField() {
        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm = new String(confirmPasswordField.getPassword()).trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (userDAO.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already taken!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = userDAO.register(username, password, email);
        if (success) {
            JOptionPane.showMessageDialog(this, "Account created! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            mainFrame.showPanel(MainFrame.LOGIN);
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        usernameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}