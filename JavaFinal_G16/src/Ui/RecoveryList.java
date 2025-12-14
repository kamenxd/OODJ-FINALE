package Ui;

import Models.Student;
import Models.User;
import Service.DatabaseManager; // Needed for Course data to calculate CGPA
import Service.Eligibility;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RecoveryList extends JFrame {

    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable studentTable;

    public RecoveryList(User user) {
        this.currentUser = user;
        setupUI();
        loadEligibleStudents(); // Load data immediately when window opens
    }

    private void setupUI() {
        // Window Configuration
        setTitle("Recovery Candidates (Students with Failures)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);

        // --- TOP PANEL (Header) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(255, 240, 240));
        JLabel lblTitle = new JLabel("⚠️ Students Requiring Course Recovery Plans");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitle.setForeground(Color.RED);
        topPanel.add(lblTitle);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL (The Table) ---
        // UPDATE: Added "Total CGPA" as the 4th column (Index 3)
        String[] columnNames = {"Student ID", "Name", "Major", "Total CGPA", "Failed Courses"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // --- BOTTOM PANEL (Buttons) ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. RIGHT SIDE: Create Plan & Close
        JButton btnCreatePlan = new JButton("Create Recovery Plan");
        JButton btnClose = new JButton("Close");

        btnCreatePlan.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student first.");
                return;
            }
            String studentId = (String) tableModel.getValueAt(row, 0);
            new RecoveryList_RecoPlanWindow(studentId, currentUser).setVisible(true);
        });

        btnClose.addActionListener(e -> this.dispose());

        JPanel rightBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightBtnPanel.add(btnCreatePlan);
        rightBtnPanel.add(btnClose);
        bottomPanel.add(rightBtnPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // --- LOGIC: Load Data from Backend ---
    private void loadEligibleStudents() {
        tableModel.setRowCount(0); // Clear existing rows

        // 1. Call your Service to get only the "Risky" students
        List<Student> riskyStudents = Eligibility.getIneligibleStudents();

        if (riskyStudents.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Great news! No students currently need recovery plans.");
        }

        // 2. Add them to the visual table
        for (Student s : riskyStudents) {
            String fullName = s.getFirstName() + " " + s.getLastName();

            // Count how many F's they have
            int failCount = Eligibility.countFailedCourses(s);

            // Calculate CGPA
            // Note: We use DatabaseManager.courses to get credit hours for calculation
            double cgpa = s.calculateCGPA(DatabaseManager.courses);
            String formattedCGPA = String.format("%.2f", cgpa);

            // Add Row with 5 Columns
            tableModel.addRow(new Object[]{
                    s.getUserId(),      // 1. ID
                    fullName,           // 2. Name
                    s.getMajor(),       // 3. Major
                    formattedCGPA,      // 4. CGPA (NEW!)
                    failCount           // 5. Failed Count
            });
        }
    }
}