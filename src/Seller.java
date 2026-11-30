package src;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/** A student who posts items for sale and manages their own listings. */
public class Seller extends User {

    public Seller(int userId, String name, String email) {
        super(userId, name, email);
    }

    // ---------- Menu ----------

    @Override
    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== SELLER MENU (" + getName() + ") ===");
            System.out.println("1. Post a new item");
            System.out.println("2. Edit an item");
            System.out.println("3. Remove an item");
            System.out.println("4. Mark an item as SOLD");
            System.out.println("5. Put an item back on sale");
            System.out.println("6. View my listings");
            System.out.println("7. View my rating and reviews");
            System.out.println("0. Log out");
            int choice = ConsoleInput.readInt("Choose: ");

            try {
                switch (choice) {
                    case 1:
                        addProductMenu();
                        break;
                    case 2:
                        editProductMenu();
                        break;
                    case 3:
                        removeProductMenu();
                        break;
                    case 4:
                        changeStatusMenu(Product.AVAILABLE, Product.SOLD);
                        break;
                    case 5:
                        changeStatusMenu(Product.SOLD, Product.AVAILABLE);
                        break;
                    case 6:
                        viewListings();
                        break;
                    case 7:
                        Review.displayReviews(getUserId(), getName());
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please pick a number from the menu.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void addProductMenu() throws SQLException {
        String name = ConsoleInput.readLine("Item name: ");
        String description = ConsoleInput.readLine("Description (optional): ");
        double price = ConsoleInput.readDouble("Price (PHP): ");
        String category = ConsoleInput.readCategory(false);
        String photoPath = ConsoleInput.readLine("Photo file path or link (optional): ");
        addProduct(name, description, price, category, photoPath);
        System.out.println("Item posted!");
    }

    /** Asks for a search word, then lets the seller pick one of their own items. Returns null if cancelled. */
    private Product searchAndPickOwnProduct(String status) throws SQLException {
        String keyword = ConsoleInput.readLine("Search your items by name (press Enter for all): ");
        return ConsoleInput.chooseProduct(findMyProducts(keyword, status));
    }

    /** Returns this seller's items whose name contains the keyword. If status is "", any status is accepted. */
    private ArrayList<Product> findMyProducts(String keyword, String status) throws SQLException {
        ArrayList<Product> matches = new ArrayList<>();
        for (Product p : Product.findBySeller(getUserId())) {
            boolean nameMatches = p.getName().toLowerCase().contains(keyword.toLowerCase());
            boolean statusMatches = status.isEmpty() || p.getStatus().equals(status);
            if (nameMatches && statusMatches) {
                matches.add(p);
            }
        }
        return matches;
    }

    private void editProductMenu() throws SQLException {
        Product product = searchAndPickOwnProduct("");
        if (product == null) {
            return;
        }
        System.out.println("Editing this item:");
        product.displayDetails();
        System.out.println("Enter the new details.");

        String name = ConsoleInput.readLine("Item name: ");
        String description = ConsoleInput.readLine("Description (optional): ");
        double price = ConsoleInput.readDouble("Price (PHP): ");
        String category = ConsoleInput.readCategory(false);
        String photoPath = ConsoleInput.readLine("Photo file path or link (optional): ");
        editProduct(product.getProductId(), name, description, price, category, photoPath);
        System.out.println("Item updated.");
    }

    /** Only items that are still for sale can be removed. */
    private void removeProductMenu() throws SQLException {
        Product product = searchAndPickOwnProduct(Product.AVAILABLE);
        if (product == null) {
            return;
        }
        removeProduct(product.getProductId());
        System.out.println("Removed: " + product.getName());
    }

    /** Lists the items that have the "from" status, then changes the chosen one to the "to" status. */
    private void changeStatusMenu(String fromStatus, String toStatus) throws SQLException {
        Product product = searchAndPickOwnProduct(fromStatus);
        if (product == null) {
            return;
        }
        updateStatus(product.getProductId(), toStatus);
        System.out.println(product.getName() + " is now " + toStatus + ".");
    }

    // ---------- Actions ----------

    public void addProduct(String name, String description, double price,
                           String category, String photoPath) throws SQLException {
        name = name.trim();
        description = description.trim();
        photoPath = photoPath.trim();
        Product.validate(name, description, price, category, photoPath);

        String sql = "INSERT INTO products (seller_id, name, description, price, category, photo_path) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, getUserId());
            ps.setString(2, name);
            ps.setString(3, description);
            ps.setDouble(4, price);
            ps.setString(5, category);
            ps.setString(6, photoPath);
            ps.executeUpdate();
        }
    }

    public void editProduct(int productId, String name, String description, double price,
                            String category, String photoPath) throws SQLException {
        name = name.trim();
        description = description.trim();
        photoPath = photoPath.trim();
        Product.validate(name, description, price, category, photoPath);

        String sql = "UPDATE products SET name = ?, description = ?, price = ?, category = ?, photo_path = ? "
                + "WHERE product_id = ? AND seller_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setString(4, category);
            ps.setString(5, photoPath);
            ps.setInt(6, productId);
            ps.setInt(7, getUserId());
            int rowsChanged = ps.executeUpdate();
            if (rowsChanged == 0) {
                throw new IllegalArgumentException("You have no listing with that ID.");
            }
        }
    }

