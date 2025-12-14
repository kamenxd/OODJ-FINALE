package Ui;

import Models.AcademicOfficer;
import Models.User;
import Models.Student;
import Service.DatabaseManager;
import Service.EmailService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CADashboard_UserManagement extends JFrame {

    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable userTable;

    public CADashboard_UserManagement(User user) {
        this.currentUser = user;
        setupUI();
        loadUserData();
    }

    private void setupUI() {
        setTitle("User Management & Credential Reset");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        // --- Table Setup ---
        String[] columns = {"User ID", "Password", "Role"};
        tableModel = new DefaultTableModel(columns, 0);
        userTable = new JTable(tableModel);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        // --- Buttons Panel ---
        JPanel bottomPanel = new JPanel();

        JButton btnAdd = new JButton("Add Officer");
        JButton btnDelete = new JButton("Deactivate User");

        // NEW BUTTON: Password Management [Requirement 25]
        JButton btnResetPass = new JButton("Reset Password");
        JButton btnClose = new JButton("Close");

        btnAdd.addActionListener(e -> addNewUser());
        btnDelete.addActionListener(e -> deleteUser());

        // Link the new button to the logic below
        btnResetPass.addActionListener(e -> resetUserPassword());

        btnClose.addActionListener(e -> this.dispose());

        bottomPanel.add(btnAdd);
        bottomPanel.add(btnResetPass); // Added to panel
        bottomPanel.add(btnDelete);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadUserData() {
        tableModel.setRowCount(0);
        List<User> users = DatabaseManager.loadUsers();
        for (User u : users) {
            tableModel.addRow(new Object[]{u.getUserId(), u.getPassword(), u.getRole()});
        }
    }

    private void addNewUser() {
        String id = JOptionPane.showInputDialog(this, "Enter New Username:");
        if (id == null || id.trim().isEmpty()) return;

        // Check if user already exists
        if (checkIfUserExists(id)) {
            JOptionPane.showMessageDialog(this, "User ID already exists!");
            return;
        }

        String pwd = JOptionPane.showInputDialog(this, "Enter Password:");
        if (pwd == null || pwd.trim().isEmpty()) return;

        String email = JOptionPane.showInputDialog(this, "Enter Email:");
        if (email == null || email.trim().isEmpty()) return;

        List<User> users = DatabaseManager.loadUsers();
        users.add(new AcademicOfficer(id, pwd, email));
        DatabaseManager.saveUsers(users);
        loadUserData();

        // Send email notification
        EmailService.sendUserAccountEmail(email, id, pwd, "Account Created");
    }

    private void resetUserPassword() {
        // 1. Check if a row is selected
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to reset.");
            return;
        }

        // 2. Get the User ID from the table
        String userIdToReset = (String) tableModel.getValueAt(selectedRow, 0);

        // 3. Ask Admin for the NEW password
        String newPass = JOptionPane.showInputDialog(this,
                "Enter NEW password for " + userIdToReset + ":");

        if (newPass == null || newPass.trim().isEmpty()) {
            return; // Cancelled
        }

        // 4. Update the actual data
        List<User> users = DatabaseManager.loadUsers();
        boolean found = false;

        for (User u : users) {
            if (u.getUserId().equals(userIdToReset)) {
                u.setPassword(newPass); // Update the object in memory
                found = true;

                // --- FIX STARTS HERE ---
                // Send email notification using 'u.getEmail()' (the specific user found)
                // We do this INSIDE the loop so we can access 'u'
                EmailService.sendUserAccountEmail(u.getEmail(), userIdToReset, newPass, "Password Reset");
                // --- FIX ENDS HERE ---

                break;
            }
        }

        if (found) {
            DatabaseManager.saveUsers(users); // Write change to text file
            loadUserData(); // Refresh table to show new password
            JOptionPane.showMessageDialog(this, "Password reset successfully!");

            // Note: The email service call was moved inside the loop above
        }
    }

    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to deactivate.");
            return;
        }

        String userIdToRemove = (String) tableModel.getValueAt(selectedRow, 0);
        if (userIdToRemove.equals(currentUser.getUserId())) {
            JOptionPane.showMessageDialog(this, "Cannot delete yourself!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Deactivate user " + userIdToRemove + "?");
        if (confirm == JOptionPane.YES_OPTION) {
            List<User> users = DatabaseManager.loadUsers();
            users.removeIf(u -> u.getUserId().equals(userIdToRemove));
            DatabaseManager.saveUsers(users);
            loadUserData();
        }
    }

    // Helper to prevent duplicate IDs
    private boolean checkIfUserExists(String id) {
        List<User> users = DatabaseManager.loadUsers();
        for (User u : users) {
            if (u.getUserId().equals(id)) return true;
        }
        return false;
    }
}