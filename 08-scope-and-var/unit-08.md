[Index](../README.md) | Previous: [07 Loops, Labels, and Assertions](../07-loops-labels-and-assertions/unit-07.md) | Next: [09 Methods and Parameter Passing](../09-methods-and-parameter-passing/unit-09.md)

# Scope and var

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: understand variable scopes; use local variable type inference. |
| Prerequisites | [Unit 02](../02-values-and-primitive-types/unit-02.md) (first look at `var`), [Unit 06](../06-decisions-and-switch-expressions/unit-06.md) (blocks, `if`, `switch`) and [Unit 07](../07-loops-labels-and-assertions/unit-07.md) (loops). |
| Study time | About 3 hours: 1 hour of reading, 1 hour for the quiz, 1 hour for the lab. |

## Goal

After this unit you can point at any line of a method and say which variables exist there. You can tell whether a second declaration of a name compiles or collides. You can decide whether a local variable is certain to have a value at the point where it is read, the way the compiler decides it. You know the difference between a local variable and a field in these respects, and how `this` reaches a field that a local has hidden. And you know every place where `var` is allowed and every initial value it rejects.

## First Mental Model

Picture the braces of a method as boxes inside boxes. A variable lives in the box where it was declared, from the line of its declaration to the closing brace of that box.

- Code in an inner box can see into the boxes around it.
- Code in an outer box cannot see into an inner one.
- Two boxes side by side know nothing of each other.

A local variable also starts out empty. Declaring `int count;` reserves the name and nothing more. The compiler follows every path the code can take, and it refuses to compile a line that reads the variable on a path where nothing has been put in yet.

A field is different on both counts. It belongs to the object or the class, not to a box inside a method, and it always starts with a default value.

## Vocabulary

| Term | Meaning |
| --- | --- |
| scope | The part of the code in which a name can be used. |
| local variable | A variable declared inside a method, constructor or block. |
| parameter | A variable declared in the parentheses of a method or constructor. It behaves like a local variable that already has a value. |
| field | A variable declared in a class, outside any method. An instance field belongs to each object, a static field to the class. |
| shadowing | A local variable or parameter that has the same name as a field and hides it. |
| `this` | Inside an object's method or constructor, the object itself. `this.code` is the field `code`. |
| definite assignment | The compiler's proof that a local variable has received a value on every path before it is read. |
| default value | The value a field has before anything is assigned: 0, `0.0`, `false`, the character with the number 0, or `null`. |
| `final` | On a variable: it may be assigned exactly once. |
| type inference | The compiler working out a type that the code does not state. `var` asks for it. |

## Run This Unit

Open a terminal in this folder. The main example reserves stock for one order: `ReservationRequest` is the input, `ReservationResult` the output, `InventoryReservationService` does the work in one method with many local variables, and `ReservationApplication` starts it.

```sh
javac --release 21 -Xlint:all -Werror ReservationRequest.java ReservationResult.java InventoryReservationService.java ReservationApplication.java
java ReservationApplication
```

Expected output:

```text
Status: PARTIALLY_RESERVED
Reserved units: 3
Audit: WEB->WH-EAST | requested=5 -> reserved=3
```

