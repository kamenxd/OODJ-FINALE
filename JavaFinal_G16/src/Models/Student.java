package Models;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {

    // --- FIELDS ---
    private String firstName;
    private String lastName;
    private String major;
    private String year;
    private String email;

    // Stores the list of grades (Assignment + Exam)
    private List<StudentResult> results;

    // --- CONSTRUCTOR ---
    public Student(String userId, String password, String firstName, String lastName, String major, String year, String email) {
        // Pass "STUDENT" to the parent User class
        super(userId, password, "STUDENT", email);

        this.firstName = firstName;
        this.lastName = lastName;
        this.major = major;
        this.year = year;
        this.email = email;

        this.results = new ArrayList<>();
    }

    // --- GETTERS ---
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }

    // Helper to get "John Doe" easily
    public String getFullName() { return firstName + " " + lastName; }

    public String getMajor() { return major; }
    public String getYear() { return year; }
    public String getEmail() { return email; }

    // --- RESULT MANAGEMENT ---
    public List<StudentResult> getResults() {
        return results;
    }

    public void addResult(StudentResult result) {
        this.results.add(result);
    }

    // --- NEW: CALCULATE CGPA ---
    public double calculateCGPA(List<Course> allCourses) {
        if (results.isEmpty()) return 0.0;

        double totalQualityPoints = 0;
        int totalCreditHours = 0;

        for (StudentResult result : results) {
            // Find the matching course to get its Credit Hours (3 or 4)
            Course matchingCourse = null;
            for (Course c : allCourses) {
                if (c.getCourseId().equals(result.getCourseId())) {
                    matchingCourse = c;
                    break;
                }
            }

            // If course found, do the math: (GradePoint * Credit)
            if (matchingCourse != null) {
                double points = result.getGradePoint();

                // --- FIX IS HERE: Changed getCredits() to getCreditHours() ---
                int credits = matchingCourse.getCreditHours();

                totalQualityPoints += (points * credits);
                totalCreditHours += credits;
            }
        }

        // Prevent division by zero
        if (totalCreditHours == 0) return 0.0;

        return totalQualityPoints / totalCreditHours;
    }
}