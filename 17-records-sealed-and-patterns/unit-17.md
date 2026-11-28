[Index](../README.md) | Previous: [16 Casting and instanceof](../16-casting-and-instanceof/unit-16.md) | Next: [18 Exception Basics](../18-exception-basics/unit-18.md)

# Records, Sealed Types, and Patterns

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: records, sealed classes and interfaces, pattern matching with `instanceof` and `switch`. Controlling Program Flow: `switch` expressions and statements with patterns. |
| Prerequisites | [Unit 06](../06-decisions-and-switch-expressions/unit-06.md) (`switch` expressions), [Unit 11](../11-classes-and-constructors/unit-11.md) (constructors), [Unit 14](../14-abstract-classes-and-interfaces/unit-14.md) (interfaces), [Unit 16](../16-casting-and-instanceof/unit-16.md) (`instanceof`). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can declare a record and say exactly which members the compiler adds to it and which declarations it forbids. You can declare a sealed hierarchy and decide whether a given subtype compiles. You can read a `switch` with type patterns, record patterns and guards, say which case is chosen for a given value, and say whether the `switch` compiles at all. These three features are the centre of what is new in the Java 21 exam, and the exam combines them in one snippet.

The unit has three parts. Each part ends at a point where you can stop for the day.

## First Mental Model

A record is a form with fixed boxes. You name the boxes once, and Java builds everything needed to fill in the form, read it, print it and compare two filled-in forms.

A sealed type is a guest list. The type itself says which types may extend or implement it directly. Nobody else gets in.

Pattern matching is asking a value two questions at once: "Are you one of these?" and, if so, "Give me your parts." Because a sealed type has a guest list, the compiler can check that a `switch` has asked about every guest. If you add a guest later and forget one `switch`, the code no longer compiles, and the compiler shows you where.

## Vocabulary

| Term | Meaning |
| --- | --- |
| record | A class declared with the word `record`, whose state is exactly the components in its header. |
| component | One name and type in the record header, such as `long cents`. |
| accessor | The method that returns a component. It has the component's name: `cents()`. |
| canonical constructor | The constructor whose parameters are the components, in header order. |
| compact constructor | The canonical constructor written without a parameter list. |
| sealed type | A class or interface that restricts which types may extend or implement it directly. |
| permitted subtype | A type that the sealed type allows as a direct subtype. |
| `non-sealed` | The modifier with which a permitted subtype opens its own branch again. |
| type pattern | A type and a variable name, as in `String text`. It matches a value of that type and gives it that name. |
| record pattern | A record type with a pattern for each component, as in `Money(long cents, String currency)`. |
| pattern variable | A variable declared by a pattern, such as `text` or `cents`. |
| guard | A condition after `when` that a matched value must also satisfy. |
| dominated | Said of a case label that can never be chosen because an earlier label catches everything it would match. |
| exhaustive | Said of a `switch` that has a matching case for every possible value of its selector. |

## Run This Unit

Open a terminal in this folder. The main example formats the result of a checkout. A checkout can be accepted, rejected, or sent to a review queue.

```sh
javac --release 21 -Xlint:all -Werror *.java
java ModernCheckoutApplication
```

Expected output:

```text
No checkout outcome
ORD-150 | accepted STANDARD customer CUS-4 | 4500 USD
ORD-151 | priority GOLD customer CUS-7 | 18900 EUR
CART-88 | rejected STOCK | keyboard unavailable
CART-89 | review queue FRAUD
Equal money: true
```

