public class Main {

    private static String egp(long piastres) {
        return String.format("EGP %d.%02d", piastres / 100, piastres % 100);
    }

    public static void main(String[] args) {
        Product earbuds = new Product("EAR-BT", "Bluetooth Earbuds", 120_000L);
        Product cable = new Product("CBL-1M", "USB-C Cable", 15_000L);
        Product charger = new Product("CHG-20W", "USB-C Charger", 45_000L);
        Product powerBank = new Product("PWR-10K", "Power Bank", 80_000L);

        Customer aya = new Customer("C-101", "Aya", "01012345678", true);
        Customer omar = new Customer("C-102", "Omar", "01198765432", false);

        Order o1 = new Order("O-1001", aya);
        o1.addLine(earbuds, 1);
        o1.addLine(cable, 2);
        o1.pay();

        Order o2 = new Order("O-1002", omar);
        o2.addLine(charger, 3);
        o2.addLine(cable, 2);
        o2.pay();
        o2.ship();

        Order o3 = new Order("O-1003", omar);
        o3.addLine(powerBank, 1);
        o3.cancel();

        Order o4 = new Order("O-1004", aya);
        o4.addLine(powerBank, 2);
        o4.addLine(charger, 1);
        o4.pay();

        Order[] orders = { o1, o2, o3, o4 };
        Checkout[] checkouts = {
                new Checkout(new LoyaltyDiscount()),
                new Checkout(new BulkDiscount()),
                new Checkout(new LoyaltyDiscount()),
                new Checkout(new BulkDiscount())
        };

        int paidOrShippedCount = 0;
        int cancelledCount = 0;
        long totalRevenue = 0L;
        long totalDiscounts = 0L;

        for (int i = 0; i < orders.length; i++) {
            Order order = orders[i];
            Checkout checkout = checkouts[i];

            long subtotal = order.subtotal();
            long discount = checkout.discount(order);
            long vat = checkout.vat(order);
            long total = checkout.total(order);
            String policyName = checkout.getPolicy().getClass().getSimpleName();

            System.out.println(order.getNumber()
                    + " | " + order.getStatus()
                    + " | " + policyName
                    + " | subtotal " + egp(subtotal)
                    + " | discount " + egp(discount)
                    + " | VAT " + egp(vat)
                    + " | total " + egp(total));

            if (order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.SHIPPED) {
                paidOrShippedCount++;
                totalRevenue += total;
                totalDiscounts += discount;
            } else if (order.getStatus() == OrderStatus.CANCELLED) {
                cancelledCount++;
            }
        }

        System.out.println("Paid or shipped: " + paidOrShippedCount
                + " | Cancelled: " + cancelledCount
                + " | Revenue: " + egp(totalRevenue)
                + " | Discounts: " + egp(totalDiscounts));

        try {
            o1.addLine(cable, 1);
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        try {
            o2.cancel();
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        try {
            Order o5 = new Order("O-1005", aya);
            o5.addLine(cable, 12);
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
