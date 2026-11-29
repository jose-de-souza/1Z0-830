[Index](../README.md) | Previous: [35 Object Serialization](../35-serialization/unit-35.md) | Next: [37 Executors and Synchronization](../37-executors-and-synchronization/unit-37.md)

# Threads and Virtual Threads

| | |
| --- | --- |
| Exam objective | Managing Concurrent Code Execution: create both platform and virtual threads; use both `Runnable` and `Callable` objects; manage the thread lifecycle. Executors, locks and concurrent collections follow in Unit 37. |
| Prerequisites | [Unit 26](../26-functional-interfaces-and-lambdas/unit-26.md) (lambdas, effectively final), [Unit 18](../18-exception-basics/unit-18.md) (checked exceptions) and [Unit 19](../19-try-with-resources/unit-19.md) (try-with-resources). |
| Study time | About 4.5 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can create and start a thread in each of the usual ways, as a platform thread and as a virtual thread. You can say on which thread a piece of code runs, and what `start()` does that `run()` does not. You can name the state of a thread at each point of its life. You can say what `join()` guarantees, and what is not guaranteed without it. You can follow the interrupt flag through `interrupt()`, `isInterrupted()`, `Thread.interrupted()` and a blocking call. And you can say how a virtual thread differs from a platform thread.

## First Mental Model

A program you have written so far does one thing after another. The JVM runs it on one thread, called `main`: a single worker that goes through `main` from top to bottom and through every method it calls.

A second thread is a second worker with its own call stack, going through its own code at the same time. The two share the objects of the program. They do not share a schedule. Which of them runs at a given instant, how far one gets before the other continues, in which order their lines are printed: none of that is decided by your code, and it can differ from run to run.

That is the fact to hold on to in every question: **between two threads there is no order, unless the code creates one.** The tools that create order are few. This unit has three of them. `start()` puts everything the starting thread did before it in front of everything the new thread does. `join()` waits until a thread has finished, so that everything after it comes behind everything the thread did. And `interrupt()` is a polite request to another thread to stop what it is doing.

A thread is given its work as a `Runnable`: an object with one method, `run()`, which takes nothing and returns nothing.

Java has two kinds of threads. A platform thread is a thread of the operating system; it is costly, and a program can have some thousands. A virtual thread is managed by the JVM, costs very little, and a program can have millions. In code they are both `Thread` objects.

## Vocabulary

| Term | Meaning |
| --- | --- |
| thread | An independent path of execution with its own call stack. |
| `Runnable` | The functional interface `void run()`: a task without result. |
| `Callable<V>` | The functional interface `V call() throws Exception`: a task with a result, which may throw checked exceptions. |
| platform thread | A thread backed one to one by a thread of the operating system. |
| virtual thread | A lightweight thread scheduled by the JVM (Java 21). |
| to start | To make a new thread begin executing its `run()` method. |
| to join | To wait until another thread has finished. |
| thread state | One of `NEW`, `RUNNABLE`, `BLOCKED`, `WAITING`, `TIMED_WAITING`, `TERMINATED`. |
| interrupt flag | A `boolean` that every thread has, set by `interrupt()`. |
| daemon thread | A thread that does not keep the JVM alive. |
| happens-before | A guarantee that what one thread wrote is visible to another thread at a given point. |

## Run This Unit

Open a terminal in this folder. The main example computes shipping data on several threads: `ThreadLifecycleProbe` takes one platform thread through its life, `VirtualShipmentService` runs one virtual thread per request, `ShippingCostTask` splits a sum across the threads of a pool, `ShipmentRequest` and `ShipmentResult` are the data, and `ShippingConcurrencyApplication` prints the results.

```sh
javac --release 21 -Xlint:all -Werror ShipmentRequest.java ShipmentResult.java ThreadLifecycleProbe.java VirtualShipmentService.java ShippingCostTask.java ShippingConcurrencyApplication.java
java ShippingConcurrencyApplication
```

Expected output:

```text
Lifecycle: before=NEW
Lifecycle: blocked=WAITING
Lifecycle: after=TERMINATED restored=true queueEmpty=true
Routes: [ShipmentResult[orderId=O-801, route=ATLANTIC, virtual=true], ShipmentResult[orderId=O-802, route=CENTRAL, virtual=true], ShipmentResult[orderId=O-803, route=STANDARD, virtual=true]]
Shipping cost: 5700
```

