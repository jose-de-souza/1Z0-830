[Index](../README.md)

# Threads and Virtual Threads

## Goal

Reason precisely about thread creation, lifecycle, ordering, visibility, interruption, blocking coordination, virtual-thread scalability, and fork/join decomposition, then combine those ideas in a deterministic shipment workflow.

## Vocabulary and Purpose

A **thread** is an independently scheduled path of execution within a process. Threads in one JVM share heap objects but have separate call stacks and program counters. Sharing makes communication inexpensive; it also means that unsynchronized reads and writes can race.

A **platform thread** is implemented as a thin wrapper around an operating-system thread. Platform threads are suitable for many workloads, but each one carries meaningful operating-system and memory cost.

A **virtual thread** is a lightweight `Thread` scheduled by the Java runtime rather than permanently tied to one operating-system thread. Java 21 makes virtual threads a permanent feature. They let thread-per-task code scale to large numbers of tasks that spend much of their time blocked.

A **carrier thread** is a platform thread on which a virtual thread runs for a period. A virtual thread can unmount while blocked and later resume on the same or another carrier. Application correctness must never depend on carrier identity.

A **task** is work to execute. A task is not itself a thread. The same `Runnable` can be called directly, run by a new platform thread, run by a virtual thread, or submitted to an executor.

A **happens-before** relationship is a Java Memory Model guarantee. If action A happens-before action B, effects visible at A are guaranteed to be visible at B. This is stronger and more useful than saying one action probably happened earlier in wall-clock time.

**Interruption** is a cooperative signal represented by a thread's interrupted status. It asks code to stop waiting or change course; it does not forcibly terminate the target.

**Fork/join** is a work-stealing framework for recursively decomposable CPU work. It solves a different scaling problem from virtual threads: virtual threads preserve simple blocking code at high concurrency, while fork/join divides computation across processors.

The runnable feature has three intentionally different concurrency stories:

| Story | Mechanism | Question answered |
| --- | --- | --- |
| Lifecycle probe | One platform thread, latch, queue, interrupt, and join | What state is the thread in, and when are its writes visible? |
| Shipment routing | One virtual thread per independent request | How can blocking-style task code scale without pooling scarce threads? |
| Cost aggregation | `RecursiveTask` in a `ForkJoinPool` | How should finite CPU work split, execute, and combine? |

Do not collapse these into one rule such as "virtual threads are faster." Each mechanism has a workload and correctness contract.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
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

The output does not assert which worker ran first. Every printed line follows explicit coordination or collection-order guarantees.

Inspect the public surface:

```sh
javap -public ShipmentRequest ShipmentResult ThreadLifecycleProbe VirtualShipmentService ShippingCostTask ShippingConcurrencyApplication
```

Remove generated `.class` files before recompiling from a clean state.

## Minimal Runnable Example

The smallest useful thread example separates task definition from thread start:

```java
Runnable task = () -> System.out.println("route calculated");
Thread worker = new Thread(task);
worker.start();
worker.join();
System.out.println("complete");
```

`start()` asks the JVM to schedule a new path of execution. `join()` makes the current thread wait until `worker` terminates. Therefore `route calculated` must print before `complete`.

Replace `worker.start()` with `worker.run()` and no new thread is created. The main thread invokes an ordinary method, prints `route calculated`, then calls `join()` on a thread that was never started. Because that thread is not alive, `join()` returns. Similar output does not imply similar concurrency.

## Reading the Example

Read the source in four passes.

1. Read `ShipmentRequest` and `ShipmentResult`. Immutable records cross thread boundaries without exposing mutable setters.
2. Read `ThreadLifecycleProbe`. A latch announces that the worker started, a blocking queue places it in `WAITING`, interruption exits the wait, and an atomic flag records restoration of interrupted status.
3. Read `VirtualShipmentService`. Each request becomes a callable run by a virtual-thread-per-task executor. A `ThreadLocal` is set and always removed in `finally`.
4. Read `ShippingCostTask`. A half-open index range either computes directly or splits into left and right subtasks.
5. Finish at `ShippingConcurrencyApplication`. It owns thread and pool lifecycles and prints only after coordination establishes stable facts.

The example does not use `sleep` to guess when another thread reaches a state. It uses a latch for a logical event, checks the state needed for the demonstration, interrupts, and joins.

## Step-by-Step Execution Trace

### Lifecycle Phase

1. `newWorker()` creates an unstarted platform thread named `shipment-probe`.
2. Its state is `NEW`; its task has not executed.
3. `start()` creates the start synchronization edge and makes the worker eligible to run.
4. The worker decrements `started`, releasing the application's `awaitStarted()` call.
5. The worker calls `commands.take()` on an empty blocking queue.
6. Because no element is available, `take()` waits and the thread enters `WAITING`.
7. The application observes `WAITING` and calls `interrupt()`.
8. `take()` responds by throwing `InterruptedException` and clearing the interrupted status.
9. The catch block restores the status with `Thread.currentThread().interrupt()` and records `true` in the atomic flag.
10. The worker returns from its task and reaches `TERMINATED`.
11. `join()` returns. Every worker action before termination now happens-before the main thread's actions after the join.
12. The main thread safely reports `TERMINATED`, the restored flag, and the still-empty queue.

### Virtual Routing Phase

1. Three immutable shipment requests enter `routeAll`.
2. `newVirtualThreadPerTaskExecutor()` creates an executor that starts a new virtual thread for each submitted task.
3. Mapping requests creates three callables; mapping alone does not run them.
4. `invokeAll` submits all three and waits for completion.
5. Each task sets its own virtual thread's `CURRENT_ORDER` value.
6. Each task computes a route independently and checks `Thread.currentThread().isVirtual()`.
7. Each task removes its thread-local value in `finally`.
8. `invokeAll` returns futures in input order, even if task completion order differed.
9. The service calls `get()` on completed futures and creates an immutable result list.
10. Closing the executor waits for owned tasks and ends its lifecycle.

### Fork/Join Phase

1. A `ForkJoinPool` with parallelism two receives one root `ShippingCostTask` for indexes `[0, 6)`.
2. The range is larger than the threshold, so it splits at index three.
3. The left task is forked, making it available to a worker.
4. The current worker computes the right task directly, avoiding needless forking of both branches.
5. Each branch recursively splits until a range contains at most two costs.
6. Leaf tasks sum their ranges sequentially.
7. `join()` combines the left result with the already computed right result.
8. Integer addition is associative for these non-overflowing values, so the decomposition yields `5700` regardless of scheduling.
9. `pool.invoke` returns only after the root completes.
10. Try-with-resources closes the pool.

