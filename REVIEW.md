# Business Rules Review — Shahn Store Order Domain Model

| | |
| :--- | :--- |
| Reviewer | Member 5 — Checkout & Quality Review |
| Branch | `feature/member5-checkout` |
| Base commit | `9ea8f45` (`main`, after `git pull`) |
| Date | 2026-12-01 |
| Scope | BR-01 → BR-08, encapsulation, polymorphism/SOLID, types and naming, README accuracy |
| Method | Static review of every source file, clean compile, and a throwaway smoke test that reproduces the brief's test data |

No teammate file was modified during this review. The only source change on this branch is `src/Checkout.java` (Member 5's deliverable), plus this report.

## 1. Verdict

| Rule | Enforcing class | Verdict | Comment |
| :--- | :--- | :--- | :--- |
| BR-01 | `Product` | Pass (rule) / Gap (Step 1) | Validation and immutability are correct; the required second constructor with `this(...)` is missing (F-03). |
| BR-02 | `Customer` | Pass (rule) / Doc mismatch | Phone validation is correct; the constructor parameter order differs from the README (F-02). |
| BR-03 | `OrderLine` | Pass (rule) / API typo | Quantity bounds and `lineTotal()` are correct; `geProduct()` is misnamed (F-01). |
| BR-04 | `Order` | Pass | 5-line cap, `NEW` start status, live subtotal. |
| BR-05 | `Order` | Pass | Transitions and cancellation match the brief, including the exact exception message. |
| BR-06 | `LoyaltyDiscount` | Pass | 10% with the 10_000 cap, 0 for non-members. |
| BR-07 | `BulkDiscount` | Pass | 5% at 5+ total units, 0 otherwise. |
| BR-08 | `Checkout` | Pass | Implemented on this branch and verified against the brief's figures. |

## 2. Verification performed

Environment: JDK 11.0.26 (the only JDK installed locally). The source is compatible with it, but the brief requires JDK 21+ — run the final demo on 21.

```bash
javac -Xlint:all -d out src/*.java   # compiled with no warnings
```

A throwaway harness outside the repository then exercised the model. It is not committed.

### 2.1 Brief test data (piastres)

| Order | Policy | Subtotal | Discount | VAT | Total | Brief expectation |
| :--- | :--- | ---: | ---: | ---: | ---: | :--- |
| O-1001 | Loyalty (cap applied) | 150_000 | 10_000 | 19_600 | 159_600 | EGP 1,596.00 — match |
| O-1002 | Bulk | 165_000 | 8_250 | 21_945 | 178_695 | EGP 1,786.95 — match |
| O-1003 | Loyalty (non-member) | 80_000 | 0 | 11_200 | 91_200 | EGP 912.00 — match |
| O-1004 | Bulk (3 units) | 205_000 | 0 | 28_700 | 233_700 | EGP 2,337.00 — match |

Summary-level figures also match: paid/shipped **3**, cancelled **1**, revenue **571_995** (EGP 5,719.95), discounts **18_250** (EGP 182.50).

### 2.2 Edge and rule checks

- VAT floors instead of rounding up: net 10_001 → VAT 1_400, total 11_401.
- `new Checkout(null)` throws `IllegalArgumentException`.
- `discount(null)`, `vat(null)` and `total(null)` throw `IllegalArgumentException`.
- `Checkout` contains no `new LoyaltyDiscount()`, no `new BulkDiscount()`, no `instanceof` and no casts.
- `new Product("CBL-1M", "USB-C Cable", 0)` is rejected.
- `ship()` on a `NEW` order throws exactly `cannot ship order O-1003 in status NEW`.
- The three Step 6 violations are rejected:
  - add a line to PAID O-1001 → `cannot add line to order O-1001 in status PAID`
  - cancel SHIPPED O-1002 → `cannot cancel order O-1002 in status SHIPPED`
  - add quantity 12 → `Quantity must be between 1 and 10, got: 12`

## 3. Findings

### F-01 — Major — `OrderLine.geProduct()` is misnamed

`src/OrderLine.java:23`

```java
public Product geProduct(){ return product;}
```

The getter is missing the `t` in `getProduct()`. Nothing calls it today, so the project still compiles, but it is a latent public-API bug: any caller written from the documented naming (`getProduct()`) fails to compile, and the demo can expose it.

**Recommendation:** rename to `getProduct()`. No other file references it, so the change is safe now.
**Owner:** Member 2.

### F-02 — Major — `Customer` constructor order contradicts the README

`src/Customer.java:7` vs `README.md:10`

```java
// code
public Customer(String name, String id, String phoneNumber, boolean loyaltyMember)

// README
Customer(String id, String name, String phone, boolean loyalty)
```

The first two parameters are both `String`, so a call written from the README (`new Customer("C-001", "Aya", ...)`) compiles but silently swaps the ID and the name. This is the highest integration risk for `Main` (Member 6).

**Recommendation:** pick one order and apply it to both code and README before `Main` is written. Aligning the README to the code is the smaller change.
**Owner:** Member 1 (code) / Member 2 (README) / Member 6 (consumer).

### F-03 — Major — `Product` is missing the second `this(...)` constructor required by Step 1

`src/Product.java:18` vs `README.md:21`

Step 1 of the brief asks for a second `Product` constructor that chains to the first with `this(...)`, and the README states that this exists. Only one constructor is present.

**Recommendation:** add a delegating constructor while keeping all validation in the main one — for example an `int` price overload that calls `this(sku, name, (long) unitPrice)`, or a documented default-price constructor.
**Owner:** Member 1.

### F-04 — Minor — `unit_price` / `getUnit_price()` break camelCase naming

`src/Product.java:4,14`

The field and getter use underscores, while the README and the rest of the code use camelCase (`unitPrice`). The brief grades clean naming.

**Recommendation:** rename to `unitPrice` / `getUnitPrice()` and update the call site in `OrderLine.lineTotal()`. Coordinate with Member 2 because it touches their file.
**Owner:** Member 1 (with Member 2).

### F-05 — Minor — README compile instructions assume the repository root

`README.md:36-37`

`javac *.java` only works after `cd src`, because all sources live in `src/`. As written, the command fails from the repository root.

**Recommendation:** document `cd src` before compiling, or use `javac -d out src/*.java`.
**Owner:** Member 2.

### F-06 — Note — `Main.java` is still empty

`README.md:29` already describes the loop, the summary and the three rule checks, but `src/Main.java` is empty (Member 6's deliverable). The line-for-line output and the "Rejected: …" lines cannot be verified until it exists. Everything `Main` needs from `Checkout` is ready.

### F-07 — Note — Discount rounding

`LoyaltyDiscount` and `BulkDiscount` use integer division, so fractional piastres are floored. BR-06 and BR-07 do not specify rounding; this is consistent with BR-08's floor rule and is accepted.

## 4. Grading checklist

| Criterion | Result |
| :--- | :--- |
| Every field private, no setters | Pass — verified across all classes |
| Invalid products, customers and lines rejected | Pass — constructors and actions throw with clear messages |
| Status moves only `NEW → PAID → SHIPPED`, cancels only from `NEW`/`PAID` | Pass |
| Two `PricingPolicy` implementations | Pass |
| `Checkout` receives its policy, no `instanceof` or casts | Pass |
| Loop output matches the brief exactly | Pending — `Main` (Member 6) |
| Three rule violations rejected | Pass at domain level; the printed lines depend on `Main` |
| README maps every rule to class and method | Pass, with the F-05 doc fix |

## 5. Suggested order before merging to `main`

1. F-02 — before `Main` is written, to avoid silently swapped customer data.
2. F-01 and F-03 — small, isolated fixes from Members 1 and 2.
3. Member 6 implements `Main`, then run the line-for-line output check and the three `Rejected:` checks.
4. F-04 and F-05 — naming and documentation cleanup.
