package inventory;

import inventory.repository.FileProductRepository;
import inventory.repository.ProductRepository;
import inventory.service.InventoryService;
import inventory.ui.ConsoleUI;

/**
 * Entry point for the Inventory Management System.
 *
 * Run:
 *   javac -d out $(find src -name "*.java")
 *   java -cp out inventory.Main
 */
public class Main {

    public static void main(String[] args) {
        // Wire up dependencies (manual DI – no frameworks needed)
        ProductRepository repository = new FileProductRepository("inventory_data.ser");
        InventoryService  service    = new InventoryService(repository);

        // Seed demo data on first run
        if (service.getTotalProductCount() == 0) seedDemoData(service);

        // Start the console UI
        ConsoleUI ui = new ConsoleUI(service);
        ui.start();
    }

    /**
     * Populates a realistic set of sample products so the application is
     * immediately usable without manual data entry.
     */
    private static void seedDemoData(InventoryService service) {
        System.out.println("\n[INFO] First run detected – seeding demo data...\n");

        // Electronics
        service.addProduct("Samsung 4K Smart TV 55\"", "Electronics",  45999.00, 12, 3, "Samsung India",  "UHD HDR Smart TV with built-in apps");
        service.addProduct("Apple iPhone 15",           "Electronics",  79999.00,  8, 2, "Apple India",    "A16 Bionic chip, Dynamic Island");
        service.addProduct("Sony WH-1000XM5 Headphones","Electronics",  29999.00,  4, 3, "Sony India",     "Industry-leading noise cancellation");
        service.addProduct("Logitech MX Master 3S",     "Electronics",   8499.00, 25, 5, "Logitech",       "Precision wireless mouse");

        // Clothing
        service.addProduct("Men's Linen Shirt – M",     "Clothing",      1299.00, 50, 10, "FabIndia",      "Breathable cotton-linen blend");
        service.addProduct("Women's Kurta Set",          "Clothing",      2199.00, 35, 8,  "Biba",          "Ethnic festive collection");
        service.addProduct("Nike Running Shoes – 9",    "Clothing",      7499.00,  2, 5,  "Nike India",    "React foam cushioning – LOW STOCK");

        // Groceries
        service.addProduct("Tata Salt 1kg",              "Groceries",       20.00, 200, 30, "Tata Consumer", "Iodised table salt");
        service.addProduct("Amul Gold Milk 500ml",       "Groceries",       32.00,   0, 20, "Amul",          "Full-cream milk – OUT OF STOCK");
        service.addProduct("Basmati Rice 5kg",           "Groceries",      350.00, 100, 15, "India Gate",    "Premium aged basmati");

        // Stationery
        service.addProduct("Classmate Notebook Pack",   "Stationery",      199.00, 80, 10, "ITC",           "Pack of 6 – 200 pages each");
        service.addProduct("Parker Pen Set",             "Stationery",      699.00, 15,  5, "Parker",        "Ballpoint & roller ball combo");

        System.out.println("[INFO] Demo data seeded successfully.\n");
    }
}
