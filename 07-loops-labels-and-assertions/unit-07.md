[Index](../README.md) | Previous: [06 Decisions and Switch Expressions](../06-decisions-and-switch-expressions/unit-06.md) | Next: [08 Scope and var](../08-scope-and-var/unit-08.md)

# Loops, Labels, and Assertions

| | |
| --- | --- |
| Exam objective | Controlling Program Flow: create program flow control constructs including loops, and `break` and `continue` statements. |
| Prerequisites | [Unit 02](../02-values-and-primitive-types/unit-02.md) (increments, compound assignment) and [Unit 06](../06-decisions-and-switch-expressions/unit-06.md) (`if`, `switch`, blocks). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can trace any loop by hand: how often its body runs, what its variables hold when it ends, and what it prints. You know the four kinds of loop and what distinguishes them. You can follow `break` and `continue`, with and without a label, through nested loops. You can spot the loop that does not compile, because of scope or unreachable code. And you know what an `assert` statement does, and that by default it does nothing.

## First Mental Model

A loop is a lap around a track with a gate. At the gate Java asks a yes/no question. On yes, it runs one lap, the body, and comes back to the gate. On no, it leaves the track and carries on with the statement after the loop.

The loops differ in where the gate stands and what else is fixed to the track:

- `while`: the gate is at the start. The body may run zero times.
- `do`/`while`: the gate is at the end. The body runs at least once.
- `for`: a `while` with two extras built in: something to do once before the first question, and something to do after every lap.
- Enhanced `for`: no visible gate. It runs one lap for each element of a collection of values.

`break` jumps off the track at once. `continue` abandons the current lap and goes straight back to the gate.

## Vocabulary

| Term | Meaning |
| --- | --- |
| iteration | One run of a loop's body. |
| condition | The `boolean` expression that decides whether another iteration runs. |
| loop variable | A variable that a loop declares for its own use, such as `i` in `for (int i = 0; ...)`. |
| infinite loop | A loop whose condition never becomes `false`. |
| nested loop | A loop inside the body of another loop. |
| label | A name followed by a colon in front of a statement, such as `aisles:`. |
| unreachable statement | A statement that the compiler can prove will never run. It is a compile error. |
| array | A numbered row of values of one type. `units[0]` is the first, `units.length` the count. Arrays are taught in Unit 20. |
| assertion | A statement that checks an assumption while the program runs, if assertions are switched on. |

## Run This Unit

Open a terminal in this folder. The main example works through one batch of shipments in a warehouse: `ShipmentTask` is one order to ship, `FulfillmentBatchProcessor` contains four loops, and `WarehouseApplication` runs them. The example is started twice, the second time with assertions switched on.

```sh
javac --release 21 -Xlint:all -Werror ShipmentTask.java FulfillmentBatchProcessor.java WarehouseApplication.java
java WarehouseApplication
java -ea WarehouseApplication
```

Expected output, the same from both launches:

```text
Ready units: 3
First pending order: ORD-102
Scan attempts: 3
Inspected bins: 7
```

