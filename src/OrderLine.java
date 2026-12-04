/**
 * Represents a single line item in a Shahn Store order (BR-03).
 * Holds one valid product and a quantity between 1 and 10 (inclusive).
 */
public class OrderLine {

    private final Product product;
    private final int quantity;

    public OrderLine(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }
        if (quantity < 1 || quantity > 10) {
            throw new IllegalArgumentException(
                    "Quantity must be between 1 and 10, got: " + quantity);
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