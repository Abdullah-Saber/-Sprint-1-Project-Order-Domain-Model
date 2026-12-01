public class Order {
    private static final int MAX_LINES = 5;

    private final String number;
    private final Customer customer;
    private final OrderLine[] lines = new OrderLine[MAX_LINES];
    private int lineCount = 0;
    private OrderStatus status = OrderStatus.NEW;


    public Order(String number, Customer customer) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("order number must not be blank");
        }
        if (customer == null) {
            throw new IllegalArgumentException("customer must not be null");
        }
        this.number = number;
        this.customer = customer;
    }

    public String getNumber() {
        return number;
    }

    public Customer getCustomer() {
        return customer;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void addLine(Product p, int quantity) {
        if (status != OrderStatus.NEW) {
            throw notAllowed("add line to");
        }
        if (lineCount >= MAX_LINES) {
            throw new IllegalStateException(
                    "order " + number + " is full: at most " + MAX_LINES + " lines");
        }
        lines[lineCount] = new OrderLine(p, quantity);
        lineCount++;
    }

    public void pay() {
        if (status != OrderStatus.NEW) {
            throw notAllowed("pay");
        }
        status = OrderStatus.PAID;
    }

    public void ship() {
        if (status != OrderStatus.PAID) {
            throw notAllowed("ship");
        }
        status = OrderStatus.SHIPPED;
    }

    public void cancel() {
        if (status != OrderStatus.NEW && status != OrderStatus.PAID) {
            throw notAllowed("cancel");
        }
        status = OrderStatus.CANCELLED;
    }

    public long subtotal() {
        long sum = 0;
        for (int i = 0; i < lineCount; i++) {
            sum += lines[i].lineTotal();
        }
        return sum;
    }

    public int totalUnits() {
        int units = 0;
        for (int i = 0; i < lineCount; i++) {
            units += lines[i].getQuantity();
        }
        return units;
    }

    private IllegalStateException notAllowed(String action) {
        return new IllegalStateException(
                "cannot " + action + " order " + number + " in status " + status);
    }
}
