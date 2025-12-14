package Models;

import java.io.Serializable;
import java.util.Date;

// Abstract class means you cannot create just a "User", you must create a specific type like "CourseAdmin"
public abstract class User implements Serializable {

    protected String userId; // Stores the username
    protected String password; // Stores the password
    protected String role; // Stores "ADMIN" or "OFFICER"
    protected String email; // Stores the email address
    protected Date lastLogin; // Stores the time they last logged in

    // Constructor to set the data when creating a new user
    public User(String userId, String password, String role, String email) {
        this.userId = userId;
        this.password = password;
        this.role = role;
        this.email = email;
    }

    // public data so other function can get this info
    public String getUserId() {
        return userId; // Returns the ID
    }

    public String getRole() {
        return role; // Returns the Role
    }

    public String getPassword() {
        return password; // Returns the password
    }

    public String getEmail() {
        return email; // Returns the email
    }

    // --- LOGIC METHODS ---

    // Checks if the password typed matches the one stored in this object
    public boolean validatePassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    // log in-out write to binary
    public void login(String inputId, String inputPwd) {
        this.lastLogin = new Date();
        // Save to your binary file
        Service.DatabaseManager.logActivity(this.userId, "LOGIN");
    }

    public void logout() {
        // Save to your binary file
        Service.DatabaseManager.logActivity(this.userId, "LOGOUT");
    }

    // Allows the password to be changed (Reset)
    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}