package inventory.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a stock alert generated when a product's quantity
 * falls at or below its configured threshold.
 */
public class StockAlert {

    public enum AlertType { LOW_STOCK, OUT_OF_STOCK, RESTOCK_NEEDED }

    private final String productId;
    private final String productName;
    private final int currentQuantity;
    private final int threshold;
    private final AlertType alertType;
    private final LocalDateTime generatedAt;

    public StockAlert(String productId, String productName,
                      int currentQuantity, int threshold, AlertType alertType) {
        this.productId       = productId;
        this.productName     = productName;
        this.currentQuantity = currentQuantity;
        this.threshold       = threshold;
        this.alertType       = alertType;
        this.generatedAt     = LocalDateTime.now();
    }

    public String    getProductId()       { return productId; }
    public String    getProductName()     { return productName; }
    public int       getCurrentQuantity() { return currentQuantity; }
    public int       getThreshold()       { return threshold; }
    public AlertType getAlertType()       { return alertType; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] %-15s | Product: %-25s | Qty: %3d | Threshold: %3d | %s",
            alertType, generatedAt.format(fmt), productName,
            currentQuantity, threshold,
            currentQuantity == 0 ? "⚠ OUT OF STOCK – immediate restock required!"
                                 : "⚠ Low stock – consider reordering.");
    }
}
