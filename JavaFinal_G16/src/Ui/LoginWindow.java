package Ui;

import Models.User;
import Service.DatabaseManager;
import Service.EmailService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LoginWindow extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginWindow() {
        // 1. Basic Window Setup
        setTitle("Course Recovery System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 2. Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(70, 130, 180));
        JLabel lblTitle = new JLabel("CRS Staff Login");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        // 3. Form Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        formPanel.add(new JLabel("Username:"));
        txtUsername = new JTextField();
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        formPanel.add(txtPassword);

        add(formPanel, BorderLayout.CENTER);

        // 4. Button Panel
        JPanel buttonPanel = new JPanel();
        btnLogin = new JButton("Login");
        JButton btnForgotPassword = new JButton("Forgot Password");
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnForgotPassword);
        add(buttonPanel, BorderLayout.SOUTH);

        // 5. Action Listener
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });

        btnForgotPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performForgotPassword();
            }
        });

        setVisible(true);
    }

    private void performLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        // 1. Authenticate (Check if password matches)
        User user = DatabaseManager.authenticateUser(username, password);

        if (user != null) {
            // This calls the method in User.java to write to Login_Record.dat
            user.login(username, password);

            JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + user.getRole());
            this.dispose(); // Close Login Window

            // 2. Redirect to correct Dashboard
            if (user.getRole().equals("ADMIN")) {
                new CADashboard(user).setVisible(true);
            } else {
                new AODashboard(user).setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials!", "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performForgotPassword() {
        String username = JOptionPane.showInputDialog(this, "Enter your username:");
        if (username == null || username.trim().isEmpty()) return;

        List<User> users = DatabaseManager.loadUsers();
        User user = null;
        for (User u : users) {
            if (u.getUserId().equals(username)) {
                user = u;
                break;
            }
        }

        if (user == null) {
            JOptionPane.showMessageDialog(this, "Username not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Generate a temporary password
        String tempPassword = generateTempPassword();
        user.setPassword(tempPassword);

        // Save the updated users
        DatabaseManager.saveUsers(users);

        // Send email
        EmailService.sendUserAccountEmail(user.getEmail(), user.getUserId(), tempPassword, "Password Recovery");

        JOptionPane.showMessageDialog(this, "A temporary password has been sent to your email.");
    }

    private String generateTempPassword() {
        // Simple random password generation
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }
}