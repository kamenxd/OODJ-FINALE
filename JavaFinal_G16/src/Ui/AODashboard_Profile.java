package Ui;

import Models.User;
import Service.DatabaseManager; // Import this so we don't need "Service." prefix everywhere

import javax.swing.*;
import java.awt.*;

public class AODashboard_Profile extends JFrame {

    private User currentUser;

    public AODashboard_Profile(User user) {
        this.currentUser = user;
        setupUI();
    }

    private void setupUI() {
        setTitle("Edit Officer Profile");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // --- Header ---
        JPanel topPanel = new JPanel();
        topPanel.setBackground(Color.DARK_GRAY);
        JLabel lblTitle = new JLabel("My Profile Settings");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(lblTitle);
        add(topPanel, BorderLayout.NORTH);

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // 1. User ID (Read Only)
        formPanel.add(new JLabel("User ID:"));
        JTextField txtId = new JTextField(currentUser.getUserId());
        txtId.setEditable(false);
        formPanel.add(txtId);

        // 2. Role (Read Only)
        formPanel.add(new JLabel("Role:"));
        JTextField txtRole = new JTextField(currentUser.getRole());
        txtRole.setEditable(false);
        formPanel.add(txtRole);

        // 3. New Password
        formPanel.add(new JLabel("New Password:"));
        // Safe check: handle null passwords gracefully
        String currentPass = (currentUser.getPassword() != null) ? currentUser.getPassword() : "";
        JPasswordField txtPass = new JPasswordField(currentPass);
        formPanel.add(txtPass);

        add(formPanel, BorderLayout.CENTER);

        // --- Buttons ---
        JPanel bottomPanel = new JPanel();

        JButton btnSave = new JButton("Update Password");
        btnSave.setBackground(new Color(0, 102, 204));
        btnSave.setForeground(Color.WHITE);

        btnSave.addActionListener(e -> {
            String newPass = new String(txtPass.getPassword()).trim();

            if(!newPass.isEmpty()) {
                // 1. Update the object in memory
                currentUser.setPassword(newPass);

                // 2. Save to File (With Error Handling)
                try {
                    // We assume saveUsers() takes the list of users to save
                    DatabaseManager.saveUsers(DatabaseManager.users);
                    JOptionPane.showMessageDialog(this, "Password updated successfully!");
                    this.dispose();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error saving password: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.");
            }
        });

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(e -> this.dispose());

        bottomPanel.add(btnSave);
        bottomPanel.add(btnCancel);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}