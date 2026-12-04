/**
 * Computes the discount, VAT and final total for a Shahn Store order (BR-08).
 * The pricing policy is injected through the constructor, so checkout never
 * creates or inspects a concrete policy.
 */
public class Checkout {

    private static final int VAT_PERCENTAGE = 14;

    private final PricingPolicy policy;

    public Checkout(PricingPolicy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("pricing policy must not be null");
        }
        this.policy = policy;
    }

    public PricingPolicy getPolicy() {
        return policy;
    }

    public long discount(Order order) {
        requireOrder(order);
        return policy.discountFor(order);
    }

    public long vat(Order order) {
        return vatOn(netAmount(order));
    }

    public long total(Order order) {
        long net = netAmount(order);
        return net + vatOn(net);
    }

    private long netAmount(Order order) {
        requireOrder(order);
        return order.subtotal() - policy.discountFor(order);
    }

    private long vatOn(long net) {
        return net * VAT_PERCENTAGE / 100;
    }

    private void requireOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order must not be null");
        }
    }
}
