package Ui;

import Models.Student;
import Models.User;
import Service.DatabaseManager;
import Service.Eligibility;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PassedList extends JFrame {

    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable studentTable; // Promoted to class level so button can access it

    public PassedList(User user) {
        this.currentUser = user;
        setupUI();
        loadEligibleStudents();
    }

    private void setupUI() {
        setTitle("Eligible for Enrollment List");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        // --- HEADER ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel title = new JLabel("Students Eligible for Progression");
        title.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(title);
        add(topPanel, BorderLayout.NORTH);

        // --- TABLE ---
        String[] columnNames = {"Student ID", "Name", "Program", "CGPA"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // --- BOTTOM BUTTONS ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnEnroll = new JButton("Proceed to Enrollment");
        btnEnroll.setBackground(new Color(0, 102, 204)); // Blue color
        btnEnroll.setForeground(Color.WHITE);

        JButton btnClose = new JButton("Close");

        // LINKING LOGIC: This button connects the two windows
        btnEnroll.addActionListener(e -> openEnrollmentWindow());
        btnClose.addActionListener(e -> dispose());

        bottomPanel.add(btnEnroll);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadEligibleStudents() {
        tableModel.setRowCount(0);
        List<Student> students = DatabaseManager.students;

        for (Student s : students) {
            // Requirement: Allow registration once eligibility is confirmed
            if (Eligibility.isEligibleForProgression(s)) {
                Object[] rowData = {
                        s.getUserId(),
                        s.getFullName(),
                        s.getMajor(),
                        String.format("%.2f", s.calculateCGPA(DatabaseManager.courses))
                };
                tableModel.addRow(rowData);
            }
        }
    }

    private void openEnrollmentWindow() {
        // 1. Check if a row is selected
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student from the list first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Get the Student ID from Column 0
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);

        // 3. Find the actual Student object in memory
        Student selectedStudent = null;
        for (Student s : DatabaseManager.students) {
            if (s.getUserId().equals(studentId)) {
                selectedStudent = s;
                break;
            }
        }

        // 4. Open the Enrollment Window for this student
        if (selectedStudent != null) {
            new PassedList_Enrollment(selectedStudent).setVisible(true);
        }
    }
}