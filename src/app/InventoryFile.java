
package app;

import item.general_item;
import item.specialized_item;
import item.InvalidExpiryDateException;
import model.Item;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InventoryFile {

    // FILE HANDLING: FILE NAME
    private static final String FILE_NAME = "inventory.txt";

    // WRITE: SAVE INVENTORY TO TEXT FILE
    public static void saveInventory(List<general_item> inventory)
            throws IOException {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (general_item item : inventory) {

                if (item instanceof specialized_item) {

                    specialized_item special =
                            (specialized_item) item;

                    writer.write(
                        special.getName() + "|" +
                        special.getQuantity() + "|" +
                        special.getPrice() + "|" +
                        special.getExpiryDate()
                    );

                } else if (item instanceof Item) {

                    Item normal = (Item) item;

                    writer.write(
                        normal.getName() + "|" +
                        normal.getQuantity() + "|" +
                        normal.getPrice() + "|"
                    );
                }

                writer.newLine();
            }
        }
    }

    // READ: LOAD INVENTORY FROM TEXT FILE
    public static List<general_item> loadInventory()
        throws IOException, InvalidExpiryDateException {
        List<general_item> inventory = new ArrayList<>();

        File file = new File(FILE_NAME);

        // CHECK IF FILE EXISTS
        if (!file.exists()) {
            file.createNewFile();
            return inventory;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                String name = data[0];
                int quantity = Integer.parseInt(data[1]);
                double price = Double.parseDouble(data[2]);

                if (!data[3].isEmpty()) {

                    LocalDate expiryDate =
                            LocalDate.parse(data[3]);

                    inventory.add(
                        new specialized_item(
                            name, quantity, price, expiryDate
                        )
                    );

                } else {

                    inventory.add(
                        new Item(name, quantity, price)
                    );
                }
            }
        }

            return inventory;
}

// UPDATE: SAVE CHANGES TO INVENTORY FILE
public static void updateInventory(List<general_item> inventory)
        throws IOException {

    saveInventory(inventory);
}
// DELETE: REMOVE ITEM FROM INVENTORY FILE
public static boolean deleteInventory(
        List<general_item> inventory, int itemNumber)
        throws IOException {

    if (itemNumber < 1 || itemNumber > inventory.size()) {
        return false;
    }

    inventory.remove(itemNumber - 1);

    saveInventory(inventory);

    return true;
}
}