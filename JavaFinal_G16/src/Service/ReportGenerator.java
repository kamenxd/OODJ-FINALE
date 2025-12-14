package Service;

import Models.Course;
import Models.Student;
import Models.StudentResult;
import Service.DatabaseManager;
import Service.GradingScheme;

// Imports for GUI Table
import javax.swing.table.DefaultTableModel;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

// Imports for PDF Export (iText Library)
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;

public class ReportGenerator {

    // --- PART 1: GUI DISPLAY (For the JTable in your window) ---
    public DefaultTableModel getReportTableModel(String studentId) {
        // Define Table Columns
        String[] columns = {
                "Sem", "Code", "Course Name", "Assgn", "Exam", "Total", "Grade", "Point", "Status"
        };
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        Student student = findStudent(studentId);
        if (student == null) return model;

        List<StudentResult> results = student.getResults();
        if (results != null) {
            // Sort results by Semester, then by Course ID
            results.sort(Comparator.comparing(StudentResult::getSemester)
                    .thenComparing(StudentResult::getCourseId));

            for (StudentResult result : results) {
                Course course = findCourse(result.getCourseId());
                String courseName = (course != null) ? course.getCourseName() : "Unknown";

                model.addRow(new Object[]{
                        result.getSemester(),
                        result.getCourseId(),
                        courseName,
                        result.getAssignmentScore(),
                        result.getExamScore(),
                        result.getTotalScore(),
                        result.getGrade(),
                        result.getGradePoint(),
                        result.getStatus()
                });
            }
        }
        return model;
    }

    public String getSummaryText(String studentId) {
        Student student = findStudent(studentId);
        if (student == null) return "Student not found";

        // Calculate CGPA safely
        double cgpa = student.calculateCGPA(DatabaseManager.courses);

        return "Student: " + student.getFullName() +
                "  |  Major: " + student.getMajor() +
                "  |  Current CGPA: " + String.format("%.2f", cgpa);
    }


    // --- PART 2: PDF EXPORT (The Logic for the PDF Button) ---
    public boolean exportToPDF(String studentId, String filePath) {
        Student student = findStudent(studentId);
        if (student == null) return false;

        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // --- A. HEADER SECTION ---
            Font universityFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
            Font contentFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
            Font boldContent = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK);

            Paragraph uniName = new Paragraph("COURSE RECOVERY SYSTEM", universityFont);
            uniName.setAlignment(Element.ALIGN_CENTER);
            document.add(uniName);

            Paragraph docTitle = new Paragraph("ACADEMIC PERFORMANCE REPORT", titleFont);
            docTitle.setAlignment(Element.ALIGN_CENTER);
            docTitle.setSpacingAfter(25);
            document.add(docTitle);

