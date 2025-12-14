package Service;

import Models.Course;
import Models.Student;
import Models.StudentResult;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.UUID;

public class Enrollment {

    private static final String ENROLLMENT_FILE = "Data/course_enrollment.csv";

    public static String enrollStudent(Student student, Course course, String semester) {

        // 1. Eligibility & Duplicate Checks (Same as before)
        if (!Eligibility.isEligibleForProgression(student)) {
            return "Creation Failed: Student is not eligible.";
        }
        for (StudentResult r : student.getResults()) {
            if (r.getCourseId().equals(course.getCourseId()) &&
                    (r.getStatus().equalsIgnoreCase("Registered") || r.getStatus().equalsIgnoreCase("Enrolled"))) {
                return "Creation Failed: Already enrolled in " + course.getCourseName();
            }
        }

        // 2. Create the Object (In memory, we still need the full object)
        String newResultId = "R-" + UUID.randomUUID().toString().substring(0, 8);
        StudentResult newEnrollment = new StudentResult(
                newResultId,
                course.getCourseId(),
                semester,
                0.0, 0.0, 0.0, "N/A", 0.0, "Registered"
        );

        // 3. Save to File (CLEAN FORMAT)
        if (saveToCSV(student.getUserId(), newEnrollment)) {
            student.addResult(newEnrollment);
            return "Success";
        } else {
            return "Error: Could not save to file.";
        }
    }

    private static boolean saveToCSV(String studentId, StudentResult res) {
        File file = new File(ENROLLMENT_FILE);
        boolean isNewFile = !file.exists();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            // Write Simple Header if new
            if (isNewFile) {
                bw.write("EnrollmentID,StudentID,CourseID,Semester");
                bw.newLine();
            }

            // Write ONLY the 4 fields you requested (+ Semester for tracking)
            String line = String.format("%s,%s,%s,%s",
                    res.getResultId(),
                    studentId,
                    res.getCourseId(),
                    res.getSemester()
            );

            bw.write(line);
            bw.newLine();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}