public class TA extends Student{
    private int assignedCourseId;

    public TA(int id, String name, String email, String password, String contact, int semester, int assignedCourseId) {
        super(id, name, email, password, contact, semester);
        this.role = "ta";
        this.assignedCourseId = assignedCourseId;
    }

    public int getAssignedCourseId(){
        return assignedCourseId;
    }

    public void showMenu() {
        super.showMenu();
        System.out.println("10. View Grades of My Assigned Course (TA)");
        System.out.println("11. Logout");
    }
}
