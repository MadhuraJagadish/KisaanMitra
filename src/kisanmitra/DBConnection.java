
package kisanmitra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/kisanmitra";

    private static final String USER = "root";

    private static final String PASSWORD =
            System.getenv("KISAANMITRA_DB_PASSWORD");

    public static Connection getConnection() {

        if (PASSWORD == null || PASSWORD.isEmpty()) {
            System.out.println("Database password is not configured!");
            return null;
        }

        try {

            Connection con =
                    DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Database connected successfully!");

            return con;

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();

            return null;
        }
    }
}
