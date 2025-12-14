package Ui;

import Models.Course;
import Models.Student;
import Service.DatabaseManager;
import Service.Enrollment;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PassedList_Enrollment extends JFrame {

    private Student student;
    private JComboBox<String> cmbCourses; // Dropdown to choose course
    private JTextField txtSemester;
    private JButton btnSave, btnCancel;

    // We store the actual Course objects here to link the dropdown selection back to data
    private List<Course> availableCourses;

    public PassedList_Enrollment(Student student) {
        this.student = student;
        this.availableCourses = DatabaseManager.courses; // Load from DB
        setupUI();
    }

    private void setupUI() {
        setTitle("Enrollment Form");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- TOP: TITLE & STUDENT INFO ---
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblTitle = new JLabel("New Course Enrollment");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel lblStudent = new JLabel("Student: " + student.getFullName() + " (" + student.getUserId() + ")");

        topPanel.add(lblTitle);
        topPanel.add(lblStudent);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER: INPUT FORM ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: Course Selection
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Select Course:"), gbc);

        gbc.gridx = 1;
        cmbCourses = new JComboBox<>();
        populateCourseList(); // Helper to fill the dropdown
        formPanel.add(cmbCourses, gbc);

        // Row 2: Semester
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Semester Session:"), gbc);

        gbc.gridx = 1;
        txtSemester = new JTextField("Sep 2025"); // Default suggestion
        formPanel.add(txtSemester, gbc);

        add(formPanel, BorderLayout.CENTER);

        // --- BOTTOM: BUTTONS ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSave = new JButton("Confirm Enrollment");
        btnCancel = new JButton("Cancel");

        btnSave.addActionListener(e -> handleSave());
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void populateCourseList() {
        if (availableCourses.isEmpty()) {
            cmbCourses.addItem("No Courses Loaded");
            cmbCourses.setEnabled(false);
            return;
        }
        for (Course c : availableCourses) {
            // Show "CS101 - Java Programming" in the list
            cmbCourses.addItem(c.getCourseId() + " - " + c.getCourseName());
        }
    }

    private void handleSave() {
        // 1. Validate Input
        if (cmbCourses.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course.");
            return;
        }
        String semester = txtSemester.getText().trim();
        if (semester.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a semester.");
            return;
        }

        // 2. Get the actual Course object based on selection index
        Course selectedCourse = availableCourses.get(cmbCourses.getSelectedIndex());

        // 3. Confirm with User
        int choice = JOptionPane.showConfirmDialog(this,
                "Enroll " + student.getFullName() + " into " + selectedCourse.getCourseName() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            // 4. Call the Service
            String result = Enrollment.enrollStudent(student, selectedCourse, semester);

            if (result.equals("Success")) {
                JOptionPane.showMessageDialog(this, "Enrollment Successful!");
                dispose(); // Close window
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}