The [Worked Trace](#worked-trace) goes through that method variable by variable.

## A Local Variable Lives in Its Block

**Rule: a local variable can be used from its declaration to the end of the block that contains the declaration.**

`Scopes.java`:

```java
int total = 0;
{
    int bonus = 5;
    total += bonus;
}
{
    int bonus = 7;
    total += bonus;
}
for (int i = 0; i < 2; i++) {
    int step = i * 10;
    total += step;
}
for (int i = 0; i < 2; i++) {
    total += i;
}
System.out.println(total);
```

- `total` is declared in the method's own block and is visible in every block inside it.
- The two blocks with `bonus` stand side by side. Each has its own `bonus`, and after its closing brace that `bonus` is gone.
- A variable declared in the header of a `for` loop belongs to the loop. The two loops each have their own `i`.
- `step` is declared in the loop body. It is created anew in every iteration and does not exist after the loop.

A parameter has the whole method body as its scope.

**Rule: a local variable may not have the name of another local variable or parameter that is still in scope.**

Inside the first block above, `int total = 1;` would not compile, because the outer `total` is visible there. The names can be reused side by side, never one inside the other. The order matters as well: after a block that declared `bonus` has closed, the method may declare its own `bonus`; if the method declares it first, a later inner block may not.

## A Local May Hide a Field

**Rule: a local variable or parameter may have the name of a field; inside its scope the plain name means the local, and the field is reached with `this.` or with the class name.**

```java
private static int count = 100;
private final String warehouse;

Scopes(String warehouse) {
    this.warehouse = warehouse;
}

String route(String warehouse) {
    return warehouse + "->" + this.warehouse;
}
```

In the constructor, `warehouse` is the parameter and `this.warehouse` is the field. Without `this.` the line would read `warehouse = warehouse;`, which assigns the parameter to itself and leaves the field untouched. It compiles, and that makes it a favourite trap.

A static field is reached through the class name:

```java
int count = 1;
System.out.println(count + " " + Scopes.count);
```

```sh
javac --release 21 -Xlint:all -Werror Scopes.java
java Scopes
```

Expected output:

```text
23
1 100
WEB->WH-EAST
```

So there are two different rules for a repeated name. A local over a field is allowed and is called shadowing. A local over a local is a compile error.

## A Local Has No Value Until It Is Assigned

**Rule: a local variable may be read only where the compiler can prove that every path to that line has assigned it.**

`DefiniteAssignment.java`:

```java
static String status(int stock) {
    String status;
    if (stock <= 0) {
        status = "OUT";
    } else if (stock < 10) {
        status = "LOW";
    } else {
        status = "OK";
    }
    return status;
}
```

Declaring without a value is fine. The `return` compiles because each of the three branches assigns, and one of them always runs. Remove the last `else` branch and the method no longer compiles: there would be a path, a stock of 10 or more, on which `status` has no value.

The compiler reasons about the structure of the code, not about the values you happen to pass:

| Structure | Is the variable assigned afterwards? |
| --- | --- |
| `if` without `else` | No. The body might be skipped. |
| `if` with `else`, both branches assign | Yes. |
| A `switch` with `default`, every case assigns | Yes. |
| A `while` or `for` loop whose body assigns | No. The body might run zero times. |
| `while (true)` whose body assigns before its `break` | Yes. The compiler knows the body runs. |

**Rule: a `final` local variable may be declared without a value and assigned later, but on every path at most once.**

```java
static int limit(boolean priority) {
    final int limit;
    if (priority) {
        limit = 50;
    } else {
        limit = 10;
    }
    return limit;
}
```

`final` on a variable that refers to an object fixes the reference, not the object. A `final StringBuilder` can still be appended to; it cannot be made to refer to another builder.

## A Field Has a Default Value

**Rule: a field that is not assigned starts with the default value of its type.**

```java
private static int units;
private static boolean open;
private static double rate;
private static char mark;
private static String name;
```

```java
System.out.println(units + " " + open + " " + rate + " " + (int) mark + " " + name);
```

| Type of the field | Default |
| --- | --- |
| `byte`, `short`, `int`, `long` | 0 |
| `float`, `double` | 0.0 |
| `boolean` | `false` |
| `char` | The character with the number 0, which prints as nothing visible. |
| Any reference type | `null` |

```sh
javac --release 21 -Xlint:all -Werror DefiniteAssignment.java
java DefiniteAssignment
```

Expected output:

```text
0 false 0.0 0 null
OUT LOW OK
50 10
```

The same line with five local variables would not compile. That contrast, default for fields and nothing for locals, is asked in many disguises.

## Where var Is Allowed

*Since Java 10.*

**Rule: `var` may declare a local variable that has an initial value, and the loop variable of a `for` or enhanced `for` loop; the compiler gives the variable the type of that value, for good.**

`VarRules.java`:

```java
var units = 5;
var cents = 12_999L;
var weight = 5 / 2.0;
var label = "KB-" + units;
var receipt = new StringBuilder("Order");
var prices = new int[] {100, 250};
```

The types are `int`, `long`, `double`, `String`, `StringBuilder` and `int[]`, exactly as if they had been written out. The program prints the types by passing each value to a method that takes an `Object`; on the way the primitives are boxed, so `int` shows up as `Integer`.

```java
for (var i = 0; i < prices.length; i++) {
    total += prices[i];
}
for (var price : prices) {
    total += price;
}
```

`var` is not allowed anywhere else that a type is written:

| Not allowed | Example |
| --- | --- |
| A field | `static var limit = 5;` |
| A method or constructor parameter | `void add(var units)` |
| A return type | `var total() { ... }` |
| A declaration without a value | `var count;` |
| Several variables in one declaration | `var a = 1, b = 2;` |
| Brackets after the name | `var prices[] = new int[2];` |

`var` may be combined with `final`: `final var limit = 10;`.

`var` is not a reserved word like `int` or `if`. It only has its special meaning where a type is expected, so old code that uses the name keeps compiling:

```java
var var = "var is not a reserved word";
```

A class, however, cannot be named `var`.

```sh
javac --release 21 -Xlint:all -Werror VarRules.java
java VarRules
```

Expected output:

```text
Integer Long Double String StringBuilder int[]
700
var is not a reserved word
```

Two more places for `var` come later: the resources of a `try` statement in Unit 19 and the parameters of a lambda in Unit 26.

## What var Cannot Work Out

**Rule: the initial value must have one definite type of its own.**

| Does not compile | Reason | Compiles |
| --- | --- | --- |
| `var supplier = null;` | `null` fits every reference type and names none. | `String supplier = null;`, or `var supplier = (String) null;`, where the cast supplies the type. |
| `var pair = {1, 2};` | An array initialiser takes its type from the declaration, and `var` gives it none. | `var pair = new int[] {1, 2};` |
| `var count = 10; count = "ten";` | `count` is an `int` from its first line on. | A separate variable. |
| `var total = 10; total = 10.5;` | The same: an `int` cannot take a `double`. | `var total = 10.0;` |

The type that `var` picks is the type of the expression under the rules of Units 02 and 04. `var half = 5 / 2;` is an `int` with the value 2. `var result = flag ? 1 : 2.0;` is a `double`. A compound assignment still works with its hidden cast: after `var count = 10;`, the statement `count += 2.5;` compiles and leaves 12.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a variable declared inside a block and used after it.**

```java
if (stock > 0) {
    String status = "available";
}
System.out.println(status);
```

```text
error: cannot find symbol
  symbol:   variable status
```

Fix: declare `status` before the `if` and assign it inside.

**Trap 2: a local declared again in an inner block.**

```java
int total = 10;
for (int i = 0; i < 2; i++) {
    int total = i;
```

```text
error: variable total is already defined in method main(String[])
```

Fix: another name.

**Trap 3: a path that assigns nothing.**

```java
String status;
if (stock <= 0) {
    status = "OUT";
} else if (stock < 10) {
    status = "LOW";
}
System.out.println(status);
```

```text
error: variable status might not have been initialized
```

It does not help that `stock` is 3 in the file. Fix: a final `else`.

**Trap 4: a parameter assigned to itself.**

```java
static class Warehouse {
    String code;

    Warehouse(String code) {
        code = code;
    }
}
```

`new Warehouse("WH-EAST").code` is `null`. Fix: `this.code = code;`.

**Trap 5: `var` without a value.**

```java
var count;
count = 5;
```

```text
error: cannot infer type for local variable count
  (cannot use 'var' on variable without initializer)
```

Fix: `var count = 5;`.

**Trap 6: `var` does not make a variable flexible.**

```java
var total = 10;
total = 10.5;
```

```text
error: incompatible types: possible lossy conversion from double to int
```

Fix: `var total = 10.0;`.

**Trap 7: `var` for a field.**

```java
static var limit = 5;
```

```text
error: 'var' is not allowed here
```

Fix: `static int limit = 5;`.

**Trap 8: a `final` local that might be assigned twice.**

```java
final int limit;
if (priority) {
    limit = 50;
}
limit = 10;
```

```text
error: variable limit might already have been assigned
```

Fix: put the second assignment into an `else`.

**Trap 9: a loop is not a guarantee.**

```java
int found;
int i = 0;
while (i < 3) {
    found = i;
    i++;
}
System.out.println(found);
```

```text
error: variable found might not have been initialized
```

You can see that the loop runs three times. The compiler only sees a condition that is not a constant. Fix: `int found = -1;`.

## Worked Trace

`InventoryReservationService.java` reserves stock in one method. The request asks for 5 units when 3 are available, with priority, through the channel `WEB`; the service was created for the warehouse `WH-EAST`.

```java
public ReservationResult reserve(ReservationRequest request, String warehouseCode) {
    var requestedUnits = request.requestedUnits();
    var availableUnits = request.availableUnits();
    int reservedUnits;
    String status;

    if (requestedUnits <= 0) {
        reservedUnits = 0;
        status = "INVALID_QUANTITY";
    } else if (availableUnits >= requestedUnits) {
        reservedUnits = requestedUnits;
        status = request.priority() ? "PRIORITY_RESERVED" : "RESERVED";
    } else {
        var partialUnits = Math.max(availableUnits, 0);
        reservedUnits = partialUnits;
        status = partialUnits == 0 ? "OUT_OF_STOCK" : "PARTIALLY_RESERVED";
    }
```

```java
    var auditTrail = "";
    for (var step = 1; step <= 2; step++) {
        var separator = auditTrail.isEmpty() ? "" : " -> ";
        String detail;
        if (step == 1) {
            detail = "requested=" + requestedUnits;
        } else {
            detail = "reserved=" + reservedUnits;
        }
        auditTrail += separator + detail;
    }

    var route = warehouseCode + "->" + this.warehouseCode;
    return new ReservationResult(status, reservedUnits, route + " | " + auditTrail);
}
```

| Variable | Type | Scope | Value in this run |
| --- | --- | --- | --- |
| `request`, `warehouseCode` | parameters | the whole method | the request, `WEB` |
| `requestedUnits`, `availableUnits` | `int`, through `var` | the rest of the method | 5, 3 |
| `reservedUnits`, `status` | `int`, `String` | the rest of the method | no value yet |
| `partialUnits` | `int`, through `var` | the last `else` block only | 3 |
| `auditTrail` | `String`, through `var` | from its line to the end | grows in the loop |
| `step` | `int`, through `var` | the `for` loop | 1, then 2, then 3 |
| `separator`, `detail` | `String` | one iteration of the loop body | new in each iteration |
| `route` | `String`, through `var` | from its line to the end | `WEB->WH-EAST` |

Follow the values. 5 is not at most 0, and 3 is not at least 5, so the last branch runs: `partialUnits` is 3, `reservedUnits` is 3, and the status is `PARTIALLY_RESERVED`. All three branches assign both variables, which is why the code after the `if` may read them.

In the loop, the first iteration finds `auditTrail` empty, so the separator is empty and the text becomes `requested=5`. The second iteration adds ` -> ` and `reserved=3`. `detail` is declared without a value and assigned in both branches of the inner `if`.

In the last two lines, `warehouseCode` is the parameter, `WEB`, and `this.warehouseCode` is the field, `WH-EAST`. The parameter hides the field, and `this.` brings it back.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    static int count = 10;
    int level = 1;

    void run(int level) {
        level++;
        this.level += level;
        int count = Q01.count + level;
        {
            int extra = count;
            Q01.count = extra + 1;
        }
        System.out.println(level + " " + this.level + " " + count + " " + Q01.count);
    }

    public static void main(String[] args) {
        new Q01().run(5);
    }
}
```

- [ ] A. `6 7 16 17`
- [ ] B. `6 6 16 17`
- [ ] C. `6 7 17 17`
- [ ] D. `2 7 16 17`
- [ ] E. It does not compile, because `count` and `level` are declared twice.

<details><summary>Show answer</summary>

A. The plain name `level` is the parameter: 5 becomes 6. `this.level` is the field: 1 + 6 = 7. The local `count` is 10 + 6 = 16. In the block, the static field is set to 17 through the class name; the local `count` is not changed by that. B is wrong because `this.level += level` adds the parameter to the field. C is wrong because the local and the static field are two variables. D is wrong because `level++` changes the parameter, not the field. E is wrong because a parameter and a local may each hide a field.

[Read more](#a-local-may-hide-a-field)
</details>

<br>

2. Choose three. Which declarations do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    static void check(int quantity) {
        int quantity = 1;
        for (int i = 0; i < 2; i++) {
            int step = i;
        }
        for (int i = 0; i < 2; i++) {
            int step = i * 2;
        }
        {
            int crate = 1;
        }
        int box = 2;
        {
            int box = 3;
        }
        int last = i;
    }

    public static void main(String[] args) {
        check(5);
    }
}
```

