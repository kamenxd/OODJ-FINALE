package Models;

import java.util.ArrayList;
import java.util.List;

public class RecoveryPlan {
    private String studentId;
    private String courseId;
    private String status;
    private String officerNotes;
    private List<Milestone> milestones;

    public RecoveryPlan(String studentId, String courseId, String officerNotes) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.officerNotes = officerNotes;
        this.status = "Active";
        this.milestones = new ArrayList<>();
    }

    // --- UPDATED METHOD ---
    public void addMilestone(String week, String task) {
        milestones.add(new Milestone(week, task));
    }

    public String getStudentId() { return studentId; }
    public String getCourseId() { return courseId; }
    public String getStatus() { return status; }
    public String getOfficerNotes() { return officerNotes; }
    public List<Milestone> getMilestones() { return milestones; }
}