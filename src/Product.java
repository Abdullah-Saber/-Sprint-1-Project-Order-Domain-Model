public class Products{
    private final String sku;
    private final String name;
    private final long unit_price;

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public long getUnit_price() {
        return unit_price;
    }

    public Products(String sku, String name, long unit_price) {
         if (unit_price <= 0) {
            throw new IllegalArgumentException("Unit price must be positive. Received: " + unit_price);
        }
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.sku = sku;
        this.name = name;
        this.unit_price = unit_price;
    }
    
}   