## Progressive Code Lab

The snippets in this section deliberately increase in complexity. Do not skip to the final form. Each step introduces one new problem and one matching guarantee.

### Level 1: A Task Is Just Behavior

```java
Runnable route = () -> System.out.println("routing O-801");
route.run();
```

This is sequential. `run()` is an ordinary interface method invoked by the current thread. There is no scheduling boundary, lifecycle, or cross-thread visibility question.

### Level 2: Start One Independent Thread

```java
Runnable route = () -> System.out.println("routing O-801");
Thread worker = Thread.ofPlatform()
        .name("route-O-801")
        .unstarted(route);

System.out.println(worker.getState()); // NEW
worker.start();
```

The builder chooses a platform thread, assigns a diagnostic name, and creates it without starting. After `start`, main and worker may interleave. Code immediately after `start` cannot assume the task finished.

Calling `start()` twice on the same `Thread` throws `IllegalThreadStateException`. A terminated thread cannot be restarted; create a new thread for another execution.

### Level 3: Join and Publish a Result

```java
final class RouteBox {
    String route;
}

RouteBox box = new RouteBox();
Thread worker = Thread.ofPlatform().start(() -> box.route = "ATLANTIC");
worker.join();
System.out.println(box.route);
```

This adds shared mutable state. The code is correct because successful return from `join` establishes a happens-before edge from all actions in the terminated worker. The main thread must observe `ATLANTIC`.

Without `join` or another synchronization edge, reading `box.route` is a data race. The problem is not merely that main might run first. The memory model also does not guarantee visibility of an unsynchronized worker write.

### Level 4: Coordinate a Known Waiting State

```java
BlockingQueue<String> commands = new ArrayBlockingQueue<>(1);
CountDownLatch started = new CountDownLatch(1);

Thread worker = Thread.ofPlatform().start(() -> {
    started.countDown();
    try {
        commands.take();
    } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();
    }
});

started.await();
while (worker.getState() != Thread.State.WAITING) {
    Thread.onSpinWait();
}
```

The latch means the task entered its body. It does not prove the later `take()` is already waiting, so the example separately observes `WAITING` for demonstration purposes.

State observation is normally diagnostic, not an application coordination protocol. Production logic should coordinate with queue operations, futures, latches, barriers, locks, or messages instead of making decisions from a sampled `Thread.State`.

### Level 5: Interrupt Cooperatively and Join

```java
worker.interrupt();
worker.join();
System.out.println(worker.getState()); // TERMINATED
```

The blocked `take` reacts to interruption. Throwing `InterruptedException` clears the status, so code that cannot propagate the checked exception restores it:

```java
catch (InterruptedException exception) {
    Thread.currentThread().interrupt();
    return;
}
```

Restoring and then continuing an indefinite blocking loop often defeats cancellation. Restore the status and leave, or propagate the exception so a caller chooses policy.

### Level 6: Replace One Platform Thread with One Virtual Thread

```java
Thread worker = Thread.ofVirtual()
        .name("route-O-801")
        .start(() -> {
            String route = blockingRouteLookup("Lisbon");
            System.out.println(route);
        });
worker.join();
```

The task remains ordinary blocking-style Java. The scalability change is in thread implementation, not in callback structure. A virtual thread can unmount from its carrier during supported blocking operations, freeing that carrier to run another virtual thread.

One virtual thread is not automatically faster than one platform thread. The benefit appears when many independent tasks spend substantial time waiting and the application is otherwise constrained by platform-thread count.

### Level 7: Own Many Virtual Threads Through an Executor

```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    List<Callable<ShipmentResult>> tasks = requests.stream()
            .<Callable<ShipmentResult>>map(request ->
                    () -> route(request))
            .toList();

    List<Future<ShipmentResult>> futures = executor.invokeAll(tasks);
    List<ShipmentResult> results = futures.stream()
            .map(this::completedResult)
            .toList();
}
```

This creates one virtual thread per task; it is not a pool of reusable virtual threads. The executor supplies ownership, submission, futures, bulk waiting, and closing semantics.

Do not place a small fixed thread pool in front of virtual threads merely to limit concurrency. That recreates thread scarcity. Limit the actual scarce resource with a semaphore, connection pool, rate limiter, or bounded service.

### Level 8: Isolate Per-Task Context

```java
private static final ThreadLocal<String> CURRENT_ORDER = new ThreadLocal<>();

private ShipmentResult route(ShipmentRequest request) {
    CURRENT_ORDER.set(request.orderId());
    try {
        return new ShipmentResult(
                CURRENT_ORDER.get(),
                blockingRouteLookup(request.destination()),
                Thread.currentThread().isVirtual());
    } finally {
        CURRENT_ORDER.remove();
    }
}
```

A thread-local value belongs to the current thread and avoids sharing one mutable context object across tasks. Removal in `finally` is essential when platform threads can be reused. It also avoids retaining unnecessary values for the lifetime of a virtual thread.

Do not respond to millions of virtual threads by placing large caches in `ThreadLocal`. Per-thread allocation that was tolerable for a small pool can become enormous at thread-per-task scale. Prefer explicit immutable parameters where practical.

### Level 9: Bound the Scarce Downstream Resource

```java
Semaphore carrierAccounts = new Semaphore(20);

ShipmentResult route(ShipmentRequest request) throws InterruptedException {
    carrierAccounts.acquire();
    try {
        return callCarrierApi(request);
    } finally {
        carrierAccounts.release();
    }
}
```

The virtual-thread executor may run one task per request, while the semaphore limits only calls to a carrier API that supports 20 concurrent requests. This preserves simple thread-per-task code and models the real bottleneck.

Release a permit only after successful acquisition. If acquisition is interrupted, this invocation owns no permit.

### Level 10: Split Independent CPU Work

```java
final class CostTask extends RecursiveTask<Integer> {
    private final List<Integer> costs;
    private final int start;
    private final int end;

    @Override
    protected Integer compute() {
        if (end - start <= 2) {
            return sequentialTotal(costs, start, end);
        }

        int middle = (start + end) / 2;
        CostTask left = new CostTask(costs, start, middle);
        CostTask right = new CostTask(costs, middle, end);
        left.fork();
        int rightTotal = right.compute();
        return left.join() + rightTotal;
    }
}
```

