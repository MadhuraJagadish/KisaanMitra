
package kisanmitra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.Console;

public class DatabaseTest {

    public static void main(String[] args) {

        String url = "jdbc:mysql://127.0.0.1:3306/KisanMitra";
        String username = "root";

        Console console = System.console();

        if (console == null) {
            System.out.println("Please run this program in the VS Code terminal.");
            return;
        }

        char[] password = console.readPassword("Enter MySQL password: ");

        try {
            Connection con = DriverManager.getConnection(
                url, username, new String(password)
            );

            System.out.println("Database connected successfully!");

            con.close();

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();

        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }
}
