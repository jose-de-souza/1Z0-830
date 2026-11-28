[Index](../README.md) | Previous: [08 Scope and var](../08-scope-and-var/unit-08.md) | Next: [10 Static Members and Initialization](../10-static-members-and-initialization/unit-10.md)

# Methods and Parameter Passing

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: define and use methods; implement overloaded methods, including var-arg methods. |
| Prerequisites | [Unit 03](../03-strings-text-blocks-and-wrappers/unit-03.md) (boxing), [Unit 05](../05-math-stringbuilder-and-precedence/unit-05.md) (`StringBuilder` and sharing) and [Unit 08](../08-scope-and-var/unit-08.md) (parameters and scope). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can read a method declaration and say what it accepts, what it gives back, and whether its body returns on every path. You can say exactly what a method can and cannot change in the code that called it. When several methods share a name, you can pick the one the compiler picks for a given call, or recognise that the call is ambiguous. And you can declare and call a method that takes any number of arguments.

## First Mental Model

Calling a method is like sending a colleague a note. You write the values on the note; the colleague works with the note, not with your desk. Whatever the colleague scribbles on the note stays on the note.

That is the whole rule, and Java has no other: a method always gets copies. The surprise is what a copy is when the value is a reference. A reference is like an address. If the note carries the address of a warehouse, the colleague cannot change which address is written in your own notebook, but can drive to the warehouse and rearrange it. Afterwards your address still leads to the same warehouse, and the warehouse looks different.

So the question for every parameter is not "is it passed by value?" (always) but "is the value a number or an address, and can the thing at that address be changed?"

## Vocabulary

| Term | Meaning |
| --- | --- |
| method | A named block of code that can be called. |
| parameter | A variable in the parentheses of a method declaration. |
| argument | A value in the parentheses of a method call. It is copied into the parameter. |
| return type | The type of the value a method gives back, or `void` for none. |
| signature | The name of a method together with the types of its parameters, in order. |
| overloading | Declaring several methods with the same name and different parameter types. |
| pass-by-value | The rule that a method receives a copy of each argument. |
| varargs | A parameter written with three dots, `long... cents`, that accepts any number of arguments. |
| ambiguous call | A call for which two overloads fit equally well. It does not compile. |

## Run This Unit

Open a terminal in this folder. The main example assembles an order: `OrderDraft` collects product codes, `OrderMethodService` has the methods this unit is about, and `OrderAssemblyApplication` calls them.

```sh
javac --release 21 -Xlint:all -Werror OrderDraft.java OrderMethodService.java OrderAssemblyApplication.java
java OrderAssemblyApplication
```

Expected output:

```text
Draft: ORD-108[KB-21,MS-10,PROMO-CABLE]
Routes: int,int,long,Integer,varargs(0)
Line total: 25998 cents
```