    /** Only unsold items can be removed. Sold items are kept so order history stays correct. */
    public void removeProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ? AND seller_id = ? AND status = 'AVAILABLE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, getUserId());
            int rowsChanged = ps.executeUpdate();
            if (rowsChanged == 0) {
                throw new IllegalArgumentException("That item cannot be removed (sold items are kept for order records).");
            }
        }
    }

    /** Changes one of this seller's items to SOLD or back to AVAILABLE. */
    public void updateStatus(int productId, String newStatus) throws SQLException {
        Product product = Product.findById(productId);
        if (product == null || product.getSellerId() != getUserId()) {
            throw new IllegalArgumentException("You have no listing with that ID.");
        }

        boolean changed;
        if (newStatus.equals(Product.SOLD)) {
            changed = product.markAsSold();
        } else if (newStatus.equals(Product.AVAILABLE)) {
            changed = product.markAsAvailable();
        } else {
            throw new IllegalArgumentException("Status must be AVAILABLE or SOLD.");
        }
        if (!changed) {
            throw new IllegalArgumentException("That item is already " + newStatus + ".");
        }
    }

    public void viewListings() throws SQLException {
        Product.printList(Product.findBySeller(getUserId()));
    }

    public double getRating() throws SQLException {
        return Review.getAverageRating(getUserId());
    }

    // ---------- Finding sellers (used by buyers) ----------

    /** Returns the sellers whose name contains the keyword (blank keyword = all sellers). */
    public static ArrayList<Seller> searchByName(String keyword) throws SQLException {
        String sql = "SELECT user_id, name, email FROM users "
                + "WHERE user_role = 'SELLER' AND name LIKE ? ORDER BY name";
        ArrayList<Seller> sellers = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sellers.add(new Seller(rs.getInt("user_id"), rs.getString("name"), rs.getString("email")));
                }
            }
        }
        return sellers;
    }

    /** Returns the sellers that a buyer has bought from. */
    public static ArrayList<Seller> findPurchasedBy(int buyerId) throws SQLException {
        String sql = "SELECT DISTINCT u.user_id, u.name, u.email FROM orders o "
                + "JOIN order_items oi ON o.order_id = oi.order_id "
                + "JOIN products p ON oi.product_id = p.product_id "
                + "JOIN users u ON p.seller_id = u.user_id "
                + "WHERE o.buyer_id = ? ORDER BY u.name";
        ArrayList<Seller> sellers = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, buyerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sellers.add(new Seller(rs.getInt("user_id"), rs.getString("name"), rs.getString("email")));
                }
            }
        }
        return sellers;
    }
}