Fork/join does not replace the virtual routing stage. Routing is blocking-style request work; cost aggregation is decomposable CPU work. The complex design uses each tool only where its scheduling model fits.

### Level 11: The Combined Architecture

```java
public static void main(String[] args) throws InterruptedException {
    demonstrateLifecycle();

    var service = new VirtualShipmentService();
    List<ShipmentResult> routes = service.routeAll(requests);
    System.out.println("Routes: " + routes);

    try (var pool = new ForkJoinPool(2)) {
        int total = pool.invoke(new ShippingCostTask(costs));
        System.out.println("Shipping cost: " + total);
    }
}
```

The final architecture has distinct ownership boundaries:

1. The application owns the manually created probe thread and joins it.
2. The routing service owns and closes its virtual-thread executor.
3. The application owns and closes its finite fork/join pool.
4. Immutable values cross boundaries.
5. Every printed result follows a completion boundary.

Complexity increased because each level solved a newly introduced problem. No synchronization mechanism was added merely for decoration.

## Thread Construction and Identity

Classic constructors remain legal:

```java
Thread worker = new Thread(task, "route-O-801");
```

Java 21 builders make intent clearer:

```java
Thread platform = Thread.ofPlatform().name("platform-route").unstarted(task);
Thread virtual = Thread.ofVirtual().name("virtual-route").unstarted(task);
```

`unstarted` returns a `NEW` thread. `start` creates and starts one. The static convenience method `Thread.startVirtualThread(task)` also creates and starts a virtual thread.

Thread identity properties answer different questions:

| Method | Meaning |
| --- | --- |
| `thread.getName()` | Diagnostic name; not a correctness identifier. |
| `thread.threadId()` | Positive identifier unique during the thread's lifetime. |
| `thread.isVirtual()` | Whether this is a virtual thread. |
| `thread.isAlive()` | Whether it has started and not yet terminated. |
| `Thread.currentThread()` | Thread executing the current code. |

Names need not be unique. Do not use a name as a lock key or business identifier.

Priorities are scheduler hints for platform threads and are not a portable ordering mechanism. Virtual threads have fixed priority behavior; changing their priority has no scheduling effect. Correctness must come from synchronization, not priority.

## Lifecycle State Machine

A thread reports one of six states:

| State | Meaning |
| --- | --- |
| `NEW` | Constructed but never started. |
| `RUNNABLE` | Eligible to run or currently running in the JVM. |
| `BLOCKED` | Waiting to acquire an intrinsic monitor. |
| `WAITING` | Waiting indefinitely for another action. |
| `TIMED_WAITING` | Waiting for another action up to a time limit. |
| `TERMINATED` | Execution completed. |

A useful conceptual flow is:

```text
NEW -> RUNNABLE -> BLOCKED/WAITING/TIMED_WAITING -> RUNNABLE -> TERMINATED
```

This is not a mandatory linear sequence. A thread can move between runnable and waiting states many times and may terminate directly from runnable.

`BLOCKED` has a narrow meaning: waiting for an intrinsic monitor when entering `synchronized`. A thread waiting in `Object.wait()` is `WAITING` or `TIMED_WAITING`, because `wait` releases the monitor while waiting. A thread parked by many concurrency utilities is also waiting, not monitor-blocked.

`RUNNABLE` combines what operating systems might call ready and running. Seeing `RUNNABLE` does not prove the thread is consuming a processor at that instant.

Thread state is a transient observation. Between calling `getState()` and acting, the state can change. The unit uses a state loop only to create a deterministic teaching observation before interruption.

## `start`, `run`, and `join`

Three operations are often confused:

| Operation | Runs where? | Creates synchronization edge? | Can be repeated? |
| --- | --- | --- | --- |
| `thread.run()` | Calling thread | No special thread-start edge | Ordinary method rules apply. |
| `thread.start()` | New thread | Actions before `start` happen-before worker actions | Once per `Thread` object. |
| `thread.join()` | Caller waits | Worker actions happen-before successful join return | May be called by multiple waiters. |

The start edge safely publishes state prepared before start:

```java
List<String> routes = new ArrayList<>();
routes.add("ATLANTIC");
Thread worker = new Thread(() -> System.out.println(routes.getFirst()));
worker.start();
```

The worker is guaranteed to see the earlier list addition because it occurred before `start`. Mutating the list concurrently after start would require additional synchronization.

The join edge publishes completed worker writes:

```java
worker.start();
worker.join();
System.out.println(resultFromWorker);
```

A timed `join` can return because the timeout elapsed while the target remains alive. Check `isAlive()` if completion matters. Like `sleep`, `join` can throw `InterruptedException` when the waiting thread is interrupted.

A thread attempting to join itself waits forever unless interrupted. This is a self-deadlock even though no explicit lock appears.

## Happens-Before in Practical Terms

Concurrency correctness needs both atomicity and visibility. Happens-before primarily answers visibility and ordering.

Important edges include:

- Actions before `Thread.start()` happen-before actions in the started thread.
- All actions in a thread happen-before another thread returns successfully from joining it.
- Unlocking a monitor happens-before a later lock of that same monitor.
- A volatile write happens-before a later read that observes it under the volatile order.
- Actions before submitting a task to an executor happen-before task actions; task actions happen-before successful result retrieval through `Future.get()`.
- Putting an element into a concurrent queue happens-before another thread accesses or removes that element through the documented handoff.
- A countdown action happens-before a successful return from the corresponding latch await after the count reaches zero.

Happens-before is transitive. If main prepares a request before starting worker A, worker A places it on a blocking queue, and worker B takes it, the guarantees can compose across those edges.

Wall-clock delay is not a memory barrier. Replacing coordination with `sleep(1000)` does not prove another thread ran or make an unsynchronized write safely visible.

## Interruption in Depth

Each thread has an interrupted-status flag. APIs interact with it differently:

| Operation | Target | Effect on status |
| --- | --- | --- |
| `thread.interrupt()` | Another thread object | Sets status; may wake interruptible blocking operation. |
| `thread.isInterrupted()` | Named thread | Reads without clearing. |
| `Thread.interrupted()` | Current thread | Reads and clears. |
| `Thread.currentThread().isInterrupted()` | Current thread | Reads without clearing. |