The [Worked Trace](#worked-trace) follows these six lines through the code. Before that, each rule gets its own small file with its own output.

## Part 1: Records

*Since Java 16.*

### What the Compiler Generates

**Rule: from the header of a record, the compiler generates a private final field and a public accessor for every component, a canonical constructor, and `equals`, `hashCode` and `toString`.**

`Money.java` is a record with two components:

```java
public record Money(long cents, String currency) {
    public Money {
        if (cents < 0) {
            throw new IllegalArgumentException("cents must not be negative");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("currency must not be blank");
        }
        currency = currency.toUpperCase();
    }
}
```

`RecordBasics.java` uses what was generated:

```java
Money price = new Money(4_500, "usd");
Money same = new Money(4_500, "USD");

System.out.println(price);
System.out.println(price.cents() + " " + price.currency());
System.out.println(price.equals(same) + " " + (price == same));
System.out.println(price.hashCode() == same.hashCode());
```

```sh
javac --release 21 -Xlint:all -Werror RecordBasics.java
java RecordBasics
```

Expected output:

```text
Money[cents=4500, currency=USD]
4500 USD
true false
true
```

Four facts to take from this output:

- `toString` prints the record name and every component in header order.
- The accessor is called `cents()`. There is no `getCents()`.
- `equals` is `true` when both objects are of the same record type and every component is equal. `==` still compares references, and these are two objects.
- Equal records have equal hash codes.

### Constructors of a Record

**Rule: every record object is created through the canonical constructor, and you may write that constructor in a compact form that has no parameter list and assigns no fields.**

The block `public Money { ... }` above is a compact constructor. Inside it, `cents` and `currency` are the constructor's parameters, not the fields. You may check them and you may give them new values. When the block ends, the compiler assigns the parameters to the fields. This is why `currency = currency.toUpperCase();` changes what is stored, and why `new Money(4_500, "usd")` printed `USD`.

Three things are forbidden in a compact constructor: assigning to a field (`this.currency = ...`), using `return`, and calling another constructor.

A record may have more constructors. Every other constructor must start by calling another constructor of the record with `this(...)`, so that every path ends in the canonical one. `RecordMembers.java` shows it:

```java
LineItem(String sku, long unitCents) {
    this(sku, 1, unitCents);
}
```

You can also write the canonical constructor in its long form, with the full parameter list. Then you must assign every field yourself. A record has either the long form or the compact form, never both. In both forms the constructor must be at least as accessible as the record: a `public` record cannot have a `private` canonical constructor.

### What a Record May and May Not Declare

**Rule: a record may declare anything that adds no state to its objects.**

| Allowed in a record | Not allowed |
| --- | --- |
| Static fields, static methods, static initialisers | Instance fields beyond the components |
| Instance methods | Instance initialiser blocks |
| Further constructors that call `this(...)` | An `extends` clause |
| Its own version of an accessor, `equals`, `hashCode` or `toString` | The modifier `abstract` |
| `implements` with any number of interfaces | Subclasses: a record is implicitly `final` |
| Nested types, and type parameters such as `Pair<T>` | Assigning to a component field after construction |

Every record extends `java.lang.Record`. Since a class has only one superclass, a record cannot extend anything else. A record declared inside another class is implicitly `static`.

`RecordMembers.java` uses most of the left column:

```java
record LineItem(String sku, int quantity, long unitCents) {
    static final int MAX_QUANTITY = 99;

    LineItem {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("quantity must be 1 to " + MAX_QUANTITY);
        }
        sku = sku.strip().toUpperCase();
    }
```

```java
    long totalCents() {
        return quantity * unitCents;
    }

    @Override
    public String sku() {
        return "SKU-" + sku;
    }
}
```

An accessor you write yourself must be `public`, must have the component's exact type as its return type, and must not declare checked exceptions.

```sh
javac --release 21 -Xlint:all -Werror RecordMembers.java
java RecordMembers
```

Expected output:

```text
LineItem[sku=KB-1, quantity=2, unitCents=12999]
SKU-KB-1 costs 25998
1 cable, sample costs 0
rejected: quantity must be 1 to 99
```

Compare the first two lines. The generated `toString` reads the field, which holds `KB-1`. The accessor that was written by hand returns `SKU-KB-1`. Changing an accessor does not change `toString`, `equals` or `hashCode`. The last line comes from a `try` block, which Unit 18 teaches; here it only shows that the compact constructor refused a quantity of 100.

### A Record Is Only Shallowly Immutable

**Rule: the fields of a record cannot be reassigned, but an object that a field refers to can still change.**

`RecordShallow.java` gives a record an array component. Arrays are taught in Unit 20; all you need here is that an array is an object whose contents can be changed.

```java
record Cart(String id, int[] quantities) {
}

record SafeCart(String id, int[] quantities) {
    SafeCart {
        quantities = quantities.clone();
    }
}
```

```java
int[] quantities = {1, 2};
Cart cart = new Cart("C-1", quantities);
SafeCart safeCart = new SafeCart("C-1", quantities);

quantities[0] = 99;
```

```sh
javac --release 21 -Xlint:all -Werror RecordShallow.java
java RecordShallow
```

Expected output:

```text
cart sees 99, safe cart sees 1
equal carts with equal arrays: false
```

`Cart` stored the reference it was given, so a change made from outside shows up inside the record. `SafeCart` copied the array in its compact constructor. The second line shows a related surprise: the generated `equals` compares each component with that component's own `equals`, and two different arrays are never equal that way, even with the same contents.

This is the end of Part 1.

## Part 2: Sealed Types

*Since Java 17.*

### A Sealed Type Names Its Direct Subtypes

**Rule: a `sealed` class or interface lists after `permits` the only types that may extend or implement it directly.**

```java
public sealed interface CheckoutOutcome
        permits CheckoutAccepted, CheckoutRejected, CheckoutReview {
}
```

Any other class that writes `implements CheckoutOutcome` does not compile. Three conditions apply to the types on the list:

- Each one must really extend or implement the sealed type directly.
- Each one must be in the same package as the sealed type. In a named module (Unit 38) the same module is enough.
- Each one must carry one of the modifiers of the next rule.

The `permits` clause may be left out when all the permitted subtypes are declared in the same source file as the sealed type. The compiler then takes the list from the file.

`sealed`, `permits` and `non-sealed` only have their special meaning in these positions. A variable named `permits` still compiles.

### Every Permitted Subtype Chooses final, sealed or non-sealed

**Rule: a permitted subtype must say how its own branch continues: `final` ends it, `sealed` restricts it again, `non-sealed` opens it to everyone.**

`SealedPayments.java` shows every choice in one hierarchy:

```java
sealed interface Payment permits Card, Cash, Voucher, Invoice {
}

record Card(String lastDigits) implements Payment {
}

enum Cash implements Payment { EUR, USD }

abstract static sealed class Voucher implements Payment permits GiftVoucher, PromoVoucher {
}

static final class GiftVoucher extends Voucher {
}

static final class PromoVoucher extends Voucher {
}

static non-sealed class Invoice implements Payment {
}

static class LateInvoice extends Invoice {
}
```

- `Card` is a record. A record is implicitly `final`, so it needs no modifier.
- `Cash` is an enum. An enum is implicitly `final` as well, unless one of its constants has a body.
- `Voucher` is `sealed` and has a list of its own.
- `Invoice` is `non-sealed`. `LateInvoice` extends it without appearing on any list and without any modifier, because the guest list of `Payment` only controls direct subtypes.

A permitted interface can only be `sealed` or `non-sealed`, since an interface cannot be `final`.

The main example makes the same choice for reviews: `CheckoutReview` is a `non-sealed` class, and `FraudReview` extends it freely.

### A Switch over a Sealed Type Needs No default

**Rule: when a `switch` covers every permitted subtype of a sealed selector type, it is exhaustive without `default`.**

```java
static String describe(Payment payment) {
    return switch (payment) {
        case Card card -> "card ending " + card.lastDigits();
        case Cash cash -> "cash in " + cash;
        case GiftVoucher gift -> "gift voucher";
        case PromoVoucher promo -> "promo voucher";
        case Invoice invoice -> "invoice";
    };
}
```

The compiler reasons along the guest lists. `Voucher` is abstract and sealed, so covering `GiftVoucher` and `PromoVoucher` covers every voucher. `Invoice` is open, so only a case for `Invoice` itself covers the branch; that case also receives every `LateInvoice`.

```sh
javac --release 21 -Xlint:all -Werror SealedPayments.java
java SealedPayments
```

Expected output:

```text
card ending 4242
cash in EUR
promo voucher
invoice
```

Leaving out `default` is a deliberate choice. If a fifth payment type joins the list later, this `switch` stops compiling until it handles the newcomer. A `default` would silently swallow it.

This is the end of Part 2.

## Part 3: Pattern Matching

### Type Patterns and Their Scope

*Since Java 16.*

**Rule: `value instanceof Line line` tests the type and, if the test succeeds, declares `line` as a variable of that type; the variable exists only where the test is known to have succeeded.**

Unit 16 introduced this form. What the exam tests is the scope. `PatternBasics.java` has both directions:

```java
if (value instanceof Line line && line.end().x() > 0) {
    System.out.println("type pattern: " + line.end());
}
```

To the right of `&&`, the test has succeeded, so `line` exists. To the right of `||` it would not exist, because `||` only evaluates its right side when the test failed.

```java
static String describe(Object value) {
    if (!(value instanceof Line line)) {
        return "not a line";
    }
    return "a line starting at " + line.start();
}
```

Here the `if` block leaves the method whenever the test fails. Every statement after the block can only be reached when the test succeeded, so `line` is in scope there. `null` never matches a type pattern in `instanceof`: `describe(null)` returns `not a line`.

### Record Patterns

*Since Java 21.*

**Rule: a record pattern matches a record of the named type and matches each component against the pattern written in its position.**

```java
if (value instanceof Line(Point start, Point end)) {
    System.out.println("record pattern: " + start + " to " + end);
}
if (value instanceof Line(Point(var x1, var y1), Point(int x2, int y2))) {
    System.out.println("nested pattern: " + (x2 - x1) + " across, " + (y2 - y1) + " up");
}
```

A record pattern must list a pattern for every component, in header order. The names are free: they do not have to be the component names. A component pattern may itself be a record pattern, which is called nesting. `var` lets the compiler take the type from the component.

How `null` is treated depends on the kind of pattern in that position:

```java
Object broken = new Line(null, new Point(1, 1));
System.out.println("null start, Point(var x, var y): " + (broken instanceof Line(Point(var x, var y), var end)));
System.out.println("null start, var start: " + (broken instanceof Line(var start, var end)));
```

A nested record pattern has to take the component apart, so it does not match `null`. A type pattern or `var` in the same position accepts whatever the component holds, including `null`.

```sh
javac --release 21 -Xlint:all -Werror PatternBasics.java
java PatternBasics
```

Expected output:

```text
type pattern: Point[x=3, y=4]
record pattern: Point[x=0, y=0] to Point[x=3, y=4]
nested pattern: 3 across, 4 up
a line starting at Point[x=0, y=0]
not a line
not a line
null start, Point(var x, var y): false
null start, var start: true
```

### Pattern Labels, Guards and Order

*Since Java 21.*

**Rule: a `switch` tries its pattern labels from top to bottom and takes the first one whose pattern matches and whose guard, if any, is `true`.**

`PatternSwitch.java`:

```java
static String route(Shipment shipment) {
    return switch (shipment) {
        case null -> "nothing to route";
        case Parcel(String id, double kilograms) when kilograms > 30 -> id + ": freight";
        case Parcel(String id, double kilograms) -> id + ": van";
        case Letter(String id, boolean registered) when registered -> id + ": courier";
        case Letter letter -> letter.id() + ": post";
    };
}
```

A guard is written with `when` after the pattern and may use the pattern variables. Because order decides, the compiler rejects an order in which a label could never be reached. The rules it applies:

- A label without a guard dominates every later label for the same type or a subtype. `case Parcel p` before the guarded `Parcel` label does not compile. Neither does `case CharSequence c` before `case String s`.
- A label with a guard dominates nothing. The compiler does not try to work out what a guard covers.
- A pattern label must not come after `default`.
- A constant label such as `case 1` must come before an unguarded pattern label that would match it, such as `case Integer number`.

A guard also does not count towards exhaustiveness. If the unguarded `Parcel` label were removed from `route`, the `switch` would no longer compile, because for all the compiler knows there are parcels that fail the guard.

The second method switches on `Object`, which has no guest list. Such a `switch` needs a `default`:

```java
static String size(Object value) {
    return switch (value) {
        case Integer number when number > 100 -> "large number";
        case Integer number -> "number";
        case String text -> "text of " + text.length();
        case null, default -> "something else";
    };
}
```

```sh
javac --release 21 -Xlint:all -Werror PatternSwitch.java
java PatternSwitch
```

Expected output:

```text
P-1: freight
P-2: van
L-1: courier
L-2: post
nothing to route
large number, number, text of 8, something else, something else
```

Two more rules complete the picture. A `switch` expression must always be exhaustive. A `switch` statement must be exhaustive as soon as it uses a pattern label or `case null`; only the old kind of statement, over numbers, strings and enum constants, may leave values out.

### null in a Pattern Switch

*Since Java 21.*

**Rule: a `switch` throws `NullPointerException` for a `null` selector unless it has a `case null` label; `default` does not catch `null`.**

This holds for every `switch`, exhaustive or not. `case null` may stand alone, as in `route`, or be combined with `default` in exactly one form: `case null, default`, as in `size`. It cannot be combined with a pattern, so `case null, String text` does not compile.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: there is no `get` prefix.**

```java
Money price = new Money(4_500, "USD");
System.out.println(price.getCents());
```

```text
error: cannot find symbol
  symbol:   method getCents()
```

Fix: `price.cents()`.

**Trap 2: assigning a field in a compact constructor.**

```java
Money {
    this.currency = currency.toUpperCase();
}
```

```text
error: cannot assign a value to final variable currency
```

Fix: `currency = currency.toUpperCase();`. Change the parameter; the compiler assigns the field after the block.

**Trap 3: an instance field in a record.**

```java
record Money(long cents, String currency) {
    private int scale = 2;
}
```

```text
error: field declaration must be static
```

Fix: `private static final int SCALE = 2;`, or make it a component.

**Trap 4: a second constructor that assigns the fields itself.**

```java
Money(long cents) {
    this.cents = cents;
    this.currency = "EUR";
}
```

```text
error: constructor is not canonical, so its first statement must invoke another constructor of class Money
```

Fix: `this(cents, "EUR");` as the first statement.

**Trap 5: a permitted class without a modifier.**

```java
sealed interface Outcome permits Accepted, Rejected {
}

static class Rejected implements Outcome {
}
```

```text
error: sealed, non-sealed or final modifiers expected
```

Fix: `static final class Rejected implements Outcome`. Being on the list is not enough; the class must also choose how its branch continues.

**Trap 6: a new permitted subtype breaks a `switch` without `default`.**

```java
return switch (outcome) {
    case Accepted accepted -> "accepted " + accepted.orderId();
    case Rejected rejected -> "rejected: " + rejected.reason();
};
```

With `Delayed` on the list of `Outcome`:

```text
error: the switch expression does not cover all possible input values
```

Fix: add `case Delayed delayed -> ...`. This error is the benefit of sealing, not a nuisance.

**Trap 7: the general case before the special case.**

```java
case Money money -> "an amount";
case Money(long cents, String currency) when cents >= 10_000 -> "a large amount";
```

```text
error: this case label is dominated by a preceding case label
```

Fix: put the guarded label first.

**Trap 8: `default` does not catch `null`.**

```java
return switch (outcome) {
    case Accepted accepted -> "accepted";
    default -> "not accepted";
};
```

`format(null)` throws `java.lang.NullPointerException`. Fix: `case null, default -> "not accepted";`.

**Trap 9: a pattern variable after `||`.**

```java
if (value instanceof String text || text.isEmpty()) {
```

```text
error: cannot find symbol
  symbol:   variable text
```

Fix: use `&&`. The right side of `||` runs when the test failed, and then there is no `text`.

## Worked Trace

Now back to the main example. `CheckoutOutcomeFormatter.java` contains one `switch`:

```java
public String format(CheckoutOutcome outcome) {
    return switch (outcome) {
        case null -> "No checkout outcome";
        case CheckoutAccepted(
                String orderId,
                CustomerRef(String customerId, String tier),
                Money(long cents, String currency)) when cents >= 10_000 ->
                orderId + " | priority " + tier + " customer " + customerId
                        + " | " + cents + " " + currency;
        case CheckoutAccepted(
                String orderId,
                CustomerRef(String customerId, String tier),
                Money(long cents, String currency)) ->
                orderId + " | accepted " + tier + " customer " + customerId
                        + " | " + cents + " " + currency;
        case CheckoutRejected(
                String cartId,
                RejectionReason(String code, String message)) ->
                cartId + " | rejected " + code + " | " + message;
        case CheckoutReview review ->
                review.cartId() + " | review queue " + review.queue();
    };
}
```

`ModernCheckoutApplication` calls it five times. Number the labels 1 to 5 from the top.

| Call | Labels tried | Pattern variables of the chosen label | Result |
| --- | --- | --- | --- |
| `format(null)` | 1 matches. | none | `No checkout outcome` |
| `ORD-150`, 4,500 cents, tier `standard` | 2: the pattern matches, the guard `4500 >= 10_000` is `false`. 3 matches. | `orderId` ORD-150, `customerId` CUS-4, `tier` STANDARD, `cents` 4500, `currency` USD | `ORD-150 \| accepted STANDARD customer CUS-4 \| 4500 USD` |
| `ORD-151`, 18,900 cents, tier `gold` | 2: the pattern matches and the guard is `true`. | `orderId` ORD-151, `customerId` CUS-7, `tier` GOLD, `cents` 18900, `currency` EUR | `ORD-151 \| priority GOLD customer CUS-7 \| 18900 EUR` |
| `CheckoutRejected` for `CART-88` | 2 and 3: wrong type. 4 matches. | `cartId` CART-88, `code` STOCK, `message` keyboard unavailable | `CART-88 \| rejected STOCK \| keyboard unavailable` |
| `FraudReview` for `CART-89` | 2, 3 and 4: wrong type. 5 matches, because a `FraudReview` is a `CheckoutReview`. | `review` | `CART-89 \| review queue FRAUD` |

Three details are worth a second look.

The tier was passed in as `"standard"` and comes out as `STANDARD`. The compact constructor of `CustomerRef` changed the parameter before it was stored. The pattern reads what is stored.

The `switch` has no `default` and still compiles. `CheckoutOutcome` permits three types. Label 3 covers every `CheckoutAccepted`, label 4 every `CheckoutRejected`, label 5 every `CheckoutReview` and all its subclasses. Label 2 has a guard and contributes nothing to this count.

Labels 3 and 4 use nested record patterns, and a nested record pattern does not match a `null` component. They still cover their types completely as far as the compiler is concerned. If a record really held `null` there, no label would match and the `switch` would throw a `MatchException`. The compact constructors of `CheckoutAccepted` and `CheckoutRejected` refuse `null` components, so that cannot happen here.

The sixth line of the output, `Equal money: true`, compares `new Money(4_500, "usd")` with `new Money(4_500, "USD")`. Both store `USD`, and records are equal when their components are equal.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    record Money(long cents, String currency) {
        Money {
            currency = currency.toUpperCase();
        }

        Money(long cents) {
            this(cents, "eur");
        }
    }

    public static void main(String[] args) {
        Money first = new Money(500);
        Money second = new Money(500, "EUR");
        System.out.println(first + " " + first.equals(second) + " " + (first == second));
    }
}
```

- [ ] A. `Money[cents=500, currency=eur] false false`
- [ ] B. `Money[cents=500, currency=EUR] true false`
- [ ] C. `Money[cents=500, currency=EUR] true true`
- [ ] D. `Money(500, EUR) true false`
- [ ] E. It does not compile, because a record cannot have two constructors.

<details><summary>Show answer</summary>

B. The one-argument constructor calls the canonical constructor with `"eur"`. The compact constructor changes the parameter to `EUR` before the field is assigned, so both objects hold the same components and `equals` is `true`. They are still two objects, so `==` is `false`. A is wrong because the delegating constructor goes through the compact one. C is wrong because `==` compares references. D is wrong because `toString` uses square brackets and names each component. E is wrong because further constructors are allowed when they start with `this(...)`.

[Read more](#constructors-of-a-record)
</details>

<br>

2. Choose three. Which declarations inside the record do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    record Order(String id, int items) {
        static int created;

        Order {
            if (items < 0) {
                items = 0;
            }
            this.id = id.strip();
        }

        Order(String id) {
            this.id = id;
            this.items = 1;
        }

        String id() {
            return id.toUpperCase();
        }

        int doubled() {
            return items * 2;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Order(" a-1 ").doubled());
    }
}
```

