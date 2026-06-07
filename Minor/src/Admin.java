public class Admin extends User{

    public Admin(int id, String name, String email, String password) {
        super(id, name, email, password, "admin", "N/A");
    }

    public void showMenu() {
        System.out.println("ADMIN MENU: ");
        System.out.println("1. Manage Course Catalog");
        System.out.println("2. Manage Student Records");
        System.out.println("3. Assign Professor to Course");
        System.out.println("4. Handle Complaints");
        System.out.println("5. Logout");
    }
}