The [Worked Trace](#worked-trace) follows the four loops.

## while and do-while

**Rule: `while` tests its condition before each iteration; `do`/`while` tests it after each iteration, so its body always runs at least once.**

`WhileLoops.java`:

```java
int stock = 3;
while (stock > 0) {
    System.out.print(stock + " ");
    stock--;
}
System.out.println("| stock " + stock);
```

The condition is tested four times: with 3, 2 and 1 it is `true`, with 0 it is `false`. The body runs three times.

```java
int tries = 0;
while (tries > 0) {
    tries--;
}
do {
    tries++;
} while (tries < 0);
```

The `while` loop never runs, because its condition is `false` at the first test. The `do` loop runs once before it asks, and then stops. Note the semicolon after the condition of `do`/`while`: it is required.

Nothing in the language limits how often a loop runs. Something in the body must change what the condition tests:

```java
while (number != 1) {
    number = number % 2 == 0 ? number / 2 : 3 * number + 1;
    steps++;
}
```

```sh
javac --release 21 -Xlint:all -Werror WhileLoops.java
java WhileLoops
```

Expected output:

```text
3 2 1 | stock 0
tries 1
steps 6
```

## The for Loop

**Rule: `for (initialisation; condition; update)` runs the initialisation once, then repeats: test the condition, run the body, run the update.**

`ForLoops.java`:

```java
for (int i = 0; i < 3; i++) {
    System.out.print(i + " ");
}
```

The order matters for tracing. The update runs after the body and before the next test. When this loop ends, `i` has become 3; that is the value that made the condition `false`.

Each of the three parts has rules of its own:

| Part | May contain | May be empty? |
| --- | --- | --- |
| Initialisation | One declaration, which may declare several variables of the same type, or several expressions separated by commas. Not a mix of both. | Yes |
| Condition | One `boolean` expression. | Yes. An empty condition counts as `true`. |
| Update | Several expressions separated by commas. | Yes |

```java
for (int low = 0, high = 4; low < high; low++, high--) {
    System.out.print(low + "-" + high + " ");
}
```

```java
int k = 5;
for (; k > 0; ) {
    System.out.print(k + " ");
    k -= 2;
}
System.out.println("| k " + k);
```

A variable declared in the initialisation exists only inside the loop. `k` was declared before the loop, so it can be printed afterwards. `for (;;)` with all three parts empty is a legal infinite loop.

The update can be any expression, not only `i++`:

```java
for (int i = 10; i > 0; i /= 3) {
    System.out.print(i + " ");
}
```

## The Enhanced for Loop

**Rule: `for (Type name : values)` runs its body once for each element, and `name` holds a copy of that element.**

```java
int[] prices = {100, 250, 75};
int total = 0;
for (int price : prices) {
    total += price;
    price = 0;
}
System.out.println(total + " " + prices[0]);
```

Assigning to `price` changes the loop's own variable, not the array. `prices[0]` is still 100. To change the elements, use the index:

```java
for (int i = 0; i < prices.length; i++) {
    prices[i] = 0;
}
```

The enhanced `for` works on an array and on the collection types of Units 21 to 24. It does not work on a `String`. It gives you no index, and it always visits every element from first to last unless `break` ends it.

```sh
javac --release 21 -Xlint:all -Werror ForLoops.java
java ForLoops
```

Expected output:

```text
0 1 2
0-4 1-3
5 3 1 | k -1
10 3 1
425 100
0
```

## break and continue

**Rule: `break` ends the innermost loop or `switch` that contains it; `continue` ends the current iteration of the innermost loop and goes on to the next test.**

`BreakContinue.java`:

```java
for (int i = 1; i <= 6; i++) {
    if (i == 2) {
        continue;
    }
    if (i == 5) {
        break;
    }
    System.out.print(i + " ");
}
```

For 2, the rest of the body is skipped; the update `i++` still runs. For 5, the loop is over: 6 is never reached. In a `for` loop `continue` jumps to the update; in a `while` or `do` loop it jumps to the condition.

"Innermost" is the important word. In nested loops, both statements affect only the loop they stand in:

```java
for (int aisle = 1; aisle <= 3; aisle++) {
    for (int bin = 1; bin <= 3; bin++) {
        if (bin == aisle) {
            continue;
        }
        if (aisle == 3 && bin == 2) {
            break;
        }
        pairs++;
        System.out.print(aisle + "" + bin + " ");
    }
}
```

The `continue` skips one bin, and the `break` ends the bins of aisle 3. The outer loop is not affected by either.

`break` counts a `switch` as something to leave, and `continue` does not. A `break` in a `switch` inside a loop leaves only the `switch`; a `continue` in the same place goes to the next iteration of the loop.

## Labels

**Rule: a label names a statement; `break label` leaves the labelled statement, and `continue label` starts the next iteration of the labelled loop.**

```java
aisles:
for (int aisle = 1; aisle <= 3; aisle++) {
    for (int bin = 1; bin <= 3; bin++) {
        if (bin == aisle) {
            continue aisles;
        }
        if (aisle == 3 && bin == 2) {
            break aisles;
        }
        pairs++;
        System.out.print(aisle + "" + bin + " ");
    }
}
```

This is the same code as above with a label. Now `continue aisles` abandons the rest of the current aisle and moves to the next aisle, and `break aisles` ends both loops.

| Aisle | Unlabelled version prints | Labelled version prints |
| ---: | --- | --- |
| 1 | `12 13` (bin 1 is skipped) | nothing (bin 1 moves on to aisle 2) |
| 2 | `21 23` (bin 2 is skipped) | `21` (bin 2 moves on to aisle 3) |
| 3 | `31` (bin 2 ends the inner loop) | `31` (bin 2 ends everything) |

```sh
javac --release 21 -Xlint:all -Werror BreakContinue.java
java BreakContinue
```

Expected output:

```text
1 3 4
12 13 21 23 31 | pairs 5
21 31 | pairs 2
```

A label can only be used inside the statement it names. `break aisles` after the labelled loop has ended does not compile.

## Unreachable Code

**Rule: a statement that can never run is a compile error.**

The compiler does not run your program, but it follows the obvious cases:

| Code | Result |
| --- | --- |
| A statement directly after `break`, `continue` or `return` in the same block | Error: unreachable statement. |
| A statement after `while (true) { ... }` that contains no `break` | Error: the loop can never end. |
| The body of `while (false) { ... }` | Error: the body can never run. |
| `if (false) { ... }` | Compiles. `if` is the exception, so that code can be switched off with a constant. |
| `while (ready) { ... }` with a variable that happens to be `false` | Compiles. The compiler only reasons about constants. |

## Assertions

**Rule: `assert condition;` throws an `AssertionError` when the condition is `false`, but only when the program was started with `-ea`; without that option the statement is skipped entirely.**

There are two forms:

```java
assert readyUnits >= 0 : "Ready units cannot be negative";
```

`assert condition;` and `assert condition : detail;`. The detail is any expression with a value; it becomes the message of the error. It is evaluated only when the condition has turned out `false`.

`Assertions.java` puts a side effect into a condition to make the difference visible:

```java
int checked = 0;
assert ++checked > 0 : "never shown";
System.out.println("checked = " + checked);

try {
    assert checked > 5 : "checked is only " + checked;
    System.out.println("no assertion failed");
} catch (AssertionError error) {
    System.out.println("AssertionError: " + error.getMessage());
}
```

The command block starts the program twice, first without and then with assertions:

```sh
javac --release 21 -Xlint:all -Werror Assertions.java
java Assertions
java -ea Assertions
```

Expected output, two lines from each launch:

```text
checked = 0
no assertion failed
checked = 1
AssertionError: checked is only 1
```

Without `-ea`, `++checked` never ran. That is why an assertion must not do any work the program depends on, and why it is the wrong tool for checking what a user typed. Use it for facts that must be true if your own code is correct. `-ea` is short for `-enableassertions`; `-da` switches them off again. The `try` block belongs to Unit 18.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a semicolon after the loop header.**

```java
int box;
for (box = 0; box < 3; box++); {
    System.out.println("packing box " + box);
}
```

Prints `packing box 3`, once. The semicolon is the loop's whole body; the block runs after the loop has finished. Fix: remove the semicolon.

**Trap 2: `<=` with the length of an array.**

```java
int[] units = {2, 4, 1};
for (int i = 0; i <= units.length; i++) {
    total += units[i];
}
```

Throws `java.lang.ArrayIndexOutOfBoundsException`. The last index is `length - 1`. Fix: `i < units.length`.

**Trap 3: using the loop variable after the loop.**

```java
for (int i = 0; i < 3; i++) {
    System.out.print(i);
}
System.out.println(" stopped at " + i);
```

```text
error: cannot find symbol
  symbol:   variable i
```

Fix: declare `i` before the loop.

**Trap 4: a statement after `break`.**

```java
while (true) {
    scans++;
    break;
    System.out.println("scanned");
}
```

```text
error: unreachable statement
```

Fix: put the statement before the `break`.

**Trap 5: `do`/`while` where the body must not run.**

```java
int stock = 0;
do {
    stock--;
    System.out.println("shipped one, stock is " + stock);
} while (stock > 0);
```

Prints `shipped one, stock is -1`. Fix: a `while` loop, which tests first.

**Trap 6: changing the variable of an enhanced `for`.**

```java
int[] prices = {100, 250};
for (int price : prices) {
    price *= 2;
}
```

The array still holds 100 and 250. Fix: a `for` loop with an index, `prices[i] *= 2;`.

**Trap 7: `break` leaves one loop only.**

```java
for (int aisle = 1; aisle <= 3; aisle++) {
    for (int bin = 1; bin <= 3; bin++) {
        if (bin == 2) {
            break;
        }
        inspected++;
    }
}
```

`inspected` is 3: one bin in each of three aisles. Fix: label the outer loop and write `break aisles;`, which gives 1.

**Trap 8: work done inside an assertion.**

```java
int reserved = 0;
assert ++reserved > 0;
System.out.println(reserved);
```

Prints `0` when started normally. Fix: `reserved++;` as a statement of its own, then `assert reserved > 0;`.

**Trap 9: a label used outside its statement.**

```java
aisles:
for (int aisle = 1; aisle <= 3; aisle++) {
    System.out.print(aisle);
}
for (int bin = 1; bin <= 3; bin++) {
    if (bin == 2) {
        break aisles;
    }
}
```

```text
error: undefined label: aisles
```

Fix: label the loop that the `break` is in.

## Worked Trace

`FulfillmentBatchProcessor.java` has one loop of each kind. `WarehouseApplication` gives them three tasks: `ORD-101` with 2 units, ready; `ORD-102` with 4 units, not ready; `ORD-103` with 1 unit, ready.

```java
for (ShipmentTask task : tasks) {
    if (!task.ready()) {
        continue;
    }
    total += task.units();
}
```

| Iteration | `task` | `!task.ready()` | `total` afterwards |
| ---: | --- | --- | ---: |
| 1 | `ORD-101` | `false` | 2 |
| 2 | `ORD-102` | `true`, so `continue` | 2 |
| 3 | `ORD-103` | `false` | 3 |

```java
int index = 0;
while (index < tasks.length && tasks[index].ready()) {
    index++;
}
return index < tasks.length ? tasks[index].orderId() : "NONE";
```

With `index` 0 both halves of the condition are `true`, and `index` becomes 1. With `index` 1 the first half is `true` and the second is `false`: the loop ends with `index` 1, and the method returns `ORD-102`. The order of the two halves protects the loop: if every task were ready, `index` would reach 3, the first half would be `false`, and `&&` would skip `tasks[3]`, which does not exist.

```java
do {
    accepted = scanResults[attempts];
    attempts++;
} while (!accepted && attempts < scanResults.length);
```

The scan results are `false`, `false`, `true`. After the first two iterations `accepted` is `false` and `attempts` is 1, then 2, so the loop continues. The third iteration reads `true` and makes `attempts` 3; `!accepted` is `false`, and the loop ends. A scanner must scan at least once, which is what `do`/`while` expresses.

```java
aisleLoop:
for (int aisle = 1; aisle <= aisleCount; aisle++) {
    for (int bin = 1; bin <= binsPerAisle; bin++) {
        if (aisle == blockedAisle && bin == blockedBin) {
            continue aisleLoop;
        }
        inspected++;
    }
}
```

With 3 aisles of 3 bins, and bin 2 of aisle 2 blocked:

| Aisle | Bins inspected | `inspected` afterwards |
| ---: | --- | ---: |
| 1 | 1, 2, 3 | 3 |
| 2 | 1, then bin 2 is blocked: `continue aisleLoop` skips the rest of the aisle | 4 |
| 3 | 1, 2, 3 | 7 |

An unlabelled `continue` would have skipped only the blocked bin and inspected 8.

The two assertions in `WarehouseApplication` hold, so starting with `-ea` changes nothing in the output.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q01 {
    public static void main(String[] args) {
        int i = 0;
        int j = 10;
        int sum = 0;
        for (; i < j; i += 2, j--) {
            if (i == 4) {
                continue;
            }
            sum += i;
        }
        System.out.println(i + " " + j + " " + sum);
    }
}
```

- [ ] A. `8 6 8`
- [ ] B. `8 6 12`
- [ ] C. `6 7 8`
- [ ] D. `8 7 8`
- [ ] E. `4 8 2`

<details><summary>Show answer</summary>

A. The pairs of `i` and `j` at each test are 0 and 10, 2 and 9, 4 and 8, 6 and 7, 8 and 6. The last pair fails `i < j`. The body adds 0, 2 and 6; for 4 it is skipped by `continue`, but the update still runs. B is wrong because 4 is not added. C is wrong because the update runs after the iteration with 6 and 7 as well. D is wrong because both update expressions run every time. E is wrong because `continue` does not end the loop.

[Read more](#break-and-continue)
</details>

<br>

2. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q02 {
    public static void main(String[] args) {
        int a = 5;
        int b = 5;
        int c = 0;
        int d = 0;
        while (a < 5) {
            a++;
            c++;
        }
        do {
            b++;
            d++;
        } while (b < 5);
        int e = 0;
        do {
            e += 2;
        } while (e % 3 != 0);
        int f = 3;
        while (f-- > 0) {
            c += 10;
        }
        System.out.println(a + " " + b + " " + c + " " + d + " " + e + " " + f);
    }
}
```

- [ ] A. `5 5 30 0 6 0`
- [ ] B. `5 6 30 1 6 -1`
- [ ] C. `5 6 30 1 6 0`
- [ ] D. `5 6 20 1 6 -1`
- [ ] E. `6 6 31 1 6 -1`

<details><summary>Show answer</summary>

B. The first `while` never runs: 5 is not less than 5. The first `do` runs once before it tests. The second `do` makes `e` 2, 4 and 6, and stops at 6, the first multiple of 3. In the last loop, `f-- > 0` compares the old value and then decrements: 3, 2 and 1 pass, and the test with 0 fails but still decrements, leaving -1. Three iterations add 30. A is wrong because `do` runs at least once. C is wrong because the failed test decrements too. D is wrong about the number of iterations. E is wrong because a `while` loop can run zero times.

[Read more](#while-and-do-while)
</details>

<br>

3. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q03 {
    public static void main(String[] args) {
        String out = "";
        outer:
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (col > row) {
                    continue outer;
                }
                if (row == 2 && col == 1) {
                    break outer;
                }
                out += row + "" + col + " ";
            }
            out += "| ";
        }
        System.out.println(out.strip());
    }
}
```

- [ ] A. `00 | 10 11 | 20`
- [ ] B. `00 10 11 20`
- [ ] C. `00 | 10 11 | 20 |`
- [ ] D. `00 10 11 20 22`
- [ ] E. `00 10 11 20 21 22 |`

<details><summary>Show answer</summary>

B. Row 0 adds `00`; at column 1, `continue outer` goes straight to the next row, past the line that adds the bar. Row 1 adds `10` and `11` and leaves the same way at column 2. Row 2 adds `20`, and at column 1 `break outer` ends both loops. The line `out += "| "` is never reached in any row. A and C are wrong because that line is skipped every time. D is wrong because `break outer` ends everything, not one iteration. E is wrong for the same reason.

[Read more](#labels)
</details>

<br>

4. Choose three. Which loops do not compile? (Objective: Controlling Program Flow)

```java
public class Q04 {
    public static void main(String[] args) {
        int x = 0;
        int count = 3;
        for (int x = 0; x < 2; x++) {
            count++;
        }
        for (int i = 0, j = 5; i < j; i++, j--) {
            count++;
        }
        while (count) {
            count--;
        }
        for (;;) {
            break;
        }
        for (String letter : "abc") {
            count++;
        }
        do x++; while (x < 3);
        System.out.println(x + count);
    }
}
```

- [ ] A. `for (int x = 0; x < 2; x++)`
- [ ] B. `for (int i = 0, j = 5; i < j; i++, j--)`
- [ ] C. `while (count)`
- [ ] D. `for (;;)`
- [ ] E. `for (String letter : "abc")`
- [ ] F. `do x++; while (x < 3);`

<details><summary>Show answer</summary>

A, C and E. In A, a variable named `x` already exists in the method, and a loop may not declare a second one. In C, the condition is an `int`, and a condition must be a `boolean`. In E, an enhanced `for` needs an array or a collection, and a `String` is neither. B compiles: one declaration with two variables of the same type, and two update expressions. D compiles: all three parts may be empty, and the `break` makes the following code reachable. F compiles: the body of a loop may be a single statement without braces.

[Read more](#the-for-loop)
</details>

<br>

5. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q05 {
    public static void main(String[] args) {
        int[] stock = {3, 0, 5};
        int total = 0;
        for (int units : stock) {
            if (units == 0) {
                continue;
            }
            units--;
            total += units;
        }
        for (int i = 0; i < stock.length; i++) {
            stock[i] += i;
        }
        System.out.println(total + " " + stock[0] + stock[1] + stock[2]);
    }
}
```