- [ ] A. `int quantity = 1;`
- [ ] B. `int step = i * 2;` in the second loop
- [ ] C. `int i = 0` in the second loop
- [ ] D. `int box = 2;`
- [ ] E. `int box = 3;`
- [ ] F. `int last = i;`

<details><summary>Show answer</summary>

A, E and F. `quantity` is a parameter, and a local may not repeat the name of a parameter. `int box = 3;` stands in a block inside the scope of the outer `box`. `i` belonged to the loops and does not exist after them. B and C compile: the two loops stand side by side, so each has its own `i` and its own `step`. D compiles: no other `box` is in scope at that line.

[Read more](#a-local-variable-lives-in-its-block)
</details>

<br>

3. Choose two. Which methods do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    static int a(boolean flag) {
        int x;
        if (flag) {
            x = 1;
        } else {
            x = 2;
        }
        return x;
    }

    static int b(boolean flag) {
        int x;
        if (flag) {
            x = 1;
        }
        return x;
    }

    static int c(int n) {
        int x;
        switch (n) {
            case 1 -> x = 1;
            default -> x = 0;
        }
        return x;
    }

    static int d(int n) {
        int x;
        for (int i = 0; i < n; i++) {
            x = i;
        }
        return x;
    }

    static int e() {
        int x;
        while (true) {
            x = 5;
            break;
        }
        return x;
    }

    public static void main(String[] args) {
        System.out.println(a(true) + b(true) + c(1) + d(1) + e());
    }
}
```

- [ ] A. `a`
- [ ] B. `b`
- [ ] C. `c`
- [ ] D. `d`
- [ ] E. `e`

<details><summary>Show answer</summary>

B and D. In `b`, the `if` has no `else`, so there is a path without an assignment. In `d`, the loop body might not run at all. It makes no difference that `main` passes `true` and 1. `a` compiles: both branches assign. `c` compiles: the `switch` has a `default`, and every case assigns. `e` compiles: the condition is the constant `true`, so the compiler knows the body runs, and the only way out is the `break` after the assignment.

[Read more](#a-local-has-no-value-until-it-is-assigned)
</details>

<br>

4. What does this code print, line by line? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    static int total;
    static boolean open;
    static String name;
    static double rate;
    static char mark;

    public static void main(String[] args) {
        System.out.println(total + " " + open + " " + name + " " + rate + " " + (int) mark);
        int total = 5;
        total += Q04.total;
        Q04.total = total * 2;
        System.out.println(total + " " + Q04.total);
    }
}
```

