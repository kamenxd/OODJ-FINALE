package Models;

import java.io.Serializable;

public class Milestone implements Serializable {
    private String week; // e.g., "Week 1-2"
    private String task; // e.g., "Review all lecture topics"
    private boolean isCompleted;

    public Milestone(String week, String task) {
        this.week = week;
        this.task = task;
        this.isCompleted = false;
    }

    public String getWeek() { return week; }
    public String getTask() { return task; }
    public boolean isCompleted() { return isCompleted; }

    public void markComplete() { this.isCompleted = true; }

    @Override
    public String toString() {
        // Format for Reports: "[Week 1-2] Review all lecture topics"
        return String.format("[%s] %s %s", week, task, (isCompleted ? "(Done)" : ""));
    }
}