# Shahn Store — Order Domain Model

Object-oriented Java domain model for **Shahn Store** (Sprint 1 Project). All monetary amounts are stored as `long` in piastres (`45_000L` = `EGP 450.00`), phone numbers are stored as `String`s, all fields are `private` with no setters, and pricing rules are decoupled behind the `PricingPolicy` interface.

## Business Rules Enforcement Map

| Rule | Description | Enforcing Class | Enforcing Method(s) |
| :--- | :--- | :--- | :--- |
| **BR-01** | Product has a non-blank SKU, a name, and a unit price above `0` piastres; immutable after creation. | `Product` | `Product(String sku, String name, long unitPrice)` (constructor) |
| **BR-02** | Customer has an ID, a name, a valid 11-digit phone number starting with `010`, `011`, `012`, or `015`, and a loyalty flag. | `Customer` | `Customer(String id, String name, String phoneNumber, boolean loyaltyMember)` (constructor) |
| **BR-03** | Order line holds one product and a quantity from `1` to `10`; line total equals `unitPrice * quantity`. | `OrderLine` | `OrderLine(Product product, int quantity)` (constructor) and `lineTotal()` |
| **BR-04** | Order has an order number, one customer, at most `5` lines, starts in `NEW` status, and calculates subtotal as the sum of line totals. | `Order` | `Order(String number, Customer customer)`, `addLine(Product p, int quantity)`, and `subtotal()` |
| **BR-05** | Lines can be added only while `NEW`; status transitions strictly `NEW -> PAID -> SHIPPED`; cancellation is allowed only from `NEW` or `PAID`. | `Order` | `addLine(Product p, int quantity)`, `pay()`, `ship()`, and `cancel()` |
| **BR-06** | Loyalty discount applies `10%` of the subtotal for loyalty members, capped at `10_000` piastres (`EGP 100.00`), and `0` for non-members. | `LoyaltyDiscount` | `discountFor(Order order)` |
| **BR-07** | Bulk discount applies `5%` of the subtotal when total units across the order are `5` or more, and `0` otherwise. | `BulkDiscount` | `discountFor(Order order)` (using `Order.totalUnits()`) |
| **BR-08** | VAT is `14%` of `(subtotal - discount)` rounded down to whole piastres; total equals `subtotal - discount + VAT`. | `Checkout` | `vat(Order order)` and `total(Order order)` |

## Project Structure

- `src/OrderStatus.java` — Enum defining allowed order states (`NEW`, `PAID`, `SHIPPED`, `CANCELLED`).
- `src/Product.java` — Immutable product entity with overloaded constructors chained via `this(...)`.
- `src/Customer.java` — Immutable customer entity with Egyptian mobile prefix and length validation.
- `src/OrderLine.java` — Immutable line item validating quantity bounds (`1..10`) and computing `lineTotal()`.
- `src/Order.java` — Aggregate root managing up to 5 `OrderLine`s and enforcing allowed status transitions.
- `src/PricingPolicy.java` — Strategy interface (`long discountFor(Order order)`).
- `src/LoyaltyDiscount.java` — `PricingPolicy` implementation for loyalty members (10%, max `10_000` piastres).
- `src/BulkDiscount.java` — `PricingPolicy` implementation for bulk orders (5% for `>= 5` total units).
- `src/Checkout.java` — Uses constructor-injected `PricingPolicy` to compute discount, 14% VAT, and final total.
- `src/Main.java` — Runs the 4 sample orders in a single polymorphic loop, prints the summary, and verifies 3 rule violations.

## How to Compile and Run

Requires JDK 21 or newer. From the project root directory:

```bash
javac -d out src/*.java
java -cp out Main
```