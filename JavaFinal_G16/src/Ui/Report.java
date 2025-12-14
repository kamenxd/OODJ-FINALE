package Ui;

import Models.Student;
import Models.User;
import Service.DatabaseManager;
import Service.EmailService;
import Service.ReportGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;

public class Report extends JFrame {

    private User currentUser;

    // Components
    private JTable studentListTable;
    private JTable reportTable;
    private JTextField txtStudentId;
    private JLabel lblSummary;
    private JButton btnPdf;

    public Report(User user) {
        this.currentUser = user;
        setupUI();
        loadStudentList();
    }

    private void setupUI() {
        setTitle("Academic Performance Report Dashboard");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // --- TOP TOOLBAR ---
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        JButton btnBack = new JButton("<< Back to Dashboard");
        btnBack.addActionListener(e -> this.dispose());
        toolBar.add(btnBack);
        add(toolBar, BorderLayout.NORTH);

        // --- MAIN SPLIT PANE ---
        JSplitPane splitPane = new JSplitPane();
        splitPane.setDividerLocation(350);

        // 1. LEFT PANEL (Student List)
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Student Directory"));

        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.add(new JLabel("Search Name: "), BorderLayout.WEST);
        JTextField txtSearch = new JTextField();
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        studentListTable = new JTable();
        studentListTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentListTable.setDefaultEditor(Object.class, null);
        leftPanel.add(new JScrollPane(studentListTable), BorderLayout.CENTER);

        // 2. RIGHT PANEL (Preview & Action)
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Performance Report"));

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rightTop.add(new JLabel("Selected Student ID:"));
        txtStudentId = new JTextField(10);
        txtStudentId.setEditable(false);
        rightTop.add(txtStudentId);

        // The Magic Button
        btnPdf = new JButton("Generate & Email Report");
        btnPdf.setEnabled(false);
        btnPdf.setBackground(new Color(0, 102, 204)); // Blue for Action
        btnPdf.setForeground(Color.WHITE);
        btnPdf.addActionListener(e -> exportAndEmailReport());
        rightTop.add(btnPdf);

        rightPanel.add(rightTop, BorderLayout.NORTH);

        reportTable = new JTable();
        reportTable.setFillsViewportHeight(true);
        reportTable.setRowHeight(25);
        rightPanel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        lblSummary = new JLabel("  Select a student to view details.");
        lblSummary.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSummary.setForeground(new Color(0, 102, 0));
        rightPanel.add(lblSummary, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);

        // --- EVENTS ---
        studentListTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && studentListTable.getSelectedRow() != -1) {
                int row = studentListTable.getSelectedRow();
                String selectedId = studentListTable.getValueAt(row, 0).toString();
                txtStudentId.setText(selectedId);
                generateReportPreview(selectedId);
            }
        });

        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                filterStudentList(txtSearch.getText());
            }
        });
    }

    // --- LOGIC METHODS ---

    private void loadStudentList() {
        String[] columns = {"ID", "Name", "Major"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Student s : DatabaseManager.students) {
            model.addRow(new Object[]{ s.getUserId(), s.getFullName(), s.getMajor() });
        }
        studentListTable.setModel(model);
    }

    private void filterStudentList(String query) {
        DefaultTableModel model = (DefaultTableModel) studentListTable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        studentListTable.setRowSorter(sorter);
        if (query.trim().isEmpty()) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
    }

    private void generateReportPreview(String studentId) {
        ReportGenerator generator = new ReportGenerator();
        DefaultTableModel model = generator.getReportTableModel(studentId);
        reportTable.setModel(model);

        if (model.getRowCount() > 0) {
            lblSummary.setText("  " + generator.getSummaryText(studentId));
            btnPdf.setEnabled(true);
        } else {
            lblSummary.setText("  No results found.");
            btnPdf.setEnabled(false);
        }
    }

    // --- THE NEW AUTOMATIC EXPORT LOGIC ---
    private void exportAndEmailReport() {
        String id = txtStudentId.getText().trim();
        if (id.isEmpty()) return;

        // 1. Prepare the Directory: Data/StuReport
        File directory = new File("Data/StuReport");
        if (!directory.exists()) {
            boolean created = directory.mkdirs(); // Create folder if missing
            if(created) System.out.println("Created directory: Data/StuReport");
        }

        // 2. Define the File Path
        String filePath = "Data/StuReport/" + id + "_AcademicReport.pdf";

        // 3. Generate PDF
        ReportGenerator generator = new ReportGenerator();
        boolean success = generator.exportToPDF(id, filePath);

        if (success) {
            // 4. Find the Student to Email
            Student student = null;
            for(Student s : DatabaseManager.students) {
                if(s.getUserId().equalsIgnoreCase(id)) {
                    student = s;
                    break;
                }
            }

            if (student != null) {
                // 5. Send Email Automatically
                String subject = "Official Academic Performance Report - " + id;
                String body = "Dear " + student.getFirstName() + ",\n\n"
                        + "Please find attached your official Academic Performance Report.\n"
                        + "This document contains your full semester results and CGPA.\n\n"
                        + "Regards,\nAcademic Office";

                EmailService.sendEmailWithAttachment(student, subject, body, filePath);

                JOptionPane.showMessageDialog(this,
                        "✅ Process Complete!\n\n" +
                                "1. PDF Saved to: " + filePath + "\n" +
                                "2. Email Sent to: " + student.getEmail());
            } else {
                JOptionPane.showMessageDialog(this, "Report saved, but could not find student email.");
            }

        } else {
            JOptionPane.showMessageDialog(this, "❌ Error generating PDF. Check file permissions.");
        }
    }
}