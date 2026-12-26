
package app;

import item.general_item;
import item.specialized_item;
import item.InvalidExpiryDateException;
import model.Item;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Inventory {

    // MAIN METHOD
    public static void main(String[] args) {

        // POLYMORPHISM
        List<general_item> inventory = new ArrayList<>();

try {
    inventory = InventoryFile.loadInventory();
    System.out.println("Inventory data loaded successfully.");
} catch (Exception e) {
    System.out.println("Error loading inventory: " + e.getMessage());
}

        // OBJECT CREATION
        Scanner sc = new Scanner(System.in);

        try {

            // WHILE LOOP
            while (true) {

                System.out.println("\n------ Inventory Menu ------");
                System.out.println("1. Add Item");
                System.out.println("2. View Inventory");
                System.out.println("3. Update Item");
                System.out.println("4. Delete Item");
                System.out.println("5. Exit");
                System.out.print("Choose an option: ");

                int choice;

                // TRY-CATCH: UNCHECKED EXCEPTION
                try {
                    choice = Integer.parseInt(sc.nextLine().trim());

                } catch (NumberFormatException e) {
                    System.out.println(
                        "Invalid input. Enter a number."
                    );
                    continue;
                }

                // SWITCH STATEMENT
                switch (choice) {

                    // ADD ITEM
                    case 1: {

                        System.out.print("Enter item name: ");
                        String name = sc.nextLine().trim();

                        if (name.isEmpty()) {
                            System.out.println(
                                "Item name cannot be empty."
                            );
                            break;
                        }

                        int quantity;
                        double price;

                        // INPUT VALIDATION
                        try {

                            System.out.print("Enter quantity: ");
                            quantity = Integer.parseInt(
                                sc.nextLine().trim()
                            );

                            if (quantity < 0) {
                                System.out.println(
                                    "Quantity cannot be negative."
                                );
                                break;
                            }

                            System.out.print("Enter price: ");
                            price = Double.parseDouble(
                                sc.nextLine().trim()
                            );

                            if (!Double.isFinite(price) || price < 0) {
                                System.out.println(
                                    "Price must be a valid non-negative number."
                                );
                                break;
                            }

                        } catch (NumberFormatException e) {
                            System.out.println(
                                "Invalid quantity or price. "
                                + "Please enter valid numbers."
                            );
                            break;
                        }

                        System.out.print(
                            "Does this item have an expiry date? (yes/no): "
                        );

                        String answer = sc.nextLine().trim();

                        if (answer.equalsIgnoreCase("yes")) {

                            System.out.print(
                                "Enter expiry date (YYYY-MM-DD): "
                            );

                            try {

                                LocalDate expiryDate = LocalDate.parse(
                                    sc.nextLine().trim()
                                );

                                // CHECKED + UNCHECKED EXCEPTIONS
                                inventory.add(
                                    new specialized_item(
                                        name,
                                        quantity,
                                        price,
                                        expiryDate
                                    )
                                );

                                try {
                                    InventoryFile.saveInventory(inventory);
                                    System.out.println("Item saved successfully to file.");
                                } catch (Exception e) {
                                    System.out.println("Error saving inventory: " + e.getMessage());
                            }

                            } catch (
                                DateTimeParseException
                                | InvalidExpiryDateException
                                | IllegalArgumentException e
                            ) {

                                System.out.println(
                                    "Unable to save item: " + e.getMessage()
                                );
                                System.out.println(
                                    "Please check the item details "
                                    + "and expiry date."
                                );
                            }

                        } else if (answer.equalsIgnoreCase("no")) {

                            try {

                                // OBJECT CREATION
                                inventory.add(
                                    new Item(name, quantity, price)
                                );

                                System.out.println("Item saved.");

                            } catch (IllegalArgumentException e) {

                                // UNCHECKED EXCEPTION
                                System.out.println(
                                    "Unable to save item: " + e.getMessage()
                                );
                            }

                        } else {

                            System.out.println(
                                "Please answer yes or no. Item not saved."
                            );
                        }

                        break;
                    }

                    // VIEW INVENTORY
                    case 2: {

                        if (inventory.isEmpty()) {

                            System.out.println("Inventory is empty.");

                        } else {

                            System.out.println("\nCurrent Inventory:");

                            // ENHANCED FOR LOOP + POLYMORPHISM
                            for (general_item item : inventory) {

                                System.out.println("--------------------");
                                item.displayDetails();
                            }
                        }

                        break;
                    }

                    // UPDATE ITEM
                    case 3: {
                        if (inventory.isEmpty()) {
                            System.out.println("Inventory is empty.");
                            break;
                        }

                        System.out.println("\nSelect an item to update:");

                        for (int i = 0; i < inventory.size(); i++) {
                            System.out.println((i + 1) + ". " + inventory.get(i).getName());
                        }

                        System.out.print("Enter item number: ");
                        int itemNumber;

                        try {
                            itemNumber = Integer.parseInt(sc.nextLine().trim());

                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Enter a number.");
                            break;
                        }

                        if (itemNumber < 1 || itemNumber > inventory.size()) {
                            System.out.println("Invalid item number.");
                            break;
                        }

                        general_item oldItem = inventory.get(itemNumber - 1);

                        System.out.print("Enter new item name: ");
                        String newName = sc.nextLine().trim();

                        if (newName.isEmpty()) {
                        System.out.println("Item name cannot be empty.");
                        break;
                        }

                        int newQuantity;
                        double newPrice;

                        try {
                            System.out.print("Enter new quantity: ");
                            newQuantity = Integer.parseInt(sc.nextLine().trim());

                            if (newQuantity < 0) {
                                System.out.println("Quantity cannot be negative.");
                                break;
                            }

                            System.out.print("Enter new price: ");
                            newPrice = Double.parseDouble(sc.nextLine().trim());

                            if (!Double.isFinite(newPrice) || newPrice < 0) {
                                System.out.println("Invalid price.");
                                break;
                            }

                        } catch (NumberFormatException e) {
                            System.out.println("Invalid quantity or price.");
                            break;
                        }
                        
                        System.out.print("Does this item have an expiry date? (yes/no): ");
                        String answer = sc.nextLine().trim();

                        general_item updatedItem;

                        try {
                            if (answer.equalsIgnoreCase("yes")) {

                                System.out.print("Enter expiry date (YYYY-MM-DD): ");
                                LocalDate expiryDate = LocalDate.parse(sc.nextLine().trim());

                                updatedItem = new specialized_item(
                                    newName, newQuantity, newPrice, expiryDate
                                );

                            } else if (answer.equalsIgnoreCase("no")) {

                                updatedItem = new Item(newName, newQuantity, newPrice);

                            } else {
                                System.out.println("Please answer yes or no.");
                                break;
                            }

                        } catch (Exception e) {
                            System.out.println("Unable to update item: " + e.getMessage());
                            break;
                        }

                        inventory.set(itemNumber - 1, updatedItem);

                        try {
                            InventoryFile.updateInventory(inventory);
                            System.out.println("Item updated successfully!");

                        } catch (Exception e) {
                            System.out.println("Error updating item: " + e.getMessage());
                        }

                    }

                    // DELETE ITEM
                    case 4: {
                        if (inventory.isEmpty()) {
                            System.out.println("Inventory is empty.");
                            break;
                        }

                        System.out.println("\nSelect an item to delete:");

                        for (int i = 0; i < inventory.size(); i++) {
                            System.out.println((i + 1) + ". " + inventory.get(i).getName());
                        }

                        System.out.print("Enter item number: ");

                        int itemNumber;

                        try {
                            itemNumber = Integer.parseInt(sc.nextLine().trim());

                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Enter a number.");
                            break;
                        }

                        if (itemNumber < 1 || itemNumber > inventory.size()) {
                            System.out.println("Invalid item number.");
                            break;
                        }

                        System.out.print("Are you sure you want to delete this item? (yes/no): ");
                        String confirmation = sc.nextLine().trim();

                        if (confirmation.equalsIgnoreCase("yes")) {

                            boolean deleted = InventoryFile.deleteInventory(
                                inventory, itemNumber
                            );

                            if (deleted) {
                                System.out.println("Item deleted successfully!");
                            }

                        } else if (confirmation.equalsIgnoreCase("no")) {

                            System.out.println("Deletion cancelled.");

                        } else {

                            System.out.println("Please answer yes or no.");
                        }
                    }

                    // EXIT
                    case 5:
                        System.out.println("Successfully exited.");
                        return;

                    // DEFAULT CASE
                    default:
                        System.out.println(
                            "Invalid choice. Select between 1 and 3."
                        );
                }
            }

        } catch (Exception e) {

            // CATCH: HANDLE UNEXPECTED EXCEPTIONS
            System.out.println(
                "An unexpected error occurred: " + e.getMessage()
            );

        } finally {

            // FINALLY: ALWAYS CLOSE SCANNER WHEN LEAVING THE TRY BLOCK
            sc.close();
            System.out.println("Input resource closed.");
        }
    }
}
