[Index](../README.md) | Previous: [38 Modules and Packages](../38-modules-and-packages/unit-38.md) | Next: [40 JARs, Dependency Analysis, and Runtime Images](../40-jars-and-runtime-images/unit-40.md)

# JPMS Services and Runtime Reflection

| | |
| --- | --- |
| Exam objective | Packaging and Deploying Java Code: define services, providers, and consumers; expose module content, including that by reflection. The exam asks about the directives and about `ServiceLoader`. The reflection API itself is not an exam topic; the two sections on it are marked. |
| Prerequisites | [Unit 38](../38-modules-and-packages/unit-38.md) (`requires`, `exports`, `opens`, `uses`, `provides`), [Unit 14](../14-abstract-classes-and-interfaces/unit-14.md) (interfaces), [Unit 28](../28-stream-pipelines/unit-28.md) (streams) and [Unit 29](../29-collectors-and-optional/unit-29.md) (`Optional`). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can name the four parts of a service in a modular program and say which directive each of them needs. You can decide whether a class is a legal provider, and say what the compiler reports when it is not. You can predict what `ServiceLoader` does: when it creates providers, how often, in which order, and what happens when there are none. You can say which packages a provider module exports. And you can say which directive lets a framework reach private members by reflection.

## First Mental Model

Think of a wall socket. The socket is a contract: two holes, a voltage. A lamp is built against the contract and so is a power station, and neither knows the other. Somebody connects them when the house is wired.

A service in Java works that way:

- **The service** is the contract: an interface, as a rule.
- **A provider** is a class that implements it, in a module that says so with `provides`.
- **A consumer** is code that asks for implementations, in a module that says so with `uses`.
- **`ServiceLoader`** does the wiring. When the program runs, it looks through the modules that are present and hands every provider of the service to the consumer.

The consumer's module does not require the provider's module. That is the whole point. A plain `requires` ties one module to another by name at compile time. A service ties both to the contract only. Put another provider module on the module path, and the same compiled consumer finds it.

Unit 38 showed the two directives. This unit goes into what stands behind them.

## Vocabulary

| Term | Meaning |
| --- | --- |
| service, service provider interface | The type that consumers ask for: an interface or an abstract class. Often abbreviated SPI. |
| provider | A class that implements the service, registered with `provides ... with ...`. |
| consumer | The code that uses the service's implementations. |
| service locator | The code that calls `ServiceLoader`; its module carries the `uses` directive. It may be the consumer itself or a module of its own. |
| provider method | A `public static` method named `provider` without parameters, which the loader calls in place of a constructor. |
| lazy | Done at the moment it is needed and not before. |
| reflection | Inspecting classes and reaching their members by name while the program runs. |
| deep reflection | Reflection that reaches members that are not public, through `setAccessible(true)`. |

## Run This Unit

Open a terminal in this folder. The main example has three modules under `src`: an API module with the service interface and a model class, a provider module, and an application that finds the provider through `ServiceLoader` and then builds objects by reflection, as a framework would.

```sh
javac --release 21 -Xlint:all -Werror --module-source-path src -d out/main -m catalog.api,catalog.provider,catalog.app
java --module-path out/main --module catalog.app/catalog.app.Main
```

Expected output:

```text
Modules: provider=catalog.provider exported=false modelOpen=true
Service: memory-catalog rows=2
Plan: Product private-constructor [sku:String, title:String, priceCents:int, tags:List<String>]
Products: [KB-21@8900, MS-10@2500]
Derived: [KB-21|MECHANICAL KEYBOARD, MS-10|WIRELESS MOUSE]
Proxy: class=dynamic count=2 found=KB-21
Failure: Unknown SKU: MISSING
Calls: [findAll(), findAll(), count(), findBySku(KB-21), findBySku(MISSING)]
```

