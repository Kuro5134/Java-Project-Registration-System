import java.sql.*;
import java.util.Scanner;

public class ProfessorMenu {
    private Professor professor;
    private Scanner sc = new Scanner(System.in);
    private Connection conn;

    public ProfessorMenu(Professor professor) {
        this.professor = professor;
        this.conn = DBConnection.getConnection();
    }

    public void show() {
        while (true) {
            professor.showMenu();
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    viewMyCourses();
                    break;
                case 2:
                    updateCourse();
                    break;
                case 3:
                    viewEnrolledStudents();
                    break;
                case 4:
                    viewFeedback();
                    break;
                case 5:
                    System.out.println("Logged out!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    void viewMyCourses() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM courses WHERE professor_id = ?");
            stmt.setInt(1, professor.getId());
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nMy Courses:  ");
            while (rs.next()) {
                System.out.println("ID      : " + rs.getInt("id"));
                System.out.println("Code    : " + rs.getString("code"));
                System.out.println("Title   : " + rs.getString("title"));
                System.out.println("Credits : " + rs.getInt("credits"));
                System.out.println("Semester: " + rs.getInt("semester"));
                System.out.println("Timing  : " + rs.getString("timing"));
                System.out.println("Location: " + rs.getString("location"));
                System.out.println("Syllabus: " + rs.getString("syllabus"));
                System.out
                        .println("Seats   : " + rs.getInt("current_enrollment") + "/" + rs.getInt("enrollment_limit"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void updateCourse() {
        try {
            System.out.print("Enter Course ID to update: ");
            int courseId = sc.nextInt();
            sc.nextLine();

            System.out.println("1. Update Syllabus");
            System.out.println("2. Update Timing");
            System.out.println("3. Update Location");
            System.out.println("4. Update Enrollment Limit");
            System.out.println("5. Update Credits");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                System.out.print("Enter new syllabus: ");
                String val = sc.nextLine();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE courses SET syllabus = ? WHERE id = ? AND professor_id = ?");
                stmt.setString(1, val);
                stmt.setInt(2, courseId);
                stmt.setInt(3, professor.getId());
                stmt.executeUpdate();

            } else if (ch == 2) {
                System.out.print("Enter new timing: ");
                String val = sc.nextLine();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE courses SET timing = ? WHERE id = ? AND professor_id = ?");
                stmt.setString(1, val);
                stmt.setInt(2, courseId);
                stmt.setInt(3, professor.getId());
                stmt.executeUpdate();

            } else if (ch == 3) {
                System.out.print("Enter new location: ");
                String val = sc.nextLine();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE courses SET location = ? WHERE id = ? AND professor_id = ?");
                stmt.setString(1, val);
                stmt.setInt(2, courseId);
                stmt.setInt(3, professor.getId());
                stmt.executeUpdate();

            } else if (ch == 4) {
                System.out.print("Enter new enrollment limit: ");
                int val = sc.nextInt();
                sc.nextLine();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE courses SET enrollment_limit = ? WHERE id = ? AND professor_id = ?");
                stmt.setInt(1, val);
                stmt.setInt(2, courseId);
                stmt.setInt(3, professor.getId());
                stmt.executeUpdate();

            } else if (ch == 5) {
                System.out.print("Enter new credits (2 or 4): ");
                int val = sc.nextInt();
                sc.nextLine();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE courses SET credits = ? WHERE id = ? AND professor_id = ?");
                stmt.setInt(1, val);
                stmt.setInt(2, courseId);
                stmt.setInt(3, professor.getId());
                stmt.executeUpdate();

            } else {
                System.out.println("Invalid choice!");
                return;
            }

            System.out.println("Course updated!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void viewEnrolledStudents() {
        try {
            System.out.print("Enter Course ID: ");
            int courseId = sc.nextInt();
            sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT u.name, u.email, u.contact, u.semester, e.grade " +
                            "FROM enrollments e " +
                            "JOIN users u ON e.student_id = u.id " +
                            "WHERE e.course_id = ?");
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nEnrolled Students:  ");
            while (rs.next()) {
                System.out.println("Name    : " + rs.getString("name"));
                System.out.println("Email   : " + rs.getString("email"));
                System.out.println("Contact : " + rs.getString("contact"));
                System.out.println("Semester: " + rs.getInt("semester"));
                String grade = rs.getString("grade");
                System.out.println("Grade   : " + (grade == null ? "Not graded" : grade));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void viewFeedback() {
        try {
            System.out.print("Enter Course ID: ");
            int courseId = sc.nextInt();
            sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT f.rating, f.comment, u.name " +
                            "FROM feedback f " +
                            "JOIN users u ON f.student_id = u.id " +
                            "WHERE f.course_id = ?");
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nFeedback:  ");
            int total = 0, count = 0;
            while (rs.next()) {
                count++;
                total += rs.getInt("rating");
                System.out.println("Student : " + rs.getString("name"));
                System.out.println("Rating  : " + rs.getInt("rating") + "/5");
                System.out.println("Comment : " + rs.getString("comment"));
            }

            if (count > 0) {
                System.out.println("\nAverage Rating: " + String.format("%.2f", (double) total / count) + "/5");
            } else {
                System.out.println("No feedback yet.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}