- [ ] A. `static int created;`
- [ ] B. `items = 0;` in the compact constructor
- [ ] C. `this.id = id.strip();` in the compact constructor
- [ ] D. The constructor `Order(String id)`
- [ ] E. The method `String id()`
- [ ] F. The method `int doubled()`

<details><summary>Show answer</summary>

C, D and E. C fails because a compact constructor must not assign the fields; the compiler does that after the block. D fails because a constructor that is not canonical must start with `this(...)`. E fails because an accessor written by hand must be `public`. A compiles: static fields are allowed. B compiles: in a compact constructor, `items` is a parameter and may be changed. F compiles: a record may have any instance methods.

[Read more](#what-a-record-may-and-may-not-declare)
</details>

<br>

3. Choose two. Which class declarations do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    sealed interface Outcome permits Accepted, Rejected, Review {
    }

    record Accepted() implements Outcome {
    }

    static final class Rejected implements Outcome {
    }

    static non-sealed class Review implements Outcome {
    }

    static class FraudReview extends Review {
    }

    static final class Late implements Outcome {
    }

    static final class Paused extends Accepted {
    }

    public static void main(String[] args) {
        Outcome outcome = new FraudReview();
        System.out.println(outcome instanceof Review);
    }
}
```

- [ ] A. `Accepted`, because it has no `final`, `sealed` or `non-sealed` modifier
- [ ] B. `Review`, because a permitted subtype cannot be open
- [ ] C. `FraudReview`, because it is not on the `permits` list
- [ ] D. `Late`
- [ ] E. `Paused`

<details><summary>Show answer</summary>

D and E. `Late` implements `Outcome` directly without being on its `permits` list. `Paused` extends a record, and a record is implicitly `final`. A is wrong for the same reason: a record needs no modifier because it is already final. B is wrong because `non-sealed` is one of the three allowed choices. C is wrong because `FraudReview` is not a direct subtype of `Outcome`; it extends the open class `Review`.

[Read more](#every-permitted-subtype-chooses-final-sealed-or-non-sealed)
</details>

<br>

4. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q04 {
    sealed interface Shipment permits Parcel, Letter {
    }

    record Parcel(String id, int kilograms) implements Shipment {
    }

    record Letter(String id, boolean registered) implements Shipment {
    }

    static String route(Shipment shipment) {
        return switch (shipment) {
            case Parcel parcel when parcel.kilograms() > 30 -> "freight";
            case Parcel(String id, int kilograms) when kilograms > 5 -> "van";
            case Parcel parcel -> "bike";
            case Letter(var id, var registered) when registered -> "courier";
            case Letter letter -> "post";
        };
    }

    public static void main(String[] args) {
        System.out.println(route(new Parcel("P1", 30)) + " " + route(new Parcel("P2", 5))
                + " " + route(new Letter("L1", false)) + " " + route(new Parcel("P3", 31)));
    }
}
```

