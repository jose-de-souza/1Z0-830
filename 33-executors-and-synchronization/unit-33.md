# Executors and Synchronization

## Goal

Executors separate task submission from thread management; synchronization protects shared state.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac ExecutorsExample.java
java ExecutorsExample
```

## Mechanics and Example

The example owns a fixed executor in try-with-resources. `invokeAll` submits a collection of `Callable` tasks, waits for all of them, and returns Futures in the input collection's order. Closing an `ExecutorService` rejects new work and waits for already submitted tasks to terminate; explicit lifecycle code can instead call `shutdown`, then `awaitTermination`, with `shutdownNow` as a policy-dependent fallback.

`Runnable.run` returns no value and cannot declare checked exceptions; `Callable.call` returns a value and may throw. Executor factories choose different scheduling policies. A fixed pool limits active worker threads, a scheduled executor supports delayed or periodic work, and a virtual-thread-per-task executor creates one virtual thread for each submitted task. `Future.get` can throw `ExecutionException` wrapping a task failure and `InterruptedException` when the waiting thread is interrupted. Handle them separately: inspect the former's cause, and either propagate the latter or restore the interrupted status before leaving an API that cannot declare it.

Timed `Future.get` adds `TimeoutException` without canceling the task. `cancel(true)` requests interruption; successful cancellation makes `isDone()` and `isCancelled()` true, and later `get()` throws `CancellationException`. `scheduleAtFixedRate` targets periodic starts, while `scheduleWithFixedDelay` waits from completion to the next start. Periodic tasks stop after cancellation, shutdown, or an uncaught task exception.

`ReentrantLock` provides explicit lock/unlock operations and optional interruptible or timed acquisition. Every successful `lock` must pair with `unlock` in `finally`, as the example's total does, so exceptions cannot strand the lock. `synchronized` combines mutual exclusion with visibility at monitor boundaries; the synchronized counter can therefore safely perform `count++`. A volatile read observes the latest volatile write and the writes published before it, but volatile does not provide exclusion: `volatile count++` still consists of separate read, add, and write actions. The example uses volatile only for a simple status flag and uses synchronization for a compound increment, producing deterministic totals after `invokeAll` completes.

Concurrent collections support atomic compound methods. `ConcurrentHashMap.merge(key, one, Integer::sum)` atomically updates one key, unlike a racy `get`, calculate, then `put` sequence. Methods such as `compute`, `computeIfAbsent`, and `replaceAll` express other compound operations, but their callback functions should be short and should not recursively update the same mapping.

Coordination tools solve different problems. A `BlockingQueue` transfers work with backpressure: `put` waits for capacity and `take` waits for an element. A `CyclicBarrier` lets a fixed group repeatedly meet at a phase boundary; each party calls `await`, and interruption or timeout can break the barrier for everyone. A `Semaphore` manages a number of permits, useful for limiting simultaneous access to a scarce resource; acquire before use and release in `finally`. These tools coordinate tasks but do not automatically protect unrelated shared state.

## Reading the Example

Three callables produce ordered results and protected totals. A latch-backed task cannot complete before timed `get`, so timeout and cancellation states are observable without a race. A periodic task runs once, is canceled, and reports cancellation without depending on wall-clock run counts.

## First Mental Model

An executor accepts work for another thread. When data is shared, synchronization defines which thread may change it and when other threads can see the change.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| ExecutorService | A service that accepts and manages asynchronous tasks. |
| Future | A handle for a task result that may not be ready. |
| synchronized | A construct providing monitor-based exclusion and visibility. |
| volatile | A field modifier providing read/write visibility without compound atomicity. |

## Exam Traps

- `Future.get` and `invokeAll` can block and can report task failure; inspect causes wrapped by `ExecutionException`.
- Catching `InterruptedException` clears the status; propagate it or restore the flag before returning or translating it.
- Calling `run` directly does not schedule work on an executor.
- `volatile` visibility does not make a read-modify-write operation atomic.
- A successful `ReentrantLock.lock` must be followed by `unlock` in `finally`.
- `shutdown` rejects new tasks but does not discard already submitted work.
- A `ConcurrentHashMap` makes its operations thread-safe, not an arbitrary sequence of separate calls.
- Timeout does not imply cancellation, and `cancel(true)` requests rather than guarantees cooperative termination.
- Fixed-rate measures target starts; fixed-delay measures from one completion to the next start.

## Quiz

1. What does timed `Future.get()` do when its wait expires?

	- [ ] A. Throws `TimeoutException` without automatically canceling the task
	- [ ] B. Always cancels the task
	- [ ] C. Shuts down the executor
	- [ ] D. Returns null

<details>
<summary>Show answer</summary>

A. Timeout limits waiting; cancellation is a separate operation.

</details>

<br>

2. Choose two. What does `synchronized` provide?

	- [ ] A. Mutual exclusion through a monitor lock
	- [ ] B. Visibility guarantees around the monitor
	- [ ] C. Automatic atomicity for every `count++` outside a synchronized block
	- [ ] D. A new thread

<details>
<summary>Show answer</summary>


A and B. A compound increment must itself be protected or replaced with an atomic operation.

</details>

<br>

3. Which update atomically increments one existing or absent `ConcurrentHashMap<String, Integer>` entry?

	- [ ] A. `map.merge(key, 1, Integer::sum)`
	- [ ] B. `map.put(key, map.getOrDefault(key, 0) + 1)`
	- [ ] C. Mark the map reference volatile
	- [ ] D. Read the value twice before writing

<details>
<summary>Show answer</summary>

A. `merge` performs the per-key compound update atomically; separate `get` and `put` calls can lose updates.

</details>

## Debugging

If a result blocks, inspect both the waiting call and whether tasks can acquire their locks, permits, barriers, or queue elements. Use timed diagnostics where appropriate. Verify every acquired lock or permit is released in `finally`, close or shut down owned executors, and replace separate map reads and writes with an atomic compound method. Do not fix a lost increment by adding `volatile`; protect the compound action.

## Practice Lab

**Challenge:** Use `invokeAll` for protected shared-state work, then add one latch-backed Future that times out and is canceled. Schedule fixed-rate and fixed-delay tasks and cancel both after coordinated first runs. Avoid millisecond-exact assertions.

**Verify:** predict the ordered Future results and final totals. Explain why `unlock` belongs in `finally`, why `volatile` is sufficient for the flag but not the counter, and what closing the executor guarantees.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