The [Worked Trace](#worked-trace) follows the five lines. Every example of this unit is written so that its output is the same on every run; where two threads could print in either order, the code makes one wait for the other.

## Creating Threads

**Rule: a thread is created with a `Runnable`, or as a subclass of `Thread` that overrides `run()`; calling `start()` makes a new thread execute `run()`, while calling `run()` yourself executes it on the current thread like any method.**

`CreatingThreads.java`:

```java
Runnable task = () -> System.out.println("task runs on " + Thread.currentThread().getName());

Thread first = new Thread(task, "packer-1");
first.start();
first.join();

Thread second = Thread.ofPlatform().name("packer-2").start(task);
second.join();

Thread third = Thread.ofPlatform().name("packer-3").unstarted(task);
```

| Way | Notes |
| --- | --- |
| `new Thread(runnable)`, `new Thread(runnable, name)` | Creates the thread; it does not run until `start()`. |
| `Thread.ofPlatform().name(...).start(runnable)` | The builder of Java 21: creates and starts. |
| `Thread.ofPlatform().unstarted(runnable)` | Creates without starting. |
| `class LabelPrinter extends Thread` with `run()` overridden | The older way; `new LabelPrinter().start()`. |

`Thread.currentThread()` returns the thread that is executing the line. The file uses it to show where code runs:

```java
Thread notStarted = new Thread(task, "packer-4");
notStarted.run();
task.run();
```

Both lines print `task runs on main`. `run()` is an ordinary method call; no thread is started, and the object `packer-4` stays in the state `NEW`. Only `start()` creates a new path of execution.

`start()` returns at once. The thread that called it goes on with its next line while the new thread begins its work. The file calls `join()` after each `start()` so that the lines come out in a fixed order.

```sh
javac --release 21 -Xlint:all -Werror CreatingThreads.java
java CreatingThreads
```

Expected output:

```text
task runs on packer-1
task runs on packer-2
packer-3 is alive before start: false
task runs on packer-3
subclass runs on label-printer
task runs on main
task runs on main
false NEW main false
```

## The Thread Lifecycle

**Rule: a thread is `NEW` until it is started, `TERMINATED` once `run()` has ended, and in between `RUNNABLE` or in one of three waiting states; it can be started once.**

| State | The thread |
| --- | --- |
| `NEW` | has been created and not started. |
| `RUNNABLE` | is running, or ready to run as soon as it gets a processor. |
| `BLOCKED` | is waiting to enter a `synchronized` block that another thread is in (Unit 37). |
| `WAITING` | is waiting without a time limit, for example in `join()` or for a latch. |
| `TIMED_WAITING` | is waiting with a time limit, for example in `Thread.sleep(millis)` or `join(millis)`. |
| `TERMINATED` | has finished: `run()` returned, or ended with an exception. |

`Lifecycle.java` moves one thread through all six and prints `getState()` at each point. `isAlive()` is `true` from `start()` until the thread has terminated.

There is no way back. A thread that has terminated cannot run again, and calling `start()` a second time on any thread throws `IllegalThreadStateException`. To do the work again, create a new thread with the same `Runnable`.

A thread ends when its `run()` method ends. An exception that leaves `run()` ends that thread, with a stack trace on the error output; the other threads go on.

```sh
javac --release 21 -Xlint:all -Werror Lifecycle.java
java Lifecycle
```

Expected output:

```text
created:      NEW false
await():      WAITING true
sleep(60000): TIMED_WAITING
wants a lock: BLOCKED
the worker holds the lock for a moment
finished:     TERMINATED false
main itself:  RUNNABLE
a thread cannot be started twice
```

## Happens-Before in Practical Terms

**Rule: what a thread did before calling `start()` is visible to the started thread; what a thread did before it terminated is visible to a thread that has returned from `join()` on it. Without such a link, one thread may not rely on seeing what another has written.**

`HappensBefore.java`:

```java
configured = 21;
Thread worker = new Thread(() -> result = configured * 2);
worker.start();
worker.join();
System.out.println("after join: " + result);
```

`configured` was written before `start()`, so the worker sees 21. `result` was written by the worker before it ended, and `main` reads it after `join()`, so it sees 42. Remove the `join()`, and `main` might print 42 or 0: it might read before the worker has written, and even afterwards it has no guarantee of seeing the new value.

`join()` waits until the thread has terminated. On a thread that has already finished, or was never started, it returns at once. `join(millis)` waits at most that long. Both declare `InterruptedException`.

When several threads work at the same time, give each its own place to write:

```java
int[] totals = new int[4];
for (int index = 0; index < totals.length; index++) {
    int slot = index;
    Thread thread = new Thread(() -> {
        for (int step = 1; step <= 1000; step++) {
            totals[slot] += step;
        }
    });
```

Four threads, four elements, and `main` adds them up after joining all four. No two threads touch the same element, so nothing can go wrong. If all four added to one shared variable, updates would be lost; Unit 37 shows that and the cure.

The lambda uses `slot`, a copy made on each pass, because the loop variable `index` is not effectively final (Unit 26).

```sh
javac --release 21 -Xlint:all -Werror HappensBefore.java
java HappensBefore
```

Expected output:

```text
after join: 42
four workers, each with its own slot: 2002000
joining a finished thread returns at once: false
```

## Interruption

**Rule: `interrupt()` sets the interrupt flag of a thread; a thread that is sleeping, waiting or joining then stops waiting with an `InterruptedException`, and throwing that exception clears the flag.**

Interrupting does not stop a thread. It leaves a message, and the thread decides what to do with it.

Three methods deal with the flag, and they are easy to confuse:

| Method | Kind | Does |
| --- | --- | --- |
| `thread.interrupt()` | instance | sets the flag of that thread |
| `thread.isInterrupted()` | instance | returns the flag and leaves it as it is |
| `Thread.interrupted()` | static | returns the flag of the current thread and clears it |

`Interruption.java`, on the main thread itself:

```java
self.interrupt();
System.out.println(self.isInterrupted() + " " + self.isInterrupted());
System.out.println(Thread.interrupted() + " " + Thread.interrupted() + " " + self.isInterrupted());
```

The first line prints `true true`: asking does not change the flag. The second prints `true false false`: the first call of `Thread.interrupted()` returned `true` and cleared the flag.

A thread that is blocked finds out through an exception:

```java
try {
    Thread.sleep(60_000);
    report[0] = "slept the whole minute";
} catch (InterruptedException interrupted) {
    report[0] = "woken; flag " + Thread.currentThread().isInterrupted();
    Thread.currentThread().interrupt();
    report[1] = "restored; flag " + Thread.currentThread().isInterrupted();
}
```

Inside the handler the flag is `false`, since the exception has taken its place. Code that catches `InterruptedException` and cannot end the thread right there should set the flag again with `Thread.currentThread().interrupt()`, so that the code further out still sees that an interruption was requested. A handler that does nothing loses the request.

If the flag is already set when `sleep` is called, `sleep` throws at once without sleeping.

A thread that is busy computing never throws by itself. It has to look at the flag:

```java
while (!Thread.currentThread().isInterrupted()) {
    counted[0]++;
}
```

`InterruptedException` is a checked exception. `Thread.sleep`, `join` and the waiting methods of Unit 37 declare it.

```sh
javac --release 21 -Xlint:all -Werror Interruption.java
java Interruption
```

Expected output:

```text
false
true true
true false false
sleep threw at once; the flag is now false
woken; flag false | restored; flag true
the busy thread saw the flag and stopped: true
```

## Sleeping and Daemon Threads

**Rule: `Thread.sleep(millis)` is static and makes the current thread wait; the JVM ends when the last thread that is not a daemon has ended.**

`Thread.sleep` always concerns the thread that executes the call. `worker.sleep(100)` compiles, because a static method may be called through a variable, and it puts the calling thread to sleep, not `worker`. A sleeping thread keeps every lock it holds.

Sleeping is not a way to order threads. "Sleep 100 ms and the other thread will be done" holds on most runs and fails on some; `join()` holds on all.

A program does not end when `main` returns. It ends when all its non-daemon threads have ended. `SleepAndDaemon.java`:

```java
daemon.setDaemon(true);
System.out.println(user.isDaemon() + " " + daemon.isDaemon() + " " + Thread.currentThread().isDaemon());
```

| | Non-daemon thread | Daemon thread |
| --- | --- | --- |
| Default for a thread created by `main` | yes | |
| Keeps the JVM running | yes | no: it is abandoned when the others have finished, in the middle of whatever it does |
| Set with | | `setDaemon(true)`, before `start()` |

`setDaemon` on a thread that has been started throws `IllegalThreadStateException`. A new thread inherits the daemon status of the thread that creates it.

The file's daemon thread sleeps for a minute, and the program ends after a fraction of a second: `finally` blocks and unfinished work of a daemon thread are not waited for.

```sh
javac --release 21 -Xlint:all -Werror SleepAndDaemon.java
java SleepAndDaemon
```

Expected output:

```text
slept at least 50 ms: true
false true false
daemon status cannot change after start
false true
main ends; the sleeping daemon does not keep the JVM alive
```

## Virtual Threads

*Since Java 21.*

**Rule: a virtual thread is a `Thread` that the JVM schedules itself; it is created with `Thread.ofVirtual()`, `Thread.startVirtualThread(runnable)` or an executor that starts one per task, it is always a daemon thread, and it has no name unless given one.**

`VirtualThreads.java`:

```java
Thread platform = Thread.ofPlatform().name("platform-1").unstarted(task);
Thread virtual = Thread.ofVirtual().name("virtual-1").unstarted(task);
Thread unnamed = Thread.ofVirtual().unstarted(task);
Thread quick = Thread.startVirtualThread(task);
```

| | Platform thread | Virtual thread |
| --- | --- | --- |
| Created with | `new Thread(...)`, `Thread.ofPlatform()` | `Thread.ofVirtual()`, `Thread.startVirtualThread(...)`; never with `new Thread(...)` |
| `isVirtual()` | `false` | `true` |
| Daemon | as set; default from the creating thread | always; `setDaemon(false)` throws `IllegalArgumentException` |
| Name | `Thread-0`, `Thread-1`, ... by default | empty by default |
| Priority | can be set | fixed at the normal priority |
| Cost | a thread of the operating system each | small; millions are possible |
| Good for | work that keeps a processor busy | tasks that mostly wait: for a file, a database, another service |

Everything else in this unit, `start`, `join`, `interrupt`, the states, works the same for both.

When a virtual thread blocks, in `sleep` or while it waits for data, the JVM takes it off the operating-system thread that was carrying it and lets that thread carry another virtual thread. That is why ten thousand of them can sleep at once:

```java
for (int number = 0; number < 10_000; number++) {
    threads.add(Thread.ofVirtual().start(() -> {
        try {
            Thread.sleep(10);
            finished.incrementAndGet();
```

The counter is an `AtomicInteger`, which many threads may change safely (Unit 37).

Because virtual threads are daemon threads, a program must wait for them, with `join()` or by closing their executor, or it may end before they have run.

The usual way to use them is one new virtual thread per task, through an executor:

```java
try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int number = 0; number < 100; number++) {
        executor.submit(() -> {
```

An `ExecutorService` is closeable since Java 19. Leaving the try-with-resources statement waits until every submitted task has finished, which is what makes the count after it reliable. Virtual threads are not kept in a pool for reuse: they are cheap enough to create one for every task and let it end.

`submit` also accepts a `Callable`, a task that returns a value and may throw a checked exception. Unit 37 covers how its result is collected.

```sh
javac --release 21 -Xlint:all -Werror VirtualThreads.java
java VirtualThreads
```

Expected output:

```text
false true true
false true [] virtual-1 NEW
a virtual thread is always a daemon thread
10,000 virtual threads slept and finished: 10000
one new virtual thread per task: 100
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `run()` where `start()` was meant.**

```java
Thread worker = new Thread(() -> System.out.println("runs on " + Thread.currentThread().getName()), "packer");
worker.run();
```

Prints `runs on main`. No second thread ever exists. Fix: `worker.start()`.

**Trap 2: starting a thread twice.**

```java
worker.start();
worker.join();
worker.start();
```

Prints `packing` once, then throws `IllegalThreadStateException`. Fix: a new `Thread` object for the same `Runnable`.

**Trap 3: `Thread.sleep` without handling its exception.**

```java
public static void main(String[] args) {
    Thread.sleep(10);
```

```text
error: unreported exception InterruptedException; must be caught or declared to be thrown
```

Fix: `throws InterruptedException`, or a `try` statement.

**Trap 4: `Thread.interrupted()` asked twice.**

```java
Thread.currentThread().interrupt();
if (Thread.interrupted()) {
    System.out.println("interrupted: " + Thread.interrupted());
}
```

Prints `interrupted: false`: the test cleared the flag. Fix: `isInterrupted()`, which only looks.

**Trap 5: an empty handler for `InterruptedException`.**

```java
} catch (InterruptedException interrupted) {
    System.out.println("stopping");
}
flagAfterCatch[0] = Thread.currentThread().isInterrupted();
```

The flag is `false` after the handler: the request to stop is gone. Fix: `Thread.currentThread().interrupt()` in the handler.

**Trap 6: `setDaemon` after `start`.**

```java
cleaner.start();
cleaner.setDaemon(true);
```

Throws `IllegalThreadStateException`. Fix: set it first.

**Trap 7: writing a result into a local variable from a thread.**

```java
int total = 0;
Thread worker = new Thread(() -> total = 42);
```

```text
error: local variables referenced from a lambda expression must be final or effectively final
```

Fix: an array element, a field or an atomic variable, read after `join()`.

**Trap 8: making a virtual thread a non-daemon.**

```java
Thread worker = Thread.ofVirtual().unstarted(() -> System.out.println("working"));
worker.setDaemon(false);
```

Throws `IllegalArgumentException`. Fix: a platform thread, if the thread must keep the JVM alive; otherwise `join()`.

**Trap 9: a checked exception in a `Runnable`.**

```java
Runnable pause = () -> Thread.sleep(10);
```

```text
error: unreported exception InterruptedException; must be caught or declared to be thrown
```

`Runnable.run()` declares no exception. Fix: catch it in the lambda; or use a `Callable`, whose `call()` declares `Exception`.

## Worked Trace

**Lifecycle.** `ThreadLifecycleProbe.newWorker()` builds a platform thread that is not started:

```java
return Thread.ofPlatform().name("shipment-probe").unstarted(() -> {
    started.countDown();
    try {
        commands.take();
    } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();
        interruptRestored.set(Thread.currentThread().isInterrupted());
    }
});
```

| Line of output | What happened |
| --- | --- |
| `Lifecycle: before=NEW` | Created, not started. |
| `Lifecycle: blocked=WAITING` | After `start()`, the worker calls `take()` on an empty queue, which waits without a time limit. The application first waits for a latch that the worker counts down, then loops until the state is `WAITING`; without that it might ask too early and see `RUNNABLE`. |
| `Lifecycle: after=TERMINATED restored=true queueEmpty=true` | `interrupt()` makes `take()` throw `InterruptedException`. The handler sets the flag again and records that it is set. Then `run()` ends. `join()` returns, and only then does `main` read what the worker recorded. |

**Virtual threads.** `VirtualShipmentService.routeAll` creates an executor that starts one virtual thread per task, hands it one `Callable` per request with `invokeAll`, and reads the results in the order of the requests. The line `Routes: [...]` shows `virtual=true` three times: each task asked `Thread.currentThread().isVirtual()`. The order of the results is the order of the list, whichever thread finished first. The service keeps the order id in a `ThreadLocal`, a variable of which every thread has its own copy, and removes it in `finally`.

**A pool for computing.** `ShippingCostTask` is a `RecursiveTask`: a task that splits its range in two, hands one half to another thread of a `ForkJoinPool` with `fork()`, computes the other half itself, and adds the two results after `join()`. Six costs are split until the pieces have at most two elements. `Shipping cost: 5700` is their sum, the same however the work was divided. The exam does not ask you to write such a task; it is the mechanism under parallel streams (Unit 30).

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
public class Q01 {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.print(Thread.currentThread().getName() + " ");
        Thread a = new Thread(task, "A");
        Thread b = new Thread(task, "B");
        a.run();
        b.start();
        b.join();
        task.run();
        System.out.println(a.getState() + " " + b.getState());
    }
}
```