This distinction is exam-critical:

```java
Thread.currentThread().interrupt();
System.out.println(Thread.interrupted()); // true, then clears
System.out.println(Thread.interrupted()); // false
```

Methods such as `sleep`, `join`, `wait`, `BlockingQueue.put`, and `BlockingQueue.take` throw `InterruptedException` when interrupted while waiting. The thrown exception normally arrives with the interrupted status cleared.

Three common handling policies are:

### Propagate

```java
void route() throws InterruptedException {
    queue.take();
}
```

This is preferred when the caller owns cancellation policy.

### Restore and Exit

```java
try {
    queue.take();
} catch (InterruptedException exception) {
    Thread.currentThread().interrupt();
    return;
}
```

Use this when the current API cannot declare the checked exception but higher layers need to observe cancellation.

### Translate While Restoring

```java
try {
    queue.take();
} catch (InterruptedException exception) {
    Thread.currentThread().interrupt();
    throw new IllegalStateException("Routing interrupted", exception);
}
```

Do not swallow interruption and continue as if nothing happened. Also do not assume every operation responds to interruption. CPU loops should periodically inspect status when cancellation is part of their contract:

```java
while (!Thread.currentThread().isInterrupted() && hasMoreWork()) {
    processNextChunk();
}
```

Interruption is not authorization to leave shared state inconsistent. Design interruptible work around commit points, cleanup in `finally`, and idempotent recovery.

## Sleeping, Waiting, Parking, and Blocking

These operations differ in lock behavior and purpose:

| Operation | Why it waits | Releases intrinsic monitor? |
| --- | --- | --- |
| `Thread.sleep` | Time delay | No. |
| `thread.join` | Target termination | Not an arbitrary monitor held by caller. |
| `Object.wait` | Condition guarded by object's monitor | Yes, the monitor on which `wait` is called. |
| `BlockingQueue.take` | Element availability | Uses queue's internal coordination. |
| `LockSupport.park` | Permit-based low-level parking | Does not release arbitrary locks. |

Calling `wait`, `notify`, or `notifyAll` without owning the target object's monitor throws `IllegalMonitorStateException`. Always wait in a loop:

```java
synchronized (monitor) {
    while (!condition()) {
        monitor.wait();
    }
    consumeState();
}
```

The loop handles spurious wakeups and notifications consumed by another participant before this thread reacquires the monitor.

Prefer higher-level constructs when they describe the protocol directly. A blocking queue is clearer for producer-consumer transfer; a latch is clearer for one-shot completion; a barrier is clearer for repeated phase meetings.

## Platform Threads and Virtual Threads

Both are instances of `Thread` and support names, interruption, joining, stack traces, thread locals, and most familiar APIs. Their resource models differ.

| Property | Platform thread | Virtual thread |
| --- | --- | --- |
| Scheduling unit | Usually one OS thread | JVM schedules onto carrier threads. |
| Typical count | Relatively limited | Can be very large when tasks mostly block. |
| Best fit | CPU work, small bounded worker sets, carrier execution | Many independent blocking-style tasks. |
| Pooling | Common to amortize thread cost | Usually one new virtual thread per task. |
| Daemon status | Configurable before start | Always daemon. |
| Priority | Hint with platform limitations | Fixed; priority changes have no useful effect. |

Virtual threads improve **throughput**, not single-task latency. If one carrier API takes 100 milliseconds, its virtual-thread call still takes about 100 milliseconds. The JVM can make progress on many other virtual threads while that one waits.

Virtual threads do not provide:

- Faster CPU instructions.
- More database connections.
- More remote-service quota.
- Automatic protection of shared mutable state.
- Automatic cancellation or timeout policy.
- A guarantee that every blocking operation unmounts efficiently.

Use thread-per-task structure for virtual threads. A virtual-thread executor creates fresh threads rather than reusing a small pool:

```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    Future<Route> route = executor.submit(this::loadRoute);
    return route.get();
}
```

Because virtual threads are daemon threads, an unjoined virtual thread does not keep the JVM alive. Own them through joins or a closing executor when their results matter.

## Mounting, Unmounting, and Pinning

A virtual thread is **mounted** while running on a carrier. During many JDK blocking operations it can unmount, preserving its continuation while the carrier runs other work.

In Java 21, a virtual thread can be pinned to its carrier during some operations, especially when it blocks while executing inside a `synchronized` region or native/foreign code. Pinning does not make the result incorrect. Long, frequent pinning can reduce scalability because the carrier cannot run another virtual thread during that blocked interval.

Problematic shape:

```java
synchronized (lock) {
    return blockingNetworkCall();
}
```

Better architecture when contention and blocking are substantial:

```java
RouteSnapshot snapshot;
synchronized (lock) {
    snapshot = copyRequiredState();
}
return blockingNetworkCall(snapshot);
```

Keep the protected state transition short and perform slow I/O outside the monitor when the invariant permits it. Do not mechanically replace every synchronized block. Measure representative load and inspect pinning before redesigning correct code.

JDK Flight Recorder and the system property `-Djdk.tracePinnedThreads=full` can help diagnose long pinning in Java 21. Diagnostic behavior and thresholds are implementation concerns; reason first from where blocking occurs while a monitor or native frame is active.

## Thread-Local State at Scale

`ThreadLocal<T>` associates one value with each thread:

```java
private static final ThreadLocal<String> ORDER_ID = new ThreadLocal<>();
```

It can carry context through code that does not accept an explicit parameter, but it has costs:

- Values must be removed when thread reuse could leak context between tasks.
- Large per-thread values multiply memory usage.
- Hidden context makes dependencies harder to test and reason about.
- Inheritable thread locals can copy values into child threads and spread state unexpectedly.

The routing service uses this disciplined pattern:

```java
ORDER_ID.set(request.orderId());
try {
    return route(request);
} finally {
    ORDER_ID.remove();
}
```

With millions of virtual threads, even modest per-thread caches can dominate memory. Prefer immutable arguments for required business data. Use thread-local context narrowly for concerns such as diagnostics when explicit propagation would be unreasonable.

## Blocking Queues and Backpressure

A `BlockingQueue` combines thread-safe storage with waiting semantics:

| Operation | Empty queue | Full bounded queue |
| --- | --- | --- |
| `add` | Adds | Throws `IllegalStateException`. |
| `offer` | Adds | Returns `false`. |
| `put` | Adds | Waits interruptibly. |
| `remove` | Throws `NoSuchElementException`. | Removes. |
| `poll` | Returns `null`. | Removes. |
| `take` | Waits interruptibly. | Removes. |

