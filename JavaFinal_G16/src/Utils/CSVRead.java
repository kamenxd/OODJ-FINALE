package Utils;

import Models.Course;
import Models.Student;
import Models.StudentResult;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVRead {

    // 1. READ COURSES
    public static List<Course> readCourses(String filePath) {
        List<Course> courses = new ArrayList<>();
        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // Skip Header: CourseID,CourseName,Credits...

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");

                // Create the object using data from columns 0 to 6
                Course course = new Course(
                        values[0].trim(), // CourseID
                        values[1].trim(), // CourseName
                        Integer.parseInt(values[2].trim()), // Credits
                        values[3].trim(), // Semester
                        values[4].trim(), // Instructor
                        Double.parseDouble(values[5].trim()), // ExamWeight
                        Double.parseDouble(values[6].trim())  // AssignmentWeight
                );
                courses.add(course);
            }
        } catch (IOException e) {
            System.out.println("Error reading courses: " + e.getMessage());
        }
        return courses;
    }

    // 2. READ STUDENTS
    public static List<Student> readStudents(String filePath) {
        List<Student> students = new ArrayList<>();
        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // Skip Header: StudentID,FirstName,LastName...

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");

                // Create the Student object
                // NOTE: Default password is set to "student123" since it's not in the CSV
                Student student = new Student(
                        values[0].trim(), // StudentID
                        "student123",     // Default Password
                        values[1].trim(), // FirstName
                        values[2].trim(), // LastName
                        values[3].trim(), // Major
                        values[4].trim(), // Year
                        values[5].trim()  // Email
                );
                students.add(student);
            }
        } catch (IOException e) {
            System.out.println("Error reading students: " + e.getMessage());
        }
        return students;
    }

    // 3. READ RESULTS (And link them to students!)
    public static void readResults(String filePath, List<Student> students) {
        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // Skip Header: ResultID,StudentID,CourseID...

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");

                // Parse the data
                String studentId = values[1].trim(); // Important: Column 1 is StudentID

                StudentResult result = new StudentResult(
                        values[0].trim(), // ResultID
                        values[2].trim(), // CourseID
                        values[3].trim(), // Semester
                        Double.parseDouble(values[4].trim()), // AssignmentScore
                        Double.parseDouble(values[5].trim()), // ExamScore
                        Double.parseDouble(values[6].trim()), // TotalScore
                        values[7].trim(), // Grade
                        Double.parseDouble(values[8].trim()), // GradePoint
                        values[9].trim()  // Status
                );

                // LINKING LOGIC: Find the student this result belongs to and add it
                for (Student s : students) {
                    if (s.getUserId().equals(studentId)) {
                        s.addResult(result);
                        break; // Stop looking once found
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading results: " + e.getMessage());
        }
    }

    // enrollment file
    public static void readEnrollments(String filePath, List<Student> students) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // Skip Header

            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");

                // We expect 4 columns: ID, StudentID, CourseID, Semester
                if (values.length >= 4) {
                    String resultId = values[0].trim();
                    String studentId = values[1].trim();
                    String courseId = values[2].trim();
                    String semester = values[3].trim();

                    // Reconstruct the full object in memory with defaults
                    StudentResult enrollment = new StudentResult(
                            resultId,
                            courseId,
                            semester,
                            0.0, 0.0, 0.0, "N/A", 0.0, // Defaults
                            "Registered" // Default Status
                    );

                    // Link to student
                    for (Student s : students) {
                        if (s.getUserId().equals(studentId)) {
                            s.addResult(enrollment);
                            break;
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading enrollments: " + e.getMessage());
        }
    }
}