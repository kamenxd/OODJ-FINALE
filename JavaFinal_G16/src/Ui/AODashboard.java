package Ui;

import Models.User;
import javax.swing.*;
import java.awt.*;

public class AODashboard extends JFrame {

    private User currentUser;

    public AODashboard(User user) {
        this.currentUser = user;
        setupUI();
    }

    private void setupUI() {
        setTitle("Officer Dashboard - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 550);
        setLocationRelativeTo(null);

        // --- Header ---
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(70, 130, 180, 255));
        JLabel lblTitle = new JLabel("Welcome Officer: " + currentUser.getUserId());
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(lblTitle);
        add(topPanel, BorderLayout.NORTH);

        // --- Menu ---
        // 4 Rows for buttons
        JPanel centerPanel = new JPanel(new GridLayout(5, 1, 20, 20));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        // 1. EDIT PROFILE (NEW BUTTON)
        JButton btnProfile = new JButton("Edit My Profile");
        styleButton(btnProfile, new Color(70, 130, 180)); // Blue
        btnProfile.addActionListener(e -> {
            new AODashboard_Profile(currentUser).setVisible(true);
        });

        // 2. ALL STUDENTS (General Directory)
        JButton btnAll = new JButton("View all Student");
        styleButton(btnAll, new Color(70, 130, 180)); // Blue
        btnAll.addActionListener(e -> {
            new AODashboard_StudentList(currentUser).setVisible(true);
        });

        // 3. RECOVERY CANDIDATES (Failures)
        JButton btnFail = new JButton("Course Recovery Plan");
        styleButton(btnFail, new Color(70, 130, 180)); // Blue
        btnFail.addActionListener(e ->  {
            new RecoveryList(currentUser).setVisible(true);
        });

        // 4. PASSED STUDENTS
        JButton btnPass = new JButton("Process Enrollment");
        styleButton(btnPass, new Color(70, 130, 180)); // Blue
        btnPass.addActionListener(e -> {
            // Opens the new file we just made
            new PassedList(currentUser).setVisible(true);
        });

        // 5. REPORTS
        JButton btnReport = new JButton("Generate Academic Report (PDF)");
        styleButton(btnReport, new Color(70, 130, 180)); // Blue
        btnReport.addActionListener(e -> {
            new Report(currentUser).setVisible(true);
        });

        // Order 66
        centerPanel.add(btnProfile);
        centerPanel.add(btnAll);
        centerPanel.add(btnPass);
        centerPanel.add(btnFail);
        centerPanel.add(btnReport);

        add(centerPanel, BorderLayout.CENTER);

        // --- Logout ---
        JPanel bottomPanel = new JPanel();
        JButton btnLogout = new JButton("Logout");
        styleButton(btnLogout, new Color(220, 53, 69)); // Red
        btnLogout.addActionListener(e -> {
            currentUser.logout();
            new LoginWindow();
            this.dispose();
        });
        bottomPanel.add(btnLogout);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFocusable(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createRaisedBevelBorder());
    }
}