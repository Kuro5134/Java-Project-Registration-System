import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println(" Welcome to MIS Portal");

        while (true) {
            System.out.println();
            System.out.println("1. Enter the Application");
            System.out.println("2. Exit");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                showLoginMenu();
            } else if (ch == 2) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice!");
            }
        }
    }

    static void showLoginMenu() {
        System.out.println();
        System.out.println("Login as:");
        System.out.println("1. Student");
        System.out.println("2. Professor");
        System.out.println("3. Administrator");
        System.out.println("4. Back");
        System.out.print("Enter choice: ");
        int ch = sc.nextInt();
        sc.nextLine();

        switch (ch) {
            case 1:
                System.out.println();
                System.out.println("\n1. Login");
                System.out.println("2. Sign Up");
                System.out.print("Enter choice: ");
                int sch = sc.nextInt();
                sc.nextLine();
                if (sch == 1)
                    loginUser("student");
                else if (sch == 2)
                    signUp("student");
                break;

            case 2:
                System.out.println("\n1. Login");
                System.out.println("2. Sign Up");
                System.out.print("Enter choice: ");
                int pch = sc.nextInt();
                sc.nextLine();
                if (pch == 1)
                    loginUser("professor");
                else if (pch == 2)
                    signUp("professor");
                break;

            case 3:
                loginUser("admin");
                break;

            case 4:
                break;

            default:
                System.out.println("Invalid choice!");
        }
    }

    // Factory Pattern: creates the right User object based on role
    static User createUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String contact = rs.getString("contact");

        switch (role) {
            case "student":
                int sem = rs.getInt("semester");
                return new Student(id, name, email, password, contact, sem);

            case "professor":
                return new Professor(id, name, email, password, contact);

            case "admin":
                return new Admin(id, name, email, password);

            case "ta":
                int taSem = rs.getInt("semester");
                return new TA(id, name, email, password, contact, taSem, 0);

            default:
                return null;
        }
    }

    static void loginUser(String role){
        try{
            System.out.print("Enter email: ");
            String email = sc.nextLine();
            System.out.print("Enter password: ");
            String password = sc.nextLine();

            Connection conn = DBConnection.getConnection();
            PreparedStatement stmt;

            if(role.equals("admin")){
                stmt = conn.prepareStatement("SELECT * FROM users WHERE role = 'admin' AND password = ?");
                stmt.setString(1, password);
            } else {
                stmt = conn.prepareStatement(
                    "SELECT * FROM users WHERE email = ? AND password = ? AND role = ?"
                );
                stmt.setString(1, email);
                stmt.setString(2, password);
                stmt.setString(3, role);
            }

            ResultSet rs = stmt.executeQuery();

            if(rs.next()){
                User user = createUser(rs);
                System.out.println("Login SUCCESSFULL");

                if(user instanceof Student){
                    StudentMenu sm = new StudentMenu((Student) user);
                    sm.show();
                } else if(user instanceof Professor){
                    ProfessorMenu pm = new ProfessorMenu((Professor) user);
                    pm.show();
                } else if (user instanceof Admin) {
                    AdminMenu am = new AdminMenu((Admin) user);
                    am.show();
                }
            } else {
                throw new InvalidLoginException("Invalid credentials! Please try again.");
            }
        } catch(InvalidLoginException e){
            System.out.println("Login Error: " + e.getMessage());
        } catch(SQLException e){
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void signUp(String role){
        try{
            System.out.print("Enter name: ");
            String name = sc.nextLine();
            System.out.print("Enter email: ");
            String email = sc.nextLine();
            System.out.print("Enter password: ");
            String password = sc.nextLine();
            System.out.print("Enter contact number: ");
            String contact = sc.nextLine();

            Connection conn = DBConnection.getConnection();

            PreparedStatement check = conn.prepareStatement("SELECT * FROM users WHERE email = ?");
            check.setString(1,email);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println("Email already registered! Please login.");
                return;
            }

            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO users (name, email, password, role, semester, contact) VALUES (?, ?, ?, ?, 1, ?)");
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, password);
            stmt.setString(4, role);
            stmt.setString(5, contact);
            stmt.executeUpdate();

            System.out.println("Account created successfully! Please login now.");

        } catch (SQLException e){
            System.out.println("Signup error: " + e.getMessage());
        }
    }
}