- [ ] A. `freight bike post freight`
- [ ] B. `van van post freight`
- [ ] C. `van bike post freight`
- [ ] D. `van bike courier freight`
- [ ] E. It does not compile, because there are three labels for `Parcel`.

<details><summary>Show answer</summary>

C. A parcel of 30 kg fails `> 30` and passes `> 5`: `van`. A parcel of 5 kg fails both guards and reaches the unguarded label: `bike`. The letter is not registered, so the guard fails and the last label gives `post`. A parcel of 31 kg passes the first guard: `freight`. A is wrong because 30 is not greater than 30. B is wrong because 5 is not greater than 5. D is wrong because `registered` is `false`. E is wrong because guarded labels dominate nothing; only an unguarded label placed before them would be an error.

[Read more](#pattern-labels-guards-and-order)
</details>

<br>

5. What is the result? (Objective: Controlling Program Flow)

```java
public class Q05 {
    sealed interface Outcome permits Accepted, Rejected {
    }

    record Accepted() implements Outcome {
    }

    record Rejected() implements Outcome {
    }

    static String label(Outcome outcome) {
        return switch (outcome) {
            case Accepted accepted -> "ok";
            default -> "other";
        };
    }

    public static void main(String[] args) {
        System.out.println(label(new Rejected()));
        System.out.println(label(null));
        System.out.println("end");
    }
}
```

- [ ] A. `other`, then `other`, then `end`
- [ ] B. `other`, then a `NullPointerException`
- [ ] C. A `NullPointerException`, and nothing is printed
- [ ] D. It does not compile, because `Rejected` has no case.
- [ ] E. It does not compile, because a sealed selector must not have `default`.

<details><summary>Show answer</summary>

B. `Rejected` is handled by `default`. A `null` selector is not: without `case null`, the `switch` throws `NullPointerException` before any label is tried, and `end` is never printed. A is wrong because `default` does not catch `null`. C is wrong because the first call completes normally. D is wrong because `default` makes the `switch` exhaustive. E is wrong because `default` is allowed with a sealed selector; it is only unwise.

[Read more](#null-in-a-pattern-switch)
</details>

<br>

6. What is the result? (Objective: Controlling Program Flow)

```java
public class Q06 {
    static String kind(Object value) {
        return switch (value) {
            case Integer number when number > 0 -> "positive";
            case Integer number -> "integer";
            case CharSequence characters -> "characters";
            case String text -> "text";
            case Number number -> "number";
            default -> "other";
        };
    }

    public static void main(String[] args) {
        System.out.println(kind(7) + " " + kind("seven") + " " + kind(7.0));
    }
}
```

- [ ] A. `positive characters number`
- [ ] B. `positive text number`
- [ ] C. It does not compile because of `case Integer number`.
- [ ] D. It does not compile because of `case String text`.
- [ ] E. It does not compile because of `case Number number`.

<details><summary>Show answer</summary>

D. `String` implements `CharSequence`, so the unguarded label `case CharSequence characters` catches every string, and the later `case String text` can never be chosen. The compiler reports it as dominated. C is wrong because the label before it has a guard, and a guarded label dominates nothing. E is wrong because `Number` is the supertype: a supertype after its subtype `Integer` is the correct order. A and B are wrong because the code does not compile; with the `String` label moved above the `CharSequence` label it would print B.

[Read more](#pattern-labels-guards-and-order)
</details>

<br>

7. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    static String clean(Object value) {
        if (!(value instanceof String text) || text.isBlank()) {
            return "skip";
        }
        return text.strip().toUpperCase();
    }

    static int size(Object value) {
        if (value instanceof Integer number && number > 10) {
            return number;
        }
        return value instanceof String text ? text.length() : -1;
    }

    public static void main(String[] args) {
        System.out.println(clean(" kb ") + " " + clean(42) + " " + clean("  "));
        System.out.println(size(42) + " " + size(7) + " " + size("seven"));
    }
}
```

- [ ] A. `KB skip skip`, then `42 -1 5`
- [ ] B. `KB skip skip`, then `42 7 5`
- [ ] C. `KB skip`, followed by an empty string, then `42 -1 5`
- [ ] D. It does not compile, because `text` is used after `||`.
- [ ] E. It does not compile, because `text` is used after the `if` block.

<details><summary>Show answer</summary>

A. In `clean`, the right side of `||` runs only when `!(value instanceof String text)` is `false`, which means the test succeeded, so `text` exists there. The `if` block always returns, so after it the test must have succeeded as well. In `size`, 7 is an `Integer` but not greater than 10, so the method goes on to the last line, where 7 is not a `String`: -1. B is wrong for that reason. C is wrong because a string of two spaces is blank, so `clean` returns `skip` for it. D and E are wrong because the negation turns the scope around: with `!`, the variable is in scope where the whole condition is `false`.

[Read more](#type-patterns-and-their-scope)
</details>

<br>

8. What does this code print, line by line? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    record Address(String city) {
    }

    record Customer(String name, Address address) {
    }

    static String city(Object value) {
        return switch (value) {
            case Customer(String name, Address(String city)) -> name + " in " + city;
            case Customer(String name, var address) -> name + " without address";
            default -> "unknown";
        };
    }

    public static void main(String[] args) {
        System.out.println(city(new Customer("Ada", new Address("Paris"))));
        System.out.println(city(new Customer("Bob", null)));
        System.out.println(city(new Customer("Cy", new Address(null))));
    }
}
```

- [ ] A. `Ada in Paris`, then `Bob without address`, then `Cy in null`
- [ ] B. `Ada in Paris`, then `Bob without address`, then `Cy without address`
- [ ] C. `Ada in Paris`, then `unknown`, then `Cy in null`
- [ ] D. `Ada in Paris`, then a `NullPointerException`
- [ ] E. It does not compile, because the second label is dominated by the first.

<details><summary>Show answer</summary>

A. For Bob, the address is `null`. The nested record pattern `Address(String city)` cannot take `null` apart, so the first label does not match; `var address` accepts `null`, so the second does. For Cy, the address exists and its city is `null`. The type pattern `String city` in a component position accepts `null`, so the first label matches and prints `null`. B is wrong because only a nested record pattern refuses `null`, not a type pattern. C is wrong because the second label matches Bob. D is wrong because a pattern that does not match is simply skipped. E is wrong because the first label does not match every `Customer`, as Bob shows.

[Read more](#record-patterns)
</details>

<br>

9. What is the result? (Objective: Controlling Program Flow)

```java
public class Q09 {
    sealed interface Outcome permits Accepted, Rejected, Review {
    }

    record Accepted() implements Outcome {
    }

    record Rejected() implements Outcome {
    }

    static non-sealed class Review implements Outcome {
    }

    static final class FraudReview extends Review {
    }

    static String label(Outcome outcome) {
        return switch (outcome) {
            case Accepted accepted -> "accepted";
            case Rejected rejected -> "rejected";
            case FraudReview fraud -> "fraud review";
        };
    }

    public static void main(String[] args) {
        System.out.println(label(new FraudReview()));
    }
}
```

- [ ] A. `fraud review`
- [ ] B. It does not compile, because `FraudReview` is not on the `permits` list.
- [ ] C. It does not compile, because a `final` class cannot extend a `non-sealed` class.
- [ ] D. It does not compile, because the `switch` is not exhaustive.

<details><summary>Show answer</summary>

D. `Review` is `non-sealed`: it can be instantiated itself and can have any number of subclasses. A case for `FraudReview` covers only one of them, so the compiler reports that the `switch` expression does not cover all possible input values. Replacing the last label with `case Review review` fixes it. A is wrong because the code does not compile. B is wrong because only direct subtypes of `Outcome` must be on the list. C is wrong because any class may extend a `non-sealed` class.

[Read more](#a-switch-over-a-sealed-type-needs-no-default)
</details>

<br>

10. What does this code print? Arrays are taught in Unit 20; `{1, 2}` creates an array with the two values, and `quantities[0]` is its first element. (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    record Basket(String owner, int[] quantities) {
    }

    public static void main(String[] args) {
        int[] quantities = {1, 2};
        Basket first = new Basket("Ada", quantities);
        Basket second = new Basket("Ada", quantities);
        Basket third = new Basket("Ada", new int[] {1, 2});
        quantities[0] = 5;
        System.out.println(first.equals(second) + " " + first.equals(third) + " " + first.quantities()[0]);
    }
}
```

- [ ] A. `true true 1`
- [ ] B. `true true 5`
- [ ] C. `true false 5`
- [ ] D. `false false 5`
- [ ] E. `true false 1`

<details><summary>Show answer</summary>

C. `first` and `second` hold the same owner and a reference to the same array, so their components are equal. `third` holds a different array. The generated `equals` compares array components with the array's own `equals`, which only asks whether it is the same object: `false`. The record stored the reference, not a copy, so the change made through `quantities` is visible through `first`. A and B are wrong about `third`. D is wrong because two records need not be the same object to be equal. E is wrong because a record does not copy its components.

[Read more](#a-record-is-only-shallowly-immutable)
</details>

## Practice Lab

Write `ShipmentTracker.java` in a folder of your own: one file, with the types below nested in the class `ShipmentTracker`, as the quiz files do it.

1. Declare a record `Location(String city, String country)`. Its compact constructor rejects a `null` or blank city or country with an `IllegalArgumentException` and stores the country in upper case.
2. Declare a sealed interface `Shipment` that permits exactly three records: `Packed(String orderId)`, `InTransit(String orderId, Location location, int hoursLeft)` and `Delivered(String orderId, String signedBy)`.
3. Give `InTransit` a compact constructor that rejects a negative `hoursLeft`.
4. Write `static String describe(Shipment shipment)` as one `switch` expression without `default`. Use a nested record pattern for the location. A shipment with 24 hours or less to go is described differently from one with more. `null` gives `no shipment`.
5. In `main`, print `describe` for one packed shipment, one in transit with 6 hours left, one in transit with 50 hours left, one delivered, and `null`. Then print whether `new Location("Lyon", "fr")` equals `new Location("Lyon", "FR")`.
6. Write down the six lines you expect before you run it with `java ShipmentTracker.java`.
7. Swap the two `InTransit` labels, read the compiler's message, and swap them back.
8. Add a fourth record `Lost(String orderId)` to the `permits` list, read the compiler's message for `describe`, and add the missing case.

Try it before you open the model solution in [`solution/ShipmentTracker.java`](solution/ShipmentTracker.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 18](../18-exception-basics/unit-18.md) explains the exceptions that the compact constructors of this unit throw: where they travel and how they are caught.