- [ ] A. `main B main NEW TERMINATED`
- [ ] B. `A B main TERMINATED TERMINATED`
- [ ] C. `A B main NEW TERMINATED`
- [ ] D. `main main main NEW NEW`
- [ ] E. The order of the first three words cannot be predicted.

<details><summary>Show answer</summary>

A. `a.run()` is a plain method call on the main thread: it prints `main`, and thread `a` is never started, so it stays `NEW`. `b.start()` runs the task on thread `B`, and `join()` waits for it. `task.run()` again runs on `main`. B and C think `run()` starts thread `a`. D thinks `start()` runs on the caller. E would be right without the `join()`.

[Read more](#creating-threads)
</details>

<br>

2. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
public class Q02 {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> { });
        String before = worker.getState() + "/" + worker.isAlive();
        worker.start();
        worker.join();
        String after = worker.getState() + "/" + worker.isAlive();
        System.out.println(before + " " + after + " " + Thread.currentThread().getState() + " "
                + Thread.currentThread().isAlive());
    }
}
```

- [ ] A. `NEW/false TERMINATED/false RUNNABLE true`
- [ ] B. `NEW/true TERMINATED/false RUNNABLE true`
- [ ] C. `NEW/false TERMINATED/true RUNNABLE true`
- [ ] D. `NEW/false RUNNABLE/true RUNNABLE true`
- [ ] E. `RUNNABLE/false TERMINATED/false RUNNABLE true`

<details><summary>Show answer</summary>

A. Before `start()` a thread is `NEW` and not alive. After `join()` it has terminated and is not alive. The main thread, which is executing the `println`, is `RUNNABLE` and alive. B counts a new thread as alive. C counts a terminated one as alive. D ignores that `join()` waited for the end. E starts the thread at creation.

[Read more](#the-thread-lifecycle)
</details>

<br>

3. What is the result? (Objective: Managing Concurrent Code Execution)

```java
public class Q03 {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> System.out.println("run"));
        worker.start();
        worker.join();
        System.out.println(worker.getState());
        worker.start();
        System.out.println("end");
    }
}
```

- [ ] A. `run`, `TERMINATED`, then an `IllegalThreadStateException`
- [ ] B. `run`, `TERMINATED`, `run`, `end`
- [ ] C. `run`, `TERMINATED`, `end`
- [ ] D. `run`, `RUNNABLE`, then an `IllegalThreadStateException`
- [ ] E. It does not compile.

<details><summary>Show answer</summary>

A. The thread runs once and terminates. The second `start()` throws, and `end` is not reached. B lets a thread run twice. C lets the second `start()` do nothing. D forgets that `join()` waited. E is wrong: the compiler does not know how often `start()` has been called.

[Read more](#the-thread-lifecycle)
</details>

<br>

4. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.atomic.AtomicInteger;

public class Q04 {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger packed = new AtomicInteger();
        Thread first = new Thread(() -> packed.addAndGet(10));
        Thread second = new Thread(() -> packed.addAndGet(5));
        int beforeStart = packed.get();
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println(beforeStart + " " + packed.get() + " " + first.isAlive() + " " + second.getState());
    }
}
```

