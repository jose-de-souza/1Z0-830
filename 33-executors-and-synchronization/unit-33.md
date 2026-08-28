[Index](../README.md)

# Executors and Synchronization

## Goal

Submit fulfillment work through executors, observe results through futures, schedule recurring work, and protect shared state with the synchronization mechanism that matches each operation.

## Vocabulary and Purpose

An **executor** separates task submission from thread creation and scheduling. Application code describes work as `Runnable` or `Callable`; an `ExecutorService` decides when and where that work runs.

A **future** represents a submitted computation. It can report completion, produce a result, expose a failure, or accept a cancellation request.

**Synchronization** coordinates access to shared mutable state. It has two jobs that must not be confused:

1. **Mutual exclusion:** prevent conflicting operations from executing together.
2. **Visibility:** establish when one thread must observe another thread's completed writes.

This unit models concurrent order fulfillment. Three tasks share:

| State | Protection |
| --- | --- |
| Inventory quantities | `synchronized` methods protect check-then-update operations. |
| Captured revenue | `ReentrantLock` protects additions and reads. |
| Completed counts by SKU | `ConcurrentHashMap.merge` performs atomic per-key updates. |
| Accepting flag | `volatile` publishes one independent boolean value. |

The choice follows the operation. A volatile flag needs visibility but no compound update. Inventory reservation must atomically read available stock, compare it, and write the remainder.

## Run This Unit Independently

Open this directory and compile all source files:

