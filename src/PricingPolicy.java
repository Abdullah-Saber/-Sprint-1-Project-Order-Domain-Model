public interface PricingPolicy {
    
    long discountFor(Order order);
}
