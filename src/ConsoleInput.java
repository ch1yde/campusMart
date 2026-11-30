package src;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

/** Helper methods for reading from the keyboard and for picking an item from a numbered list. */
public class ConsoleInput {

    private static Scanner scanner = new Scanner(System.in);

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Keeps asking until the user types a whole number. */
    public static int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /** Keeps asking until the user types a number. */
    public static double readDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    /** Shows the categories and returns the chosen one. If optional, pressing Enter returns "". */
    public static String readCategory(boolean optional) {
        while (true) {
            System.out.println("Categories:");
            for (int i = 0; i < Product.CATEGORIES.length; i++) {
                System.out.println("  " + (i + 1) + ". " + Product.CATEGORIES[i]);
            }
            String text;
            if (optional) {
                text = readLine("Category number (press Enter to skip): ");
                if (text.isEmpty()) {
                    return "";
                }
            } else {
                text = readLine("Category number: ");
            }

            try {
                int number = Integer.parseInt(text);
                if (number >= 1 && number <= Product.CATEGORIES.length) {
                    return Product.CATEGORIES[number - 1];
                }
            } catch (NumberFormatException e) {
                // not a number, so the message below is shown
            }
            System.out.println("Invalid category number.");
        }
    }

    /** Shows a numbered list of products. Returns the chosen one, or null if empty or cancelled. */
    public static Product chooseProduct(ArrayList<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No matching items found.");
            return null;
        }
        for (int i = 0; i < products.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + products.get(i).getSummary());
        }
        while (true) {
            int number = readInt("Pick a number (0 to cancel): ");
            if (number == 0) {
                return null;
            }
            if (number >= 1 && number <= products.size()) {
                return products.get(number - 1);
            }
            System.out.println("Invalid number.");
        }
    }

    /** Shows a numbered list of sellers with their ratings. Returns the chosen one, or null. */
    public static Seller chooseSeller(ArrayList<Seller> sellers) throws SQLException {
        if (sellers.isEmpty()) {
            System.out.println("No matching sellers found.");
            return null;
        }
        for (int i = 0; i < sellers.size(); i++) {
            Seller seller = sellers.get(i);
            System.out.println("  " + (i + 1) + ". " + seller.getName()
                    + " - " + Review.getRatingSummary(seller.getUserId()));
        }
        while (true) {
            int number = readInt("Pick a number (0 to cancel): ");
            if (number == 0) {
                return null;
            }
            if (number >= 1 && number <= sellers.size()) {
                return sellers.get(number - 1);
            }
            System.out.println("Invalid number.");
        }
    }
}
