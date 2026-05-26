package inventory.repository;

import inventory.model.Product;
import inventory.util.Logger;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * File-backed repository that serialises the product map to disk so data
 * survives application restarts.
 */
public class FileProductRepository implements ProductRepository {

    private static final String DEFAULT_DATA_FILE = "inventory_data.ser";

    private final String dataFilePath;
    private final Map<String, Product> store;    // productId → Product
    private final Logger logger;

    public FileProductRepository() {
        this(DEFAULT_DATA_FILE);
    }

    public FileProductRepository(String dataFilePath) {
        this.dataFilePath = dataFilePath;
        this.logger       = Logger.getInstance();
        this.store        = loadFromFile();
        logger.log("Repository initialised – " + store.size() + " products loaded from " + dataFilePath);
    }

    // ------------------------------------------------------------------ CRUD

    @Override
    public void save(Product product) {
        if (store.containsKey(product.getId()))
            throw new IllegalArgumentException("Product ID already exists: " + product.getId());
        store.put(product.getId(), product);
        saveAll();
        logger.log("Saved product: " + product.getId());
    }

    @Override
    public void update(Product product) {
        if (!store.containsKey(product.getId()))
            throw new IllegalArgumentException("Product not found: " + product.getId());
        store.put(product.getId(), product);
        saveAll();
        logger.log("Updated product: " + product.getId());
    }

    @Override
    public boolean delete(String productId) {
        Product removed = store.remove(productId);
        if (removed != null) {
            saveAll();
            logger.log("Deleted product: " + productId);
            return true;
        }
        return false;
    }

    @Override
    public Optional<Product> findById(String productId) {
        return Optional.ofNullable(store.get(productId));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(store.values());
    }

    // --------------------------------------------------------------- QUERIES

    @Override
    public List<Product> search(String query) {
        String lower = query.toLowerCase();
        return store.values().stream()
            .filter(p -> p.getName().toLowerCase().contains(lower)
                      || p.getCategory().toLowerCase().contains(lower)
                      || p.getSupplier().toLowerCase().contains(lower)
                      || p.getId().toLowerCase().contains(lower))
            .collect(Collectors.toList());
    }

    @Override
    public List<Product> findLowStock() {
        return store.values().stream()
            .filter(Product::isLowStock)
            .collect(Collectors.toList());
    }

    @Override
    public List<Product> findOutOfStock() {
        return store.values().stream()
            .filter(Product::isOutOfStock)
            .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByCategory(String category) {
        String lower = category.toLowerCase();
        return store.values().stream()
            .filter(p -> p.getCategory().toLowerCase().equals(lower))
            .collect(Collectors.toList());
    }

    // ----------------------------------------------------------- PERSISTENCE

    @Override
    public void saveAll() {
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream(dataFilePath))) {
            oos.writeObject(store);
        } catch (IOException e) {
            logger.log("ERROR saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Product> loadFromFile() {
        File file = new File(dataFilePath);
        if (!file.exists()) return new HashMap<>();
        try (ObjectInputStream ois =
                new ObjectInputStream(new FileInputStream(file))) {
            return (Map<String, Product>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Warning: could not load existing data – starting fresh. (" + e.getMessage() + ")");
            return new HashMap<>();
        }
    }
}