- [ ] A. `6 317`
- [ ] B. `6 206`
- [ ] C. `8 317`
- [ ] D. `6 11`
- [ ] E. `5 317`

<details><summary>Show answer</summary>

A. In the first loop `units` is a copy: `units--` does not touch the array. The total is 2 + 4 = 6, and 0 is skipped. The second loop changes the elements through the index: 3 + 0, 0 + 1 and 5 + 2. After the string `" "`, the three numbers are appended one by one: `317`. B is wrong because the first loop did not change the array. C is wrong because the decrement comes before the addition. D is wrong because `+` concatenates after a string. E is wrong because the element 0 is skipped before it could subtract anything.

[Read more](#the-enhanced-for-loop)
</details>

<br>

6. What is the result? (Objective: Controlling Program Flow)

```java
public class Q06 {
    static int find(int[] values, int target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) {
                return i;
            } else {
                continue;
            }
            System.out.println("checked " + i);
        }
        return -1;
    }

    public static void main(String[] args) {
        System.out.println(find(new int[] {4, 8, 15}, 8));
    }
}
```

- [ ] A. `checked 0`, then `1`
- [ ] B. `1`
- [ ] C. `-1`
- [ ] D. It does not compile, because of the `println` in `find`.
- [ ] E. It does not compile, because `return -1` can never be reached.

<details><summary>Show answer</summary>

D. Both branches of the `if` leave the iteration, one with `return` and one with `continue`. The statement after the `if` can never run, and the compiler reports it as unreachable. A, B and C are wrong because the code does not compile. E is wrong because the loop ends normally when the target is not found, so the last `return` is reachable.

[Read more](#unreachable-code)
</details>

<br>

7. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q07 {
    public static void main(String[] args) {
        int total = 0;
        for (int i = 0; i < 5; i++) {
            switch (i) {
                case 1:
                    continue;
                case 3:
                    break;
                default:
                    total += i;
            }
            total += 10;
        }
        System.out.println(total);
    }
}
```

- [ ] A. `46`
- [ ] B. `36`
- [ ] C. `12`
- [ ] D. `56`
- [ ] E. `50`

<details><summary>Show answer</summary>

A. For 0, 2 and 4 the `default` adds `i`, and then 10 is added: 10, 12 and 14. For 1, `continue` goes to the next iteration of the loop and skips the 10. For 3, `break` leaves only the `switch`, so 10 is still added. 10 + 12 + 10 + 14 = 46. B treats the `break` as leaving the iteration. C treats the `break` as ending the loop. D is wrong because `continue` skips the 10. E is wrong because case 3 does not fall into `default`: it breaks.

[Read more](#break-and-continue)
</details>

<br>

8. This program is started with `java -ea Q08`. What is the result? (Objective: Controlling Program Flow)

```java
public class Q08 {
    public static void main(String[] args) {
        int stock = 3;
        assert stock > 0 : stock--;
        System.out.println(stock);
        assert --stock > 5 : "low " + stock;
        System.out.println(stock);
        System.out.println("done");
    }
}
```

- [ ] A. `3`, then `3`, then `done`
- [ ] B. `2`, then an `AssertionError` with the message `low 1`
- [ ] C. `3`, then an `AssertionError` with the message `low 2`
- [ ] D. `3`, then `2`, then `done`
- [ ] E. It does not compile, because the detail of an assertion must be a `String`.

<details><summary>Show answer</summary>

C. The first condition is `true`, so its detail `stock--` is never evaluated and `stock` stays 3. The second condition decrements first: 2 > 5 is `false`, and the detail is built with the new value. A is what the program prints without `-ea`, when both statements are skipped. B is wrong because a detail is evaluated only for a failed condition. D is wrong because a failed assertion throws. E is wrong because the detail may be any expression with a value.

[Read more](#assertions)
</details>

<br>

9. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q09 {
    public static void main(String[] args) {
        int count = 0;
        for (int i = 1; i <= 3; i++) {
            int j = i;
            while (j < 4) {
                j += i;
                count++;
            }
            do {
                count += 10;
            } while (j++ < 4);
        }
        System.out.println(count);
    }
}
```

- [ ] A. `5`
- [ ] B. `25`
- [ ] C. `35`
- [ ] D. `45`
- [ ] E. `36`

<details><summary>Show answer</summary>

C. With `i` 1, `j` goes 1, 2, 3, 4: three iterations of the `while`. With `i` 2, `j` goes 2, 4: one iteration. With `i` 3, `j` goes 3, 6: one iteration. That is 5. After each `while`, `j` is at least 4, so the `do` body runs once and its condition is `false`: 10 for each of the three values of `i`. 5 + 30 = 35. A forgets the `do` loops. B and D miscount how often the `do` body runs. E miscounts the first `while`.

[Read more](#while-and-do-while)
</details>

<br>

10. What does this code print? (Objective: Controlling Program Flow)

```java
public class Q10 {
    public static void main(String[] args) {
        String out = "";
        for (char c = 'a'; c <= 'e'; c += 2) {
            out += c;
        }
        int n = 0;
        for (;;) {
            if (++n > 3) {
                break;
            }
        }
        long loops = 0;
        for (byte b = 125; b > 0; b++) {
            loops++;
        }
        System.out.println(out + " " + n + " " + loops);
    }
}
```

- [ ] A. `ace 4 3`
- [ ] B. `ace 3 3`
- [ ] C. `abcde 4 3`
- [ ] D. `ace 4 2`
- [ ] E. `ace 4`, and the program never ends

<details><summary>Show answer</summary>

A. A `char` can be a loop variable; `c += 2` has the hidden cast of Unit 02 and steps through `a`, `c` and `e`. The second loop ends when `++n` gives 4. In the third, `b` is 125, 126 and 127, and the next `b++` wraps around to -128, which is not greater than 0: three iterations. B is wrong because the test `++n > 3` fails for 1, 2 and 3 and succeeds for 4. C is wrong about the step of 2. D miscounts the values from 125 to 127. E is wrong because a `byte` cannot count past 127.

[Read more](#the-for-loop)
</details>

## Practice Lab

Write `PickingRun.java` in a folder of your own: one class with a `main` method and four static methods, each built around a different kind of loop.

1. `static int readyUnits(int[] units, boolean[] ready)` adds up the units of every position that is ready. Use a `for` loop with an index and `continue`.
2. `static int firstEmpty(int[] units)` returns the index of the first element that is 0, or -1 when there is none. Use a `while` loop whose condition guards against running past the end.
3. `static int attempts(boolean[] scans)` returns how many scans were needed until the first `true`, or the number of scans when none is `true`. Use `do`/`while`.
4. `static String firstBin(int aisles, int bins, int target)` looks through aisle and bin numbers, both starting at 1, for the first pair whose product is `target`, and returns it in the form `2-3`, or `none`. Use nested loops and a labelled `break`.
5. In `main`, use the units 2, 4, 0, 1 with the flags `true`, `false`, `true`, `true`. Add an assertion that the number of ready units is not negative. Print the ready units; `firstEmpty` for these units and for 1, 1; `attempts` for `false, false, true, true` and for `false, false`; and `firstBin` with 3 aisles and 4 bins for the targets 6, 12 and 7.
6. Write down the four lines you expect before you run it with `java PickingRun.java`. Trace `firstBin` for the target 6 with a small table.
7. Replace the labelled `break` with a plain one and explain why the result for 6 changes.

Try it before you open the model solution in [`solution/PickingRun.java`](solution/PickingRun.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 08](../08-scope-and-var/unit-08.md) looks at where a variable exists, which this unit met with loop variables, and returns to `var`.
