package src;
import java.sql.SQLException;
import java.util.ArrayList;

/** A student who searches for items, fills a cart, places orders, and rates sellers. */
public class Buyer extends User {

    private Cart cart = new Cart();

    public Buyer(int userId, String name, String email) {
        super(userId, name, email);
    }

    // ---------- Menu ----------

    @Override
    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== BUYER MENU (" + getName() + ") ===");
            System.out.println("1. Search items");
            System.out.println("2. View item details");
            System.out.println("3. Add item to cart");
            System.out.println("4. View cart");
            System.out.println("5. Remove item from cart");
            System.out.println("6. Place order");
            System.out.println("7. View order history");
            System.out.println("8. Rate a seller");
            System.out.println("9. View a seller's reviews");
            System.out.println("0. Log out");
            int choice = ConsoleInput.readInt("Choose: ");

            try {
                switch (choice) {
                    case 1:
                        searchMenu();
                        break;
                    case 2:
                        viewProductMenu();
                        break;
                    case 3:
                        addToCartMenu();
                        break;
                    case 4:
                        cart.displayCart();
                        break;
                    case 5:
                        removeFromCartMenu();
                        break;
                    case 6:
                        placeOrderMenu();
                        break;
                    case 7:
                        viewOrderHistory();
                        break;
                    case 8:
                        rateSellerMenu();
                        break;
                    case 9:
                        viewSellerReviewsMenu();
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

    /** Searches by name and category and prints the results. */
    private void searchMenu() throws SQLException {
        String keyword = ConsoleInput.readLine("Search by name (press Enter for all items): ");
        String category = ConsoleInput.readCategory(true);

        ArrayList<Product> results;
        if (category.isEmpty()) {
            results = searchProduct(keyword);
        } else {
            results = searchProduct(keyword, category);
        }
        Product.printList(results);
    }

    /** Asks for a search word, shows the matches, and lets the buyer pick one. Returns null if cancelled. */
    private Product searchAndPickProduct() throws SQLException {
        String keyword = ConsoleInput.readLine("Search item name (press Enter for all items): ");
        return ConsoleInput.chooseProduct(searchProduct(keyword));
    }

    private void viewProductMenu() throws SQLException {
        Product product = searchAndPickProduct();
        if (product == null) {
            return;
        }
        product.displayDetails();
        System.out.println("Seller rating: " + Review.getRatingSummary(product.getSellerId()));
    }

    private void addToCartMenu() throws SQLException {
        Product product = searchAndPickProduct();
        if (product == null) {
            return;
        }
        addToCart(product);
        System.out.println("Added to cart: " + product.getName());
    }

    private void removeFromCartMenu() {
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        System.out.println("Your cart:");
        Product product = ConsoleInput.chooseProduct(cart.getItems());
        if (product == null) {
            return;
        }
        cart.removeItem(product);
        System.out.println("Removed from cart: " + product.getName());
    }

    private void placeOrderMenu() throws SQLException {
        Order order = placeOrder();
        System.out.println("Order placed successfully!");
        System.out.println(order.getOrderDetails());
    }

    private void rateSellerMenu() throws SQLException {
        ArrayList<Seller> sellers = Seller.findPurchasedBy(getUserId());
        if (sellers.isEmpty()) {
            System.out.println("You have not bought from any seller yet, so there is no one to rate.");
            return;
        }
        System.out.println("Sellers you have bought from:");
        Seller seller = ConsoleInput.chooseSeller(sellers);
        if (seller == null) {
            return;
        }
        int rating = ConsoleInput.readInt("Rating (1-5): ");
        String comment = ConsoleInput.readLine("Comment (optional): ");
        rateSeller(seller.getUserId(), rating, comment);
        System.out.println("Thank you! Your review of " + seller.getName() + " was saved.");
    }

    private void viewSellerReviewsMenu() throws SQLException {
        String keyword = ConsoleInput.readLine("Search seller name (press Enter for all sellers): ");
        Seller seller = ConsoleInput.chooseSeller(Seller.searchByName(keyword));
        if (seller == null) {
            return;
        }
        Review.displayReviews(seller.getUserId(), seller.getName());
    }

    // ---------- Actions ----------

    /** Search by name only (overloaded method). */
    public ArrayList<Product> searchProduct(String keyword) throws SQLException {
        return Product.searchByName(keyword);
    }

    /** Search by name and category (overloaded method). */
    public ArrayList<Product> searchProduct(String keyword, String category) throws SQLException {
        ArrayList<Product> matches = new ArrayList<>();
        for (Product p : Product.searchByName(keyword)) {
            if (p.getCategory().equals(category)) {
                matches.add(p);
            }
        }
        return matches;
    }

    public void addToCart(Product product) {
        cart.addItem(product);
    }

    public Order placeOrder() throws SQLException {
        Order order = Order.place(getUserId(), cart.getItems());
        cart.clearCart();
        return order;
    }

    public void viewOrderHistory() throws SQLException {
        ArrayList<Order> orders = Order.findByBuyer(getUserId());
        if (orders.isEmpty()) {
            System.out.println("You have no orders yet.");
            return;
        }
        for (Order order : orders) {
            System.out.println(order.getOrderDetails());
            System.out.println();
        }
    }

    public void rateSeller(int sellerId, int rating, String comment) throws SQLException {
        Review review = new Review(getUserId(), sellerId, rating, comment);
        review.submitReview();
    }
}
