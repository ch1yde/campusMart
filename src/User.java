package src;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Abstract parent class of Buyer and Seller. It holds what every account has in common. */
public abstract class User {

    public static final String ROLE_BUYER = "BUYER";
    public static final String ROLE_SELLER = "SELLER";

    private int userId;
    private String name;
    private String email;

    public User(int userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    /** Buyer and Seller each show their own menu (polymorphism). */
    public abstract void displayMenu();

    public void logout() {
        System.out.println("Goodbye, " + name + "! You have been logged out.");
    }

    /** Creates a new account after checking the input. */
    public static void register(String name, String email, String password, String role)
            throws SQLException {
        name = name.trim();
        email = email.trim().toLowerCase();

        if (name.isEmpty() || name.length() > 100) {
            throw new IllegalArgumentException("Name must be 1 to 100 characters.");
        }
        if (!email.contains("@") || !email.contains(".") || email.length() > 100) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (!role.equals(ROLE_BUYER) && !role.equals(ROLE_SELLER)) {
            throw new IllegalArgumentException("Role must be BUYER or SELLER.");
        }
        if (emailExists(email)) {
            throw new IllegalArgumentException("That email is already registered.");
        }

        // SHA2(?, 256) makes MySQL scramble the password, so we never store the real password.
        String sql = "INSERT INTO users (name, email, password_hash, user_role) VALUES (?, ?, SHA2(?, 256), ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.executeUpdate();
        }
    }

    /** Returns a Buyer or a Seller if the email and password are correct, otherwise null. */
    public static User login(String email, String password) throws SQLException {
        String sql = "SELECT user_id, name, email, user_role FROM users "
                + "WHERE email = ? AND password_hash = SHA2(?, 256)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int id = rs.getInt("user_id");
                String name = rs.getString("name");
                String mail = rs.getString("email");
                if (rs.getString("user_role").equals(ROLE_SELLER)) {
                    return new Seller(id, name, mail);
                }
                return new Buyer(id, name, mail);
            }
        }
    }

    private static boolean emailExists(String email) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
