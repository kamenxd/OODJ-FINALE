package Models;

import java.io.Serializable;

public class StudentResult implements Serializable {

    // --- FIELDS (Matching your student_results.csv columns) ---
    private String resultId;
    private String courseId;     // This was the hidden field causing the error
    private String semester;
    private double assignmentScore;
    private double examScore;
    private double totalScore;
    private String grade;
    private double gradePoint;
    private String status;

    // --- CONSTRUCTOR ---
    public StudentResult(String resultId, String courseId, String semester,
                         double assignmentScore, double examScore, double totalScore,
                         String grade, double gradePoint, String status) {
        this.resultId = resultId;
        this.courseId = courseId;
        this.semester = semester;
        this.assignmentScore = assignmentScore;
        this.examScore = examScore;
        this.totalScore = totalScore;
        this.grade = grade;
        this.gradePoint = gradePoint;
        this.status = status;
    }

    // --- GETTERS (These allow other classes to read the private data) ---
    public String getCourseId() {
        return courseId;
    }

    public String getResultId() { return resultId; }
    public String getSemester() { return semester; }
    public double getAssignmentScore() { return assignmentScore; }
    public double getExamScore() { return examScore; }
    public double getTotalScore() { return totalScore; }
    public String getGrade() { return grade; }
    public double getGradePoint() { return gradePoint; }
    public String getStatus() { return status; }
}