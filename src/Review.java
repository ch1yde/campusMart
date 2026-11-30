package src;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** A buyer's rating (1 to 5) and comment about a seller. */
public class Review {

    private int reviewerId;
    private int sellerId;
    private int rating;
    private String comment;

    public Review(int reviewerId, int sellerId, int rating, String comment) {
        this.reviewerId = reviewerId;
        this.sellerId = sellerId;
        this.rating = rating;
        this.comment = comment.trim();
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    /** Saves the review after checking the rules. */
    public void submitReview() throws SQLException {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be from 1 to 5.");
        }
        if (comment.length() > 255) {
            throw new IllegalArgumentException("Comment can be at most 255 characters.");
        }

        // Rule 1: the buyer must have bought something from this seller.
        String boughtSql = "SELECT 1 FROM orders o "
                + "JOIN order_items oi ON o.order_id = oi.order_id "
                + "JOIN products p ON oi.product_id = p.product_id "
                + "WHERE o.buyer_id = ? AND p.seller_id = ?";
        if (!rowExists(boughtSql)) {
            throw new IllegalArgumentException("You can only review sellers you have bought from.");
        }

        // Rule 2: only one review per buyer for each seller.
        String reviewedSql = "SELECT 1 FROM reviews WHERE reviewer_id = ? AND seller_id = ?";
        if (rowExists(reviewedSql)) {
            throw new IllegalArgumentException("You have already reviewed this seller.");
        }

        String insertSql = "INSERT INTO reviews (reviewer_id, seller_id, rating, comment_text) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setInt(1, reviewerId);
            ps.setInt(2, sellerId);
            ps.setInt(3, rating);
            ps.setString(4, comment);
            ps.executeUpdate();
        }
    }

    /** Runs a query that takes (reviewerId, sellerId) and tells whether it found any row. */
    private boolean rowExists(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewerId);
            ps.setInt(2, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Returns the average rating of a seller, or 0 if there are no reviews yet. */
    public static double getAverageRating(int sellerId) throws SQLException {
        String sql = "SELECT AVG(rating) AS avg_rating FROM reviews WHERE seller_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble("avg_rating");
            }
        }
    }

    /** Returns text such as "4.5/5 from 2 review(s)" or "No ratings yet". */
    public static String getRatingSummary(int sellerId) throws SQLException {
        String sql = "SELECT AVG(rating) AS avg_rating, COUNT(*) AS total FROM reviews WHERE seller_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int total = rs.getInt("total");
                if (total == 0) {
                    return "No ratings yet";
                }
                return String.format("%.1f/5 from %d review(s)", rs.getDouble("avg_rating"), total);
            }
        }
    }

    /** Prints the rating summary and every review of a seller. */
    public static void displayReviews(int sellerId, String sellerName) throws SQLException {
        System.out.println("Reviews for " + sellerName + " - " + getRatingSummary(sellerId));

        String sql = "SELECT u.name, r.rating, r.comment_text "
                + "FROM reviews r JOIN users u ON r.reviewer_id = u.user_id "
                + "WHERE r.seller_id = ? ORDER BY r.review_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String line = "  " + rs.getInt("rating") + "/5 by " + rs.getString("name");
                    String text = rs.getString("comment_text");
                    if (text != null && !text.isEmpty()) {
                        line = line + " - " + text;
                    }
                    System.out.println(line);
                }
            }
        }
    }
}