```sh
javac --release 21 -Xlint:all -Werror *.java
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

Remove generated `.class` files before recompiling from a clean state.

## Minimal Runnable Example

The application submits callables to a fixed executor:

```java
List<Future<FulfillmentResult>> futures;
try (var executor = Executors.newFixedThreadPool(3)) {
    futures = executor.invokeAll(coordinator.tasksFor(requests));
}
```

Each callable reserves inventory and updates shared totals:

```java
private FulfillmentResult fulfill(FulfillmentRequest request) {
    boolean reserved = inventory.reserve(request.sku(), request.quantity());
    if (reserved) {
        revenue.add(request.quantity() * request.unitPriceCents());
        completedBySku.merge(request.sku(), 1, Integer::sum);
    }
    return new FulfillmentResult(request.orderId(), reserved);
}
```

The work may execute in any order. The final totals remain deterministic because all requested inventory is available and every shared mutation uses an appropriate thread-safe operation. The futures returned by `invokeAll` appear in the same order as the submitted task collection, not completion order.

## Reading the Example

Read the example by responsibility:

1. `FulfillmentRequest` and `FulfillmentResult` are immutable values transferred into and out of tasks.
2. `InventoryLedger` owns stock. Its synchronized `reserve` method keeps the read, decision, and write inside one monitor acquisition.
3. `RevenueLedger` owns revenue. Every successful `lock()` is paired with `unlock()` in `finally`.
4. `FulfillmentCoordinator` creates callables and owns the shared ledgers, concurrent map, and volatile lifecycle flag.
5. `FulfillmentExecutorApplication` owns executor lifetimes, collects results, demonstrates timeout and cancellation, and controls a scheduled task.

The entry point does not expose worker timing in its output. It prints only values ordered by collection contracts or after blocking operations establish completion.

## Step-by-Step Execution Trace

1. The application constructs three immutable requests and one coordinator.
2. `tasksFor` maps each request to a `Callable<FulfillmentResult>` without executing it.
3. `newFixedThreadPool(3)` creates an executor that can run up to three tasks concurrently.
4. `invokeAll` submits all callables and waits until every task has completed.
5. Two tasks contend for the `InventoryLedger` monitor while reserving `KB-21`. One reserves two units and the other reserves one; either order leaves zero.
6. The drive task reserves one of two `HD-5` units, leaving one.
7. Each successful task acquires the revenue lock and adds its line total. The additions total `6000` cents regardless of order.
8. `ConcurrentHashMap.merge` atomically counts two keyboard completions and one drive completion.
9. `invokeAll` returns futures in request order. Calling `get` sees each completed result or exposes its failure.
10. Closing the fixed executor rejects new submissions and waits for already submitted tasks to terminate.
11. `stopAccepting` writes `false` to a volatile field; the later read observes that value.
12. A separate task blocks on a latch. Timed `get` expires, then `cancel(true)` requests interruption and marks its future canceled.
13. A scheduled executor starts one fixed-rate task immediately. A latch confirms its first run before cancellation is printed.

## Tasks, Submission, and Results

`Runnable` and `Callable` differ in result and exception contracts:

| Contract | Method | Result | Checked exception |
| --- | --- | --- | --- |
| `Runnable` | `void run()` | None | Cannot declare one. |
| `Callable<V>` | `V call()` | Returns `V`. | May declare `Exception`. |

`execute(Runnable)` submits work without a future. `submit` returns a future and has overloads for `Runnable`, `Runnable` plus a supplied result, and `Callable`. Exceptions escaping an `execute` task reach the worker's uncaught-exception handling; exceptions from a submitted task are retained by its future and appear from `get` as an `ExecutionException` cause.

Calling `run()` or `call()` directly is an ordinary method invocation. It does not submit work to an executor.

The bulk methods differ:

| Method | Completion behavior | Returned order |
| --- | --- | --- |
| `invokeAll(tasks)` | Waits for all tasks unless interrupted; timed overload may cancel unfinished tasks. | Same order as input collection. |
| `invokeAny(tasks)` | Returns one successfully completed result and cancels unfinished tasks. | One result, not a list. |

`invokeAny` does not simply return the first task in the input. Failed tasks can be ignored while another succeeds. If no task completes successfully, it throws `ExecutionException`.

## Executor Types and Lifecycle

Common factories encode different scheduling policies:

| Factory | Policy |
| --- | --- |
| `newSingleThreadExecutor()` | At most one active task; queued tasks execute sequentially. |
| `newFixedThreadPool(n)` | At most `n` active tasks; additional tasks queue. |
| `newCachedThreadPool()` | Reuses threads and can create new ones as demand grows. |
| `newScheduledThreadPool(n)` | Supports delayed and periodic execution. |
| `newWorkStealingPool()` | Uses a work-stealing pool; ordering is not guaranteed. |

An executor owns resources and needs a lifecycle. In Java 21, `ExecutorService` is `AutoCloseable`, so try-with-resources expresses ownership. `close()` initiates orderly shutdown and waits for termination. It does not accept new work after shutdown.

The explicit lifecycle API remains exam-relevant:

1. `shutdown()` rejects new tasks but allows submitted tasks to finish.
2. `awaitTermination(timeout, unit)` waits up to a limit and returns whether termination occurred.
3. `shutdownNow()` attempts to interrupt active tasks and returns tasks that never commenced.

Neither shutdown method forcibly stops code that ignores interruption. `isShutdown()` means shutdown was initiated. `isTerminated()` means all tasks finished after shutdown.

## Future States and Failures

A future separates the task's eventual state from the caller's wait:

| Operation | Behavior |
| --- | --- |
| `get()` | Waits indefinitely for completion. |
| `get(timeout, unit)` | Waits up to the limit, then throws `TimeoutException`. |
| `isDone()` | True for normal completion, exceptional completion, or cancellation. |
| `isCancelled()` | True when cancellation succeeds before normal completion. |
| `cancel(false)` | Attempts cancellation without interrupting a running task. |
| `cancel(true)` | May interrupt a running task as a cooperative cancellation request. |

A timeout does not cancel the task. The example makes these operations separate: timed `get` throws first, then `cancel(true)` is called.

`get` reports distinct failures:

- `InterruptedException`: the waiting thread was interrupted. Propagate it or restore its interrupted status when translating it through an API that cannot declare it.
- `ExecutionException`: the task completed exceptionally. Inspect `getCause()` for the task failure.
- `CancellationException`: the future was canceled. This exception is unchecked.
- `TimeoutException`: the timed wait expired. The task may still be running.

After normal or exceptional completion, cancellation fails because the task is already done. After successful cancellation, both `isDone()` and `isCancelled()` are true.

## Scheduling

A `ScheduledExecutorService` can delay or repeat tasks:

| Method | Timing rule |
| --- | --- |
| `schedule` | One execution after an initial delay. |
| `scheduleAtFixedRate` | Tries to maintain a period between scheduled start times. |
| `scheduleWithFixedDelay` | Waits for one execution to finish, then waits the delay. |

Periodic executions never overlap with later executions of the same periodic task. If one fixed-rate run takes longer than its period, later runs may start late, but not concurrently with that same task.

A periodic task continues until cancellation, executor termination, or an execution that throws. Its future does not complete normally after an ordinary successful run because more runs remain scheduled. Calling `get` on an active periodic future can therefore wait indefinitely.

The example uses a one-day period and a latch. This proves that the first run happened without depending on elapsed-millisecond assertions or allowing a second run.

## Monitor Synchronization

Every Java object has an intrinsic monitor. A synchronized instance method acquires the receiver's monitor; a synchronized static method acquires the `Class` object's monitor. These are different locks.

```java
public synchronized boolean reserve(String sku, int quantity) {
    int available = stock.getOrDefault(sku, 0);
    if (available < quantity) {
        return false;
    }
    stock.put(sku, available - quantity);
    return true;
}
```

The monitor protects the invariant that stock cannot become negative. Synchronizing only `get` or only `put` would leave the compound check-then-act sequence racy.

Exiting a synchronized block or method releases the monitor even when an exception propagates. Monitor release happens-before a later successful acquisition of the same monitor, providing visibility in addition to exclusion.

Java monitors are reentrant: a thread holding a monitor may enter another synchronized region guarded by that same monitor. Synchronization does not make a multi-object operation atomic unless all participating code uses the same locking protocol.

## Explicit Locks

`ReentrantLock` supplies operations that synchronized blocks do not directly expose, including interruptible acquisition, timed acquisition, optional fairness, and multiple `Condition` objects.

```java
lock.lock();
try {
    totalCents += amountCents;
} finally {
    lock.unlock();
}
```

Place `lock()` before the `try`. If acquisition itself fails or is interrupted, code must not unlock a lock it never acquired. Once acquisition succeeds, `unlock()` belongs in `finally`.

`tryLock()` returns immediately. Its timed overload waits and may throw `InterruptedException`. Unlock only when acquisition returned `true`. A fair lock favors longer-waiting threads under contention but can reduce throughput; fairness does not guarantee operating-system scheduling fairness.

A `Condition` comes from one lock and supports `await`, `signal`, and `signalAll`. The current thread must hold that lock, just as `wait`, `notify`, and `notifyAll` require ownership of the object's monitor. Always test a waiting condition in a loop because wakeups do not prove the desired state is now true.

## Volatile, Atomicity, and Visibility

A volatile write happens-before a later read of that same field. This makes a flag such as `accepting` suitable for publication:

```java
private volatile boolean accepting = true;
```

Volatile does not provide mutual exclusion. `count++` still performs a read, addition, and write, so two threads can lose an increment even when `count` is volatile.

Use the mechanism that matches the operation:

| Need | Candidate |
| --- | --- |
| Publish one independently assigned flag or reference | `volatile` |
| Atomic numeric increment or compare-and-set | `AtomicInteger`, `AtomicLong` |
| Protect a multi-field invariant | `synchronized` or a lock |
| Avoid sharing mutable data | Immutability or confinement |

Atomic classes provide indivisible operations such as `incrementAndGet`, `getAndUpdate`, and `compareAndSet`. Combining several atomic operations does not automatically create one larger atomic transaction.

## Concurrent Collections and Coordination

`ConcurrentHashMap` permits concurrent access and supplies atomic per-key compound methods. This unit uses:

```java
completedBySku.merge(request.sku(), 1, Integer::sum);
```

Separate `get`, calculate, and `put` calls are individually thread-safe on a concurrent map but not atomic as a sequence. `compute`, `computeIfAbsent`, `computeIfPresent`, and `merge` express common compound operations. Keep callbacks short and avoid recursively updating the same key.

Concurrent collections use weakly consistent iteration rather than the fail-fast behavior expected from ordinary collections. Iteration may reflect some concurrent updates without throwing `ConcurrentModificationException`; it is not a frozen snapshot.

Coordination classes solve different progress problems:

| Tool | Purpose |
| --- | --- |
| `CountDownLatch` | One-shot gate opened after a count reaches zero. |
| `CyclicBarrier` | Reusable meeting point for a fixed number of parties. |
| `Semaphore` | Limits concurrent access using permits. |
| `BlockingQueue` | Transfers elements with optional capacity-based backpressure. |

A latch cannot be reset. A barrier can be reused after a successful trip and can run a barrier action. A semaphore permit must be released only after successful acquisition, normally in `finally`. A blocking queue's `put` waits for capacity and `take` waits for an element.

These tools coordinate tasks; they do not automatically protect unrelated shared state. Passing a barrier says all parties reached a phase, not that arbitrary map updates were atomic.

## Comparison Tables

### Synchronization Choices

| Mechanism | Exclusion | Visibility | Compound atomic operations |
| --- | --- | --- | --- |
| `volatile` | No | Yes | No |
| `synchronized` | Yes | Yes | Within one guarded critical section. |
| `ReentrantLock` | Yes | Yes | Within one guarded critical section. |
| Atomic class | Per operation | Yes | Only operations supplied as atomic. |
| Concurrent collection | Per documented operation | Yes | Methods such as `merge` and `compute`. |

### Submission Methods

| Call | Accepts | Returns | Waits at submission call |
| --- | --- | --- | --- |
| `execute` | `Runnable` | `void` | No |
| `submit` | `Runnable` or `Callable` | `Future` | No |
| `invokeAll` | Collection of `Callable` | List of futures | Yes, normally for all. |
| `invokeAny` | Collection of `Callable` | One result | Yes, for one success. |

### Completion and Shutdown

| Event | New tasks accepted | Submitted tasks continue | Executor terminated immediately |
| --- | --- | --- | --- |
| Before shutdown | Yes | Yes | No |
| After `shutdown()` | No | Yes | No |
| After `shutdownNow()` | No | Interruption requested for active tasks | Not guaranteed |
| After termination | No | None remain | Yes |

## Boundary and Failure Cases

### Lost Inventory Update

Replacing synchronized `reserve` with separate unsynchronized reads and writes allows two tasks to observe the same stock and both reserve it. A thread-safe map alone would not make that multi-call sequence atomic. Use one atomic map operation or guard the invariant with one lock.

### Forgotten Unlock

If revenue code returns or throws after `lock()` without a `finally` unlock, other tasks can wait forever. Do not repair this by adding timeouts everywhere; repair lock ownership first.

### Future Failure Hidden

Submitting a callable and never observing its future can hide a task exception from the application flow. Call `get`, use a completion strategy, or define explicit error reporting.

### Executor Never Closed

An owned platform-thread executor can keep the JVM alive after application work appears complete. Close it or implement an explicit shutdown policy. Do not shut down an executor whose lifecycle belongs to a container or caller.

### Rejected Submission

Submitting after shutdown throws `RejectedExecutionException`. Rejection can also come from a bounded executor policy even before shutdown. Decide whether to retry, apply backpressure, run in the caller, or reject at the application boundary.

### Cancellation Ignored

`cancel(true)` does not forcibly terminate a task. A task that never blocks and never checks interruption may continue. Cancellation requires a cooperative task design.

### Barrier Broken

If one party waiting at a `CyclicBarrier` is interrupted or times out, other waiting parties can receive `BrokenBarrierException`. A broken barrier must be reset or abandoned according to the operation's recovery policy.

## Exam-Level Combinations

Work executor questions in this order:

1. Identify whether code invokes a task directly or submits it.
2. Identify the executor's maximum concurrency and queueing policy.
3. Determine which calls block: `get`, `invokeAll`, `invokeAny`, latch waits, lock acquisition, or shutdown close.
4. Trace each shared value under its actual synchronization rule.
5. Classify the outcome as normal completion, exceptional completion, timeout, or cancellation.
6. Check executor shutdown and whether new submissions are attempted afterward.

Consider a future whose task throws `IllegalArgumentException`. The submit call normally succeeds. `isDone()` eventually becomes true. `get()` throws `ExecutionException`, and its cause is the `IllegalArgumentException`. Catching `IllegalArgumentException` directly around `get()` does not handle the wrapped task failure.

Now consider:

```java
volatile int count;
executor.submit(() -> count++);
executor.submit(() -> count++);
```

Even after both futures complete, the final value may be one because volatile gives visibility but not compound atomicity. Replace the field with `AtomicInteger` and call `incrementAndGet`, or guard increments with one monitor or lock.

For fixed-rate scheduling, a period is measured between intended starts. For fixed-delay scheduling, the delay begins after one execution completes. Neither method permits overlapping executions of the same periodic task, and an uncaught exception suppresses later executions.

## Practical Design Tradeoffs

Use an executor when the application owns a queue of tasks and a scheduling or concurrency policy. Keep task bodies focused on domain work; keep executor creation and shutdown at an ownership boundary such as the application or service lifecycle.

Choose pool size from workload and resource limits, not from a universal formula. CPU-heavy work is constrained by available processors. Blocking work also depends on downstream connection pools, rate limits, and memory consumed by queued tasks.

Prefer immutable task inputs and results. Every piece of shared mutable state adds a synchronization protocol that all access paths must obey.

Use intrinsic locks for simple critical sections and `ReentrantLock` when timed, interruptible, fair, or condition-based control is needed. Do not select explicit locks merely because they look more advanced.

Use concurrent collection compound methods instead of hand-built read-modify-write sequences. Still define consistency when an operation spans multiple keys or multiple data structures.

Make timeout and cancellation policy explicit. A timeout limits how long a caller waits; cancellation decides what should happen to unfinished work. They are separate business decisions.

## Quiz

1. In what order does `invokeAll` return its futures?

   - [ ] A. Completion order
   - [ ] B. Submission collection order
   - [ ] C. Worker-thread name order
   - [ ] D. An unspecified random order

<details>
<summary>Show answer</summary>

B. `invokeAll` waits for the tasks and returns futures in the input collection's iteration order.

[Read more](#tasks-submission-and-results)

</details>

<br>

2. A callable throws `IllegalStateException`. What does `Future.get()` throw?

   - [ ] A. The same `IllegalStateException` directly
   - [ ] B. `ExecutionException` whose cause is the task exception
   - [ ] C. `TimeoutException`
   - [ ] D. `RejectedExecutionException`

<details>
<summary>Show answer</summary>

B. Submitted task failures are exposed from `get` through `ExecutionException`.

[Read more](#future-states-and-failures)

</details>

<br>

3. Choose two. What is true immediately after a successful `cancel(true)`?

   - [ ] A. `isDone()` is true
   - [ ] B. `isCancelled()` is true
   - [ ] C. The task is guaranteed to have stopped
   - [ ] D. `get()` returns null

<details>
<summary>Show answer</summary>

A and B. Cancellation changes the future's state, while interruption remains a cooperative request to a running task.

[Read more](#future-states-and-failures)

</details>

<br>

4. Why is `volatile int count` insufficient for concurrent `count++` operations?

   - [ ] A. Volatile fields cannot be numeric
   - [ ] B. Volatile prevents reads
   - [ ] C. Increment is a compound read-modify-write operation
   - [ ] D. Volatile works only inside records

<details>
<summary>Show answer</summary>

C. Volatile supplies visibility but does not make the separate read, addition, and write indivisible.

[Read more](#volatile-atomicity-and-visibility)

</details>

<br>

5. Where should `unlock()` appear after a successful `ReentrantLock.lock()`?

   - [ ] A. Before the protected operation
   - [ ] B. In a `finally` block
   - [ ] C. Only in a catch block
   - [ ] D. In another executor task

<details>
<summary>Show answer</summary>

B. `finally` releases the lock on normal return and exceptional exit.

[Read more](#explicit-locks)

</details>

<br>

6. What does `shutdown()` guarantee?

   - [ ] A. Active tasks are forcibly terminated
   - [ ] B. New tasks are rejected while submitted tasks may finish
   - [ ] C. Every queued task is returned to the caller
   - [ ] D. The executor is already terminated when the method returns

<details>
<summary>Show answer</summary>

B. Orderly shutdown rejects new submissions and lets previously submitted work proceed.

[Read more](#executor-types-and-lifecycle)

</details>

<br>

7. Which operation atomically updates one `ConcurrentHashMap<String, Integer>` key?

   - [ ] A. `map.put(key, map.getOrDefault(key, 0) + 1)`
   - [ ] B. `map.merge(key, 1, Integer::sum)`
   - [ ] C. Marking the map reference volatile
   - [ ] D. Calling `get` twice before `put`

<details>
<summary>Show answer</summary>

B. `merge` supplies one atomic per-key compound operation; separate `get` and `put` calls do not.

[Read more](#concurrent-collections-and-coordination)

</details>

<br>

8. How does `scheduleWithFixedDelay` measure its delay?

   - [ ] A. Between intended start times
   - [ ] B. From one task's completion to the next start
   - [ ] C. From executor construction
   - [ ] D. Only after cancellation

<details>
<summary>Show answer</summary>

B. Fixed delay waits after an execution completes; fixed rate targets a period between starts.

[Read more](#scheduling)

</details>

<br>

9. Choose two. Which statements about `CountDownLatch` and `CyclicBarrier` are true?

   - [ ] A. A latch is a one-shot countdown gate
   - [ ] B. A barrier can be reused after a successful trip
   - [ ] C. A latch automatically protects map updates
   - [ ] D. A barrier has no fixed party count

<details>
<summary>Show answer</summary>

A and B. They coordinate progress but do not make unrelated shared mutations atomic.

[Read more](#concurrent-collections-and-coordination)

</details>

<br>

10. A timed `Future.get` throws `TimeoutException`. What is the task's state necessarily?

   - [ ] A. Canceled
   - [ ] B. Failed
   - [ ] C. Still running
   - [ ] D. Not determined by the timeout alone

<details>
<summary>Show answer</summary>

D. Timeout describes the caller's wait; the task may be running, queued, or completing concurrently and is not automatically canceled.

[Read more](#future-states-and-failures)

</details>

## Debugging

For a wrong total or oversold item, list every shared mutable value and every access path. Identify the invariant, then verify that its full read-check-write sequence uses one monitor, lock, atomic method, or confinement rule. Adding `volatile` to a compound operation is not a repair.

For a blocked application, inspect both sides of every wait:

1. Which task owns each lock or permit?
2. Can the code that releases the lock, counts down the latch, trips the barrier, or inserts the queue element still run?
3. Is the executor too small because all workers are waiting for work queued behind them?
4. Was an interrupt swallowed?
5. Was an owned executor left open?

For an invisible task failure, retain and inspect futures. Separate `ExecutionException`, `InterruptedException`, `TimeoutException`, and `CancellationException`; they imply different recovery actions.

Use thread dumps to inspect blocked workers and owned monitors. Prefer coordination in tests over sleeps: latches, barriers, and futures make the expected order explicit and avoid timing-sensitive assertions.

## Practice Lab

Extend the fulfillment scenario with one request that cannot reserve inventory and one task that fails during payment capture.

**Expected behavior:** successful requests update all three shared totals, the rejected inventory request returns `reserved=false` without revenue, and the payment failure is observable through its future without preventing executor shutdown.

**Requirements:**

1. Write the exact expected output before changing code.
2. Preserve input-order result reporting.
3. Keep stock nonnegative under every task order.
4. Handle `ExecutionException` by reporting its cause.
5. Add a delayed one-shot reconciliation with `schedule`.
6. Compare one fixed-rate and one fixed-delay policy without millisecond-exact assertions.
7. Verify that submission after shutdown throws `RejectedExecutionException`.
8. Remove generated `.class` files after validation.

**Transfer question:** Suppose reservation and revenue capture must commit or roll back together. Explain why two independently protected ledgers do not provide one atomic business transaction, then choose a single ownership or transaction boundary that would preserve the invariant.