- [ ] A. `0 15 false TERMINATED`
- [ ] B. `0 0 false TERMINATED`
- [ ] C. `0 15 true RUNNABLE`
- [ ] D. `0 10 false TERMINATED` or `0 5 false TERMINATED`, depending on the run
- [ ] E. The second number cannot be predicted.

<details><summary>Show answer</summary>

A. Nothing has run before `start()`: 0. After both `join()` calls both threads have finished, so both additions have happened, in whichever order: 15. An `AtomicInteger` loses no update. Both threads are terminated and not alive. B reads before the threads have run. C ignores the joins. D and E would describe code without `join()`, or without an atomic counter.

[Read more](#happens-before-in-practical-terms)
</details>

<br>

5. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
public class Q05 {
    public static void main(String[] args) {
        Thread self = Thread.currentThread();
        self.interrupt();
        String flags = self.isInterrupted() + " " + Thread.interrupted() + " " + Thread.interrupted() + " "
                + self.isInterrupted();
        self.interrupt();
        try {
            Thread.sleep(1_000);
            flags += " slept";
        } catch (InterruptedException interrupted) {
            flags += " woken " + self.isInterrupted();
        }
        System.out.println(flags);
    }
}
```

- [ ] A. `true true false false woken false`
- [ ] B. `true true true true woken true`
- [ ] C. `true true false false slept`
- [ ] D. `true false false false woken false`
- [ ] E. `true true false false woken true`

<details><summary>Show answer</summary>

A. `isInterrupted()` reports `true` and changes nothing. The first `Thread.interrupted()` reports `true` and clears the flag, so the second and the following `isInterrupted()` report `false`. After the second `interrupt()`, `sleep` throws at once, and throwing clears the flag again. B lets nothing clear the flag. C lets the thread sleep although the flag is set. D lets `isInterrupted()` clear it. E keeps the flag set inside the handler.

[Read more](#interruption)
</details>

<br>

6. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.CountDownLatch;

public class Q06 {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        StringBuilder log = new StringBuilder();
        Thread worker = new Thread(() -> {
            ready.countDown();
            try {
                Thread.sleep(60_000);
                log.append("A");
            } catch (InterruptedException interrupted) {
                log.append("B").append(Thread.currentThread().isInterrupted());
            } finally {
                log.append("C");
            }
            log.append("D");
        });
        worker.start();
        ready.await();
        worker.interrupt();
        worker.join();
        System.out.println(log);
    }
}
```

- [ ] A. `BfalseCD`
- [ ] B. `BtrueCD`
- [ ] C. `ACD`
- [ ] D. `BfalseC`
- [ ] E. `AC` or `BfalseCD`, depending on the run

<details><summary>Show answer</summary>

A. The worker is interrupted while it sleeps, or just before; either way `sleep` throws. `A` is skipped. In the handler the flag is `false`. `finally` adds `C`, and since the exception was caught, the code after the `try` statement adds `D`. `main` prints after `join()`. B keeps the flag set in the handler. C lets the sleep finish. D ends the thread at `finally`. E is wrong: an interrupt that arrives before `sleep` makes `sleep` throw at once, so the outcome is the same.

[Read more](#interruption)
</details>

<br>

7. Choose three. Which lines do not compile? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.Callable;

public class Q07 {
    static class Packer extends Thread {
        @Override
        public void run() {
            Thread.sleep(10);
        }
    }

    static void waitFor(Thread thread) {
        thread.join();
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable first = () -> Thread.sleep(10);
        Callable<Integer> second = () -> {
            Thread.sleep(10);
            return 1;
        };
        Thread.sleep(10);
        System.out.println(first + " " + second);
    }
}
```

- [ ] A. `Thread.sleep(10);` in `Packer.run()`
- [ ] B. `thread.join();` in `waitFor`
- [ ] C. `Runnable first = () -> Thread.sleep(10);`
- [ ] D. `Thread.sleep(10);` in the `Callable` lambda
- [ ] E. `Thread.sleep(10);` in `main`

<details><summary>Show answer</summary>

A, B and C. `sleep` and `join` declare the checked `InterruptedException`. `run()` overrides a method that declares no exception, and `waitFor` declares none: neither may let it out. A `Runnable` lambda is a `run()` method too. D compiles: `Callable.call()` declares `Exception`. E compiles: `main` declares `InterruptedException`.

[Read more](#interruption)
</details>

<br>

8. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
public class Q08 {
    public static void main(String[] args) throws InterruptedException {
        Thread platform = new Thread(() -> { });
        Thread virtual = Thread.ofVirtual().unstarted(() -> { });
        Thread started = Thread.startVirtualThread(() -> { });
        started.join();
        System.out.println(platform.isVirtual() + " " + platform.isDaemon() + " " + virtual.isVirtual() + " "
                + virtual.isDaemon() + " " + virtual.getName().isEmpty() + " " + virtual.getState() + " "
                + started.getState());
    }
}
```

- [ ] A. `false false true true true NEW TERMINATED`
- [ ] B. `false false true false true NEW TERMINATED`
- [ ] C. `false false true true false NEW TERMINATED`
- [ ] D. `false true true true true NEW TERMINATED`
- [ ] E. `false false true true true RUNNABLE TERMINATED`

<details><summary>Show answer</summary>

A. A thread from `new Thread` is a platform thread and, created by `main`, not a daemon. A virtual thread is always a daemon and has an empty name unless given one. `unstarted` leaves it `NEW`. `startVirtualThread` starts it, and after `join()` it has terminated. B makes a virtual thread a non-daemon. C gives it a default name. D makes the platform thread a daemon. E starts the unstarted thread.

[Read more](#virtual-threads)
</details>

<br>

9. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Q09 {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger done = new AtomicInteger();
        AtomicInteger virtual = new AtomicInteger();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int task = 0; task < 50; task++) {
                executor.submit(() -> {
                    try {
                        Thread.sleep(20);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    }
                    done.incrementAndGet();
                    if (Thread.currentThread().isVirtual()) {
                        virtual.incrementAndGet();
                    }
                });
            }
        }
        System.out.println(done.get() + " " + virtual.get());
    }
}
```

- [ ] A. `50 50`
- [ ] B. `0 0`
- [ ] C. A number below 50 that differs from run to run, twice
- [ ] D. `50 0`
- [ ] E. `50 1`

<details><summary>Show answer</summary>

A. Leaving the try-with-resources statement closes the executor, and closing waits for all submitted tasks. By the time of the `println` all fifty have run. Each ran on a new virtual thread of its own. B and C print before the tasks have finished, which the closing prevents. D thinks the tasks run on platform threads. E thinks one virtual thread is reused for all tasks.

[Read more](#virtual-threads)
</details>

<br>

10. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
public class Q10 {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.print("runnable ");
        Thread plain = new Thread(task);
        Thread overriding = new Thread(task) {
            @Override
            public void run() {
                System.out.print("override ");
            }
        };
        Thread calling = new Thread(task) {
            @Override
            public void run() {
                System.out.print("before ");
                super.run();
            }
        };
        for (Thread thread : new Thread[] {plain, overriding, calling}) {
            thread.start();
            thread.join();
        }
        System.out.println();
    }
}
```