The [Worked Trace](#worked-trace) explains each of the three lines.

## Declaring a Method and Returning a Value

**Rule: a method declares its return type, its name and its parameters; unless the return type is `void`, every path through the body must end in `return` with a value that fits that type.**

`ReturnValues.java`:

```java
static int units(int boxes) {
    return boxes * 4;
}

static long cents(int units) {
    return units * 250;
}

static double weight(int units) {
    return units;
}
```

The returned value is converted to the return type by the rules of assignment from Unit 02. An `int` widens to `long` or `double` by itself; the other direction needs a cast. `static int half(double amount) { return amount / 2; }` does not compile.

Note that `cents` multiplies two `int` values and only then widens the result, as in Unit 02: the return type does not change how the expression is calculated.

"Every path" is checked by the compiler in the same way as definite assignment in Unit 08:

```java
static String band(int stock) {
    if (stock <= 0) {
        return "none";
    }
    if (stock < 10) {
        return "low";
    }
    return "ok";
}
```

Without the last line the method would not compile, because for a stock of 10 or more nothing would be returned.

A `void` method returns nothing. It may use a bare `return;` to leave early:

```java
static void log(String message) {
    if (message.isBlank()) {
        return;
    }
    System.out.println("log: " + message);
}
```

```sh
javac --release 21 -Xlint:all -Werror ReturnValues.java
java ReturnValues
```

Expected output:

```text
12 750 3.0
none low ok
log: done
```

## A Method Receives Copies

**Rule: each argument is copied into its parameter; assigning to a parameter never changes the caller's variable.**

`PassByValue.java`:

```java
int stock = 5;
String label = "KB";
StringBuilder note = new StringBuilder("KB");
int[] prices = {100, 250};

change(stock, label, note, prices);
System.out.println(stock + " " + label + " " + note + " " + prices[0]);
```

```java
static void change(int stock, String label, StringBuilder note, int[] prices) {
    stock = 99;
    label = label + "-21";
    note.append("-21");
    prices[0] = 0;
}
```

| Line in `change` | What it does | Does the caller see it? |
| --- | --- | --- |
| `stock = 99;` | Assigns to the method's copy of the number. | No. |
| `label = label + "-21";` | Creates a new `String` and assigns it to the method's copy of the reference. | No. A `String` cannot be changed, only replaced. |
| `note.append("-21");` | Follows the reference to the one builder object and changes that object. | Yes. |
| `prices[0] = 0;` | Follows the reference to the one array and changes an element. | Yes. |

**Rule: through a copied reference a method can change the object, but it cannot make the caller's variable refer to a different object.**

```java
static void replace(StringBuilder note, int[] prices) {
    note = new StringBuilder("replaced");
    prices = new int[] {7, 7};
    note.append("!");
    prices[0] = 8;
}
```

The first two lines point the method's own parameters at new objects. From then on, everything the method does happens to those new objects, and the caller's builder and array are untouched.

To hand a new value back to the caller, return it:

```java
stock = doubled(stock);
```

```sh
javac --release 21 -Xlint:all -Werror PassByValue.java
java PassByValue
```

Expected output:

```text
5 KB KB-21 0
KB-21 0
10
```

## Overloading

**Rule: methods of one class may share a name if their parameter lists differ in the number, the types or the order of the types.**

The names of the parameters, the return type and the modifiers do not count. Two methods `int price(int units)` and `long price(int quantity)` have the same signature, `price(int)`, and cannot both be declared.

`Overloads.java` declares six methods named `route`, for `int`, `long`, `double`, `Integer`, `Object` and `int...`.

**Rule: for a call, the compiler looks for a fitting method in three rounds and stops at the first round that finds one.**

| Round | What is allowed | Example with the argument `5` |
| ---: | --- | --- |
| 1 | An exact match, or widening: a primitive to a larger primitive, an object to a supertype. | `route(int)`, then `route(long)`, then `route(double)` |
| 2 | Boxing or unboxing, followed by widening to a supertype. | `route(Integer)`, then `route(Object)` |
| 3 | A varargs parameter. | `route(int...)` |

Within a round, the method whose parameter is closest to the argument wins: for an `int`, `route(int)` before `route(long)` before `route(double)`.

```java
System.out.println(route(1) + " " + route(small) + " " + route(letter) + " " + route(4L));
System.out.println(route(boxed) + " " + route(2.5F) + " " + route("x") + " " + route());
```

- A `byte` and a `char` both widen to `int`.
- `4L` fits `long` exactly.
- An `Integer` fits `route(Integer)` exactly, in round 1.
- A `float` widens to `double`.
- A `String` is an `Object`.
- A call without arguments fits only the varargs method.

The rounds explain the classic surprise. With only `pick(long)`, `pick(Integer)` and `pick(int...)` declared:

```java
System.out.println(pick(5) + " " + pick(boxed) + " " + pick(5, 6));
```

`pick(5)` chooses `long`. Widening is tried in round 1, boxing only in round 2, so the compiler never gets as far as `pick(Integer)`.

One combination does not exist in any round: widening and then boxing. An `int` argument does not fit a `Long` parameter.

```sh
javac --release 21 -Xlint:all -Werror Overloads.java
java Overloads
```

Expected output:

```text
int int int long
Integer double Object varargs
long Integer varargs
```

When two methods fit equally well in the same round, the call is ambiguous and does not compile. The usual cases are two parameters that each win one position, as in `ship(long, int)` and `ship(int, long)` called with `ship(1, 2)`, and `null` passed where two unrelated reference types would accept it.

## Varargs

**Rule: a parameter declared as `Type... name` accepts zero or more arguments of that type and is an array inside the method; a method may have one such parameter, and it must be the last.**

`Varargs.java`:

```java
static String total(String label, long... cents) {
    long sum = 0;
    for (long amount : cents) {
        sum += amount;
    }
    return label + ": " + cents.length + " amounts, " + sum + " cents";
}
```

```java
System.out.println(total("empty"));
System.out.println(total("one", 100));
System.out.println(total("three", 100, 250, 75));
System.out.println(total("array", new long[] {100, 250}));
```

The four calls show every way to call it. With no extra arguments, `cents` is an array of length 0, not `null`. With several, Java builds the array for you. An array of the right type can be passed directly and is used as it is.

Because `long...` is an array, `total(String, long...)` and `total(String, long[])` are the same signature and cannot both be declared.

```sh
javac --release 21 -Xlint:all -Werror Varargs.java
java Varargs
```

Expected output:

```text
empty: 0 amounts, 0 cents
one: 1 amounts, 100 cents
three: 3 amounts, 425 cents
array: 2 amounts, 350 cents
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: changing a number in a method.**

```java
static void restock(int stock) {
    stock += 10;
}
```

After `restock(stock)`, the caller's `stock` is still 5. Fix: return the new value and assign it, `stock = restock(stock);`.

**Trap 2: replacing an object in a method.**

```java
static void clear(StringBuilder note) {
    note = new StringBuilder();
}
```

The caller's builder still holds `fragile`. Fix: change the object itself, `note.setLength(0);`.

**Trap 3: a path without `return`.**

```java
static int level(int stock) {
    if (stock > 10) {
        return 2;
    } else if (stock > 0) {
        return 1;
    }
}
```

```text
error: missing return statement
```

Fix: a `return` after the `if`, or a final `else`.

**Trap 4: overloads that differ only in the return type.**

```java
static int price(int units) {
static long price(int quantity) {
```

```text
error: method price(int) is already defined in class Trap04
```

Fix: a different parameter type, or a different name.

**Trap 5: two overloads that each fit half of the call.**

```java
static String ship(long units, int boxes) {
static String ship(int units, long boxes) {
```

```java
ship(1, 2)
```

```text
error: reference to ship is ambiguous
```

The two declarations are legal. Only the call is the problem. Fix: make one argument exact, `ship(1L, 2)`.

**Trap 6: a varargs parameter that is not last.**

```java
static int count(String... skus, int limit) {
```

```text
error: varargs parameter must be the last parameter
```

Fix: `count(int limit, String... skus)`.

**Trap 7: `null` for two unrelated types.**

```java
static String label(String sku) {
static String label(StringBuilder sku) {
```

```java
label(null)
```

```text
error: reference to label is ambiguous
```

Fix: a cast says which one is meant, `label((String) null)`. With `label(Object)` and `label(String)` the call would compile and choose `String`, the more specific type.

**Trap 8: widening wins over boxing.**

```java
static String reserve(long units) {
static String reserve(Integer units) {
```

`reserve(5)` prints `long`. Fix, if the other one is wanted: pass an `Integer`, `reserve(Integer.valueOf(5))`.

**Trap 9: no widening followed by boxing.**

```java
static String reserve(Long units) {
```

```java
reserve(5)
```

```text
error: method reserve in class Trap09 cannot be applied to given types;
  reason: argument mismatch; int cannot be converted to Long
```

Fix: `reserve(5L)`.

## Worked Trace

`OrderAssemblyApplication.java`:

```java
OrderDraft draft = new OrderDraft("ORD-108");
OrderMethodService.addItems(draft, "KB-21", "MS-10");
OrderMethodService.applyPromotionAndReassign(draft);
```

The two methods it calls first:

```java
public static void addItems(OrderDraft draft, String... skus) {
    for (String sku : skus) {
        draft.addSku(sku);
    }
}

public static void applyPromotionAndReassign(OrderDraft draft) {
    draft.addSku("PROMO-CABLE");
    draft = new OrderDraft("INTERNAL-ONLY");
    draft.addSku("HIDDEN-ITEM");
}
```

| Step | What happens | The caller's draft afterwards |
| --- | --- | --- |
| `new OrderDraft("ORD-108")` | One draft object is created; `draft` in `main` refers to it. | `ORD-108[]` |
| `addItems(draft, "KB-21", "MS-10")` | The reference is copied into the parameter. The two strings arrive as an array of length 2. Each `addSku` changes the one object. | `ORD-108[KB-21,MS-10]` |
| `draft.addSku("PROMO-CABLE")` in the second method | Still the caller's object. | `ORD-108[KB-21,MS-10,PROMO-CABLE]` |
| `draft = new OrderDraft("INTERNAL-ONLY")` | The parameter now refers to a second object. The variable in `main` is not affected. | unchanged |
| `draft.addSku("HIDDEN-ITEM")` | Changes the second object, which nobody else can reach. | unchanged |

That gives the first line of the output. The second line calls `quantityRoute` five times; the class declares it for `int`, `long`, `Integer` and `int...`:

| Call | Argument type | Round | Chosen |
| --- | --- | ---: | --- |
| `quantityRoute(1)` | `int` | 1, exact | `int` |
| `quantityRoute(smallQuantity)` | `short` | 1, widening to `int` | `int` |
| `quantityRoute(4L)` | `long` | 1, exact | `long` |
| `quantityRoute(boxedQuantity)` | `Integer` | 1, exact | `Integer` |
| `quantityRoute()` | none | 3 | `varargs(0)` |

The third line, `lineTotal(12_999L, 2)`, multiplies a `long` by an `int` in `long` and returns 25998.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    static void update(int count, String name, StringBuilder log, int[] sizes) {
        count++;
        name += "!";
        log.append(name);
        sizes[count] = count;
        log = new StringBuilder("new");
        sizes = new int[3];
        sizes[0] = 9;
    }

    public static void main(String[] args) {
        int count = 1;
        String name = "kb";
        StringBuilder log = new StringBuilder(">");
        int[] sizes = {5, 5, 5};
        update(count, name, log, sizes);
        System.out.println(count + " " + name + " " + log + " " + sizes[0] + sizes[1] + sizes[2]);
    }
}
```

- [ ] A. `1 kb >kb! 552`
- [ ] B. `2 kb! >kb! 552`
- [ ] C. `1 kb > 555`
- [ ] D. `1 kb new 952`
- [ ] E. `1 kb >kb! 952`

<details><summary>Show answer</summary>

A. `count++` and `name += "!"` change the method's own copies. `log.append(name)` changes the caller's builder, with the method's `name`, which is `kb!`. `sizes[count] = count` writes 2 into position 2 of the caller's array. After that, `log` and `sizes` are pointed at new objects, and the last line writes into the new array. B is wrong because the caller's `count` and `name` cannot be changed. C is wrong because changes made through the copied references are visible. D and E are wrong because reassigning a parameter cuts the connection to the caller's object.

[Read more](#a-method-receives-copies)
</details>

<br>

2. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    static String m(int x) { return "int"; }
    static String m(long x) { return "long"; }
    static String m(double x) { return "double"; }
    static String m(Integer x) { return "Integer"; }
    static String m(Object x) { return "Object"; }

    public static void main(String[] args) {
        byte b = 1;
        char c = 'c';
        Long boxedLong = 7L;
        Integer boxedInt = 7;
        System.out.println(m(b) + " " + m(c) + " " + m(5L) + " " + m(5F)
                + " " + m(boxedInt) + " " + m(boxedLong) + " " + m("5"));
    }
}
```

- [ ] A. `int int long double Integer Object Object`
- [ ] B. `int int long double Integer long Object`
- [ ] C. `Object Object long double Integer Object Object`
- [ ] D. `int Integer long double Integer Object Object`
- [ ] E. `int int long long Integer Object Object`

<details><summary>Show answer</summary>

A. `byte` and `char` widen to `int`. `5L` is a `long`. A `float` widens to `double`. An `Integer` fits `m(Integer)` exactly. A `Long` is an `Object`, and that match is found in round 1, before unboxing to `long` would be tried in round 2. A `String` is an `Object`. B is wrong because a supertype is tried before unboxing. C is wrong because widening a primitive is tried before boxing. D is wrong because a `char` is a primitive number. E is wrong because a `float` does not narrow to `long`.

[Read more](#overloading)
</details>

<br>

3. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    static String count(int a) { return "one"; }
    static String count(int a, int b) { return "two"; }
    static String count(int... a) { return "var" + a.length; }

    public static void main(String[] args) {
        System.out.println(count() + " " + count(1) + " " + count(1, 2) + " " + count(1, 2, 3)
                + " " + count(new int[] {1, 2}));
    }
}
```

- [ ] A. `var0 var1 var2 var3 var2`
- [ ] B. `var0 one two var3 var2`
- [ ] C. `var0 one two var3 var1`
- [ ] D. `var0 one two var3 two`
- [ ] E. It does not compile, because `count(1)` is ambiguous.

<details><summary>Show answer</summary>

B. A varargs method is tried only in the last round, so `count(1)` and `count(1, 2)` choose the methods with fixed parameters. No arguments and three arguments fit only the varargs method. An `int[]` is passed as the varargs array itself, with its 2 elements. A is wrong because fixed parameters win. C is wrong because the array is not wrapped into another array. D is wrong because an array is one argument and not an `int`. E is wrong because the rounds decide.

[Read more](#varargs)
</details>

<br>

4. Choose three. Which methods do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    static int size(int a) { return a; }
    static long size(int b) { return b; }
    static void log(int... values) { }
    static void log(int[] values) { }
    static void send(String target, int... values) { }
    static void send(int... values) { }
    static double rate(int percent) { return percent; }
    static int half(double amount) { return amount / 2; }

    public static void main(String[] args) {
        send(1, 2);
    }
}
```

- [ ] A. `static long size(int b)`
- [ ] B. `static void log(int[] values)`
- [ ] C. `static void send(int... values)`
- [ ] D. `static double rate(int percent)`
- [ ] E. `static int half(double amount)`

<details><summary>Show answer</summary>

A, B and E. A has the same signature as the method above it; the return type and the parameter name do not count. B has the same signature as `log(int...)`, because a varargs parameter is an array. E returns a `double` where an `int` is declared, and narrowing needs a cast. C compiles: its parameter list differs from the other `send`. D compiles: the `int` widens to the `double` return type.

[Read more](#overloading)
</details>

<br>

5. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    static int level(int stock) {
        if (stock > 10) {
            return 2;
        } else if (stock > 0) {
            return 1;
        } else if (stock <= 0) {
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println(level(20) + level(5) + level(0));
    }
}
```

- [ ] A. `3`
- [ ] B. `210`
- [ ] C. It does not compile, because a method may contain only one `return`.
- [ ] D. It does not compile, because a path without `return` exists as far as the compiler can tell.

<details><summary>Show answer</summary>

D. You can see that the three conditions cover every number. The compiler does not reason about the values of conditions; it sees an `if` chain without a final `else`, and therefore a way to reach the end of the method. A would be the output if the last branch were a plain `else`. B is wrong because the results are numbers and are added. C is wrong because any number of `return` statements is allowed.

[Read more](#declaring-a-method-and-returning-a-value)
</details>

<br>

6. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    static String pack(int units, double weight) { return "A"; }
    static String pack(double units, int weight) { return "B"; }
    static String pack(double units, double weight) { return "C"; }

    public static void main(String[] args) {
        System.out.print(pack(1, 2.0) + pack(1.0, 2) + pack(1.0, 2.0));
        System.out.println(pack(1, 2));
    }
}
```

- [ ] A. `ABCA`
- [ ] B. `ABCC`
- [ ] C. It does not compile, because the three declarations conflict.
- [ ] D. It does not compile, because `pack(1, 2)` is ambiguous.

<details><summary>Show answer</summary>

D. For two `int` arguments, the first method is the better fit in the first position and the second method in the second position. Neither is better in both, so the compiler refuses to choose. The third method is a worse fit than each of them and does not help. A is wrong because the order of declaration plays no part. B is wrong for the same reason as the ambiguity. C is wrong because the three parameter lists differ.

[Read more](#overloading)
</details>

<br>

7. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    static String g(Object value) { return "Object"; }
    static String g(String value) { return "String"; }
    static String h(Object value) { return "Object"; }
    static String h(long value) { return "long"; }

    public static void main(String[] args) {
        Object text = "kb";
        Integer boxed = 5;
        System.out.println(g(null) + " " + g(text) + " " + g("kb") + " " + h(5) + " " + h(boxed));
    }
}
```

- [ ] A. `Object Object String long long`
- [ ] B. `String String String long Object`
- [ ] C. `String Object String long Object`
- [ ] D. `String Object String Object Object`
- [ ] E. It does not compile, because `g(null)` is ambiguous.

<details><summary>Show answer</summary>

C. `null` fits both `g` methods, and `String` is the more specific of two related types, so it wins. For `g(text)` the compiler looks at the type of the variable, `Object`, not at the object it refers to. `"kb"` is a `String`. `h(5)` widens the `int` to `long` in round 1. `h(boxed)` finds `Object` in round 1, since an `Integer` is an `Object`; unboxing would only come in round 2. A is wrong about `null` and about `h(boxed)`. B is wrong because overloads are chosen by the declared type. D is wrong because widening is tried before boxing. E is wrong because `String` and `Object` are related.

[Read more](#overloading)
</details>

<br>

8. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    static int[] grow(int[] values) {
        values[0]++;
        values = new int[] {values[0], values[0] * 2};
        values[1]++;
        return values;
    }

    public static void main(String[] args) {
        int[] first = {1, 1};
        int[] second = grow(first);
        int[] third = grow(second);
        System.out.println(first[0] + "" + first[1] + " " + second[0] + "" + second[1]
                + " " + third[0] + "" + third[1] + " " + (second == third));
    }
}
```

- [ ] A. `11 25 37 false`
- [ ] B. `21 25 37 false`
- [ ] C. `21 35 37 false`
- [ ] D. `21 35 37 true`
- [ ] E. `25 37 37 true`

<details><summary>Show answer</summary>

C. The first call raises `first[0]` to 2 in the caller's array, then builds a new array `{2, 4}`, raises its second element to 5 and returns it: `second` is `{2, 5}`, and `first` is `{2, 1}`. The second call raises `second[0]` to 3, builds `{3, 6}`, makes it `{3, 7}` and returns it. So `second` is now `{3, 5}`, and `third` is a different array. A forgets the change to the caller's array. B forgets that the second call changes `second`. D is wrong because each call returns a new array. E is wrong because the caller's variable is not replaced by the assignment inside the method.

[Read more](#a-method-receives-copies)
</details>

<br>

9. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    static int count(String... skus) {
        return skus == null ? -1 : skus.length;
    }

    public static void main(String[] args) {
        System.out.println(count() + " " + count((String) null) + " " + count((String[]) null)
                + " " + count("KB", "MS") + " " + count(new String[] {"KB"}));
    }
}
```

- [ ] A. `0 1 -1 2 1`
- [ ] B. `-1 -1 -1 2 1`
- [ ] C. `0 -1 -1 2 1`
- [ ] D. `0 1 1 2 1`
- [ ] E. `-1 1 -1 2 2`

<details><summary>Show answer</summary>

A. Without arguments the parameter is an empty array, not `null`. A `null` cast to `String` is one argument, so the array has one element, which is `null`. A `null` cast to `String[]` is taken as the array itself, so the parameter is `null`. Two strings give an array of 2, and a ready-made array of 1 is used as it is. B is wrong about the call without arguments. C treats the single `null` element as a missing array. D treats the `null` array as an element. E is wrong about the first and the last call.

[Read more](#varargs)
</details>

<br>

10. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    static int n = 0;

    static int next() {
        return ++n;
    }

    static int join(int a, int b, int c) {
        return a * 100 + b * 10 + c;
    }

    public static void main(String[] args) {
        System.out.print(join(next(), next(), next()) + " ");
        System.out.println(join(n++, n, --n));
    }
}
```

- [ ] A. `123 343`
- [ ] B. `321 343`
- [ ] C. `123 333`
- [ ] D. `123 344`
- [ ] E. `333 343`

<details><summary>Show answer</summary>

A. Arguments are evaluated from left to right, each completely, before the method is called. The three calls of `next()` give 1, 2 and 3. Then `n` is 3: `n++` gives 3 and makes `n` 4, the second argument reads 4, and `--n` makes `n` 3 and gives 3. B evaluates from right to left. C and D lose track of the increment and the decrement. E would be the result if all arguments were evaluated after the last change.

[Read more](#a-method-receives-copies)
</details>

## Practice Lab

Write `OrderTools.java` in a folder of your own: one class with a `main` method and the static methods below.

1. `static long total(long... cents)` returns the sum of its arguments.
2. Three overloads of `describe`: for an `int` it returns the number and ` units`, for a `long` the number and ` cents`, for a `String` the text `sku ` and the value.
3. `static void addTax(long[] cents, int percent)` adds the given percentage to every element of the array.
4. `static String withPrefix(String sku)` assigns `"SKU-" + sku` to its parameter and returns it.
5. In `main`, declare `long[] prices = {1_000, 2_500};` and `String sku = "KB-21";`.
6. Print `total()` without arguments, with the one argument 499, and with `prices`.
7. Print `describe` for `3`, `3L`, the `char` `'3'` and the string `"3"`.
8. Call `addTax(prices, 20)` and print both prices and their total.
9. Print the result of `withPrefix(sku)` followed by `sku`.
10. Write down the four lines you expect before you run it with `java OrderTools.java`. Take care with `describe('3')`.

Try it before you open the model solution in [`solution/OrderTools.java`](solution/OrderTools.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 10](../10-static-members-and-initialization/unit-10.md) explains the word `static` that every method of this unit carried.