The first two lines are exam material. The other six show what reflection is used for, and go beyond the exam. The [Worked Trace](#worked-trace) says which is which. The smaller examples are under `rules`, one folder for each.

## Services as a Discovery Boundary

**Rule: a service has four parts, the service type, the locator, the providers and the consumer; the module that calls `ServiceLoader` declares `uses`, each provider module declares `provides`, and nobody requires a provider module.**

The example `rules/locator` gives each part a module of its own, the layout that exam questions like to draw:

```text
                 ship.app            consumer
                    |  requires
                    v
                 ship.finder         locator:  uses ship.api.Carrier
                    |  requires transitive
                    v
                 ship.api            service:  exports ship.api
                    ^        ^
          requires  |        |  requires
              ship.post    ship.express        providers:  provides ship.api.Carrier with ...
```

The service is an interface in an exported package:

```java
public interface Carrier {
    String name();

    int cents(int grams);
}
```

The locator is the one place that calls `ServiceLoader`:

```java
module ship.finder {
    requires transitive ship.api;

    exports ship.finder;

    uses ship.api.Carrier;
}
```

```java
for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
    carriers.add(carrier);
}
```

A provider module requires the service's module, since it implements the interface, and registers its class:

```java
module ship.post {
    requires ship.api;

    provides ship.api.Carrier with ship.post.Post;
}
```

The consumer requires the locator and nothing else:

```java
module ship.app {
    requires ship.finder;
}
```

What each module needs, in one table:

| Module | Part | `requires` | `exports` | Service directive |
| --- | --- | --- | --- | --- |
| `ship.api` | service | nothing | the service's package | none |
| `ship.finder` | locator | `ship.api`, here transitively | its own package | `uses ship.api.Carrier;` |
| `ship.post`, `ship.express` | provider | `ship.api` | nothing | `provides ship.api.Carrier with ...;` |
| `ship.app` | consumer | `ship.finder` | nothing | none |

Points that questions turn on:

- `uses` belongs to the module whose code calls `ServiceLoader.load`. Here that is `ship.finder`, not `ship.app`. `Module.canUse(Carrier.class)` reports it.
- A provider module does not export the package of its implementation. The loader creates the object; the consumer sees it only as a `Carrier`.
- No module requires `ship.post` or `ship.express`. The arrows point from the providers to the service, never to them.
- The locator requires the service module transitively, because its exported methods return `Carrier` objects, as Unit 38 advised.
- The four parts need not be four modules. Often the consumer is its own locator. The service and a default provider may share a module, as in the main example of Unit 38. One module may even declare `uses` and `provides` for the same service.

Because nothing requires the provider modules, the compiler is told about them by name:

```sh
javac --release 21 -Xlint:all -Werror -d out/locator --module-source-path rules/locator -m ship.app,ship.post,ship.express
java --module-path out/locator --module ship.app/ship.app.Main
```

Expected output:

```text
express 900
post 350
cheapest for 500 g: post
cheapest for 20 kg: express
ship.app uses: []
ship.finder uses: [ship.api.Carrier]
ship.app can use: false, ship.finder can use: true
```

When the program starts, the JVM begins with the main module and follows its `requires`. Then it adds every module on the module path that provides a service some resolved module `uses`. That is how `ship.post` and `ship.express` get into the running program without being required.

## What Makes a Class a Provider

**Rule: a class named after `with` must either have a `public static` method `provider()` without parameters whose return type is a subtype of the service, or be a subtype of the service itself with a public constructor without parameters.**

The compiler checks the descriptor against the class. The example `rules/providers` registers two classes in one directive, one of each kind:

```java
module ship.express {
    requires ship.api;

    provides ship.api.Carrier with ship.express.Overnight, ship.express.TwoDay;
}
```

`Overnight` is the plain kind: it implements `Carrier` and has a public constructor without parameters. `TwoDay` is the other kind:

```java
public class TwoDay {
    private TwoDay() {
    }

    public static Carrier provider() {
        return new Slow(2);
    }
```

`TwoDay` does not implement `Carrier` at all, and its constructor is private. The loader calls `provider()` and takes what comes back, here an object of a private nested record. A provider method is the way to hand out an object that needs constructor arguments, or a shared instance.

| The class has | The loader |
| --- | --- |
| a public static `provider()` without parameters | calls it; the return type must be a subtype of the service |
| no such method, a public constructor without parameters | calls the constructor; the class must be a subtype of the service |
| both | calls `provider()`; the constructor is not used |
| neither | compile error in `module-info.java` |

More rules for the directive:

- The service after `provides` is an interface or an abstract class; a concrete class is allowed and unusual.
- The provider class is not abstract and not an interface.
- Several providers of one service in one module go into one directive, separated by commas. Two `provides` directives for the same service are an error. So are two `uses` directives for the same service.
- A module may provide several services, with one directive for each.

```sh
javac --release 21 -Xlint:all -Werror -d out/providers --module-source-path rules/providers -m ship.app,ship.express
java --module-path out/providers --module ship.app/ship.app.Main
```

Expected output:

```text
[2-day (Slow), overnight (Overnight)]
```

## How ServiceLoader Loads

**Rule: `ServiceLoader.load` finds providers and creates none; each provider is created when the iteration reaches it, is kept by the loader, and is created again only after `reload()`; the order of providers from different modules is not defined.**

`ServiceLoader<S>` is an `Iterable<S>`, which is why the for-each loop works on it. Its methods:

| Method | Gives |
| --- | --- |
| `ServiceLoader.load(Service.class)` | a loader; static; throws `ServiceConfigurationError` if the caller's module lacks `uses` |
| `iterator()`, or a for-each loop | the provider objects, one by one, each created when reached |
| `findFirst()` | an `Optional<S>` with the first provider, empty if there is none |
| `stream()` | a `Stream<ServiceLoader.Provider<S>>`; a `Provider` has `type()` for the class and `get()` for an object |
| `reload()` | forgets the providers created so far |

The provider of the example `rules/lazy` prints a line in its constructor:

```java
ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
System.out.println("loader ready");

System.out.println("types: " + loader.stream().map(provider -> provider.type().getSimpleName()).toList());

for (Carrier carrier : loader) {
    System.out.println("first loop: " + carrier.name());
}
for (Carrier carrier : loader) {
    System.out.println("second loop: " + carrier.name());
}

loader.reload();
Optional<Carrier> first = loader.findFirst();
```

```sh
javac --release 21 -Xlint:all -Werror -d out/lazy --module-source-path rules/lazy -m ship.app,ship.post
java --module-path out/lazy --module ship.app/ship.app.Main
```

Expected output:

```text
loader ready
types: [Post]
  Post created
first loop: post
second loop: post
  Post created
after reload: post
```

Line by line:

- `load` created nothing.
- `stream()` with `type()` named the provider class and still created nothing. That lets a program choose among providers, by class or by an annotation on the class, before it pays for creating one.
- The first loop created the provider. The second loop got the same object from the loader's cache.
- After `reload()`, `findFirst()` created a new one.

Two more facts:

- With no provider present, nothing fails. The loop runs zero times, `findFirst()` is empty, and the stream has no elements. Code that needs a provider must say what happens without one.
- When several modules provide the service, the order in which they come is not defined. A program must not depend on which is first. The examples in this unit sort by name before they print.

A problem with a provider that only shows when the program runs, such as a constructor that throws, arrives as a `ServiceConfigurationError`. It is an `Error`, not an exception: `catch (Exception e)` does not catch it.

Services are older than modules. On the class path, without descriptors, a provider is registered in a text file `META-INF/services/` plus the full name of the service, with one provider class name in each line. `ServiceLoader` reads both forms. Unit 40 comes back to the class path.

## What a Service Buys

**Rule: adding, removing or replacing a provider module changes no other module's source and requires no other module to be compiled again.**

Compare the two ways for `ship.app` to get at a carrier:

| | `requires ship.post;` and `new Post()` | a service |
| --- | --- | --- |
| `ship.post` must export its package | yes | no |
| `ship.app` names the class `Post` | yes | no |
| a second carrier | edit and compile `ship.app` | put its module on the module path |
| no carrier at all | does not start: module not found | starts, and finds none |
| which implementation is used | fixed at compile time | decided when the program runs |

The last row is the price. With a plain `requires`, a missing module stops the program at start-up with a clear message. With a service, a forgotten provider module is no error to the JVM; the program finds out when it asks.

## Reflection and Open Packages

**Rule: reflection on the public members of an exported package always works; `setAccessible(true)` on a member that is not public succeeds only if the member's package is open to the calling module.**

The exam asks which directive allows the access. How the reflection calls are written is beyond the exam; this section shows the few that the questions of this course use, so that you can read them.

Every class has an object of type `Class` that describes it. From it a program gets `Field`, `Method` and `Constructor` objects:

| Call | Finds |
| --- | --- |
| `Parcel.class`, `object.getClass()`, `Class.forName("ship.data.model.Parcel")` | the `Class` object |
| `getFields()`, `getMethods()` | public members, inherited ones included |
| `getDeclaredFields()`, `getDeclaredMethods()` | all members that this class itself declares, private ones included |
| `field.get(object)`, `field.setInt(object, 800)` | reads or writes the field |
| `method.invoke(object, arguments)` | calls the method |
| `member.setAccessible(true)` | switches off the check for `private` and the like |

Finding a private member is always allowed. Using it is what needs `setAccessible(true)`, and that call is where the module system decides. The example `rules/reflect`:

```java
module ship.data {
    exports ship.data.model;
    opens ship.data.model to ship.tool;
}
```

```java
Field grams = type.getDeclaredField("grams");
grams.setAccessible(true);
grams.setInt(parcel, 800);

Method half = type.getDeclaredMethod("half");
half.setAccessible(true);
System.out.println(half.invoke(parcel));
```

`grams` and `half` are private in `Parcel`. The package is opened to `ship.tool`, where this code runs, so both calls of `setAccessible` succeed. From any other module the same code throws `InaccessibleObjectException`, an unchecked exception. Without `setAccessible`, the attempt to read the field throws the checked `IllegalAccessException`.

```sh
javac --release 21 -Xlint:all -Werror -d out/reflect --module-source-path rules/reflect -m ship.data,ship.tool
java --module-path out/reflect --module ship.tool/ship.tool.Main
```

Expected output:

```text
true
[code]
[code, grams]
400
P-1 800 g
false true
```

The last line asks the module twice: is the package open to everybody, and is it open to `ship.tool`.

The directives once more, as a framework's author sees them:

| The framework wants to | The application module writes |
| --- | --- |
| call public constructors and methods of the application's classes | `exports p;`, or `exports p to framework;` |
| read and write private fields, call private constructors | `opens p;`, or `opens p to framework;` |
| do that in every package | `open module app { ... }` |

## Beyond the Exam: What Frameworks Do with Reflection

The main example's application module contains a small framework of three classes. None of this is asked in the exam. It is here because it is what `opens` exists for, and because the frameworks you will meet at work, for persistence, for JSON, for dependency injection, do the same on a larger scale.

- **A mapper** turns a row of raw data, a `Map`, into a `Product`. `Product` has one private constructor. Its parameters carry an annotation, `@Column("sku")` and so on; annotations are the subject of Unit 41. The mapper finds the constructor with `getDeclaredConstructors()`, reads the annotations to learn which key of the row goes to which parameter, calls `setAccessible(true)` and then `newInstance`. It works only because the API module has `opens catalog.api.model to catalog.app;`.
- **A reader** looks for private methods of `Product` that are marked `@DerivedValue` and calls them with `invoke`.
- **A dynamic proxy** is an object that the JVM builds at run time for a given interface. Every call on it goes to one handler method, which here writes down the name of the called method and passes the call on to the real repository. That is how a framework adds logging or transactions around your methods without your writing a line for it.

Two things to take away. First, reflection moves errors from compile time to run time: a misspelled field name is found by `getDeclaredField` when the program runs, as a `NoSuchFieldException`. Second, a method called through `invoke` that throws an exception has it wrapped in an `InvocationTargetException`; the original is its cause.

## Exam Traps

Each trap is a folder in [`traps/`](traps) with a small set of modules and a `Case.txt` that states what must happen; the corrected version is next to it. To try one, go into its folder, compile all its files with `javac -d out --module-source-path .` followed by the names of the `.java` files, and run with `java --module-path out --module ship.app/ship.app.Main`. In all of them the service is `ship.api.Carrier`.

**Trap 1: calling `ServiceLoader` without `uses`.**

```java
module ship.app {
    requires ship.api;
}
```

```java
for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
```

Compiles. `load` throws `ServiceConfigurationError`: the module does not declare `uses`. Fix: `uses ship.api.Carrier;`.

**Trap 2: a provider that is not a subtype of the service.**

```java
public class Post {
```

```text
error: the service implementation type must be a subtype of the service interface type, or have a public static no-args method named "provider" returning the service implementation
```

Fix: `implements Carrier`.

**Trap 3: a provider without a constructor the loader can call.**

```java
public Post(String name) {
```

```text
error: the service implementation does not have a default constructor: Post
```

Fix: a public constructor without parameters, or a provider method that supplies the argument.

**Trap 4: an abstract provider.**

```java
public abstract class Post implements Carrier {
```

```text
error: the service implementation is an abstract class: Post
```

Fix: register a concrete class.

**Trap 5: two `provides` directives for one service.**

```java
provides ship.api.Carrier with ship.post.Post;
provides ship.api.Carrier with ship.post.Parcel;
```

```text
error: multiple 'provides' for service Carrier
```

Fix: `provides ship.api.Carrier with ship.post.Post, ship.post.Parcel;`.

**Trap 6: the consumer names the provider class.**

```java
import ship.post.Post;
```

```text
error: package ship.post is not visible
```

The consumer does not read `ship.post`, and `ship.post` exports nothing. Fix: ask `ServiceLoader`.

**Trap 7: taking for granted that a provider is there.**

```java
Carrier carrier = ServiceLoader.load(Carrier.class).findFirst().get();
```

Compiles. With no provider module present, `get()` on the empty `Optional` throws `NoSuchElementException`. Fix: `map(...).orElse(...)`, or a message of your own.

**Trap 8: a method named `provider` with the wrong return type.**

```java
public class Post implements Carrier {
    public Post() {
    }

    public static String provider() {
```

```text
error: the "provider" method return type must be a subtype of the service interface type
```

The class would qualify through its constructor. But a public static `provider()` without parameters takes precedence, and this one returns a `String`. Fix: return a `Carrier`, or give the method another name.

**Trap 9: the service's package is not exported.**

```java
module ship.api {
}
```

```text
error: package ship.api is not visible
```

Providers and consumers both must see the service type. Fix: `exports ship.api;`.

## Worked Trace

The three descriptors of the main example:

`module-info.java`:

```java
module catalog.api {
    exports catalog.api;
    exports catalog.api.model to catalog.app;
    opens catalog.api.model to catalog.app;
}
```

`module-info.java`:

```java
module catalog.provider {
    requires catalog.api;
    provides catalog.api.CatalogSource with catalog.provider.InMemoryCatalogSource;
}
```

`module-info.java`:

```java
module catalog.app {
    requires catalog.api;
    uses catalog.api.CatalogSource;
}
```

| Line of output | Why | Exam |
| --- | --- | --- |
| `Modules: provider=catalog.provider exported=false modelOpen=true` | `ServiceLoader` found the provider in a module that the application does not require and whose package is not exported. The model package is open to `catalog.app`. | yes |
| `Service: memory-catalog rows=2` | The provider class has a private constructor and a public static `provider()` method; the loader called the method. | yes |
| `Plan: Product private-constructor [...]` | The mapper has read the annotated private constructor of `Product` and its four parameters. | no |
| `Products: [KB-21@8900, MS-10@2500]` | The mapper called that private constructor once for each row. This needs the `opens` directive. | the directive, yes |
| `Derived: [KB-21\|MECHANICAL KEYBOARD, ...]` | The reader called the private method `searchLabel()` of each product. | no |
| `Proxy: class=dynamic count=2 found=KB-21` | The repository in use is a proxy object; its calls reach the real repository through the handler. | no |
| `Failure: Unknown SKU: MISSING` | The real repository threw `NoSuchElementException`; the handler unwrapped it from the `InvocationTargetException`. | no |
| `Calls: [findAll(), findAll(), count(), findBySku(KB-21), findBySku(MISSING)]` | What the handler wrote down. | no |

The API module both exports the model package to `catalog.app` and opens it to `catalog.app`: the application names `Product` in its source, which needs the export, and builds products through a private constructor, which needs the opening.

## Quiz

Every question has a folder in [`quiz/`](quiz) with its modules and a `Case.txt` that states the result. Unless a question shows otherwise, `ship.api` exports the package `ship.api` with the interface `Carrier`, which has one method, `String name()`; the provider module `ship.post` requires `ship.api`; and `ship.app` is:

`ship.app/module-info.java`:

```java
module ship.app {
    requires ship.api;

    uses ship.api.Carrier;
}
```

1. What does this code print? (Objective: Packaging and Deploying Java Code)

`ship.post/module-info.java`:

```java
module ship.post {
    requires ship.api;

    provides ship.api.Carrier with ship.post.Post;
}
```

`ship.post/ship/post/Post.java`:

```java
package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    private final String name;

    public Post() {
        this("constructor");
    }

    private Post(String name) {
        this.name = name;
    }

    public static Carrier provider() {
        return new Post("provider method");
    }

    public String name() {
        return name;
    }
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        int count = 0;
        for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
            System.out.print(carrier.name() + " ");
            count++;
        }
        System.out.println(count);
    }
}
```

- [ ] A. `constructor 1`
- [ ] B. `provider method 1`
- [ ] C. `constructor provider method 2`, in some order
- [ ] D. It does not compile: a provider may not have both a public constructor and a provider method.
- [ ] E. A `ServiceConfigurationError` is thrown.

<details><summary>Show answer</summary>

B. A public static method `provider()` without parameters takes precedence over the constructor. The loader calls it once and gets one object. A is what would happen without the method. C counts the class twice. D invents a rule. E is wrong: the module declares `uses`, and the provider is valid.

[Read more](#what-makes-a-class-a-provider)
</details>

<br>

2. What does this code print? (Objective: Packaging and Deploying Java Code)

`ship.post/ship/post/Post.java`:

```java
package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    public Post() {
        System.out.print("new ");
    }

    public String name() {
        return "post";
    }
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
        System.out.print("A ");
        for (Carrier carrier : loader) {
            System.out.print("B ");
        }
        for (Carrier carrier : loader) {
            System.out.print("C ");
        }
        loader.reload();
        loader.findFirst();
        System.out.println("D");
    }
}
```

- [ ] A. `new A B C D`
- [ ] B. `A new B C D`
- [ ] C. `A new B new C D`
- [ ] D. `A new B C new D`
- [ ] E. `A new B C D new`

<details><summary>Show answer</summary>

D. `load` creates nothing, so `A` comes first. The first loop creates the provider when it reaches it: `new B`. The second loop takes it from the loader's cache: `C`. `reload()` empties the cache, and `findFirst()` creates a new object: `new`, then `D`. A creates the provider in `load`. B forgets that `reload` clears the cache. C creates a new object in every loop. E puts the creation after the last statement.

[Read more](#how-serviceloader-loads)
</details>

<br>

3. What does this code print? `ship.post` provides `Carrier` with a class whose name is `post`. (Objective: Packaging and Deploying Java Code)

`ship.finder/module-info.java`:

```java
module ship.finder {
    requires transitive ship.api;

    exports ship.finder;

    uses ship.api.Carrier;
}
```

`ship.finder/ship/finder/Carriers.java`:

```java
package ship.finder;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Carriers {
    private Carriers() {
    }

    public static String first() {
        return ServiceLoader.load(Carrier.class).findFirst().map(Carrier::name).orElse("none");
    }
}
```

`ship.app/module-info.java`:

```java
module ship.app {
    requires ship.finder;
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import ship.api.Carrier;
import ship.finder.Carriers;

public class Main {
    public static void main(String[] args) {
        System.out.print(Carriers.first() + " ");
        System.out.print(Main.class.getModule().canUse(Carrier.class) + " ");
        System.out.println(Carriers.class.getModule().canUse(Carrier.class));
    }
}
```

- [ ] A. `post false true`
- [ ] B. `post true true`
- [ ] C. `none false true`
- [ ] D. A `ServiceConfigurationError` is thrown, because `ship.app` does not declare `uses`.
- [ ] E. It does not compile, because `ship.app` does not require `ship.api`.

<details><summary>Show answer</summary>

A. `ServiceLoader.load` is called by code of `ship.finder`, and that module declares `uses`. So the lookup works and finds `post`. `ship.app` has no `uses` directive: `canUse` is `false` for it and `true` for the finder. B gives the consumer a `uses` it does not have. C thinks the provider is not found, though nobody needs to require it. D puts the duty on the wrong module. E ignores `requires transitive ship.api` in the finder.

[Read more](#services-as-a-discovery-boundary)
</details>

<br>

4. What is the result? (Objective: Packaging and Deploying Java Code)

`ship.post/module-info.java`:

```java
module ship.post {
    requires ship.api;

    provides ship.api.Carrier with ship.post.Post;
}
```

`ship.post/ship/post/Post.java`:

```java
package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    Post() {
    }

    public String name() {
        return "post";
    }
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        for (Carrier carrier : ServiceLoader.load(Carrier.class)) {
            System.out.println(carrier.name());
        }
    }
}
```

- [ ] A. It prints `post`.
- [ ] B. It prints nothing.
- [ ] C. It does not compile, because of the descriptor of `ship.post`.
- [ ] D. It does not compile, because the package `ship.post` is not exported.
- [ ] E. A `ServiceConfigurationError` is thrown when the loop starts.

<details><summary>Show answer</summary>

C. The constructor of `Post` has package access. The loader needs a public constructor without parameters or a provider method, and the compiler checks that at the `provides` directive: "the no arguments constructor of the service implementation is not public". A overlooks the missing `public`. B thinks the provider is skipped in silence. D is wrong: provider packages need no export. E moves a compile error to run time.

[Read more](#what-makes-a-class-a-provider)
</details>

<br>

5. What does this code print? (Objective: Packaging and Deploying Java Code)

`ship.post/ship/post/Post.java`:

```java
package ship.post;

import ship.api.Carrier;

public class Post implements Carrier {
    public Post() {
        System.out.print("new ");
    }

    public String name() {
        return "post";
    }
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.util.List;
import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        List<ServiceLoader.Provider<Carrier>> providers = ServiceLoader.load(Carrier.class).stream().toList();
        System.out.print(providers.size() + " ");
        System.out.print(providers.get(0).type().getSimpleName() + " ");
        System.out.print(providers.get(0).get().name() + " ");
        System.out.println(providers.get(0).get().name());
    }
}
```

- [ ] A. `new 1 Post post post`
- [ ] B. `1 new Post post post`
- [ ] C. `1 Post new post post`
- [ ] D. `1 Post new post new post`
- [ ] E. `1 Carrier new post new post`

<details><summary>Show answer</summary>

D. The stream holds `Provider` objects, not carriers; collecting them creates nothing. `type()` returns the provider class without creating an object. Each call of `get()` on a `Provider` creates an object, so `new` appears twice. A and B create the provider too early. C assumes that `get()` remembers its object. E takes `type()` for the service interface; with a constructor provider it is the class itself.

[Read more](#how-serviceloader-loads)
</details>

<br>

6. No module provides `Carrier`. What does this code print? (Objective: Packaging and Deploying Java Code)

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
        System.out.print(loader.stream().count() + " ");
        System.out.print(loader.iterator().hasNext() + " ");
        System.out.println(loader.findFirst().map(Carrier::name).orElse("none"));
    }
}
```

- [ ] A. `0 false none`
- [ ] B. `0 false`, then a `NoSuchElementException`
- [ ] C. A `ServiceConfigurationError` is thrown by `load`.
- [ ] D. It does not compile: a `uses` directive needs a provider.
- [ ] E. `1 true null`

<details><summary>Show answer</summary>

A. A service without providers is no error. The stream is empty, the iterator has nothing, and `findFirst()` returns an empty `Optional`, on which `map` does nothing and `orElse` supplies `none`. B would need a `get()` on the empty `Optional`. C mixes this up with a missing `uses`. D invents a compile-time check. E invents a provider.

[Read more](#how-serviceloader-loads)
</details>

<br>

7. Choose two. Which lines of this descriptor do not compile? `Post` is a public class that implements `Carrier` and has a public constructor without parameters. `Tracker` is a second interface in `ship.api`. (Objective: Packaging and Deploying Java Code)

`ship.post/module-info.java`:

```java
module ship.post {
    requires ship.api;

    uses ship.api.Carrier;
    uses ship.api.Carrier;
    provides ship.api.Carrier with ship.post.Post;
    provides ship.api.Tracker with ship.post.Post;
    exports ship.post to ship.app;
}
```

- [ ] A. The first `uses ship.api.Carrier;`
- [ ] B. The second `uses ship.api.Carrier;`
- [ ] C. `provides ship.api.Carrier with ship.post.Post;`
- [ ] D. `provides ship.api.Tracker with ship.post.Post;`
- [ ] E. `exports ship.post to ship.app;`

<details><summary>Show answer</summary>

B and D. A service may be named in one `uses` directive only; the repetition is an error. `Post` does not implement `Tracker` and has no provider method, so it cannot be provided as one. A is legal, and a module may use a service that it also provides. C is a valid provider. E is a legal qualified export; a provider package need not be exported, but may be.

[Read more](#what-makes-a-class-a-provider)
</details>

<br>

8. This program has one module. What does it print? (Objective: Packaging and Deploying Java Code)

`ship.app/module-info.java`:

```java
module ship.app {
    uses ship.app.Rate;
    provides ship.app.Rate with ship.app.Flat;
}
```

`ship.app/ship/app/Rate.java`:

```java
package ship.app;

public abstract class Rate {
    protected Rate() {
    }

    public abstract int cents();

    public String text() {
        return getClass().getSimpleName() + "=" + cents();
    }
}
```

`ship.app/ship/app/Flat.java`:

```java
package ship.app;

public class Flat extends Rate {
    public Flat() {
    }

    public int cents() {
        return 500;
    }
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.util.ServiceLoader;

public class Main {
    public static void main(String[] args) {
        for (Rate rate : ServiceLoader.load(Rate.class)) {
            System.out.print(rate.text() + " ");
        }
        var descriptor = Main.class.getModule().getDescriptor();
        System.out.println(descriptor.uses().size() + " " + descriptor.provides().size() + " "
                + descriptor.exports().size());
    }
}
```

- [ ] A. `Flat=500 1 1 0`
- [ ] B. `Rate=500 1 1 0`
- [ ] C. `Flat=500 1 1 1`
- [ ] D. `1 1 0`
- [ ] E. It does not compile: a service must be an interface, and its package must be exported.

<details><summary>Show answer</summary>

A. A service may be an abstract class, and one module may be consumer and provider at once. Nothing is exported, and nothing needs to be: all the code is in the same module. `getClass()` is the provider class, `Flat`. B takes the abstract class for the object's class. C counts an export that is not there. D thinks a module does not find its own provider. E invents two rules.

[Read more](#services-as-a-discovery-boundary)
</details>

<br>

9. `ship.post` and `ship.express` each provide `Carrier`, with the names `post` and `express`. Neither exports a package. What does this code print? (Objective: Packaging and Deploying Java Code)

`ship.express/module-info.java`:

```java
module ship.express {
    requires ship.api;

    provides ship.api.Carrier with ship.express.Express;
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.util.ServiceLoader;
import ship.api.Carrier;

public class Main {
    public static void main(String[] args) {
        ServiceLoader<Carrier> loader = ServiceLoader.load(Carrier.class);
        Carrier chosen = loader.stream()
                .map(ServiceLoader.Provider::get)
                .filter(carrier -> carrier.name().startsWith("e"))
                .findFirst()
                .orElseThrow();
        Module provider = chosen.getClass().getModule();
        System.out.println(loader.stream().count() + " " + chosen.name() + " "
                + provider.isExported("ship.express"));
    }
}
```

- [ ] A. `2 express false`
- [ ] B. `2 express true`
- [ ] C. `1 express false`
- [ ] D. `2 post false`, or `2 express false`, depending on the order of the providers
- [ ] E. It does not compile: `chosen.getClass()` belongs to a package that is not exported.

<details><summary>Show answer</summary>

A. Both providers are found. The filter picks the one whose name starts with `e`, whatever the order. Its package is not exported, and the service works all the same. B thinks that being used through a service exports the package. C finds one provider only. D would be right for a plain `findFirst()` on the loader, but the filter makes the result independent of the order. E is wrong: the code never names the class; an object of a hidden class can be used through its interface.

[Read more](#how-serviceloader-loads)
</details>

<br>

10. What is the result? `Parcel` is a public class in `ship.data` with a public field `code` and a private `int` field `grams` with the value 500. `ship.app` requires `ship.data`. (Objective: Packaging and Deploying Java Code)

`ship.data/module-info.java`:

```java
module ship.data {
    exports ship.data;
    opens ship.data to ship.audit;
}
```

`ship.app/ship/app/Main.java`:

```java
package ship.app;

import java.lang.reflect.Field;
import ship.data.Parcel;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Parcel parcel = new Parcel();
        System.out.print(Parcel.class.getFields().length + " ");
        System.out.print(Parcel.class.getDeclaredFields().length + " ");
        Field grams = Parcel.class.getDeclaredField("grams");
        System.out.print(grams.getName() + " ");
        grams.setAccessible(true);
        System.out.println(grams.getInt(parcel));
    }
}
```

- [ ] A. `1 2 grams 500`
- [ ] B. `1 2 grams `, then an `InaccessibleObjectException`
- [ ] C. `1 1 `, then a `NoSuchFieldException`
- [ ] D. `2 2 grams 500`
- [ ] E. It does not compile, because `grams` is private.

<details><summary>Show answer</summary>

B. `getFields()` returns the one public field, `getDeclaredFields()` both. Finding the private field and asking its name is allowed. `setAccessible(true)` is refused: the package is exported to all and opened to `ship.audit` only, and this code runs in `ship.app`. A treats the qualified `opens` as a general one. C thinks private fields cannot be found. D counts the private field as public. E is wrong: the compiler does not check what reflection will reach.

[Read more](#reflection-and-open-packages)
</details>

## Practice Lab

Build a notification program of five modules in a folder of your own, with one subfolder per module.

1. `notify.api` has the package `notify.api` with an interface `Channel`: `String name()` and `String send(String message)`, which returns the text that would go out. Export the package.
2. `notify.mail` has a class `Mail` that implements `Channel` with the name `mail`; `send` returns `mail: ` plus the message. Register it. The module exports nothing.
3. `notify.sms` has a class `Sms` with the name `sms`. It has a private constructor that takes the greatest length of a message. `send` returns `sms: ` plus the message, cut to that length and followed by `...` if it was longer. Register it so that the loader gets an `Sms` with the length 9. Decide how, given that the constructor is private.
4. `notify.hub` is the locator. Its class `Hub` has `static List<Channel> channels()`, sorted by name, and `static Optional<Channel> channel(String name)`.
5. Write the descriptor of `notify.hub`: what it requires and how, what it exports, and the directive for `ServiceLoader`.
6. `notify.app` has a class `Main`. Its descriptor has one `requires` directive and no `uses`.
7. `Main` prints the names of all channels as a list.
8. `Main` sends the message `Order KB-21 has shipped` through the channels named `mail`, `sms` and `pager`, and prints each result. For a name without a channel it prints the name and `: no such channel`.
9. On a last line, `Main` prints whether its own module can use `Channel`, whether the hub's module can, and the number of `uses` directives of the hub.
10. Compile with `-m notify.app,notify.mail,notify.sms` and run. Write down the five lines you expect first. Then compile into a second output folder with `-m notify.app,notify.mail` only, run again, and explain the difference. No source file changed between the two runs.

Try it before you open the model solution in [`solution/Notifier`](solution/Notifier). The expected output is in its `Case.txt`.

## What Next

[Unit 40](../40-jars-and-runtime-images/unit-40.md) packs modules into JAR files, shows what happens to code that has no module descriptor, and builds a runtime image.
