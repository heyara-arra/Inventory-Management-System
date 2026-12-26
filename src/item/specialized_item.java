
package item;

import java.time.LocalDate;

// INHERITANCE
public class specialized_item extends general_item {

    // ENCAPSULATION
    private LocalDate expiryDate;

    // CONSTRUCTOR + CHECKED EXCEPTION
    public specialized_item(
            String name,
            int quantity,
            double price,
            LocalDate expiryDate)
            throws InvalidExpiryDateException {

        super(name, quantity, price);
        this.expiryDate = validateExpiryDate(expiryDate);
    }

    // THROW + CHECKED EXCEPTION
    private static LocalDate validateExpiryDate(LocalDate date)
            throws InvalidExpiryDateException {

        if (date == null) {
            throw new InvalidExpiryDateException(
                "Expiry date is required for this item."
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
        System.out.println("Expiry Date: " + expiryDate);
    }
}
