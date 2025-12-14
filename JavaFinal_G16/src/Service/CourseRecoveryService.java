package Service;

import Models.RecoveryPlan;
import Models.Student;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class CourseRecoveryService {

    // In-memory storage so plans exist while the app is running
    private static List<RecoveryPlan> activePlans = new ArrayList<>();

    public static void saveFullPlan(RecoveryPlan plan, Student student) {
        // 1. Save to Memory (So it stays in the list)
        activePlans.add(plan);

        // 2. Generate the PDF File
        // This now saves directly into "Data/StuReport"
        String pdfPath = generateRecoveryPDF(plan, student);

        // 3. SEND EMAIL WITH PDF ATTACHMENT
        // This checks if the PDF was created successfully, then emails it.
        if (pdfPath != null) {
            String subject = "URGENT: Recovery Plan for " + plan.getCourseId();

            // Email Body Text
            String body = "Dear " + student.getFirstName() + ",\n\n"
                    + "Please find attached the official Course Recovery Plan for " + plan.getCourseId() + ".\n"
                    + "Review the milestones and officer notes carefully.\n\n"
                    + "Regards,\nAcademic Office";

            // Call the EmailService to send it
            EmailService.sendEmailWithAttachment(student, subject, body, pdfPath);
        }
    }

    // --- Helper: Generates the PDF using iText ---
    private static String generateRecoveryPDF(RecoveryPlan plan, Student student) {

        // --- 📂 NEW: Force Save to "Data/StuReport" Folder ---
        File directory = new File("Data/StuReport");
        if (!directory.exists()) {
            directory.mkdirs(); // Create the folder if it doesn't exist
        }

        // Define the full path for the PDF
        String filename = "Data/StuReport/RecoveryPlan_" + student.getUserId() + "_" + plan.getCourseId() + ".pdf";
        // -----------------------------------------------------

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(filename));
            document.open();

            // Define Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.RED);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);

            // Title
            Paragraph title = new Paragraph("OFFICIAL COURSE RECOVERY PLAN", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Student & Course Details
            document.add(new Paragraph("Student: " + student.getFullName() + " (" + student.getUserId() + ")", headerFont));
            document.add(new Paragraph("Course: " + plan.getCourseId(), headerFont));
            document.add(new Paragraph("Status: " + plan.getStatus(), headerFont));
            document.add(new Paragraph("Date Generated: " + new java.util.Date().toString(), normalFont));
            document.add(new Paragraph("------------------------------------------------------"));

            // --- OFFICER NOTES ---
            document.add(new Paragraph("\nOfficer Notes / Recommendations:", headerFont));

            // Safe check for null notes
            String notes = plan.getOfficerNotes();
            if (notes == null || notes.isEmpty()) {
                notes = "No specific notes provided.";
            }
            document.add(new Paragraph(notes, normalFont));

            document.add(new Paragraph("\n"));

            // Milestones List
            document.add(new Paragraph("Required Milestones:", headerFont));
            com.itextpdf.text.List list = new com.itextpdf.text.List(com.itextpdf.text.List.ORDERED);

            // Loop through the milestones
            for (Models.Milestone m : plan.getMilestones()) {
                list.add(new ListItem("Week " + m.getWeek() + ": " + m.getTask(), normalFont));
            }
            document.add(list);

            // Footer
            document.add(new Paragraph("\n------------------------------------------------------"));
            document.add(new Paragraph("This document is automatically generated. Please save a copy.", normalFont));

            document.close();
            System.out.println("PDF Generated: " + filename);
            return filename; // Return path so the EmailService can find it

        } catch (Exception e) {
            System.err.println("Error creating PDF: " + e.getMessage());
            return null;
        }
    }
}