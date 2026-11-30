package src;
import java.util.ArrayList;

/** A buyer's shopping cart. It is kept in memory until the buyer places an order. */
public class Cart {

    private ArrayList<Product> items = new ArrayList<>();

    public void addItem(Product product) {
        if (!product.isAvailable()) {
            throw new IllegalArgumentException("That item has already been sold.");
        }
        for (Product item : items) {
            if (item.getProductId() == product.getProductId()) {
                throw new IllegalArgumentException("That item is already in your cart.");
            }
        }
        items.add(product);
    }

    public void removeItem(Product product) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProductId() == product.getProductId()) {
                items.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException("That item is not in your cart.");
    }

    public double computeTotal() {
        double total = 0;
        for (Product item : items) {
            total = total + item.getPrice();
        }
        return total;
    }

    public void clearCart() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Returns a copy of the list, so other classes cannot change the cart directly. */
    public ArrayList<Product> getItems() {
        return new ArrayList<Product>(items);
    }

    public void displayCart() {
        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        for (Product item : items) {
            System.out.println(item.getSummary());
        }
        System.out.println("Total: PHP " + String.format("%.2f", computeTotal()));
    }
}
