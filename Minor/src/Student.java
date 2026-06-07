public class Student extends User {
    private int semester;

    public Student(int id, String name, String email, String password, String contact, int semester){
        super(id, name, email, password, "student", contact);
        this.semester=semester;
    }

    public int getSemester(){
        return semester;
    }

    public void setSemester(int semester){
        this.semester=semester;
    }

    public void showMenu(){
        System.out.println("STUDENT MENU: ");
        System.out.println("1. View Available Courses");
        System.out.println("2. Register for a Course");
        System.out.println("3. View Schedule");
        System.out.println("4. Track Academic Progress");
        System.out.println("5. Drop a Course");
        System.out.println("6. Submit Complaint");
        System.out.println("7. View Complaint Status");
        System.out.println("8. Give Feedback");
        System.out.println("9. Logout");
    }
}

