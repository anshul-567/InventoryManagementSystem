package inventory.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a product in the inventory system.
 * Implements Serializable for file-based persistence.
 */
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private int lowStockThreshold;
    private String supplier;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product(String id, String name, String category, double price,
                   int quantity, int lowStockThreshold, String supplier, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.lowStockThreshold = lowStockThreshold;
        this.supplier = supplier;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // --- Getters ---
    public String getId()               { return id; }
    public String getName()             { return name; }
    public String getCategory()         { return category; }
    public double getPrice()            { return price; }
    public int getQuantity()            { return quantity; }
    public int getLowStockThreshold()   { return lowStockThreshold; }
    public String getSupplier()         { return supplier; }
    public String getDescription()      { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // --- Setters ---
    public void setName(String name)                       { this.name = name; touch(); }
    public void setCategory(String category)               { this.category = category; touch(); }
    public void setPrice(double price)                     { this.price = price; touch(); }
    public void setQuantity(int quantity)                  { this.quantity = quantity; touch(); }
    public void setLowStockThreshold(int lowStockThreshold){ this.lowStockThreshold = lowStockThreshold; touch(); }
    public void setSupplier(String supplier)               { this.supplier = supplier; touch(); }
    public void setDescription(String description)         { this.description = description; touch(); }

    /** Marks the product as modified right now. */
    private void touch() { this.updatedAt = LocalDateTime.now(); }

    /** Returns true when stock is at or below the configured threshold. */
    public boolean isLowStock() { return quantity <= lowStockThreshold; }

    /** Returns true when there is no stock remaining. */
    public boolean isOutOfStock() { return quantity == 0; }

    /** Total value of this product line (price × quantity). */
    public double getTotalValue() { return price * quantity; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format(
            "Product{id='%s', name='%s', category='%s', price=%.2f, qty=%d, threshold=%d, supplier='%s', updated=%s}",
            id, name, category, price, quantity, lowStockThreshold, supplier, updatedAt.format(fmt));
    }
}
