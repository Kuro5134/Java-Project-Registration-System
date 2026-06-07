public class Professor extends User{
    
    public Professor(int id, String name, String email, String password, String contact) {
        super(id, name, email, password, "professor", contact);
    }

    public void showMenu() {
        System.out.println("PROFESSOR MENU: ");
        System.out.println("1. View My Courses");
        System.out.println("2. Update Course Details");
        System.out.println("3. View Enrolled Students");
        System.out.println("4. View Student Feedback");
        System.out.println("5. Logout");
    }
}
