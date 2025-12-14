package Models;

public class CourseAdmin extends User {

    // Constructor matching the one in Main.java
    public CourseAdmin(String userId, String password, String email) {
        // Pass "ADMIN" as the role to the parent User class
        super(userId, password, "ADMIN", email);
    }
}