- [ ] A. `0 false null 0.0 0`, then `5 10`
- [ ] B. `0 false null 0.0 0`, then `10 10`
- [ ] C. `0 false  0.0 0`, then `5 10`
- [ ] D. `0 false null 0 0`, then `5 10`
- [ ] E. It does not compile, because the fields are read before they are assigned.

<details><summary>Show answer</summary>

A. Fields have default values: 0, `false`, `null`, `0.0`, and for `char` the character with the number 0. The first line is printed before the local `total` is declared, so `total` there is the field. From its declaration on, `total` is the local: 5 + 0 = 5. The field is then set to 10 through the class name. B is wrong because the local and the field are different variables. C is wrong because a `null` reference is concatenated as the text `null`. D is wrong because a `double` prints with a decimal point. E is wrong because only local variables need an assignment before they are read.

[Read more](#a-field-has-a-default-value)
</details>

<br>

5. Choose three. Which lines do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    public static void main(String[] args) {
        var a = 5;
        var b = null;
        var c = {1, 2};
        var d = new int[] {1, 2};
        var e = a > 3 ? "many" : "few";
        var var = "var";
        final var f = 10;
        var g = f + d[0] + var.length();
        a = "five";
        System.out.println(a + e + g);
    }
}
```

- [ ] A. `var b = null;`
- [ ] B. `var c = {1, 2};`
- [ ] C. `var d = new int[] {1, 2};`
- [ ] D. `var var = "var";`
- [ ] E. `final var f = 10;`
- [ ] F. `a = "five";`

<details><summary>Show answer</summary>

A, B and F. `null` has no type of its own. An array initialiser without `new int[]` has none either. `a` was fixed as an `int` by its first value and cannot take a `String`. C compiles: the array creation names its type. D compiles: `var` is not a reserved word and can be the name of a variable. E compiles: `final` and `var` can be combined.

[Read more](#what-var-cannot-work-out)
</details>

<br>

6. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    public static void main(String[] args) {
        var count = 10;
        var price = 2.5;
        var label = "n=";
        count += price;
        label += count + price;
        var result = count > 10 ? count : price;
        System.out.println(count + " " + label + " " + result);
    }
}
```

