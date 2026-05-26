package inventory.service;

import inventory.model.Product;
import inventory.model.StockAlert;
import inventory.repository.ProductRepository;
import inventory.util.IdGenerator;
import inventory.util.Logger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service layer.  All business rules live here; the UI and repository
 * know nothing about each other.
 */
public class InventoryService {

    private final ProductRepository repository;
    private final Logger            logger;

    public InventoryService(ProductRepository repository) {
        this.repository = repository;
        this.logger     = Logger.getInstance();
    }

    // ================================================================ ADD
    /**
     * Creates and persists a new product.
     *
     * @throws IllegalArgumentException when mandatory fields are blank or numeric
     *         values are out of range.
     */
    public Product addProduct(String name, String category, double price,
                              int quantity, int lowStockThreshold,
                              String supplier, String description) {
        validateName(name);
        validatePositive(price,    "Price");
        validateNonNegative(quantity,          "Quantity");
        validateNonNegative(lowStockThreshold, "Low-stock threshold");

        String id = IdGenerator.generate(category);
        Product product = new Product(id, name.trim(), category.trim(), price,
                                      quantity, lowStockThreshold,
                                      supplier.trim(), description.trim());
        repository.save(product);
        logger.log("Added: " + product);
        return product;
    }

    // ============================================================= UPDATE

    /** Replace every editable field of an existing product. */
    public Product updateProduct(String productId, String name, String category,
                                 double price, int quantity, int lowStockThreshold,
                                 String supplier, String description) {
        Product product = findOrThrow(productId);
        validateName(name);
        validatePositive(price,    "Price");
        validateNonNegative(quantity,          "Quantity");
        validateNonNegative(lowStockThreshold, "Low-stock threshold");

        product.setName(name.trim());
        product.setCategory(category.trim());
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setLowStockThreshold(lowStockThreshold);
        product.setSupplier(supplier.trim());
        product.setDescription(description.trim());
        repository.update(product);
        logger.log("Updated: " + product);
        return product;
    }

    /** Add or remove stock for a product by delta (positive = restock, negative = sale). */
    public Product adjustStock(String productId, int delta) {
        Product product = findOrThrow(productId);
        int newQty = product.getQuantity() + delta;
        if (newQty < 0)
            throw new IllegalArgumentException(
                "Insufficient stock. Available: " + product.getQuantity() + ", requested change: " + delta);
        product.setQuantity(newQty);
        repository.update(product);
        logger.log(String.format("Stock adjusted for %s by %+d → %d", productId, delta, newQty));
        return product;
    }

    // ============================================================= DELETE

    /** Permanently remove a product. Returns true on success. */
    public boolean deleteProduct(String productId) {
        boolean deleted = repository.delete(productId);
        if (deleted) logger.log("Deleted product: " + productId);
        return deleted;
    }

    // ============================================================= QUERIES

    public Optional<Product> findById(String productId) {
        return repository.findById(productId);
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.isBlank())
            return repository.findAll();
        return repository.search(query.trim());
    }

    public List<Product> getByCategory(String category) {
        return repository.findByCategory(category);
    }

    public List<Product> getLowStockProducts() {
        return repository.findLowStock();
    }

    public List<Product> getOutOfStockProducts() {
        return repository.findOutOfStock();
    }

    /** Returns all distinct category names in alphabetical order. */
    public List<String> getAllCategories() {
        return repository.findAll().stream()
            .map(Product::getCategory)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    // ============================================================== ALERTS

    /** Generate stock alerts for every product that is low or out-of-stock. */
    public List<StockAlert> generateStockAlerts() {
        List<StockAlert> alerts = new ArrayList<>();
        for (Product p : repository.findAll()) {
            if (p.isOutOfStock()) {
                alerts.add(new StockAlert(p.getId(), p.getName(),
                    p.getQuantity(), p.getLowStockThreshold(),
                    StockAlert.AlertType.OUT_OF_STOCK));
            } else if (p.isLowStock()) {
                alerts.add(new StockAlert(p.getId(), p.getName(),
                    p.getQuantity(), p.getLowStockThreshold(),
                    StockAlert.AlertType.LOW_STOCK));
            }
        }
        logger.log("Generated " + alerts.size() + " stock alerts.");
        return alerts;
    }

    // ============================================================= REPORTS

    /** Total number of distinct products. */
    public int getTotalProductCount() {
        return repository.findAll().size();
    }

    /** Sum of (price × quantity) across all products. */
    public double getTotalInventoryValue() {
        return repository.findAll().stream()
            .mapToDouble(Product::getTotalValue)
            .sum();
    }

    /** Products sorted by total value descending (most valuable stock first). */
    public List<Product> getProductsSortedByValue() {
        return repository.findAll().stream()
            .sorted(Comparator.comparingDouble(Product::getTotalValue).reversed())
            .collect(Collectors.toList());
    }

    /** Products sorted by quantity ascending (lowest stock first). */
    public List<Product> getProductsSortedByStock() {
        return repository.findAll().stream()
            .sorted(Comparator.comparingInt(Product::getQuantity))
            .collect(Collectors.toList());
    }

    // ========================================================== VALIDATION

    private void validateName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name must not be empty.");
    }

    private void validatePositive(double value, String field) {
        if (value <= 0)
            throw new IllegalArgumentException(field + " must be greater than zero.");
    }

    private void validateNonNegative(int value, String field) {
        if (value < 0)
            throw new IllegalArgumentException(field + " must not be negative.");
    }

    private Product findOrThrow(String productId) {
        return repository.findById(productId)
            .orElseThrow(() ->
                new IllegalArgumentException("Product not found with ID: " + productId));
    }
}
