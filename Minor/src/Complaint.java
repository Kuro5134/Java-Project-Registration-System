public class Complaint {
    private int id;
    private int studentId;
    private String description;
    private boolean isResolved;
    private String date;

    public Complaint(int id, int studentId, String description, boolean isResolved, String date) {
        this.id = id;
        this.studentId = studentId;
        this.description = description;
        this.isResolved = isResolved;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getDescription() {
        return description;
    }

    public boolean isResolved() {
        return isResolved;
    }

    public String getDate() {
        return date;
    }

    public void setResolved(boolean resolved) {
        this.isResolved = resolved;
    }

    public void display() {
        System.out.println();
        System.out.println("Complaint ID: " + id);
        System.out.println("Description: " + description);
        System.out.println("Status: " + (isResolved ? "Resolved" : "Pending"));
        System.out.println("Date: " + date);
    }
}