- [ ] A. `runnable override before runnable`
- [ ] B. `runnable runnable override before runnable`
- [ ] C. `runnable override runnable before runnable`
- [ ] D. `runnable override before`
- [ ] E. `runnable runnable runnable`

<details><summary>Show answer</summary>

A. The `run()` method of `Thread` calls the `Runnable` it was given. A subclass that overrides `run()` replaces that: the second thread prints `override` and never touches the task. The third prints `before` and then calls `super.run()`, which runs the task. B and C run the task in addition to an override that does not call `super`. D loses the task behind `super.run()`. E ignores the overrides.

[Read more](#creating-threads)
</details>

## Practice Lab

Write `ParcelScanner.java` in a folder of your own: one class with a `main` method and two static methods.

1. `weigh(String parcel)` returns the sum of the character codes of the text. It stands for some work that takes a while.
2. `weighAll(List<String> parcels, boolean virtual)` starts one thread per parcel, a virtual thread if the flag says so and otherwise a platform thread named `scanner-0`, `scanner-1`, and so on. Each thread writes the weight of its parcel into its own element of an `int[]`. The method joins all threads and returns the array.
3. Decide before you write it: why may each thread write into the array without any protection, and why must the method join before it returns?
4. In `main`, weigh `KB-21`, `MS-10` and `CB-7` on platform threads and again on virtual threads. Print the three weights and whether the two arrays are equal.
5. Create, without starting it, a platform thread named `conveyor`. Its task counts down a `CountDownLatch`, sleeps for a minute, and records one of two texts in a `String[]`: that it ran the full minute, or that it stopped early, together with the value of its interrupt flag after restoring it.
6. Print the state of the conveyor thread, whether it is alive, and whether it is a daemon.
7. Start it, wait for the latch, interrupt it, and join it. Print the recorded text, the state and the name.
8. Try to start it again and print a line when that fails.
9. Write down the four lines you expect before you run it with `java ParcelScanner.java`.
10. Remove the loop of `join()` calls from `weighAll` and run the program a few times. Then remove the line that restores the interrupt flag and predict the change in the output.

Try it before you open the model solution in [`solution/ParcelScanner.java`](solution/ParcelScanner.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 37](../37-executors-and-synchronization/unit-37.md) hands the threads over to executors, collects results with `Future`, and deals with what this unit avoided: several threads changing the same data.