            // --- B. STUDENT DETAILS TABLE ---
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 4});

            addInfoRow(infoTable, "NAME:", student.getFullName(), boldContent, contentFont);
            addInfoRow(infoTable, "STUDENT ID:", student.getUserId(), boldContent, contentFont);
            addInfoRow(infoTable, "PROGRAM:", student.getMajor(), boldContent, contentFont);
            addInfoRow(infoTable, "INTAKE:", student.getYear(), boldContent, contentFont);

            document.add(infoTable);
            document.add(new Paragraph(" ")); // Spacer

            // --- C. SEMESTER RESULTS ---
            List<StudentResult> allResults = student.getResults();
            if (allResults == null) allResults = new ArrayList<>();

            // Get unique semesters sorted
            List<String> semesters = allResults.stream()
                    .map(StudentResult::getSemester)
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());

            double cumulativePoints = 0;
            double cumulativeCredits = 0;

            for (String sem : semesters) {
                // Get results just for this semester
                List<StudentResult> semResults = allResults.stream()
                        .filter(r -> r.getSemester().equals(sem))
                        .collect(Collectors.toList());

                // Semester Title
                Paragraph semTitle = new Paragraph("Semester: " + sem, boldContent);
                semTitle.setSpacingBefore(15);
                semTitle.setSpacingAfter(5);
                document.add(semTitle);

                // Table Headers
                PdfPTable table = new PdfPTable(6);
                table.setWidthPercentage(100);
                table.setWidths(new float[]{2, 6, 2, 2, 2, 2});

                addHeaderCell(table, "Code", headerFont);
                addHeaderCell(table, "Module", headerFont);
                addHeaderCell(table, "Credits", headerFont);
                addHeaderCell(table, "Score", headerFont);
                addHeaderCell(table, "Grade", headerFont);
                addHeaderCell(table, "Point", headerFont);

                double semPoints = 0;
                double semCredits = 0;

                // Table Content
                for (StudentResult result : semResults) {
                    Course course = findCourse(result.getCourseId());
                    String courseName = (course != null) ? course.getCourseName() : "Unknown";
                    int credits = (course != null) ? course.getCreditHours() : 0;

                    addCenterCell(table, result.getCourseId());
                    addLeftCell(table, courseName);
                    addCenterCell(table, String.valueOf(credits));
                    addCenterCell(table, String.format("%.0f", result.getTotalScore()));
                    addCenterCell(table, result.getGrade());
                    addCenterCell(table, String.format("%.2f", result.getGradePoint()));

                    semPoints += (result.getGradePoint() * credits);
                    semCredits += credits;
                }

                document.add(table);

                // Calculate Semester GPA
                double gpa = (semCredits > 0) ? semPoints / semCredits : 0.0;
                Paragraph gpaText = new Paragraph("Semester GPA: " + String.format("%.2f", gpa), boldContent);
                gpaText.setAlignment(Element.ALIGN_RIGHT);
                gpaText.setSpacingAfter(5);
                document.add(gpaText);

                cumulativePoints += semPoints;
                cumulativeCredits += semCredits;
            }

            // --- D. CGPA SUMMARY ---
            Paragraph line = new Paragraph("______________________________________________________________________________");
            line.setAlignment(Element.ALIGN_CENTER);
            document.add(line);

            double finalCgpa = (cumulativeCredits > 0) ? cumulativePoints / cumulativeCredits : 0.0;
            Paragraph cgpaPara = new Paragraph("CUMULATIVE GPA (CGPA): " + String.format("%.2f", finalCgpa), titleFont);
            cgpaPara.setAlignment(Element.ALIGN_RIGHT);
            cgpaPara.setSpacingBefore(5);
            document.add(cgpaPara);

            // --- E. GRADING LEGEND (Bottom Page) ---
            document.newPage();

            Paragraph schemeTitle = new Paragraph("Grading Scheme Reference", titleFont);
            schemeTitle.setAlignment(Element.ALIGN_LEFT);
            schemeTitle.setSpacingAfter(10);
            document.add(schemeTitle);

            PdfPTable legendTable = new PdfPTable(4);
            legendTable.setWidthPercentage(100);
            legendTable.setWidths(new float[]{3, 2, 2, 3});

            addHeaderCell(legendTable, "Marks Range", headerFont);
            addHeaderCell(legendTable, "Grade", headerFont);
            addHeaderCell(legendTable, "Point", headerFont);
            addHeaderCell(legendTable, "Status", headerFont);

            // Dynamically load rules from GradingScheme.java
            for (GradingScheme.GradeRule rule : GradingScheme.getAllRules()) {
                addCenterCell(legendTable, rule.getRange());
                addCenterCell(legendTable, rule.getGrade());
                addCenterCell(legendTable, rule.getPoints());
                addCenterCell(legendTable, rule.getStatus());
            }

            document.add(legendTable);

            document.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- PDF HELPERS (Styling) ---
    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(BaseColor.DARK_GRAY);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }

    private void addCenterCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA, 9)));
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }

    private void addLeftCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA, 9)));
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }

    private void addInfoRow(PdfPTable table, String label, String value, Font labelFont, Font valFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(labelCell);

        PdfPCell valCell = new PdfPCell(new Phrase(value, valFont));
        valCell.setBorder(Rectangle.NO_BORDER);
        valCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(valCell);
    }

    // --- DATA HELPERS (Connecting to DatabaseManager) ---
    private Student findStudent(String id) {
        // Safe check for null list
        if (DatabaseManager.students == null) return null;
        for (Student s : DatabaseManager.students) {
            if (s.getUserId().equalsIgnoreCase(id)) return s;
        }
        return null;
    }

    private Course findCourse(String id) {
        if (DatabaseManager.courses == null) return null;
        for (Course c : DatabaseManager.courses) {
            if (c.getCourseId().equalsIgnoreCase(id)) return c;
        }
        return null;
    }
}