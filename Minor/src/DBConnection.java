import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static Connection conn = null;

    
    private DBConnection() {}

    public static Connection getConnection(){
        try{
            if(conn==null || conn.isClosed()){
                String url = "jdbc:mysql://localhost:3306/university";
                String user = "root";
                String password = "Kuro#5124";
                conn = DriverManager.getConnection(url, user, password);
            }
        } catch(SQLException e){
            System.out.println("Database connection failed: " + e.getMessage());
        }
        
        return conn;
    }

}