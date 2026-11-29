[Index](../README.md) | Previous: [36 Threads and Virtual Threads](../36-threads-and-virtual-threads/unit-36.md) | Next: [38 Modules and Packages](../38-modules-and-packages/unit-38.md)

# Executors and Synchronization

| | |
| --- | --- |
| Exam objective | Managing Concurrent Code Execution: use both `Runnable` and `Callable` objects, and use different `Executor` services and the concurrent API to run tasks; develop thread-safe code, using locking mechanisms and the concurrent API; process Java collections concurrently. |
| Prerequisites | [Unit 36](../36-threads-and-virtual-threads/unit-36.md) (threads, `join`, interruption), [Unit 26](../26-functional-interfaces-and-lambdas/unit-26.md) (lambdas) and [Unit 24](../24-maps-and-generics/unit-24.md) (`Map.merge`). |
| Study time | About 6 hours: 2.5 hours of reading, 1.5 hours for the quiz, 2 hours for the lab. |

## Goal

After this unit you can hand tasks to an executor in each of its ways and say what you get back. You can follow a `Future` through success, failure, timeout and cancellation. You can choose an executor and shut it down, and say what happens to tasks that are running, waiting or arriving late. You can say why a counter changed by several threads loses updates, and repair it in three ways: with `synchronized`, with a `Lock`, and with an atomic class. And you can pick the collection that is safe for several threads.

This is a long unit. It falls into two halves that can be studied on different days: executors and futures first, then shared data.

## First Mental Model

**Executors.** Unit 36 created a thread for every piece of work. That mixes two things: what is to be done, and who does it. An executor separates them. You describe the work as a task, a `Runnable` or a `Callable`, and hand it over. The executor owns the threads and decides which of them runs the task and when. For a task that produces a result it gives you a `Future`: a ticket for a result that does not exist yet.

**Shared data.** Two threads that only read the same data cannot disturb each other. Trouble starts when at least one of them writes. The statement `count++` looks like one step and is three: read the value, add one, write the result. Two threads can both read 5, both add one, and both write 6. One increment is lost, with no exception and no warning, and only on some runs.

There are three cures, and the second half of the unit is about them:

- Let only one thread at a time into the code that touches the data. That is a lock: the keyword `synchronized`, or a `Lock` object.
- Use a variable whose operations cannot be split: the atomic classes.
- Use a collection that is built for several threads.

A rule that covers all three: every access to shared, changing data has to go through the same protection, the reads too.

## Vocabulary

| Term | Meaning |
| --- | --- |
| task | A piece of work as an object: a `Runnable` or a `Callable`. |
| `ExecutorService` | An object that accepts tasks and runs them on threads it manages. |
| thread pool | A set of threads that an executor keeps and reuses. |
| `Future<V>` | A handle for the result of a task that may not have finished. |
| to shut down | To tell an executor to accept no more tasks. |
| race condition | A result that depends on the timing of threads. |
| atomic | Said of an operation that other threads see either not at all or completed, never half done. |
| critical section | Code that only one thread at a time may execute. |
| monitor, intrinsic lock | The lock that every object has, used by `synchronized`. |
| reentrant | Said of a lock that the thread holding it may take again. |
| `volatile` | A field modifier: every read sees the latest write by any thread. |
| deadlock | Two or more threads, each waiting for a lock that another of them holds. |

## Run This Unit

Open a terminal in this folder. The main example fulfils three orders at the same time: `FulfillmentCoordinator` turns requests into tasks, `InventoryLedger` protects the stock with `synchronized`, `RevenueLedger` protects the revenue with a `Lock`, `FulfillmentRequest` and `FulfillmentResult` are the data, and `FulfillmentExecutorApplication` runs it all and then shows a timeout and a scheduled task.

```sh
javac --release 21 -Xlint:all -Werror FulfillmentRequest.java FulfillmentResult.java InventoryLedger.java RevenueLedger.java FulfillmentCoordinator.java FulfillmentExecutorApplication.java
java FulfillmentExecutorApplication
```

Expected output:

```text
Results: [FulfillmentResult[orderId=O-701, reserved=true], FulfillmentResult[orderId=O-702, reserved=true], FulfillmentResult[orderId=O-703, reserved=true]]
State: KB-21=0 HD-5=1 revenue=6000 accepting=false
Completed: KB-21=2 HD-5=1
Timed out: true
Cancelled: done=true cancelled=true
Scheduled: cancelled=true
```

