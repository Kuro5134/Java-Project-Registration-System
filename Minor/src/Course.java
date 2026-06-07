public class Course {
    private int id;
    private String code;
    private String title;
    private int credits;
    private int professorId;
    private int semester;
    private String timing;
    private String location;
    private int enrollmentLimit;
    private int currentEnrollment;
    private String syllabus;

    public Course(int id, String code, String title, int credits, int professorId, int semester, String timing,
            String location, int enrollmentLimit, int currentEnrollment, String syllabus) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.professorId = professorId;
        this.semester = semester;
        this.timing = timing;
        this.location = location;
        this.enrollmentLimit = enrollmentLimit;
        this.currentEnrollment = currentEnrollment;
        this.syllabus = syllabus;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getCredits() {
        return credits;
    }

    public int getProfessorId() {
        return professorId;
    }

    public int getSemester() {
        return semester;
    }

    public String getTiming() {
        return timing;
    }

    public String getLocation() {
        return location;
    }

    public int getEnrollmentLimit() {
        return enrollmentLimit;
    }

    public int getCurrentEnrollment() {
        return currentEnrollment;
    }

    public String getSyllabus() {
        return syllabus;
    }

    public void setTiming(String timing) {
        this.timing = timing;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setSyllabus(String syllabus) {
        this.syllabus = syllabus;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public void setEnrollmentLimit(int enrollmentLimit) {
        this.enrollmentLimit = enrollmentLimit;
    }

    public void display() {
        System.out.println();
        System.out.println("Code: " + code);
        System.out.println("Title: " + title);
        System.out.println("Credits: " + credits);
        System.out.println("Semester: " + semester);
        System.out.println("Timing: " + timing);
        System.out.println("Location: " + location);
        System.out.println("Seats: " + currentEnrollment + "/" + enrollmentLimit);
        System.out.println("Syllabus: " + syllabus);
    }
}
