package Ui;

import Models.User;
import javax.swing.*;
import java.awt.*;
import java.awt.Font;

// This class is the MAIN MENU for the System Administrator.
// It does not contain complex logic; it just links to other management pages.
public class CADashboard extends JFrame {

    private User currentUser; // Stores who is currently logged in

    public CADashboard(User user) {
        this.currentUser = user;
        setupUI();
    }

    private void setupUI() {
        // 1. Window Configuration
        setTitle("Admin Dashboard - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Clicking X closes the whole app
        setSize(500, 400); // Smaller size since it's just a menu
        setLocationRelativeTo(null); // Centers window on screen

        // 2. Top Header Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(70, 130, 180)); // Steel Blue color

        // Display the admin's ID so they know they are logged in
        JLabel lblTitle = new JLabel("Welcome Admin: " + currentUser.getUserId());
        lblTitle.setForeground(Color.WHITE); // White text
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(lblTitle);
        add(topPanel, BorderLayout.NORTH);

        // 3. Center Menu Buttons
        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 20, 20)); // 2 rows, 1 col, gaps of 20px
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50)); // Add padding around buttons

        // Button to open the User Management Sub-Page
        Color btnColor = new Color(70, 130, 180);
        Font btnFont = new Font("Arial", Font.BOLD, 16);
        JButton btnManage = new JButton("Manage Staff Accounts");
        styleButton(btnManage, btnColor, btnFont);
        btnManage.setFocusable(false); // Removes the annoying focus border

        // ACTION: Open the "CADashboard_UserManagement" window
        btnManage.addActionListener(e -> {
            // We pass 'currentUser' so the sub-page knows who is doing the editing
            new CADashboard_UserManagement(currentUser).setVisible(true);
        });

        // BUTTON 3: Generate Academic Report (PDF)
        JButton btnAcademicReport = new JButton("Generate Academic Report (PDF)");
        styleButton(btnAcademicReport, btnColor, btnFont);
        btnAcademicReport.addActionListener(e -> {
            new Report(currentUser).setVisible(true);
        });

        // 4. PASSED STUDENTS
        JButton btnPass1 = new JButton("Process Enrollment");
        styleButton(btnPass1, btnColor, btnFont); // Blue
        btnPass1.addActionListener(e -> {
            // Opens the new file we just made
            new PassedList(currentUser).setVisible(true);
        });
        // Button to Logout
        JPanel bottomPanel = new JPanel();
        JButton btnLogout = new JButton("Logout");
        styleButton(btnLogout, new Color(220, 53, 69), btnFont); // Red
        btnLogout.addActionListener(e -> {
            currentUser.logout();
            new LoginWindow();
            this.dispose();
        });
        bottomPanel.add(btnLogout);
        add(bottomPanel, BorderLayout.SOUTH);

        centerPanel.add(btnPass1);
        centerPanel.add(btnManage);
        centerPanel.add(btnAcademicReport);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void styleButton(JButton btn, Color bg, Font font) {
        btn.setFocusable(false);
        btn.setFont(font);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createRaisedBevelBorder());
    }
}