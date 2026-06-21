### Entity

Products: Add, update, view, and delete items (SKU, name, description, price, quantity).

Stock Movements: Track when stock is added (incoming) or removed (sales/ Kafka/ manual adjustments).

Categories/Suppliers: Basic relationships to organize your products.

-------------------
### Relationship

Category (1) -------- (M) Product (One category can have many products)

Product (1) -------- (M) StockMovement (One product can have many stock logs)

-------------------