Timed `offer` and `poll` wait up to a limit. Choose an operation based on business policy, not convenience.

A bounded queue creates backpressure because producers cannot outpace consumers without eventually waiting or rejecting work. An unbounded queue can hide overload by accumulating memory and increasing latency.

A complete consumer needs a termination protocol. Options include:

- A sentinel value that cannot be confused with real data.
- Interruption as cancellation.
- Closing an owning executor after finite producers and consumers finish.
- A separate completion signal combined with draining policy.

Never write an infinite consumer for an independently runnable teaching example unless the shutdown path is deterministic.

## Virtual Threads and Scarce Resources

Virtual threads remove thread scarcity; they do not remove downstream scarcity. Suppose routing calls a carrier service limited to 20 concurrent requests. Let many virtual threads exist, but bound that call:

```java
private final Semaphore carrierSlots = new Semaphore(20);

Route callCarrier(ShipmentRequest request) throws InterruptedException {
    carrierSlots.acquire();
    try {
        return client.lookup(request);
    } finally {
        carrierSlots.release();
    }
}
```

This models the actual constraint. A fixed executor of 20 platform threads would also limit calls, but it couples resource admission to thread availability and can create unrelated starvation when tasks perform other work.

The same reasoning applies to JDBC connection pools, file descriptors, remote quotas, and memory-heavy operations. High concurrency requires explicit capacity planning.

## Fork/Join Mechanics

`ForkJoinPool` targets recursively divisible work. It uses work stealing: a worker with no local work can steal tasks from another worker's deque.

Two task base classes serve different outputs:

| Type | Result |
| --- | --- |
| `RecursiveTask<V>` | Computes and returns `V`. |
| `RecursiveAction` | Performs work without a result. |

A well-formed recursive task has:

1. A finite range or problem size.
2. A base-case threshold.
3. A split that strictly reduces each subproblem.
4. A combination operation appropriate for the result.

The unit uses half-open ranges `[startInclusive, endExclusive)`. Their size is simply `endExclusive - startInclusive`, adjacent ranges meet without overlap, and an empty range has equal endpoints.

The compute pattern is:

```java
if (smallEnough()) {
    return computeDirectly();
}
left.fork();
Result rightResult = right.compute();
return combine(left.join(), rightResult);
```

Forking one side and directly computing the other keeps the current worker productive. Forking both and immediately joining both can create more scheduling overhead without useful work in the current call.

Threshold selection is empirical. Too small creates excessive task overhead; too large leaves processors idle. Work should be large and CPU-bound enough to amortize splitting, scheduling, and joining.

`join()` returns a task result and wraps unchecked task failures for propagation. `get()` also exists through `Future` and has checked exception behavior. In fork/join algorithms, `fork`/`join` usually expresses the intended structure.

## Associativity and Side Effects

Parallel decomposition requires a combination operation that can regroup safely. Addition is associative in mathematical integers:

```text
(a + b) + c = a + (b + c)
```

Java `int` addition is associative modulo overflow, but business expectations may reject overflow. Use `long`, exact arithmetic, or domain validation when totals can exceed range.

Subtraction is not associative:

```text
(a - b) - c != a - (b - c)
```

A fork/join reduction using subtraction can change with tree shape. Shared side effects are also dangerous:

```java
costs.parallelStream().forEach(sharedList::add); // unsafe for ArrayList
```

Prefer returning values from subtasks and combining them. If state must be shared, its synchronization and ordering contract must be explicit, and the overhead may eliminate the value of parallelism.

## Parallel Streams and the Common Pool

Parallel streams commonly execute work in the common fork/join pool:

```java
int total = costs.parallelStream().mapToInt(Integer::intValue).sum();
```

This is concise for associative, side-effect-free operations over sufficient CPU work. It is not automatically faster. Consider:

- Dataset size and per-element computation.
- Spliterator quality and cost of splitting.
- Encounter-order requirements.
- Boxing and allocation.
- Shared-state contention.
- Other application users of the common pool.
- Blocking operations that occupy common-pool workers.

Calling `parallel()` expresses permission for parallel execution, not a performance guarantee. Measure representative workloads with a proper benchmark harness rather than timing one call with `currentTimeMillis`.

Virtual threads are usually a better fit for many blocking I/O tasks. Parallel streams and fork/join are usually a better fit for CPU-bound data decomposition. Mixing blocking calls into the common pool can reduce progress for unrelated computations.

## Race, Deadlock, Livelock, and Starvation

These failures differ by behavior:

| Failure | What happens |
| --- | --- |
| Race condition | Result depends incorrectly on interleaving or visibility. |
| Deadlock | Participants wait in a cycle and none can progress. |
| Livelock | Participants keep reacting but accomplish no useful work. |
| Starvation | One participant repeatedly loses access to CPU or a resource. |

### Race

```java
if (stock > 0) {
    stock--;
}
```

Two threads can both read positive stock before either writes. Protect the full invariant, not just the decrement.

### Deadlock

```java
// Thread A
synchronized (inventory) {
    synchronized (payment) { }
}

// Thread B
synchronized (payment) {
    synchronized (inventory) { }
}
```

Conflicting lock order creates a cycle. Use one global order, combine ownership, or redesign to avoid nested acquisition.

### Livelock

Two routing workers repeatedly release a resource to be polite whenever they see the other, then immediately retry in sync. Both run, but neither commits. Randomized or ordered backoff and clearer ownership can break the symmetry.

### Starvation

A task can starve when other tasks continually reacquire an unfair lock, when long CPU tasks monopolize too few workers, or when all workers block waiting for tasks queued behind them. Fair locks can reduce one source of starvation but may lower throughput and do not solve every scheduling issue.

## Daemon Threads and JVM Lifetime

The JVM begins shutdown when no started non-daemon threads remain. A platform thread can be configured as daemon before start:

```java
Thread worker = Thread.ofPlatform().daemon().unstarted(task);
```

Calling `setDaemon` after a thread starts throws `IllegalThreadStateException`. Virtual threads are always daemon threads.

Daemon status is a lifetime rule, not a cleanup strategy. The JVM may stop daemon work without allowing it to finish application-level tasks. Important work needs ownership, completion tracking, and shutdown handling.

