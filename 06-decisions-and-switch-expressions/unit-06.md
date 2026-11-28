[Index](../README.md) | Previous: [05 Math, StringBuilder, and Precedence](../05-math-stringbuilder-and-precedence/unit-05.md) | Next: [07 Loops, Labels, and Assertions](../07-loops-labels-and-assertions/unit-07.md)

# Decisions and Switch Expressions

| | |
| --- | --- |
| Exam objective | Controlling Program Flow: create program flow control constructs including `if`/`else`, `switch` statements and expressions. |
| Prerequisites | [Unit 02](../02-values-and-primitive-types/unit-02.md) (`boolean` expressions, short-circuiting) and [Unit 04](../04-operators-casting-and-promotion/unit-04.md) (the conditional operator and its type). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can follow any `if`/`else` chain, including one written without braces, and say which statements run. You can read both forms of `switch`, the old one with colons and the newer one with arrows, and predict what runs for a given value, including fall-through. You can tell a `switch` statement from a `switch` expression, and you know the conditions under which each of them compiles: which types may be switched on, what a case label may be, and when every value must be covered. Patterns in a `switch` build on this unit and follow in Unit 17.

## First Mental Model

An `if` is a gate with a guard. The guard asks one yes/no question and opens one of two paths.

A `switch` is a row of doors with labels. Java looks at one value and walks to the door whose label matches. What happens then depends on the form:

- With **colons**, the label is only an entrance. Once inside, Java keeps walking through the rooms that follow, past the other labels, until a `break` lets it out.
- With **arrows**, each door leads to exactly one room. Java does what is in that room and leaves.

A `switch` can also be a question instead of an instruction: "which value belongs to this label?" Then it is an expression, it produces a value, and Java insists that there is a door for every value that could arrive.

## Vocabulary

| Term | Meaning |
| --- | --- |
| statement | An instruction that does something, such as an assignment or an `if`. |
| block | Statements between `{` and `}`. A block counts as one statement and has its own scope. |
| selector | The value in the parentheses after `switch`. |
| case label | A value after `case` that the selector is compared with. |
| `default` | The label that matches when no case label does. |
| fall-through | In the colon form, running on from one label's statements into the next label's statements. |
| `break` | The statement that leaves a `switch`. |
| switch statement | A `switch` used as an instruction. It produces no value. |
| switch expression | A `switch` used as a value, for example on the right of `=` or after `return`. |
| `yield` | The statement that gives a switch expression its value from inside a block. |
| exhaustive | Covering every value the selector can have. |
| enum | A type with a fixed list of named values, such as `DestinationZone.LOCAL`. Enums are taught in Unit 15. |

## Run This Unit

Open a terminal in this folder. The main example decides how an order is shipped: two enums name the zones and customer tiers, `ShippingRequest` holds the facts of one order, `ShippingDecisionService` makes the decisions, and `FulfillmentApplication` prints them.

```sh
javac --release 21 -Xlint:all -Werror CustomerTier.java DestinationZone.java ShippingRequest.java ShippingDecisionService.java FulfillmentApplication.java
java FulfillmentApplication
```

Expected output:

```text
Decision: APPROVED
Service: TRACKED_AIR
Fee: 2499 cents
Required checks: 3
Premium domestic fee: 449 cents
Empty order: EMPTY_ORDER
Unverified address: ADDRESS_REVIEW
Missing zone: UNASSIGNED
```

