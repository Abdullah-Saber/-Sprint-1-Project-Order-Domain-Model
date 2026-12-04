public class Product {
    private final String sku;
    private final String name;
    private final long unitPrice;

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public long getUnitPrice() {
        return unitPrice;
    }

    public Product(String sku, long unitPrice) {
        this(sku, sku, unitPrice);
    }

    public Product(String sku, String name, long unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be positive. Received: " + unitPrice);
        }
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.sku = sku;
        this.name = name;
        this.unitPrice = unitPrice;
    }
    public Product(String sku, String name) {
    this(sku, name, 100);
    }

}
