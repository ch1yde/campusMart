package src;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a connection to the MySQL database that runs in XAMPP. */
public class DBConnection {

    // XAMPP defaults: port 3306, user "root", empty password. Change them if yours are different.
    private static final String URL = "jdbc:mysql://localhost:3306/campusmart?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