- [ ] A. `12 n=14.5 12.0`
- [ ] B. `12.5 n=15.0 12.5`
- [ ] C. `12 n=122.5 12`
- [ ] D. `12 n=14.5 12`
- [ ] E. It does not compile, because a `double` is added to an `int` variable.

<details><summary>Show answer</summary>

A. `count` is an `int`. The compound assignment calculates 12.5 and casts it to 12. `count + price` on the right of `+=` is calculated first, as numbers: 14.5, and then appended. The conditional operator has an `int` and a `double` operand, so `result` is a `double`, and the chosen 12 prints as `12.0`. B is wrong because `count` stays an `int`. C is wrong because the right side of `label +=` is evaluated before the concatenation. D is wrong about the type of `result`. E is wrong because of the hidden cast in `+=`.

[Read more](#what-var-cannot-work-out)
</details>

<br>

7. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    public static void main(String[] args) {
        var total = 0;
        for (var i = 0; i < 3; i++) {
            var step = i * 2;
            total += step;
        }
        for (var letter : new char[] {'a', 'b'}) {
            total += letter;
        }
        var text = "";
        for (var part : "x,y".split(",")) {
            var upper = part.toUpperCase();
            text += upper;
        }
        System.out.println(total + " " + text);
    }
}
```

- [ ] A. `6ab XY`
- [ ] B. `201 XY`
- [ ] C. `201 X,Y`
- [ ] D. `195 XY`
- [ ] E. It does not compile, because `var` is not allowed in a loop header.

<details><summary>Show answer</summary>

B. The first loop adds 0, 2 and 4: 6. In the second, `letter` is a `char`; added to an `int` it counts as its number, 97 and 98, giving 201. The third loop walks over the two parts of the split string and appends each in upper case. A is wrong because `total` is an `int`, so `+=` adds. C is wrong because `split` removed the comma. D forgets the first loop. E is wrong because `var` is allowed for the variable of a `for` and of an enhanced `for` loop.

[Read more](#where-var-is-allowed)
</details>

<br>

8. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    static class Shelf {
        String code = "A";
        int units;

        Shelf(String code, int units) {
            code = code;
            this.units = units;
            units = 0;
        }

        void add(int units) {
            units += units;
        }

        void addToShelf(int units) {
            this.units += units;
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf("B", 5);
        shelf.add(3);
        System.out.print(shelf.code + " " + shelf.units);
        shelf.addToShelf(3);
        System.out.println(" " + shelf.units);
    }
}
```