The [Worked Trace](#worked-trace) follows the six lines.

## Tasks, Submission, and Results

**Rule: `execute(Runnable)` runs a task and returns nothing; `submit` returns a `Future`, whose `get()` waits for the task and gives its result, which is `null` for a `Runnable`.**

`Submitting.java`:

```java
executor.execute(() -> System.out.println("execute: a Runnable, nothing comes back"));

Future<?> noResult = executor.submit(() -> System.out.println("submit: a Runnable"));
System.out.println("its Future gives " + noResult.get());

Future<Integer> withResult = executor.submit(() -> 6 * 7);
System.out.println("submit: a Callable gives " + withResult.get());
```

| Method | Takes | Returns |
| --- | --- | --- |
| `execute(runnable)` | a `Runnable` | `void` |
| `submit(runnable)` | a `Runnable` | `Future<?>`; `get()` gives `null` when the task has finished |
| `submit(runnable, value)` | a `Runnable` and a value | `Future<T>`; `get()` gives that value |
| `submit(callable)` | a `Callable<T>` | `Future<T>`; `get()` gives what the task returned |
| `invokeAll(tasks)` | a collection of `Callable<T>` | a `List<Future<T>>`, in the order of the tasks, when all have finished |
| `invokeAny(tasks)` | a collection of `Callable<T>` | the result of one task that succeeded, as a `T`, not a `Future` |

`Runnable` and `Callable` differ in two ways: `run()` returns nothing and declares no checked exception; `call()` returns a value and declares `Exception`.

`submit` is overloaded for both, and the compiler chooses by the body of the lambda. A body that yields a value, such as `() -> 6 * 7`, makes a `Callable`. A body that is a `void` call, such as `() -> System.out.println(...)`, makes a `Runnable`. A block that ends in `return value;` is a `Callable`; a block without it is a `Runnable`.

`get()` blocks until the result is there. It declares two checked exceptions, `InterruptedException` and `ExecutionException`.

`invokeAll` waits for every task before it returns, and its list is in the order of the tasks you gave, not in the order of finishing:

```java
List<Future<String>> futures = executor.invokeAll(tasks);
```

The tasks sleep for 80, 0 and 30 milliseconds and the results are `slow`, `fast`, `medium`, each already done.

```sh
javac --release 21 -Xlint:all -Werror Submitting.java
java Submitting
```

Expected output:

```text
execute: a Runnable, nothing comes back
submit: a Runnable
its Future gives null
submit: a Callable gives 42
submit: a Runnable and a value
its Future gives the value
invokeAll: true:slow true:fast true:medium
invokeAny: only one task, so its result
```

## Future States and Failures

**Rule: `get()` returns the result, or throws: `ExecutionException` if the task threw, with the task's exception as its cause; `TimeoutException` if a time limit passed; `CancellationException` if the task was cancelled.**

`Futures.java` takes one future down each path.

| The task | `get()` | `isDone()` | `isCancelled()` |
| --- | --- | --- | --- |
| is still running or waiting | blocks | `false` | `false` |
| returned a value | returns it | `true` | `false` |
| threw an exception | throws `ExecutionException`; `getCause()` is the original | `true` | `false` |
| was cancelled | throws `CancellationException`, which is unchecked | `true` | `true` |

`isDone()` means "finished in whatever way". A failed task is done, and so is a cancelled one.

The exception of the task does not appear where the task was submitted. It is kept in the future and thrown, wrapped, at `get()`:

```java
Future<String> failure = executor.submit(() -> {
    throw new IOException("printer offline");
});
try {
    failure.get();
} catch (ExecutionException problem) {
```

A task whose future nobody asks fails without a trace.

`get(50, TimeUnit.MILLISECONDS)` waits at most that long and then throws `TimeoutException`, a checked exception. The task is not affected; it runs on, and a later `get()` can still fetch its result.

`cancel(mayInterrupt)` tries to stop a task and returns whether it could:

| Task | `cancel` returns | Effect |
| --- | --- | --- |
| not started yet | `true` | It will never run. |
| running | `true` | With `cancel(true)` its thread is interrupted; with `cancel(false)` it runs to its end, and its result is discarded. |
| finished or already cancelled | `false` | None. |

```sh
javac --release 21 -Xlint:all -Werror Futures.java
java Futures
```

Expected output:

```text
packed true false SUCCESS
ExecutionException with cause IOException: printer offline true FAILED
TimeoutException; the task goes on: false RUNNING
released true
true true true CANCELLED false false
get() on a cancelled task: CancellationException
```

## Executor Types and Lifecycle

**Rule: the factory methods of `Executors` create executors with different threads behind them; every executor must be shut down, and after `shutdown()` it accepts no tasks but finishes those it has.**

| Factory method | Threads | Notes |
| --- | --- | --- |
| `newSingleThreadExecutor()` | one | Tasks run one after another, in the order of submission. |
| `newFixedThreadPool(n)` | exactly `n` | Further tasks wait in a queue. |
| `newCachedThreadPool()` | as many as needed | Idle threads are reused, then removed. |
| `newVirtualThreadPerTaskExecutor()` | a new virtual thread for each task | No pool. |
| `newScheduledThreadPool(n)`, `newSingleThreadScheduledExecutor()` | `n`, or one | For tasks with a delay or a period. |

The threads of a pool are not daemon threads. A program that never shuts its executor down does not end.

Ending an executor:

| Method | New tasks | Waiting tasks | Running tasks | Returns |
| --- | --- | --- | --- | --- |
| `shutdown()` | rejected | still run | run on | at once, `void` |
| `shutdownNow()` | rejected | removed and returned | interrupted | the list of tasks that never started |
| `awaitTermination(time, unit)` | | | | `true` if everything finished within the time |
| `close()` | rejected | still run | run on | when everything has finished |

A task that arrives after shutdown is refused with `RejectedExecutionException`.

`isShutdown()` is `true` as soon as `shutdown()` has been called. `isTerminated()` is `true` only when, after that, all tasks have finished. `shutdown()` does not wait; `awaitTermination` does.

Since Java 19 an `ExecutorService` is `AutoCloseable`, and `close()` is `shutdown()` followed by waiting. That makes try-with-resources the simple, correct form:

```java
try (ExecutorService pool = Executors.newFixedThreadPool(4);
        ExecutorService cached = Executors.newCachedThreadPool();
        ExecutorService virtual = Executors.newVirtualThreadPerTaskExecutor()) {
```

After the closing brace, every task of every one of them has run.

`ExecutorLifecycle.java` also shows `shutdownNow()` on an executor with one task running and two waiting: it returns the two, and the running one receives an interrupt.

```sh
javac --release 21 -Xlint:all -Werror ExecutorLifecycle.java
java ExecutorLifecycle
```

Expected output:

```text
false false
true true true 12345
a task after shutdown() is rejected
three executors closed, tasks finished: 60
2 true the running task was interrupted
```

## Scheduling

**Rule: a `ScheduledExecutorService` runs a task once after a delay with `schedule`, or again and again with `scheduleAtFixedRate` and `scheduleWithFixedDelay`.**

`Scheduling.java`:

```java
ScheduledFuture<String> later = scheduler.schedule(() -> "label printed", 60, TimeUnit.MILLISECONDS);
```

| Method | Runs |
| --- | --- |
| `schedule(task, delay, unit)` | once, after the delay; the task may be a `Runnable` or a `Callable` |
| `scheduleAtFixedRate(runnable, initialDelay, period, unit)` | repeatedly; each run is due one period after the start of the one before |
| `scheduleWithFixedDelay(runnable, initialDelay, delay, unit)` | repeatedly; each run is due one delay after the end of the one before |

The two repeating methods take a `Runnable` only. Their future never completes normally, since the task never ends by itself; it ends when you cancel it or shut the executor down. Calling `get()` on it blocks until then.

The difference between rate and delay shows when a run takes long. With a rate of 10 seconds and runs of 3 seconds, starts are 10 seconds apart. With a delay of 10 seconds, starts are 13 seconds apart.

If one run of a repeating task throws an exception, no further runs take place, and nothing is printed.

```sh
javac --release 21 -Xlint:all -Werror Scheduling.java
java Scheduling
```

Expected output:

```text
false label printed true
true true true
true
```

## synchronized

**Rule: a thread must hold the lock of an object to enter a `synchronized` block or method on it; only one thread can hold a given lock, and the others wait.**

`SynchronizedCounter.java` lets four threads add to one counter, 50,000 times each. The first counter has no protection:

```java
void increment() {
    count++;
}
```

Its final value is at most 200,000 and on most runs less. The file prints only that it is not more, because the exact number differs from run to run.

With the lock, every increment counts:

```java
synchronized void increment() {
    count++;
}

synchronized int count() {
    return count;
}
```

| Form | Lock used |
| --- | --- |
| `synchronized` instance method | the object itself, `this` |
| `static synchronized` method | the `Class` object of the class |
| `synchronized (object) { ... }` | the object in the parentheses |

What follows from "one lock per object":

- Two threads calling synchronized methods on the same object take turns. On two different objects they do not affect each other.
- An instance method and a static method use different locks and do not exclude each other.
- All code that touches the data must use the same lock. A getter without `synchronized` reads without protection.
- The lock is released when the block is left, also through an exception.
- The lock is reentrant: a thread that holds it can enter another block on the same object. In the file, `incrementTwice` holds the lock and calls `increment`, which takes it again.
- A thread that waits for such a lock is in the state `BLOCKED`.

The argument of a synchronized block must be an object that all the threads share. `synchronized (new Object())` locks an object that nobody else can ever see and protects nothing.

```sh
javac --release 21 -Xlint:all -Werror SynchronizedCounter.java
java SynchronizedCounter
```

Expected output:

```text
no protection: at most 200000, usually less: true
synchronized method: 200000
synchronized block: 200002
static synchronized method: 200000
true false
false
```

## Explicit Locks

**Rule: a `Lock` is taken with `lock()` and must be released with `unlock()`, in a `finally` block; unlike `synchronized` it also offers `tryLock()`, which does not wait.**

`Locks.java`:

```java
void add(int amount) {
    lock.lock();
    try {
        cents += amount;
    } finally {
        lock.unlock();
    }
}
```

The pattern is fixed: `lock()` before the `try`, `unlock()` in `finally`. Nothing releases a `Lock` for you. If an exception leaves the method between the two calls and there is no `finally`, the lock stays taken for ever, and every other thread that wants it waits for ever.

| Method | Does |
| --- | --- |
| `lock()` | waits until the lock is free and takes it |
| `tryLock()` | takes the lock if it is free and returns `true`; otherwise returns `false` at once |
| `tryLock(time, unit)` | waits at most that long; declares `InterruptedException` |
| `unlock()` | releases; throws `IllegalMonitorStateException` if the current thread does not hold the lock |
| `lockInterruptibly()` | like `lock()`, but an interrupt ends the waiting |

`ReentrantLock` is the usual implementation. Reentrant means that the holder may lock again, and must then unlock as often as it locked:

```java
lock.lock();
lock.lock();
System.out.println(lock.isLocked() + " " + lock.isHeldByCurrentThread() + " " + lock.getHoldCount());
```

The hold count is 2. Another thread's `tryLock()` returns `false`; the holder's own `tryLock()` returns `true` and raises the count to 3. After three `unlock()` calls the lock is free, and a fourth throws.

`new ReentrantLock(true)` is a fair lock, which serves waiting threads in order of arrival. A `ReentrantReadWriteLock` has two locks, `readLock()` for many readers at once and `writeLock()` for one writer alone.

Locks make new problems possible, and the exam asks for their names:

| Problem | What happens |
| --- | --- |
| deadlock | Thread 1 holds lock A and waits for B; thread 2 holds B and waits for A. Neither ever continues. Avoided by always taking locks in the same order. |
| livelock | Threads keep reacting to each other, for example by giving way again and again, and are busy without making progress. |
| starvation | A thread never gets its turn because others always come first. |

```sh
javac --release 21 -Xlint:all -Werror Locks.java
java Locks
```

Expected output:

```text
200000
true true 2
false false true 3
false 0
unlock() without holding the lock throws
```

## Volatile, Atomicity, and Visibility

**Rule: `volatile` guarantees that a read sees the latest write; it does not make a compound operation such as `count++` atomic. The atomic classes do both.**

Shared data has two separate problems. Visibility: without some guarantee, a thread may go on using an old value and never notice that another thread wrote a new one. Atomicity: an operation of several steps can be interleaved with another thread's steps.

`volatile` solves the first:

```java
static volatile boolean running = true;
```

```java
Thread worker = new Thread(() -> {
    while (running) {
        loops[0]++;
    }
});
worker.start();
running = false;
worker.join();
```

Because the field is `volatile`, the worker is certain to see `false` and stop. Without the modifier that is not guaranteed, and the loop might run for ever.

It does not solve the second. A `volatile int` that four threads increment loses updates like any other `int`. `Atomics.java` shows a volatile counter and an `AtomicInteger` side by side: the first is at most 200,000, the second exactly.

A write to a volatile field also publishes everything the thread wrote before it. A thread that reads the volatile field afterwards sees those earlier writes too.

The methods of `AtomicInteger`, starting from 10:

| Call | Returns | Value afterwards |
| --- | --- | --- |
| `get()` | 10 | 10 |
| `incrementAndGet()` | 11, the new value | 11 |
| `getAndIncrement()` | 11, the old value | 12 |
| `decrementAndGet()` | 11 | 11 |
| `addAndGet(5)` | 16 | 16 |
| `getAndAdd(5)` | 16 | 21 |
| `compareAndSet(21, 0)` | `true`: the value was 21 | 0 |
| `compareAndSet(21, 99)` | `false`: the value is not 21 | 0 |
| `updateAndGet(v -> v + 3)` | 3 | 3 |
| `getAndSet(1)` | 3 | 1 |

The name says the order: `incrementAndGet` increments and then gets, like `++i`; `getAndIncrement` gets and then increments, like `i++`. `AtomicLong`, `AtomicBoolean` and `AtomicReference<T>` work the same way.

An atomic variable makes one operation safe. Two operations in a row, "if the stock is at least 2, subtract 2" written as a `get()` and then an `addAndGet(-2)`, are again a compound that another thread can get in between. That needs `compareAndSet` in a loop, `updateAndGet`, or a lock.

| | Visibility | One read or write | Read, change, write | Several fields together |
| --- | --- | --- | --- | --- |
| plain field | no | | | |
| `volatile` | yes | yes | no | no |
| atomic class | yes | yes | yes | no |
| `synchronized`, `Lock` | yes | yes | yes | yes |

```sh
javac --release 21 -Xlint:all -Werror Atomics.java
java Atomics
```

Expected output:

```text
the worker saw the volatile flag and stopped
volatile int with ++: at most 200000: true; AtomicInteger: 200000
10 11 11 12 11 16 16 21
true 0 false 0 3 12 12 1
5000000001 true false true PACKED
```

## Concurrent Collections

**Rule: `ArrayList`, `HashMap` and the other ordinary collections may not be changed by several threads at once; `java.util.concurrent` has collections that may.**

| Collection | Use | Notes |
| --- | --- | --- |
| `ConcurrentHashMap` | a map for many threads | `merge`, `compute` and `putIfAbsent` are atomic. No `null` keys or values. |
| `CopyOnWriteArrayList`, `CopyOnWriteArraySet` | many readers, few writers | Every change copies the array. An iteration works on the array as it was when the iteration began. |
| `ConcurrentLinkedQueue`, `ConcurrentLinkedDeque` | queues that never block | |
| `ConcurrentSkipListMap`, `ConcurrentSkipListSet` | sorted, for many threads | |
| `ArrayBlockingQueue`, `LinkedBlockingQueue` | handing work from thread to thread | `put` waits while the queue is full, `take` while it is empty. |
| `Collections.synchronizedList(list)`, `synchronizedMap(map)` | a wrapper that locks every method | Iterating still needs a `synchronized` block around the loop. |

`ConcurrentCollections.java` lets four threads run a thousand tasks that each count in a map, add to a list and add to a queue. The counts come out exact:

```java
packed.merge(number % 2 == 0 ? "KB-21" : "MS-10", 1, Integer::sum);
```

`merge` is one atomic operation. Writing it as `packed.put(key, packed.get(key) + 1)` would be two calls with a gap between them, and updates would be lost even in a `ConcurrentHashMap`.

A `CopyOnWriteArrayList` can be changed while it is being iterated, which an `ArrayList` answers with `ConcurrentModificationException`:

```java
for (String step : steps) {
    steps.add(step + " again");
    seen++;
}
```

The loop sees the two original elements and ends; the list has four afterwards. Its iterator does not support `remove`.

A `BlockingQueue` has four ways for each operation:

| | Throws | Special value | Waits | Waits up to a limit |
| --- | --- | --- | --- | --- |
| insert | `add(e)` | `offer(e)`: `false` | `put(e)` | `offer(e, time, unit)` |
| remove | `remove()` | `poll()`: `null` | `take()` | `poll(time, unit)` |

Two helpers for making threads wait for each other appear in the examples. A `CountDownLatch` is created with a number; `await()` waits until `countDown()` has been called that often. It cannot be reset. A `CyclicBarrier` is created for a number of threads; each calls `await()`, and all are released together when the last one has arrived.

The parallel streams of Unit 30 are another way to process a collection on several threads, with the rules stated there.

```sh
javac --release 21 -Xlint:all -Werror ConcurrentCollections.java
java ConcurrentCollections
```

Expected output:

```text
500 500 1000 1000
ConcurrentHashMap accepts neither null keys nor null values
2 [pick, pack, pick again, pack again]
true true false false 0
A B null null
from the producer
three workers are at the barrier
0
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a task after `shutdown()`.**

```java
executor.execute(() -> System.out.println("first"));
executor.shutdown();
executor.execute(() -> System.out.println("second"));
```

Prints `first`, then throws `RejectedExecutionException`. Fix: submit everything first; a try-with-resources statement does the shutdown at the right place.

**Trap 2: catching the task's own exception at `get()`.**

```java
Future<Integer> quantity = executor.submit(() -> Integer.parseInt("two"));
try {
    System.out.println(quantity.get());
} catch (NumberFormatException problem) {
```

The handler does not fit. `get()` throws `ExecutionException`, with the `NumberFormatException` as its cause. Fix: catch `ExecutionException` and ask `getCause()`.

**Trap 3: a failing task whose future nobody reads.**

```java
executor.submit(() -> {
    throw new IllegalStateException("label printer is offline");
});
```

```java
System.out.println("all labels printed");
```

Prints `all labels printed`. The exception sits in a future that was thrown away. Fix: keep the future and call `get()`.

**Trap 4: `unlock()` once too often.**

```java
if (lock.tryLock()) {
    System.out.println("locked");
    lock.unlock();
}
lock.unlock();
```

Prints `locked`, then throws `IllegalMonitorStateException`. Fix: one `unlock()` for each successful lock, in `finally`.

**Trap 5: `unlock()` outside `finally`.**

```java
LOCK.lock();
if (quantity <= 0) {
    throw new IllegalArgumentException("quantity must be positive");
}
LOCK.unlock();
```

The exception skips the `unlock()`. The thread ends, the lock stays taken, and the next thread's `tryLock()` returns `false`; with `lock()` it would wait for ever. Fix: `try` and `finally`.

**Trap 6: `null` in a `ConcurrentHashMap`.**

```java
zones.put("MS-10", null);
```

Throws `NullPointerException`. Fix: a value that stands for "none", or no entry.

**Trap 7: expecting a loop over a `CopyOnWriteArrayList` to see what it adds.**

```java
for (String order : orders) {
    if (order.equals("O-1")) {
        orders.add("O-4");
    }
    handled++;
}
```

Prints `3 of 4`: the loop walks the three elements that were there when it started. Fix: a queue, taken from until it is empty.

**Trap 8: a result from a `Runnable`.**

```java
Future<?> result = executor.submit(() -> {
    total[0] = 6 * 7;
});
System.out.println(result.get());
```

Prints `null`: the block returns nothing, so it is a `Runnable`. Fix: a lambda that returns the value, `() -> 6 * 7`, with a `Future<Integer>`.

**Trap 9: an exception in a repeating task.**

```java
var task = scheduler.scheduleAtFixedRate(() -> {
    runs.incrementAndGet();
    throw new IllegalStateException("scanner jammed");
}, 0, 10, TimeUnit.MILLISECONDS);
```

After 200 milliseconds the task has run once, and its future is done: the first exception ended the series, silently. Fix: catch exceptions inside the task.

## Worked Trace

Three requests arrive: `O-701` wants 2 of `KB-21`, `O-702` wants 1 of `HD-5`, `O-703` wants 1 of `KB-21`. The stock is 3 and 2. Each unit of `KB-21` costs 1,400 cents and `HD-5` costs 1,800.

```java
try (var executor = Executors.newFixedThreadPool(3)) {
    futures = executor.invokeAll(coordinator.tasksFor(requests));
}
```

The three tasks run at the same time on three threads. Each calls `fulfill`, which touches three pieces of shared state, each protected in a different way:

| State | Class | Protection |
| --- | --- | --- |
| the stock per product | `InventoryLedger`, a `HashMap` | `synchronized` methods: checking the stock and reducing it happen under one lock, so two orders can never both take the last unit. |
| the revenue | `RevenueLedger`, an `int` | a `ReentrantLock`, released in `finally`. |
| the number of completed lines per product | a `ConcurrentHashMap` | `merge`, which is atomic. |
| the flag `accepting` | a `volatile boolean` | Written once and read elsewhere; visibility is all it needs. |

| Line of output | Why |
| --- | --- |
| `Results: [... O-701 ... O-702 ... O-703 ...]`, all `reserved=true` | `invokeAll` returns the futures in the order of the requests. All three fit: `KB-21` has 3 units for requests of 2 and 1. |
| `State: KB-21=0 HD-5=1 revenue=6000 accepting=false` | 3 - 2 - 1, and 2 - 1. Revenue: 2 × 1,400 + 1,800 + 1,400. The result is the same whichever task ran first, because the two `KB-21` requests together need exactly what is there. |
| `Completed: KB-21=2 HD-5=1` | Two order lines for `KB-21`, one for `HD-5`. |
| `Timed out: true` | A task waits for a latch that nobody releases yet; `get(20, MILLISECONDS)` gives up with `TimeoutException`. |
| `Cancelled: done=true cancelled=true` | `cancel(true)` interrupts the waiting task. A cancelled task counts as done. |
| `Scheduled: cancelled=true` | A task is scheduled at a rate of one day, runs once at once, and is cancelled. Without the cancel, closing the scheduler would also end it. |

The application collects the results in a method that catches both exceptions of `get()`: for `InterruptedException` it restores the interrupt flag, as Unit 36 advised, and for `ExecutionException` it takes the cause out.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q01 {
    public static void main(String[] args) throws Exception {
        StringBuilder log = new StringBuilder();
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> log.append("a"));
            Future<?> second = executor.submit(() -> log.append("b"));
            Future<String> third = executor.submit(() -> "c");
            Future<String> fourth = executor.submit(() -> log.append("d"), "e");
            System.out.println(third.get() + fourth.get() + " " + log + " " + (second.get() instanceof StringBuilder));
        }
    }
}
```

- [ ] A. `ce abd true`
- [ ] B. `ce abd false`
- [ ] C. `ce ab true`
- [ ] D. `cnull abd false`
- [ ] E. The order of the letters in the log cannot be predicted.

<details><summary>Show answer</summary>

A. A single-thread executor runs tasks in the order of submission, so the log is built as `a`, `b`, `d`, and both `get()` calls have returned before it is printed. `third` gives `c`. `fourth` is a `Runnable` with a fixed result, `e`. The lambda of `second` is `() -> log.append("b")`, an expression with a value, so the compiler takes it for a `Callable`, and `get()` returns the `StringBuilder`. B takes it for a `Runnable`, whose `get()` would give `null`. C prints before the fourth task has run, which `fourth.get()` rules out. D returns `null` for the fixed result. E would be right for a pool with several threads.

[Read more](#tasks-submission-and-results)
</details>

<br>

2. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q02 {
    static Callable<String> task(String name, int millis) {
        return () -> {
            Thread.sleep(millis);
            return name;
        };
    }

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            List<Future<String>> futures = executor.invokeAll(List.of(task("x", 90), task("y", 10), task("z", 50)));
            StringBuilder result = new StringBuilder();
            int done = 0;
            for (Future<String> future : futures) {
                if (future.isDone()) {
                    done++;
                }
                result.append(future.get());
            }
            System.out.println(result + " " + done);
        }
    }
}
```

- [ ] A. `xyz 3`
- [ ] B. `yzx 3`
- [ ] C. `xyz 0`
- [ ] D. `yzx 1`
- [ ] E. `xyz 1`

<details><summary>Show answer</summary>

A. `invokeAll` returns when all tasks have finished, so all three futures are done, and the list is in the order of the tasks given, whatever their running times. B orders by time of finishing. C and E think the futures are returned before the tasks end. D does both.

[Read more](#tasks-submission-and-results)
</details>

<br>

3. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q03 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<String> future = executor.submit(() -> {
                if (true) {
                    throw new IOException("disk");
                }
                return "saved";
            });
            try {
                System.out.println(future.get());
            } catch (ExecutionException problem) {
                Throwable cause = problem.getCause();
                System.out.println(cause.getClass().getSimpleName() + " " + cause.getMessage() + " "
                        + future.isDone() + " " + future.isCancelled() + " " + (problem instanceof Exception));
            }
        }
    }
}
```

- [ ] A. `IOException disk true false true`
- [ ] B. `ExecutionException disk true false true`
- [ ] C. `IOException disk false false true`
- [ ] D. `IOException disk true true true`
- [ ] E. It does not compile, because a lambda cannot throw `IOException`.

<details><summary>Show answer</summary>

A. The task throws, and `get()` wraps that in an `ExecutionException` whose cause is the `IOException`. A failed task is done and not cancelled. `ExecutionException` is an `Exception`, a checked one. B prints the wrapper's class where the code asks the cause. C thinks a failed task is not done. D thinks failing is cancelling. E is wrong: the lambda returns a value on its other path, so it is a `Callable`, and `call()` may throw checked exceptions.

[Read more](#future-states-and-failures)
</details>

<br>

4. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Q04 {
    public static void main(String[] args) throws Exception {
        AtomicInteger ran = new AtomicInteger();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        for (int task = 0; task < 4; task++) {
            executor.execute(() -> {
                try {
                    Thread.sleep(20);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
                ran.incrementAndGet();
            });
        }
        executor.shutdown();
        String rejected = "accepted";
        try {
            executor.execute(ran::incrementAndGet);
        } catch (RejectedExecutionException problem) {
            rejected = "rejected";
        }
        boolean finished = executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println(rejected + " " + finished + " " + ran.get() + " " + executor.isShutdown() + " "
                + executor.isTerminated());
    }
}
```

- [ ] A. `rejected true 4 true true`
- [ ] B. `accepted true 5 true true`
- [ ] C. `rejected true 1 true true`
- [ ] D. `rejected false 0 true false`
- [ ] E. `rejected true 4 false true`

<details><summary>Show answer</summary>

A. `shutdown()` stops new tasks, so the fifth is rejected. The four that were submitted before still run, the waiting ones included. `awaitTermination` returns `true` once they have finished, and then the executor is both shut down and terminated. B accepts the late task. C drops the waiting tasks, which is what `shutdownNow()` does. D stops everything at once. E gets `isShutdown()` wrong.

[Read more](#executor-types-and-lifecycle)
</details>

<br>

5. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Q05 {
    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        StringBuilder log = new StringBuilder();
        executor.execute(() -> {
            started.countDown();
            try {
                Thread.sleep(60_000);
                log.append("slept ");
            } catch (InterruptedException interrupted) {
                log.append("interrupted ");
            }
        });
        for (int task = 0; task < 3; task++) {
            executor.execute(() -> log.append("queued "));
        }
        started.await();
        List<Runnable> waiting = executor.shutdownNow();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println(log + "" + waiting.size() + " " + executor.isTerminated());
    }
}
```

- [ ] A. `interrupted 3 true`
- [ ] B. `interrupted queued queued queued 0 true`
- [ ] C. `slept queued queued queued 0 true`
- [ ] D. `interrupted 4 true`
- [ ] E. `3 true`

<details><summary>Show answer</summary>

A. The first task is running, since the latch says it has started, and the other three wait behind it on the single thread. `shutdownNow()` interrupts the running task, which lands in its handler, and returns the three that never started. B runs the waiting tasks. C lets the running task sleep on. D counts the running task among the returned ones. E forgets that the running task is interrupted and writes to the log.

[Read more](#executor-types-and-lifecycle)
</details>

<br>

6. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q06 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            CountDownLatch release = new CountDownLatch(1);
            Future<String> first = executor.submit(() -> {
                release.await();
                return "first";
            });
            Future<String> second = executor.submit(() -> "second");
            boolean cancelled = second.cancel(false);
            release.countDown();
            String result;
            try {
                result = second.get();
            } catch (CancellationException problem) {
                result = "no result";
            }
            System.out.println(first.get() + " " + cancelled + " " + second.isCancelled() + " " + second.isDone()
                    + " " + result + " " + first.cancel(true));
        }
    }
}
```

- [ ] A. `first true true true no result false`
- [ ] B. `first false false true second false`
- [ ] C. `first true true false no result false`
- [ ] D. `first true true true no result true`
- [ ] E. `first true true true null false`

<details><summary>Show answer</summary>

A. The one thread is busy with the first task, so the second has not started and can be cancelled: `cancel` returns `true`. A cancelled future is cancelled and done, and its `get()` throws `CancellationException`. The first task finishes normally; cancelling a finished task returns `false`. B thinks a waiting task cannot be cancelled. C says a cancelled task is not done. D cancels a finished task. E returns `null` where an exception is thrown.

[Read more](#future-states-and-failures)
</details>

<br>

7. Choose three. Which lines do not compile? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.ReentrantLock;

public class Q07 {
    static int read(Future<Integer> future) {
        return future.get();
    }

    static void pause(CountDownLatch latch) {
        latch.await();
    }

    public static void main(String[] args) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(1);
        ReentrantLock lock = new ReentrantLock();
        executor.submit(() -> {
            Thread.sleep(1);
            return 1;
        });
        executor.execute(() -> Thread.sleep(1));
        lock.lock();
        lock.unlock();
        queue.offer("x");
        executor.shutdown();
    }
}
```

- [ ] A. `return future.get();`
- [ ] B. `latch.await();`
- [ ] C. `Thread.sleep(1);` in the lambda passed to `submit`
- [ ] D. `executor.execute(() -> Thread.sleep(1));`
- [ ] E. `lock.lock();`
- [ ] F. `queue.offer("x");`

<details><summary>Show answer</summary>

A, B and D. `get()` declares `InterruptedException` and `ExecutionException`, and `await()` declares `InterruptedException`; their methods declare nothing. The lambda given to `execute` is a `Runnable`, which may not throw a checked exception. C compiles: that lambda returns a value, so it is a `Callable`. E and F declare no checked exception.

[Read more](#tasks-submission-and-results)
</details>

<br>

8. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.atomic.AtomicInteger;

public class Q08 {
    public static void main(String[] args) throws Exception {
        AtomicInteger stock = new AtomicInteger(5);
        int a = stock.getAndIncrement();
        int b = stock.incrementAndGet();
        int c = stock.addAndGet(-3);
        boolean d = stock.compareAndSet(5, 50);
        boolean e = stock.compareAndSet(4, 40);
        int f = stock.updateAndGet(value -> value / 2);
        int g = stock.getAndSet(0);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e + " " + f + " " + g + " " + stock.get());
    }
}
```

- [ ] A. `5 7 4 false true 20 20 0`
- [ ] B. `6 7 4 false true 20 20 0`
- [ ] C. `5 7 4 true false 25 25 0`
- [ ] D. `5 6 3 false false 1 1 0`
- [ ] E. `5 7 4 false true 20 0 0`

<details><summary>Show answer</summary>

A. `getAndIncrement` returns the old value 5 and leaves 6. `incrementAndGet` gives 7. `addAndGet(-3)` gives 4. The value is not 5, so the first `compareAndSet` fails; it is 4, so the second succeeds and sets 40. Half of 40 is 20. `getAndSet(0)` returns the old 20. B returns the new value from `getAndIncrement`. C lets the first comparison succeed. D loses an increment. E returns the new value from `getAndSet`.

[Read more](#volatile-atomicity-and-visibility)
</details>

<br>

9. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class Q09 {
    static int plain;
    static final AtomicInteger atomic = new AtomicInteger();
    static final ReentrantLock lock = new ReentrantLock();

    static synchronized void add() {
        plain++;
    }

    public static void main(String[] args) throws Exception {
        Thread[] threads = new Thread[3];
        for (int number = 0; number < threads.length; number++) {
            threads[number] = new Thread(() -> {
                for (int step = 0; step < 10_000; step++) {
                    add();
                    atomic.addAndGet(2);
                }
            });
            threads[number].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        lock.lock();
        boolean again = lock.tryLock();
        int holds = lock.getHoldCount();
        lock.unlock();
        System.out.println(plain + " " + atomic.get() + " " + again + " " + holds + " " + lock.isLocked() + " "
                + lock.isHeldByCurrentThread());
    }
}
```

- [ ] A. `30000 60000 true 2 true true`
- [ ] B. A first number below 30000 that differs from run to run
- [ ] C. `30000 60000 false 1 false false`
- [ ] D. `30000 30000 true 2 true true`
- [ ] E. `30000 60000 true 2 false false`

<details><summary>Show answer</summary>

A. `add` is static and synchronized, so all three threads use one lock and no increment is lost: 30,000. The atomic counter adds 2 each time. The lock is reentrant: `tryLock()` by the thread that already holds it succeeds, and the hold count is 2. One `unlock()` leaves it held once. B would be right without `synchronized`. C denies reentrancy. D adds 1. E thinks one `unlock()` releases a lock held twice.

[Read more](#explicit-locks)
</details>

<br>

10. What does this code print? (Objective: Managing Concurrent Code Execution)

```java
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Q10 {
    public static void main(String[] args) throws Exception {
        List<Integer> numbers = new CopyOnWriteArrayList<>(List.of(1, 2, 3));
        int sum = 0;
        for (int number : numbers) {
            numbers.add(number * 10);
            sum += number;
        }
        Map<String, Integer> counts = new ConcurrentHashMap<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            for (int task = 0; task < 300; task++) {
                int number = task;
                executor.execute(() -> counts.merge(number % 3 == 0 ? "three" : "other", 1, Integer::sum));
            }
        }
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(1);
        System.out.println(sum + " " + numbers.size() + " " + counts.get("three") + " " + counts.get("other") + " "
                + queue.offer("a") + queue.offer("b") + " " + queue.poll() + queue.poll());
    }
}
```

- [ ] A. `6 6 100 200 truefalse anull`
- [ ] B. A `ConcurrentModificationException`
- [ ] C. `666 6 100 200 truefalse anull`
- [ ] D. `6 6 100 200 truetrue ab`
- [ ] E. `6 6` and then two counts that differ from run to run

<details><summary>Show answer</summary>

A. The loop over the `CopyOnWriteArrayList` sees the three original numbers, 1 + 2 + 3, although it adds three more. Of 300 numbers, 100 are divisible by 3; `merge` on a `ConcurrentHashMap` loses nothing. A queue with room for one accepts `a` and refuses `b`; the second `poll()` finds it empty. B is what an `ArrayList` would do. C lets the loop run over the added elements. D ignores the capacity. E would be right for a `HashMap`.

[Read more](#concurrent-collections)
</details>

## Practice Lab

Write `PickingStation.java` in a folder of your own: one class with a `main` method, a nested record and two nested classes.

1. The record `Pick` has an order id, a product code and a quantity.
2. The class `Shelf` holds the stock in a map, starting with 500 of `KB-21` and 300 of `MS-10`. `take(sku, quantity)` returns `false` if there is not enough and otherwise reduces the stock and returns `true`. `snapshot()` returns a sorted copy of the map. Protect both with `synchronized`, and say why the check and the reduction must be under one lock.
3. The class `Revenue` holds a number of cents. `add(amount)` and `cents()` are protected with a `ReentrantLock` in the fixed pattern.
4. In `main`, create a shelf, a revenue, an `AtomicInteger` for refused picks, and a `ConcurrentHashMap` that counts accepted picks per product code.
5. Build 1,000 tasks as `Callable<Boolean>`. Task number `n` picks one unit, of `KB-21` if `n` is even and of `MS-10` otherwise. If the shelf refuses, the task raises the refused counter and returns `false`. Otherwise it adds 1,400 or 900 cents to the revenue, counts the pick in the map with `merge`, and returns `true`.
6. Run all tasks with `invokeAll` on a fixed pool of 8 threads, inside a try-with-resources statement. Go through the futures and count the `true` results; handle `ExecutionException`.
7. Before you run it, work out: how many picks are accepted, how many refused, what the stock is, and what the revenue is. Can these numbers differ from run to run?
8. Print the accepted count, the refused count, the snapshot of the shelf, the map of picks as a sorted map, and the revenue.
9. Submit one more task to an executor with a virtual thread per task. It returns a text with the number of units that left the shelf. Print the text and whether its future is done.
10. Run the program several times; the two lines must never change. Then remove `synchronized` from `take` and run it again several times. Describe what you see and why the numbers no longer add up.

Try it before you open the model solution in [`solution/PickingStation.java`](solution/PickingStation.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 38](../38-modules-and-packages/unit-38.md) leaves the running program and turns to how a large program is divided into modules.
