import java.sql.Connection;
import java.sql.SQLException;

/** Starting point of the program: register, log in, then open the Buyer or Seller menu. */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Welcome to CampusMart ===");

        // Check that the database (MySQL in XAMPP) can be reached before showing the menu.
        try {
            Connection conn = DBConnection.getConnection();
            conn.close();
            System.out.println("Connected to the database.");
        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            System.out.println("Check that MySQL is running in XAMPP, that schema.sql was imported,");
            System.out.println("and that the MySQL Connector/J .jar is on the classpath.");
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n1. Register");
            System.out.println("2. Log in");
            System.out.println("0. Exit");
            int choice = ConsoleInput.readInt("Choose: ");

            switch (choice) {
                case 1:
                    registerAccount();
                    break;
                case 2:
                    loginAccount();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please pick a number from the menu.");
            }
        }
        System.out.println("Thank you for using CampusMart!");
    }

    private static void registerAccount() {
        String name = ConsoleInput.readLine("Full name: ");
        String email = ConsoleInput.readLine("Email: ");
        String password = ConsoleInput.readLine("Password (at least 6 characters): ");
        String role = readRole();

        try {
            User.register(name, email, password, role);
            System.out.println("Account created! You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static String readRole() {
        while (true) {
            System.out.println("Register as:");
            System.out.println("  1. Buyer");
            System.out.println("  2. Seller");
            int choice = ConsoleInput.readInt("Choose: ");
            if (choice == 1) {
                return User.ROLE_BUYER;
            }
            if (choice == 2) {
                return User.ROLE_SELLER;
            }
            System.out.println("Please enter 1 or 2.");
        }
    }

    private static void loginAccount() {
        String email = ConsoleInput.readLine("Email: ");
        String password = ConsoleInput.readLine("Password: ");

        try {
            User user = User.login(email, password);
            if (user == null) {
                System.out.println("Invalid email or password.");
                return;
            }
            System.out.println("Welcome back, " + user.getName() + "!");
            user.displayMenu(); // shows the Buyer menu or the Seller menu, depending on the account
            user.logout();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