Do not rely on a virtual thread to keep a command-line application alive:

```java
Thread.startVirtualThread(this::saveOrder);
// main may return before saveOrder completes
```

Join it or close an executor that owns it.

## Exception Boundaries

An exception that escapes `Thread.run` terminates that thread. It does not automatically propagate to the thread that called `start`.

An uncaught-exception handler can observe it:

```java
worker.setUncaughtExceptionHandler((thread, failure) ->
        logger.error(thread.getName(), failure));
```

Executor submission usually captures failures in futures. The owner must retrieve or otherwise report them. A missing result is not a valid error-handling policy.

For multiple tasks, decide whether one failure should:

- Cancel siblings.
- Allow independent siblings to finish.
- Return a partial result with explicit failure entries.
- Trigger compensation for completed side effects.

Java 21 virtual threads do not themselves impose structured parent-child failure semantics. An executor gives ownership and closing, but application code still defines sibling cancellation and result policy.

## Comparison Tables

### Platform, Virtual, and Fork/Join

| Dimension | Platform thread per task | Virtual thread per task | Fork/join task |
| --- | --- | --- | --- |
| Primary workload | Small bounded set, mixed needs | Many blocking independent tasks | Recursive CPU computation |
| Blocking style | Simple but thread-expensive at scale | Simple and scalable for supported blocking | Usually avoid blocking |
| Scheduling | OS/JVM platform scheduling | JVM onto carriers | Work stealing in pool |
| Task identity | Thread identity | Thread identity | Task may run on pool workers |
| Typical ownership | Join or executor | Join or virtual-thread executor | `ForkJoinPool` |
| Shared-state safety | Not automatic | Not automatic | Not automatic |

### Ordering Mechanisms

| Mechanism | Guarantees |
| --- | --- |
| `start` | Earlier actions in starter happen-before worker actions. |
| `join` | Worker actions happen-before successful join return. |
| `Future.get` | Completed task actions are visible after result retrieval. |
| Blocking queue handoff | Producer actions before insertion become visible through documented transfer. |
| `sleep` | Only a minimum waiting duration; no completion or publication guarantee. |
| Thread priority | No portable ordering guarantee. |

### Interruption Checks

| Expression | Which thread? | Clears status? |
| --- | --- | --- |
| `target.interrupt()` | `target` | Sets status or triggers interruptible wakeup. |
| `target.isInterrupted()` | `target` | No. |
| `Thread.interrupted()` | Current | Yes. |
| `Thread.currentThread().isInterrupted()` | Current | No. |

### Waiting States

| Situation | Likely state |
| --- | --- |
| Not started | `NEW` |
| Waiting to enter synchronized monitor | `BLOCKED` |
| Empty `BlockingQueue.take()` | `WAITING` |
| `Thread.sleep(...)` | `TIMED_WAITING` |
| Completed task | `TERMINATED` |

## Boundary and Failure Cases

### Starting Twice

```java
worker.start();
worker.join();
worker.start();
```

The second start throws `IllegalThreadStateException`. Termination does not reset a thread to `NEW`.

### Joining Without Starting

Joining a never-started thread returns because it is not alive. This does not execute its task.

### Interrupt Before Start

Calling `interrupt()` before a thread starts records interrupted status for that thread. Once it starts, code can observe the status. Do not assume interrupt implicitly calls start or prevents start.

### Interrupt After Termination

Interrupting a terminated thread has no effect on completed execution. Its result and prior failure policy are already settled.

### Sleep While Holding a Monitor

`sleep` does not release monitors. A sleeping thread inside `synchronized` can block every contender for the whole delay and can pin a virtual thread's carrier when applicable.

### Missing Join

Printing shared state immediately after start can observe an old or incomplete value. Add the synchronization edge that reflects the real protocol, not an arbitrary delay.

### Swallowed Interruption

Catching `InterruptedException` and continuing an infinite loop erases cancellation. Propagate, restore and exit, or explicitly document a policy that consumes the signal.

### Thread-Local Leak

Failing to remove a thread-local value can leak one task's identity into a later task on a reused platform thread. With virtual threads, retaining large values until thread termination can still inflate peak memory.

### Unbounded Virtual Concurrency

Starting one virtual thread for every untrusted input without downstream limits can overload databases, sockets, rate-limited services, or memory. Cheap threads do not make all resources cheap.

### Fork/Join Without Shrinking

A recursive task whose split reproduces the original range never reaches its base case. Verify strict progress in every branch.

### Blocking the Common Pool

Putting long blocking I/O in parallel-stream operations can occupy common-pool workers and delay unrelated CPU work. Use a workload-appropriate design.

### Output as Accidental Synchronization

`System.out.println` has internal synchronization, but application correctness must not depend on incidental console locking. Coordinate business state explicitly.

## Exam-Level Combinations

Use this sequence for thread questions:

1. Mark which thread executes each statement.
2. Distinguish direct `run` from `start`.
3. Locate blocking points and possible states.
4. Locate happens-before edges such as start, join, monitor transfer, queue handoff, or future retrieval.
5. Track interrupted status, including APIs that clear it.
6. Determine JVM lifetime from non-daemon platform threads.
7. Classify shared mutations as safe, racy, atomic, or merely visible.
8. For fork/join, prove base-case reachability and combination associativity.

### Combination 1: Start and Join

```java
int[] value = {0};
Thread worker = new Thread(() -> value[0] = 42);
worker.start();
worker.join();
System.out.println(value[0]);
```

The answer is `42`. The array is mutable and not volatile, but join safely publishes the completed write.

### Combination 2: Direct Run

```java
Thread worker = new Thread(() ->
        System.out.println(Thread.currentThread().getName()));
worker.run();
```

The current caller executes the lambda. If main calls `run`, the printed name is main's name, not the unstarted worker's name.

### Combination 3: Interrupted Status Clearing

```java
Thread.currentThread().interrupt();
boolean first = Thread.interrupted();
boolean second = Thread.currentThread().isInterrupted();
```

`first` is `true`; `Thread.interrupted()` clears the current status, so `second` is `false`.

### Combination 4: Waiting State

A thread blocked on an empty `BlockingQueue.take()` is normally `WAITING`. A thread unable to enter a synchronized block because another owns the monitor is `BLOCKED`. The English word "blocked" does not always mean the enum state `BLOCKED`.

### Combination 5: Virtual Daemon Lifetime

