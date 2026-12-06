import java.sql.Connection;
import kisanmitra.DBConnection;

public class DatabaseConnectionTest {

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("MySQL connection works!");
        } else {
            System.out.println("MySQL connection failed!");
        }
    }
}