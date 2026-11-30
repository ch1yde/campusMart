package src;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/** An item that a seller lists for sale. */
public class Product {

    public static final String AVAILABLE = "AVAILABLE";
    public static final String SOLD = "SOLD";
    public static final String[] CATEGORIES = {"Uniforms", "Books", "School Supplies", "Electronics", "Others"};

    // Every query that creates Products starts with this SELECT so the columns always match.
    private static final String BASE_SELECT =
            "SELECT p.product_id, p.seller_id, u.name AS seller_name, p.name, p.description, "
            + "p.price, p.category, p.photo_path, p.status "
            + "FROM products p JOIN users u ON p.seller_id = u.user_id ";

    private int productId;
    private int sellerId;
    private String sellerName;
    private String name;
    private String description;
    private double price;
    private String category;
    private String photoPath;
    private String status;

    public Product(int productId, int sellerId, String sellerName, String name, String description,
                   double price, String category, String photoPath, String status) {
        this.productId = productId;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.photoPath = photoPath;
        this.status = status;
    }

    public int getProductId() {
        return productId;
    }

    public int getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public String getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status.equals(AVAILABLE);
    }

    // ---------- Display ----------

    public void displayDetails() {
        String descriptionText = description;
        if (descriptionText.isEmpty()) {
            descriptionText = "(none)";
        }
        String photoText = photoPath;
        if (photoText.isEmpty()) {
            photoText = "(none)";
        }

        System.out.println("--------------------------------------");
        System.out.println("Name       : " + name);
        System.out.println("Category   : " + category);
        System.out.println("Price      : PHP " + String.format("%.2f", price));
        System.out.println("Status     : " + status);
        System.out.println("Seller     : " + sellerName);
        System.out.println("Photo      : " + photoText);
        System.out.println("Description: " + descriptionText);
        System.out.println("--------------------------------------");
    }

    /** A one-line description used in lists. */
    public String getSummary() {
        return name + " | " + category + " | PHP " + String.format("%.2f", price)
                + " | Seller: " + sellerName + " | " + status;
    }

    public static void printList(ArrayList<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        for (Product p : products) {
            System.out.println(p.getSummary());
        }
    }

    // ---------- Status changes ----------

    /** Marks the item as SOLD. Returns false if it was already sold. */
    public boolean markAsSold() throws SQLException {
        return changeStatus(SOLD, AVAILABLE);
    }

    /** Puts the item back on sale. Returns false if it was already available. */
    public boolean markAsAvailable() throws SQLException {
        return changeStatus(AVAILABLE, SOLD);
    }

    private boolean changeStatus(String newStatus, String requiredCurrentStatus) throws SQLException {
        String sql = "UPDATE products SET status = ? WHERE product_id = ? AND status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, productId);
            ps.setString(3, requiredCurrentStatus);
            int rowsChanged = ps.executeUpdate();
            return rowsChanged > 0;
        }
    }

    // ---------- Validation ----------

    /** Checks the listing details before saving. Throws an exception if something is wrong. */
    public static void validate(String name, String description, double price,
                                String category, String photoPath) {
        if (name.isEmpty() || name.length() > 100) {
            throw new IllegalArgumentException("Item name must be 1 to 100 characters.");
        }
        if (description.length() > 500) {
            throw new IllegalArgumentException("Description can be at most 500 characters.");
        }
        if (!(price > 0 && price <= 99999999.99)) {
            throw new IllegalArgumentException("Price must be greater than 0.");
        }
        boolean validCategory = false;
        for (String c : CATEGORIES) {
            if (c.equals(category)) {
                validCategory = true;
            }
        }
        if (!validCategory) {
            throw new IllegalArgumentException("Please choose a valid category.");
        }
        if (photoPath.length() > 255) {
            throw new IllegalArgumentException("Photo path can be at most 255 characters.");
        }
    }

    // ---------- Database lookups ----------

    /** Returns the product with this ID, or null if there is none. */
    public static Product findById(int productId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromResultSet(rs);
                }
                return null;
            }
        }
    }

    /** Returns the AVAILABLE items whose name contains the keyword (blank keyword = all items). */
    public static ArrayList<Product> searchByName(String keyword) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.status = 'AVAILABLE' AND p.name LIKE ? "
                + "ORDER BY p.product_id DESC";
        ArrayList<Product> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(fromResultSet(rs));
                }
            }
        }
        return results;
    }

    /** Returns every item of one seller (sold and unsold). */
    public static ArrayList<Product> findBySeller(int sellerId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.seller_id = ? ORDER BY p.product_id DESC";
        ArrayList<Product> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(fromResultSet(rs));
                }
            }
        }
        return results;
    }

    /** Turns the current row of a query result into a Product object. */
    static Product fromResultSet(ResultSet rs) throws SQLException {
        String description = rs.getString("description");
        if (description == null) {
            description = "";
        }
        String photoPath = rs.getString("photo_path");
        if (photoPath == null) {
            photoPath = "";
        }
        return new Product(rs.getInt("product_id"), rs.getInt("seller_id"), rs.getString("seller_name"),
                rs.getString("name"), description, rs.getDouble("price"), rs.getString("category"),
                photoPath, rs.getString("status"));
    }
}
