package Models;

import java.io.Serializable;

public class Course implements Serializable {

    // --- FIELDS (Based on course_assessment_information.csv) ---
    private String courseId;        // Matches 'CourseID'
    private String courseName;      // Matches 'CourseName'
    private int creditHours;        // Matches 'Credits'
    private String semester;        // Matches 'Semester' (e.g., "Fall", "Spring")
    private String instructor;      // Matches 'Instructor'

    // Assessment Weights (Useful for validation logic later)
    private double examWeight;      // Matches 'ExamWeight'
    private double assignmentWeight;// Matches 'AssignmentWeight'

    // --- CONSTRUCTOR ---
    public Course(String courseId, String courseName, int creditHours, String semester, String instructor, double examWeight, double assignmentWeight) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.creditHours = creditHours;
        this.semester = semester;
        this.instructor = instructor;
        this.examWeight = examWeight;
        this.assignmentWeight = assignmentWeight;
    }

    // --- GETTERS ---
    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public int getCreditHours() { return creditHours; }
    public String getSemester() { return semester; }
    public String getInstructor() { return instructor; }
    public double getExamWeight() { return examWeight; }
    public double getAssignmentWeight() { return assignmentWeight; }

    // --- HELPER METHOD ---
    // Returns a summary string, useful for dropdowns or reports
    public String getDetails() {
        return courseId + " - " + courseName + " (" + creditHours + " Credits)";
    }
}