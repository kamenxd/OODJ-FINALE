package Ui;

import Models.RecoveryPlan;
import Models.Student;
import Models.StudentResult;
import Models.User;
import Service.CourseRecoveryService;
import Service.DatabaseManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RecoveryList_RecoPlanWindow extends JFrame {

    // --- Data Models ---
    private Student student;
    private User officer;

    // --- UI Components ---
    private JComboBox<String> comboFailedCourses;
    private JTextArea txtRecommendations;
    private JLabel lblFailedComponents;
    private DefaultTableModel milestoneModel;
    private JTable milestoneTable;

    public RecoveryList_RecoPlanWindow(String studentId, User officer) {
        this.officer = officer;
        this.student = findStudentById(studentId);

        if (this.student != null) {
            setupMainLayout();
        } else {
            JOptionPane.showMessageDialog(null, "Error: Student not found!");
            dispose();
        }
    }

    // --- HELPER: Find Data Safely ---
    private Student findStudentById(String id) {
        for (Student s : DatabaseManager.students) {
            if (s.getUserId().equals(id)) return s;
        }
        return null;
    }

    // --- 1. MAIN LAYOUT SETUP ---
    private void setupMainLayout() {
        setTitle("Create Recovery Plan: " + student.getFullName());
        setSize(850, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Modular Design (Easy to read)
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        // Initial check to show red text for the first course
        updateFailedComponentDisplay();
    }

    // --- 2. HEADER PANEL ---
    private JPanel createHeaderPanel() {
        JPanel topPanel = new JPanel(new GridLayout(3, 1));
        topPanel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        topPanel.setBackground(new Color(240, 248, 255));

        topPanel.add(new JLabel("  Student Name: " + student.getFullName()));
        topPanel.add(new JLabel("  Student ID:   " + student.getUserId()));

        double cgpa = student.calculateCGPA(DatabaseManager.courses);
        JLabel lblCgpa = new JLabel("  Current CGPA: " + String.format("%.2f", cgpa));
        lblCgpa.setForeground(cgpa < 2.0 ? Color.RED : Color.BLACK);
        topPanel.add(lblCgpa);

        return topPanel;
    }

    // --- 3. FORM PANEL ---
    private JPanel createFormPanel() {
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // A. Course Selection
        comboFailedCourses = new JComboBox<>();
        loadFailedCourses();
        comboFailedCourses.addActionListener(e -> updateFailedComponentDisplay());

        JPanel pnlCourse = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlCourse.add(new JLabel("Select Course to Recover:"));
        pnlCourse.add(comboFailedCourses);
        centerPanel.add(pnlCourse);

        // B. Failed Component Warning
        lblFailedComponents = new JLabel("Failed Components: -");
        lblFailedComponents.setForeground(Color.RED);
        lblFailedComponents.setFont(new Font("Arial", Font.BOLD, 12));

        JPanel pnlFail = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlFail.add(lblFailedComponents);
        centerPanel.add(pnlFail);

        // C. Officer Notes
        centerPanel.add(new JLabel("Officer Recommendations / Notes:"));
        txtRecommendations = new JTextArea(3, 20);
        txtRecommendations.setLineWrap(true);
        centerPanel.add(new JScrollPane(txtRecommendations));
        centerPanel.add(Box.createVerticalStrut(15));

        // D. Milestones Table
        centerPanel.add(new JLabel("Recovery Action Plan (Milestones):"));
        String[] cols = {"Study Week", "Task / Activity"};
        milestoneModel = new DefaultTableModel(cols, 0);
        milestoneTable = new JTable(milestoneModel);

        JScrollPane tableScroll = new JScrollPane(milestoneTable);
        tableScroll.setPreferredSize(new Dimension(700, 150));
        centerPanel.add(tableScroll);

        // E. Table Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Add Week");
        JButton btnDel = new JButton("Remove Week");

        btnAdd.addActionListener(e -> milestoneModel.addRow(new Object[]{"Week X", "Enter Task..."}));
        btnDel.addActionListener(e -> {
            int row = milestoneTable.getSelectedRow();
            if (row != -1) milestoneModel.removeRow(row);
        });

        btnPanel.add(btnAdd);
        btnPanel.add(btnDel);
        centerPanel.add(btnPanel);

        return centerPanel;
    }

    // --- 4. BOTTOM PANEL ---
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton btnSave = new JButton("Generate Plan & Send Email");
        btnSave.setFont(new Font("Arial", Font.BOLD, 12));
        btnSave.setBackground(new Color(100, 149, 237));
        btnSave.setForeground(Color.WHITE);

        // DIRECT CALL - No Loading Screen
        btnSave.addActionListener(e -> savePlanDirectly());

        bottomPanel.add(btnSave);
        return bottomPanel;
    }

    // --- 5. LOGIC HELPERS ---
    private void loadFailedCourses() {
        if (student.getResults() == null) return;
        for (StudentResult r : student.getResults()) {
            if ("F".equalsIgnoreCase(r.getGrade()) || "Fail".equalsIgnoreCase(r.getStatus())) {
                comboFailedCourses.addItem(r.getCourseId());
            }
        }
    }

    private void updateFailedComponentDisplay() {
        String selectedId = (String) comboFailedCourses.getSelectedItem();
        if (selectedId == null) return;

        for (StudentResult r : student.getResults()) {
            if (r.getCourseId().equals(selectedId)) {
                StringBuilder sb = new StringBuilder("Failed Components: ");
                boolean failFound = false;

                if (r.getAssignmentScore() < 50.0) {
                    sb.append("Assignment (").append(r.getAssignmentScore()).append(")  ");
                    failFound = true;
                }
                if (r.getExamScore() < 50.0) {
                    sb.append("Exam (").append(r.getExamScore()).append(")  ");
                    failFound = true;
                }
                if (!failFound) {
                    sb.append("Total Score below 50 (").append(r.getTotalScore()).append(")");
                }
                lblFailedComponents.setText(sb.toString());
                return;
            }
        }
    }

    // --- 6. SIMPLE SAVE LOGIC (No background worker) ---
    private void savePlanDirectly() {
        String courseId = (String) comboFailedCourses.getSelectedItem();
        if (courseId == null) return;

        // 1. Gather Data
        RecoveryPlan plan = new RecoveryPlan(student.getUserId(), courseId, txtRecommendations.getText());
        for (int i = 0; i < milestoneModel.getRowCount(); i++) {
            plan.addMilestone((String) milestoneModel.getValueAt(i, 0), (String) milestoneModel.getValueAt(i, 1));
        }

        // 2. Call Service directly (Screen might pause for 1-2 sec, but that's okay)
        CourseRecoveryService.saveFullPlan(plan, student);

        // 3. Show Success
        JOptionPane.showMessageDialog(this, "Plan Saved & Email Sent Successfully!");
        dispose();
    }
}