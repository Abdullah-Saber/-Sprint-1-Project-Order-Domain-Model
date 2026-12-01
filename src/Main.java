public class Main {

    private static String formatAmount(long amountInPiasters) {
        long pounds = amountInPiasters / 100;
        long piasters = amountInPiasters % 100;
        return String.format("%d.%02d", pounds, piasters);
    }

    public static void main(String[] args) {
        Product laptop = new Product("LAP-01", "Laptop", 50_000L);
        Customer basel = new Customer("C-001", "Basel", "01148711552", true);

        Order o1 = new Order("O-1001", basel);
        o1.addLine(laptop, 3); // 150_000
        o1.pay();

        Product laptopStand = new Product("LAP-02", "Laptop Stand", 33_000L);
        Customer aya = new Customer("C-002", "Aya", "01148715352", false);
        Customer mohamed = new Customer("C-003", "Mohamed", "01148715352", false);

        Order o2 = new Order("O-1002", mohamed);
        o2.addLine(laptopStand, 5); // 165_000 (5 units -> BulkDiscount 5% = 8_250)
        o2.pay();
        o2.ship();

        Product mouse = new Product("MOU-01", "Wireless Mouse", 20_000L);
        Order o3 = new Order("O-1003", aya);
        o3.addLine(mouse, 4); // 80_000 (non-member -> LoyaltyDiscount = 0)
        o3.cancel();

        Product monitor = new Product("MON-01", "Monitor", 77_500L);
        Order o4 = new Order("O-1004", mohamed);
        o4.addLine(laptop, 1);  // 50_000
        o4.addLine(monitor, 2); // 155_000 -> total 205_000 (3 units -> BulkDiscount = 0)
        o4.pay();

        // _____________________________________________________________________
        Order[] orders = { o1, o2, o3, o4 };
        PricingPolicy[] policies = {
                new LoyaltyDiscount(),
                new BulkDiscount(),
                new LoyaltyDiscount(),
                new BulkDiscount()
        };

        int completedCount = 0;
        int cancelledCount = 0;
        long totalRevenue = 0L;
        long totalDiscount = 0L;

        for (int i = 0; i < orders.length; i++) {
            Order order = orders[i];
            Checkout checkout = new Checkout(policies[i]);

            long subtotal = order.subtotal();
            long discount = checkout.discount(order);
            long vat = checkout.vat(order);
            long total = checkout.total(order);

            System.out.println("Order Number: " + order.getNumber()
                    + ", Status: " + order.getStatus()
                    + ", Customer: " + order.getCustomer().getName()
                    + ", Subtotal: " + formatAmount(subtotal)
                    + ", Discount: " + formatAmount(discount)
                    + ", VAT: " + formatAmount(vat)
                    + ", Total: " + formatAmount(total));

            if (order.getStatus() == OrderStatus.CANCELLED) {
                cancelledCount++;
            } else {
                completedCount++;
                totalRevenue += total;
                totalDiscount += discount;
            }
        }

        // _____________________________________________________________________
        System.out.println("\n--- Summary ---");
        System.out.println("Paid/Shipped Orders: " + completedCount);
        System.out.println("Cancelled Orders: " + cancelledCount);
        System.out.println("Total Revenue: EGP " + formatAmount(totalRevenue));
        System.out.println("Total Discounts: EGP " + formatAmount(totalDiscount));

        // _____________________________________________________________________
        System.out.println("\n--- Rule Violations ---");
        try {
            o1.addLine(laptop, 1);
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        try {
            o2.cancel();
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        try {
            Order oTest = new Order("O-9999", aya);
            oTest.addLine(laptop, 12);
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}