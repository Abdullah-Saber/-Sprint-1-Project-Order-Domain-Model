public class Customer {
    private final String name;
    private final String id;
    private final String phoneNumber;
    private final boolean loyaltyMember;

    public Customer(String id, String name, String phoneNumber, boolean loyaltyMember) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        if (!phoneNumber.matches("0(10|11|12|15)\\d{8}")) {
            throw new IllegalArgumentException(
                    "Invalid phone number: must be an 11-digit number starting with 010, 011, 012, or 015.");
        }
        this.name = name;
        this.id = id;
        this.phoneNumber = phoneNumber;
        this.loyaltyMember = loyaltyMember;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isLoyaltyMember() {
        return loyaltyMember;
    }
}
