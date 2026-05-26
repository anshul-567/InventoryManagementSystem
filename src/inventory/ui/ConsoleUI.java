package inventory.ui;

import inventory.model.Product;
import inventory.model.StockAlert;
import inventory.service.InventoryService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Text-based console interface for the Inventory Management System.
 * Handles all user interaction and delegates to {@link InventoryService}.
 */
public class ConsoleUI {

    // ANSI colour codes
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String RED    = "\u001B[31m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN   = "\u001B[36m";
    private static final String BLUE   = "\u001B[34m";

    private final InventoryService service;
    private final Scanner          scanner;

    public ConsoleUI(InventoryService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // ================================================================= MAIN LOOP

    public void start() {
        printBanner();
        checkAndPrintAlerts();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice");
            switch (choice) {
                case 1  -> addProduct();
                case 2  -> updateProduct();
                case 3  -> deleteProduct();
                case 4  -> adjustStock();
                case 5  -> searchProducts();
                case 6  -> listAllProducts();
                case 7  -> viewProductDetails();
                case 8  -> filterByCategory();
                case 9  -> viewLowStockAlerts();
                case 10 -> viewInventoryReport();
                case 0  -> { running = false; goodbye(); }
                default -> printError("Invalid option. Please choose 0–10.");
            }
        }
    }

    // ================================================================== MENUS

    private void printBanner() {
        System.out.println(BOLD + CYAN);
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║        INVENTORY MANAGEMENT SYSTEM  v1.0             ║");
        System.out.println("║        Real-time stock tracking & alerts             ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    private void printMainMenu() {
        System.out.println(BOLD + "\n┌─────────────────── MAIN MENU ───────────────────┐" + RESET);
        System.out.println("│  1.  Add Product                                 │");
        System.out.println("│  2.  Update Product                              │");
        System.out.println("│  3.  Delete Product                              │");
        System.out.println("│  4.  Adjust Stock (restock / sale)               │");
        System.out.println("│  5.  Search Products                             │");
        System.out.println("│  6.  List All Products                           │");
        System.out.println("│  7.  View Product Details                        │");
        System.out.println("│  8.  Filter by Category                          │");
        System.out.println("│  9.  View Stock Alerts                           │");
        System.out.println("│  10. Inventory Report                            │");
        System.out.println("│  0.  Exit                                        │");
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    // ============================================================== OPERATIONS

    private void addProduct() {
        printHeader("ADD NEW PRODUCT");
        try {
            String name      = readString("Product Name");
            String category  = readString("Category");
            double price     = readDouble("Price (₹)");
            int    quantity  = readInt("Initial Quantity");
            int    threshold = readInt("Low-Stock Alert Threshold");
            String supplier  = readString("Supplier Name");
            String desc      = readString("Description (optional)");

            Product p = service.addProduct(name, category, price, quantity,
                                           threshold, supplier, desc);
            printSuccess("Product added successfully!");
            printProductCard(p);
        } catch (IllegalArgumentException e) {
            printError(e.getMessage());
        }
    }

    private void updateProduct() {
        printHeader("UPDATE PRODUCT");
        String id = readString("Enter Product ID to update");
        Optional<Product> opt = service.findById(id);
        if (opt.isEmpty()) { printError("Product not found: " + id); return; }

        Product existing = opt.get();
        printProductCard(existing);
        System.out.println(YELLOW + "Press ENTER to keep the current value." + RESET);

        try {
            String name      = readWithDefault("Name",       existing.getName());
            String category  = readWithDefault("Category",   existing.getCategory());
            double price     = readDoubleWithDefault("Price (₹)", existing.getPrice());
            int    quantity  = readIntWithDefault("Quantity", existing.getQuantity());
            int    threshold = readIntWithDefault("Threshold",existing.getLowStockThreshold());
            String supplier  = readWithDefault("Supplier",   existing.getSupplier());
            String desc      = readWithDefault("Description",existing.getDescription());

            Product updated = service.updateProduct(id, name, category, price,
                                                    quantity, threshold, supplier, desc);
            printSuccess("Product updated successfully!");
            printProductCard(updated);
        } catch (IllegalArgumentException e) {
            printError(e.getMessage());
        }
    }

    private void deleteProduct() {
        printHeader("DELETE PRODUCT");
        String id = readString("Enter Product ID to delete");
        Optional<Product> opt = service.findById(id);
        if (opt.isEmpty()) { printError("Product not found: " + id); return; }

        printProductCard(opt.get());
        System.out.print(RED + "Are you sure you want to delete this product? (yes/no): " + RESET);
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println(YELLOW + "Deletion cancelled." + RESET);
            return;
        }
        boolean deleted = service.deleteProduct(id);
        if (deleted) printSuccess("Product deleted successfully.");
        else         printError("Could not delete product.");
    }

    private void adjustStock() {
        printHeader("ADJUST STOCK");
        String id = readString("Enter Product ID");
        Optional<Product> opt = service.findById(id);
        if (opt.isEmpty()) { printError("Product not found: " + id); return; }

        printProductCard(opt.get());
        System.out.println(CYAN + "Enter positive value to ADD stock, negative to REDUCE." + RESET);
        int delta = readInt("Stock change (e.g. +50 or -10)");

        try {
            Product updated = service.adjustStock(id, delta);
            printSuccess(String.format("Stock updated. New quantity: %d", updated.getQuantity()));
            if (updated.isOutOfStock())
                printError("⚠ WARNING: Product is now OUT OF STOCK!");
            else if (updated.isLowStock())
                System.out.println(YELLOW + "⚠ WARNING: Stock is now below the low-stock threshold." + RESET);
        } catch (IllegalArgumentException e) {
            printError(e.getMessage());
        }
    }

    private void searchProducts() {
        printHeader("SEARCH PRODUCTS");
        String query   = readString("Search query (name / category / supplier / ID)");
        List<Product> results = service.searchProducts(query);
        if (results.isEmpty()) {
            System.out.println(YELLOW + "No products matched your query." + RESET);
        } else {
            System.out.println(GREEN + results.size() + " result(s) found:" + RESET);
            printProductTable(results);
        }
    }

    private void listAllProducts() {
        printHeader("ALL PRODUCTS");
        List<Product> products = service.getAllProducts();
        if (products.isEmpty()) {
            System.out.println(YELLOW + "No products in inventory." + RESET);
        } else {
            printProductTable(products);
            System.out.printf(CYAN + "%nTotal: %d products  |  Inventory value: ₹%.2f%n" + RESET,
                              service.getTotalProductCount(), service.getTotalInventoryValue());
        }
    }

    private void viewProductDetails() {
        printHeader("PRODUCT DETAILS");
        String id = readString("Enter Product ID");
        Optional<Product> opt = service.findById(id);
        if (opt.isEmpty()) { printError("Product not found: " + id); return; }
        printProductCard(opt.get());
    }

    private void filterByCategory() {
        printHeader("FILTER BY CATEGORY");
        List<String> categories = service.getAllCategories();
        if (categories.isEmpty()) { System.out.println(YELLOW + "No categories found." + RESET); return; }

        System.out.println("Available categories:");
        for (int i = 0; i < categories.size(); i++)
            System.out.printf("  %2d. %s%n", i + 1, categories.get(i));

        String category = readString("Enter category name");
        List<Product> results = service.getByCategory(category);
        if (results.isEmpty()) System.out.println(YELLOW + "No products in that category." + RESET);
        else printProductTable(results);
    }

    private void viewLowStockAlerts() {
        printHeader("STOCK ALERTS");
        List<StockAlert> alerts = service.generateStockAlerts();
        if (alerts.isEmpty()) {
            printSuccess("All products are adequately stocked. No alerts.");
        } else {
            System.out.println(RED + alerts.size() + " alert(s):" + RESET);
            alerts.forEach(a -> System.out.println(
                (a.getAlertType() == StockAlert.AlertType.OUT_OF_STOCK ? RED : YELLOW)
                + a + RESET));
        }
    }

    private void viewInventoryReport() {
        printHeader("INVENTORY REPORT");
        System.out.printf("%-30s %s%n", "Total Products:",
            BOLD + service.getTotalProductCount() + RESET);
        System.out.printf("%-30s %s%n", "Total Inventory Value:",
            BOLD + "₹" + String.format("%.2f", service.getTotalInventoryValue()) + RESET);
        System.out.printf("%-30s %s%n", "Low-Stock Items:",
            BOLD + service.getLowStockProducts().size() + RESET);
        System.out.printf("%-30s %s%n", "Out-of-Stock Items:",
            BOLD + service.getOutOfStockProducts().size() + RESET);

        System.out.println(CYAN + "\n── Top Products by Value ──" + RESET);
        List<Product> byValue = service.getProductsSortedByValue();
        byValue.stream().limit(5).forEach(p ->
            System.out.printf("  %-30s ₹%.2f%n", p.getName(), p.getTotalValue()));

        System.out.println(CYAN + "\n── Lowest Stock Products ──" + RESET);
        List<Product> byStock = service.getProductsSortedByStock();
        byStock.stream().limit(5).forEach(p ->
            System.out.printf("  %-30s Qty: %d%n", p.getName(), p.getQuantity()));
    }

    // ======================================================= DISPLAY HELPERS

    private void printProductTable(List<Product> products) {
        System.out.println(BOLD);
        System.out.printf("%-22s %-25s %-14s %8s %6s %5s %s%n",
            "ID", "Name", "Category", "Price(₹)", "Qty", "Alert", "Supplier");
        System.out.println("─".repeat(100));
        System.out.print(RESET);
        for (Product p : products) {
            String stockFlag = p.isOutOfStock() ? RED + "OUT" + RESET
                             : p.isLowStock()   ? YELLOW + "LOW" + RESET
                                                : GREEN + "OK " + RESET;
            System.out.printf("%-22s %-25s %-14s %8.2f %6d [%s] %s%n",
                p.getId(), truncate(p.getName(), 24), truncate(p.getCategory(), 13),
                p.getPrice(), p.getQuantity(), stockFlag, p.getSupplier());
        }
    }

    private void printProductCard(Product p) {
        System.out.println(CYAN + "\n┌───────────────────── Product Card ─────────────────────┐" + RESET);
        field("ID",          p.getId());
        field("Name",        p.getName());
        field("Category",    p.getCategory());
        field("Price",       String.format("₹%.2f", p.getPrice()));
        field("Quantity",    p.getQuantity() + (p.isOutOfStock() ? RED + " (OUT OF STOCK)" + RESET
                                              : p.isLowStock()  ? YELLOW + " (LOW STOCK)" + RESET : ""));
        field("Threshold",   String.valueOf(p.getLowStockThreshold()));
        field("Total Value", String.format("₹%.2f", p.getTotalValue()));
        field("Supplier",    p.getSupplier());
        field("Description", p.getDescription());
        field("Created",     p.getCreatedAt().toString());
        field("Updated",     p.getUpdatedAt().toString());
        System.out.println(CYAN + "└────────────────────────────────────────────────────────┘" + RESET);
    }

    private void field(String label, String value) {
        System.out.printf("│  %-15s : %s%n", label, value);
    }

    private void checkAndPrintAlerts() {
        List<StockAlert> alerts = service.generateStockAlerts();
        if (!alerts.isEmpty()) {
            System.out.println(RED + "\n⚠ " + alerts.size() + " stock alert(s) require attention!" + RESET);
            System.out.println(YELLOW + "  (Select option 9 from the menu to view details.)" + RESET);
        }
    }

    private void printHeader(String title) {
        System.out.println(BOLD + BLUE + "\n══ " + title + " ══" + RESET);
    }

    private void printSuccess(String msg) { System.out.println(GREEN + "✔ " + msg + RESET); }
    private void printError(String msg)   { System.out.println(RED   + "✘ " + msg + RESET); }

    private void goodbye() {
        System.out.println(BOLD + CYAN
            + "\nThank you for using Inventory Management System. Goodbye!\n"
            + RESET);
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    // ======================================================= INPUT HELPERS

    private String readString(String prompt) {
        System.out.print(BOLD + prompt + ": " + RESET);
        return scanner.nextLine().trim();
    }

    private String readWithDefault(String prompt, String defaultValue) {
        System.out.printf("%s%s [%s]: %s", BOLD, prompt, defaultValue, RESET);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(BOLD + prompt + ": " + RESET);
            String line = scanner.nextLine().trim();
            try { return Integer.parseInt(line); }
            catch (NumberFormatException e) { printError("Please enter a whole number."); }
        }
    }

    private int readIntWithDefault(String prompt, int defaultValue) {
        System.out.printf("%s%s [%d]: %s", BOLD, prompt, defaultValue, RESET);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return defaultValue;
        try { return Integer.parseInt(line); }
        catch (NumberFormatException e) { printError("Invalid number; keeping default."); return defaultValue; }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(BOLD + prompt + ": " + RESET);
            String line = scanner.nextLine().trim();
            try { return Double.parseDouble(line); }
            catch (NumberFormatException e) { printError("Please enter a numeric value."); }
        }
    }

    private double readDoubleWithDefault(String prompt, double defaultValue) {
        System.out.printf("%s%s [%.2f]: %s", BOLD, prompt, defaultValue, RESET);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return defaultValue;
        try { return Double.parseDouble(line); }
        catch (NumberFormatException e) { printError("Invalid number; keeping default."); return defaultValue; }
    }
}
