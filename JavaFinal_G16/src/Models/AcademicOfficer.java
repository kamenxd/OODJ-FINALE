package Models;

public class AcademicOfficer extends User {

    // Constructor matching the one in Main.java
    public AcademicOfficer(String userId, String password, String email) {
        // Pass "OFFICER" as the role to the parent User class
        super(userId, password, "OFFICER", email);
    }
}