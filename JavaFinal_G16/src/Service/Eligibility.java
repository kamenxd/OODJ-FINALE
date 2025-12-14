package Service;

import Models.Course;
import Models.Student;
import Models.StudentResult;

import java.util.ArrayList;
import java.util.List;

public class Eligibility {

    public static boolean isEligibleForProgression(Student student) {
        List<Course> allCourses = DatabaseManager.courses;

        // 1. Check CGPA (Must be 2.0 or higher)
        double cgpa = student.calculateCGPA(allCourses);
        if (cgpa < 2.0) {
            return false;
        }

        // 2. Check Failed Courses (Must be 3 or fewer)
        int failedCount = countFailedCourses(student);
        if (failedCount > 3) {
            return false; // Fail due to too many failed subjects
        }
        return true;
    }

    public static int countFailedCourses(Student student) {
        int count = 0;
        for (StudentResult result : student.getResults()) {
            String status = result.getStatus();

            if ("Fail".equalsIgnoreCase(status)) {
                count++;
            }
        }
        return count;
    }

    public static List<Student> getIneligibleStudents() {
        List<Student> ineligibleList = new ArrayList<>();

        for (Student s : DatabaseManager.students) {
            if (!isEligibleForProgression(s)) {
                ineligibleList.add(s);
            }
        }
        return ineligibleList;
    }
}