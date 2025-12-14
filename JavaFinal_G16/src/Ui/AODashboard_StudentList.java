package Ui;

import Models.Student;
import Models.User;
import Utils.CSVRead; // USING YOUR FRIEND'S FILE
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class AODashboard_StudentList extends JFrame {

    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable studentTable;
    private TableRowSorter<DefaultTableModel> sorter;

    public AODashboard_StudentList(User user) {
        this.currentUser = user;
        setupUI();
        loadStudentData();
    }

    private void setupUI() {
        setTitle("Student List (Academic Officer)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 500); // Made slightly wider for Name column
        setLocationRelativeTo(null);

        // --- TOP PANEL (Search) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblSearch = new JLabel("Search Student:");
        JTextField txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Filter");

        btnSearch.addActionListener(e -> {
            String text = txtSearch.getText();
            if (text.trim().length() == 0) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });

        topPanel.add(lblSearch);
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL (Table) ---
        // Columns matching your Student Model
        String[] columnNames = {"Student ID", "Full Name", "Major/Program", "Year/Intake"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);

        sorter = new TableRowSorter<>(tableModel);
        studentTable.setRowSorter(sorter);

        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // --- BOTTOM PANEL ---
        JPanel bottomPanel = new JPanel();
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> this.dispose());
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // --- UPDATED LOGIC FOR CSVREAD ---
    private void loadStudentData() {
        tableModel.setRowCount(0);

        // 1. USE YOUR FRIEND'S CSVREAD CLASS
        // Make sure the path matches your folder exactly!
        String path = "Data/student_information.csv";
        List<Student> students = CSVRead.readStudents(path);

        // 2. Debug Check
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students found in " + path);
            return;
        }

        // 3. Add to Table
        for (Student s : students) {
            // Combine First and Last name
            String fullName = s.getFirstName() + " " + s.getLastName();

            // Map the data to the table columns
            tableModel.addRow(new Object[]{
                    s.getUserId(),      // ID
                    fullName,           // Name
                    s.getMajor(),       // Program/Major
                    s.getYear()         // Intake/Year
            });
        }
    }
}