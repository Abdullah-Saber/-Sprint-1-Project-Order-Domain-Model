/**
 * Represents a single line item in a Shahn Store order (BR-03).
 * Holds one valid product and a quantity between 1 and 10 (inclusive).
 */
public class OrderLine {

    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 10;

    private final Product product;
    private final int quantity;

    public OrderLine(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException(
                    "Quantity must be between " + MIN_QUANTITY + " and " + MAX_QUANTITY + ", got: " + quantity);
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public long lineTotal() {
        return Math.multiplyExact(product.getUnitPrice(), quantity);
    }
}