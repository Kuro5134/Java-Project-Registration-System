import java.sql.*;
import java.util.Scanner;

public class AdminMenu {
    private Admin admin;
    private Scanner sc = new Scanner(System.in);
    private Connection conn;

    public AdminMenu(Admin admin) {
        this.admin = admin;
        this.conn = DBConnection.getConnection();
    }

    public void show() {
        while (true) {
            admin.showMenu();
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    manageCourses();
                    break;
                case 2:
                    manageStudents();
                    break;
                case 3:
                    assignProfessor();
                    break;
                case 4:
                    handleComplaints();
                    break;
                case 5:
                    System.out.println("Logged out!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    void manageCourses() {
        System.out.println("\n1. View All Courses");
        System.out.println("2. Add Course");
        System.out.println("3. Delete Course");
        System.out.print("Enter choice: ");
        int ch = sc.nextInt();
        sc.nextLine();

        if (ch == 1)
            viewAllCourses();
        else if (ch == 2)
            addCourse();
        else if (ch == 3)
            deleteCourse();
        else
            System.out.println("Invalid choice!");
    }

    void viewAllCourses() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT c.*, u.name as prof_name FROM courses c " +
                            "LEFT JOIN users u ON c.professor_id = u.id");
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nAll Courses:  ");
            while (rs.next()) {
                System.out.println("\nID      : " + rs.getInt("id"));
                System.out.println("Code    : " + rs.getString("code"));
                System.out.println("Title   : " + rs.getString("title"));
                System.out.println("Credits : " + rs.getInt("credits"));
                System.out.println("Semester: " + rs.getInt("semester"));
                System.out.println("Timing  : " + rs.getString("timing"));
                System.out.println("Location: " + rs.getString("location"));
                System.out.println("Prof    : "
                        + (rs.getString("prof_name") == null ? "Not assigned" : rs.getString("prof_name")));
                System.out
                        .println("Seats   : " + rs.getInt("current_enrollment") + "/" + rs.getInt("enrollment_limit"));
                System.out.println();
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void addCourse() {
        try {
            System.out.print("Enter code: ");
            String code = sc.nextLine();
            System.out.print("Enter title: ");
            String title = sc.nextLine();
            System.out.print("Enter credits (2 or 4): ");
            int credits = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter semester: ");
            int semester = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter timing: ");
            String timing = sc.nextLine();
            System.out.print("Enter location: ");
            String location = sc.nextLine();
            System.out.print("Enter enrollment limit: ");
            int limit = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter syllabus: ");
            String syllabus = sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO courses (code, title, credits, semester, timing, location, enrollment_limit, current_enrollment, syllabus) "
                            +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?)");
            stmt.setString(1, code);
            stmt.setString(2, title);
            stmt.setInt(3, credits);
            stmt.setInt(4, semester);
            stmt.setString(5, timing);
            stmt.setString(6, location);
            stmt.setInt(7, limit);
            stmt.setString(8, syllabus);
            stmt.executeUpdate();

            System.out.println("Course added!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void deleteCourse() {
        try {
            System.out.print("Enter Course ID to delete: ");
            int courseId = sc.nextInt();
            sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement("DELETE FROM courses WHERE id = ?");
            stmt.setInt(1, courseId);
            stmt.executeUpdate();

            System.out.println("Course deleted!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void manageStudents() {
        System.out.println("\n1. View All Students");
        System.out.println("2. Update Student Info");
        System.out.println("3. Assign Grade");
        System.out.println("4. Complete Semester");
        System.out.print("Enter choice: ");
        int ch = sc.nextInt();
        sc.nextLine();

        if (ch == 1)
            viewAllStudents();
        else if (ch == 2)
            updateStudent();
        else if (ch == 3)
            assignGrade();
        else if (ch == 4)
            completeSemester();
        else
            System.out.println("Invalid choice!");
    }

    void viewAllStudents() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM users WHERE role = 'student' OR role = 'ta'");
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nAll Students:  ");
            while (rs.next()) {
                System.out.println("ID      : " + rs.getInt("id"));
                System.out.println("Name    : " + rs.getString("name"));
                System.out.println("Email   : " + rs.getString("email"));
                System.out.println("Contact : " + rs.getString("contact"));
                System.out.println("Semester: " + rs.getInt("semester"));
                System.out.println("Role    : " + rs.getString("role"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void updateStudent() {
        try {
            System.out.print("Enter Student ID: ");
            int studentId = sc.nextInt();
            sc.nextLine();

            System.out.println("1. Update Name");
            System.out.println("2. Update Contact");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                System.out.print("Enter new name: ");
                String name = sc.nextLine();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE users SET name = ? WHERE id = ?");
                stmt.setString(1, name);
                stmt.setInt(2, studentId);
                stmt.executeUpdate();
            } else if (ch == 2) {
                System.out.print("Enter new contact: ");
                String contact = sc.nextLine();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE users SET contact = ? WHERE id = ?");
                stmt.setString(1, contact);
                stmt.setInt(2, studentId);
                stmt.executeUpdate();
            }

            System.out.println("Student updated!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void assignGrade() {
        try {
            System.out.print("Enter Student ID: ");
            int studentId = sc.nextInt();
            sc.nextLine();

            // show enrollments
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT e.id as enroll_id, c.title, c.code FROM enrollments e " +
                            "JOIN courses c ON e.course_id = c.id " +
                            "WHERE e.student_id = ? AND e.grade IS NULL");
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nEnrollments:  ");
            while (rs.next()) {
                System.out.println(rs.getInt("enroll_id") + " | " +
                        rs.getString("code") + " - " + rs.getString("title"));
            }

            System.out.print("Enter Enrollment ID: ");
            int enrollId = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter grade (AA/AB/BB/BC/CC/CD/DD/FF): ");
            String grade = sc.nextLine().toUpperCase();

            PreparedStatement update = conn.prepareStatement(
                    "UPDATE enrollments SET grade = ? WHERE id = ?");
            update.setString(1, grade);
            update.setInt(2, enrollId);
            update.executeUpdate();

            System.out.println("Grade assigned!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void completeSemester() {
        try {
            System.out.print("Enter Student ID: ");
            int studentId = sc.nextInt();
            sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE users SET semester = semester + 1 WHERE id = ?");
            stmt.setInt(1, studentId);
            stmt.executeUpdate();

            System.out.println("Semester completed! Student moved to next semester.");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void assignProfessor() {
        try {
            System.out.print("Enter Course ID: ");
            int courseId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Professor ID: ");
            int profId = sc.nextInt();
            sc.nextLine();

            PreparedStatement update = conn.prepareStatement(
                    "UPDATE courses SET professor_id = ? WHERE id = ?");
            update.setInt(1, profId);
            update.setInt(2, courseId);
            update.executeUpdate();

            System.out.println("Professor assigned!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void handleComplaints() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT c.*, u.name as student_name FROM complaints c " +
                            "JOIN users u ON c.student_id = u.id " +
                            "ORDER BY c.date DESC");
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nAll Complaints:  ");
            while (rs.next()) {
                System.out.println("ID     : " + rs.getInt("id"));
                System.out.println("Student: " + rs.getString("student_name"));
                System.out.println("Issue  : " + rs.getString("description"));
                System.out.println("Status : " + (rs.getBoolean("status") ? "Resolved" : "Pending"));
                System.out.println("Date   : " + rs.getString("date"));
            }

            System.out.print("\nEnter Complaint ID to resolve (0 to skip): ");
            int id = sc.nextInt();
            sc.nextLine();

            if (id != 0) {
                PreparedStatement update = conn.prepareStatement(
                        "UPDATE complaints SET status = true WHERE id = ?");
                update.setInt(1, id);
                update.executeUpdate();
                System.out.println("Complaint resolved!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}