- [ ] A. `B 8 11`
- [ ] B. `B 5 8`
- [ ] C. `A 0 3`
- [ ] D. `A 5 8`
- [ ] E. `A 8 11`

<details><summary>Show answer</summary>

D. In the constructor, `code = code` assigns the parameter to itself; the field keeps `A`. `this.units = units` stores 5 in the field, and `units = 0` then changes only the parameter. In `add`, both names are the parameter, so the field is untouched: still 5. `addToShelf` uses `this.` and adds 3 to the field. A and B are wrong about `code`. C is wrong because `units = 0` does not reach the field. E is wrong because `add` changes nothing in the object.

[Read more](#a-local-may-hide-a-field)
</details>

<br>

9. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    public static void main(String[] args) {
        int tries = 0;
        final int max;
        if (tries == 0) {
            max = 3;
        } else {
            max = 5;
        }
        final StringBuilder log = new StringBuilder("a");
        log.append("b");
        log = new StringBuilder("c");
        System.out.println(log + " " + max);
    }
}
```

- [ ] A. `ab 3`
- [ ] B. `c 3`
- [ ] C. It does not compile, because `max` is assigned in two places.
- [ ] D. It does not compile, because of `log.append("b")`.
- [ ] E. It does not compile, because of `log = new StringBuilder("c")`.

<details><summary>Show answer</summary>

E. `log` is `final` and already has a value, so it cannot be made to refer to another object. C is wrong because the two assignments to `max` are on different paths; on each path there is exactly one. D is wrong because `final` fixes the reference, not the object: appending to the builder is allowed. A and B are wrong because the code does not compile.

[Read more](#a-local-has-no-value-until-it-is-assigned)
</details>

<br>

10. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    static String trace(int n) {
        String result = "";
        int x = n;
        {
            int y = x * 2;
            x += y;
        }
        for (int y = 0; y < 2; y++) {
            x += y;
        }
        if (x > 5) {
            int z = x;
            x = z % 5;
        } else {
            int z = -x;
            x = z;
        }
        return result + x;
    }

    public static void main(String[] args) {
        System.out.println(trace(1) + " " + trace(2) + " " + trace(3));
    }
}
```

