# Advanced Java Multi-Threading (Fintech Edition)

This project is a comprehensive guide and codebase demonstrating advanced Java multi-threading and concurrency concepts. It is specifically tailored for an SDE-2 developer working in the Fintech domain, particularly within a Payment Gateway environment.

Every concept is implemented with a realistic, production-grade fintech scenario, moving beyond academic `Foo/Bar` examples to practical implementations involving transaction processing, fraud checks, ledger reconciliation, and rate limiting.

## Technologies Used
* **Java 21** (Leveraging modern features like Virtual Threads)
* **Spring Boot 3.x** (Used primarily for its `CommandLineRunner` to orchestrate demos)
* **Gradle** (Build tool)

## Concepts Covered

The codebase is split into specific packages, each tackling a core concurrency paradigm:

### 1. Thread Executors (`dev.vishesh.multi_threading.executors`)
* **Scenario**: Handling traffic spikes (e.g., Black Friday) without crashing.
* **Concepts**: Custom `ThreadPoolExecutor`, Bounded Queues (`ArrayBlockingQueue`), Rejection Policies (`CallerRunsPolicy`), `Callable`, and `Future`.

### 2. Synchronization (`dev.vishesh.multi_threading.synchronization`)
* **Scenario**: Preventing race conditions during concurrent account withdrawals.
* **Concepts**: Intrinsic locks (`synchronized`), Explicit locks (`ReentrantLock.tryLock`), Lock-Free Concurrency (CAS / `AtomicLong`), and Memory Visibility (`volatile`).

### 3. Producer-Consumer (`dev.vishesh.multi_threading.producer_consumer`)
* **Scenario**: A webhook listener queuing raw events from Visa/Mastercard, processed asynchronously by worker threads.
* **Concepts**: Classic Thread Communication (`wait()`, `notifyAll()`, Spurious Wakeups) vs. Modern Production Standards (`BlockingQueue`).

### 4. CompletableFuture (`dev.vishesh.multi_threading.completable_future`)
* **Scenario**: Asynchronous Payment Orchestration (parallel Fraud & Balance checks, followed by Bank API calls and Notifications).
* **Concepts**: Non-blocking IO, Custom Executors for IO bounds, `supplyAsync`, `thenCombineAsync`, `thenApplyAsync`, `whenCompleteAsync`, and `exceptionally`.

### 5. Advanced Locks (`dev.vishesh.multi_threading.locks`)
* **Scenario**: An Exchange Rate (FX) Cache experiencing extreme Read-Heavy workloads.
* **Concepts**: Comparing throughput between `ReentrantLock` (Pessimistic), `ReentrantReadWriteLock` (Shared Reads), and `StampedLock` (Optimistic Reads).

### 6. Thread Coordination (`dev.vishesh.multi_threading.coordination`)
* **Scenario**: High-Value Withdrawal Fan-Out (KYC/AML parallel checks) and End-Of-Day (EOD) Global Ledger Reconciliation.
* **Concepts**: `CountDownLatch` (Wait for N tasks to finish) vs. `CyclicBarrier` (Staged/Phased processing where threads wait for each other).

### 7. Virtual Threads (`dev.vishesh.multi_threading.virtual_threads`)
* **Scenario**: Handling massive volumes of blocking I/O calls to downstream payment processors.
* **Concepts**: Project Loom (Java 21). Demonstrating how lightweight Virtual Threads solve the Thread Exhaustion problem inherent in traditional OS Platform Threads.

### 8. Semaphore (`dev.vishesh.multi_threading.semaphore`)
* **Scenario**: Rate-limiting connections to a fragile legacy banking mainframe.
* **Concepts**: Throttling concurrency to exactly *N* threads, `tryAcquire` with timeouts, and Fail-Fast principles.

### 9. Concurrent Collections (`dev.vishesh.multi_threading.concurrent_collections`)
* **Scenario**: Managing active session tokens and dynamic Webhook subscriptions.
* **Concepts**: Lock Striping in `ConcurrentHashMap` (`computeIfAbsent`) and Read-Mostly optimization using `CopyOnWriteArrayList`.

### 10. ForkJoinPool (`dev.vishesh.multi_threading.fork_join_pool`)
* **Scenario**: Calculating the Net Asset Value (NAV) of a massive portfolio.
* **Concepts**: Divide-and-conquer for CPU-bound tasks, `RecursiveTask`, and Work-Stealing algorithms.

## How to Run

The application uses Spring Boot's `CommandLineRunner`. Each concept has its own runner, ordered sequentially via the `@Order` annotation.

To compile and run all the demos, execute the following command in the terminal:

```bash
./gradlew bootRun
```

Observe the console logs. Each section will output clearly marked metrics, thread names, and timings to illustrate the concurrency concepts in real-time.
