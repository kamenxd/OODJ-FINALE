package Service;

import java.util.ArrayList;
import java.util.List;

public class GradingScheme {

    // Inner class to represent one row of the grading rule
    public static class GradeRule {
        double minScore;
        double maxScore;
        String grade;
        String points;
        String status;

        public GradeRule(double min, double max, String g, String p, String s) {
            this.minScore = min;
            this.maxScore = max;
            this.grade = g;
            this.points = p;
            this.status = s;
        }

        // Getters for display in the PDF Legend
        public String getRange() { return (int)minScore + " - " + (int)maxScore; }
        public String getGrade() { return grade; }
        public String getPoints() { return points; }
        public String getStatus() { return status; }
    }

    private static final List<GradeRule> rules = new ArrayList<>();

    // Define the University Grading Rules
    static {
        rules.add(new GradeRule(80, 100, "A",  "4.00", "Pass"));
        rules.add(new GradeRule(75, 79,  "A-", "3.70", "Pass"));
        rules.add(new GradeRule(70, 74,  "B+", "3.30", "Pass"));
        rules.add(new GradeRule(65, 69,  "B",  "3.00", "Pass"));
        rules.add(new GradeRule(60, 64,  "B-", "2.70", "Pass"));
        rules.add(new GradeRule(55, 59,  "C+", "2.30", "Pass"));
        rules.add(new GradeRule(50, 54,  "C",  "2.00", "Pass"));
        rules.add(new GradeRule(40, 49,  "D",  "1.00", "Pass"));
        rules.add(new GradeRule(0,  39,  "F",  "0.00", "Fail"));
    }

    public static List<GradeRule> getAllRules() {
        return rules;
    }

    // Helper to find which rule matches a specific score
    public static GradeRule getRuleForScore(double score) {
        for (GradeRule r : rules) {
            if (score >= r.minScore && score <= r.maxScore) {
                return r;
            }
        }
        return rules.get(rules.size() - 1); // Default to Fail if something goes wrong
    }
}