```java
Thread.startVirtualThread(() -> saveShipment());
```

If main returns and no non-daemon thread remains, the JVM may shut down before saving completes. Add ownership and waiting.

### Combination 6: Pool Choice

Thousands of independent HTTP calls are a virtual-thread use case because they mostly wait. Summing a large in-memory numeric array is a fork/join or parallel-reduction candidate because it is CPU work. Swapping those choices does not improve the underlying workload.

### Combination 7: Pinned but Correct

A virtual thread blocks in network I/O while holding an intrinsic monitor. Its logic may remain correct, but the carrier can remain occupied. The issue is scalability, not necessarily race safety.

### Combination 8: Recursive Failure

```java
int middle = (start + end) / 2;
new Task(start, middle + 1);
new Task(middle, end);
```

Depending on base case and range convention, branches can overlap or fail to shrink. Write ranges explicitly and test smallest sizes around the threshold.

## Complex Case Study: Bounded Shipment Fan-Out

Suppose one checkout creates 500 shipment candidates. Each task must call a carrier API, but the carrier allows 25 concurrent requests. Results must preserve input order, cancellation must propagate, and a CPU-heavy scoring phase follows.

A coherent design grows from the earlier levels:

```java
public final class ShipmentPlanner {
    private final Semaphore carrierSlots = new Semaphore(25);

    public List<ShipmentResult> plan(List<ShipmentRequest> requests)
            throws InterruptedException {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<ShipmentResult>> tasks = requests.stream()
                    .<Callable<ShipmentResult>>map(request -> () -> {
                        carrierSlots.acquire();
                        try {
                            return callCarrier(request);
                        } finally {
                            carrierSlots.release();
                        }
                    })
                    .toList();

            List<Future<ShipmentResult>> futures = executor.invokeAll(tasks);
            return collectOrCancel(futures);
        }
    }

    private List<ShipmentResult> collectOrCancel(
            List<Future<ShipmentResult>> futures) throws InterruptedException {
        List<ShipmentResult> results = new ArrayList<>(futures.size());
        try {
            for (Future<ShipmentResult> future : futures) {
                results.add(future.get());
            }
            return List.copyOf(results);
        } catch (ExecutionException failure) {
            futures.forEach(future -> future.cancel(true));
            throw new ShipmentPlanningException(failure.getCause());
        } catch (InterruptedException interruption) {
            futures.forEach(future -> future.cancel(true));
            throw interruption;
        }
    }
}
```

Reason through the layers:

1. Virtual threads provide one readable blocking task per request.
2. The semaphore limits the scarce carrier API, not the number of task objects.
3. `invokeAll` gives input-order futures and waits for all unless interrupted.
4. Permit release is exception-safe.
5. Failure policy cancels siblings rather than silently returning a partial plan.
6. Interruption is propagated after sibling cancellation, so the caller retains policy.
7. Immutable results leave the concurrent stage.
8. A separate fork/join task can score those results if scoring is sufficiently CPU-heavy.

There is still no transaction across remote side effects. Canceling a future cannot undo a carrier reservation that already committed. A production design needs idempotency keys, compensation, or a durable workflow protocol. Thread cancellation and business rollback are different concerns.

## Practical Design Tradeoffs

Use direct `Thread` creation when thread identity and lifecycle are themselves the lesson or when integrating with a low-level boundary. For ordinary application task management, an executor usually gives clearer ownership and failure observation.

Use platform threads for small bounded sets, CPU-oriented workers, or code whose behavior pins carriers extensively and cannot yet be changed. Use virtual threads for many independent tasks written in blocking style.

Do not pool virtual threads. Create one per task and constrain actual scarce resources. A semaphore around a downstream call often states capacity more accurately than an arbitrary executor size.

Prefer immutable inputs and outputs. Thread confinement and message passing remove synchronization obligations rather than merely satisfying them.

Use `ThreadLocal` sparingly. Explicit parameters expose dependencies and scale predictably. Always clean thread-local values in `finally` when they are used.

Treat interruption as part of the API contract. Decide which layer can cancel, which operations are interruptible, what cleanup is required, and whether partial side effects need compensation.

Choose fork/join only for enough decomposable CPU work. Define half-open ranges, a strict base case, and an associative combination. Benchmark thresholds and avoid blocking worker threads.

Make output and tests deterministic through logical coordination. Latches, queues, joins, futures, and barriers communicate facts; sleeps communicate guesses about elapsed time.

## Quiz

1. What happens when application code calls `worker.run()` directly?

   - [ ] A. The JVM creates a new platform thread
   - [ ] B. The JVM creates a new virtual thread
   - [ ] C. The current thread executes an ordinary method call
   - [ ] D. The worker enters `WAITING`

<details>
<summary>Show answer</summary>

C. Direct `run()` invocation does not start a new path of execution.

