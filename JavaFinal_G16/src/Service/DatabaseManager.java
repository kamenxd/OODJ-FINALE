package Service;

import Models.AcademicOfficer;
import Models.Course;
import Models.CourseAdmin;
import Models.Student;
import Models.User;
import Utils.CSVRead;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    // --- FILE PATHS ---
    private static final String USER_FILE = "Data/staff_credentials.txt";
    private static final String STUDENT_FILE = "Data/student_information.csv";
    private static final String COURSE_FILE = "Data/course_assessment_information.csv";
    private static final String RESULT_FILE = "Data/student_results.csv";
    private static final String ENROLLMENT_FILE = "Data/course_enrollment.csv";

    // --- GLOBAL DATA LISTS ---
    public static List<Student> students = new ArrayList<>();
    public static List<Course> courses = new ArrayList<>();
    public static List<User> users = new ArrayList<>();

    // --- LOAD ALL ACADEMIC DATA ---
    public static void loadAcademicData() {
        System.out.println("--- Booting System: Loading Data ---");

        // 1. Load Users (Admins & Officers)
        users = loadUsers();
        System.out.println("Staff Users Loaded: " + users.size());

        // 2. Load Courses
        courses = CSVRead.readCourses(COURSE_FILE);
        System.out.println("Courses Loaded: " + courses.size());

        // 3. Load Students
        students = CSVRead.readStudents(STUDENT_FILE);
        System.out.println("Students Loaded: " + students.size());

        // 4. Load Results (Links grades to students)
        CSVRead.readResults(RESULT_FILE, students);
        System.out.println("Results Linked to Students.");

        // 5. Load Enrollments
        CSVRead.readEnrollments(ENROLLMENT_FILE, students);
        System.out.println("Active Enrollments Loaded.");

        System.out.println("--- Data Load Complete ---");
    }

    // --- LOGIN LOGIC ---
    public static User authenticateUser(String username, String password) {
        // Use the in-memory 'users' list instead of reading the file again
        for (User u : users) {
            if (u.getUserId().equals(username) && u.validatePassword(password)) {
                return u;
            }
        }
        return null;
    }

    // --- USER MANAGEMENT ---
    public static List<User> loadUsers() {
        List<User> userList = new ArrayList<>();
        File file = new File(USER_FILE);

        if (!file.exists()) {
            System.err.println("File not found: " + USER_FILE);
            return userList;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                // Expecting: ID, Password, Role, Email
                if (data.length >= 4) {
                    String id = data[0].trim();
                    String pwd = data[1].trim();
                    String role = data[2].trim();
                    String email = data[3].trim();

                    if (role.equalsIgnoreCase("ADMIN")) {
                        userList.add(new CourseAdmin(id, pwd, email));
                    } else if (role.equalsIgnoreCase("OFFICER")) {
                        userList.add(new AcademicOfficer(id, pwd, email));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading user file: " + e.getMessage());
        }
        return userList;
    }

    // --- ✅ THE SAVE METHOD ---
    // This is the method AODashboard_Profile was trying to call!
    public static void saveUsers(List<User> usersToSave) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE))) {
            for (User u : usersToSave) {
                // Format: ID,Password,Role,Email
                String line = u.getUserId() + "," + u.getPassword() + "," + u.getRole() + "," + u.getEmail();
                bw.write(line);
                bw.newLine();
            }
            System.out.println("Users saved successfully to file.");
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public static void logActivity(String userId, String action) {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream("Data/Login_Record.dat", true))) {
            dos.writeUTF(userId);
            dos.writeUTF(action);
            dos.writeLong(new java.util.Date().getTime());
        } catch (IOException e) {
            System.err.println("Error logging activity: " + e.getMessage());
        }
    }
}