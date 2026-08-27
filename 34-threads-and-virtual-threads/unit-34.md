# Concurrency and Virtual Threads

## Goal

Concurrency lets independently executing tasks make progress while introducing ordering and visibility concerns.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac ConcurrencyExample.java
java ConcurrencyExample
```

## Threads and Lifecycle

A `Thread` has a task and lifecycle. `start()` schedules its `run` logic on a new thread; calling `run()` directly is only an ordinary method call. `join()` waits for a thread to finish and establishes a happens-before relationship: actions in the completed thread are visible to the joining thread. The example starts a virtual thread, waits with `join`, then prints `complete`, so the worker message must occur first.

Java 21 virtual threads are lightweight `Thread` instances suitable for many tasks that mostly block on I/O. Create one with `Thread.ofVirtual().start(...)` or run tasks through `Executors.newVirtualThreadPerTaskExecutor()`. They do not make shared mutable state safe; locks, immutable data, atomic variables, confinement, and message passing still govern correctness. Avoid pooling virtual threads as if they were expensive platform threads.

A new Thread begins in `NEW`, becomes `RUNNABLE` after `start`, may become `BLOCKED`, `WAITING`, or `TIMED_WAITING`, and ends in `TERMINATED`. Calling `run` directly is an ordinary method call and starts no thread. A successful `join` creates a happens-before relationship from all actions in the terminated thread to the thread returning from `join`.

Interruption is a cooperative signal, not forced termination. Blocking methods such as `sleep`, `join`, and `BlockingQueue.take` often throw `InterruptedException` and clear the interrupted status. Code should normally propagate that exception or, when its API cannot, restore the status with `Thread.currentThread().interrupt()` and finish or otherwise honor cancellation. The example deterministically waits until a virtual thread is blocked in `take`, interrupts it, restores the flag in the catch block, and then joins it.

A `BlockingQueue` is both a thread-safe collection and a coordination boundary. `put` waits while a bounded queue is full, and `take` waits while it is empty; `offer` and `poll` provide nonblocking or timed alternatives. This supports producer-consumer designs and backpressure without manually pairing `wait` and `notify`.

Deadlock can occur when threads acquire the same locks in conflicting orders. Use a consistent lock order and avoid holding locks across slow or unknown operations. A `Semaphore` can bound concurrent access with permits, while a `CyclicBarrier` coordinates a fixed group at repeated phases; neither replaces protection for shared mutable state.

Classify failures by progress: a race makes results depend on interleaving; deadlock is a cycle of permanent waiting; livelock repeatedly reacts without useful progress; starvation leaves one task denied CPU, locks, or queue access. Inspect compound actions for races, lock ownership for deadlock, repeated transitions for livelock, and unfair or monopolized resources for starvation.

`ForkJoinPool` is designed for recursively split CPU-bound work. A `RecursiveTask<V>` returns a value; a `RecursiveAction` does not. A task checks a threshold, computes a small case directly, or forks subtasks and joins their results. Worker threads use work stealing to balance available subtasks. Parallel streams use the common fork/join pool by default. Fork/join is not automatically faster: tasks need enough CPU work, blocking can starve workers, encounter-order requirements can reduce benefit, and shared side effects can race. Reduction functions must be associative.

## Coordination and Executors

`synchronized` provides mutual exclusion and visibility through an object monitor. `wait`, `notify`, and `notifyAll` require owning that monitor. Higher-level tools from `java.util.concurrent`, including executors, futures, latches, locks, concurrent collections, and atomics, often describe intent more clearly. An executor owns task scheduling and should be shut down when its lifetime ends. `Future.get()` waits and may throw checked exceptions related to interruption or task failure.

`volatile` guarantees visibility and ordering for reads/writes of that variable, but it does not make compound operations such as `count++` atomic. `AtomicInteger.incrementAndGet()` can provide an atomic increment. Deadlock arises when threads wait cyclically for locks; consistent lock ordering is a common prevention strategy.

## Reading the Example

The virtual worker demonstrates blocked interruption and restoration. A finite `RecursiveTask` then splits 1 through 10 around a threshold, forks one half, computes the other, joins, and deterministically returns 55.

## First Mental Model

A thread is an independent path of execution. Code after start can run before, during, or after worker code unless coordination such as join creates an order.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| thread | An independently scheduled path of execution. |
| virtual thread | A lightweight JVM-managed thread suited to blocking tasks. |
| join | Waiting for another thread to terminate. |
| interruption | A cooperative request for a thread to stop waiting or change course. |

## Exam Traps

- `sleep` pauses the current thread but does not release a monitor.
- Interrupting a sleeping or waiting thread normally causes `InterruptedException` and clears its interrupted status.
- Swallowing `InterruptedException` can prevent cancellation; propagate it or restore the flag when propagation is unavailable.
- Task output ordering is unspecified without synchronization.
- Virtual threads are daemon threads and do not keep the JVM alive. Code must still join them or use an owning executor when their work must finish before the program exits.
- Fork/join targets decomposable CPU-bound work; virtual threads target high-concurrency blocking tasks.
- Deadlock waits cyclically; livelock runs without progress; starvation denies one participant sufficient access.

## Quiz

1. What does `join()` do? 

   - [ ] A. starts a thread 
   - [ ] B. waits for its termination 
   - [ ] C. releases every lock 
   - [ ] D. interrupts it

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. Which interruption-handling statements are correct?

   - [ ] A. Interruption is a cooperative cancellation signal.
   - [ ] B. Catching `InterruptedException` normally leaves the flag set.
   - [ ] C. Code unable to propagate `InterruptedException` should often restore the flag.
   - [ ] D. `interrupt()` forcibly terminates any target thread.

<details>
<summary>Show answer</summary>


A and C. Blocking methods commonly clear the flag when throwing, and interruption does not forcibly terminate a thread.

</details>

<br>

3. Two threads permanently wait for locks held by each other. What is this?

   - [ ] A. Deadlock
   - [ ] B. Livelock
   - [ ] C. Starvation
   - [ ] D. Safe publication

<details>
<summary>Show answer</summary>

A. A cyclic wait with no possible progress is deadlock.

</details>

## Debugging

For nondeterministic output, identify shared mutable state and every ordering guarantee such as `join`, a queue operation, or synchronization. For a stuck consumer, inspect whether producers can reach `put`, whether shutdown has a sentinel or interruption policy, and whether an interrupt was swallowed. Fork/join stalls warrant checking thresholds, accidental blocking, and joins performed in the wrong dependency order.

## Practice Lab

**Challenge:** Retain the virtual-thread interruption exercise and add a finite `RecursiveTask` with a documented threshold. Classify supplied race, deadlock, livelock, and starvation scenarios without executing code that can hang.

**Verify:** make output deterministic and explain why `take` supplies backpressure, why the catch initially sees a cleared flag, and why `join` makes the worker's completed actions visible. State when a `RecursiveTask` would be a better fit than virtual threads for a separate CPU-bound problem.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
