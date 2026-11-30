// Spending tracker
// A command-line tool that tracks your purchases by category.

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    // The program starts here: load saved purchases, greet the user, then show the menu.
    public static void main(String[] args) {


        // One list for purchases and one for category names, so a category can exist even before purchases are made.
        ArrayList<Purchase> purchases = new ArrayList<>();
        ArrayList<String> categories = new ArrayList<>();

        // Load saved purchases from purchases.csv, read back the purchases and load them up if purchases.csv exists.
        try {
            Scanner fileReader = new Scanner(new File("purchases.csv"));

            // Each line looks like 2026-11-25, Food, 12.5, so splitting at ", " gives the date, category, and amount.
            while (fileReader.hasNextLine()) {
                String[] parts = fileReader.nextLine().split(", ");
                LocalDate date = LocalDate.parse(parts[0]);
                String category = parts[1];
                double amount = Double.parseDouble(parts[2]);
                purchases.add(new Purchase(amount, category, date));

                // Make sure each purchase's category is in the categories list, so the totals can show it.
                if (!categories.contains(category)) {
                    categories.add(category);
                }
            }

            fileReader.close();
            System.out.println("Loaded " + purchases.size() + " saved purchases.");
        } catch (FileNotFoundException e) {
            // No file yet, so start with no purchases. This would happen if it is the first time running.
            System.out.println("No saved purchases yet.");
        }


        System.out.println("Welcome to HL's Spending Tracker!");

        // Keep showing the menu until option 5 sets this to false.
        boolean running = true;

        while (running) {

            // Show the menu options after being welcomed
            System.out.println();
            System.out.println("1. Add a purchase");
            System.out.println("2. Add a category");
            System.out.println("3. View totals");
            System.out.println("4. View top category");
            System.out.println("5. Quit");


            // Read the choice as text instead of a number, so typing letters goes to the else instead of crashing.
            String choice = IO.readln("Choose an option: ");


            // Do what the user picked
            if (choice.equals("1")) {
                // If the amount or date is typed wrong, show a message that the format is messed up instead of entirely crashing.
                try {
                    // parseDouble fails on text like abc, which jumps down to the NumberFormatException catch.
                    String amountText = IO.readln("Amount: ");
                    double amount = Double.parseDouble(amountText);

                    // Ask what the purchase was for
                    String category = IO.readln("Category: ");

                    // The file splits each line at commas, so a comma would break loading. A blank name will not have a name in totals.
                    if (category.isBlank() || category.contains(",")) {
                        System.out.println("A category can't be empty or have a comma, so the purchase was not added.");
                        continue;
                    }

                    // Make the category if it's new, so the user doesn't have to use option 2 first.
                    if (!categories.contains(category)) {
                        categories.add(category);
                    }

                    // Java expects YYYY-MM-DD by default, so DateTimeFormatter lets the user type MM-DD-YYYY instead.
                    String dateText = IO.readln("Date (MM-DD-YYYY): ");
                    DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MM-dd-yyyy");
                    LocalDate date = LocalDate.parse(dateText, dateFormat);

                    // If we are at this point, the amount, category, and date were all OK, so the purchase gets added.
                    Purchase purchase = new Purchase(amount, category, date);
                    purchases.add(purchase);
                    System.out.println("Purchase added! Total purchases: " + purchases.size());
                } catch (NumberFormatException e) {
                    System.out.println("That amount is not a number, so the purchase was not added.");
                } catch (DateTimeParseException e) {
                    System.out.println("That date isn't right, so the purchase was not added.");
                }


            } else if (choice.equals("2")) {
                // Ask for the new category's name
                String newCategory = IO.readln("New category name: ");

                // Add the category only if the name is OK and it isn't already in the list, so it is not in the totals twice.
                if (newCategory.isBlank() || newCategory.contains(",")) {
                    System.out.println("A category can't be empty or have a comma.");
                } else if (categories.contains(newCategory)) {
                    System.out.println(newCategory + " already exists.");
                } else {
                    categories.add(newCategory);
                    System.out.println("Added category: " + newCategory);
                }


            } else if (choice.equals("3")) {
                // Get today's date so it knows which month to get information on.
                LocalDate today = LocalDate.now();
                // minusMonths(1) goes back a month. Works for January and goes back to December of last year.
                LocalDate lastMonth = today.minusMonths(1);

                System.out.println("Spending this month:");

                // Go through every purchase in each category and add all of them up.
                for (String category : categories) {
                    double total = monthTotal(purchases, category, today);
                    double lastTotal = monthTotal(purchases, category, lastMonth);

                    // %.2f always shows two decimals, so 12.5 prints as $12.50
                    System.out.println(category + ": $" + String.format("%.2f", total) + " (last month: $" + String.format("%.2f", lastTotal) + ")");
                }


            } else if (choice.equals("4")) {

                showTopCategory(purchases, categories);

            } else if (choice.equals("5")) {

                // Save when quitting, so the purchases are still there the next time the program starts.
                savePurchases(purchases);

                System.out.println("Goodbye!");
                running = false;
            } else {
                System.out.println("Please pick 1, 2, 3, 4, or 5.");
            }
        }
    }

    // Options 3 and 4 both need a category's total for one month, so the loop is written once here instead of twice.
    public static double monthTotal(ArrayList<Purchase> purchases, String category, LocalDate month) {
        double total = 0;

        for (Purchase purchase : purchases) {
            LocalDate date = purchase.getDate();

            // Check the year too, so the previous year's purchase in a November does not count towards this November.
            boolean sameCategory = purchase.getCategory().equals(category);
            boolean sameMonth = date.getMonthValue() == month.getMonthValue();
            boolean sameYear = date.getYear() == month.getYear();

            if (sameCategory && sameMonth && sameYear) {
                total = total + purchase.getAmount();
            }
        }

        return total;

    }

    public static void savePurchases(ArrayList<Purchase> purchases) {
        try {
            PrintWriter writer = new PrintWriter("purchases.csv");

            // Write one line for each purchase added including date, category, and price. Ex: (2026-11-28, Food, 12.50)
            for (Purchase purchase : purchases) {
                writer.println(purchase.getDate() + ", " + purchase.getCategory() + ", " + purchase.getAmount());
            }

            writer.close();
            System.out.println("Saved " + purchases.size() + " purchases.");
        } catch (FileNotFoundException e) {
            // If the file can't be made, tell the user instead of completely crashing
            System.out.println("Couldn't save purchases.csv.");
        }
    }

    public static void showTopCategory(ArrayList<Purchase> purchases, ArrayList<String> categories) {
        // Get today's date so we know what month it is right now
        LocalDate today = LocalDate.now();

        // Start with no top category and $0, and replace them every time a bigger total shows up.
        String topCategory = "";
        double topTotal = 0;

        for (String category : categories) {
            double total = monthTotal(purchases, category, today);

            // If this category spent more than the biggest one so far, this category becomes the new top
            // Using > instead of >= means if two categories tie, the one that came first stays on top.
            if (total > topTotal) {
                topCategory = category;
                topTotal = total;
            }
        }

        // topCategory is empty if no category had any spending.
        if (topCategory.equals("")) {
            System.out.println("No spending this month yet.");
        } else {
            System.out.println("Top category: " + topCategory + " ($" + String.format("%.2f", topTotal) + ")");
        }
    }
}

// One purchase. It holds how much, what category, and when it was purchased.
class Purchase {

    private double amount;
    private String category;
    private LocalDate date;

    public Purchase (double amount, String category, LocalDate date) {
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // The fields are private, so these methods let the rest of the program read them.
    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }
}