The [Worked Trace](#worked-trace) follows each of these eight lines.

## if and else

**Rule: `if (condition) statement else statement` runs the first statement when the condition is `true` and the second when it is `false`; the condition must be a `boolean`, and each branch is exactly one statement or one block.**

`IfElse.java`:

```java
static String band(int quantity) {
    if (quantity <= 0) {
        return "none";
    } else if (quantity < 10) {
        return "few";
    } else if (quantity < 100) {
        return "many";
    } else {
        return "bulk";
    }
}
```

`else if` is not a keyword of its own. It is an `else` whose one statement is another `if`. The conditions are tested from the top, and the first one that is `true` wins; the rest are not even evaluated. `band(3)` never asks whether 3 is less than 100.

The braces are optional when a branch is a single statement, and that is where two classic mistakes come from.

**Rule: without braces, only the next single statement belongs to the `if`. Indentation means nothing to the compiler.**

```java
static int noBraces(int stock) {
    int orders = 0;
    if (stock > 0)
        orders++;
        orders += 10;
    return orders;
}
```

`orders += 10;` is indented like part of the `if`, but it is the statement after the `if` and always runs. `noBraces(0)` returns 10.

**Rule: an `else` belongs to the nearest `if` before it that has no `else` yet.**

```java
static String dangling(boolean active, boolean inStock) {
    String result = "untouched";
    if (active)
        if (inStock)
            result = "sell";
    else
        result = "else ran";
    return result;
}
```

The `else` is lined up with the first `if`, but it belongs to the second. For an active product that is not in stock the method returns `else ran`. For an inactive product, the outer `if` skips everything and the result stays `untouched`.

```sh
javac --release 21 -Xlint:all -Werror IfElse.java
java IfElse
```

Expected output:

```text
none few many bulk
else ran, untouched
10
```

A variable declared inside a block exists only until the closing brace of that block. Unit 08 covers scope in full.

## switch with Colons

**Rule: in the colon form, Java jumps to the matching label and then runs every statement that follows, through the labels below it, until it meets `break` or the end of the `switch`.**

`SwitchStatement.java`:

```java
switch (day) {
    case 6:
        result += "Sat ";
    case 7:
        result += "weekend ";
        break;
    default:
        result += "weekday ";
    case 1:
        result += "Mon ";
}
```

| `day` | Enters at | Runs | Result |
| ---: | --- | --- | --- |
| 6 | `case 6` | `Sat`, falls into `case 7`: `weekend`, then `break` | `Sat weekend` |
| 7 | `case 7` | `weekend`, then `break` | `weekend` |
| 3 | `default` | `weekday`, falls into `case 1`: `Mon` | `weekday Mon` |
| 1 | `case 1` | `Mon` | `Mon` |

Two points from this table. `default` may stand anywhere, and it is only chosen when no case label matches, wherever it stands: for `day` 1 Java does not stop at `default` on its way down the list. But once Java is inside, `default` is a label like any other and can be fallen out of.

Besides `break`, a `return` or a thrown exception also ends the `switch`.

## What May Be Switched On, and What a Label May Be

**Rule: with constant labels, the selector must be a `byte`, `short`, `char` or `int`, one of their wrappers, a `String` or an enum; every label must be a compile-time constant of a matching type, and no two labels may have the same value.**

Not allowed as a selector: `long`, `float`, `double` and `boolean`.

```java
static int minutes(String speed) {
    final String fast = "express";
    switch (speed) {
        case fast:
            return 30;
        case "standard":
            return 120;
        default:
            return 0;
    }
}
```

`fast` works as a label because it is `final` and initialised with a literal, which makes it a constant, as in Unit 03. An ordinary variable is not a constant and cannot be a label, even when its value never changes. A `final` variable that is assigned in a separate statement is not a constant either.

A `String` selector is compared with `equals`, so upper and lower case matter.

For an enum selector the labels are the names of the constants: `case LOCAL`, as in the main example.

```sh
javac --release 21 -Xlint:all -Werror SwitchStatement.java
java SwitchStatement
```

Expected output:

```text
Sat weekend | weekend | weekday Mon | Mon
30 120 0
```

`SwitchStatement.java` carries `@SuppressWarnings("fallthrough")`, because `-Xlint:all` warns about every fall-through. The warning is a reminder that fall-through is rarely what the author meant.

## switch with Arrows

*Since Java 14.*

**Rule: in the arrow form, exactly one case runs and nothing falls through; to the right of `->` stands one expression, one block, or a `throw`.**

`SwitchArrow.java`:

```java
switch (day) {
    case 6, 7 -> result = "weekend";
    case 1 -> {
        result = "Mon";
        result += "day";
    }
    default -> result = "weekday";
}
```

Several values share one case when they are separated by commas. No `break` is needed. The comma list also works in the colon form: `case 6, 7:`.

One `switch` uses one form. Mixing `case 1:` and `case 2 ->` in the same `switch` does not compile.

```sh
javac --release 21 -Xlint:all -Werror SwitchArrow.java
java SwitchArrow
```

Expected output:

```text
weekend | weekend | weekday | Monday
```

## switch as an Expression

*Since Java 14.*

**Rule: a switch expression produces a value, so every path through it must produce one, and its cases must cover every possible value of the selector.**

`SwitchExpression.java`:

```java
static int days(DestinationZone zone) {
    return switch (zone) {
        case LOCAL -> 1;
        case DOMESTIC -> 3;
        case INTERNATIONAL -> {
            int customs = 2;
            yield 7 + customs;
        }
    };
}
```

- After an arrow, a single expression is the value of that case.
- A block must end with `yield value;`. A `return` is not allowed inside a switch expression.
- The enum `DestinationZone` has three constants and all three have a case, so the `switch` is exhaustive without `default`.
- The semicolon after the closing brace ends the `return` statement, not the `switch`.

For a selector of type `int` or `String`, nobody can list every value, so a switch expression on such a type always needs a `default`:

```java
static String size(int quantity) {
    return switch (quantity) {
        case 0 -> "none";
        case 1, 2 -> "few";
        default -> quantity > 99 ? "bulk" : "many";
    };
}
```

A switch statement in the old style has no such duty. It may leave values out, and then nothing happens for them.

A switch expression may use the colon form too. Then every path ends with `yield`, and fall-through works as in a statement:

```java
static String result(char grade) {
    return switch (grade) {
        case 'A':
        case 'B':
            yield "pass";
        default:
            yield "fail";
    };
}
```

**Rule: the type of a switch expression is worked out from all its cases together, as for the conditional operator.**

```java
var mixed = switch (2) {
    case 1 -> 1;
    case 2 -> 2.5;
    default -> 'a';
};
```

The cases give an `int`, a `double` and a `char`. Promoted together they are a `double`, so `mixed` is a `double` whichever case is chosen. The same `switch` with the selector 1 gives `1.0`.

```sh
javac --release 21 -Xlint:all -Werror SwitchExpression.java
java SwitchExpression
```

Expected output:

```text
1 3 9
none few many bulk
pass pass fail
2.5 1.0
```

## null as a Selector

*`case null` since Java 21.*

**Rule: a `switch` on a `null` reference throws `NullPointerException`, unless it has the label `case null`.**

This concerns the selectors that are objects: a `String`, an enum or a wrapper. `default` does not catch `null`. `ShippingDecisionService.java` handles it explicitly:

```java
public static String serviceLevel(DestinationZone zone) {
    return switch (zone) {
        case null -> "UNASSIGNED";
        case LOCAL -> "SAME_DAY";
        case DOMESTIC -> "GROUND";
        case INTERNATIONAL -> "TRACKED_AIR";
    };
}
```

`null` is not one of the enum's constants. The three constant labels make the `switch` exhaustive; `case null` is an addition that turns the exception into a value.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a semicolon after the condition.**

```java
int stock = 0;
if (stock > 0); {
    System.out.println("shipping the order");
}
```

Prints `shipping the order`. The semicolon is an empty statement, and it is the whole body of the `if`. The block after it is an ordinary block that always runs. Fix: remove the semicolon.

**Trap 2: two statements indented under an `if` without braces.**

```java
if (stock > 0)
    orders++;
    orders += 10;
```

With `stock` 0, `orders` is 10. Fix: braces around both statements.

**Trap 3: a missing `break`.**

```java
switch (zone) {
    case 1:
        checks += 1;
    case 2:
        checks += 10;
    default:
        checks += 100;
}
```

With `zone` 1, `checks` is 111. Fix: a `break` after each case, or the arrow form, which gives 1.

**Trap 4: switching on a `long`.**

```java
long orderId = 2;
switch (orderId) {
```

```text
error: selector type long is not allowed
```

Fix: an `int` selector, or an `if` chain.

**Trap 5: two labels with the same value.**

```java
char aisle = 'A';
switch (aisle) {
    case 'A' -> System.out.println("front");
    case 65 -> System.out.println("also front");
```

```text
error: duplicate case label
```

`'A'` is 65. Fix: different values.

**Trap 6: a variable as a label.**

```java
int limit = 5;
switch (quantity) {
    case limit -> System.out.println("at the limit");
```

```text
error: constant expression required
```

Fix: `final int limit = 5;`.

**Trap 7: a switch expression that leaves values out.**

```java
String size = switch (quantity) {
    case 0 -> "none";
    case 1, 2 -> "few";
};
```

```text
error: the switch expression does not cover all possible input values
```

Fix: add `default`.

**Trap 8: arrows and colons in one `switch`.**

```java
switch (quantity) {
    case 0 -> System.out.println("none");
    case 1:
        System.out.println("one");
```

```text
error: different case kinds used in the switch
```

Fix: one form throughout.

**Trap 9: a variable declared under one colon label and used under another.**

```java
switch (tier) {
    case 1:
        int bonus = 5;
        System.out.println(bonus);
        break;
    case 2:
        bonus++;
```

```text
error: variable bonus might not have been initialized
```

The whole body of a colon-form `switch` is one block, so `bonus` is in scope under `case 2`. But when Java enters at `case 2`, the line that gives it a value is skipped. Fix: assign before use, `bonus = 1;`.

## Worked Trace

`FulfillmentApplication` creates four requests and prints eight decisions. The first request is an international order of 2 items for 25,998 cents, from a `PLUS` customer with a verified address.

```java
public static String decision(ShippingRequest request) {
    if (request.itemCount() <= 0) {
        return "EMPTY_ORDER";
    } else if (!request.addressVerified()) {
        return "ADDRESS_REVIEW";
    }
    return "APPROVED";
}
```

```java
public static long shippingFeeInCents(ShippingRequest request) {
    return switch (request.destinationZone()) {
        case null -> 0;
        case LOCAL -> request.subtotalInCents() >= 10_000 ? 0 : 499;
        case DOMESTIC -> {
            long standardFee = 899;
            yield request.customerTier() == CustomerTier.PREMIUM
                    ? standardFee / 2
                    : standardFee;
        }
        case INTERNATIONAL -> 2_499;
    };
}
```

```java
int checks = 0;
switch (zone) {
    case INTERNATIONAL:
        checks++;
    case DOMESTIC:
        checks++;
    case LOCAL:
        checks++;
        break;
}
return checks;
```

| Output line | What is evaluated | Result |
| --- | --- | --- |
| Decision | `2 <= 0` is `false`. `!true` is `false`. Neither branch returns, so the last line does. | `APPROVED` |
| Service | The selector is `INTERNATIONAL`; the fourth case matches. | `TRACKED_AIR` |
| Fee | The selector is `INTERNATIONAL`. The case gives the `int` 2499, widened to the `long` return type. | 2499 |
| Required checks | Enters at `INTERNATIONAL`: 1. Falls into `DOMESTIC`: 2. Falls into `LOCAL`: 3. Then `break`. | 3 |
| Premium domestic fee | The selector is `DOMESTIC`. The block sets 899, the tier is `PREMIUM`, and 899 / 2 in whole numbers is 449. | 449 |
| Empty order | `0 <= 0` is `true`. The address is never looked at. | `EMPTY_ORDER` |
| Unverified address | `1 <= 0` is `false`. `!false` is `true`. | `ADDRESS_REVIEW` |
| Missing zone | The selector is `null`, and there is a `case null`. | `UNASSIGNED` |

The method with the fall-through is the only place in this example where the old form does something the arrow form cannot do in one step: each zone adds its own check to those of the zones below it. That is the rare case in which fall-through is intended, and the method says so with `@SuppressWarnings("fallthrough")`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q01 {
    static String trace(int code) {
        StringBuilder sb = new StringBuilder();
        switch (code) {
            case 1:
                sb.append("A");
            default:
                sb.append("D");
            case 2:
                sb.append("B");
                break;
            case 3:
                sb.append("C");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println(trace(1) + " " + trace(2) + " " + trace(3) + " " + trace(9));
    }
}
```

- [ ] A. `A B C D`
- [ ] B. `ADB B C DB`
- [ ] C. `ADB B C D`
- [ ] D. `ADBC B C DBC`
- [ ] E. `AB DB C DB`

<details><summary>Show answer</summary>

B. For 1, Java enters at `case 1`, falls through `default` and `case 2`, and stops at `break`: `ADB`. For 2 it enters at `case 2`: `B`. For 3 it enters at the last label: `C`. For 9 no case matches, so it enters at `default` and falls into `case 2`: `DB`. A is wrong because without `break` the colon form falls through. C is wrong because `default` in the middle falls through as well. D is wrong because `break` stops before `case 3`. E is wrong because `default` is not skipped on the way down from `case 1`, and it is not entered for 2, which has its own label.

[Read more](#switch-with-colons)
</details>

<br>

2. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q02 {
    static int orders(int stock) {
        int orders = 0;
        if (stock > 5)
            if (stock > 8)
                orders = 1;
        else
            orders = 2;
        if (stock < 3)
            orders += 10;
            orders += 100;
        return orders;
    }

    public static void main(String[] args) {
        System.out.println(orders(9) + " " + orders(6) + " " + orders(4) + " " + orders(1));
    }
}
```

- [ ] A. `101 102 100 110`
- [ ] B. `101 100 102 112`
- [ ] C. `1 0 2 112`
- [ ] D. `1 2 0 110`
- [ ] E. `101 102 102 112`

<details><summary>Show answer</summary>

A. The `else` belongs to the inner `if (stock > 8)`. So 9 gives 1, 6 gives 2, and for 4 and 1 the outer `if` is `false` and nothing in it runs. In the second `if`, only `orders += 10` is conditional; `orders += 100` always runs. 9: 1 + 100. 6: 2 + 100. 4: 0 + 100. 1: 0 + 10 + 100. B and E read the `else` as belonging to the outer `if`. C and D treat `orders += 100` as part of the second `if`.

[Read more](#if-and-else)
</details>

<br>

3. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q03 {
    static String price(int tier) {
        var result = switch (tier) {
            case 1 -> 10;
            case 2 -> 2.5;
            case 3 -> 'c';
            default -> 0L;
        };
        return "" + result;
    }

    public static void main(String[] args) {
        System.out.println(price(1) + " " + price(2) + " " + price(3) + " " + price(9));
    }
}
```

- [ ] A. `10 2.5 c 0`
- [ ] B. `10.0 2.5 c 0.0`
- [ ] C. `10.0 2.5 99.0 0.0`
- [ ] D. `10 2.5 99 0`
- [ ] E. It does not compile, because the cases have different types.

<details><summary>Show answer</summary>

C. The four cases give an `int`, a `double`, a `char` and a `long`. The type of the expression is their common promoted type, `double`, and `result` has that type whichever case runs. 10 becomes `10.0`, `'c'` becomes its number 99 as `99.0`, and `0L` becomes `0.0`. A and D are wrong because the type does not depend on the chosen case. B is wrong because a `char` promoted to `double` is a number. E is wrong because numeric types are combined by promotion.

[Read more](#switch-as-an-expression)
</details>

<br>

4. Choose three. Which lines do not compile? (Objective: Controlling Program Flow)

```java
public class Q04 {
    enum Zone { LOCAL, DOMESTIC }

    public static void main(String[] args) {
        long id = 1;
        boolean active = true;
        double weight = 1.0;
        Integer boxed = 1;
        Zone zone = Zone.LOCAL;
        String a = switch (id) { default -> "long"; };
        String b = switch (active) { default -> "boolean"; };
        String c = switch (weight) { default -> "double"; };
        String d = switch (boxed) { case 1 -> "one"; default -> "Integer"; };
        String e = switch (zone) { case LOCAL -> "enum"; case DOMESTIC -> "enum"; };
        String f = switch ('x') { case 'x' -> "char"; default -> "char"; };
        System.out.println(a + b + c + d + e + f);
    }
}
```

- [ ] A. The line that declares `a`
- [ ] B. The line that declares `b`
- [ ] C. The line that declares `c`
- [ ] D. The line that declares `d`
- [ ] E. The line that declares `e`
- [ ] F. The line that declares `f`

<details><summary>Show answer</summary>

A, B and C. `long`, `boolean` and `double` are not allowed as selector types. D compiles: the wrapper `Integer` is allowed, and it is unboxed for the comparison. E compiles: an enum is allowed, and with both constants covered no `default` is needed. F compiles: `char` is allowed, and a `default` beside a case that already matches is harmless.

[Read more](#what-may-be-switched-on-and-what-a-label-may-be)
</details>

<br>

5. What is the result? (Objective: Controlling Program Flow)

```java
public class Q05 {
    enum Zone { LOCAL, DOMESTIC, INTERNATIONAL }

    static int days(Zone zone) {
        return switch (zone) {
            case LOCAL -> 1;
            case DOMESTIC, INTERNATIONAL -> {
                int base = zone == Zone.DOMESTIC ? 3 : 7;
                yield base + 1;
            }
        };
    }

    public static void main(String[] args) {
        System.out.println(days(Zone.LOCAL) + days(Zone.DOMESTIC) + days(Zone.INTERNATIONAL));
        System.out.println(days(null));
        System.out.println("done");
    }
}
```

- [ ] A. `148`, then a `NullPointerException`
- [ ] B. `13`, then a `NullPointerException`
- [ ] C. `13`, then `0`, then `done`
- [ ] D. It does not compile, because there is no `default`.
- [ ] E. It does not compile, because a block needs `return`, not `yield`.

<details><summary>Show answer</summary>

B. The three calls give 1, 4 and 8. They are `int` values, and with no string in the expression `+` adds them: 13. `days(null)` throws, because the `switch` has no `case null`. A is wrong because nothing here is a string. C is wrong because `null` is not turned into a default value. D is wrong because all three constants of the enum are covered. E is wrong because `yield` is exactly what a block in a switch expression needs; `return` would not compile.

[Read more](#null-as-a-selector)
</details>

<br>

6. What is the result? (Objective: Controlling Program Flow)

```java
public class Q06 {
    static String level(String zone) {
        return switch (zone) {
            case "LOCAL" -> "same day";
            case "DOMESTIC" -> "ground";
        };
    }

    public static void main(String[] args) {
        System.out.println(level("LOCAL") + " " + level("ABROAD"));
    }
}
```

- [ ] A. `same day null`
- [ ] B. `same day`, followed by an exception for `ABROAD`
- [ ] C. It does not compile, because a `String` cannot be a selector.
- [ ] D. It does not compile, because the `switch` does not cover every value.
- [ ] E. It does not compile, because the labels are not constants.

<details><summary>Show answer</summary>

D. A switch expression must be exhaustive, and for a `String` selector that is only possible with `default`. A and B are wrong because the code never runs. C is wrong because `String` is an allowed selector type. E is wrong because string literals are constants. As a switch statement, the same two cases would compile and simply do nothing for `ABROAD`.

[Read more](#switch-as-an-expression)
</details>

<br>

7. Choose two. Which case labels do not compile? (Objective: Controlling Program Flow)

```java
public class Q07 {
    public static void main(String[] args) {
        final int low = 1;
        int high = 2;
        final int mid;
        mid = 5;
        int x = 1;
        switch (x) {
            case low -> System.out.println("low");
            case high -> System.out.println("high");
            case mid -> System.out.println("mid");
            case 3 + 4 -> System.out.println("seven");
            case 'a' -> System.out.println("a");
            default -> System.out.println("other");
        }
    }
}
```

- [ ] A. `case low`
- [ ] B. `case high`
- [ ] C. `case mid`
- [ ] D. `case 3 + 4`
- [ ] E. `case 'a'`

<details><summary>Show answer</summary>

B and C. `high` is an ordinary variable. `mid` is `final`, but it is not initialised in its declaration, so it is not a compile-time constant. A compiles: `low` is `final` and initialised with a literal. D compiles: a calculation made of literals is a constant. E compiles: the `char` constant `'a'` is the number 97, which fits the `int` selector.

[Read more](#what-may-be-switched-on-and-what-a-label-may-be)
</details>

<br>

8. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q08 {
    static int score(char grade, int total) {
        switch (grade) {
            case 'A', 'B' -> total += 10;
            case 'C' -> {
                total += 5;
                if (total > 5) {
                    total *= 2;
                }
            }
            default -> total--;
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println(score('A', 0) + " " + score('B', 5) + " " + score('C', 1)
                + " " + score('C', 0) + " " + score('x', 0));
    }
}
```

- [ ] A. `10 15 12 5 -1`
- [ ] B. `9 14 11 4 -1`
- [ ] C. `29 39 11 4 -1`
- [ ] D. `10 15 6 5 -1`
- [ ] E. `10 15 12 10 -1`

<details><summary>Show answer</summary>

A. The arrow form runs one case only. `A` and `B` add 10. `C` with 1 gives 6, which is greater than 5, so it is doubled to 12. `C` with 0 gives 5, which is not greater than 5. Any other character subtracts 1. B and C are wrong because nothing falls through into `default` or the next case. D is wrong because 6 > 5. E is wrong because 5 > 5 is `false`.

[Read more](#switch-with-arrows)
</details>

<br>

9. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q09 {
    static String tier(long cents, boolean member) {
        if (cents > 10_000) {
            return member ? "gold" : "silver";
        } else if (cents > 5_000 || member) {
            if (cents == 0) {
                return "new";
            }
            return "bronze";
        } else if (cents >= 0) {
            return "basic";
        }
        return "invalid";
    }

    public static void main(String[] args) {
        System.out.println(tier(10_000, true) + " " + tier(10_001, false) + " " + tier(0, true)
                + " " + tier(5_000, false) + " " + tier(-1, false) + " " + tier(-1, true));
    }
}
```

- [ ] A. `gold silver new basic invalid invalid`
- [ ] B. `bronze silver new basic invalid bronze`
- [ ] C. `bronze silver new bronze invalid bronze`
- [ ] D. `bronze silver basic basic invalid invalid`
- [ ] E. `gold silver new basic invalid bronze`

<details><summary>Show answer</summary>

B. 10,000 is not greater than 10,000, so the first call goes to the second condition, which is `true` because of `member`: `bronze`. 10,001 without membership: `silver`. A member with 0 cents reaches the inner `if`: `new`. 5,000 without membership fails the first two conditions and passes the third: `basic`. -1 without membership fails all three. -1 with membership passes the second condition, which never asks whether the amount is negative: `bronze`. A and E are wrong about 10,000. C is wrong about 5,000, which is not greater than 5,000. D is wrong because a member reaches the second branch before the third is considered.

[Read more](#if-and-else)
</details>

<br>

10. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q10 {
    static int cost(int size) {
        return switch (size) {
            case 1:
            case 2:
                yield 5;
            case 3:
                int extra = 2;
            case 4:
                extra = 4;
                yield 10 + extra;
            default:
                yield 0;
        };
    }

    public static void main(String[] args) {
        System.out.println(cost(1) + cost(2) + " " + cost(3) + " " + cost(4) + " " + cost(5));
    }
}
```

- [ ] A. `55 12 14 0`
- [ ] B. `10 12 14 0`
- [ ] C. `10 14 14 0`
- [ ] D. It does not compile, because `extra` is used under a label where it was not declared.
- [ ] E. It does not compile, because a switch expression cannot use colons.

<details><summary>Show answer</summary>

C. `cost(1)` falls from `case 1` into `case 2` and yields 5; `cost(2)` yields 5; the two `int` values are added: 10. `cost(3)` sets `extra` to 2, falls into `case 4`, where `extra` becomes 4, and yields 14. `cost(4)` enters at `case 4`, assigns 4 and yields 14. A is wrong because `+` adds two numbers. B is wrong because the fall-through overwrites the 2. D is wrong because the body of a colon-form `switch` is one block: `extra` is in scope under `case 4`, and it is assigned there before it is read. E is wrong because the colon form is allowed in a switch expression, with `yield`.

[Read more](#switch-as-an-expression)
</details>

## Practice Lab

Write `ShippingQuote.java` in a folder of your own: one class with a nested enum `Zone { LOCAL, DOMESTIC, INTERNATIONAL }`, three static methods and a `main` method.

1. `static String decision(int items, boolean addressVerified)` returns `EMPTY_ORDER` when there are no items, otherwise `ADDRESS_REVIEW` when the address is not verified, otherwise `APPROVED`. Use an `if`/`else` chain with braces.
2. `static long feeInCents(Zone zone, long subtotalInCents, boolean premium)` is one switch expression with arrows and no `default`. A local order costs 499 cents, or nothing from a subtotal of 10,000 cents. A domestic order costs 899 cents, or half of that for a premium customer; use a block with `yield`. An international order costs 2,499 cents. A `null` zone costs 0.
3. `static int checks(Zone zone)` is a colon-form switch statement that uses fall-through on purpose: a local order needs 1 check, a domestic order 2, an international order 3.
4. In `main`, print three lines: the decision for an empty order, for an unverified address and for a good order; the fee for the six cases of step 2 (local below and at 10,000, domestic premium and not, international, `null`); and the checks for the three zones.
5. Write down the three lines you expect before you run it with `java ShippingQuote.java`.
6. Remove the `INTERNATIONAL` case from `feeInCents`, read the compiler's message, and put it back.
7. Compile once with `javac --release 21 -Xlint:all -Werror ShippingQuote.java`, read the warning for `checks`, and add the annotation that says the fall-through is intended.

Try it before you open the model solution in [`solution/ShippingQuote.java`](solution/ShippingQuote.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 07](../07-loops-labels-and-assertions/unit-07.md) adds repetition: the loops, and `break` and `continue` inside them.