[Read more](#start-run-and-join)

</details>

<br>

2. Which guarantee follows a successful `worker.join()`?

   - [ ] A. The worker can be started again
   - [ ] B. Worker actions happen-before actions after the join returns
   - [ ] C. The worker was virtual
   - [ ] D. Every lock in the JVM is released

<details>
<summary>Show answer</summary>

B. Thread termination is safely published to a thread that successfully returns from joining it.

[Read more](#happens-before-in-practical-terms)

</details>

<br>

3. Choose two. Which operations read interrupted status without clearing it?

   - [ ] A. `thread.isInterrupted()`
   - [ ] B. `Thread.currentThread().isInterrupted()`
   - [ ] C. `Thread.interrupted()`
   - [ ] D. Catching `InterruptedException`

<details>
<summary>Show answer</summary>

A and B. `Thread.interrupted()` reads and clears current status; interruptible waits normally clear status when throwing.

[Read more](#interruption-in-depth)

</details>

<br>

4. A thread cannot enter a synchronized block because another thread owns that monitor. Which state describes it?

   - [ ] A. `WAITING`
   - [ ] B. `TIMED_WAITING`
   - [ ] C. `BLOCKED`
   - [ ] D. `NEW`

<details>
<summary>Show answer</summary>

C. `BLOCKED` specifically includes waiting to acquire an intrinsic monitor.

[Read more](#lifecycle-state-machine)

</details>

<br>

5. Choose two. Which statements about virtual threads are correct?

   - [ ] A. They are suitable for many independent blocking-style tasks
   - [ ] B. They automatically make shared mutations safe
   - [ ] C. They are always daemon threads
   - [ ] D. They make one remote call complete faster

<details>
<summary>Show answer</summary>

A and C. Virtual threads improve scalable concurrency, not data-race safety or individual operation latency.

[Read more](#platform-threads-and-virtual-threads)

</details>

<br>

6. Why can blocking inside a synchronized region matter for a virtual thread in Java 21?

   - [ ] A. It always corrupts the monitor
   - [ ] B. It can pin the virtual thread to its carrier and reduce scalability
   - [ ] C. It converts the virtual thread to a platform thread permanently
   - [ ] D. It clears interrupted status

<details>
<summary>Show answer</summary>

B. Pinning can occupy a carrier during blocking; it is primarily a scalability concern.

[Read more](#mounting-unmounting-and-pinning)

</details>

<br>

7. Why should a thread-local value normally be removed in `finally`?

   - [ ] A. To restart the thread
   - [ ] B. To prevent stale context and unnecessary retention
   - [ ] C. To make every operation atomic
   - [ ] D. To change the thread to daemon

<details>
<summary>Show answer</summary>

B. Cleanup prevents context leakage on reused threads and shortens value retention.

[Read more](#thread-local-state-at-scale)

</details>

<br>

8. Which workload best fits a `RecursiveTask`?

   - [ ] A. Thousands of independent calls waiting on HTTP responses
   - [ ] B. One task waiting indefinitely on an empty queue
   - [ ] C. A large CPU calculation that splits into independent ranges
   - [ ] D. A daemon thread that logs once

<details>
<summary>Show answer</summary>

C. Fork/join targets recursively decomposable CPU work with a finite base case.

[Read more](#forkjoin-mechanics)

</details>

<br>

9. Two threads hold different locks and each waits permanently for the other's lock. What is this?

   - [ ] A. Starvation
   - [ ] B. Livelock
   - [ ] C. Deadlock
   - [ ] D. Safe publication

<details>
<summary>Show answer</summary>

C. The cyclic wait prevents every participant from progressing.

[Read more](#race-deadlock-livelock-and-starvation)

</details>

<br>

10. Why use a semaphore with a virtual-thread-per-task executor when a carrier API permits only 20 calls?

   - [ ] A. To pool virtual threads
   - [ ] B. To bound the actual scarce downstream resource
   - [ ] C. To make calls CPU-bound
   - [ ] D. To guarantee task completion order

<details>
<summary>Show answer</summary>

B. Virtual threads can remain abundant while permits model the carrier API's real concurrency limit.

[Read more](#virtual-threads-and-scarce-resources)

</details>

## Debugging

Start with facts, not timing guesses.

For wrong or stale values:

1. Identify every shared mutable object.
2. Mark the thread performing each read and write.
3. Locate a happens-before path between required actions.
4. Check whether a compound invariant is atomic, not merely visible.
5. Replace sleeps with joins, futures, queues, latches, barriers, or a lock protocol.

For a stuck application:

1. Capture a thread dump with `jcmd <pid> Thread.print` or `jstack <pid>`.
2. Find threads in `BLOCKED`, `WAITING`, and `TIMED_WAITING`.
3. Trace monitor ownership and lock acquisition order.
4. Check whether every queue consumer can receive data or termination.
5. Check self-join, cyclic future waits, exhausted permits, and tasks waiting for work queued behind them.
6. Verify owned executors and pools are closed.

For failed cancellation:

1. Check whether interruption reached the intended thread.
2. Find catches that swallow `InterruptedException`.
3. Find CPU loops that never inspect interrupted status.
4. Check cleanup and commit points before adding stronger cancellation behavior.
5. Remember that cancellation cannot reverse completed external side effects.

For virtual-thread throughput collapse:

1. Confirm the workload actually blocks rather than saturating CPU.
2. Inspect downstream limits such as connections and rate quotas.
3. Look for long blocking operations inside synchronized regions or native calls.
4. Use Java Flight Recorder or `-Djdk.tracePinnedThreads=full` for pinning evidence.
5. Inspect large thread-local allocations.
6. Measure end-to-end throughput and queueing rather than counting threads alone.

For fork/join underperformance or hangs:

1. Prove every split reaches the base case.
2. Test empty, one-element, threshold, and threshold-plus-one ranges.
3. Check overlap and gaps in subranges.
4. Keep blocking I/O out of the pool.
5. Remove shared side effects from tasks.
6. Benchmark a sequential baseline and tune threshold only with evidence.

The runnable example uses `Thread.getState()` to make one lifecycle transition visible. In production diagnostics, state is a sample. Correlate repeated dumps, lock ownership, queue metrics, JFR events, and application-level request identifiers.

## Practice Lab

Build a bounded shipment planner that combines the entire progression.

**Expected behavior:** fifty immutable requests run as one virtual thread per task, no more than five carrier lookups execute concurrently, results preserve request order, interruption cancels unfinished futures, thread-local request context is always removed, and a separate fork/join task totals CPU-heavy scores.

**Requirements:**

1. Write exact deterministic output before implementation.
2. Begin with one direct `run()` call and record the executing thread.
3. Replace it with `start()` and `join()`, then explain both happens-before edges.
4. Add an interruptible blocking queue stage with a deterministic shutdown protocol.
5. Move independent lookup tasks to `newVirtualThreadPerTaskExecutor()`.
6. Bound the simulated carrier API with a five-permit semaphore.
7. Release permits and remove thread-local values in `finally`.
8. Propagate interruption after canceling unfinished futures.
9. Preserve input order without sorting by completion time.
10. Add a `RecursiveTask<Long>` with half-open ranges and a documented threshold.
11. Test zero, one, threshold, threshold-plus-one, and full-size inputs.
12. Classify one race, deadlock, livelock, and starvation scenario without running code that can hang.
13. Run the complete deterministic scenario at least twenty times.
14. Compile with `--release 21 -Xlint:all -Werror`.
15. Remove generated `.class` files after validation.

**Complexity checkpoint:** Every added mechanism must solve a stated problem. Do not add a lock around immutable results, do not use a fixed pool to throttle virtual threads, and do not use fork/join for simulated blocking I/O.

**Transfer question:** A carrier reservation succeeds, then its future is canceled before the caller receives the result. Explain why thread interruption cannot provide business rollback. Design an idempotency or compensation boundary that makes retry safe while preserving cooperative cancellation.
