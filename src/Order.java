package src;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** A finished purchase. Placing an order marks every item in it as SOLD. */
public class Order {

    private int orderId;
    private String orderDate;
    private ArrayList<Product> items;

    private Order(int orderId, String orderDate, ArrayList<Product> items) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.items = items;
    }

    public double computeTotal() {
        double total = 0;
        for (Product item : items) {
            total = total + item.getPrice();
        }
        return total;
    }

    /** Returns the order as text, ready to print. */
    public String getOrderDetails() {
        String text = "Order #" + orderId + " | " + orderDate + "\n";
        for (Product item : items) {
            text = text + "   - " + item.getName() + " (Seller: " + item.getSellerName() + ")  PHP "
                    + String.format("%.2f", item.getPrice()) + "\n";
        }
        text = text + "   Total: PHP " + String.format("%.2f", computeTotal());
        return text;
    }

    /** Saves a new order for the items in the cart and returns it. */
    public static Order place(int buyerId, ArrayList<Product> cartItems) throws SQLException {
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        // Step 1: check every item again in the database, in case someone else bought it.
        ArrayList<Product> latestItems = new ArrayList<>();
        double total = 0;
        for (Product item : cartItems) {
            Product latest = Product.findById(item.getProductId());
            if (latest == null || !latest.isAvailable()) {
                throw new IllegalArgumentException("\"" + item.getName() + "\" is no longer available. "
                        + "Remove it from your cart and try again.");
            }
            latestItems.add(latest);
            total = total + latest.getPrice();
        }

        try (Connection conn = DBConnection.getConnection()) {
            // Step 2: save the order itself and get the new order number.
            int orderId;
            String orderSql = "INSERT INTO orders (buyer_id, total_amount) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, buyerId);
                ps.setDouble(2, total);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    orderId = keys.getInt(1);
                }
            }

            // Step 3: save each item of the order and mark it as SOLD.
            String itemSql = "INSERT INTO order_items (order_id, product_id, price) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                for (Product item : latestItems) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, item.getProductId());
                    ps.setDouble(3, item.getPrice());
                    ps.executeUpdate();
                    item.markAsSold();
                }
            }
        }

        // The newest order comes first in the list, so that is the one we just saved.
        ArrayList<Order> orders = findByBuyer(buyerId);
        return orders.get(0);
    }

    /** Returns all orders of a buyer, newest first. */
    public static ArrayList<Order> findByBuyer(int buyerId) throws SQLException {
        ArrayList<Order> orders = new ArrayList<>();
        String orderSql = "SELECT order_id, DATE_FORMAT(order_date, '%Y-%m-%d %H:%i') AS date_text "
                + "FROM orders WHERE buyer_id = ? ORDER BY order_id DESC";
        // The price comes from order_items, so the order keeps the price paid at checkout.
        String itemSql = "SELECT p.product_id, p.seller_id, u.name AS seller_name, p.name, p.description, "
                + "oi.price AS price, p.category, p.photo_path, p.status "
                + "FROM order_items oi "
                + "JOIN products p ON oi.product_id = p.product_id "
                + "JOIN users u ON p.seller_id = u.user_id "
                + "WHERE oi.order_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(orderSql)) {
                ps.setInt(1, buyerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.add(new Order(rs.getInt("order_id"), rs.getString("date_text"),
                                new ArrayList<Product>()));
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                for (Order order : orders) {
                    ps.setInt(1, order.orderId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            order.items.add(Product.fromResultSet(rs));
                        }
                    }
                }
            }
        }
        return orders;
    }
}
