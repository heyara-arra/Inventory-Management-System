
package item;

// ABSTRACTION
public abstract class general_item {

    // ENCAPSULATION
    private String name;
    private int quantity;
    private double price;

    // CONSTRUCTOR
    public general_item(String name, int quantity, double price) {
        setName(name);
        setQuantity(quantity);
        setPrice(price);
    }

    // GETTERS
    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    // SETTERS + UNCHECKED EXCEPTION
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Item name cannot be empty."
            );
        }

        this.name = name.trim();
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Quantity cannot be negative."
            );
        }

        this.quantity = quantity;
    }

    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                "Price must be a valid non-negative number."
            );
        }

        this.price = price;
    }

    // ABSTRACT METHOD
    public abstract void displayDetails();
}