- [ ] A. `-4 2 0`
- [ ] B. `-3 1 4`
- [ ] C. `4 2 0`
- [ ] D. `-4 7 10`
- [ ] E. It does not compile, because `y` and `z` are each declared twice.

<details><summary>Show answer</summary>

A. The block triples `x`: 3, 6, 9. The loop adds 0 and 1: 4, 7, 10. For 4, which is not greater than 5, the `else` branch negates: -4. For 7 and 10, the `if` branch takes the remainder of a division by 5: 2 and 0. B forgets the loop. C forgets the negation. D forgets the remainder. E is wrong because the two `y` and the two `z` are declared in blocks that stand side by side; `x`, declared in the method's own block, is the one variable they all share.

[Read more](#a-local-variable-lives-in-its-block)
</details>

## Practice Lab

Write `ReservationDesk.java` in a folder of your own: one class with a field, a constructor, one instance method and a `main` method.

1. Declare a `private final String warehouse` field and a constructor whose parameter has the same name.
2. Write `String reserve(String channel, int requested, int available)`. Declare `final int reserved;` and `String status;` without values at the top of the method.
3. Assign both in every branch of an `if`/`else` chain: a request of 0 or less reserves nothing and is `INVALID`; enough stock reserves the request and is `RESERVED`; otherwise reserve what is available, but never less than 0, with the status `PARTIAL`, or `OUT_OF_STOCK` when that is 0. Keep the partial amount in a `var` that exists only in that branch.
4. Number the reserved units: build the text `1,2,3` in a loop with a `var` loop variable and a `var` separator that exists only inside the loop body.
5. Declare a local `var warehouse` that holds the channel, `->` and the field. Return it followed by the status, the reserved number and the box numbers in square brackets, as in `WEB->WH-EAST PARTIAL 3 [1,2,3]`.
6. In `main`, create a desk for `WH-EAST` and print `reserve` for `WEB` with 5 requested and 3 available, `APP` with 2 and 8, `WEB` with 1 and -4, and `APP` with 0 and 8.
7. Write down the four lines you expect before you run it with `java ReservationDesk.java`.
8. Remove one assignment to `status`, read the compiler's message, and restore it. Then remove `this.` in the constructor, run the program, and explain the output.

Try it before you open the model solution in [`solution/ReservationDesk.java`](solution/ReservationDesk.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 09](../09-methods-and-parameter-passing/unit-09.md) looks at what happens to a variable when it is passed to a method.
