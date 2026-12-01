public class  LoyaltyDiscount implements PricingPolicy {

    private static final int DISCOUNT_PERCENTAGE = 10;
    private static final long MAX_DISCOUNT_PIASTRES = 10_000L;

    @Override
    public long discountFor(Order order) {

        Customer customer = order.getCustomer();
        if (customer.isLoyaltyMember()) {
            long discount = order.subtotal() * DISCOUNT_PERCENTAGE / 100;
            return Math.min(discount, MAX_DISCOUNT_PIASTRES);
        }
        return 0L;
    }
}