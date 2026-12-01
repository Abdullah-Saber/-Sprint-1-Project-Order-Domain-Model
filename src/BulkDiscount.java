public class BulkDiscount implements PricingPolicy {
    
    private static final int DISCOUNT_PERCENTAGE = 5;
    private static final int MINIMUM_UNITS = 5;

    @Override
    public long discountFor(Order order) {
        if (order.totalUnits() >= MINIMUM_UNITS) {
            return order.subtotal() * DISCOUNT_PERCENTAGE / 100;
        }
        return 0L;
    }
}