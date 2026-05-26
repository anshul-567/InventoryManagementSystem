# Inventory Management System (Java)

A production-grade, console-based Inventory Management System built entirely in
Java using Object-Oriented principles, file-based persistence, and a clean
layered architecture.

---

## Features

| Feature | Details |
|---|---|
| Add Product | Name, category, price, quantity, supplier, description |
| Update Product | Edit any field; press Enter to keep existing value |
| Delete Product | Confirmation prompt before permanent removal |
| Adjust Stock | Positive delta for restocking, negative for sales |
| Search | Matches name, category, supplier, or ID |
| Filter by Category | Lists all categories; filter products by selection |
| Stock Alerts | AUTO-GENERATED at startup – LOW STOCK & OUT OF STOCK |
| Inventory Report | Value, top-5 by value, lowest-5 by quantity |
| Persistent Storage | Serialised binary file (`inventory_data.ser`) |
| Activity Log | Appended to `inventory.log` on every operation |
| Demo Data | 12 sample products seeded on first run |

---

## Architecture

```
src/
└── inventory/
    ├── Main.java                      ← Entry point & demo seeder
    ├── model/
    │   ├── Product.java               ← Core domain entity (Serializable)
    │   └── StockAlert.java            ← Alert value object
    ├── repository/
    │   ├── ProductRepository.java     ← Repository interface (abstraction)
    │   └── FileProductRepository.java ← File-backed implementation
    ├── service/
    │   └── InventoryService.java      ← Business logic layer
    ├── ui/
    │   └── ConsoleUI.java             ← ANSI-coloured interactive console
    └── util/
        ├── IdGenerator.java           ← Thread-safe ID generation
        └── Logger.java                ← Singleton file + console logger
```

### Design Patterns Used
- **Repository Pattern** – decouples persistence from business logic
- **Service Layer** – all business rules in one place
- **Singleton** – Logger instance shared across the application
- **Dependency Injection** – constructor injection throughout; no statics

---

## Quick Start

### Requirements
- Java 11 or later (`java -version`)

### Build & Run
```bash
chmod +x run.sh
./run.sh
```

Or manually:
```bash
mkdir -p out
find src -name "*.java" | xargs javac -d out
java -cp out inventory.Main
```

---

## Menu Options

```
1.  Add Product           – register a new product
2.  Update Product        – edit an existing product's details
3.  Delete Product        – permanently remove a product
4.  Adjust Stock          – restock (+) or record a sale (-)
5.  Search Products       – full-text search across key fields
6.  List All Products     – tabular view with stock-status colour
7.  View Product Details  – full product card by ID
8.  Filter by Category    – narrow the view to one category
9.  View Stock Alerts     – all LOW / OUT-OF-STOCK warnings
10. Inventory Report      – summary stats and ranked lists
0.  Exit
```

---

## Persistent Data

All products are stored in `inventory_data.ser` (Java serialisation).  
The file is created automatically and updated after every write operation.

Activity is appended to `inventory.log`:
```
[2025-05-20 14:32:01] Repository initialised – 12 products loaded
[2025-05-20 14:32:10] Added: Product{id='ELEC-...', name='Keyboard', ...}
[2025-05-20 14:33:05] Stock adjusted for ELEC-... by +50 → 75
```

---

## Extending the System

To add a **database backend**, implement `ProductRepository` using JDBC:

```java
public class JdbcProductRepository implements ProductRepository {
    // connect to MySQL / PostgreSQL / SQLite and implement all methods
}
```

Then swap the implementation in `Main.java`:
```java
ProductRepository repository = new JdbcProductRepository("jdbc:mysql://...");
```

No other code needs to change – the service and UI are fully decoupled.

---

## OOP Principles Applied

| Principle | Where |
|---|---|
| Encapsulation | `Product` exposes only controlled setters that auto-update `updatedAt` |
| Abstraction | `ProductRepository` interface hides storage details |
| Single Responsibility | Model / Repository / Service / UI each have one job |
| Open/Closed | New storage backends without touching existing code |
| Dependency Inversion | Service depends on the interface, not the implementation |
