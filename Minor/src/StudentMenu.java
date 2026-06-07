import java.sql.*;
import java.util.Scanner;

public class StudentMenu {
    private Student student;
    private Scanner sc = new Scanner(System.in);
    private Connection conn;

    public StudentMenu(Student student) {
        this.student = student;
        this.conn = DBConnection.getConnection();
    }

    public void show() {
        while (true) {
            student.showMenu();
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    viewCourses();
                    break;
                case 2:
                    registerCourse();
                    break;
                case 3:
                    viewSchedule();
                    break;
                case 4:
                    trackProgress();
                    break;
                case 5:
                    dropCourse();
                    break;
                case 6:
                    submitComplaint();
                    break;
                case 7:
                    viewComplaints();
                    break;
                case 8:
                    giveFeedback();
                    break;
                case 9:
                    System.out.println("Logged out!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    void viewCourses() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT c.*, u.name as prof_name FROM courses c " +
                            "LEFT JOIN users u ON c.professor_id = u.id " +
                            "WHERE c.semester = ?");
            stmt.setInt(1, student.getSemester());
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nAvailable Courses: ");
            while (rs.next()) {
                System.out.println("ID      : " + rs.getInt("id"));
                System.out.println("Code    : " + rs.getString("code"));
                System.out.println("Title   : " + rs.getString("title"));
                System.out.println("Credits : " + rs.getInt("credits"));
                System.out.println("Prof    : " + rs.getString("prof_name"));
                System.out.println("Timing  : " + rs.getString("timing"));
                System.out.println("Location: " + rs.getString("location"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void registerCourse() {
        try {
            System.out.print("Enter Course ID: ");
            int courseId = sc.nextInt();
            sc.nextLine();

            // check if course is full
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM courses WHERE id = ?");
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Course not found!");
                return;
            }

            if (rs.getInt("current_enrollment") >= rs.getInt("enrollment_limit")) {
                throw new CourseFullException("This course is full!");
            }

            // register student
            PreparedStatement enroll = conn.prepareStatement(
                    "INSERT INTO enrollments (student_id, course_id, semester) VALUES (?, ?, ?)");
            enroll.setInt(1, student.getId());
            enroll.setInt(2, courseId);
            enroll.setInt(3, student.getSemester());
            enroll.executeUpdate();

            // update seat count
            PreparedStatement update = conn.prepareStatement(
                    "UPDATE courses SET current_enrollment = current_enrollment + 1 WHERE id = ?");
            update.setInt(1, courseId);
            update.executeUpdate();

            System.out.println("Registered successfully!");

        } catch (CourseFullException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void viewSchedule() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT c.code, c.title, c.timing, c.location, u.name as prof_name " +
                            "FROM enrollments e " +
                            "JOIN courses c ON e.course_id = c.id " +
                            "JOIN users u ON c.professor_id = u.id " +
                            "WHERE e.student_id = ? AND e.semester = ?");
            stmt.setInt(1, student.getId());
            stmt.setInt(2, student.getSemester());
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nYour Schedule:  ");
            while (rs.next()) {
                System.out.println("Code    : " + rs.getString("code"));
                System.out.println("Title   : " + rs.getString("title"));
                System.out.println("Timing  : " + rs.getString("timing"));
                System.out.println("Location: " + rs.getString("location"));
                System.out.println("Prof    : " + rs.getString("prof_name"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void trackProgress() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT c.title, c.credits, e.grade, e.semester " +
                            "FROM enrollments e " +
                            "JOIN courses c ON e.course_id = c.id " +
                            "WHERE e.student_id = ? AND e.grade IS NOT NULL " +
                            "ORDER BY e.semester");
            stmt.setInt(1, student.getId());
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nAcademic Progress:  ");

            double totalPoints = 0;
            int totalCredits = 0;

            while (rs.next()) {
                String grade = rs.getString("grade");
                int credits = rs.getInt("credits");

                //grade to point conversion
                double point = 0;
                if (grade.equals("AA"))
                    point = 10;
                else if (grade.equals("AB"))
                    point = 9;
                else if (grade.equals("BB"))
                    point = 8;
                else if (grade.equals("BC"))
                    point = 7;
                else if (grade.equals("CC"))
                    point = 6;
                else if (grade.equals("CD"))
                    point = 5;
                else if (grade.equals("DD"))
                    point = 4;

                totalPoints += point * credits;
                totalCredits += credits;

                System.out.println("Course  : " + rs.getString("title"));
                System.out.println("Grade   : " + grade);
                System.out.println("Credits : " + credits);
                System.out.println("Semester: " + rs.getInt("semester"));
            }

            if (totalCredits > 0) {
                double cgpa = totalPoints / totalCredits;
                System.out.println("\nCGPA: " + String.format("%.2f", cgpa));
            } else {
                System.out.println("No completed courses yet.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void dropCourse() {
        try {
            System.out.print("Enter Course ID to drop: ");
            int courseId = sc.nextInt();
            sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id FROM enrollments WHERE student_id = ? AND course_id = ? AND grade IS NULL");
            stmt.setInt(1, student.getId());
            stmt.setInt(2, courseId);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                throw new DropDeadlinePassedException("Cannot drop this course!");
            }

            int enrollId = rs.getInt("id");

            PreparedStatement drop = conn.prepareStatement(
                    "DELETE FROM enrollments WHERE id = ?");
            drop.setInt(1, enrollId);
            drop.executeUpdate();

            PreparedStatement update = conn.prepareStatement(
                    "UPDATE courses SET current_enrollment = current_enrollment - 1 WHERE id = ?");
            update.setInt(1, courseId);
            update.executeUpdate();

            System.out.println("Course dropped successfully!");

        } catch (DropDeadlinePassedException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void submitComplaint() {
        try {
            System.out.print("Enter complaint: ");
            String description = sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO complaints (student_id, description, status, date) VALUES (?, ?, false, CURDATE())");
            stmt.setInt(1, student.getId());
            stmt.setString(2, description);
            stmt.executeUpdate();

            System.out.println("Complaint submitted!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void viewComplaints() {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM complaints WHERE student_id = ?");
            stmt.setInt(1, student.getId());
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nYour Complaints:  ");
            while (rs.next()) {
                System.out.println("ID     : " + rs.getInt("id"));
                System.out.println("Issue  : " + rs.getString("description"));
                System.out.println("Status : " + (rs.getBoolean("status") ? "Resolved" : "Pending"));
                System.out.println("Date   : " + rs.getString("date"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    void giveFeedback() {
        try {
            System.out.print("Enter Course ID: ");
            int courseId = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter rating (1-5): ");
            int rating = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter comment: ");
            String comment = sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO feedback (student_id, course_id, rating, comment) VALUES (?, ?, ?, ?)");
            stmt.setInt(1, student.getId());
            stmt.setInt(2, courseId);
            stmt.setInt(3, rating);
            stmt.setString(4, comment);
            stmt.executeUpdate();

            System.out.println("Feedback submitted!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}