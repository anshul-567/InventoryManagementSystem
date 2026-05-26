package inventory.repository;

import inventory.model.Product;
import java.util.List;
import java.util.Optional;

/**
 * Generic repository contract for Product persistence.
 * Implementations may use flat files, serialised objects, or a database.
 */
public interface ProductRepository {

    /** Persist a new product. */
    void save(Product product);

    /** Overwrite an existing product record. */
    void update(Product product);

    /** Remove a product by its unique ID. */
    boolean delete(String productId);

    /** Retrieve a product by ID, returning an empty Optional when not found. */
    Optional<Product> findById(String productId);

    /** Return all products in the store. */
    List<Product> findAll();

    /** Return all products whose name or category contains the query (case-insensitive). */
    List<Product> search(String query);

    /** Return products whose quantity is at or below their configured threshold. */
    List<Product> findLowStock();

    /** Return products with zero quantity. */
    List<Product> findOutOfStock();

    /** Return products belonging to a specific category (case-insensitive). */
    List<Product> findByCategory(String category);

    /** Persist all in-memory state to the underlying store. */
    void saveAll();
}
