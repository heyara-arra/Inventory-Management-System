
package model;

import item.general_item;
import item.InvalidExpiryDateException;
import java.time.LocalDate;

// INHERITANCE
public class Item extends general_item {

    // ENCAPSULATION
    private LocalDate expiryDate;

    // CONSTRUCTOR OVERLOADING: No expiry date
    public Item(String name, int quantity, double price) {
        super(name, quantity, price);
        this.expiryDate = null;
    }

    // CONSTRUCTOR OVERLOADING: With expiry date
    public Item(
            String name,
            int quantity,
            double price,
            LocalDate expiryDate)
            throws InvalidExpiryDateException {

        super(name, quantity, price);
        this.expiryDate = validateExpiryDate(expiryDate);
    }

    // CHECKED EXCEPTION VALIDATION
    private static LocalDate validateExpiryDate(LocalDate date)
            throws InvalidExpiryDateException {

        if (date == null) {
            throw new InvalidExpiryDateException(
                "Expiry date cannot be null."
            );
        }

        return date;
    }

    // GETTER
    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    // SETTER + THROWS
    public void setExpiryDate(LocalDate expiryDate)
            throws InvalidExpiryDateException {

        this.expiryDate = validateExpiryDate(expiryDate);
    }

    // METHOD OVERRIDING
    @Override
    public void displayDetails() {
        System.out.println("Name: " + getName());
        System.out.println("Quantity: " + getQuantity());
        System.out.println("Price: " + getPrice());

        if (expiryDate != null) {
            System.out.println("Expiry Date: " + expiryDate);
        } else {
            System.out.println("Expiry Date: Not applicable");
        }
    }

    // METHOD OVERRIDING
    @Override
    public String toString() {
        return getName()
                + " - Qty: " + getQuantity()
                + " - Price: " + getPrice()
                + " - Expiry Date: "
                + (expiryDate == null ? "N/A" : expiryDate);
    }
}
